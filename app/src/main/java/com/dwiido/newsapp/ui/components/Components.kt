package com.dwiido.newsapp.ui.components

import android.net.Uri
import androidx.compose.foundation.layout.BoxWithConstraints
import com.dwiido.newsapp.data.Article
import androidx.compose.animation.animateColorAsState
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.dwiido.newsapp.ui.theme.DarkNeu
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import com.dwiido.newsapp.ui.theme.animatedPress
import kotlin.math.roundToInt
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.annotation.DrawableRes
import androidx.compose.ui.res.painterResource
import com.dwiido.newsapp.R
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.SubcomposeAsyncImage
import androidx.compose.foundation.Image
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.size.Precision
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.compositionLocalOf
import com.dwiido.newsapp.ui.theme.LocalNeuColors
import com.dwiido.newsapp.ui.theme.Fraunces
import com.dwiido.newsapp.ui.theme.Newsreader
import com.dwiido.newsapp.ui.theme.PlusJakartaSans
import com.dwiido.newsapp.ui.theme.neu
import com.dwiido.newsapp.ui.theme.neuAccent

@Composable
fun NeuIconButton(
    @DrawableRes icon: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean = false,
) {
    val c = LocalNeuColors.current
    val src = remember { MutableInteractionSource() }
    val tint by animateColorAsState(if (active) c.accent else c.text, tween(220), label = "tint")
    Box(
        modifier
            .size(48.dp)
            .neu(CircleShape, animatedPress(active, src), 4.dp)
            .clip(CircleShape)
            .clickable(src, indication = null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(icon), contentDescription, tint = tint, modifier = Modifier.size(24.dp))
    }
}

@Composable
fun CategoryChips(
    categories: List<Pair<String, String>>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalNeuColors.current
    val density = LocalDensity.current
    val scrollState = rememberScrollState()
    val bounds = remember { mutableStateMapOf<String, Pair<Int, Int>>() }
    var viewport by remember { mutableIntStateOf(0) }
    var measured by remember { mutableStateOf(false) }
    val target = bounds[selected]
    val spec: AnimationSpec<Int> =
        if (measured) spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow) else snap()
    val x by animateIntAsState(target?.first ?: 0, spec, label = "chipX")
    val w by animateIntAsState(target?.second ?: 0, spec, label = "chipW")
    LaunchedEffect(target != null) { if (target != null) measured = true }
    LaunchedEffect(selected, target != null) {
        target?.let { (tx, tw) ->
            scrollState.animateScrollTo((tx - (viewport - tw) / 2).coerceIn(0, scrollState.maxValue))
        }
    }
    Row(
        modifier.fillMaxWidth().onSizeChanged { viewport = it.width }
            .horizontalScroll(scrollState).padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Box {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                for ((id, label) in categories) {
                    val sel = id == selected
                    val shape = RoundedCornerShape(24.dp)
                    val tint by animateColorAsState(if (sel) c.accent else c.text, tween(220), label = "tint")
                    Box(
                        Modifier
                            .heightIn(min = 48.dp)
                            .onPlaced { bounds[id] = it.positionInParent().x.roundToInt() to it.size.width }
                            .neu(shape, elevation = 3.dp)
                            .clip(shape)
                            .semantics { this.selected = sel }
                            .clickable(remember { MutableInteractionSource() }, indication = null, role = Role.Tab) { onSelect(id) }
                            .padding(horizontal = 20.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(label, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Transparent, modifier = Modifier.clearAndSetSemantics {})
                        Text(label, fontSize = 14.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium, color = tint)
                    }
                }
            }
            if (target != null) {
                Box(
                    Modifier.offset { IntOffset(x, 0) }
                        .width(with(density) { w.toDp() }).height(48.dp)
                        .neu(RoundedCornerShape(24.dp), 1f, 3.dp, outerShadow = false, fill = false),
                )
            }
        }
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
fun NeuSearchField(value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier) {
    val c = LocalNeuColors.current
    val src = remember { MutableInteractionSource() }
    val focused by src.collectIsFocusedAsState()
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val imeVisible = WindowInsets.isImeVisible
    LaunchedEffect(imeVisible) { if (!imeVisible) focusManager.clearFocus() }
    val pressed by animateFloatAsState(
        if (focused) 1f else 0f, tween(220, easing = FastOutSlowInEasing), label = "searchPress",
    )
    Row(
        modifier.fillMaxWidth().heightIn(min = 52.dp).neu(RoundedCornerShape(26.dp), pressed, 5.dp)
            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) { focusRequester.requestFocus() }
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(R.drawable.oct_search_24), null, tint = c.textSecondary)
        Spacer(Modifier.width(8.dp))
        BasicTextField(
            value, onValueChange, singleLine = true,
            textStyle = TextStyle(color = c.text, fontSize = 16.sp, fontFamily = PlusJakartaSans),
            cursorBrush = SolidColor(c.accent),
            modifier = Modifier.weight(1f).focusRequester(focusRequester),
            interactionSource = src,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            decorationBox = { inner ->
                if (value.isEmpty()) Text("Search", color = c.textSecondary, fontSize = 16.sp)
                inner()
            },
        )
        if (value.isNotEmpty()) {
            Box(
                Modifier.size(48.dp).clip(CircleShape).clickable(role = Role.Button) { onValueChange("") },
                contentAlignment = Alignment.Center,
            ) { Icon(painterResource(R.drawable.oct_x_24), "Clear search", tint = c.textSecondary) }
        }
    }
}

