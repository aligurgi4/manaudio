package com.manacode.manaudio.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.manacode.manaudio.data.Album
import com.manacode.manaudio.data.Artist
import com.manacode.manaudio.data.Folder
import com.manacode.manaudio.data.LibrarySnapshot
import com.manacode.manaudio.data.Playlist
import com.manacode.manaudio.data.PlayerUiState
import com.manacode.manaudio.data.Track
import com.manacode.manaudio.ui.albumCount
import com.manacode.manaudio.ui.components.AlbumCard
import com.manacode.manaudio.ui.components.EmptyState
import com.manacode.manaudio.ui.components.ManaDialog
import com.manacode.manaudio.ui.components.ManaIcon
import com.manacode.manaudio.ui.components.ManaIconButton
import com.manacode.manaudio.ui.components.ManaPillButton
import com.manacode.manaudio.ui.components.ManaSheet
import com.manacode.manaudio.ui.components.ManaTextField
import com.manacode.manaudio.ui.components.PlaylistMosaic
import com.manacode.manaudio.ui.components.ScreenHeader
import com.manacode.manaudio.ui.components.SectionHeader
import com.manacode.manaudio.ui.components.TrackArtwork
import com.manacode.manaudio.ui.components.TrackRow
import com.manacode.manaudio.ui.formatLongDuration
import com.manacode.manaudio.ui.songCount
import com.manacode.manaudio.ui.tr
import com.manacode.manaudio.ui.theme.Muted
import com.manacode.manaudio.ui.theme.Raised
import com.manacode.manaudio.ui.theme.Silver
import com.manacode.manaudio.ui.theme.Surface
import com.manacode.manaudio.ui.trackCount

