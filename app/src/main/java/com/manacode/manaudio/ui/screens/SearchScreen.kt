package com.manacode.manaudio.ui.screens

import com.manacode.manaudio.ui.tr

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.manacode.manaudio.data.Album
import com.manacode.manaudio.data.Artist
import com.manacode.manaudio.data.Folder
import com.manacode.manaudio.data.LibrarySnapshot
import com.manacode.manaudio.data.PlayerUiState
import com.manacode.manaudio.data.Track
import com.manacode.manaudio.ui.components.ArtistListRow
import com.manacode.manaudio.ui.components.EmptyState
import com.manacode.manaudio.ui.components.FolderListRow
import com.manacode.manaudio.ui.components.ManaIcon
import com.manacode.manaudio.ui.components.ManaIconButton
import com.manacode.manaudio.ui.components.ManaTextField
import com.manacode.manaudio.ui.components.SectionHeader
import com.manacode.manaudio.ui.components.TrackArtwork
import com.manacode.manaudio.ui.components.TrackRow
import com.manacode.manaudio.ui.songCount
import com.manacode.manaudio.ui.albumCount
import com.manacode.manaudio.ui.theme.Muted
import com.manacode.manaudio.ui.theme.Raised
import com.manacode.manaudio.ui.theme.Silver
import com.manacode.manaudio.ui.theme.Surface

