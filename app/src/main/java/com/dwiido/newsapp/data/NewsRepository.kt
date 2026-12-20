package com.dwiido.newsapp.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response
import java.io.IOException

enum class ErrorKind { RATE_LIMITED, INVALID_KEY, MAX_RESULTS, NETWORK, OTHER }

sealed interface NewsResult {
    data class Success(
        val articles: List<Article>,
        val totalResults: Int,
        val savedAt: Long,
        val fromCache: Boolean,
        val offline: Boolean,
    ) : NewsResult

    data class Error(val kind: ErrorKind, val message: String) : NewsResult
}

class NewsRepository(
    private val api: NewsApi,
    private val cache: JsonFileCache,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    suspend fun headlines(category: String, page: Int, force: Boolean = false): NewsResult =
        when (val r = load("h|$category|$page", force) { api.topHeadlines(category = category, page = page) }) {
            is NewsResult.Success -> r.copy(articles = r.articles.map { it.copy(category = category) })
            is NewsResult.Error -> r
        }

    suspend fun search(q: String, sortBy: String, page: Int): NewsResult =
        load("s|$q|$sortBy|$page", false) { api.everything(q = q, sortBy = sortBy, page = page) }

    suspend fun fromPublisher(domain: String): NewsResult =
        load("p|$domain", false) { api.byDomain(domains = domain) }

    suspend fun publisherHadMore(domain: String, exceptUrl: String): Boolean = withContext(Dispatchers.IO) {
        cache.getStale("p|$domain")?.let { p -> success(p, fromCache = true, offline = false).articles.any { it.url != exceptUrl } } == true
    }

    private suspend fun load(key: String, force: Boolean, call: suspend () -> Response<NewsResponse>): NewsResult =
        withContext(Dispatchers.IO) {
            if (!force) cache.get(key, TTL_MS)?.let { return@withContext success(it, fromCache = true, offline = false) }
            val response = try {
                call()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                return@withContext cache.getStale(key)?.let { success(it, fromCache = true, offline = true) }
                    ?: NewsResult.Error(if (e is IOException) ErrorKind.NETWORK else ErrorKind.OTHER, e.message ?: "Network error")
            }
            val body = response.body()
            if (response.isSuccessful && body != null && body.status == "ok") {
                cache.put(key, body)
                return@withContext success(body to clock(), fromCache = false, offline = false)
            }
            val err = body ?: response.errorBody()?.string()?.let {
                runCatching { NewsJson.decodeFromString<NewsResponse>(it) }.getOrNull()
            }
            val code = err?.code
            val kind = when {
                code in setOf("apiKeyExhausted", "rateLimited") || response.code() == 429 -> ErrorKind.RATE_LIMITED
                code in setOf("apiKeyInvalid", "apiKeyMissing", "apiKeyDisabled") || response.code() == 401 -> ErrorKind.INVALID_KEY
                code == "maximumResultsReached" -> ErrorKind.MAX_RESULTS
                else -> ErrorKind.OTHER
            }
            NewsResult.Error(kind, err?.message ?: "HTTP ${response.code()}")
        }

    internal fun stripSourceSuffix(title: String, source: String?): String {
        val i = title.lastIndexOf(" - ")
        val src = source.orEmpty().lowercase().removeSuffix(".com").trim()
        if (i <= 0 || src.isEmpty()) return title
        val tail = title.substring(i + 3).lowercase().removeSuffix(".com").trim()
        return if (tail.isNotEmpty() && (src.startsWith(tail) || tail.startsWith(src))) title.substring(0, i).trimEnd() else title
    }

    private fun success(p: Pair<NewsResponse, Long>, fromCache: Boolean, offline: Boolean) = NewsResult.Success(
        articles = p.first.articles
            .filter { it.title.isNotBlank() && it.url.isNotBlank() && it.title != "[Removed]" }
            .distinctBy { it.url }
            .map { it.copy(title = stripSourceSuffix(it.title, it.source.name)) },
        totalResults = p.first.totalResults,
        savedAt = p.second,
        fromCache = fromCache,
        offline = offline,
    )

    companion object {
        const val TTL_MS = 20 * 60 * 1000L
        const val PAGE_SIZE = 20
    }
}
