package com.manacode.manaudio.ui.sheets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.manacode.manaudio.data.AppSettings
import com.manacode.manaudio.data.EqualizerPresets
import com.manacode.manaudio.data.Playlist
import com.manacode.manaudio.data.PlayerUiState
import com.manacode.manaudio.data.Track
import com.manacode.manaudio.playback.QueueEntry
import com.manacode.manaudio.ui.clockString
import com.manacode.manaudio.ui.components.ManaChip
import com.manacode.manaudio.ui.components.ManaDialog
import com.manacode.manaudio.ui.components.ManaIcon
import com.manacode.manaudio.ui.components.ManaIconButton
import com.manacode.manaudio.ui.components.ManaPillButton
import com.manacode.manaudio.ui.components.ManaSheet
import com.manacode.manaudio.ui.components.ManaSlider
import com.manacode.manaudio.ui.components.ManaSwitch
import com.manacode.manaudio.ui.components.ManaTextField
import com.manacode.manaudio.ui.components.PlaylistMosaic
import com.manacode.manaudio.ui.components.PlayingIndicator
import com.manacode.manaudio.ui.components.TrackArtwork
import com.manacode.manaudio.ui.formatBytes
import com.manacode.manaudio.ui.formatDuration
import com.manacode.manaudio.ui.formatLongDuration
import com.manacode.manaudio.ui.formatSigned
import com.manacode.manaudio.ui.songCount
import com.manacode.manaudio.ui.tr
import com.manacode.manaudio.ui.theme.Ink
import com.manacode.manaudio.ui.theme.Muted
import com.manacode.manaudio.ui.theme.Raised
import com.manacode.manaudio.ui.theme.Silver
import com.manacode.manaudio.ui.theme.Surface
import com.manacode.manaudio.ui.trackCount
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun TrackMenuSheet(
    track: Track,
    isFavorite: Boolean,
    playlistName: String?,
    onDismiss: () -> Unit,
    onPlayNext: () -> Unit,
    onAddToQueue: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onToggleFavorite: () -> Unit,
    onGoToAlbum: () -> Unit,
    onGoToArtist: () -> Unit,
    onRemoveFromPlaylist: (() -> Unit)?,
    onShare: () -> Unit,
    onInfo: () -> Unit,
) {
    ManaSheet(onDismiss = onDismiss) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 4.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TrackArtwork(
                track = track,
                modifier = Modifier.size(58.dp),
                corner = 8.dp,
                requestSize = 256,
            )
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Silver,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = track.displayArtist,
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            ManaIconButton(
                icon = if (isFavorite) ManaIcon.HEART_FILLED else ManaIcon.HEART,
                contentDescription = tr("Favorite"),
                onClick = onToggleFavorite,
                iconSize = 21.dp,
                tint = if (isFavorite) Silver else Muted,
            )
        }
        LazyColumn(Modifier.fillMaxWidth().heightIn(max = 520.dp)) {
            item { MenuDivider() }
            item { MenuRow(ManaIcon.NEXT, tr("Play next"), onPlayNext) }
            item { MenuRow(ManaIcon.QUEUE, tr("Add to queue"), onAddToQueue) }
            item { MenuRow(ManaIcon.ADD_PLAYLIST, tr("Add to playlist"), onAddToPlaylist) }
            item {
                MenuRow(
                    icon = if (isFavorite) ManaIcon.HEART_FILLED else ManaIcon.HEART,
                    label = if (isFavorite) tr("Remove from favorites") else tr("Add to favorites"),
                    onClick = onToggleFavorite,
                )
            }
            item { MenuRow(ManaIcon.ALBUM, tr("Go to album"), onGoToAlbum) }
            item { MenuRow(ManaIcon.ARTIST, tr("Go to artist"), onGoToArtist) }
            if (onRemoveFromPlaylist != null) {
                item {
                    MenuRow(
                        icon = ManaIcon.TRASH,
                        label = if (playlistName != null) tr("Remove from $playlistName") else tr("Remove from playlist"),
                        onClick = onRemoveFromPlaylist,
                    )
                }
            }
            item { MenuRow(ManaIcon.SHARE, tr("Share"), onShare) }
            item { MenuRow(ManaIcon.INFO, tr("Track details"), onInfo) }
            item { Spacer(Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun MenuRow(
    icon: ManaIcon,
    label: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ManaIcon(icon, Modifier.size(19.dp), tint = Muted)
        Spacer(Modifier.width(14.dp))
        Text(label, style = MaterialTheme.typography.titleMedium, color = Silver)
    }
}

@Composable
private fun MenuDivider() {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 4.dp)
            .height(1.dp)
            .background(Raised),
    )
}

