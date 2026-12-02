package com.manacode.manaudio.data

import android.net.Uri
import androidx.media3.common.Player

data class Track(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val duration: Long,
    val uri: String,
    val folder: String,
    val dateAdded: Long,
    val trackNumber: Int = 0,
    val year: Int = 0,
    val size: Long = 0L,
    val mimeType: String = "",
) {
    val contentUri: Uri get() = Uri.parse(uri)
    val albumKey: String get() = if (albumId > 0) "album:$albumId" else "name:${album.lowercase()}|${artist.lowercase()}"
    val folderName: String get() = folder.substringAfterLast('/').ifBlank { "Music" }
    val displayArtist: String get() = artist.ifBlank { "Unknown Artist" }
    val displayAlbum: String get() = album.ifBlank { "Unknown Album" }
}

data class Album(
    val key: String,
    val name: String,
    val artist: String,
    val tracks: List<Track>,
) {
    val artworkTrack: Track get() = tracks.first()
    val duration: Long get() = tracks.sumOf { it.duration }
    val year: Int get() = tracks.firstOrNull { it.year > 0 }?.year ?: 0
}

data class Artist(
    val name: String,
    val tracks: List<Track>,
) {
    val albumCount: Int get() = tracks.map { it.albumKey }.distinct().size
    val artworkTrack: Track get() = tracks.first()
}

data class Folder(
    val path: String,
    val tracks: List<Track>,
) {
    val name: String get() = path.substringAfterLast('/').ifBlank { "Music" }
    val parent: String get() = path.substringBeforeLast('/', "").ifBlank { "Local storage" }
}

data class Playlist(
    val id: String,
    val name: String,
    val trackIds: List<Long>,
    val createdAt: Long,
)

data class LibrarySnapshot(
    val tracks: List<Track>,
    val albums: List<Album>,
    val artists: List<Artist>,
    val folders: List<Folder>,
    val scannedAt: Long,
    val scanDurationMs: Long,
    val minDurationSec: Int,
)

sealed interface LibraryState {
    data object Loading : LibraryState
    data object NeedsPermission : LibraryState
    data class Ready(val library: LibrarySnapshot) : LibraryState
    data class Empty(val scannedAt: Long) : LibraryState
    data class Error(val message: String) : LibraryState
}

data class ScanProgress(
    val scanning: Boolean = false,
    val processed: Int = 0,
    val total: Int = 0,
    val found: Int = 0,
    val phase: String = "",
    val error: String? = null,
) {
    val fraction: Float get() = if (total <= 0) 0f else (processed.toFloat() / total).coerceIn(0f, 1f)
}

enum class CavaStyle(val key: String, val label: String) {
    BARS("bars", "Bars"),
    MIRROR("mirror", "Mirror"),
    WAVE("wave", "Wave"),
    PULSE("pulse", "Pulse");

    companion object {
        fun fromKey(key: String?): CavaStyle = entries.firstOrNull { it.key == key } ?: BARS
    }
}

data class CavaFrame(
    val bars: List<Float> = emptyList(),
    val peaks: List<Float> = emptyList(),
    val energy: Float = 0f,
    val active: Boolean = false,
    val live: Boolean = false,
)

data class PlayerUiState(
    val connected: Boolean = false,
    val playing: Boolean = false,
    val playWhenReady: Boolean = false,
    val playbackState: Int = Player.STATE_IDLE,
    val trackId: Long = -1L,
    val title: String = "",
    val artist: String = "",
    val album: String = "",
    val artworkUri: String? = null,
    val duration: Long = 0L,
    val position: Long = 0L,
    val buffered: Long = 0L,
    val shuffle: Boolean = false,
    val repeatMode: Int = Player.REPEAT_MODE_OFF,
    val hasNext: Boolean = false,
    val hasPrevious: Boolean = false,
    val queueSize: Int = 0,
    val currentIndex: Int = 0,
    val error: String? = null,
) {
    val hasTrack: Boolean get() = trackId > 0L || title.isNotBlank()
    val repeatOne: Boolean get() = repeatMode == Player.REPEAT_MODE_ONE
}

data class AppSettings(
    val darkMode: Boolean = true,
    val accentKey: String = "mono",
    val activeProfileId: String = "default",
    val profiles: List<PersonalizationProfile> = listOf(PersonalizationProfile()),
    val language: String = "en",
    val cavaStyle: CavaStyle = CavaStyle.BARS,
    val showMiniCava: Boolean = true,
    val reduceMotion: Boolean = false,
    val autoScanOnLaunch: Boolean = true,
    val minDurationSec: Int = 20,
    val resumeLastSession: Boolean = true,
    val skipSilence: Boolean = false,
    val playbackSpeed: Float = 1f,
    val equalizerEnabled: Boolean = false,
    val equalizerPreset: Int = 0,
    val equalizerBands: List<Float> = listOf(0f, 0f, 0f, 0f, 0f),
    val bassBoost: Int = 0,
    val sleepTimerEnd: Long = 0L,
    val notificationPermissionAsked: Boolean = false,
)

data class PersonalizationProfile(
    val id: String = "default",
    val name: String = "Default",
    val darkMode: Boolean = true,
    val accentKey: String = "mono",
    val cavaStyle: CavaStyle = CavaStyle.BARS,
    val showMiniCava: Boolean = true,
    val reduceMotion: Boolean = false,
)