@Composable
fun SearchScreen(
    library: LibrarySnapshot,
    player: PlayerUiState,
    recentIds: List<Long>,
    onBack: () -> Unit,
    onPlayTracks: (List<Track>, Int) -> Unit,
    onOpenAlbum: (Album) -> Unit,
    onOpenArtist: (Artist) -> Unit,
    onOpenFolder: (Folder) -> Unit,
    onTrackMenu: (Track) -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by rememberSaveable { mutableStateOf(tr("")) }
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    val trimmed = query.trim()
    val trackById = remember(library) { library.tracks.associateBy { it.id } }
    val recentTracks = remember(recentIds, trackById) { recentIds.mapNotNull { trackById[it] }.take(8) }

    val tracks = remember(trimmed, library) {
        if (trimmed.isBlank()) emptyList() else library.tracks.filter {
            it.title.contains(trimmed, ignoreCase = true) ||
                it.artist.contains(trimmed, ignoreCase = true) ||
                it.album.contains(trimmed, ignoreCase = true) ||
                it.folder.contains(trimmed, ignoreCase = true)
        }.take(80)
    }
    val albums = remember(trimmed, library) {
        if (trimmed.isBlank()) emptyList() else library.albums.filter {
            it.name.contains(trimmed, ignoreCase = true) || it.artist.contains(trimmed, ignoreCase = true)
        }.take(12)
    }
    val artists = remember(trimmed, library) {
        if (trimmed.isBlank()) emptyList() else library.artists.filter {
            it.name.contains(trimmed, ignoreCase = true)
        }.take(12)
    }
    val folders = remember(trimmed, library) {
        if (trimmed.isBlank()) emptyList() else library.folders.filter {
            it.path.contains(trimmed, ignoreCase = true)
        }.take(12)
    }
    val resultCount = tracks.size + albums.size + artists.size + folders.size

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Column(modifier.fillMaxSize().statusBarsPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 12.dp, top = 6.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ManaIconButton(
                icon = ManaIcon.CHEVRON_LEFT,
                contentDescription = tr("Back"),
                onClick = onBack,
                modifier = Modifier.size(44.dp),
            )
            ManaTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = tr("Songs, albums, artists, folders"),
                modifier = Modifier.weight(1f).focusRequester(focusRequester),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                trailing = {
                    if (query.isNotEmpty()) {
                        ManaIconButton(
                            icon = ManaIcon.CLOSE,
                            contentDescription = tr("Clear"),
                            onClick = { query = tr("") },
                            modifier = Modifier.size(30.dp),
                            iconSize = 15.dp,
                            tint = Muted,
                        )
                    }
                },
            )
        }

        if (trimmed.isBlank()) {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                item {
                    Column(Modifier.padding(horizontal = 20.dp).padding(top = 14.dp)) {
                        Text(
                            text = tr("SEARCH THE LOCAL LIBRARY"),
                            style = MaterialTheme.typography.labelSmall,
                            color = Muted,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = tr("${songCount(library.tracks.size)} across ${albumCount(library.albums.size)}"),
                            style = MaterialTheme.typography.headlineMedium,
                            color = Silver,
                        )
                    }
                }
                if (recentTracks.isNotEmpty()) {
                    item { SectionHeader(tr("Recently played")) }
                    itemsIndexed(recentTracks, key = { _, track -> track.id }) { index, track ->
                        TrackRow(
                            track = track,
                            isCurrent = player.trackId == track.id,
                            isPlaying = player.playing,
                            onClick = { onPlayTracks(recentTracks, index) },
                            onMore = { onTrackMenu(track) },
                        )
                    }
                }
                item {
                    Column(Modifier.padding(top = 24.dp)) {
                        Text(
                            text = tr("START WITH"),
                            style = MaterialTheme.typography.labelSmall,
                            color = Muted,
                            modifier = Modifier.padding(horizontal = 20.dp),
                        )
                        Spacer(Modifier.height(8.dp))
                        androidx.compose.foundation.lazy.LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                        ) {
                            val suggestions = buildList {
                                library.artists.firstOrNull()?.let { add(tr("Artist · ${it.name}") to it.name) }
                                library.albums.firstOrNull()?.let { add(tr("Album · ${it.name}") to it.name) }
                                library.folders.firstOrNull()?.let { add(tr("Folder · ${it.name}") to it.name) }
                            }
                            items(suggestions, key = { it.second }) { (label, value) ->
                                SearchSuggestion(label) { query = value }
                            }
                        }
                    }
                }
            }
        } else {
            if (resultCount == 0) {
                EmptyState(
                    icon = ManaIcon.SEARCH,
                    title = tr("No matches"),
                    message = tr("Nothing in the library matches “$trimmed”. Try a shorter phrase or a different spelling."),
                    modifier = Modifier.weight(1f),
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 24.dp),
                ) {
                    item {
                        Text(
                            text = if (resultCount == 1) tr("1 result") else tr("$resultCount results"),
                            style = MaterialTheme.typography.labelMedium,
                            color = Muted,
                            modifier = Modifier.padding(horizontal = 20.dp).padding(top = 8.dp, bottom = 2.dp),
                        )
                    }
                    if (tracks.isNotEmpty()) {
                        item { SectionHeader(tr("Songs")) }
                        itemsIndexed(tracks, key = { _, track -> track.id }) { index, track ->
                            TrackRow(
                                track = track,
                                isCurrent = player.trackId == track.id,
                                isPlaying = player.playing,
                                onClick = { onPlayTracks(tracks, index) },
                                onMore = { onTrackMenu(track) },
                            )
                        }
                    }
                    if (albums.isNotEmpty()) {
                        item { SectionHeader(tr("Albums")) }
                        items(albums, key = { it.key }) { album ->
                            SearchAlbumRow(album = album, onClick = { onOpenAlbum(album) })
                        }
                    }
                    if (artists.isNotEmpty()) {
                        item { SectionHeader(tr("Artists")) }
                        items(artists, key = { it.name }) { artist ->
                            ArtistListRow(
                                name = artist.name,
                                track = artist.artworkTrack,
                                songLabel = songCount(artist.tracks.size),
                                albumLabel = albumCount(artist.albumCount),
                                onClick = { onOpenArtist(artist) },
                            )
                        }
                    }
                    if (folders.isNotEmpty()) {
                        item { SectionHeader(tr("Folders")) }
                        items(folders, key = { it.path }) { folder ->
                            FolderListRow(
                                name = folder.name,
                                path = folder.parent,
                                countLabel = songCount(folder.tracks.size),
                                onClick = { onOpenFolder(folder) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchSuggestion(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(Surface)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = Muted)
    }
}

@Composable
private fun SearchAlbumRow(album: Album, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 20.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TrackArtwork(
            track = album.artworkTrack,
            modifier = Modifier.size(46.dp),
            corner = 6.dp,
            requestSize = 192,
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = album.name,
                style = MaterialTheme.typography.titleMedium,
                color = Silver,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = tr("${album.artist} · ${songCount(album.tracks.size)}"),
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        ManaIcon(ManaIcon.CHEVRON_RIGHT, Modifier.size(17.dp), tint = Raised)
    }
}
