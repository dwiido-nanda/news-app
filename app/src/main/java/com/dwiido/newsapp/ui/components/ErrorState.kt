package com.dwiido.newsapp.ui.components

import com.dwiido.newsapp.R
import androidx.compose.runtime.Composable
import com.dwiido.newsapp.data.ErrorKind
import com.dwiido.newsapp.data.NewsResult

fun errorCopy(e: NewsResult.Error): Pair<String, String> = when (e.kind) {
    ErrorKind.RATE_LIMITED -> "Daily limit reached" to "NewsAPI's free plan allows 100 requests a day. Cached stories still work."
    ErrorKind.INVALID_KEY -> "API key problem" to "NewsAPI rejected the API key. Check NEWSAPI_KEY in local.properties."
    ErrorKind.MAX_RESULTS -> "No more results" to "The free plan returns at most 100 results per query."
    ErrorKind.NETWORK -> "You're offline" to "Check your connection and try again."
    ErrorKind.OTHER -> "Something went wrong" to e.message
}

@Composable
fun ErrorState(e: NewsResult.Error, onRetry: () -> Unit) {
    val (title, body) = errorCopy(e)
    val icon = when (e.kind) {
        ErrorKind.RATE_LIMITED -> R.drawable.oct_hourglass_24
        ErrorKind.INVALID_KEY -> R.drawable.oct_lock_24
        ErrorKind.NETWORK -> R.drawable.oct_cloud_offline_24
        else -> R.drawable.oct_alert_24
    }
    StateMessage(icon, title, body, actionLabel = "Try again", onAction = onRetry)
}
