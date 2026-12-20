package com.dwiido.newsapp.ui.theme

import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun Modifier.neu(
    shape: Shape = RoundedCornerShape(16.dp),
    inset: Boolean = false,
    elevation: Dp = 5.dp,
): Modifier = neu(shape, if (inset) 1f else 0f, elevation, outerShadow = !inset)

@Composable
fun Modifier.neu(
    shape: Shape,
    pressed: Float,
    elevation: Dp = 5.dp,
    outerShadow: Boolean = true,
    fill: Boolean = true,
): Modifier {
    val c = LocalNeuColors.current
    return drawWithCache {
        val e = elevation.toPx()
        val path = Path().apply { addOutline(shape.createOutline(size, layoutDirection, this@drawWithCache)) }.asAndroidPath()
        val bg = c.bg.toArgb()
        val outerA = if (outerShadow) 1f else 0f
        val innerA = pressed
        fun paint(shadow: Color, alpha: Float, d: Float, stroke: Boolean) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = bg
            if (stroke) {
                style = Paint.Style.STROKE
                strokeWidth = 2 * e
            }
            setShadowLayer(2 * e, d, d, shadow.copy(alpha = shadow.alpha * alpha).toArgb())
        }
        val outer = if (outerA > 0f) listOf(paint(c.shadowDark, outerA, e, false), paint(c.shadowLight, outerA, -e, false)) else emptyList()
        val inner = if (innerA > 0f) listOf(paint(c.shadowDark, innerA, e, true), paint(c.shadowLight, innerA, -e, true)) else emptyList()
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bg }
        onDrawBehind {
            drawIntoCanvas { canvas ->
                val n = canvas.nativeCanvas
                outer.forEach { n.drawPath(path, it) }
                if (fill) n.drawPath(path, fillPaint)
                if (inner.isNotEmpty()) {
                    n.save()
                    n.clipPath(path)
                    inner.forEach { n.drawPath(path, it) }
                    n.restore()
                }
            }
        }
    }
}

@Composable
fun Modifier.neuAccent(shape: Shape, pressed: Float, elevation: Dp = 4.dp): Modifier {
    val c = LocalNeuColors.current
    val lightTheme = c.bg.luminance() > 0.5f
    return drawWithCache {
        val e = elevation.toPx()
        val h = size.height
        val path = Path().apply { addOutline(shape.createOutline(size, layoutDirection, this@drawWithCache)) }.asAndroidPath()
        val rest = 1f - pressed
        val lit = lerp(c.accent, Color.White, 0.14f)
        val deep = lerp(c.accent, Color.Black, 0.14f)
        fun tilt(x0: Float, y0: Float, colors: IntArray, stops: FloatArray? = null) =
            LinearGradient(x0, y0, x0, y0 + h, colors, stops, Shader.TileMode.CLAMP)
        val body = tilt(0f, 0f, intArrayOf(lerp(lit, deep, pressed).toArgb(), lerp(deep, lit, pressed).toArgb()))
        val drop = if (lightTheme) lerp(c.accent, Color.Black, 0.45f).copy(alpha = 0.45f) else c.shadowDark
        fun outer(shadow: Color, d: Float) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = c.accent.toArgb()
            setShadowLayer(2 * e, d, d, shadow.copy(alpha = shadow.alpha * rest).toArgb())
        }
        val outers = if (rest > 0f) listOf(outer(drop, e), outer(c.shadowLight, -e)) else emptyList()
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = body }
        val rim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.dp.toPx()
            shader = tilt(0f, 0f, intArrayOf(
                Color.White.copy(alpha = 0.35f * rest).toArgb(), Color.Transparent.toArgb(), Color.Black.copy(alpha = 0.18f * rest).toArgb(),
            ), floatArrayOf(0f, 0.5f, 1f))
        }
        val sink = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2 * e
            shader = body
            setShadowLayer(1.5f * e, 0.6f * e, 0.6f * e, Color.Black.copy(alpha = 0.35f * pressed).toArgb())
        }
        onDrawBehind {
            drawIntoCanvas { canvas ->
                val n = canvas.nativeCanvas
                outers.forEach { n.drawPath(path, it) }
                n.drawPath(path, fill)
                n.save()
                n.clipPath(path)
                if (rest > 0f) n.drawPath(path, rim)
                if (pressed > 0f) n.drawPath(path, sink)
                n.restore()
            }
        }
    }
}

@Composable
fun animatedPress(active: Boolean, interaction: MutableInteractionSource): Float {
    val down by interaction.collectIsPressedAsState()
    val v by animateFloatAsState(
        if (active || down) 1f else 0f, tween(220, easing = FastOutSlowInEasing), label = "press",
    )
    return v
}
