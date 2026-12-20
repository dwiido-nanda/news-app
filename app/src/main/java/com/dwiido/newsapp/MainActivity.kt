@file:OptIn(androidx.compose.animation.ExperimentalSharedTransitionApi::class)

package com.dwiido.newsapp

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.dwiido.newsapp.ui.components.LocalNavAnimation
import com.dwiido.newsapp.ui.components.LocalHeroEnabled
import androidx.compose.runtime.DisposableEffect
import com.dwiido.newsapp.ui.components.LocalSharedTransition
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.ui.unit.IntOffset
import androidx.navigation.NavBackStackEntry
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.Alignment
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.dwiido.newsapp.data.Article
import com.dwiido.newsapp.data.NewsResult
import com.dwiido.newsapp.ui.components.BottomBar
import com.dwiido.newsapp.ui.detail.DetailScreen
import com.dwiido.newsapp.ui.web.WebScreen
import com.dwiido.newsapp.ui.home.HomeScreen
import com.dwiido.newsapp.ui.home.HomeViewModel
import com.dwiido.newsapp.ui.saved.SavedScreen
import com.dwiido.newsapp.ui.search.SearchScreen
import com.dwiido.newsapp.ui.search.SearchViewModel
import com.dwiido.newsapp.ui.theme.LocalNeuColors
import com.dwiido.newsapp.ui.theme.NewsTheme

fun tabIndex(route: String?) = listOf("home", "search", "saved").indexOf(route)

private val slideSpec = tween<IntOffset>(300, easing = FastOutSlowInEasing)
private typealias Scope = AnimatedContentTransitionScope<NavBackStackEntry>

private fun Scope.towardsRight() = tabIndex(targetState.destination.route) < tabIndex(initialState.destination.route)

private fun Scope.touchesDetail() = targetState.destination.route == "detail" || initialState.destination.route == "detail"

private const val SHEET_MS = 350
private val sheetSpec = tween<IntOffset>(SHEET_MS, easing = FastOutSlowInEasing)

private fun Scope.slideEnter(): EnterTransition = when {
    targetState.destination.route == "web" -> slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Up, sheetSpec)
    initialState.destination.route == "web" -> EnterTransition.None
    touchesDetail() -> fadeIn(tween(300))
    else -> slideIntoContainer(
        if (towardsRight()) AnimatedContentTransitionScope.SlideDirection.Right else AnimatedContentTransitionScope.SlideDirection.Left,
        slideSpec,
    ) + fadeIn(tween(300))
}

private fun Scope.slideExit(): ExitTransition = when {
    targetState.destination.route == "web" -> fadeOut(tween(SHEET_MS), targetAlpha = 1f)
    initialState.destination.route == "web" -> slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Down, sheetSpec)
    touchesDetail() -> fadeOut(tween(200))
    else -> slideOutOfContainer(
        if (towardsRight()) AnimatedContentTransitionScope.SlideDirection.Right else AnimatedContentTransitionScope.SlideDirection.Left,
        slideSpec,
    ) + fadeOut(tween(200))
}

@Composable
private fun AnimatedVisibilityScope.Hero(content: @Composable () -> Unit) =
    CompositionLocalProvider(LocalNavAnimation provides this, content = content)

class SelectionViewModel : ViewModel() {
    var selected: Article? by mutableStateOf(null)
}

class MainActivity : ComponentActivity() {
    private val homeVm: HomeViewModel by viewModels { HomeViewModel.Factory }
    private val searchVm: SearchViewModel by viewModels { SearchViewModel.Factory }
    private val selection: SelectionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as NewsApplication).container
        setContent {
            val prefs = container.prefs
            var darkPref by remember { mutableStateOf(if (prefs.contains("dark")) prefs.getBoolean("dark", false) else null) }
            val dark = darkPref ?: isSystemInDarkTheme()
            NewsTheme(dark) {
                val nav = rememberNavController()
                val route = nav.currentBackStackEntryAsState().value?.destination?.route
                val saved by container.bookmarks.bookmarks.collectAsState()
                val savedUrls = saved.mapTo(HashSet()) { it.url }
                var heroOn by remember { mutableStateOf(false) }
                val open = { a: Article -> heroOn = true; selection.selected = a; nav.navigate("detail") { launchSingleTop = true } }
                val openNext = { a: Article ->
                    selection.selected = a
                    nav.navigate("detail") { popUpTo("detail") { inclusive = true } }
                }
                Box(
                    Modifier.fillMaxSize().background(LocalNeuColors.current.bg)
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)),
                ) {
                    SharedTransitionLayout(Modifier.fillMaxSize()) {
                    CompositionLocalProvider(LocalSharedTransition provides this, LocalHeroEnabled provides heroOn) {
                    NavHost(
                        nav, startDestination = "home", modifier = Modifier.fillMaxSize(),
                        enterTransition = { slideEnter() }, popEnterTransition = { slideEnter() },
                        exitTransition = { slideExit() }, popExitTransition = { slideExit() },
                    ) {
                        composable("home") { Hero {
                            HomeScreen(
                                homeVm, savedUrls, dark,
                                onToggleTheme = {
                                    darkPref = !dark
                                    prefs.edit().putBoolean("dark", !dark).apply()
                                },
                                onOpen = open,
                                onToggleSave = container.bookmarks::toggle,
                            )
                        } }
                        composable("search") { Hero { SearchScreen(searchVm, savedUrls, open, container.bookmarks::toggle) } }
                        composable("saved") { Hero { SavedScreen(saved, open, container.bookmarks::toggle) } }
                        composable("detail") { Hero {
                            DisposableEffect(Unit) {
                                onDispose { if (runCatching { nav.getBackStackEntry("detail") }.isFailure) heroOn = false }
                            }
                            val a = remember { selection.selected }
                            if (a == null) LaunchedEffect(Unit) { nav.popBackStack() }
                            else {
                                val more by produceState<List<Article>?>(emptyList(), a.url) {
                                    val domain = Uri.parse(a.url).host?.removePrefix("www.") ?: return@produceState
                                    val repo = container.repository
                                    if (repo.publisherHadMore(domain, a.url)) value = null
                                    val r = repo.fromPublisher(domain)
                                    value = (r as? NewsResult.Success)?.articles.orEmpty().filter { it.url != a.url }
                                }
                                DetailScreen(
                                    a, a.url in savedUrls, { container.bookmarks.toggle(a) }, { nav.popBackStack() },
                                    onReadFull = { nav.navigate("web") { launchSingleTop = true } },
                                    more = more, onOpen = openNext,
                                )
                            }
                        } }
                        composable("web") {
                            val a = selection.selected
                            if (a == null) LaunchedEffect(Unit) { nav.popBackStack() }
                            else WebScreen(a.url, onClose = { nav.popBackStack() })
                        }
                    }
                    }
                    }
                    if (route != "detail" && route != "web") BottomBar(
                        route,
                        Modifier.align(Alignment.BottomCenter).windowInsetsPadding(WindowInsets.navigationBars),
                    ) { target ->
                        nav.navigate(target) {
                            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            }
        }
    }
}