@Composable
fun AlbumDetailScreen(
    album: Album,
    player: PlayerUiState,
    onBack: () -> Unit,
    onPlay: (List<Track>, Int) -> Unit,
    onShuffle: (List<Track>) -> Unit,
    onAddToQueue: (List<Track>) -> Unit,
    onOpenArtist: (String) -> Unit,
    onTrackMenu: (Track) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize().statusBarsPadding()) {
        ScreenHeader(
            title = tr("Album"),
            onBack = onBack,
            actions = {
                ManaIconButton(
                    icon = ManaIcon.QUEUE,
                    contentDescription = tr("Add album to queue"),
                    onClick = { onAddToQueue(album.tracks) },
                    iconSize = 20.dp,
                    tint = Muted,
                )
            },
        )
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 26.dp),
        ) {
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(Modifier.height(6.dp))
                    TrackArtwork(
                        track = album.artworkTrack,
                        modifier = Modifier
                            .size(210.dp)
                            .border(1.dp, Raised, RoundedCornerShape(7.dp)),
                        corner = 7.dp,
                        showLabel = true,
                        requestSize = 640,
                    )
                    Spacer(Modifier.height(20.dp))
                    Text(
                        text = album.name,
                        style = MaterialTheme.typography.headlineLarge,
                        color = Silver,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 28.dp),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = album.artist,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Muted,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) { onOpenArtist(album.artist) }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = buildString {
                            append(songCount(album.tracks.size))
                            append(tr(" · "))
                            append(formatLongDuration(album.duration))
                            if (album.year > 0) {
                                append(tr(" · "))
                                append(album.year)
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                    )
                    Spacer(Modifier.height(18.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ManaPillButton(
                            label = tr("Play"),
                            onClick = { onPlay(album.tracks, 0) },
                            icon = ManaIcon.PLAY,
                            compact = true,
                        )
                        ManaPillButton(
                            label = tr("Shuffle"),
                            onClick = { onShuffle(album.tracks) },
                            icon = ManaIcon.SHUFFLE,
                            filled = false,
                            compact = true,
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
            itemsIndexed(album.tracks, key = { _, track -> track.id }) { index, track ->
                TrackRow(
                    track = track,
                    isCurrent = player.trackId == track.id,
                    isPlaying = player.playing,
                    onClick = { onPlay(album.tracks, index) },
                    onMore = { onTrackMenu(track) },
                )
            }
        }
    }
}

@Composable
fun ArtistDetailScreen(
    artist: Artist,
    library: LibrarySnapshot,
    player: PlayerUiState,
    onBack: () -> Unit,
    onPlay: (List<Track>, Int) -> Unit,
    onShuffle: (List<Track>) -> Unit,
    onAddToQueue: (List<Track>) -> Unit,
    onOpenAlbum: (Album) -> Unit,
    onTrackMenu: (Track) -> Unit,
    modifier: Modifier = Modifier,
) {
    val albums = remember(artist, library) {
        library.albums.filter { album ->
            album.tracks.any { it.displayArtist.equals(artist.name, ignoreCase = true) }
        }
    }
    val sortedTracks = remember(artist) {
        artist.tracks.sortedWith(
            compareBy<Track> { it.displayAlbum.lowercase() }
                .thenBy { if (it.trackNumber > 0) it.trackNumber else Int.MAX_VALUE }
                .thenBy { it.title.lowercase() }
        )
    }

    Column(modifier.fillMaxSize().statusBarsPadding()) {
        ScreenHeader(
            title = tr("Artist"),
            onBack = onBack,
            actions = {
                ManaIconButton(
                    icon = ManaIcon.QUEUE,
                    contentDescription = tr("Add artist to queue"),
                    onClick = { onAddToQueue(sortedTracks) },
                    iconSize = 20.dp,
                    tint = Muted,
                )
            },
        )
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 26.dp),
        ) {
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(Modifier.height(6.dp))
                    TrackArtwork(
                        track = artist.artworkTrack,
                        modifier = Modifier
                            .size(152.dp)
                            .border(1.dp, Raised, CircleShape),
                        corner = 76.dp,
                        requestSize = 512,
                    )
                    Spacer(Modifier.height(20.dp))
                    Text(
                        text = artist.name,
                        style = MaterialTheme.typography.headlineLarge,
                        color = Silver,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 28.dp),
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = tr("${songCount(artist.tracks.size)} · ${albumCount(artist.albumCount)}"),
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                    )
                    Spacer(Modifier.height(18.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ManaPillButton(
                            label = tr("Play"),
                            onClick = { onPlay(sortedTracks, 0) },
                            icon = ManaIcon.PLAY,
                            compact = true,
                        )
                        ManaPillButton(
                            label = tr("Shuffle"),
                            onClick = { onShuffle(sortedTracks) },
                            icon = ManaIcon.SHUFFLE,
                            filled = false,
                            compact = true,
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
            if (albums.isNotEmpty()) {
                item {
                    SectionHeader(tr("Albums"))
                }
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        itemsIndexed(albums, key = { _, album -> album.key }) { index, album ->
                            AlbumCard(album = album, onClick = { onOpenAlbum(album) }, revealIndex = index)
                        }
                    }
                }
            }
            item { SectionHeader(tr("Songs")) }
            itemsIndexed(sortedTracks, key = { _, track -> track.id }) { index, track ->
                TrackRow(
                    track = track,
                    isCurrent = player.trackId == track.id,
                    isPlaying = player.playing,
                    onClick = { onPlay(sortedTracks, index) },
                    onMore = { onTrackMenu(track) },
                )
            }
        }
    }
}

@Composable
fun FolderDetailScreen(
    folder: Folder,
    player: PlayerUiState,
    onBack: () -> Unit,
    onPlay: (List<Track>, Int) -> Unit,
    onShuffle: (List<Track>) -> Unit,
    onAddToQueue: (List<Track>) -> Unit,
    onTrackMenu: (Track) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tracks = folder.tracks
    Column(modifier.fillMaxSize().statusBarsPadding()) {
        ScreenHeader(
            title = tr("Folder"),
            onBack = onBack,
            actions = {
                ManaIconButton(
                    icon = ManaIcon.QUEUE,
                    contentDescription = tr("Add folder to queue"),
                    onClick = { onAddToQueue(tracks) },
                    iconSize = 20.dp,
                    tint = Muted,
                )
            },
        )
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 26.dp),
        ) {
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .size(126.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Surface)
                            .border(1.dp, Raised, RoundedCornerShape(20.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        ManaIcon(ManaIcon.FOLDER, Modifier.size(42.dp), tint = Muted)
                    }
                    Spacer(Modifier.height(18.dp))
                    Text(
                        text = folder.name,
                        style = MaterialTheme.typography.headlineLarge,
                        color = Silver,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 28.dp),
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = folder.parent,
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 30.dp),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = tr("${songCount(tracks.size)} · ${formatLongDuration(tracks.sumOf { it.duration })}"),
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                    )
                    Spacer(Modifier.height(18.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ManaPillButton(
                            label = tr("Play"),
                            onClick = { onPlay(tracks, 0) },
                            icon = ManaIcon.PLAY,
                            compact = true,
                        )
                        ManaPillButton(
                            label = tr("Shuffle"),
                            onClick = { onShuffle(tracks) },
                            icon = ManaIcon.SHUFFLE,
                            filled = false,
                            compact = true,
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
            itemsIndexed(tracks, key = { _, track -> track.id }) { index, track ->
                TrackRow(
                    track = track,
                    isCurrent = player.trackId == track.id,
                    isPlaying = player.playing,
                    onClick = { onPlay(tracks, index) },
                    onMore = { onTrackMenu(track) },
                )
            }
        }
    }
}

