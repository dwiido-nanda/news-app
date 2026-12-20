package com.dwiido.newsapp.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Composable
fun NewsTheme(dark: Boolean, content: @Composable () -> Unit) {
    val c = if (dark) DarkNeu else LightNeu
    val scheme = (if (dark) darkColorScheme() else lightColorScheme()).copy(
        background = c.bg, surface = c.bg, onBackground = c.text, onSurface = c.text,
        primary = c.accent, surfaceContainer = c.bg, surfaceContainerHigh = c.bg,
    )
    val view = LocalView.current
    SideEffect {
        (view.context as? Activity)?.window?.let {
            val ctl = WindowCompat.getInsetsController(it, view)
            ctl.isAppearanceLightStatusBars = !dark
            ctl.isAppearanceLightNavigationBars = !dark
        }
    }
    CompositionLocalProvider(LocalNeuColors provides c) {
        MaterialTheme(colorScheme = scheme, typography = NewsTypography, content = content)
    }
}
