package com.manacode.manaudio.ui.screens

import com.manacode.manaudio.ui.tr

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.grid.itemsIndexed as gridItemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.manacode.manaudio.data.Album
import com.manacode.manaudio.data.Artist
import com.manacode.manaudio.data.Folder
import com.manacode.manaudio.data.LibrarySnapshot
import com.manacode.manaudio.data.PlayerUiState
import com.manacode.manaudio.data.ScanProgress
import com.manacode.manaudio.data.Track
import com.manacode.manaudio.ui.albumCount
import com.manacode.manaudio.ui.components.AlbumCard
import com.manacode.manaudio.ui.components.ArtistListRow
import com.manacode.manaudio.ui.components.FolderListRow
import com.manacode.manaudio.ui.components.ManaDialog
import com.manacode.manaudio.ui.components.ManaIcon
import com.manacode.manaudio.ui.components.ManaIconButton
import com.manacode.manaudio.ui.components.ScreenHeader
import com.manacode.manaudio.ui.components.TrackRow
import com.manacode.manaudio.ui.songCount
import com.manacode.manaudio.ui.theme.Muted
import com.manacode.manaudio.ui.theme.Raised
import com.manacode.manaudio.ui.theme.Silver
import com.manacode.manaudio.ui.theme.Surface

private enum class LibraryTab(val label: String) {
    SONGS("Songs"),
    ALBUMS("Albums"),
    ARTISTS("Artists"),
    FOLDERS("Folders"),
}

private enum class SongSort(val label: String) {
    TITLE("Title"),
    ARTIST("Artist"),
    ALBUM("Album"),
    NEWEST("Newest"),
    DURATION("Longest"),
}

