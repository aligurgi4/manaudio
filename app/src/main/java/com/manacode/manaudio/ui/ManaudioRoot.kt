package com.manacode.manaudio

import com.manacode.manaudio.ui.tr

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.manacode.manaudio.data.CavaStyle
import com.manacode.manaudio.data.LibraryState
import com.manacode.manaudio.data.PlayerUiState
import com.manacode.manaudio.data.Track
import com.manacode.manaudio.ui.components.EmptyState
import com.manacode.manaudio.ui.components.MainTab
import com.manacode.manaudio.ui.components.ManaBottomBar
import com.manacode.manaudio.ui.components.ManaIcon
import com.manacode.manaudio.ui.components.ManaSnackbar
import com.manacode.manaudio.ui.components.MiniPlayer
import com.manacode.manaudio.ui.components.ScreenHeader
import com.manacode.manaudio.ui.formatLongDuration
import com.manacode.manaudio.ui.screens.AlbumDetailScreen
import com.manacode.manaudio.ui.screens.ArtistDetailScreen
import com.manacode.manaudio.ui.screens.EmptyLibraryScreen
import com.manacode.manaudio.ui.screens.FolderDetailScreen
import com.manacode.manaudio.ui.screens.HomeScreen
import com.manacode.manaudio.ui.screens.LibraryErrorScreen
import com.manacode.manaudio.ui.screens.LibraryScreen
import com.manacode.manaudio.ui.screens.NowPlayingScreen
import com.manacode.manaudio.ui.screens.PermissionScreen
import com.manacode.manaudio.ui.screens.PlaylistDetailScreen
import com.manacode.manaudio.ui.screens.PlaylistsScreen
import com.manacode.manaudio.ui.screens.ScanScreen
import com.manacode.manaudio.ui.screens.SearchScreen
import com.manacode.manaudio.ui.screens.SettingsScreen
import com.manacode.manaudio.ui.screens.TrackListScreen
import com.manacode.manaudio.ui.sheets.AddToPlaylistSheet
import com.manacode.manaudio.ui.sheets.CreatePlaylistDialog
import com.manacode.manaudio.ui.sheets.EqualizerSheet
import com.manacode.manaudio.ui.sheets.QueueSheet
import com.manacode.manaudio.ui.sheets.SleepTimerSheet
import com.manacode.manaudio.ui.sheets.TrackInfoDialog
import com.manacode.manaudio.ui.sheets.TrackMenuSheet
import com.manacode.manaudio.ui.theme.ManaBackground
import com.manacode.manaudio.ui.theme.ManaudioTheme
import com.manacode.manaudio.ui.theme.LocalReduceMotion
import com.manacode.manaudio.ui.theme.Muted
import com.manacode.manaudio.ui.theme.OrganicInkWipe
import com.manacode.manaudio.ui.theme.Silver
import com.manacode.manaudio.ui.theme.Surface
import com.manacode.manaudio.ui.UiLanguage
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File

sealed interface Screen {
    data object NowPlaying : Screen
    data class Album(val key: String) : Screen
    data class Artist(val name: String) : Screen
    data class Folder(val path: String) : Screen
    data class PlaylistDetail(val id: String) : Screen
    data object Favorites : Screen
    data object Recent : Screen
    data object MostPlayed : Screen
    data object Search : Screen
}

