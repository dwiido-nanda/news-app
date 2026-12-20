package com.dwiido.newsapp.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.builtins.ListSerializer
import java.io.File
import java.util.concurrent.Executors

class BookmarkStore(private val file: File) {
    private val serializer = ListSerializer(Article.serializer())
    private val writer = Executors.newSingleThreadExecutor()
    private val _bookmarks = MutableStateFlow(
        runCatching { NewsJson.decodeFromString(serializer, file.readText()) }.getOrDefault(emptyList())
    )
    val bookmarks: StateFlow<List<Article>> = _bookmarks

    fun isSaved(url: String) = _bookmarks.value.any { it.url == url }

    fun toggle(article: Article) {
        val list = _bookmarks.value
        val next = if (isSaved(article.url)) list.filter { it.url != article.url } else listOf(article) + list
        _bookmarks.value = next
        writer.execute { runCatching { file.writeText(NewsJson.encodeToString(serializer, next)) } }
    }
}
