package com.manacode.manaudio.ui.components

import com.manacode.manaudio.ui.tr

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.manacode.manaudio.data.CavaFrame
import com.manacode.manaudio.data.CavaStyle
import com.manacode.manaudio.playback.CavaBus
import com.manacode.manaudio.ui.theme.Raised
import com.manacode.manaudio.ui.theme.Silver
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun CavaVisualizer(
    style: CavaStyle,
    modifier: Modifier = Modifier,
    color: Color = Silver,
    demo: Boolean = false,
) {
    val frame by CavaBus.frame.collectAsStateWithLifecycle()
    val transition = rememberInfiniteTransition(label = tr("cavaDemo"))
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = tr("phase"),
    )

    Canvas(modifier) {
        val values = buildValues(frame, phase, demo)
        when (style) {
            CavaStyle.BARS -> drawBars(values, frame, color, mirrored = false)
            CavaStyle.MIRROR -> drawBars(values, frame, color, mirrored = true)
            CavaStyle.WAVE -> drawWave(values, color)
            CavaStyle.PULSE -> drawPulse(values, color)
        }
    }
}

private fun buildValues(frame: CavaFrame, phase: Float, demo: Boolean): List<Float> {
    val count = 36
    if (frame.bars.size >= 8 && (frame.live || !demo)) {
        return frame.bars
    }
    if (!demo) return List(count) { 0f }
    return List(count) { index ->
        val a = abs(sin(phase + index * 0.41f))
        val b = abs(sin(index * 0.33f + phase * 0.7f))
        val envelope = 0.45f + 0.55f * abs(sin(index * 0.19f + 0.8f))
        (0.10f + a * b * envelope * 0.95f).coerceIn(0f, 1f)
    }
}

private fun DrawScope.drawBars(
    values: List<Float>,
    frame: CavaFrame,
    color: Color,
    mirrored: Boolean,
) {
    if (values.isEmpty()) return
    val count = values.size
    val gap = size.width * 0.0055f
    val barWidth = ((size.width - gap * (count - 1)) / count).coerceAtLeast(1f)
    val usable = if (mirrored) size.height * 0.92f else size.height * 0.94f
    val centerY = size.height / 2f
    val peaks = frame.peaks

    values.forEachIndexed { index, raw ->
        val value = raw.coerceIn(0f, 1f)
        val barHeight = (usable * (0.035f + value * 0.965f)).coerceAtMost(usable)
        val x = index * (barWidth + gap) + barWidth / 2f
        val alpha = 0.42f + value * 0.58f
        val start: Offset
        val end: Offset
        if (mirrored) {
            start = Offset(x, centerY - barHeight / 2f)
            end = Offset(x, centerY + barHeight / 2f)
        } else {
            start = Offset(x, size.height)
            end = Offset(x, size.height - barHeight)
        }
        drawLine(
            color = color.copy(alpha = alpha),
            start = start,
            end = end,
            strokeWidth = barWidth,
            cap = StrokeCap.Round,
        )

        if (value > 0.12f && index < peaks.size) {
            val peakValue = peaks[index].coerceIn(0f, 1f)
            val peakHeight = (usable * (0.035f + peakValue * 0.965f)).coerceAtMost(usable)
            if (mirrored) {
                val top = centerY - peakHeight / 2f - barWidth * 0.9f
                val bottom = centerY + peakHeight / 2f + barWidth * 0.9f
                drawCircle(color.copy(alpha = 0.34f), barWidth * 0.34f, Offset(x, top))
                drawCircle(color.copy(alpha = 0.34f), barWidth * 0.34f, Offset(x, bottom))
            } else {
                drawCircle(
                    color = color.copy(alpha = 0.34f),
                    radius = barWidth * 0.34f,
                    center = Offset(x, (size.height - peakHeight - barWidth).coerceAtLeast(0f)),
                )
            }
        }
    }
}

private fun DrawScope.drawWave(values: List<Float>, color: Color) {
    if (values.size < 2) return
    val count = values.size
    val centerY = size.height / 2f
    val amplitude = size.height * 0.46f
    val step = size.width / (count - 1)

    fun point(index: Int): Offset {
        val value = values[index].coerceIn(0f, 1f)
        return Offset(index * step, centerY - value * amplitude)
    }

    val top = Path()
    val bottom = Path()
    for (index in 0 until count) {
        val p = point(index)
        if (index == 0) {
            top.moveTo(p.x, p.y)
            bottom.moveTo(p.x, centerY + (centerY - p.y))
        } else {
            top.lineTo(p.x, p.y)
            bottom.lineTo(p.x, centerY + (centerY - p.y))
        }
    }

    val fill = Path().apply {
        addPath(top)
        lineTo(size.width, centerY)
        lineTo(0f, centerY)
        close()
    }
    drawPath(
        path = fill,
        brush = Brush.verticalGradient(
            colors = listOf(color.copy(alpha = 0.20f), Color.Transparent),
            startY = 0f,
            endY = centerY,
        ),
    )
    drawPath(
        path = top,
        color = color.copy(alpha = 0.85f),
        style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
    )
    drawPath(
        path = bottom,
        color = color.copy(alpha = 0.32f),
        style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawPulse(values: List<Float>, color: Color) {
    if (values.isEmpty()) return
    val center = Offset(size.width / 2f, size.height / 2f)
    val shortest = min(size.width, size.height)
    val inner = shortest * 0.20f
    val maxLength = shortest * 0.27f
    val count = values.size

    drawCircle(
        color = Raised,
        radius = inner,
        center = center,
        style = Stroke(width = 1.dp.toPx()),
    )
    drawCircle(color = color.copy(alpha = 0.12f), radius = inner * 0.32f, center = center)

    values.forEachIndexed { index, raw ->
        val angle = (index.toFloat() / count) * PI.toFloat() * 2f - PI.toFloat() / 2f
        val value = raw.coerceIn(0f, 1f)
        val startRadius = inner + shortest * 0.025f
        val endRadius = startRadius + maxLength * (0.06f + value * 0.94f)
        val start = Offset(
            center.x + cos(angle) * startRadius,
            center.y + sin(angle) * startRadius,
        )
        val end = Offset(
            center.x + cos(angle) * endRadius,
            center.y + sin(angle) * endRadius,
        )
        drawLine(
            color = color.copy(alpha = 0.32f + value * 0.62f),
            start = start,
            end = end,
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}
