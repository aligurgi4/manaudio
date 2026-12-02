package com.manacode.manaudio.ui.theme

import com.manacode.manaudio.R
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape

private val DarkInk = Color(0xFF050505)
private val DarkSurface = Color(0xFF101010)
private val DarkRaised = Color(0xFF242424)
private val DarkMuted = Color(0xFF777777)
private val DarkSilver = Color(0xFFC8C8C8)
private val LightInk = Color(0xFFFFFFFF)
private val LightSurface = Color(0xFFF2F2F2)
private val LightRaised = Color(0xFFD9D9D9)
private val LightMuted = Color(0xFF808080)
private val LightSilver = Color(0xFF000000)
private val IranNastaliq = FontFamily(Font(R.font.iran_nastaliq))

val LocalReduceMotion = staticCompositionLocalOf { false }

var Ink by mutableStateOf(DarkInk)
    private set
var Surface by mutableStateOf(DarkSurface)
    private set
var Raised by mutableStateOf(DarkRaised)
    private set
var Muted by mutableStateOf(DarkMuted)
    private set
var Silver by mutableStateOf(DarkSilver)
    private set
var Accent by mutableStateOf(DarkSilver)
    private set

private fun accentColor(key: String, dark: Boolean): Color = when (key) {
    "amber" -> Color(0xFFE2B66F)
    "blue" -> Color(0xFF86AFCB)
    "violet" -> Color(0xFFB6A0D8)
    "teal" -> Color(0xFF80B8AA)
    else -> if (dark) DarkSilver else LightSilver
}

fun updateManaPalette(dark: Boolean, accentKey: String = "mono") {
    Ink = if (dark) DarkInk else LightInk
    Surface = if (dark) DarkSurface else LightSurface
    Raised = if (dark) DarkRaised else LightRaised
    Muted = if (dark) DarkMuted else LightMuted
    Silver = if (dark) DarkSilver else LightSilver
    Accent = accentColor(accentKey, dark)
}

private fun colorScheme(dark: Boolean, accentKey: String) = if (dark) {
    darkColorScheme(
        primary = accentColor(accentKey, true),
        onPrimary = DarkInk,
        primaryContainer = DarkRaised,
        onPrimaryContainer = DarkSilver,
        secondary = DarkMuted,
        onSecondary = DarkInk,
        secondaryContainer = DarkRaised,
        onSecondaryContainer = DarkSilver,
        tertiary = DarkSilver,
        onTertiary = DarkInk,
        background = DarkInk,
        onBackground = DarkSilver,
        surface = DarkSurface,
        onSurface = DarkSilver,
        surfaceVariant = DarkRaised,
        onSurfaceVariant = DarkMuted,
        surfaceContainer = DarkSurface,
        surfaceContainerHigh = DarkRaised,
        surfaceContainerHighest = DarkRaised,
        outline = DarkRaised,
        outlineVariant = DarkRaised,
        error = DarkSilver,
        onError = DarkInk,
        scrim = DarkInk,
    )
} else {
    lightColorScheme(
        primary = accentColor(accentKey, false),
        onPrimary = LightInk,
        primaryContainer = LightSurface,
        onPrimaryContainer = LightSilver,
        secondary = LightMuted,
        onSecondary = LightInk,
        secondaryContainer = LightSurface,
        onSecondaryContainer = LightSilver,
        tertiary = LightSilver,
        onTertiary = LightInk,
        background = LightInk,
        onBackground = LightSilver,
        surface = LightSurface,
        onSurface = LightSilver,
        surfaceVariant = LightSurface,
        onSurfaceVariant = LightMuted,
        surfaceContainer = LightSurface,
        surfaceContainerHigh = LightSurface,
        surfaceContainerHighest = LightSurface,
        outline = LightRaised,
        outlineVariant = LightRaised,
        error = LightSilver,
        onError = LightInk,
        scrim = LightInk,
    )
}

