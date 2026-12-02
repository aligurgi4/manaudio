package com.manacode.manaudio.ui.components

import com.manacode.manaudio.ui.tr

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.manacode.manaudio.data.PlayerUiState
import com.manacode.manaudio.data.Track
import com.manacode.manaudio.ui.theme.Raised
import com.manacode.manaudio.ui.theme.Silver
import com.manacode.manaudio.ui.theme.Surface
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween

@Composable
fun MiniPlayer(
    state: PlayerUiState,
    track: Track?,
    onClick: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    showMiniCava: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(14.dp)
    val fraction = if (state.duration > 0L) {
        (state.position.toFloat() / state.duration.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .clip(shape)
            .background(Surface)
            .border(1.dp, Raised, shape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
    ) {
        Box(Modifier.fillMaxWidth().height(2.dp).background(Raised)) {
            if (fraction > 0f) {
                Box(
                    Modifier
                        .fillMaxWidth(fraction)
                        .height(2.dp)
                        .background(Silver),
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 9.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AnimatedContent(
                targetState = track,
                transitionSpec = {
                    (fadeIn(tween(180)) + slideInVertically(tween(180)) { it / 7 }) togetherWith
                        (fadeOut(tween(140)) + slideOutVertically(tween(140)) { -it / 7 })
                },
                label = "miniPlayerArtwork",
            ) { shownTrack ->
                TrackArtwork(
                    track = shownTrack,
                    modifier = Modifier.size(40.dp),
                    corner = 7.dp,
                    requestSize = 192,
                )
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                AnimatedContent(
                    targetState = state.title.ifBlank { tr("Nothing playing") },
                    transitionSpec = {
                        (fadeIn(tween(180)) + slideInVertically(tween(180)) { it / 6 }) togetherWith
                            (fadeOut(tween(140)) + slideOutVertically(tween(140)) { -it / 6 })
                    },
                    label = "miniPlayerTitle",
                ) { title ->
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = Silver,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(1.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = state.artist.ifBlank { tr("Manaudio") },
                        style = MaterialTheme.typography.bodySmall,
                        color = com.manacode.manaudio.ui.theme.Muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Spacer(Modifier.width(7.dp))
                    if (showMiniCava) {
                        Spacer(Modifier.width(7.dp))
                        PlayingIndicator(
                            playing = state.playing,
                            modifier = Modifier.size(width = 12.dp, height = 10.dp),
                            tint = com.manacode.manaudio.ui.theme.Muted,
                        )
                    }
                }
            }
            ManaIconButton(
                icon = if (state.playing) ManaIcon.PAUSE else ManaIcon.PLAY,
                contentDescription = if (state.playing) tr("Pause") else tr("Play"),
                onClick = onTogglePlay,
                modifier = Modifier.size(36.dp),
                iconSize = 18.dp,
                tint = Silver,
            )
            ManaIconButton(
                icon = ManaIcon.NEXT,
                contentDescription = tr("Next"),
                onClick = onNext,
                modifier = Modifier.size(36.dp),
                iconSize = 18.dp,
                tint = Silver,
            )
        }
    }
}
