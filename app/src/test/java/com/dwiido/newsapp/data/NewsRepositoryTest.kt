package com.dwiido.newsapp.data

import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import retrofit2.Response
import java.io.IOException

class NewsRepositoryTest {
    @get:Rule val tmp = TemporaryFolder()

    private var now = 1_000_000L

    private class FakeApi(var next: () -> Response<NewsResponse>) : NewsApi {
        var calls = 0
        override suspend fun topHeadlines(country: String, category: String, page: Int, pageSize: Int) =
            next().also { calls++ }
        override suspend fun everything(q: String, sortBy: String, language: String, page: Int, pageSize: Int) =
            next().also { calls++ }
        override suspend fun byDomain(domains: String, sortBy: String, pageSize: Int) =
            next().also { calls++ }
    }

    private val ok = NewsResponse(
        "ok", 1,
        listOf(Article(Source(null, "S"), null, "T", null, "http://x", null, "2026-01-01T00:00:00Z", null)),
    )

    private fun repo(api: FakeApi) =
        NewsRepository(api, JsonFileCache(tmp.newFolder(), { now }), { now })

    @Test fun secondCallWithinTtlUsesCache() = runBlocking {
        val api = FakeApi { Response.success(ok) }
        val r = repo(api)
        r.headlines("general", 1); r.headlines("general", 1)
        assertEquals(1, api.calls)
    }

    @Test fun callAfterTtlHitsApi() = runBlocking {
        val api = FakeApi { Response.success(ok) }
        val r = repo(api)
        r.headlines("general", 1)
        now += NewsRepository.TTL_MS + 1
        r.headlines("general", 1)
        assertEquals(2, api.calls)
    }

    @Test fun headlinesAreTaggedWithCategoryButSearchIsNot() = runBlocking {
        val r = repo(FakeApi { Response.success(ok) })
        assertEquals("business", (r.headlines("business", 1) as NewsResult.Success).articles.single().category)
        assertEquals(null, (r.search("q", "publishedAt", 1) as NewsResult.Success).articles.single().category)
    }

    @Test fun sourceSuffixIsStrippedOnlyWhenItNamesTheSource() {
        val r = repo(FakeApi { Response.success(ok) })
        assertEquals("Trump vetoes bill", r.stripSourceSuffix("Trump vetoes bill - NPR", "NPR"))
        assertEquals("Paired glands", r.stripSourceSuffix("Paired glands - Nature", "Nature.com"))
        assertEquals("Recall - Politico", r.stripSourceSuffix("Recall - Politico", "CNN"))
        assertEquals("Mid - dash title", r.stripSourceSuffix("Mid - dash title", "NPR"))
    }

    @Test fun forceBypassesCache() = runBlocking {
        val api = FakeApi { Response.success(ok) }
        val r = repo(api)
        r.headlines("general", 1); r.headlines("general", 1, force = true)
        assertEquals(2, api.calls)
    }

    @Test fun http429MapsToRateLimited() = runBlocking {
        val body = """{"status":"error","code":"rateLimited"}""".toResponseBody("application/json".toMediaType())
        val r = repo(FakeApi { Response.error(429, body) })
        assertEquals(ErrorKind.RATE_LIMITED, (r.headlines("general", 1) as NewsResult.Error).kind)
    }

    @Test fun ioExceptionWithStaleCacheIsOffline() = runBlocking {
        val api = FakeApi { Response.success(ok) }
        val r = repo(api)
        r.headlines("general", 1)
        now += NewsRepository.TTL_MS + 1
        api.next = { throw IOException("no net") }
        val res = r.headlines("general", 1) as NewsResult.Success
        assertTrue(res.offline)
        assertEquals(1, res.articles.size)
    }

    @Test fun malformedBodyReturnsErrorWithoutThrowing() = runBlocking {
        val r = repo(FakeApi { throw kotlinx.serialization.SerializationException("bad json") })
        assertTrue(r.headlines("general", 1) is NewsResult.Error)
    }

    @Test fun publisherHintNeedsAnEarlierFetchWithOtherArticles() = runBlocking {
        val api = FakeApi { Response.success(ok) }
        val r = repo(api)
        assertEquals(false, r.publisherHadMore("x.com", "http://y"))
        r.fromPublisher("x.com")
        assertEquals(false, r.publisherHadMore("x.com", "http://x"))
        assertEquals(true, r.publisherHadMore("x.com", "http://y"))
        assertEquals(1, api.calls)
    }
}
