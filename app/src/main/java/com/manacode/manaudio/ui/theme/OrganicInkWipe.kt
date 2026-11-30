package com.manacode.manaudio.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

@Composable
fun OrganicInkWipe(
    key: Int,
    origin: Offset,
    color: Color,
    reduceMotion: Boolean = false,
    onFinished: (Int) -> Unit,
) {
    val progress = remember(key) { Animatable(0f) }
    LaunchedEffect(key) {
        if (reduceMotion) {
            progress.snapTo(1f)
        } else {
            progress.animateTo(1f, tween(durationMillis = 640, easing = FastOutSlowInEasing))
        }
        onFinished(key)
    }
    Canvas(Modifier.fillMaxSize().graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)) {
        drawRect(color)
        if (progress.value >= 0.998f) {
            drawRect(Color.Transparent, blendMode = BlendMode.Clear)
            return@Canvas
        }
        val center = if (origin == Offset.Zero) Offset(size.width * 0.85f, size.height * 0.08f) else origin
        val maxRadius = max(size.width, size.height) * 1.52f
        val phase = progress.value * 1.7
        val radius = maxRadius * progress.value
        if (radius <= 0f) return@Canvas
        val path = Path()
        val count = 112
        for (index in 0..count) {
            val angle = 2.0 * PI * index / count
            val organic = 1.0 +
                0.078 * sin(angle * 3.0 + phase) +
                0.041 * cos(angle * 7.0 - phase * 0.72) +
                0.018 * sin(angle * 13.0 + phase * 0.48) +
                0.011 * cos(angle * 19.0 - phase * 0.31)
            val point = Offset(
                center.x + (cos(angle) * radius * organic).toFloat(),
                center.y + (sin(angle) * radius * organic).toFloat(),
            )
            if (index == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
        }
        path.close()
        // A low-opacity outer edge feathers the ink before the solid reveal reaches it.
        drawPath(
            path,
            Color.Black.copy(alpha = 0.10f),
            style = Stroke(width = 14.dp.toPx()),
            blendMode = BlendMode.DstOut,
        )
        drawPath(
            path,
            Color.Black.copy(alpha = 0.18f),
            style = Stroke(width = 7.dp.toPx()),
            blendMode = BlendMode.DstOut,
        )
        drawPath(path, Color.Transparent, blendMode = BlendMode.Clear)

        // Small leading droplets break up the main edge like ink separating on paper.
        val dropletAngles = doubleArrayOf(-2.55, -1.74, -0.82, 0.34, 1.42, 2.38)
        dropletAngles.forEachIndexed { index, angle ->
            val reach = radius * (0.92f + (index % 3) * 0.045f)
            val dropletCenter = Offset(
                center.x + (cos(angle) * reach).toFloat(),
                center.y + (sin(angle) * reach).toFloat(),
            )
            val dropletRadius = (5.dp.toPx() + (index % 3) * 2.dp.toPx()) * progress.value
            val droplet = Path().apply {
                addOval(
                    Rect(
                        dropletCenter.x - dropletRadius,
                        dropletCenter.y - dropletRadius * 1.35f,
                        dropletCenter.x + dropletRadius,
                        dropletCenter.y + dropletRadius * 1.35f,
                    ),
                )
            }
            drawPath(droplet, Color.Transparent, blendMode = BlendMode.Clear)
        }
    }
}