@Composable
fun TrackListScreen(
    title: String,
    subtitle: String,
    icon: ManaIcon,
    tracks: List<Track>,
    emptyTitle: String,
    emptyMessage: String,
    player: PlayerUiState,
    onBack: () -> Unit,
    onPlay: (List<Track>, Int) -> Unit,
    onShuffle: (List<Track>) -> Unit,
    onAddToQueue: (List<Track>) -> Unit,
    onTrackMenu: (Track) -> Unit,
    onBrowse: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize().statusBarsPadding()) {
        ScreenHeader(
            title = title,
            onBack = onBack,
            actions = {
                if (tracks.isNotEmpty()) {
                    ManaIconButton(
                        icon = ManaIcon.QUEUE,
                        contentDescription = tr("Add to queue"),
                        onClick = { onAddToQueue(tracks) },
                        iconSize = 20.dp,
                        tint = Muted,
                    )
                }
            },
        )
        if (tracks.isEmpty()) {
            EmptyState(
                icon = icon,
                title = emptyTitle,
                message = emptyMessage,
                modifier = Modifier.weight(1f),
                actionLabel = if (onBrowse != null) tr("Browse library") else null,
                onAction = onBrowse,
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 26.dp),
            ) {
                item {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Spacer(Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .size(112.dp)
                                .clip(CircleShape)
                                .background(Surface)
                                .border(1.dp, Raised, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            ManaIcon(icon, Modifier.size(34.dp), tint = Silver)
                        }
                        Spacer(Modifier.height(18.dp))
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineLarge,
                            color = Silver,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(5.dp))
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(18.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ManaPillButton(
                                label = tr("Play"),
                                onClick = { onPlay(tracks, 0) },
                                icon = ManaIcon.PLAY,
                                compact = true,
                            )
                            ManaPillButton(
                                label = tr("Shuffle"),
                                onClick = { onShuffle(tracks) },
                                icon = ManaIcon.SHUFFLE,
                                filled = false,
                                compact = true,
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                    }
                }
                itemsIndexed(tracks, key = { _, track -> track.id }) { index, track ->
                    TrackRow(
                        track = track,
                        isCurrent = player.trackId == track.id,
                        isPlaying = player.playing,
                        onClick = { onPlay(tracks, index) },
                        onMore = { onTrackMenu(track) },
                    )
                }
            }
        }
    }
}

