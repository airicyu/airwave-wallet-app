package com.airwave.wallet.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp

/**
 * The web send-status mark. A faint ring stays still. Three strokes trace that ring:
 * each dash grows, then its tail chases the head, and the whole stroke turns once every 4s.
 * Same timings as the SVG in the web wallet. It does not draw a title.
 */
@Composable
fun SendAurora(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition()
    val spin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4_000, easing = LinearEasing)),
    )
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2_400, easing = LinearEasing), RepeatMode.Restart),
    )
    Canvas(modifier.size(112.dp)) {
        val unit = size.minDimension / 24f
        val radius = 9.5f * unit
        val width = 3f * unit
        drawCircle(
            Purple.copy(alpha = 0.18f),
            radius,
            center,
            style = Stroke(width = width),
        )
        fun trace(color: Color, dash: Float, offset: Float) {
            if (dash <= 0f) return
            rotate(spin, center) {
                drawCircle(
                    color,
                    radius,
                    center,
                    style = Stroke(
                        width = width,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(dash * unit, 150f * unit),
                            offset * unit,
                        ),
                    ),
                )
            }
        }
        val offset = key(phase, 0f, -16f, -59f)
        trace(Purple, key(phase, 0f, 58f, 58f), offset)
        trace(Blue, key(phase, 0f, 48f, 48f), offset)
        trace(Green, key(phase, 0f, 32f, 32f), offset)
    }
}

private fun key(phase: Float, start: Float, mid: Float, end: Float): Float {
    return if (phase <= 0.5f) {
        start + (mid - start) * (phase / 0.5f)
    } else {
        mid + (end - mid) * ((phase - 0.5f) / 0.5f)
    }
}

private val Purple = Color(0xFF9945FF)
private val Blue = Color(0xFF5B8CFF)
private val Green = Color(0xFF14F195)
