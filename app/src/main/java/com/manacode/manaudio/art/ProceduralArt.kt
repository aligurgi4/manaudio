package com.manacode.manaudio.art

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import com.manacode.manaudio.data.Track
import kotlin.math.min
import kotlin.random.Random

/**
 * Manaudio's monochrome fallback artwork. Every album gets a deterministic
 * composition so the library looks intentional even without embedded covers.
 */
object ProceduralArt {

    private val ink = ComposeColor(0xFF050505)
    private val surface = ComposeColor(0xFF101010)
    private val raised = ComposeColor(0xFF242424)
    private val muted = ComposeColor(0xFF777777)
    private val silver = ComposeColor(0xFFC8C8C8)

    fun seed(track: Track?): Int {
        if (track == null) return 7
        val base = if (track.albumId > 0) track.albumId else track.album.lowercase().hashCode().toLong()
        return (base * 31L + track.album.lowercase().hashCode()).toInt()
    }

    fun DrawScope.drawCover(track: Track?, showLabel: Boolean = true) {
        val random = Random(seed(track))
        val w = size.width
        val h = size.height
        val shortest = min(w, h)

        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(raised, surface, ink),
                start = Offset(w * 0.08f, 0f),
                end = Offset(w * 0.95f, h),
            ),
            size = size,
        )

        val glowCenter = Offset(w * (0.58f + random.nextFloat() * 0.12f), h * 0.24f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(muted.copy(alpha = 0.42f), muted.copy(alpha = 0.10f), ComposeColor.Transparent),
                center = glowCenter,
                radius = shortest * 0.62f,
            ),
            radius = shortest * 0.62f,
            center = glowCenter,
        )

        val lowerGlow = Offset(w * 0.18f, h * 0.86f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(raised.copy(alpha = 0.9f), ComposeColor.Transparent),
                center = lowerGlow,
                radius = shortest * 0.45f,
            ),
            radius = shortest * 0.45f,
            center = lowerGlow,
        )

        val ringCenter = Offset(w * (0.52f + (random.nextFloat() - 0.5f) * 0.08f), h * 0.48f)
        val ringBase = shortest * (0.19f + random.nextFloat() * 0.04f)
        val ringStep = shortest * 0.085f
        repeat(3) { index ->
            drawCircle(
                color = silver.copy(alpha = 0.20f - index * 0.045f),
                radius = ringBase + ringStep * index,
                center = ringCenter,
                style = Stroke(width = shortest * 0.0028f),
            )
        }

        // A quiet square anchor, clipped by the cover corners.
        val square = shortest * 0.12f
        val squareX = w - square - shortest * 0.10f
        val squareY = h * 0.12f
        drawRect(
            color = silver.copy(alpha = 0.16f),
            topLeft = Offset(squareX, squareY),
            size = androidx.compose.ui.geometry.Size(square, square),
            style = Stroke(width = shortest * 0.0028f),
        )

        // Five cava bars, like a frozen moment of the player.
        val barCount = 5
        val barWidth = shortest * 0.034f
        val gap = shortest * 0.026f
        val totalWidth = barCount * barWidth + (barCount - 1) * gap
        val startX = (w - totalWidth) / 2f
        val baseline = h * 0.74f
        val heights = List(barCount) { shortest * (0.035f + random.nextFloat() * 0.13f) }
        heights.forEachIndexed { index, barHeight ->
            drawLine(
                color = silver.copy(alpha = 0.34f + index * 0.04f),
                start = Offset(startX + index * (barWidth + gap) + barWidth / 2f, baseline),
                end = Offset(startX + index * (barWidth + gap) + barWidth / 2f, baseline - barHeight),
                strokeWidth = barWidth,
                cap = StrokeCap.Round,
            )
        }

        if (showLabel && shortest > 90f) {
            val paint = android.graphics.Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = silver.copy(alpha = 0.72f).toArgb()
                textSize = shortest * 0.023f
                letterSpacing = 0.22f
                typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL)
            }
            drawContext.canvas.nativeCanvas.drawText(
                "MANAUDIO / ${String.format("%03d", (seed(track) and 0x7fffffff) % 1000)}",
                shortest * 0.07f,
                h - shortest * 0.065f,
                paint,
            )
        }
    }

    fun createBitmap(context: Context, track: Track?, size: Int = 512): Bitmap {
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val random = Random(seed(track))
        val w = size.toFloat()
        val h = size.toFloat()
        val shortest = size.toFloat()

        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w, h,
                intArrayOf(raised.toArgb(), surface.toArgb(), ink.toArgb()),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, w, h, bg)

        val glowCenterX = w * (0.58f + random.nextFloat() * 0.12f)
        val glowCenterY = h * 0.24f
        val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                glowCenterX, glowCenterY, shortest * 0.62f,
                intArrayOf(
                    Color.argb(107, 119, 119, 119),
                    Color.argb(25, 119, 119, 119),
                    Color.TRANSPARENT,
                ),
                floatArrayOf(0f, 0.45f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawCircle(glowCenterX, glowCenterY, shortest * 0.62f, glow)

        val lowerGlow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                w * 0.18f, h * 0.86f, shortest * 0.45f,
                intArrayOf(Color.argb(230, 36, 36, 36), Color.TRANSPARENT),
                null,
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawCircle(w * 0.18f, h * 0.86f, shortest * 0.45f, lowerGlow)

        val ringCenterX = w * (0.52f + (random.nextFloat() - 0.5f) * 0.08f)
        val ringCenterY = h * 0.48f
        val ringBase = shortest * (0.19f + random.nextFloat() * 0.04f)
        val ringStep = shortest * 0.085f
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = shortest * 0.0028f
        }
        repeat(3) { index ->
            ringPaint.color = Color.argb((51 - index * 12).coerceAtLeast(8), 200, 200, 200)
            canvas.drawCircle(ringCenterX, ringCenterY, ringBase + ringStep * index, ringPaint)
        }

        val square = shortest * 0.12f
        val squarePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = shortest * 0.0028f
            color = Color.argb(41, 200, 200, 200)
        }
        canvas.drawRect(
            RectF(w - square - shortest * 0.10f, h * 0.12f, w - shortest * 0.10f, h * 0.12f + square),
            squarePaint,
        )

        val barCount = 5
        val barWidth = shortest * 0.034f
        val gap = shortest * 0.026f
        val totalWidth = barCount * barWidth + (barCount - 1) * gap
        val startX = (w - totalWidth) / 2f
        val baseline = h * 0.74f
        val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeCap = Paint.Cap.ROUND
            strokeWidth = barWidth
        }
        repeat(barCount) { index ->
            val barHeight = shortest * (0.035f + random.nextFloat() * 0.13f)
            barPaint.color = Color.argb(87 + index * 10, 200, 200, 200)
            val x = startX + index * (barWidth + gap) + barWidth / 2f
            canvas.drawLine(x, baseline, x, baseline - barHeight, barPaint)
        }

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(184, 200, 200, 200)
            textSize = shortest * 0.023f
            letterSpacing = 0.22f
            typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL)
        }
        canvas.drawText(
            "MANAUDIO / ${String.format("%03d", (seed(track) and 0x7fffffff) % 1000)}",
            shortest * 0.07f,
            h - shortest * 0.065f,
            textPaint,
        )
        return bitmap
    }
}
