package com.manacode.manaudio.ui.screens

import com.manacode.manaudio.ui.tr

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.manacode.manaudio.data.Album
import com.manacode.manaudio.data.LibrarySnapshot
import com.manacode.manaudio.data.Playlist
import com.manacode.manaudio.data.PlayerUiState
import com.manacode.manaudio.data.ScanProgress
import com.manacode.manaudio.data.Track
import com.manacode.manaudio.ui.albumCount
import com.manacode.manaudio.ui.components.AlbumCard
import com.manacode.manaudio.ui.components.ManaDivider
import com.manacode.manaudio.ui.components.ManaIcon
import com.manacode.manaudio.ui.components.ManaIconButton
import com.manacode.manaudio.ui.components.ManaPillButton
import com.manacode.manaudio.ui.components.ManaWordmark
import com.manacode.manaudio.ui.components.PlaylistCard
import com.manacode.manaudio.ui.components.SectionHeader
import com.manacode.manaudio.ui.components.StatBlock
import com.manacode.manaudio.ui.components.TrackRow
import com.manacode.manaudio.ui.formatRelativeTime
import com.manacode.manaudio.ui.formatScanDuration
import com.manacode.manaudio.ui.songCount
import com.manacode.manaudio.ui.theme.Muted
import com.manacode.manaudio.ui.theme.Raised
import com.manacode.manaudio.ui.theme.Silver
import com.manacode.manaudio.ui.theme.Surface
import com.manacode.manaudio.ui.UiLanguage
import java.util.Calendar

