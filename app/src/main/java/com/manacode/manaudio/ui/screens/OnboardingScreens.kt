package com.manacode.manaudio.ui.screens

import com.manacode.manaudio.ui.tr

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.manacode.manaudio.data.ScanProgress
import com.manacode.manaudio.ui.components.ManaPillButton
import com.manacode.manaudio.ui.components.ManaWordmark
import com.manacode.manaudio.ui.components.TrackArtwork
import com.manacode.manaudio.ui.theme.Ink
import com.manacode.manaudio.ui.theme.Muted
import com.manacode.manaudio.ui.theme.Raised
import com.manacode.manaudio.ui.theme.Silver
import com.manacode.manaudio.ui.theme.Surface
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PermissionScreen(
    denied: Boolean,
    onRequestAccess: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(22.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            ManaWordmark()
            Spacer(Modifier.weight(1f))
            Text(
                text = tr("LOCAL / 001"),
                style = MaterialTheme.typography.labelSmall,
                color = Muted,
            )
        }
        Spacer(Modifier.weight(0.7f))
        TrackArtwork(
            track = null,
            modifier = Modifier
                .size(172.dp)
                .border(1.dp, Raised, RoundedCornerShape(8.dp)),
            corner = 8.dp,
            showLabel = true,
        )
        Spacer(Modifier.height(30.dp))
        Text(
            text = tr("YOUR MUSIC,\nUNTOUCHED."),
            style = MaterialTheme.typography.displayMedium,
            color = Silver,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = tr("Manaudio builds a private index of the audio already on this device. No account, no cloud, no tracking."),
            style = MaterialTheme.typography.bodyMedium,
            color = Muted,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 6.dp),
        )
        Spacer(Modifier.height(26.dp))
        PermissionPoint(tr("Reads audio files only"))
        PermissionPoint(tr("Indexes on-device, in seconds"))
        PermissionPoint(tr("Works completely offline"))
        Spacer(Modifier.weight(1f))
        if (denied) {
            Text(
                text = tr("Access was not granted. Enable music access in system settings to continue."),
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(12.dp))
        }
        ManaPillButton(
            label = if (denied) tr("Open settings") else tr("Allow music access"),
            onClick = if (denied) onOpenSettings else onRequestAccess,
            modifier = Modifier.fillMaxWidth(),
        )
        if (denied) {
            Spacer(Modifier.height(8.dp))
            ManaPillButton(
                label = tr("Try again"),
                onClick = onRequestAccess,
                filled = false,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.height(18.dp))
        Text(
            text = tr("MANAUDIO · MANACODE"),
            style = MaterialTheme.typography.labelSmall,
            color = Muted,
            modifier = Modifier.padding(bottom = 12.dp),
        )
    }
}

@Composable
private fun PermissionPoint(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(Silver.copy(alpha = 0.7f)),
        )
        Spacer(Modifier.width(12.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = Muted)
    }
}

