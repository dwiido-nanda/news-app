package com.dwiido.newsapp.ui.search

import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dwiido.newsapp.data.Article
import com.dwiido.newsapp.ui.components.ArticleCard
import com.dwiido.newsapp.ui.components.CategoryChips
import com.dwiido.newsapp.ui.components.ErrorState
import com.dwiido.newsapp.ui.components.NeuButton
import com.dwiido.newsapp.ui.components.NeuSearchField
import com.dwiido.newsapp.ui.components.Skeleton
import com.dwiido.newsapp.ui.components.StateMessage
import com.dwiido.newsapp.ui.components.errorCopy
import com.dwiido.newsapp.ui.theme.LocalNeuColors
import com.dwiido.newsapp.ui.theme.Fraunces

private val sorts = listOf("publishedAt" to "Newest", "relevancy" to "Relevant", "popularity" to "Popular")

@Composable
fun SearchScreen(
    vm: SearchViewModel,
    savedUrls: Set<String>,
    onOpen: (Article) -> Unit,
    onToggleSave: (Article) -> Unit,
) {
    val c = LocalNeuColors.current
    val s by vm.state.collectAsState()
    Column(Modifier.fillMaxSize()) {
        Text("Search", color = c.text, fontFamily = Fraunces, fontSize = 26.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 20.dp, top = 8.dp, bottom = 12.dp))
        NeuSearchField(s.query, vm::onQuery, Modifier.padding(horizontal = 20.dp, vertical = 4.dp))
        val searching = s.query.trim().length >= 2
        if (searching) CategoryChips(sorts, s.sortBy, vm::onSort)
        val bottomSpace = BottomBarSpace + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val browsing = !searching && s.browse.isNotEmpty()
        val message = !browsing && (s.articles.isEmpty() || !searching) && !s.loading
        LazyColumn(Modifier.fillMaxSize(), contentPadding = if (message) PaddingValues() else PaddingValues(top = 12.dp, bottom = bottomSpace), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (browsing) {
                item { Text("Latest news", color = c.textSecondary, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) }
                items(s.browse, key = { "b" + it.url }) { a ->
                    ArticleCard(a, a.url in savedUrls, { onOpen(a) }, { onToggleSave(a) })
                }
            } else if (s.articles.isEmpty() || !searching) {
                item {
                    val err = s.error
                    if (s.loading) Skeleton()
                    else Box(Modifier.fillParentMaxSize().padding(bottom = bottomSpace), contentAlignment = Alignment.Center) {
                        when {
                            err != null -> ErrorState(err, vm::retry)
                            s.searched -> StateMessage(R.drawable.oct_circle_slash_24, "No stories match \"${s.query.trim()}\"", "Try different words or another sort order.", lottie = R.raw.lottie_search_light to R.raw.lottie_search_dark)
                            else -> StateMessage(R.drawable.oct_search_24, "Search the world's news", "Results come from the last 30 days, in English.", lottie = R.raw.lottie_search_light to R.raw.lottie_search_dark)
                        }
                    }
                }
            } else {
                items(s.articles, key = { it.url }) { a ->
                    ArticleCard(a, a.url in savedUrls, { onOpen(a) }, { onToggleSave(a) })
                }
                s.error?.let { e -> item { Text(errorCopy(e).second, color = c.textSecondary, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 20.dp)) } }
                if (s.canLoadMore) item {
                    Row(Modifier.fillMaxWidth().padding(20.dp), horizontalArrangement = Arrangement.Center) {
                        NeuButton(if (s.loadingMore) "Loading…" else "Load more", vm::loadMore)
                    }
                }
            }
        }
    }
}