@Composable
fun PlaylistDetailScreen(
    playlist: Playlist,
    tracks: List<Track>,
    player: PlayerUiState,
    onBack: () -> Unit,
    onPlay: (List<Track>, Int) -> Unit,
    onShuffle: (List<Track>) -> Unit,
    onAddToQueue: (List<Track>) -> Unit,
    onTrackMenu: (Track) -> Unit,
    onRename: (String) -> Unit,
    onDelete: () -> Unit,
    onBrowse: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showMenu by remember { mutableStateOf(false) }
    var showRename by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }
    var nameDraft by remember(playlist.name) { mutableStateOf(playlist.name) }

    Column(modifier.fillMaxSize().statusBarsPadding()) {
        ScreenHeader(
            title = tr("Playlist"),
            onBack = onBack,
            actions = {
                ManaIconButton(
                    icon = ManaIcon.MORE,
                    contentDescription = tr("Playlist options"),
                    onClick = { showMenu = true },
                    iconSize = 20.dp,
                    tint = Muted,
                )
            },
        )

        if (tracks.isEmpty()) {
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(18.dp))
                PlaylistMosaic(
                    tracks = emptyList(),
                    modifier = Modifier.size(150.dp),
                    corner = 10.dp,
                )
                Spacer(Modifier.height(18.dp))
                Text(
                    text = playlist.name,
                    style = MaterialTheme.typography.headlineLarge,
                    color = Silver,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = tr("Empty playlist"),
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
                Spacer(Modifier.height(22.dp))
                EmptyState(
                    icon = ManaIcon.ADD_PLAYLIST,
                    title = tr("A blank sequence"),
                    message = tr("Open any track menu and choose “Add to playlist” to begin building this playlist."),
                    modifier = Modifier.weight(1f),
                    actionLabel = tr("Browse library"),
                    onAction = onBrowse,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 26.dp),
            ) {
                item {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Spacer(Modifier.height(6.dp))
                        PlaylistMosaic(
                            tracks = tracks,
                            modifier = Modifier.size(188.dp),
                            corner = 8.dp,
                        )
                        Spacer(Modifier.height(18.dp))
                        Text(
                            text = playlist.name,
                            style = MaterialTheme.typography.headlineLarge,
                            color = Silver,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 28.dp),
                        )
                        Spacer(Modifier.height(5.dp))
                        Text(
                            text = tr("${trackCount(tracks.size)} · ${formatLongDuration(tracks.sumOf { it.duration })}"),
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted,
                        )
                        Spacer(Modifier.height(18.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ManaPillButton(
                                label = tr("Play"),
                                onClick = { onPlay(tracks, 0) },
                                icon = ManaIcon.PLAY,
                                compact = true,
                            )
                            ManaPillButton(
                                label = tr("Shuffle"),
                                onClick = { onShuffle(tracks) },
                                icon = ManaIcon.SHUFFLE,
                                filled = false,
                                compact = true,
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                    }
                }
                itemsIndexed(tracks, key = { _, track -> track.id }) { index, track ->
                    TrackRow(
                        track = track,
                        isCurrent = player.trackId == track.id,
                        isPlaying = player.playing,
                        onClick = { onPlay(tracks, index) },
                        onMore = { onTrackMenu(track) },
                    )
                }
            }
        }
    }

    if (showMenu) {
        ManaSheet(onDismiss = { showMenu = false }) {
            Text(
                text = playlist.name,
                style = MaterialTheme.typography.titleLarge,
                color = Silver,
                modifier = Modifier.padding(horizontal = 24.dp).padding(top = 6.dp, bottom = 12.dp),
            )
            SheetActionRow(ManaIcon.EDIT, tr("Rename playlist")) {
                showMenu = false
                nameDraft = playlist.name
                showRename = true
            }
            SheetActionRow(ManaIcon.QUEUE, tr("Add to queue")) {
                showMenu = false
                onAddToQueue(tracks)
            }
            SheetActionRow(ManaIcon.TRASH, tr("Delete playlist")) {
                showMenu = false
                showDelete = true
            }
        }
    }

    if (showRename) {
        ManaDialog(
            title = tr("Rename playlist"),
            confirmLabel = tr("Save"),
            onConfirm = {
                onRename(nameDraft)
                showRename = false
            },
            onDismiss = { showRename = false },
            message = tr("Give this sequence a name."),
        ) {
            ManaTextField(
                value = nameDraft,
                onValueChange = { nameDraft = it },
                placeholder = tr("Playlist name"),
            )
        }
    }

    if (showDelete) {
        ManaDialog(
            title = tr("Delete playlist?"),
            message = tr("“${playlist.name}” will be removed. The songs themselves stay in your library."),
            confirmLabel = tr("Delete"),
            dismissLabel = tr("Keep"),
            destructive = true,
            onConfirm = {
                showDelete = false
                onDelete()
                onBack()
            },
            onDismiss = { showDelete = false },
        )
    }
}

@Composable
private fun SheetActionRow(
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
            .padding(horizontal = 12.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ManaIcon(icon, Modifier.size(19.dp), tint = Muted)
        Spacer(Modifier.width(14.dp))
        Text(label, style = MaterialTheme.typography.titleMedium, color = Silver)
    }
}