@Composable
fun ScanScreen(
    progress: ScanProgress,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = tr("scan"))
    val spin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = tr("spin"),
    )
    val fraction = progress.fraction

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(22.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            ManaWordmark()
            Spacer(Modifier.weight(1f))
            Text(tr("SCANNING"), style = MaterialTheme.typography.labelSmall, color = Muted)
        }
        Spacer(Modifier.weight(1f))
        Box(contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(190.dp)) {
                val stroke = 1.dp.toPx()
                val radius = size.minDimension / 2f - stroke * 3f
                val center = Offset(size.width / 2f, size.height / 2f)
                drawCircle(Raised, radius, center, style = Stroke(stroke))
                drawCircle(
                    Raised.copy(alpha = 0.6f),
                    radius * 0.78f,
                    center,
                    style = Stroke(stroke),
                )
                if (fraction > 0f) {
                    drawArc(
                        color = Silver,
                        startAngle = -90f,
                        sweepAngle = 360f * fraction,
                        useCenter = false,
                        topLeft = Offset(center.x - radius, center.y - radius),
                        size = Size(radius * 2f, radius * 2f),
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
                    )
                } else {
                    drawArc(
                        color = Silver.copy(alpha = 0.7f),
                        startAngle = spin,
                        sweepAngle = 70f,
                        useCenter = false,
                        topLeft = Offset(center.x - radius, center.y - radius),
                        size = Size(radius * 2f, radius * 2f),
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
                    )
                }
                val angle = (spin - 90f) * PI.toFloat() / 180f
                drawCircle(
                    color = Silver,
                    radius = 3.2.dp.toPx(),
                    center = Offset(
                        center.x + cos(angle) * radius,
                        center.y + sin(angle) * radius,
                    ),
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = progress.found.toString(),
                    style = MaterialTheme.typography.displayLarge,
                    color = Silver,
                )
                Text(
                    text = if (progress.found == 1) tr("TRACK") else tr("TRACKS"),
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted,
                )
            }
        }
        Spacer(Modifier.height(34.dp))
        Text(
            text = tr("INDEXING LIBRARY"),
            style = MaterialTheme.typography.labelSmall,
            color = Muted,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = progress.phase.ifBlank { tr("Reading MediaStore") },
            style = MaterialTheme.typography.headlineMedium,
            color = Silver,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(22.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(Raised),
        ) {
            if (fraction > 0f) {
                Box(
                    Modifier
                        .fillMaxWidth(fraction)
                        .height(2.dp)
                        .background(Silver),
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = if (progress.total > 0) tr("${progress.processed} / ${progress.total}") else tr("Preparing"),
                style = MaterialTheme.typography.labelMedium,
                color = Muted,
            )
            Text(
                text = tr("${(fraction * 100).toInt()}%"),
                style = MaterialTheme.typography.labelMedium,
                color = Muted,
            )
        }
        Spacer(Modifier.weight(1f))
        Text(
            text = tr("MediaStore scan · no file walking · on-device only"),
            style = MaterialTheme.typography.bodySmall,
            color = Muted,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 22.dp),
        )
    }
}

@Composable
fun EmptyLibraryScreen(
    onRescan: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(22.dp))
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 28.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ManaWordmark()
            Spacer(Modifier.weight(1f))
            Text(tr("EMPTY"), style = MaterialTheme.typography.labelSmall, color = Muted)
        }
        Spacer(Modifier.weight(1f))
        Box(
            Modifier
                .size(110.dp)
                .clip(CircleShape)
                .border(1.dp, Raised, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(tr("0"), style = MaterialTheme.typography.displayLarge, color = Muted)
        }
        Spacer(Modifier.height(26.dp))
        Text(
            text = tr("The library is quiet."),
            style = MaterialTheme.typography.headlineLarge,
            color = Silver,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = tr("Copy audio files to this device, let Android index them, then scan again. Manaudio looks in Music, Downloads, and every shared folder."),
            style = MaterialTheme.typography.bodyMedium,
            color = Muted,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 30.dp),
        )
        Spacer(Modifier.height(28.dp))
        ManaPillButton(
            label = tr("Scan again"),
            onClick = onRescan,
            icon = com.manacode.manaudio.ui.components.ManaIcon.REFRESH,
        )
        Spacer(Modifier.height(8.dp))
        ManaPillButton(
            label = tr("App settings"),
            onClick = onOpenSettings,
            filled = false,
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = tr("MANAUDIO · MANACODE"),
            style = MaterialTheme.typography.labelSmall,
            color = Muted,
            modifier = Modifier.padding(bottom = 22.dp),
        )
    }
}

@Composable
fun LibraryErrorScreen(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(Surface)
                .border(1.dp, Raised, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            com.manacode.manaudio.ui.components.ManaIcon(
                com.manacode.manaudio.ui.components.ManaIcon.INFO,
                Modifier.size(28.dp),
                tint = Muted,
            )
        }
        Spacer(Modifier.height(22.dp))
        Text(
            text = tr("Library unavailable"),
            style = MaterialTheme.typography.headlineLarge,
            color = Silver,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = Muted,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        ManaPillButton(label = tr("Try again"), onClick = onRetry)
        Spacer(Modifier.height(10.dp))
        Text(
            text = tr("If this keeps happening, check that music access is enabled."),
            style = MaterialTheme.typography.bodySmall,
            color = Muted,
            textAlign = TextAlign.Center,
        )
    }
}
