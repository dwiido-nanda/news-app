package com.dwiido.newsapp.ui.components

import android.text.Html
import com.dwiido.newsapp.data.Article
import java.time.Duration
import java.time.Instant

fun relativeTime(publishedAt: String): String = runCatching {
    val d = Duration.between(Instant.parse(publishedAt), Instant.now())
    when {
        d.toMinutes() < 1 -> "just now"
        d.toMinutes() < 60 -> "${d.toMinutes()}m ago"
        d.toHours() < 24 -> "${d.toHours()}h ago"
        else -> "${d.toDays()}d ago"
    }
}.getOrDefault("")

fun meta(vararg parts: String) = parts.filter { it.isNotBlank() }.joinToString(" · ")

private val truncated = Regex("""\s*\[\+(\d+) chars]\s*$""")

fun cleanContent(content: String?): String =
    Html.fromHtml(content.orEmpty().replace(truncated, ""), Html.FROM_HTML_MODE_COMPACT).toString().trim()

fun readMinutes(a: Article): Int {
    val words = "${a.description.orEmpty()} ${cleanContent(a.content)}".trim().split(Regex("\\s+")).count { it.isNotEmpty() }
    val extra = (truncated.find(a.content.orEmpty())?.groupValues?.get(1)?.toIntOrNull() ?: 0) / 6
    return maxOf(1, (words + extra) / 200)
}