@Composable
fun QueueSheet(
    player: PlayerUiState,
    entries: List<QueueEntry>,
    trackLookup: (Long) -> Track?,
    onDismiss: () -> Unit,
    onJump: (Int) -> Unit,
    onRemove: (Int) -> Unit,
    onClear: () -> Unit,
) {
    ManaSheet(onDismiss = onDismiss) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 4.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(tr("Queue"), style = MaterialTheme.typography.titleLarge, color = Silver)
                Text(
                    text = if (entries.isEmpty()) tr("Empty") else tr("${entries.size} items"),
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }
            if (entries.isNotEmpty()) {
                Text(
                    text = tr("Clear"),
                    style = MaterialTheme.typography.labelLarge,
                    color = Muted,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onClear,
                        )
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                )
            }
        }
        if (entries.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                ManaIcon(ManaIcon.QUEUE, Modifier.size(26.dp), tint = Muted)
                Spacer(Modifier.height(10.dp))
                Text(tr("Nothing queued"), style = MaterialTheme.typography.titleMedium, color = Silver)
                Spacer(Modifier.height(3.dp))
                Text(
                    text = tr("Play an album or use a track menu to add songs."),
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            LazyColumn(Modifier.fillMaxWidth().heightIn(max = 470.dp)) {
                items(entries, key = { tr("${it.index}:${it.trackId}") }) { entry ->
                    val current = entry.index == player.currentIndex
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 2.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(if (current) Raised.copy(alpha = 0.42f) else androidx.compose.ui.graphics.Color.Transparent)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) { onJump(entry.index) }
                            .padding(horizontal = 8.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TrackArtwork(
                            track = trackLookup(entry.trackId),
                            modifier = Modifier.size(40.dp),
                            corner = 6.dp,
                            requestSize = 160,
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = entry.title.ifBlank { tr("Untitled") },
                                style = MaterialTheme.typography.titleSmall,
                                color = if (current) Silver else Silver.copy(alpha = 0.86f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = entry.artist.ifBlank { tr("Unknown Artist") },
                                style = MaterialTheme.typography.bodySmall,
                                color = Muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (current) {
                            PlayingIndicator(playing = player.playing, tint = Silver)
                            Spacer(Modifier.width(4.dp))
                        } else {
                            Text(
                                text = formatDuration(entry.duration),
                                style = MaterialTheme.typography.labelMedium,
                                color = Muted,
                                modifier = Modifier.padding(horizontal = 5.dp),
                            )
                        }
                        ManaIconButton(
                            icon = ManaIcon.CLOSE,
                            contentDescription = tr("Remove from queue"),
                            onClick = { onRemove(entry.index) },
                            modifier = Modifier.size(30.dp),
                            iconSize = 14.dp,
                            tint = Muted,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EqualizerSheet(
    settings: AppSettings,
    onUpdate: (AppSettings) -> Unit,
    onDismiss: () -> Unit,
) {
    val labels = listOf(tr("60"), tr("230"), tr("910"), tr("3.6k"), tr("14k"))
    ManaSheet(onDismiss = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(tr("Equalizer"), style = MaterialTheme.typography.titleLarge, color = Silver)
                    Text(
                        text = if (settings.equalizerEnabled) tr("Five bands · bass boost") else tr("Off"),
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                    )
                }
                ManaSwitch(
                    checked = settings.equalizerEnabled,
                    onCheckedChange = { onUpdate(settings.copy(equalizerEnabled = it)) },
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(tr("PRESET"), style = MaterialTheme.typography.labelSmall, color = Muted)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                items(EqualizerPresets.all.withIndex().toList(), key = { it.index }) { indexed ->
                    ManaChip(
                        label = tr(indexed.value.name),
                        selected = settings.equalizerPreset == indexed.index,
                        onClick = {
                            onUpdate(
                                settings.copy(
                                    equalizerPreset = indexed.index,
                                    equalizerBands = indexed.value.bands,
                                    equalizerEnabled = true,
                                )
                            )
                        },
                    )
                }
                item {
                    ManaChip(
                        label = tr("Custom"),
                        selected = settings.equalizerPreset == EqualizerPresets.CUSTOM,
                        onClick = {
                            onUpdate(settings.copy(equalizerPreset = EqualizerPresets.CUSTOM))
                        },
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            labels.forEachIndexed { index, label ->
                val value = settings.equalizerBands.getOrElse(index) { 0f }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = Muted,
                        modifier = Modifier.width(38.dp),
                    )
                    ManaSlider(
                        value = ((value + 12f) / 24f).coerceIn(0f, 1f),
                        onValueChange = { fraction ->
                            val db = (fraction * 24f - 12f).coerceIn(-12f, 12f)
                            val bands = settings.equalizerBands.toMutableList()
                            while (bands.size < 5) bands.add(0f)
                            bands[index] = (db * 2f).roundToInt() / 2f
                            onUpdate(
                                settings.copy(
                                    equalizerBands = bands,
                                    equalizerPreset = EqualizerPresets.CUSTOM,
                                    equalizerEnabled = true,
                                )
                            )
                        },
                        modifier = Modifier.weight(1f),
                        enabled = settings.equalizerEnabled,
                    )
                    Text(
                        text = formatSigned(value),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (settings.equalizerEnabled) Silver else Muted,
                        modifier = Modifier.width(36.dp),
                        textAlign = TextAlign.End,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(tr("BASS BOOST"), style = MaterialTheme.typography.labelSmall, color = Muted)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                ManaSlider(
                    value = settings.bassBoost / 1000f,
                    onValueChange = {
                        onUpdate(
                            settings.copy(
                                bassBoost = (it * 1000f).roundToInt().coerceIn(0, 1000),
                                equalizerEnabled = true,
                            )
                        )
                    },
                    modifier = Modifier.weight(1f),
                    enabled = settings.equalizerEnabled,
                )
                Text(
                    text = tr("${(settings.bassBoost / 10f).roundToInt()}%"),
                    style = MaterialTheme.typography.labelMedium,
                    color = Muted,
                    modifier = Modifier.width(42.dp),
                    textAlign = TextAlign.End,
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = tr("Effects apply to the current audio session. Some Bluetooth outputs may ignore them."),
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
fun SleepTimerSheet(
    settings: AppSettings,
    onSet: (Int) -> Unit,
    onCancel: () -> Unit,
    onDismiss: () -> Unit,
) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(settings.sleepTimerEnd) {
        while (settings.sleepTimerEnd > System.currentTimeMillis()) {
            now = System.currentTimeMillis()
            delay(1000L)
        }
        now = System.currentTimeMillis()
    }
    val remaining = (settings.sleepTimerEnd - now).coerceAtLeast(0L)

    ManaSheet(onDismiss = onDismiss) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            Text(tr("Sleep timer"), style = MaterialTheme.typography.titleLarge, color = Silver)
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (remaining > 0L) tr("Pausing in ${clockString(remaining)}") else tr("Pause playback after a set time."),
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
            if (remaining > 0L) {
                Spacer(Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Surface)
                        .border(1.dp, Raised, RoundedCornerShape(14.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = clockString(remaining),
                        style = MaterialTheme.typography.displayMedium,
                        color = Silver,
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            listOf(5, 10, 15, 30, 45, 60, 90).chunked(3).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    row.forEach { minutes ->
                        ManaPillButton(
                            label = tr("$minutes min"),
                            onClick = { onSet(minutes) },
                            filled = false,
                            compact = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    repeat(3 - row.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
            if (remaining > 0L) {
                Spacer(Modifier.height(8.dp))
                ManaPillButton(
                    label = tr("Cancel timer"),
                    onClick = onCancel,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = tr("The timer pauses playback and keeps the current track ready to resume."),
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
fun AddToPlaylistSheet(
    trackTotal: Int,
    playlists: List<Playlist>,
    tracksFor: (Playlist) -> List<Track>,
    onDismiss: () -> Unit,
    onAdd: (Playlist) -> Unit,
    onCreateNew: () -> Unit,
) {
    ManaSheet(onDismiss = onDismiss) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 4.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(tr("Add to playlist"), style = MaterialTheme.typography.titleLarge, color = Silver)
                Text(trackCount(trackTotal), style = MaterialTheme.typography.bodySmall, color = Muted)
            }
            ManaIconButton(
                icon = ManaIcon.PLUS,
                contentDescription = tr("New playlist"),
                onClick = onCreateNew,
                iconSize = 20.dp,
                tint = Muted,
            )
        }
        if (playlists.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(tr("No playlists yet"), style = MaterialTheme.typography.titleMedium, color = Silver)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = tr("Create one and these tracks will be added right away."),
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(14.dp))
                ManaPillButton(label = tr("New playlist"), onClick = onCreateNew, icon = ManaIcon.PLUS, compact = true)
            }
        } else {
            LazyColumn(Modifier.fillMaxWidth().heightIn(max = 430.dp)) {
                items(playlists, key = { it.id }) { playlist ->
                    val tracks = tracksFor(playlist)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) { onAdd(playlist) }
                            .padding(horizontal = 8.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        PlaylistMosaic(
                            tracks = tracks,
                            modifier = Modifier.size(42.dp),
                            corner = 7.dp,
                        )
                        Spacer(Modifier.width(11.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = playlist.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = Silver,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = trackCount(playlist.trackIds.size),
                                style = MaterialTheme.typography.bodySmall,
                                color = Muted,
                            )
                        }
                        ManaIcon(ManaIcon.PLUS, Modifier.size(17.dp), tint = Muted)
                    }
                }
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onCreateNew,
                            )
                            .padding(horizontal = 8.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ManaIcon(ManaIcon.ADD_PLAYLIST, Modifier.size(19.dp), tint = Muted)
                        Spacer(Modifier.width(14.dp))
                        Text(tr("New playlist"), style = MaterialTheme.typography.titleMedium, color = Silver)
                    }
                }
            }
        }
    }
}

@Composable
fun CreatePlaylistDialog(
    pendingTrackCount: Int,
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit,
) {
    var name by remember { mutableStateOf(tr("")) }
    ManaDialog(
        title = tr("New playlist"),
        confirmLabel = tr("Create"),
        onConfirm = {
            if (name.isNotBlank()) {
                onCreate(name.trim())
                onDismiss()
            }
        },
        onDismiss = onDismiss,
        message = if (pendingTrackCount > 0) {
            tr("The ${trackCount(pendingTrackCount)} you selected will be added.")
        } else {
            tr("Name a sequence, then add tracks from any menu.")
        },
    ) {
        ManaTextField(
            value = name,
            onValueChange = { name = it.take(64) },
            placeholder = tr("Playlist name"),
        )
    }
}

@Composable
fun TrackInfoDialog(
    track: Track,
    onDismiss: () -> Unit,
) {
    ManaDialog(
        title = tr("Track details"),
        confirmLabel = tr("Close"),
        onConfirm = onDismiss,
        onDismiss = onDismiss,
    ) {
        Column(Modifier.fillMaxWidth()) {
            InfoLine(tr("Title"), track.title)
            InfoLine(tr("Artist"), track.displayArtist)
            InfoLine(tr("Album"), track.displayAlbum)
            InfoLine(tr("Duration"), formatDuration(track.duration))
            InfoLine(tr("Folder"), track.folder)
            InfoLine(tr("Format"), track.mimeType.ifBlank { tr("Unknown") })
            InfoLine(tr("Size"), formatBytes(track.size))
            InfoLine(tr("Year"), if (track.year > 0) track.year.toString() else tr("Unknown"))
            InfoLine(tr("Track no."), if (track.trackNumber > 0) track.trackNumber.toString() else tr("—"))
            InfoLine(tr("Media ID"), track.id.toString())
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Muted,
            modifier = Modifier.width(82.dp),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = Silver,
            modifier = Modifier.weight(1f),
        )
    }
}
