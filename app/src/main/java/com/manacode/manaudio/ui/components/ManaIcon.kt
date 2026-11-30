package com.manacode.manaudio.ui.components

import com.manacode.manaudio.ui.tr

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.min

enum class ManaIcon {
    HOME, LIBRARY, PLAYLIST, SETTINGS, SEARCH, MORE, SUN, MOON,
    PLAY, PAUSE, PREVIOUS, NEXT, SHUFFLE, REPEAT, REPEAT_ONE,
    HEART, HEART_FILLED, QUEUE, EQUALIZER, TIMER, VOLUME,
    CHEVRON_DOWN, CHEVRON_LEFT, CHEVRON_RIGHT, CLOSE, FOLDER, ALBUM, ARTIST,
    SORT, CHECK, PLUS, REFRESH, INFO, SLEEP, SPEED,
    ADD_PLAYLIST, TRASH, EDIT, SCAN, CAVA, BELL, SHARE, GRID, LIST, DOT,
}

@Composable
fun ManaIcon(
    icon: ManaIcon,
    modifier: Modifier = Modifier.size(24.dp),
    tint: Color = LocalContentColor.current,
    filled: Boolean = false,
    strokeWidth: Dp = 1.6.dp,
) {
    Canvas(modifier) {
        val scale = min(size.width, size.height) / 24f
        val stroke = Stroke(
            width = strokeWidth.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        fun p(x: Float, y: Float) = Offset(x * scale, y * scale)
        fun path(block: Path.() -> Unit): Path = Path().apply(block)
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) {
            drawLine(tint, p(x1, y1), p(x2, y2), stroke.width, StrokeCap.Round)
        }
        fun circle(x: Float, y: Float, r: Float, fill: Boolean = false) {
            drawCircle(tint, r * scale, p(x, y), style = if (fill) Fill else stroke)
        }
        fun arc(left: Float, top: Float, right: Float, bottom: Float, start: Float, sweep: Float) {
            drawArc(
                color = tint,
                startAngle = start,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = p(left, top),
                size = Size((right - left) * scale, (bottom - top) * scale),
                style = stroke,
            )
        }

        when (icon) {
            ManaIcon.HOME -> {
                drawPath(
                    path {
                        moveTo(3f * scale, 11f * scale)
                        lineTo(12f * scale, 3f * scale)
                        lineTo(21f * scale, 11f * scale)
                        moveTo(5.5f * scale, 9.5f * scale)
                        lineTo(5.5f * scale, 21f * scale)
                        lineTo(18.5f * scale, 21f * scale)
                        lineTo(18.5f * scale, 9.5f * scale)
                        moveTo(10f * scale, 21f * scale)
                        lineTo(10f * scale, 14f * scale)
                        lineTo(14f * scale, 14f * scale)
                        lineTo(14f * scale, 21f * scale)
                    },
                    tint,
                    style = stroke,
                )
            }
            ManaIcon.LIBRARY -> {
                line(5f, 4f, 5f, 20f)
                line(10f, 4f, 10f, 20f)
                line(15f, 4f, 15f, 20f)
                line(19.5f, 6f, 19.5f, 20f)
                line(3f, 20f, 21f, 20f)
            }
            ManaIcon.PLAYLIST -> {
                line(4f, 6f, 15f, 6f)
                line(4f, 11f, 15f, 11f)
                line(4f, 16f, 10f, 16f)
                circle(17.5f, 17f, 2.2f)
                line(19.7f, 17f, 19.7f, 8f)
                line(19.7f, 8f, 22f, 7.2f)
            }
            ManaIcon.SETTINGS -> {
                line(4f, 7f, 20f, 7f)
                line(4f, 12f, 20f, 12f)
                line(4f, 17f, 20f, 17f)
                circle(9f, 7f, 2f, fill = true)
                circle(15f, 12f, 2f, fill = true)
                circle(7f, 17f, 2f, fill = true)
            }
            ManaIcon.SEARCH -> {
                circle(10.5f, 10.5f, 6.3f)
                line(15.3f, 15.3f, 21f, 21f)
            }
            ManaIcon.MORE -> {
                circle(5f, 12f, 1.25f, fill = true)
                circle(12f, 12f, 1.25f, fill = true)
                circle(19f, 12f, 1.25f, fill = true)
            }
            ManaIcon.SUN -> {
                circle(12f, 12f, 4f)
                line(12f, 2.5f, 12f, 5f)
                line(12f, 19f, 12f, 21.5f)
                line(2.5f, 12f, 5f, 12f)
                line(19f, 12f, 21.5f, 12f)
                line(5.3f, 5.3f, 7.1f, 7.1f)
                line(16.9f, 16.9f, 18.7f, 18.7f)
                line(5.3f, 18.7f, 7.1f, 16.9f)
                line(16.9f, 7.1f, 18.7f, 5.3f)
            }
            ManaIcon.MOON -> {
                drawArc(tint, 45f, 270f, false, p(3f, 3f), Size(18f * scale, 18f * scale), style = stroke)
                line(16f, 4.5f, 19.5f, 6.5f)
            }
            ManaIcon.PLAY -> {
                drawPath(
                    path {
                        moveTo(8f * scale, 5f * scale)
                        lineTo(19f * scale, 12f * scale)
                        lineTo(8f * scale, 19f * scale)
                        close()
                    },
                    tint,
                    style = Fill,
                )
            }
            ManaIcon.PAUSE -> {
                drawRoundRect(
                    color = tint,
                    topLeft = p(6.5f, 5f),
                    size = Size(4f * scale, 14f * scale),
                    cornerRadius = CornerRadius(1.2f * scale),
                )
                drawRoundRect(
                    color = tint,
                    topLeft = p(13.5f, 5f),
                    size = Size(4f * scale, 14f * scale),
                    cornerRadius = CornerRadius(1.2f * scale),
                )
            }
            ManaIcon.PREVIOUS -> {
                line(6f, 5f, 6f, 19f)
                drawPath(
                    path {
                        moveTo(19f * scale, 6f * scale)
                        lineTo(9f * scale, 12f * scale)
                        lineTo(19f * scale, 18f * scale)
                        close()
                    },
                    tint,
                    style = Fill,
                )
            }
            ManaIcon.NEXT -> {
                line(18f, 5f, 18f, 19f)
                drawPath(
                    path {
                        moveTo(5f * scale, 6f * scale)
                        lineTo(15f * scale, 12f * scale)
                        lineTo(5f * scale, 18f * scale)
                        close()
                    },
                    tint,
                    style = Fill,
                )
            }
            ManaIcon.SHUFFLE -> {
                drawPath(
                    path {
                        moveTo(3f * scale, 7f * scale)
                        cubicTo(7f * scale, 7f * scale, 9f * scale, 17f * scale, 15f * scale, 17f * scale)
                        moveTo(3f * scale, 17f * scale)
                        cubicTo(7f * scale, 17f * scale, 9f * scale, 7f * scale, 15f * scale, 7f * scale)
                    },
                    tint,
                    style = stroke,
                )
                line(13f, 4.5f, 16f, 7f)
                line(16f, 7f, 13f, 9.5f)
                line(13f, 14.5f, 16f, 17f)
                line(16f, 17f, 13f, 19.5f)
            }
            ManaIcon.REPEAT, ManaIcon.REPEAT_ONE -> {
                drawPath(
                    path {
                        moveTo(17f * scale, 3f * scale)
                        lineTo(21f * scale, 7f * scale)
                        lineTo(17f * scale, 11f * scale)
                        moveTo(3f * scale, 11f * scale)
                        lineTo(3f * scale, 9f * scale)
                        cubicTo(3f * scale, 7.9f * scale, 3.9f * scale, 7f * scale, 5f * scale, 7f * scale)
                        lineTo(21f * scale, 7f * scale)
                        moveTo(7f * scale, 21f * scale)
                        lineTo(3f * scale, 17f * scale)
                        lineTo(7f * scale, 13f * scale)
                        moveTo(21f * scale, 13f * scale)
                        lineTo(21f * scale, 15f * scale)
                        cubicTo(21f * scale, 16.1f * scale, 20.1f * scale, 17f * scale, 19f * scale, 17f * scale)
                        lineTo(3f * scale, 17f * scale)
                    },
                    tint,
                    style = stroke,
                )
                if (icon == ManaIcon.REPEAT_ONE) {
                    val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                        color = tint.toArgb()
                        textSize = 7f * scale
                        textAlign = android.graphics.Paint.Align.CENTER
                        typeface = android.graphics.Typeface.DEFAULT_BOLD
                    }
                    drawContext.canvas.nativeCanvas.drawText(tr("1"), 12f * scale, 14.5f * scale, paint)
                }
            }
            ManaIcon.HEART, ManaIcon.HEART_FILLED -> {
                val heart = path {
                    moveTo(20.8f * scale, 8.8f * scale)
                    cubicTo(20.8f * scale, 13.9f * scale, 12f * scale, 20f * scale, 12f * scale, 20f * scale)
                    cubicTo(12f * scale, 20f * scale, 3.2f * scale, 13.9f * scale, 3.2f * scale, 8.8f * scale)
                    cubicTo(3.2f * scale, 6.2f * scale, 5.2f * scale, 4.3f * scale, 7.8f * scale, 4.3f * scale)
                    cubicTo(9.7f * scale, 4.3f * scale, 11.3f * scale, 5.4f * scale, 12f * scale, 6.9f * scale)
                    cubicTo(12.7f * scale, 5.4f * scale, 14.3f * scale, 4.3f * scale, 16.2f * scale, 4.3f * scale)
                    cubicTo(18.8f * scale, 4.3f * scale, 20.8f * scale, 6.2f * scale, 20.8f * scale, 8.8f * scale)
                    close()
                }
                drawPath(heart, tint, style = if (filled || icon == ManaIcon.HEART_FILLED) Fill else stroke)
            }
            ManaIcon.QUEUE -> {
                line(4f, 6f, 14f, 6f)
                line(4f, 11f, 14f, 11f)
                line(4f, 16f, 9f, 16f)
                line(15f, 14f, 20f, 19f)
                line(20f, 19f, 15f, 24f)
            }
            ManaIcon.EQUALIZER -> {
                line(6f, 4f, 6f, 20f)
                line(12f, 4f, 12f, 20f)
                line(18f, 4f, 18f, 20f)
                circle(6f, 9f, 2f, fill = true)
                circle(12f, 15f, 2f, fill = true)
                circle(18f, 7f, 2f, fill = true)
            }
            ManaIcon.TIMER -> {
                circle(12f, 13f, 8f)
                line(12f, 8f, 12f, 13f)
                line(12f, 13f, 15.5f, 15f)
                line(9f, 2.5f, 15f, 2.5f)
                line(12f, 2.5f, 12f, 5f)
            }
            ManaIcon.VOLUME -> {
                drawPath(
                    path {
                        moveTo(4f * scale, 9f * scale)
                        lineTo(8f * scale, 9f * scale)
                        lineTo(13f * scale, 5f * scale)
                        lineTo(13f * scale, 19f * scale)
                        lineTo(8f * scale, 15f * scale)
                        lineTo(4f * scale, 15f * scale)
                        close()
                    },
                    tint,
                    style = stroke,
                )
                drawPath(
                    path {
                        moveTo(16f * scale, 9f * scale)
                        cubicTo(18f * scale, 11f * scale, 18f * scale, 13f * scale, 16f * scale, 15f * scale)
                        moveTo(18.5f * scale, 6.5f * scale)
                        cubicTo(22f * scale, 10f * scale, 22f * scale, 14f * scale, 18.5f * scale, 17.5f * scale)
                    },
                    tint,
                    style = stroke,
                )
            }
            ManaIcon.CHEVRON_DOWN -> {
                line(6f, 9f, 12f, 15f)
                line(12f, 15f, 18f, 9f)
            }
            ManaIcon.CHEVRON_LEFT -> {
                line(15f, 6f, 9f, 12f)
                line(9f, 12f, 15f, 18f)
            }
            ManaIcon.CHEVRON_RIGHT -> {
                line(9f, 6f, 15f, 12f)
                line(15f, 12f, 9f, 18f)
            }
            ManaIcon.CLOSE -> {
                line(6f, 6f, 18f, 18f)
                line(18f, 6f, 6f, 18f)
            }
            ManaIcon.FOLDER -> {
                drawPath(
                    path {
                        moveTo(3f * scale, 8f * scale)
                        cubicTo(3f * scale, 6.9f * scale, 3.9f * scale, 6f * scale, 5f * scale, 6f * scale)
                        lineTo(9f * scale, 6f * scale)
                        lineTo(11f * scale, 8.5f * scale)
                        lineTo(19f * scale, 8.5f * scale)
                        cubicTo(20.1f * scale, 8.5f * scale, 21f * scale, 9.4f * scale, 21f * scale, 10.5f * scale)
                        lineTo(21f * scale, 18f * scale)
                        cubicTo(21f * scale, 19.1f * scale, 20.1f * scale, 20f * scale, 19f * scale, 20f * scale)
                        lineTo(5f * scale, 20f * scale)
                        cubicTo(3.9f * scale, 20f * scale, 3f * scale, 19.1f * scale, 3f * scale, 18f * scale)
                        close()
                    },
                    tint,
                    style = stroke,
                )
            }
            ManaIcon.ALBUM -> {
                circle(12f, 12f, 8.5f)
                circle(12f, 12f, 2.4f)
                circle(12f, 12f, 0.8f, fill = true)
            }
            ManaIcon.ARTIST -> {
                circle(12f, 8f, 3.2f)
                drawPath(
                    path {
                        moveTo(5f * scale, 20f * scale)
                        cubicTo(5f * scale, 15.6f * scale, 8f * scale, 13.2f * scale, 12f * scale, 13.2f * scale)
                        cubicTo(16f * scale, 13.2f * scale, 19f * scale, 15.6f * scale, 19f * scale, 20f * scale)
                    },
                    tint,
                    style = stroke,
                )
            }
            ManaIcon.SORT -> {
                line(4f, 6f, 15f, 6f)
                line(4f, 12f, 12f, 12f)
                line(4f, 18f, 9f, 18f)
                line(19f, 5f, 19f, 19f)
                line(16f, 16f, 19f, 19f)
                line(19f, 19f, 22f, 16f)
            }
            ManaIcon.CHECK -> {
                line(5f, 12f, 10f, 17f)
                line(10f, 17f, 19f, 7f)
            }
            ManaIcon.PLUS -> {
                line(12f, 5f, 12f, 19f)
                line(5f, 12f, 19f, 12f)
            }
            ManaIcon.REFRESH -> {
                arc(4f, 4f, 20f, 20f, -55f, 290f)
                line(18f, 3f, 20f, 6f)
                line(20f, 6f, 17f, 8f)
            }
            ManaIcon.INFO -> {
                circle(12f, 12f, 8.5f)
                line(12f, 11f, 12f, 17f)
                circle(12f, 7.8f, 0.9f, fill = true)
            }
            ManaIcon.SLEEP -> {
                drawPath(
                    path {
                        moveTo(20f * scale, 14.5f * scale)
                        arcTo(
                            Rect(8.5f * scale, 4.5f * scale, 23.5f * scale, 19.5f * scale),
                            120f,
                            180f,
                            false,
                        )
                        arcTo(
                            Rect(4f * scale, 4f * scale, 18f * scale, 18f * scale),
                            -60f,
                            -180f,
                            false,
                        )
                        close()
                    },
                    tint,
                    style = stroke,
                )
            }
            ManaIcon.SPEED -> {
                arc(3f, 5f, 21f, 21f, 150f, 240f)
                line(12f, 13f, 16f, 8f)
                circle(12f, 13f, 1.4f, fill = true)
            }
            ManaIcon.ADD_PLAYLIST -> {
                line(4f, 6f, 15f, 6f)
                line(4f, 11f, 15f, 11f)
                line(4f, 16f, 10f, 16f)
                line(18f, 13f, 18f, 21f)
                line(14f, 17f, 22f, 17f)
            }
            ManaIcon.TRASH -> {
                line(4f, 6f, 20f, 6f)
                line(9f, 6f, 9f, 4f)
                line(9f, 4f, 15f, 4f)
                line(15f, 4f, 15f, 6f)
                line(6f, 6f, 7f, 21f)
                line(7f, 21f, 17f, 21f)
                line(17f, 21f, 18f, 6f)
                line(10f, 10f, 10f, 17f)
                line(14f, 10f, 14f, 17f)
            }
            ManaIcon.EDIT -> {
                line(4f, 20f, 5f, 15f)
                line(5f, 15f, 16f, 4f)
                line(16f, 4f, 20f, 8f)
                line(20f, 8f, 9f, 19f)
                line(9f, 19f, 4f, 20f)
            }
            ManaIcon.SCAN -> {
                circle(12f, 12f, 8.5f)
                circle(12f, 12f, 5f)
                circle(12f, 12f, 1.6f, fill = true)
                line(12f, 3.5f, 12f, 7f)
                line(12f, 17f, 12f, 20.5f)
                line(3.5f, 12f, 7f, 12f)
                line(17f, 12f, 20.5f, 12f)
            }
            ManaIcon.CAVA -> {
                line(4f, 15f, 4f, 9f)
                line(8f, 19f, 8f, 5f)
                line(12f, 16f, 12f, 8f)
                line(16f, 21f, 16f, 3f)
                line(20f, 14f, 20f, 10f)
            }
            ManaIcon.BELL -> {
                drawPath(
                    path {
                        moveTo(6f * scale, 16f * scale)
                        lineTo(6f * scale, 10f * scale)
                        cubicTo(6f * scale, 6.7f * scale, 8.7f * scale, 4f * scale, 12f * scale, 4f * scale)
                        cubicTo(15.3f * scale, 4f * scale, 18f * scale, 6.7f * scale, 18f * scale, 10f * scale)
                        lineTo(18f * scale, 16f * scale)
                        lineTo(20f * scale, 18f * scale)
                        lineTo(4f * scale, 18f * scale)
                        close()
                        moveTo(10f * scale, 21f * scale)
                        lineTo(14f * scale, 21f * scale)
                    },
                    tint,
                    style = stroke,
                )
            }
            ManaIcon.SHARE -> {
                circle(6f, 12f, 2f)
                circle(18f, 6f, 2f)
                circle(18f, 18f, 2f)
                line(8f, 11f, 16f, 7f)
                line(8f, 13f, 16f, 17f)
            }
            ManaIcon.GRID -> {
                drawRoundRect(tint, p(4f, 4f), Size(6f * scale, 6f * scale), CornerRadius(1f * scale), style = stroke)
                drawRoundRect(tint, p(14f, 4f), Size(6f * scale, 6f * scale), CornerRadius(1f * scale), style = stroke)
                drawRoundRect(tint, p(4f, 14f), Size(6f * scale, 6f * scale), CornerRadius(1f * scale), style = stroke)
                drawRoundRect(tint, p(14f, 14f), Size(6f * scale, 6f * scale), CornerRadius(1f * scale), style = stroke)
            }
            ManaIcon.LIST -> {
                circle(5f, 6f, 1f, fill = true)
                circle(5f, 12f, 1f, fill = true)
                circle(5f, 18f, 1f, fill = true)
                line(9f, 6f, 20f, 6f)
                line(9f, 12f, 20f, 12f)
                line(9f, 18f, 20f, 18f)
            }
            ManaIcon.DOT -> circle(12f, 12f, 3f, fill = true)
        }
    }
}
