package com.dwiido.newsapp.ui.web

import android.annotation.SuppressLint
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.dwiido.newsapp.R
import com.dwiido.newsapp.ui.components.NeuIconButton
import com.dwiido.newsapp.ui.theme.LocalNeuColors

private fun hostOf(url: String?) = url?.let { Uri.parse(it).host }.orEmpty().removePrefix("www.")

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebScreen(url: String, onClose: () -> Unit) {
    val c = LocalNeuColors.current
    var web by remember { mutableStateOf<WebView?>(null) }
    var loadPct by remember { mutableIntStateOf(0) }
    var host by remember { mutableStateOf(hostOf(url)) }
    var hasHistory by remember { mutableStateOf(false) }
    BackHandler(enabled = hasHistory) { web?.goBack() }
    Column(Modifier.fillMaxSize().background(c.bg)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            NeuIconButton(R.drawable.oct_sync_24, "Reload page", { web?.reload() })
            Text(
                host, color = c.textSecondary, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center, modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
            )
            NeuIconButton(R.drawable.oct_x_24, "Close page", onClose)
        }
        Box(Modifier.fillMaxWidth().height(2.dp)) {
            if (loadPct in 1..99) Box(Modifier.fillMaxWidth(loadPct / 100f).fillMaxHeight().background(c.accent))
        }
        val bg = c.bg.toArgb()
        val startUrl = url
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    setBackgroundColor(bg)
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                    webViewClient = object : WebViewClient() {
                        override fun doUpdateVisitedHistory(view: WebView?, url: String?, isReload: Boolean) {
                            host = hostOf(url)
                            hasHistory = view?.canGoBack() == true
                        }
                    }
                    webChromeClient = object : WebChromeClient() {
                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                            loadPct = newProgress
                        }
                    }
                    loadUrl(startUrl)
                    web = this
                }
            },
            onRelease = { it.destroy() },
            modifier = Modifier.weight(1f).fillMaxWidth().navigationBarsPadding(),
        )
    }
}
