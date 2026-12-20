package com.dwiido.newsapp.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class NeuColors(
    val bg: Color,
    val text: Color,
    val textSecondary: Color,
    val accent: Color,
    val shadowDark: Color,
    val shadowLight: Color,
)

val LightNeu = NeuColors(
    Color(0xFFE4E8EE), Color(0xFF262B36), Color(0xFF5A6272),
    Color(0xFFAD4410), Color(0xFFC3C9D3), Color(0xFFFFFFFF),
)
val DarkNeu = NeuColors(
    Color(0xFF2A2E36), Color(0xFFE6E8EC), Color(0xFFA7AEBB),
    Color(0xFFFF8C52), Color(0xFF1E2127), Color(0xFF363B45),
)

val LocalNeuColors = staticCompositionLocalOf { LightNeu }
