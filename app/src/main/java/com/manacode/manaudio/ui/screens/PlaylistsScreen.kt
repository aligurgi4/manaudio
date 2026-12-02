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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.manacode.manaudio.data.LibrarySnapshot
import com.manacode.manaudio.data.Playlist
import com.manacode.manaudio.data.Track
import com.manacode.manaudio.ui.components.ManaIcon
import com.manacode.manaudio.ui.components.ManaIconButton
import com.manacode.manaudio.ui.components.ManaPillButton
import com.manacode.manaudio.ui.components.PlaylistListRow
import com.manacode.manaudio.ui.components.ScreenHeader
import com.manacode.manaudio.ui.components.SectionHeader
import com.manacode.manaudio.ui.components.SmartListCard
import com.manacode.manaudio.ui.songCount
import com.manacode.manaudio.ui.theme.Muted
import com.manacode.manaudio.ui.theme.Raised
import com.manacode.manaudio.ui.theme.Silver
import com.manacode.manaudio.ui.theme.Surface

@Composable
fun PlaylistsScreen(
    library: LibrarySnapshot,
    playlists: List<Playlist>,
    favorites: Set<Long>,
    recentIds: List<Long>,
    playCounts: Map<Long, Int>,
    onCreatePlaylist: () -> Unit,
    onOpenPlaylist: (Playlist) -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenRecent: () -> Unit,
    onOpenMostPlayed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val trackById = remember(library) { library.tracks.associateBy { it.id } }
    val playlistTracks = remember(playlists, trackById) {
        playlists.associate { playlist ->
            playlist.id to playlist.trackIds.mapNotNull { trackById[it] }
        }
    }
    val mostPlayedCount = playCounts.count { (id, count) -> count > 0 && trackById.containsKey(id) }

    LazyColumn(
        modifier = modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item {
            ScreenHeader(
                title = tr("Playlists"),
                subtitle = if (playlists.size == 1) tr("1 playlist") else tr("${playlists.size} playlists"),
                actions = {
                    ManaIconButton(
                        icon = ManaIcon.PLUS,
                        contentDescription = tr("New playlist"),
                        onClick = onCreatePlaylist,
                        iconSize = 20.dp,
                        tint = Muted,
                    )
                },
            )
        }

        item {
            Column(Modifier.padding(horizontal = 20.dp).padding(top = 8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SmartListCard(
                        icon = ManaIcon.HEART,
                        title = tr("Favorites"),
                        subtitle = songCount(favorites.size),
                        onClick = onOpenFavorites,
                        modifier = Modifier.weight(1f),
                    )
                    SmartListCard(
                        icon = ManaIcon.TIMER,
                        title = tr("Recent"),
                        subtitle = songCount(recentIds.size),
                        onClick = onOpenRecent,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(10.dp))
                SmartListCard(
                    icon = ManaIcon.CAVA,
                    title = tr("Most played"),
                    subtitle = songCount(mostPlayedCount),
                    onClick = onOpenMostPlayed,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        item {
            SectionHeader(
                title = tr("Your playlists"),
                actionLabel = tr("New"),
                onAction = onCreatePlaylist,
            )
        }

        if (playlists.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Surface)
                        .border(1.dp, Raised, RoundedCornerShape(16.dp))
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .width(44.dp)
                            .height(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Raised.copy(alpha = 0.55f))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onCreatePlaylist,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        ManaIcon(ManaIcon.PLUS, Modifier.width(19.dp).height(19.dp), tint = Silver)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = tr("No playlists yet"),
                        style = MaterialTheme.typography.titleMedium,
                        color = Silver,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = tr("Build a sequence for a late night, a long drive, or a single mood."),
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                    Spacer(Modifier.height(16.dp))
                    ManaPillButton(
                        label = tr("Create playlist"),
                        onClick = onCreatePlaylist,
                        icon = ManaIcon.PLUS,
                        compact = true,
                    )
                }
            }
        } else {
            items(playlists, key = { it.id }) { playlist ->
                PlaylistListRow(
                    playlist = playlist,
                    tracks = playlistTracks[playlist.id].orEmpty(),
                    onClick = { onOpenPlaylist(playlist) },
                    onMore = { onOpenPlaylist(playlist) },
                )
            }
        }

        item {
            Text(
                text = tr("SMART LISTS UPDATE AS YOU LISTEN"),
                style = MaterialTheme.typography.labelSmall,
                color = Muted,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 26.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }
    }
}
