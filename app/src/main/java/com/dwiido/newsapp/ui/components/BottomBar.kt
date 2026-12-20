package com.dwiido.newsapp.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.res.painterResource
import com.dwiido.newsapp.R
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.dwiido.newsapp.ui.theme.LocalNeuColors
import com.dwiido.newsapp.ui.theme.neu

private class Tab(val route: String, val label: String, val icon: Int, val filled: Int)

private val tabs = listOf(
    Tab("home", "Home", R.drawable.oct_home_24, R.drawable.oct_home_fill_24),
    Tab("search", "Search", R.drawable.oct_search_24, R.drawable.oct_search_fill_24),
    Tab("saved", "Saved", R.drawable.oct_bookmark_24, R.drawable.oct_bookmark_fill_24),
)

private val Slot = 56.dp
private val TabSlot = 72.dp

val BottomBarSpace = 104.dp

@Composable
fun BottomBar(currentRoute: String?, modifier: Modifier = Modifier, onNavigate: (String) -> Unit) {
    val c = LocalNeuColors.current
    val last = remember { intArrayOf(0) }
    tabs.indexOfFirst { it.route == currentRoute }.takeIf { it >= 0 }?.let { last[0] = it }
    Box(modifier.padding(vertical = 12.dp).neu(RoundedCornerShape(percent = 50)).padding(8.dp)) {
        val x by animateDpAsState(
            TabSlot * last[0] + (TabSlot - Slot) / 2,
            spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow), label = "indicator",
        )
        Box(Modifier.offset(x = x).size(Slot).neu(CircleShape, inset = true, elevation = 4.dp))
        Row(Modifier.width(TabSlot * tabs.size)) {
            for (tab in tabs) {
                val active = tab.route == currentRoute
                val tint by animateColorAsState(if (active) c.accent else c.text, tween(220), label = "tint")
                Box(
                    Modifier.width(TabSlot).height(Slot)
                        .semantics(mergeDescendants = true) { selected = active }
                        .clickable(remember { MutableInteractionSource() }, indication = null, role = Role.Tab) { onNavigate(tab.route) },
                    contentAlignment = Alignment.Center,
                ) {
                    Crossfade(active, animationSpec = tween(220), label = "icon") { on ->
                        Icon(painterResource(if (on) tab.filled else tab.icon), tab.label, tint = tint)
                    }
                }
            }
        }
    }
}
