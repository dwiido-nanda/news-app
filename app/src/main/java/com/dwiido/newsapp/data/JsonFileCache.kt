package com.dwiido.newsapp.data

import kotlinx.serialization.Serializable
import java.io.File

class JsonFileCache(private val dir: File, private val clock: () -> Long = System::currentTimeMillis) {
    @Serializable
    private class Entry(val key: String, val savedAt: Long, val response: NewsResponse)

    private fun file(key: String) = File(dir, "${key.hashCode()}.json")

    fun get(key: String, maxAgeMs: Long): Pair<NewsResponse, Long>? =
        read(key)?.takeIf { clock() - it.savedAt <= maxAgeMs }?.let { it.response to it.savedAt }

    fun getStale(key: String): Pair<NewsResponse, Long>? = read(key)?.let { it.response to it.savedAt }

    fun put(key: String, response: NewsResponse) {
        dir.mkdirs()
        file(key).writeText(NewsJson.encodeToString(Entry.serializer(), Entry(key, clock(), response)))
    }

    private fun read(key: String): Entry? = runCatching {
        NewsJson.decodeFromString(Entry.serializer(), file(key).readText())
    }.getOrNull()?.takeIf { it.key == key }
}
