package com.dwiido.newsapp.ui.saved

import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import com.dwiido.newsapp.ui.components.BottomBarSpace
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.dwiido.newsapp.R
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dwiido.newsapp.data.Article
import com.dwiido.newsapp.ui.components.ArticleCard
import com.dwiido.newsapp.ui.components.CategoryChips
import com.dwiido.newsapp.ui.home.NewsCategories
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.dwiido.newsapp.ui.components.StateMessage
import com.dwiido.newsapp.ui.theme.LocalNeuColors
import com.dwiido.newsapp.ui.theme.Fraunces

private const val ALL = "all"
private const val OTHER = "other"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedScreen(bookmarks: List<Article>, onOpen: (Article) -> Unit, onToggle: (Article) -> Unit) {
    val c = LocalNeuColors.current
    Column(Modifier.fillMaxSize()) {
        Text("Saved", color = c.text, fontFamily = Fraunces, fontSize = 26.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 20.dp, top = 8.dp, bottom = 12.dp))
        if (bookmarks.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(bottom = BottomBarSpace + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()), contentAlignment = Alignment.Center) {
                StateMessage(R.drawable.oct_bookmark_24, "Nothing saved yet", "Tap the bookmark on any story to read it later, even offline.", lottie = R.raw.lottie_nodata_light to R.raw.lottie_nodata_dark, loopLottie = false)
            }
            return@Column
        }
        val known = NewsCategories.map { it.first }.toSet()
        val chips = listOf(ALL to "All") +
            NewsCategories.filter { (id, _) -> bookmarks.any { it.category == id } } +
            (if (bookmarks.any { it.category !in known }) listOf(OTHER to "Other") else emptyList())
        var picked by rememberSaveable { mutableStateOf(ALL) }
        val selected = if (chips.any { it.first == picked }) picked else ALL
        val shown = when (selected) {
            ALL -> bookmarks
            OTHER -> bookmarks.filter { it.category !in known }
            else -> bookmarks.filter { it.category == selected }
        }
        CategoryChips(chips, selected, { picked = it })
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(top = 4.dp, bottom = BottomBarSpace + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding())) {
            items(shown, key = { it.url }) { a ->
                val state = rememberSwipeToDismissBoxState(confirmValueChange = {
                    if (it != SwipeToDismissBoxValue.Settled) onToggle(a)
                    it != SwipeToDismissBoxValue.Settled
                })
                SwipeToDismissBox(state, backgroundContent = { Box(Modifier.fillMaxSize()) }) {
                    ArticleCard(a, saved = true, onClick = { onOpen(a) }, onToggleSave = { onToggle(a) })
                }
            }
        }
    }
}
