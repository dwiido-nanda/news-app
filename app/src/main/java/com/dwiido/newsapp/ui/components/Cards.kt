package com.dwiido.newsapp.ui.components

import androidx.compose.foundation.clickable
import coil3.compose.AsyncImage
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import com.dwiido.newsapp.R
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dwiido.newsapp.data.Article
import com.dwiido.newsapp.ui.theme.LocalNeuColors
import com.dwiido.newsapp.ui.theme.Fraunces
import com.dwiido.newsapp.ui.theme.neu

@Composable
fun ArticleCard(article: Article, saved: Boolean, onClick: () -> Unit, onToggleSave: () -> Unit) {
    val c = LocalNeuColors.current
    val shape = RoundedCornerShape(24.dp)
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)
            .neu(shape).clip(shape).clickable(onClick = onClick).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ArticleImage(article, Modifier.heroImage(article.url).size(64.dp).clip(RoundedCornerShape(12.dp)))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SourceLogo(article)
                Text(meta(article.source.name, relativeTime(article.publishedAt)), color = c.textSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Text(article.title, color = c.text, fontFamily = Fraunces, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        NeuIconButton(
            if (saved) R.drawable.oct_bookmark_fill_24 else R.drawable.oct_bookmark_24,
            if (saved) "Remove bookmark" else "Save bookmark", onToggleSave, active = saved,
        )
    }
}

@Composable
fun FeaturedCard(
    article: Article,
    saved: Boolean,
    onClick: () -> Unit,
    onToggleSave: () -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
    hero: Boolean = true,
) {
    val c = LocalNeuColors.current
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier
            .neu(shape).clip(shape).clickable(onClick = onClick).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ArticleImage(article, Modifier.heroImage(article.url, hero).fillMaxWidth().height(180.dp).clip(RoundedCornerShape(12.dp)))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SourceLogo(article)
            Text(
                meta(article.source.name, relativeTime(article.publishedAt), "${readMinutes(article)} min read"),
                color = c.textSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            NeuIconButton(
                if (saved) R.drawable.oct_bookmark_fill_24 else R.drawable.oct_bookmark_24,
                if (saved) "Remove bookmark" else "Save bookmark", onToggleSave, active = saved,
            )
        }
        Text(article.title, color = c.text, fontFamily = Fraunces, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, minLines = 3, maxLines = 3, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun CompactCard(article: Article, onClick: () -> Unit) {
    val c = LocalNeuColors.current
    val shape = RoundedCornerShape(24.dp)
    Column(
        Modifier.width(220.dp).neu(shape).clip(shape).clickable(onClick = onClick).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ArticleImage(article, Modifier.heroImage(article.url).fillMaxWidth().height(112.dp).clip(RoundedCornerShape(12.dp)))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SourceLogo(article)
            Text(relativeTime(article.publishedAt), color = c.textSecondary, fontSize = 12.sp, maxLines = 1)
        }
        Text(article.title, color = c.text, fontFamily = Fraunces, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, minLines = 3, maxLines = 3, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun SourceLogo(article: Article) {
    AsyncImage(logoUrl(article.url), article.source.name, Modifier.size(16.dp).clip(RoundedCornerShape(4.dp)))
}