@Composable
fun StateMessage(
    @DrawableRes icon: Int,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: () -> Unit = {},
    lottie: Pair<Int, Int>? = null,
    loopLottie: Boolean = true,
) {
    val c = LocalNeuColors.current
    Column(
        modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (lottie != null) {
            val comp by rememberLottieComposition(LottieCompositionSpec.RawRes(if (c === DarkNeu) lottie.second else lottie.first))
            LottieAnimation(comp, iterations = if (loopLottie) LottieConstants.IterateForever else 1, enableMergePaths = true, modifier = Modifier.size(160.dp))
        } else Icon(painterResource(icon), null, tint = c.accent, modifier = Modifier.size(40.dp))
        Text(title, color = c.text, fontFamily = Fraunces, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        Text(body, color = c.textSecondary, fontFamily = Newsreader, fontSize = 16.sp, lineHeight = 22.sp, textAlign = TextAlign.Center)
        if (actionLabel != null) {
            Spacer(Modifier.height(4.dp))
            NeuButton(actionLabel, onAction)
        }
    }
}

@Composable
fun NeuButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier, filled: Boolean = false) {
    val c = LocalNeuColors.current
    val shape = RoundedCornerShape(24.dp)
    val src = remember { MutableInteractionSource() }
    val press = animatedPress(false, src)
    Box(
        modifier.heightIn(min = 48.dp).then(if (filled) Modifier.neuAccent(shape, press) else Modifier.neu(shape, press, 4.dp)).clip(shape)
            .clickable(src, indication = null, role = Role.Button, onClick = onClick).padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center,
    ) { Text(label, color = if (filled) c.bg else c.accent, fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
}

@Composable
fun ArticleImage(article: Article, modifier: Modifier = Modifier) {
    val c = LocalNeuColors.current
    val url = article.urlToImage
    val icon = @Composable { Icon(painterResource(R.drawable.oct_image_24), null, tint = c.textSecondary) }
    val panel = c.shadowDark.copy(alpha = 0.6f)
    val placeholder = @Composable {
        Box(Modifier.fillMaxSize().background(panel), contentAlignment = Alignment.Center) { icon() }
    }
    val fallback = @Composable {
        BoxWithConstraints(Modifier.fillMaxSize().background(panel), contentAlignment = Alignment.Center) {
            SubcomposeAsyncImage(
                logoUrl(article.url), null,
                Modifier.size(minOf(maxHeight * 0.4f, 48.dp)).clip(RoundedCornerShape(8.dp)),
                error = { icon() },
            )
        }
    }
    val context = LocalPlatformContext.current
    Box(modifier) {
        if (url == null) fallback() else SubcomposeAsyncImage(
            model = remember(url) {
                ImageRequest.Builder(context).data(url).memoryCacheKey(url).placeholderMemoryCacheKey(url)
                    .precision(Precision.EXACT)
                    .build()
            },
            contentDescription = null, contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            loading = { state ->
                val cached = state.painter
                if (cached != null) Image(cached, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) else placeholder()
            },
            error = { fallback() },
        )
    }
}

val LocalSharedTransition = compositionLocalOf<SharedTransitionScope?> { null }
val LocalNavAnimation = compositionLocalOf<AnimatedVisibilityScope?> { null }
val LocalHeroEnabled = compositionLocalOf { false }

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.heroImage(url: String, enabled: Boolean = true): Modifier {
    val shared = LocalSharedTransition.current
    val anim = LocalNavAnimation.current
    if (!enabled || shared == null || anim == null) return this
    val on = LocalHeroEnabled.current
    val config = remember(on) {
        object : SharedTransitionScope.SharedContentConfig {
            override val SharedTransitionScope.SharedContentState.isEnabled: Boolean get() = on
        }
    }
    return with(shared) { this@heroImage.sharedElement(rememberSharedContentState("image-$url", config), anim) }
}

@Composable
private fun Block(modifier: Modifier) {
    Box(modifier.clip(RoundedCornerShape(10.dp)).background(LocalNeuColors.current.shadowDark.copy(alpha = 0.6f)))
}

@Composable
fun Skeleton() {
    Column(Modifier.padding(horizontal = 20.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Block(Modifier.fillMaxWidth().height(180.dp))
            Block(Modifier.width(140.dp).height(14.dp))
            Block(Modifier.fillMaxWidth().height(20.dp))
            Block(Modifier.fillMaxWidth(0.7f).height(20.dp))
        }
        repeat(4) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Block(Modifier.size(64.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Block(Modifier.width(100.dp).height(12.dp))
                    Block(Modifier.fillMaxWidth().height(16.dp))
                    Block(Modifier.fillMaxWidth(0.6f).height(16.dp))
                }
            }
        }
    }
}

@Composable
fun CompactCardSkeleton() {
    val shape = RoundedCornerShape(24.dp)
    Column(Modifier.width(220.dp).neu(shape).padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Block(Modifier.fillMaxWidth().height(112.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Block(Modifier.size(16.dp))
            Block(Modifier.width(72.dp).height(16.dp))
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Block(Modifier.fillMaxWidth().height(16.dp))
            Block(Modifier.fillMaxWidth().height(16.dp))
            Block(Modifier.fillMaxWidth(0.6f).height(16.dp))
        }
    }
}

internal fun logoUrl(articleUrl: String) =
    Uri.parse(articleUrl).host?.removePrefix("www.")?.let { "https://www.google.com/s2/favicons?domain=$it&sz=128" }
