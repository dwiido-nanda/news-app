package com.dwiido.newsapp.ui.home

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.util.lerp
import kotlin.math.absoluteValue
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import com.dwiido.newsapp.ui.components.BottomBarSpace
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.dwiido.newsapp.R
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dwiido.newsapp.data.Article
import com.dwiido.newsapp.ui.components.ArticleCard
import com.dwiido.newsapp.ui.components.CategoryChips
import com.dwiido.newsapp.ui.components.ErrorState
import com.dwiido.newsapp.ui.components.errorCopy
import com.dwiido.newsapp.ui.components.FeaturedCard
import com.dwiido.newsapp.ui.components.NeuButton
import com.dwiido.newsapp.ui.components.NeuIconButton
import com.dwiido.newsapp.ui.components.Skeleton
import com.dwiido.newsapp.ui.components.StateMessage
import com.dwiido.newsapp.ui.theme.LocalNeuColors
import com.dwiido.newsapp.ui.theme.Fraunces
import java.time.LocalDate
import java.time.format.DateTimeFormatter

val NewsCategories = listOf(
    "general" to "Top", "business" to "Business", "technology" to "Technology", "science" to "Science",
    "health" to "Health", "sports" to "Sports", "entertainment" to "Entertainment",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    vm: HomeViewModel,
    savedUrls: Set<String>,
    dark: Boolean,
    onToggleTheme: () -> Unit,
    onOpen: (Article) -> Unit,
    onToggleSave: (Article) -> Unit,
) {
    val c = LocalNeuColors.current
    val s by vm.state.collectAsState()
    val featuredCount = s.articles.take(5).size
    val endless = featuredCount > 1
    val start = if (endless) 5_000 - 5_000 % featuredCount else 0
    val pagerState = rememberPagerState(initialPage = start) { if (endless) 10_000 else featuredCount }
    var shownKey by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(s.category, start) {
        val key = "${s.category}:$start"
        if (key != shownKey) { pagerState.scrollToPage(start); shownKey = key }
    }
    val dragged by pagerState.interactionSource.collectIsDraggedAsState()
    var touching by remember { mutableStateOf(false) }
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val resumed = lifecycleState.isAtLeast(Lifecycle.State.RESUMED)
    LaunchedEffect(pagerState.settledPage, dragged, touching, resumed, featuredCount) {
        if (dragged || touching || !resumed || featuredCount < 2) return@LaunchedEffect
        delay(4000)
        pagerState.animateScrollToPage(pagerState.currentPage + 1, animationSpec = tween(500, easing = FastOutSlowInEasing))
    }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM")), color = c.textSecondary, fontSize = 14.sp)
                Text("Today's brief", color = c.text, fontFamily = Fraunces, fontSize = 26.sp, fontWeight = FontWeight.SemiBold)
            }
            NeuIconButton(
                if (dark) R.drawable.oct_sun_24 else R.drawable.oct_moon_24,
                if (dark) "Switch to light theme" else "Switch to dark theme", onToggleTheme,
            )
        }
        CategoryChips(NewsCategories, s.category, vm::select)
        val status = when {
            s.offline -> "Offline — showing saved results"
            s.savedAt > 0 && s.articles.isNotEmpty() -> {
                val m = (System.currentTimeMillis() - s.savedAt) / 60000
                if (m < 1) "Updated just now" else "Updated $m min ago"
            }
            else -> null
        }
        val bottomSpace = BottomBarSpace + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val message = s.articles.isEmpty() && !s.loading
        PullToRefreshBox(s.refreshing, vm::refresh, Modifier.weight(1f)) {
            LazyColumn(Modifier.fillMaxSize(), contentPadding = if (message) PaddingValues() else PaddingValues(top = 4.dp, bottom = bottomSpace), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (s.articles.isEmpty()) {
                    item {
                        val err = s.error
                        when {
                            s.loading -> Skeleton()
                            else -> Box(Modifier.fillParentMaxSize().padding(bottom = bottomSpace), contentAlignment = Alignment.Center) {
                                if (err != null) ErrorState(err, vm::refresh)
                                else StateMessage(R.drawable.oct_inbox_24, "No stories", "Nothing to show for this category yet.")
                            }
                        }
                    }
                } else {
                    if (status != null) item(key = "status") {
                        Text(status, color = c.textSecondary, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp))
                    }
                    item(key = "featured") {
                        val featured = s.articles.take(5)
                        Column {
                            HorizontalPager(
                                state = pagerState,
                                modifier = Modifier.pointerInput(Unit) {
                                    awaitEachGesture {
                                        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                        touching = true
                                        waitForUpOrCancellation(PointerEventPass.Initial)
                                        touching = false
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 32.dp),
                                pageSpacing = 16.dp,
                            ) { i ->
                                featured.getOrNull(if (endless) i % featuredCount else i)?.let { a ->
                                    FeaturedCard(
                                        a, a.url in savedUrls, { onOpen(a) }, { onToggleSave(a) },
                                        Modifier.fillMaxWidth().padding(vertical = 16.dp).graphicsLayer {
                                            val offset = i - pagerState.currentPage - pagerState.currentPageOffsetFraction
                                            val scale = lerp(1f, 0.92f, offset.absoluteValue.coerceIn(0f, 1f))
                                            scaleX = scale; scaleY = scale
                                            transformOrigin = TransformOrigin(if (offset > 0) 0f else 1f, 0.5f)
                                        },
                                        hero = i == pagerState.currentPage,
                                    )
                                }
                            }
                            if (featured.size > 1) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)) {
                                    repeat(featured.size) { i -> Dot(i == pagerState.currentPage % featured.size) }
                                }
                            }
                        }
                    }
                    items(s.articles.drop(5), key = { it.url }) { a ->
                        ArticleCard(a, a.url in savedUrls, { onOpen(a) }, { onToggleSave(a) })
                    }
                    s.error?.let { e -> item { Text(errorCopy(e).second, color = c.textSecondary, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 20.dp)) } }
                    if (s.canLoadMore) item(key = "more") {
                        Row(Modifier.fillMaxWidth().padding(20.dp), horizontalArrangement = Arrangement.Center) {
                            if (s.error != null && !s.loadingMore) NeuButton("Try again", vm::loadMore)
                            else {
                                LaunchedEffect(s.page) { vm.loadMore() }
                                CircularProgressIndicator(Modifier.size(24.dp), color = c.accent, strokeWidth = 2.dp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Dot(active: Boolean) {
    val c = LocalNeuColors.current
    val w by animateDpAsState(if (active) 18.dp else 6.dp, label = "dot")
    Box(
        Modifier.width(w).height(6.dp).clip(CircleShape)
            .background(if (active) c.accent else c.textSecondary.copy(alpha = 0.4f)),
    )
}
