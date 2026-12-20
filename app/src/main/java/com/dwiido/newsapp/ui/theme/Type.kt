@file:OptIn(ExperimentalTextApi::class)

package com.dwiido.newsapp.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.dwiido.newsapp.R

val Fraunces = FontFamily(
    listOf(600, 700).map { w ->
        Font(
            R.font.fraunces, FontWeight(w),
            variationSettings = FontVariation.Settings(
                FontVariation.weight(w), FontVariation.Setting("SOFT", 100f), FontVariation.Setting("opsz", 36f),
            ),
        )
    },
)

val PlusJakartaSans = FontFamily(
    listOf(400, 500, 600, 700).map { w ->
        Font(R.font.plus_jakarta_sans, FontWeight(w), variationSettings = FontVariation.Settings(FontVariation.weight(w)))
    },
)

val Newsreader = FontFamily(
    listOf(400, 500).map { w ->
        Font(
            R.font.newsreader, FontWeight(w),
            variationSettings = FontVariation.Settings(FontVariation.weight(w), FontVariation.Setting("opsz", 16f)),
        )
    },
)

val NewsTypography = Typography().let { it.copy(bodyLarge = it.bodyLarge.copy(fontFamily = PlusJakartaSans)) }