private fun manaTypography(textColor: Color, secondaryColor: Color, font: FontFamily) = Typography(
    displayLarge = TextStyle(fontFamily = font, fontWeight = FontWeight.Light, fontSize = 40.sp, lineHeight = 44.sp, letterSpacing = (-1.4).sp, color = textColor),
    displayMedium = TextStyle(fontFamily = font, fontWeight = FontWeight.Light, fontSize = 32.sp, lineHeight = 37.sp, letterSpacing = (-0.8).sp, color = textColor),
    headlineLarge = TextStyle(fontFamily = font, fontWeight = FontWeight.Normal, fontSize = 27.sp, lineHeight = 33.sp, letterSpacing = (-0.6).sp, color = textColor),
    headlineMedium = TextStyle(fontFamily = font, fontWeight = FontWeight.Normal, fontSize = 22.sp, lineHeight = 28.sp, letterSpacing = (-0.3).sp, color = textColor),
    titleLarge = TextStyle(fontFamily = font, fontWeight = FontWeight.Medium, fontSize = 18.sp, lineHeight = 24.sp, color = textColor),
    titleMedium = TextStyle(fontFamily = font, fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 21.sp, color = textColor),
    titleSmall = TextStyle(fontFamily = font, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 18.sp, color = textColor),
    bodyLarge = TextStyle(fontFamily = font, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 23.sp, color = textColor),
    bodyMedium = TextStyle(fontFamily = font, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 19.sp, color = textColor),
    bodySmall = TextStyle(fontFamily = font, fontWeight = FontWeight.Normal, fontSize = 11.sp, lineHeight = 16.sp, color = secondaryColor),
    labelLarge = TextStyle(fontFamily = font, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.2.sp, color = textColor),
    labelMedium = TextStyle(fontFamily = font, fontWeight = FontWeight.Medium, fontSize = 10.sp, lineHeight = 14.sp, letterSpacing = 0.3.sp, color = secondaryColor),
    labelSmall = TextStyle(fontFamily = font, fontWeight = FontWeight.Medium, fontSize = 9.sp, lineHeight = 12.sp, letterSpacing = 1.6.sp, color = secondaryColor),
)

val ManaShapes = Shapes(
    extraSmall = RoundedCornerShape(3.dp),
    small = RoundedCornerShape(5.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

@Composable
fun ManaudioTheme(dark: Boolean = true, persian: Boolean = false, accentKey: String = "mono", content: @Composable () -> Unit) {
    SideEffect { updateManaPalette(dark, accentKey) }
    val scheme = colorScheme(dark, accentKey)
    MaterialTheme(
        colorScheme = scheme,
        typography = manaTypography(
            scheme.onBackground,
            scheme.onSurfaceVariant,
            if (persian) IranNastaliq else FontFamily.SansSerif,
        ),
        shapes = ManaShapes,
        content = content,
    )
}

@Composable
fun ManaBackground(
    modifier: Modifier = Modifier,
    backgroundOverlay: @Composable () -> Unit = {},
    content: @Composable () -> Unit = {},
) {
    val reduceMotion = LocalReduceMotion.current
    val ambientDrift = if (reduceMotion) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "ambientBackground")
        val drift by transition.animateFloat(
            initialValue = -1f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(28_000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "ambientDrift",
        )
        drift
    }
    Box(modifier.fillMaxSize().background(Ink)) {
        Canvas(Modifier.fillMaxSize()) {
            val driftPx = ambientDrift * 3.dp.toPx()
            drawCircle(color = Raised.copy(alpha = 0.40f), radius = size.minDimension * 0.72f, center = Offset(size.width * 1.02f + driftPx, -size.height * 0.04f), style = Stroke(width = 1.dp.toPx()))
            drawCircle(color = Raised.copy(alpha = 0.28f), radius = size.minDimension * 0.55f, center = Offset(size.width * 1.02f + driftPx, -size.height * 0.04f), style = Stroke(width = 1.dp.toPx()))
            drawCircle(color = Raised.copy(alpha = 0.22f), radius = size.minDimension * 0.58f, center = Offset(-size.width * 0.10f - driftPx, size.height * 1.04f), style = Stroke(width = 1.dp.toPx()))
            drawLine(color = Raised.copy(alpha = 0.50f), start = Offset(size.width * 0.18f, 0f), end = Offset(size.width * 0.18f, size.height * 0.16f), strokeWidth = 1.dp.toPx(), cap = StrokeCap.Round)
        }
        backgroundOverlay()
        content()
    }
}