@Composable
fun ManaudioRoot(
    app: ManaudioApplication,
    openPlayerRequests: StateFlow<Int>,
) {
    val settings by app.settings.settings.collectAsStateWithLifecycle()
    var wipeKey by remember { mutableIntStateOf(0) }
    var wipeOrigin by remember { mutableStateOf(Offset.Zero) }
    var wipeColor by remember { mutableStateOf(Color.Transparent) }

    ManaudioTheme(dark = settings.darkMode, persian = settings.language == "fa", accentKey = settings.accentKey) {
        SideEffect { UiLanguage.current = settings.language }
        androidx.compose.runtime.CompositionLocalProvider(
            LocalLayoutDirection provides if (settings.language == "fa") LayoutDirection.Rtl else LayoutDirection.Ltr,
            LocalReduceMotion provides settings.reduceMotion,
        ) {
          Box(Modifier.fillMaxSize()) {
            ManaBackground(
                backgroundOverlay = {
                    if (wipeKey > 0 && !settings.reduceMotion) {
                        OrganicInkWipe(
                            key = wipeKey,
                            origin = wipeOrigin,
                            color = wipeColor,
                            reduceMotion = settings.reduceMotion,
                            onFinished = { if (wipeKey == it) wipeKey = 0 },
                        )
                    }
                },
            ) {
            val context = LocalContext.current
            val libraryState by app.library.state.collectAsStateWithLifecycle()
            val progress by app.library.progress.collectAsStateWithLifecycle()
            val playerState by app.player.state.collectAsStateWithLifecycle()
            val favorites by app.libraryStore.favorites.collectAsStateWithLifecycle()
            val playlists by app.libraryStore.playlists.collectAsStateWithLifecycle()
            val recentIds by app.libraryStore.recent.collectAsStateWithLifecycle()
            val playCounts by app.libraryStore.playCounts.collectAsStateWithLifecycle()
            val openRequests by openPlayerRequests.collectAsStateWithLifecycle()

            val snackbar = remember { SnackbarHostState() }
            val scope = rememberCoroutineScope()
            val library = (libraryState as? LibraryState.Ready)?.library
            val trackById = remember(library) { library?.tracks?.associateBy { it.id } ?: emptyMap() }

            fun toast(message: String) {
                scope.launch { snackbar.showSnackbar(message, duration = SnackbarDuration.Short) }
            }

            val audioPermission = if (Build.VERSION.SDK_INT >= 33) {
                Manifest.permission.READ_MEDIA_AUDIO
            } else {
                Manifest.permission.READ_EXTERNAL_STORAGE
            }
            var denied by rememberSaveable { mutableStateOf(false) }
            val permissionLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestMultiplePermissions()
            ) { result ->
                val granted = result[audioPermission] == true || app.library.hasAudioPermission()
                if (granted) {
                    denied = false
                    app.library.onPermissionGranted()
                } else {
                    denied = true
                }
            }
            val notificationLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) {
                app.settings.setNotificationPermissionAsked(true)
            }

            fun requestAccess() {
                val permissions = mutableListOf(audioPermission)
                if (Build.VERSION.SDK_INT >= 33) {
                    permissions += Manifest.permission.POST_NOTIFICATIONS
                }
                app.settings.setNotificationPermissionAsked(true)
                permissionLauncher.launch(permissions.toTypedArray())
            }

            fun openAppSettings() {
                val intent = Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse(tr("package:${context.packageName}")),
                )
                runCatching { context.startActivity(intent) }
                    .onFailure { toast(tr("Could not open settings")) }
            }

            fun openNotificationSettings() {
                val intent = if (Build.VERSION.SDK_INT >= 26) {
                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    }
                } else {
                    Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse(tr("package:${context.packageName}")),
                    )
                }
                runCatching { context.startActivity(intent) }
                    .onFailure { openAppSettings() }
            }

            LaunchedEffect(libraryState) {
                if (
                    libraryState is LibraryState.Ready &&
                    Build.VERSION.SDK_INT >= 33 &&
                    !settings.notificationPermissionAsked
                ) {
                    app.settings.setNotificationPermissionAsked(true)
                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }

            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        if (
                            app.library.hasAudioPermission() &&
                            app.library.state.value is LibraryState.NeedsPermission
                        ) {
                            denied = false
                            app.library.onPermissionGranted()
                        }
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            var tabName by rememberSaveable { mutableStateOf(MainTab.HOME.name) }
            val tab = MainTab.entries.firstOrNull { it.name == tabName } ?: MainTab.HOME
            val stack = remember { mutableStateListOf<Screen>() }
            val current = stack.lastOrNull()

            fun push(screen: Screen) {
                if (stack.lastOrNull() != screen) stack.add(screen)
            }

            fun goBack() {
                if (stack.isNotEmpty()) stack.removeAt(stack.lastIndex)
            }

            fun selectTab(newTab: MainTab) {
                stack.clear()
                tabName = newTab.name
            }

            fun browseLibrary() {
                stack.clear()
                tabName = MainTab.LIBRARY.name
            }

            fun rescan() {
                if (!app.library.hasAudioPermission()) {
                    toast(tr("Music access is required"))
                    return
                }
                app.library.refresh(silent = true)
                toast(tr("Scanning library"))
            }

            fun toggleTheme(origin: Offset) {
                val nextDark = !settings.darkMode
                if (settings.reduceMotion) {
                    wipeKey = 0
                } else {
                    wipeOrigin = origin
                    wipeColor = if (nextDark) Color.White else Color(0xFF050505)
                    wipeKey += 1
                }
                app.settings.setDarkMode(nextDark)
            }

            fun startTracks(tracks: List<Track>, index: Int) {
                if (tracks.isNotEmpty()) app.player.playTracks(tracks, index)
            }

            fun startAndOpen(tracks: List<Track>, index: Int) {
                if (tracks.isEmpty()) return
                app.player.playTracks(tracks, index)
                push(Screen.NowPlaying)
            }

            fun shuffleAndOpen(tracks: List<Track>) {
                if (tracks.isEmpty()) return
                app.player.playPlaylist(tracks, shuffle = true)
                push(Screen.NowPlaying)
            }

            fun shareTrack(track: Track) {
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = track.mimeType.ifBlank { tr("audio/*") }
                    putExtra(Intent.EXTRA_STREAM, track.contentUri)
                    putExtra(Intent.EXTRA_SUBJECT, track.title)
                    putExtra(Intent.EXTRA_TEXT, tr("${track.title} — ${track.displayArtist}"))
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                runCatching { context.startActivity(Intent.createChooser(send, tr("Share track"))) }
                    .onFailure { toast(tr("No app can share this track")) }
            }

            var attemptedResume by rememberSaveable { mutableStateOf(false) }
            LaunchedEffect(libraryState, settings.resumeLastSession) {
                val ready = libraryState as? LibraryState.Ready ?: return@LaunchedEffect
                if (attemptedResume || !settings.resumeLastSession) return@LaunchedEffect
                attemptedResume = true
                if (app.player.state.value.hasTrack) return@LaunchedEffect
                val lastId = app.settings.lastTrackId()
                if (lastId <= 0L) return@LaunchedEffect
                val index = ready.library.tracks.indexOfFirst { it.id == lastId }
                if (index >= 0) {
                    app.player.restore(ready.library.tracks, index, app.settings.lastPosition())
                }
            }

            LaunchedEffect(openRequests) {
                if (openRequests > 0 && stack.lastOrNull() != Screen.NowPlaying) {
                    stack.add(Screen.NowPlaying)
                }
            }

            BackHandler(enabled = stack.isNotEmpty() || tab != MainTab.HOME) {
                if (stack.isNotEmpty()) {
                    stack.removeAt(stack.lastIndex)
                } else {
                    tabName = MainTab.HOME.name
                }
            }

            var menuTrack by remember { mutableStateOf<Track?>(null) }
            var menuPlaylistId by remember { mutableStateOf<String?>(null) }
            var addToPlaylistIds by remember { mutableStateOf<List<Long>?>(null) }
            var pendingPlaylistIds by remember { mutableStateOf<List<Long>?>(null) }
            var showCreatePlaylist by remember { mutableStateOf(false) }
            var showQueue by remember { mutableStateOf(false) }
            var showEqualizer by remember { mutableStateOf(false) }
            var showSleepTimer by remember { mutableStateOf(false) }
            var infoTrack by remember { mutableStateOf<Track?>(null) }

            fun openTrackMenu(track: Track, playlistId: String?) {
                menuTrack = track
                menuPlaylistId = playlistId
            }

            val queueEntries = remember(playerState.queueSize, playerState.currentIndex, playerState.title) {
                (0 until playerState.queueSize).mapNotNull { app.player.queueEntry(it) }
            }

            when (val state = libraryState) {
                is LibraryState.Loading -> ScanScreen(progress = progress)
                is LibraryState.NeedsPermission -> PermissionScreen(
                    denied = denied,
                    onRequestAccess = { requestAccess() },
                    onOpenSettings = { openAppSettings() },
                )
                is LibraryState.Empty -> EmptyLibraryScreen(
                    onRescan = { app.library.refresh() },
                    onOpenSettings = { openAppSettings() },
                )
                is LibraryState.Error -> LibraryErrorScreen(
                    message = state.message,
                    onRetry = { app.library.refresh() },
                )
                is LibraryState.Ready -> {
                    if (!app.library.hasAudioPermission()) {
                        PermissionScreen(
                            denied = denied,
                            onRequestAccess = { requestAccess() },
                            onOpenSettings = { openAppSettings() },
                        )
                    } else {
                        Column(Modifier.fillMaxSize().navigationBarsPadding()) {
                            Box(Modifier.weight(1f)) {
                                AnimatedContent(
                                    targetState = current,
                                    modifier = Modifier.fillMaxSize(),
                                    transitionSpec = {
                                        if (settings.reduceMotion) {
                                            fadeIn(tween(100)) togetherWith fadeOut(tween(100))
                                        } else {
                                            (fadeIn(tween(220)) + slideInHorizontally(tween(220)) { it / 28 }) togetherWith
                                                (fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { -it / 28 })
                                        }
                                    },
                                    label = "pageTransition",
                                ) { screen ->
                                when (screen) {
                                    null -> when (tab) {
                                        MainTab.HOME -> HomeScreen(
                                            library = state.library,
                                            player = playerState,
                                            progress = progress,
                                            recentIds = recentIds,
                                            playlists = playlists,
                                            onPlayTracks = { tracks, index -> startTracks(tracks, index) },
                                            onShuffleAll = { shuffleAndOpen(state.library.tracks) },
                                            onOpenAlbum = { push(Screen.Album(it.key)) },
                                            onOpenPlaylist = { push(Screen.PlaylistDetail(it.id)) },
                                            onOpenFavorites = { push(Screen.Favorites) },
                                            onOpenLibrary = { selectTab(MainTab.LIBRARY) },
                                            onOpenPlaylists = { selectTab(MainTab.PLAYLISTS) },
                                            onOpenSearch = { push(Screen.Search) },
                                            onOpenSettings = { selectTab(MainTab.SETTINGS) },
                                            darkMode = settings.darkMode,
                                            onToggleTheme = { toggleTheme(it) },
                                            onTrackMenu = { openTrackMenu(it, null) },
                                            onRescan = { rescan() },
                                        )
                                        MainTab.LIBRARY -> LibraryScreen(
                                            library = state.library,
                                            player = playerState,
                                            progress = progress,
                                            onPlayTracks = { tracks, index -> startTracks(tracks, index) },
                                            onShuffleTracks = { shuffleAndOpen(it) },
                                            onOpenAlbum = { push(Screen.Album(it.key)) },
                                            onOpenArtist = { push(Screen.Artist(it.name)) },
                                            onOpenFolder = { push(Screen.Folder(it.path)) },
                                            onOpenSearch = { push(Screen.Search) },
                                            onTrackMenu = { openTrackMenu(it, null) },
                                            onRescan = { rescan() },
                                        )
                                        MainTab.PLAYLISTS -> PlaylistsScreen(
                                            library = state.library,
                                            playlists = playlists,
                                            favorites = favorites,
                                            recentIds = recentIds,
                                            playCounts = playCounts,
                                            onCreatePlaylist = {
                                                pendingPlaylistIds = null
                                                showCreatePlaylist = true
                                            },
                                            onOpenPlaylist = { push(Screen.PlaylistDetail(it.id)) },
                                            onOpenFavorites = { push(Screen.Favorites) },
                                            onOpenRecent = { push(Screen.Recent) },
                                            onOpenMostPlayed = { push(Screen.MostPlayed) },
                                        )
                                        MainTab.SETTINGS -> SettingsScreen(
                                            settings = settings,
                                            library = state.library,
                                            progress = progress,
                                            player = playerState,
                                            nowPlayingTrack = trackById[playerState.trackId],
                                            onDarkMode = { desiredDark ->
                                                if (desiredDark != settings.darkMode) toggleTheme(Offset.Zero)
                                            },
                                            onAccent = { app.settings.setAccent(it) },
                                            onLanguage = { app.settings.setLanguage(it) },
                                            onCavaStyle = { app.settings.setCavaStyle(it) },
                                            onMiniCava = { app.settings.setMiniCava(it) },
                                            onReduceMotion = { app.settings.setReduceMotion(it) },
                                            onAutoScan = { app.settings.setAutoScan(it) },
                                            onMinDuration = { app.settings.setMinDuration(it) },
                                            onResumeSession = { app.settings.setResumeLastSession(it) },
                                            onSkipSilence = {
                                                app.settings.setSkipSilence(it)
                                                app.player.setSkipSilence(it)
                                            },
                                            onSpeed = {
                                                app.settings.setPlaybackSpeed(it)
                                                app.player.setSpeed(it)
                                            },
                                            onRescan = { rescan() },
                                            onClearArtworkCache = {
                                                app.artwork.clearDiskCache()
                                                File(context.cacheDir, tr("notification_art")).deleteRecursively()
                                                toast(tr("Artwork cache cleared"))
                                            },
                                            onOpenEqualizer = { showEqualizer = true },
                                            onOpenSleepTimer = { showSleepTimer = true },
                                            onOpenNotificationSettings = { openNotificationSettings() },
                                            onCreateProfile = { app.settings.createProfile(it) },
                                            onRenameProfile = { app.settings.renameActiveProfile(it) },
                                            onActivateProfile = { app.settings.activateProfile(it) },
                                            onRestoreDefaultProfile = { app.settings.restoreDefaultProfile() },
                                        )
                                    }
                                    Screen.NowPlaying -> NowPlayingScreen(
                                        player = playerState,
                                        track = trackById[playerState.trackId],
                                        settings = settings,
                                        isFavorite = playerState.trackId in favorites,
                                        onBack = { goBack() },
                                        onToggleFavorite = {
                                            val id = playerState.trackId
                                            if (id > 0) {
                                                val favorite = app.libraryStore.toggleFavorite(id)
                                                toast(if (favorite) tr("Added to favorites") else tr("Removed from favorites"))
                                            }
                                        },
                                        onPlayPause = { app.player.togglePlayPause() },
                                        onNext = { app.player.next() },
                                        onPrevious = { app.player.previous() },
                                        onToggleShuffle = { app.player.toggleShuffle() },
                                        onCycleRepeat = { app.player.cycleRepeat() },
                                        onSeek = { app.player.seekToFraction(it) },
                                        onOpenQueue = { showQueue = true },
                                        onOpenEqualizer = { showEqualizer = true },
                                        onOpenSleepTimer = { showSleepTimer = true },
                                        onOpenAlbum = {
                                            val track = trackById[playerState.trackId]
                                            if (track != null) push(Screen.Album(track.albumKey)) else toast(tr("Album unavailable"))
                                        },
                                        onOpenArtist = {
                                            val name = trackById[playerState.trackId]?.displayArtist ?: playerState.artist
                                            if (name.isNotBlank()) push(Screen.Artist(name)) else toast(tr("Artist unavailable"))
                                        },
                                        onTrackMenu = {
                                            val track = trackById[playerState.trackId]
                                            if (track != null) openTrackMenu(track, null) else toast(tr("Track details unavailable"))
                                        },
                                        onBrowse = { browseLibrary() },
                                    )
                                    is Screen.Album -> {
                                        val album = state.library.albums.firstOrNull { it.key == screen.key }
                                        if (album == null) {
                                            MissingDetailScreen(tr("Album"), onBack = { goBack() })
                                        } else {
                                            AlbumDetailScreen(
                                                album = album,
                                                player = playerState,
                                                onBack = { goBack() },
                                                onPlay = { tracks, index -> startAndOpen(tracks, index) },
                                                onShuffle = { shuffleAndOpen(it) },
                                                onAddToQueue = {
                                                    app.player.addToQueue(it)
                                                    toast(tr("Added to queue"))
                                                },
                                                onOpenArtist = { push(Screen.Artist(it)) },
                                                onTrackMenu = { openTrackMenu(it, null) },
                                            )
                                        }
                                    }
                                    is Screen.Artist -> {
                                        val artist = state.library.artists.firstOrNull {
                                            it.name.equals(screen.name, ignoreCase = true)
                                        }
                                        if (artist == null) {
                                            MissingDetailScreen(tr("Artist"), onBack = { goBack() })
                                        } else {
                                            ArtistDetailScreen(
                                                artist = artist,
                                                library = state.library,
                                                player = playerState,
                                                onBack = { goBack() },
                                                onPlay = { tracks, index -> startAndOpen(tracks, index) },
                                                onShuffle = { shuffleAndOpen(it) },
                                                onAddToQueue = {
                                                    app.player.addToQueue(it)
                                                    toast(tr("Added to queue"))
                                                },
                                                onOpenAlbum = { push(Screen.Album(it.key)) },
                                                onTrackMenu = { openTrackMenu(it, null) },
                                            )
                                        }
                                    }
                                    is Screen.Folder -> {
                                        val folder = state.library.folders.firstOrNull { it.path == screen.path }
                                        if (folder == null) {
                                            MissingDetailScreen(tr("Folder"), onBack = { goBack() })
                                        } else {
                                            FolderDetailScreen(
                                                folder = folder,
                                                player = playerState,
                                                onBack = { goBack() },
                                                onPlay = { tracks, index -> startAndOpen(tracks, index) },
                                                onShuffle = { shuffleAndOpen(it) },
                                                onAddToQueue = {
                                                    app.player.addToQueue(it)
                                                    toast(tr("Added to queue"))
                                                },
                                                onTrackMenu = { openTrackMenu(it, null) },
                                            )
                                        }
                                    }
                                    is Screen.PlaylistDetail -> {
                                        val playlist = playlists.firstOrNull { it.id == screen.id }
                                        if (playlist == null) {
                                            MissingDetailScreen(tr("Playlist"), onBack = { goBack() })
                                        } else {
                                            val tracks = playlist.trackIds.mapNotNull { trackById[it] }
                                            PlaylistDetailScreen(
                                                playlist = playlist,
                                                tracks = tracks,
                                                player = playerState,
                                                onBack = { goBack() },
                                                onPlay = { list, index -> startAndOpen(list, index) },
                                                onShuffle = { shuffleAndOpen(it) },
                                                onAddToQueue = {
                                                    app.player.addToQueue(it)
                                                    toast(tr("Added to queue"))
                                                },
                                                onTrackMenu = { openTrackMenu(it, playlist.id) },
                                                onRename = { app.libraryStore.renamePlaylist(playlist.id, it) },
                                                onDelete = { app.libraryStore.deletePlaylist(playlist.id) },
                                                onBrowse = { browseLibrary() },
                                            )
                                        }
                                    }
                                    Screen.Favorites -> {
                                        val tracks = state.library.tracks.filter { it.id in favorites }
                                        TrackListScreen(
                                            title = tr("Favorites"),
                                            subtitle = if (tracks.isEmpty()) tr("Songs you keep close") else tr("${tracks.size} songs · ${formatLongDuration(tracks.sumOf { it.duration })}"),
                                            icon = ManaIcon.HEART,
                                            tracks = tracks,
                                            emptyTitle = tr("No favorites yet"),
                                            emptyMessage = tr("Tap the heart on any track or in the player to keep it here."),
                                            player = playerState,
                                            onBack = { goBack() },
                                            onPlay = { list, index -> startAndOpen(list, index) },
                                            onShuffle = { shuffleAndOpen(it) },
                                            onAddToQueue = {
                                                app.player.addToQueue(it)
                                                toast(tr("Added to queue"))
                                            },
                                            onTrackMenu = { openTrackMenu(it, null) },
                                            onBrowse = { browseLibrary() },
                                        )
                                    }
                                    Screen.Recent -> {
                                        val tracks = recentIds.mapNotNull { trackById[it] }
                                        TrackListScreen(
                                            title = tr("Recently played"),
                                            subtitle = if (tracks.isEmpty()) tr("Your listening trail") else tr("${tracks.size} songs · ${formatLongDuration(tracks.sumOf { it.duration })}"),
                                            icon = ManaIcon.TIMER,
                                            tracks = tracks,
                                            emptyTitle = tr("Nothing played yet"),
                                            emptyMessage = tr("Start a track and it will appear here."),
                                            player = playerState,
                                            onBack = { goBack() },
                                            onPlay = { list, index -> startAndOpen(list, index) },
                                            onShuffle = { shuffleAndOpen(it) },
                                            onAddToQueue = {
                                                app.player.addToQueue(it)
                                                toast(tr("Added to queue"))
                                            },
                                            onTrackMenu = { openTrackMenu(it, null) },
                                            onBrowse = { browseLibrary() },
                                        )
                                    }
                                    Screen.MostPlayed -> {
                                        val tracks = playCounts.entries
                                            .sortedByDescending { it.value }
                                            .mapNotNull { trackById[it.key] }
                                        TrackListScreen(
                                            title = tr("Most played"),
                                            subtitle = if (tracks.isEmpty()) tr("Your heaviest rotation") else tr("${tracks.size} songs · ${formatLongDuration(tracks.sumOf { it.duration })}"),
                                            icon = ManaIcon.CAVA,
                                            tracks = tracks,
                                            emptyTitle = tr("No plays counted yet"),
                                            emptyMessage = tr("Listen for a while and your most played tracks collect here."),
                                            player = playerState,
                                            onBack = { goBack() },
                                            onPlay = { list, index -> startAndOpen(list, index) },
                                            onShuffle = { shuffleAndOpen(it) },
                                            onAddToQueue = {
                                                app.player.addToQueue(it)
                                                toast(tr("Added to queue"))
                                            },
                                            onTrackMenu = { openTrackMenu(it, null) },
                                            onBrowse = { browseLibrary() },
                                        )
                                    }
                                    Screen.Search -> SearchScreen(
                                        library = state.library,
                                        player = playerState,
                                        recentIds = recentIds,
                                        onBack = { goBack() },
                                        onPlayTracks = { tracks, index -> startTracks(tracks, index) },
                                        onOpenAlbum = { push(Screen.Album(it.key)) },
                                        onOpenArtist = { push(Screen.Artist(it.name)) },
                                        onOpenFolder = { push(Screen.Folder(it.path)) },
                                        onTrackMenu = { openTrackMenu(it, null) },
                                    )
                                }
                                }

                                SnackbarHost(
                                    hostState = snackbar,
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(horizontal = 20.dp, vertical = 12.dp),
                                ) { data ->
                                    ManaSnackbar(data.visuals.message)
                                }
                            }

                            AnimatedVisibility(
                                visible = current != Screen.NowPlaying && playerState.hasTrack,
                                enter = if (settings.reduceMotion) {
                                    fadeIn(tween(100))
                                } else {
                                    fadeIn(tween(190)) + slideInVertically(tween(190)) { it / 4 } + expandVertically(tween(190))
                                },
                                exit = if (settings.reduceMotion) {
                                    fadeOut(tween(100))
                                } else {
                                    fadeOut(tween(150)) + slideOutVertically(tween(150)) { it / 5 } + shrinkVertically(tween(150))
                                },
                                label = "miniPlayerVisibility",
                            ) {
                                MiniPlayer(
                                    state = playerState,
                                    track = trackById[playerState.trackId],
                                    onClick = { push(Screen.NowPlaying) },
                                    onTogglePlay = { app.player.togglePlayPause() },
                                    onNext = { app.player.next() },
                                    showMiniCava = settings.showMiniCava,
                                )
                            }
                            if (current == null) {
                                ManaBottomBar(
                                    selected = tab,
                                    onSelect = { selectTab(it) },
                                )
                            }
                        }
                    }
                }
            }

            val openMenuTrack = menuTrack
            if (openMenuTrack != null) {
                TrackMenuSheet(
                    track = openMenuTrack,
                    isFavorite = openMenuTrack.id in favorites,
                    playlistName = menuPlaylistId?.let { id -> playlists.firstOrNull { it.id == id }?.name },
                    onDismiss = {
                        menuTrack = null
                        menuPlaylistId = null
                    },
                    onPlayNext = {
                        app.player.playNext(listOf(openMenuTrack))
                        toast(tr("Playing next"))
                        menuTrack = null
                        menuPlaylistId = null
                    },
                    onAddToQueue = {
                        app.player.addToQueue(listOf(openMenuTrack))
                        toast(tr("Added to queue"))
                        menuTrack = null
                        menuPlaylistId = null
                    },
                    onAddToPlaylist = {
                        addToPlaylistIds = listOf(openMenuTrack.id)
                        menuTrack = null
                        menuPlaylistId = null
                    },
                    onToggleFavorite = {
                        val favorite = app.libraryStore.toggleFavorite(openMenuTrack.id)
                        toast(if (favorite) tr("Added to favorites") else tr("Removed from favorites"))
                        menuTrack = null
                        menuPlaylistId = null
                    },
                    onGoToAlbum = {
                        push(Screen.Album(openMenuTrack.albumKey))
                        menuTrack = null
                        menuPlaylistId = null
                    },
                    onGoToArtist = {
                        push(Screen.Artist(openMenuTrack.displayArtist))
                        menuTrack = null
                        menuPlaylistId = null
                    },
                    onRemoveFromPlaylist = menuPlaylistId?.let { playlistId ->
                        {
                            app.libraryStore.removeTrackFromPlaylist(playlistId, openMenuTrack.id)
                            toast(tr("Removed from playlist"))
                            menuTrack = null
                            menuPlaylistId = null
                        }
                    },
                    onShare = {
                        shareTrack(openMenuTrack)
                        menuTrack = null
                        menuPlaylistId = null
                    },
                    onInfo = {
                        infoTrack = openMenuTrack
                        menuTrack = null
                        menuPlaylistId = null
                    },
                )
            }

            val info = infoTrack
            if (info != null) {
                TrackInfoDialog(track = info, onDismiss = { infoTrack = null })
            }

            val addIds = addToPlaylistIds
            if (addIds != null) {
                AddToPlaylistSheet(
                    trackTotal = addIds.size,
                    playlists = playlists,
                    tracksFor = { playlist -> playlist.trackIds.mapNotNull { trackById[it] } },
                    onDismiss = { addToPlaylistIds = null },
                    onAdd = { playlist ->
                        val added = app.libraryStore.addTracksToPlaylist(playlist.id, addIds)
                        toast(if (added) tr("Added to ${playlist.name}") else tr("Already in ${playlist.name}"))
                        addToPlaylistIds = null
                    },
                    onCreateNew = {
                        pendingPlaylistIds = addIds
                        addToPlaylistIds = null
                        showCreatePlaylist = true
                    },
                )
            }

            if (showCreatePlaylist) {
                CreatePlaylistDialog(
                    pendingTrackCount = pendingPlaylistIds?.size ?: 0,
                    onDismiss = {
                        showCreatePlaylist = false
                        pendingPlaylistIds = null
                    },
                    onCreate = { name ->
                        val created = app.libraryStore.createPlaylist(name)
                        if (created != null) {
                            val pending = pendingPlaylistIds
                            if (!pending.isNullOrEmpty()) {
                                app.libraryStore.addTracksToPlaylist(created.id, pending)
                                toast(tr("Playlist created with ${pending.size} tracks"))
                            } else {
                                toast(tr("Playlist created"))
                            }
                        }
                        showCreatePlaylist = false
                        pendingPlaylistIds = null
                    },
                )
            }

            if (showQueue) {
                QueueSheet(
                    player = playerState,
                    entries = queueEntries,
                    trackLookup = { id -> trackById[id] },
                    onDismiss = { showQueue = false },
                    onJump = { index ->
                        app.player.jumpToQueueIndex(index)
                        showQueue = false
                    },
                    onRemove = { index -> app.player.removeQueueItem(index) },
                    onClear = { app.player.clearQueue() },
                )
            }

            if (showEqualizer) {
                EqualizerSheet(
                    settings = settings,
                    onUpdate = { updated ->
                        app.settings.update { updated }
                        app.player.updateEqualizer(updated)
                    },
                    onDismiss = { showEqualizer = false },
                )
            }

            if (showSleepTimer) {
                SleepTimerSheet(
                    settings = settings,
                    onSet = { minutes ->
                        app.player.setSleepTimer(minutes)
                        app.settings.setSleepTimerEnd(System.currentTimeMillis() + minutes * 60_000L)
                        toast(tr("Sleep timer set for $minutes min"))
                    },
                    onCancel = {
                        app.player.cancelSleepTimer()
                        app.settings.setSleepTimerEnd(0L)
                        toast(tr("Sleep timer cancelled"))
                    },
                    onDismiss = { showSleepTimer = false },
                )
            }
            }
          }
        }
    }
}

@Composable
private fun MissingDetailScreen(
    title: String,
    onBack: () -> Unit,
) {
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        ScreenHeader(title = title, onBack = onBack)
        EmptyState(
            icon = ManaIcon.INFO,
            title = tr("Not available"),
            message = tr("This item is no longer in the local library. It may have been moved or deleted."),
            modifier = Modifier.weight(1f),
            actionLabel = tr("Back"),
            onAction = onBack,
        )
    }
}
