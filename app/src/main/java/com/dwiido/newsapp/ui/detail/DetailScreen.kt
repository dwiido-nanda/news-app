package com.dwiido.newsapp.ui.detail

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import com.dwiido.newsapp.R
import com.dwiido.newsapp.ui.home.NewsCategories
import com.dwiido.newsapp.ui.components.heroImage
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dwiido.newsapp.data.Article
import com.dwiido.newsapp.ui.components.ArticleImage
import com.dwiido.newsapp.ui.components.CompactCard
import com.dwiido.newsapp.ui.components.CompactCardSkeleton
import com.dwiido.newsapp.ui.components.SourceLogo
import com.dwiido.newsapp.ui.components.NeuButton
import com.dwiido.newsapp.ui.components.NeuIconButton
import com.dwiido.newsapp.ui.components.cleanContent
import com.dwiido.newsapp.ui.components.meta
import com.dwiido.newsapp.ui.components.readMinutes
import com.dwiido.newsapp.ui.components.relativeTime
import com.dwiido.newsapp.ui.theme.LocalNeuColors
import com.dwiido.newsapp.ui.theme.Fraunces
import com.dwiido.newsapp.ui.theme.Newsreader
import com.dwiido.newsapp.ui.theme.neu

@Composable
fun DetailScreen(
    article: Article,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onBack: () -> Unit,
    onReadFull: () -> Unit,
    more: List<Article>?,
    onOpen: (Article) -> Unit,
) {
    val c = LocalNeuColors.current
    val ctx = LocalContext.current
    val buttonSpace = 88.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Box(Modifier.fillMaxSize()) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 8.dp, bottom = buttonSpace),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
    Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            NeuIconButton(R.drawable.oct_arrow_left_24, "Back", onBack)
            Spacer(Modifier.weight(1f))
            NeuIconButton(R.drawable.oct_share_android_24, "Share article", {
                val send = Intent(Intent.ACTION_SEND).setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, "${article.title}\n${article.url}")
                ctx.startActivity(Intent.createChooser(send, null))
            })
            NeuIconButton(
                if (isSaved) R.drawable.oct_bookmark_fill_24 else R.drawable.oct_bookmark_24,
                if (isSaved) "Remove bookmark" else "Save bookmark", onToggleSave, active = isSaved,
            )
        }
        ArticleImage(article, Modifier.heroImage(article.url).fillMaxWidth().height(200.dp).clip(RoundedCornerShape(16.dp)))
        NewsCategories.firstOrNull { it.first == article.category }?.let { (_, label) ->
            Box(Modifier.neu(RoundedCornerShape(16.dp), elevation = 3.dp).padding(horizontal = 12.dp, vertical = 6.dp)) {
                Text(label, color = c.accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Text(article.title, color = c.text, fontFamily = Fraunces, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SourceLogo(article)
            Text(
                meta(
                    article.author?.takeIf { it.isNotBlank() }?.let { "By $it" }.orEmpty(),
                    article.source.name, relativeTime(article.publishedAt), "${readMinutes(article)} min read",
                ), color = c.textSecondary, fontSize = 13.sp)
        }
        val description = cleanContent(article.description)
        if (description.isNotEmpty()) Text(description, color = c.text, fontFamily = Newsreader, fontSize = 18.sp, lineHeight = 24.sp)
        cleanContent(article.content).takeIf { it.isNotEmpty() && it != description }
            ?.let { Text(it, color = c.textSecondary, fontFamily = Newsreader, fontSize = 17.sp, lineHeight = 26.sp) }
    }
    AnimatedVisibility(more == null || more.isNotEmpty(), enter = fadeIn(tween(300)), exit = ExitTransition.None) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            "More from ${article.source.name}", color = c.text, fontFamily = Fraunces, fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 20.dp),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            userScrollEnabled = more != null,
        ) {
            if (more == null) items(3) { CompactCardSkeleton() }
            else items(more, key = { it.url }) { CompactCard(it, onClick = { onOpen(it) }) }
        }
    }
    }
    }
    Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp)) {
        NeuButton("Read full story", onReadFull, Modifier.fillMaxWidth(), filled = true)
    }
    }
}
