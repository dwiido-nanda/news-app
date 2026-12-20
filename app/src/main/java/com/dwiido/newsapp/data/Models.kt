package com.dwiido.newsapp.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

val NewsJson = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
    coerceInputValues = true
}

@Serializable
data class NewsResponse(
    val status: String,
    val totalResults: Int = 0,
    val articles: List<Article> = emptyList(),
    val code: String? = null,
    val message: String? = null,
)

@Serializable
data class Article(
    val source: Source = Source(),
    val author: String? = null,
    val title: String = "",
    val description: String? = null,
    val url: String = "",
    val urlToImage: String? = null,
    val publishedAt: String = "",
    val content: String? = null,
    val category: String? = null,
)

@Serializable
data class Source(val id: String? = null, val name: String = "")