@Composable
fun HomeScreen(
    library: LibrarySnapshot,
    player: PlayerUiState,
    progress: ScanProgress,
    recentIds: List<Long>,
    playlists: List<Playlist>,
    onPlayTracks: (List<Track>, Int) -> Unit,
    onShuffleAll: () -> Unit,
    onOpenAlbum: (Album) -> Unit,
    onOpenPlaylist: (Playlist) -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenPlaylists: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    darkMode: Boolean,
    onToggleTheme: (Offset) -> Unit,
    onTrackMenu: (Track) -> Unit,
    onRescan: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val trackById = remember(library) { library.tracks.associateBy { it.id } }
    val recentlyAdded = remember(library) { library.tracks.take(6) }
    val recentTracks = remember(recentIds, trackById) {
        recentIds.mapNotNull { trackById[it] }
    }
    val recentAlbums = remember(recentTracks, library) {
        val seen = HashSet<String>()
        recentTracks
            .mapNotNull { track -> library.albums.firstOrNull { it.key == track.albumKey } }
            .filter { seen.add(it.key) }
            .take(8)
    }
    val newAlbums = remember(library) {
        library.albums
            .sortedByDescending { album -> album.tracks.maxOfOrNull { it.dateAdded } ?: 0L }
            .take(8)
    }
    val pickedAlbums = if (recentAlbums.isNotEmpty()) recentAlbums else newAlbums
    val pickedTitle = if (recentAlbums.isNotEmpty()) tr("Picked up") else tr("New in your library")
    val playlistTracks = remember(playlists, trackById) {
        playlists.associate { playlist ->
            playlist.id to playlist.trackIds.mapNotNull { trackById[it] }
        }
    }

    val dayOfYear = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }
    val hour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val persianThoughts = remember {
        listOf(
            "خدا را بر آن بنده بخشایش است که خلق از وجودش در آسایش است",
            "نام نیک رفتگان ضایع مکن تا بماند نام نیکت یادگار",
            "به دست آوردن دنیا هنر نیست یکی را گر توانی دل به دست آر",
            "ستم از غمزه میاموز که در مذهب عشق هر عمل اجری و هر کرده جزائی دارد",
            "حافظ صبور باش که در راه عاشقی هر کس که جان نداد به جانان نمی‌رسد",
        )
    }
    val greeting = if (UiLanguage.current == "fa") {
        persianThoughts[(dayOfYear - 1) % persianThoughts.size]
    } else when {
        hour < 5 -> tr("Still up?")
        hour < 12 -> tr("Good morning.")
        hour < 18 -> tr("Good afternoon.")
        else -> tr("Good evening.")
    }
    var themeButtonOffset by remember { mutableStateOf(Offset.Zero) }

    LazyColumn(
        modifier = modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ManaWordmark()
                Spacer(Modifier.weight(1f))
                if (progress.scanning) {
                    ScanningChip(progress)
                    Spacer(Modifier.width(2.dp))
                }
                ManaIconButton(
                    icon = ManaIcon.SEARCH,
                    contentDescription = tr("Search"),
                    onClick = onOpenSearch,
                    iconSize = 20.dp,
                    tint = Muted,
                )
                ManaIconButton(
                    icon = if (darkMode) ManaIcon.SUN else ManaIcon.MOON,
                    contentDescription = tr(if (darkMode) "Light mode" else "Dark mode"),
                    onClick = { onToggleTheme(themeButtonOffset) },
                    modifier = Modifier.onGloballyPositioned { coordinates ->
                        themeButtonOffset = coordinates.positionInRoot() + Offset(
                            coordinates.size.width / 2f,
                            coordinates.size.height / 2f,
                        )
                    },
                    iconSize = 19.dp,
                    tint = Muted,
                )
                ManaIconButton(
                    icon = ManaIcon.SETTINGS,
                    contentDescription = tr("Settings"),
                    onClick = onOpenSettings,
                    iconSize = 20.dp,
                    tint = Muted,
                )
            }
        }

        item {
            Column(Modifier.padding(horizontal = 20.dp).padding(top = 16.dp)) {
                Text(
                    text = tr("YOUR LIBRARY"),
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted,
                )
                Spacer(Modifier.height(7.dp))
                Text(
                    text = greeting,
                    style = if (UiLanguage.current == "fa") {
                        MaterialTheme.typography.headlineMedium
                    } else {
                        MaterialTheme.typography.displayMedium
                    },
                    color = Silver,
                    textAlign = TextAlign.Start,
                )
                Spacer(Modifier.height(7.dp))
                Text(
                    text = tr("${songCount(library.tracks.size)} · ${albumCount(library.albums.size)} · ${library.artists.size} artists"),
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ManaPillButton(
                    label = tr("Shuffle all"),
                    onClick = onShuffleAll,
                    icon = ManaIcon.SHUFFLE,
                    compact = true,
                )
                ManaPillButton(
                    label = tr("Favorites"),
                    onClick = onOpenFavorites,
                    icon = ManaIcon.HEART,
                    filled = false,
                    compact = true,
                )
            }
        }

        if (pickedAlbums.isNotEmpty()) {
            item {
                SectionHeader(
                    title = pickedTitle,
                    actionLabel = tr("See all"),
                    onAction = onOpenLibrary,
                )
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    itemsIndexed(pickedAlbums, key = { _, album -> album.key }) { index, album ->
                        AlbumCard(album = album, onClick = { onOpenAlbum(album) }, revealIndex = index)
                    }
                }
            }
        }

        if (recentlyAdded.isNotEmpty()) {
            item {
                SectionHeader(
                    title = tr("Recently added"),
                    actionLabel = tr("See all"),
                    onAction = onOpenLibrary,
                )
            }
            itemsIndexed(recentlyAdded, key = { _, track -> track.id }) { index, track ->
                TrackRow(
                    track = track,
                    isCurrent = player.trackId == track.id,
                    isPlaying = player.playing,
                    onClick = { onPlayTracks(recentlyAdded, index) },
                    onMore = { onTrackMenu(track) },
                )
            }
        }

        if (newAlbums.isNotEmpty()) {
            item {
                SectionHeader(
                    title = tr("Albums"),
                    actionLabel = tr("See all"),
                    onAction = onOpenLibrary,
                )
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    itemsIndexed(newAlbums, key = { _, album -> album.key }) { index, album ->
                        AlbumCard(album = album, onClick = { onOpenAlbum(album) }, revealIndex = index)
                    }
                }
            }
        }

        if (playlists.isNotEmpty()) {
            item {
                SectionHeader(
                    title = tr("Playlists"),
                    actionLabel = tr("See all"),
                    onAction = onOpenPlaylists,
                )
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(playlists, key = { it.id }) { playlist ->
                        PlaylistCard(
                            playlist = playlist,
                            tracks = playlistTracks[playlist.id].orEmpty(),
                            onClick = { onOpenPlaylist(playlist) },
                            width = 150.dp,
                        )
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 26.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Surface)
                    .padding(18.dp),
            ) {
                Row(Modifier.fillMaxWidth()) {
                    StatBlock(library.tracks.size.toString(), tr("SONGS"), Modifier.weight(1f))
                    StatBlock(library.albums.size.toString(), tr("ALBUMS"), Modifier.weight(1f))
                    StatBlock(library.artists.size.toString(), tr("ARTISTS"), Modifier.weight(1f))
                    StatBlock(library.folders.size.toString(), tr("FOLDERS"), Modifier.weight(1f))
                }
                Spacer(Modifier.height(16.dp))
                ManaDivider()
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = if (progress.scanning) tr("Scanning now") else tr("Indexed ${formatRelativeTime(library.scannedAt)}"),
                            style = MaterialTheme.typography.labelLarge,
                            color = Silver,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (progress.scanning) {
                                tr("${progress.found} tracks found")
                            } else {
                                tr("${formatScanDuration(library.scanDurationMs)} · MediaStore")
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted,
                        )
                    }
                    ManaPillButton(
                        label = tr("Scan"),
                        onClick = onRescan,
                        icon = ManaIcon.REFRESH,
                        filled = false,
                        compact = true,
                    )
                }
            }
        }

        item {
            Text(
                text = tr("LOCAL LIBRARY  ·  MANACODE"),
                style = MaterialTheme.typography.labelSmall,
                color = Muted,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 28.dp, bottom = 6.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }
    }
}

@Composable
private fun ScanningChip(progress: ScanProgress) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(Surface)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(11.dp),
            color = Silver,
            strokeWidth = 1.2.dp,
            trackColor = Raised,
        )
        Spacer(Modifier.width(7.dp))
        Text(
            text = tr("${progress.found}"),
            style = MaterialTheme.typography.labelMedium,
            color = Muted,
        )
    }
}