@Composable
fun LibraryScreen(
    library: LibrarySnapshot,
    player: PlayerUiState,
    progress: ScanProgress,
    onPlayTracks: (List<Track>, Int) -> Unit,
    onShuffleTracks: (List<Track>) -> Unit,
    onOpenAlbum: (Album) -> Unit,
    onOpenArtist: (Artist) -> Unit,
    onOpenFolder: (Folder) -> Unit,
    onOpenSearch: () -> Unit,
    onTrackMenu: (Track) -> Unit,
    onRescan: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTabName by rememberSaveable { mutableStateOf(LibraryTab.SONGS.name) }
    var sortName by rememberSaveable { mutableStateOf(SongSort.TITLE.name) }
    var showSort by remember { mutableStateOf(false) }
    val selectedTab = LibraryTab.entries.firstOrNull { it.name == selectedTabName } ?: LibraryTab.SONGS
    val sort = SongSort.entries.firstOrNull { it.name == sortName } ?: SongSort.TITLE

    val sortedTracks = remember(library, sort) {
        when (sort) {
            SongSort.TITLE -> library.tracks.sortedBy { it.title.lowercase() }
            SongSort.ARTIST -> library.tracks.sortedWith(
                compareBy<Track> { it.displayArtist.lowercase() }.thenBy { it.title.lowercase() }
            )
            SongSort.ALBUM -> library.tracks.sortedWith(
                compareBy<Track> { it.displayAlbum.lowercase() }
                    .thenBy { if (it.trackNumber > 0) it.trackNumber else Int.MAX_VALUE }
            )
            SongSort.NEWEST -> library.tracks.sortedByDescending { it.dateAdded }
            SongSort.DURATION -> library.tracks.sortedByDescending { it.duration }
        }
    }

    Column(modifier.fillMaxSize().statusBarsPadding()) {
        ScreenHeader(
            title = tr("Library"),
            subtitle = if (progress.scanning) {
                tr("Scanning · ${progress.found} found")
            } else {
                tr("${songCount(library.tracks.size)} · ${albumCount(library.albums.size)}")
            },
            actions = {
                ManaIconButton(
                    icon = ManaIcon.SEARCH,
                    contentDescription = tr("Search"),
                    onClick = onOpenSearch,
                    iconSize = 20.dp,
                    tint = Muted,
                )
                ManaIconButton(
                    icon = ManaIcon.REFRESH,
                    contentDescription = tr("Scan library"),
                    onClick = onRescan,
                    iconSize = 20.dp,
                    tint = Muted,
                )
            },
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 4.dp)
                .clip(CircleShape)
                .background(Surface)
                .border(1.dp, Raised, CircleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onOpenSearch,
                )
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ManaIcon(ManaIcon.SEARCH, Modifier.width(17.dp).height(17.dp), tint = Muted)
            Spacer(Modifier.width(10.dp))
            Text(
                text = tr("Search songs, albums, artists"),
                style = MaterialTheme.typography.bodyMedium,
                color = Muted,
            )
        }

        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp).padding(top = 8.dp)) {
            LibraryTab.entries.forEach { tab ->
                val active = tab == selectedTab
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { selectedTabName = tab.name }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = tr(tab.label),
                        style = MaterialTheme.typography.titleSmall,
                        color = if (active) Silver else Muted,
                    )
                    Spacer(Modifier.height(7.dp))
                    Box(
                        Modifier
                            .width(22.dp)
                            .height(2.dp)
                            .clip(CircleShape)
                            .background(if (active) Silver else androidx.compose.ui.graphics.Color.Transparent),
                    )
                }
            }
        }

        when (selectedTab) {
            LibraryTab.SONGS -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(top = 8.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = tr("${sortedTracks.size} songs"),
                        style = MaterialTheme.typography.labelMedium,
                        color = Muted,
                    )
                    Spacer(Modifier.weight(1f))
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) { showSort = true }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ManaIcon(ManaIcon.SORT, Modifier.width(15.dp).height(15.dp), tint = Muted)
                        Spacer(Modifier.width(6.dp))
                        Text(tr(sort.label), style = MaterialTheme.typography.labelMedium, color = Muted)
                    }
                    Spacer(Modifier.width(4.dp))
                    ManaIconButton(
                        icon = ManaIcon.SHUFFLE,
                        contentDescription = tr("Shuffle songs"),
                        onClick = { onShuffleTracks(sortedTracks) },
                        modifier = Modifier.width(32.dp).height(32.dp),
                        iconSize = 17.dp,
                        tint = Muted,
                    )
                }
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 24.dp),
                ) {
                    itemsIndexed(sortedTracks, key = { _, track -> track.id }) { index, track ->
                        TrackRow(
                            track = track,
                            isCurrent = player.trackId == track.id,
                            isPlaying = player.playing,
                            onClick = { onPlayTracks(sortedTracks, index) },
                            onMore = { onTrackMenu(track) },
                        )
                    }
                }
            }
            LibraryTab.ALBUMS -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    gridItemsIndexed(library.albums, key = { _, album -> album.key }) { index, album ->
                        AlbumCard(
                            album = album,
                            onClick = { onOpenAlbum(album) },
                            modifier = Modifier.fillMaxWidth(),
                            width = null,
                            revealIndex = index,
                        )
                    }
                }
            }
            LibraryTab.ARTISTS -> {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
                ) {
                    items(library.artists, key = { it.name }) { artist ->
                        ArtistListRow(
                            name = artist.name,
                            track = artist.artworkTrack,
                            songLabel = songCount(artist.tracks.size),
                            albumLabel = albumCount(artist.albumCount),
                            onClick = { onOpenArtist(artist) },
                        )
                    }
                }
            }
            LibraryTab.FOLDERS -> {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
                ) {
                    items(library.folders, key = { it.path }) { folder ->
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

    if (showSort) {
        ManaDialog(
            title = tr("Sort songs"),
            confirmLabel = tr("Close"),
            onConfirm = { showSort = false },
            onDismiss = { showSort = false },
            dismissLabel = tr("Cancel"),
        ) {
            Column(Modifier.fillMaxWidth()) {
                SongSort.entries.forEach { option ->
                    val active = option == sort
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) {
                                sortName = option.name
                                showSort = false
                            }
                            .padding(horizontal = 8.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = tr(option.label),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (active) Silver else Muted,
                            modifier = Modifier.weight(1f),
                        )
                        if (active) {
                            ManaIcon(ManaIcon.CHECK, Modifier.width(18.dp).height(18.dp), tint = Silver)
                        }
                    }
                }
            }
        }
    }
}
