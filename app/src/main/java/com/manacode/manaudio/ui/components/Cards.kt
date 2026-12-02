package com.manacode.manaudio.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.manacode.manaudio.data.Album
import com.manacode.manaudio.data.Playlist
import com.manacode.manaudio.data.Track
import com.manacode.manaudio.ui.formatLongDuration
import com.manacode.manaudio.ui.tr
import com.manacode.manaudio.ui.trackCount
import com.manacode.manaudio.ui.theme.Ink
import com.manacode.manaudio.ui.theme.Muted
import com.manacode.manaudio.ui.theme.Raised
import com.manacode.manaudio.ui.theme.Silver
import com.manacode.manaudio.ui.theme.Surface

@Composable
fun AlbumCard(
    album: Album,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    width: Dp? = 138.dp,
    revealIndex: Int = 0,
) {
    Column(
        modifier = modifier
            .then(rememberAlbumRevealModifier(revealIndex))
            .then(if (width != null) Modifier.width(width) else Modifier)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
    ) {
        TrackArtwork(
            track = album.artworkTrack,
            modifier = Modifier.fillMaxWidth().aspectRatio(1f),
            corner = 7.dp,
            requestSize = 384,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = album.name,
            style = MaterialTheme.typography.titleSmall,
            color = Silver,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(1.dp))
        Text(
            text = album.artist,
            style = MaterialTheme.typography.bodySmall,
            color = Muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun PlaylistMosaic(
    tracks: List<Track>,
    modifier: Modifier = Modifier,
    corner: Dp = 7.dp,
) {
    val shape = RoundedCornerShape(corner)
    Box(modifier.clip(shape).background(Ink)) {
        if (tracks.isEmpty()) {
            TrackArtwork(
                track = null,
                modifier = Modifier.fillMaxSize(),
                corner = 0.dp,
                showLabel = false,
                requestSize = 256,
            )
        } else if (tracks.size == 1) {
            TrackArtwork(
                track = tracks.first(),
                modifier = Modifier.fillMaxSize(),
                corner = 0.dp,
                requestSize = 256,
            )
        } else {
            Column(Modifier.fillMaxSize()) {
                Row(Modifier.weight(1f).fillMaxWidth()) {
                    MosaicCell(tracks[0], Modifier.weight(1f).fillMaxHeight())
                    MosaicCell(tracks[1], Modifier.weight(1f).fillMaxHeight())
                }
                Row(Modifier.weight(1f).fillMaxWidth()) {
                    MosaicCell(tracks[2 % tracks.size], Modifier.weight(1f).fillMaxHeight())
                    MosaicCell(tracks[3 % tracks.size], Modifier.weight(1f).fillMaxHeight())
                }
            }
        }
    }
}

@Composable
private fun MosaicCell(track: Track, modifier: Modifier = Modifier) {
    TrackArtwork(
        track = track,
        modifier = modifier.padding(0.5.dp),
        corner = 0.dp,
        requestSize = 192,
    )
}

@Composable
fun PlaylistCard(
    playlist: Playlist,
    tracks: List<Track>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = 164.dp,
) {
    Column(
        modifier = modifier
            .width(width)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
    ) {
        PlaylistMosaic(
            tracks = tracks,
            modifier = Modifier.fillMaxWidth().aspectRatio(1f),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = playlist.name,
            style = MaterialTheme.typography.titleSmall,
            color = Silver,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(1.dp))
        Text(
            text = trackCount(tracks.size),
            style = MaterialTheme.typography.bodySmall,
            color = Muted,
            maxLines = 1,
        )
    }
}

@Composable
fun PlaylistListRow(
    playlist: Playlist,
    tracks: List<Track>,
    onClick: () -> Unit,
    onMore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 20.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PlaylistMosaic(
            tracks = tracks,
            modifier = Modifier.width(58.dp).aspectRatio(1f),
            corner = 7.dp,
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = playlist.name,
                style = MaterialTheme.typography.titleMedium,
                color = Silver,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = buildString {
                    append(trackCount(tracks.size))
                    if (tracks.isNotEmpty()) {
                        append(tr(" · "))
                        append(formatLongDuration(tracks.sumOf { it.duration }))
                    }
                },
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
                maxLines = 1,
            )
        }
        ManaIconButton(
            icon = ManaIcon.CHEVRON_RIGHT,
            contentDescription = tr("Open playlist"),
            onClick = onMore,
            modifier = Modifier.width(34.dp).height(34.dp),
            iconSize = 18.dp,
            tint = Muted,
        )
    }
}

@Composable
fun SmartListCard(
    icon: ManaIcon,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Surface)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(42.dp)
                .height(42.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Raised.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center,
        ) {
            ManaIcon(icon, Modifier.width(20.dp).height(20.dp), tint = Silver)
        }
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = Silver, maxLines = 1)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Muted, maxLines = 1)
        }
    }
}

@Composable
fun ArtistListRow(
    name: String,
    track: Track,
    songLabel: String,
    albumLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 20.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TrackArtwork(
            track = track,
            modifier = Modifier.width(50.dp).height(50.dp),
            corner = 25.dp,
            requestSize = 192,
        )
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f)) {
            Text(name, style = MaterialTheme.typography.titleMedium, color = Silver, maxLines = 1)
            Spacer(Modifier.height(2.dp))
            Text(tr("$songLabel · $albumLabel"), style = MaterialTheme.typography.bodySmall, color = Muted, maxLines = 1)
        }
        ManaIcon(ManaIcon.CHEVRON_RIGHT, Modifier.width(18.dp).height(18.dp), tint = Raised)
    }
}

@Composable
fun FolderListRow(
    name: String,
    path: String,
    countLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 20.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(46.dp)
                .height(46.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(Surface),
            contentAlignment = Alignment.Center,
        ) {
            ManaIcon(ManaIcon.FOLDER, Modifier.width(21.dp).height(21.dp), tint = Muted)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(name, style = MaterialTheme.typography.titleMedium, color = Silver, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(2.dp))
            Text(path, style = MaterialTheme.typography.bodySmall, color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text(countLabel, style = MaterialTheme.typography.labelMedium, color = Muted)
    }
}
