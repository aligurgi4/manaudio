package com.manacode.manaudio.ui.screens

import com.manacode.manaudio.ui.tr

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import com.manacode.manaudio.art.ProceduralArt
import com.manacode.manaudio.data.AppSettings
import com.manacode.manaudio.data.PlayerUiState
import com.manacode.manaudio.data.Track
import com.manacode.manaudio.ui.components.CavaVisualizer
import com.manacode.manaudio.ui.components.ManaIcon
import com.manacode.manaudio.ui.components.ManaIconButton
import com.manacode.manaudio.ui.components.ManaPillButton
import com.manacode.manaudio.ui.components.ManaSlider
import com.manacode.manaudio.ui.components.TrackArtwork
import com.manacode.manaudio.ui.components.VinylMotion
import com.manacode.manaudio.ui.formatDuration
import com.manacode.manaudio.ui.theme.Ink
import com.manacode.manaudio.ui.theme.Muted
import com.manacode.manaudio.ui.theme.Raised
import com.manacode.manaudio.ui.theme.Silver
import java.util.Locale
import kotlin.math.abs

@Composable
fun NowPlayingScreen(
    player: PlayerUiState,
    track: Track?,
    settings: AppSettings,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onSeek: (Float) -> Unit,
    onOpenQueue: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onOpenAlbum: () -> Unit,
    onOpenArtist: () -> Unit,
    onTrackMenu: () -> Unit,
    onBrowse: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!player.hasTrack) {
        EmptyNowPlaying(
            onBack = onBack,
            onBrowse = onBrowse,
            modifier = modifier,
        )
        return
    }

    var scrubFraction by remember { mutableStateOf<Float?>(null) }
    val duration = player.duration.coerceAtLeast(0L)
    val baseFraction = if (duration > 0L) {
        (player.position.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val fraction = scrubFraction ?: baseFraction
    val sleepActive = settings.sleepTimerEnd > System.currentTimeMillis()

    BoxWithConstraints(modifier.fillMaxSize().statusBarsPadding()) {
        val compact = maxHeight < 660.dp
        val artSize = minOf(
            minOf(maxWidth - 72.dp, maxHeight * (if (compact) 0.30f else 0.355f)),
            296.dp,
        )

        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.fillMaxWidth().height(52.dp)) {
                ManaIconButton(
                    icon = ManaIcon.CHEVRON_DOWN,
                    contentDescription = tr("Close player"),
                    onClick = onBack,
                    modifier = Modifier.align(Alignment.CenterStart).size(40.dp),
                    iconSize = 21.dp,
                    tint = Muted,
                )
                Text(
                    text = tr("MANAUDIO"),
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted,
                    modifier = Modifier.align(Alignment.Center),
                )
                ManaIconButton(
                    icon = ManaIcon.MORE,
                    contentDescription = tr("Track options"),
                    onClick = onTrackMenu,
                    modifier = Modifier.align(Alignment.CenterEnd).size(40.dp),
                    iconSize = 20.dp,
                    tint = Muted,
                )
            }

            Spacer(Modifier.weight(if (compact) 0.3f else 0.6f))
            Text(
                text = tr("NOW PLAYING"),
                style = MaterialTheme.typography.labelSmall,
                color = Muted,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(if (compact) 9.dp else 14.dp))

            Box(
                modifier = Modifier
                    .size(artSize)
                    .border(1.dp, Raised, RoundedCornerShape(5.dp)),
            ) {
                TrackArtwork(
                    track = track,
                    modifier = Modifier.fillMaxSize(),
                    corner = 5.dp,
                    showLabel = false,
                    requestSize = 768,
                )
                VinylMotion(
                    playing = player.playing,
                    modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp).size(30.dp),
                )
                Text(
                    text = tr("MANAUDIO / ${String.format(Locale.US, "%03d", abs(ProceduralArt.seed(track)) % 1000)}"),
                    style = MaterialTheme.typography.labelSmall,
                    color = Silver.copy(alpha = 0.86f),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                        .background(Ink.copy(alpha = 0.62f), RoundedCornerShape(3.dp))
                        .padding(horizontal = 6.dp, vertical = 3.dp),
                )
            }

            Spacer(Modifier.height(if (compact) 14.dp else 20.dp))
            Text(
                text = player.title.ifBlank { track?.title.orEmpty() },
                style = MaterialTheme.typography.headlineLarge,
                color = Silver,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(3.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = player.artist.ifBlank { tr("Unknown Artist") },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onOpenArtist,
                        )
                        .padding(horizontal = 4.dp, vertical = 3.dp),
                )
                if (player.album.isNotBlank()) {
                    Text(tr(" · "), style = MaterialTheme.typography.bodyMedium, color = Raised)
                    Text(
                        text = player.album,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onOpenAlbum,
                            )
                            .padding(horizontal = 4.dp, vertical = 3.dp),
                    )
                }
            }

            Spacer(Modifier.height(if (compact) 6.dp else 12.dp))
            CavaVisualizer(
                style = settings.cavaStyle,
                modifier = Modifier.fillMaxWidth().height(if (compact) 42.dp else 56.dp),
                demo = player.playing && !settings.reduceMotion,
            )
            Spacer(Modifier.height(if (compact) 6.dp else 12.dp))

            ManaSlider(
                value = fraction,
                onValueChange = { scrubFraction = it },
                liveUpdate = true,
                onFinished = {
                    scrubFraction?.let(onSeek)
                    scrubFraction = null
                },
                trackHeight = 2.dp,
                thumbRadius = 4.dp,
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = formatDuration((duration * fraction).toLong()),
                    style = MaterialTheme.typography.labelMedium,
                    color = Muted,
                )
                Text(
                    text = formatDuration(duration),
                    style = MaterialTheme.typography.labelMedium,
                    color = Muted,
                )
            }

            Spacer(Modifier.height(if (compact) 4.dp else 10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                ManaIconButton(
                    icon = ManaIcon.SHUFFLE,
                    contentDescription = tr("Shuffle"),
                    onClick = onToggleShuffle,
                    modifier = Modifier.size(46.dp),
                    iconSize = 20.dp,
                    tint = if (player.shuffle) Silver else Muted,
                )
                ManaIconButton(
                    icon = ManaIcon.PREVIOUS,
                    contentDescription = tr("Previous"),
                    onClick = onPrevious,
                    modifier = Modifier.size(46.dp),
                    iconSize = 24.dp,
                    tint = Silver,
                )
                Box(
                    modifier = Modifier
                        .size(if (compact) 56.dp else 64.dp)
                        .clip(CircleShape)
                        .background(Silver)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onPlayPause,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (player.playbackState == Player.STATE_BUFFERING) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Ink,
                            strokeWidth = 1.8.dp,
                            trackColor = Silver.copy(alpha = 0.3f),
                        )
                    } else {
                        ManaIcon(
                            icon = if (player.playing) ManaIcon.PAUSE else ManaIcon.PLAY,
                            modifier = Modifier.size(if (compact) 22.dp else 25.dp),
                            tint = Ink,
                        )
                    }
                }
                ManaIconButton(
                    icon = ManaIcon.NEXT,
                    contentDescription = tr("Next"),
                    onClick = onNext,
                    modifier = Modifier.size(46.dp),
                    iconSize = 24.dp,
                    tint = Silver,
                )
                ManaIconButton(
                    icon = if (player.repeatOne) ManaIcon.REPEAT_ONE else ManaIcon.REPEAT,
                    contentDescription = tr("Repeat"),
                    onClick = onCycleRepeat,
                    modifier = Modifier.size(46.dp),
                    iconSize = 20.dp,
                    tint = if (player.repeatMode != Player.REPEAT_MODE_OFF) Silver else Muted,
                )
            }

            Spacer(Modifier.height(if (compact) 2.dp else 8.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                ExtraButton(
                    icon = ManaIcon.QUEUE,
                    label = tr("Queue"),
                    active = player.queueSize > 0,
                    onClick = onOpenQueue,
                    modifier = Modifier.weight(1f),
                )
                ExtraButton(
                    icon = ManaIcon.EQUALIZER,
                    label = tr("EQ"),
                    active = settings.equalizerEnabled,
                    onClick = onOpenEqualizer,
                    modifier = Modifier.weight(1f),
                )
                ExtraButton(
                    icon = ManaIcon.SLEEP,
                    label = tr("Sleep"),
                    active = sleepActive,
                    onClick = onOpenSleepTimer,
                    modifier = Modifier.weight(1f),
                )
                ExtraButton(
                    icon = if (isFavorite) ManaIcon.HEART_FILLED else ManaIcon.HEART,
                    label = tr("Favorite"),
                    active = isFavorite,
                    onClick = onToggleFavorite,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.weight(if (compact) 0.15f else 0.35f))
            if (!compact) {
                Text(
                    text = tr("LOCAL LIBRARY  ·  MANACODE"),
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted,
                    modifier = Modifier.padding(bottom = 12.dp),
                )
            } else {
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun ExtraButton(
    icon: ManaIcon,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tint = if (active) Silver else Muted
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ManaIcon(icon, Modifier.size(21.dp), tint = tint)
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = tint)
    }
}

@Composable
private fun EmptyNowPlaying(
    onBack: () -> Unit,
    onBrowse: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.fillMaxWidth().height(52.dp)) {
            ManaIconButton(
                icon = ManaIcon.CHEVRON_DOWN,
                contentDescription = tr("Close player"),
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart).size(40.dp),
                iconSize = 21.dp,
                tint = Muted,
            )
            Text(
                text = tr("MANAUDIO"),
                style = MaterialTheme.typography.labelSmall,
                color = Muted,
                modifier = Modifier.align(Alignment.Center),
            )
        }
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(112.dp)
                .clip(CircleShape)
                .background(com.manacode.manaudio.ui.theme.Surface)
                .border(1.dp, Raised, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            ManaIcon(ManaIcon.CAVA, Modifier.size(34.dp), tint = Muted)
        }
        Spacer(Modifier.height(22.dp))
        Text(
            text = tr("Nothing playing"),
            style = MaterialTheme.typography.headlineLarge,
            color = Silver,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = tr("Pick a song from the library and the visualizer will come alive."),
            style = MaterialTheme.typography.bodyMedium,
            color = Muted,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(22.dp))
        ManaPillButton(label = tr("Browse library"), onClick = onBrowse, icon = ManaIcon.LIBRARY)
        Spacer(Modifier.weight(1f))
        Text(
            text = tr("LOCAL LIBRARY  ·  MANACODE"),
            style = MaterialTheme.typography.labelSmall,
            color = Muted,
            modifier = Modifier.padding(bottom = 16.dp),
        )
    }
}
