package com.manacode.manaudio.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.manacode.manaudio.ui.theme.LocalReduceMotion
import com.manacode.manaudio.ui.theme.Raised
import com.manacode.manaudio.ui.theme.Silver
import kotlinx.coroutines.delay

@Composable
fun rememberPressScale(interactionSource: MutableInteractionSource): Float {
    val reduceMotion = LocalReduceMotion.current
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) 0.94f else 1f,
        animationSpec = tween(if (reduceMotion) 1 else 120),
        label = "buttonPressScale",
    )
    return scale
}

@Composable
fun rememberAlbumRevealModifier(index: Int): Modifier {
    val reduceMotion = LocalReduceMotion.current
    val progress = remember(reduceMotion) { Animatable(if (reduceMotion) 1f else 0f) }
    LaunchedEffect(index, reduceMotion) {
        if (reduceMotion) {
            progress.snapTo(1f)
        } else {
            delay(index.coerceIn(0, 8) * 28L)
            progress.animateTo(1f, tween(320, easing = androidx.compose.animation.core.FastOutSlowInEasing))
        }
    }
    return if (reduceMotion) {
        Modifier
    } else {
        Modifier.graphicsLayer {
            alpha = progress.value
            translationY = (1f - progress.value) * 9.dp.toPx()
        }
    }
}

@Composable
fun VinylMotion(
    playing: Boolean,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = LocalReduceMotion.current
    val rotation = if (playing && !reduceMotion) {
        val transition = rememberInfiniteTransition(label = "vinylMotion")
        val angle by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(18_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "vinylRotation",
        )
        angle
    } else {
        0f
    }

    Box(
        modifier
            .clip(CircleShape)
            .background(Color(0xCC080808))
            .border(1.dp, Color.White.copy(alpha = 0.24f), CircleShape)
            .graphicsLayer { rotationZ = rotation },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension / 2f
            drawCircle(Silver.copy(alpha = 0.17f), radius * 0.70f, center, style = Stroke(0.7.dp.toPx()))
            drawCircle(Silver.copy(alpha = 0.13f), radius * 0.52f, center, style = Stroke(0.7.dp.toPx()))
            drawCircle(Silver.copy(alpha = 0.62f), radius * 0.12f, center)
            drawCircle(Raised.copy(alpha = 0.65f), radius * 0.045f, center)
        }
    }
}
