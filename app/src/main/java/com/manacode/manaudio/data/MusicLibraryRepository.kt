package com.manacode.manaudio.data

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

/**
 * MediaStore is the fastest source of truth on Android: one query per volume,
 * no file walking, no MediaMetadataRetriever calls and no bitmap decoding.
 * Artwork is deliberately lazy so a 20,000 track library still opens instantly.
 */
class MusicLibraryRepository(
    private val context: Context,
    private val settings: SettingsStore,
    private val scope: kotlinx.coroutines.CoroutineScope,
) {
    private val _state = MutableStateFlow<LibraryState>(LibraryState.Loading)
    val state: StateFlow<LibraryState> = _state.asStateFlow()

    private val _progress = MutableStateFlow(ScanProgress())
    val progress: StateFlow<ScanProgress> = _progress.asStateFlow()

    private val scanMutex = Mutex()
    private var scanJob: Job? = null
    private var initialized = false
    private val cacheFile = File(context.filesDir, "library_index_v1.bin")

    fun init() {
        if (initialized) return
        initialized = true
        scope.launch(Dispatchers.IO) {
            val hasPermission = hasAudioPermission()
            if (!hasPermission) {
                _state.value = LibraryState.NeedsPermission
                return@launch
            }

            val cached = runCatching { readCache() }.getOrNull()
            if (cached != null && cached.minDurationSec == settings.value.minDurationSec) {
                _state.value = LibraryState.Ready(cached)
            }

            val shouldScan = cached == null ||
                (settings.value.autoScanOnLaunch && cached.minDurationSec == settings.value.minDurationSec)
            if (shouldScan) {
                refresh(silent = cached != null)
            } else if (cached != null) {
                _state.value = LibraryState.Ready(cached)
            }
        }
    }

    fun hasAudioPermission(): Boolean {
        val permission = if (Build.VERSION.SDK_INT >= 33) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        return ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    }

    fun onPermissionGranted() {
        if (scanJob?.isActive == true) return
        val hasCache = (_state.value as? LibraryState.Ready) != null
        refresh(silent = hasCache)
    }

    fun refresh(silent: Boolean = false) {
        if (scanJob?.isActive == true) return
        scanJob = scope.launch {
            scanMutex.withLock {
                if (!hasAudioPermission()) {
                    _state.value = LibraryState.NeedsPermission
                    return@withLock
                }
                scanLibrary(silent)
            }
        }
    }

    fun cancelScan() {
        scanJob?.cancel()
        scanJob = null
        _progress.value = _progress.value.copy(scanning = false, phase = "Paused")
    }

    private suspend fun scanLibrary(silent: Boolean) = withContext(Dispatchers.IO) {
        val startedAt = System.currentTimeMillis()
        val existing = (_state.value as? LibraryState.Ready)?.library
        if (existing == null) _state.value = LibraryState.Loading
        _progress.value = ScanProgress(scanning = true, phase = "Reading MediaStore")

        val minSec = settings.value.minDurationSec.coerceIn(0, 300)
        val tracks = mutableListOf<Track>()
        val seen = HashSet<String>(4096)
        var totalRows = 0
        var processed = 0
        var lastPublish = 0L

        try {
            val volumes = mediaVolumes()
            for (volume in volumes) {
                val collection = collectionFor(volume)
                val projection = projection()
                val selection = buildSelection()
                var cursor: Cursor? = null
                try {
                    cursor = context.contentResolver.query(
                        collection,
                        projection,
                        selection,
                        null,
                        "${MediaStore.Audio.Media.DATE_ADDED} DESC",
                    )
                    if (cursor == null) continue
                    totalRows += cursor.count
                    val idx = ColumnIndexes(cursor)
                    while (cursor.moveToNext()) {
                        processed++
                        val track = cursor.toTrack(collection, idx)
                        if (track != null && track.duration >= minSec * 1000L) {
                            if (seen.add(track.uri)) tracks.add(track)
                        }
                        val now = System.currentTimeMillis()
                        if (now - lastPublish > 120L || processed == totalRows) {
                            lastPublish = now
                            _progress.value = ScanProgress(
                                scanning = true,
                                processed = processed,
                                total = totalRows,
                                found = tracks.size,
                                phase = "Indexing audio",
                            )
                        }
                    }
                } finally {
                    cursor?.close()
                }
            }

            _progress.value = ScanProgress(
                scanning = true,
                processed = processed.coerceAtLeast(0),
                total = totalRows.coerceAtLeast(processed),
                found = tracks.size,
                phase = "Organizing library",
            )

            if (tracks.isEmpty()) {
                _state.value = LibraryState.Empty(System.currentTimeMillis())
                _progress.value = ScanProgress(
                    scanning = false,
                    processed = processed,
                    total = totalRows,
                    found = 0,
                    phase = "No audio found",
                )
                runCatching { cacheFile.delete() }
                return@withContext
            }

            val snapshot = buildSnapshot(tracks, startedAt, System.currentTimeMillis() - startedAt, minSec)
            runCatching { writeCache(snapshot) }
            _state.value = LibraryState.Ready(snapshot)
            _progress.value = ScanProgress(
                scanning = false,
                processed = processed,
                total = totalRows.coerceAtLeast(processed),
                found = tracks.size,
                phase = "Ready",
            )
        } catch (e: SecurityException) {
            _progress.value = ScanProgress(
                scanning = false,
                processed = processed,
                total = totalRows,
                found = tracks.size,
                phase = "Permission required",
                error = "Audio access was revoked.",
            )
            if (existing == null) _state.value = LibraryState.NeedsPermission
        } catch (e: Exception) {
            _progress.value = ScanProgress(
                scanning = false,
                processed = processed,
                total = totalRows,
                found = tracks.size,
                phase = "Scan failed",
                error = e.message ?: "Could not read the audio library.",
            )
            if (existing == null) {
                _state.value = LibraryState.Error(e.message ?: "Could not read the audio library.")
            }
        }
    }

    private fun mediaVolumes(): Set<String> {
        return if (Build.VERSION.SDK_INT >= 29) {
            runCatching { MediaStore.getExternalVolumeNames(context) }
                .getOrElse { setOf(MediaStore.VOLUME_EXTERNAL_PRIMARY) }
        } else {
            setOf("external")
        }
    }

    private fun collectionFor(volume: String): Uri {
        return if (Build.VERSION.SDK_INT >= 29) {
            MediaStore.Audio.Media.getContentUri(volume)
        } else {
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        }
    }

    private fun projection(): Array<String> {
        val columns = mutableListOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM_ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.DISPLAY_NAME,
            MediaStore.Audio.Media.DATE_ADDED,
            MediaStore.Audio.Media.TRACK,
            MediaStore.Audio.Media.YEAR,
            MediaStore.Audio.Media.SIZE,
            MediaStore.Audio.Media.MIME_TYPE,
        )
        if (Build.VERSION.SDK_INT >= 29) {
            columns += MediaStore.Audio.Media.RELATIVE_PATH
            columns += MediaStore.Audio.Media.IS_PENDING
        }
        return columns.toTypedArray()
    }

    private fun buildSelection(): String {
        val base = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND ${MediaStore.Audio.Media.DURATION} >= 1000"
        return if (Build.VERSION.SDK_INT >= 29) {
            "$base AND ${MediaStore.Audio.Media.IS_PENDING} = 0"
        } else {
            base
        }
    }

    private fun buildSnapshot(
        tracks: List<Track>,
        scannedAt: Long,
        scanDurationMs: Long,
        minDurationSec: Int,
    ): LibrarySnapshot {
        val sortedTracks = tracks.sortedWith(
            compareByDescending<Track> { it.dateAdded }.thenBy { it.title.lowercase() }
        )

        val albums = sortedTracks
            .groupBy { it.albumKey }
            .map { (key, list) ->
                val ordered = list.sortedWith(
                    compareBy<Track> { if (it.trackNumber > 0) it.trackNumber else Int.MAX_VALUE }
                        .thenBy { it.title.lowercase() }
                )
                val primaryArtist = ordered
                    .groupingBy { it.displayArtist }
                    .eachCount()
                    .maxByOrNull { it.value }
                    ?.key
                    ?: "Unknown Artist"
                Album(
                    key = key,
                    name = ordered.first().displayAlbum,
                    artist = primaryArtist,
                    tracks = ordered,
                )
            }
            .sortedBy { it.name.lowercase() }

        val artists = sortedTracks
            .groupBy { it.displayArtist }
            .map { (name, list) -> Artist(name, list) }
            .sortedBy { it.name.lowercase() }

        val folders = sortedTracks
            .groupBy { it.folder.ifBlank { "Music" } }
            .map { (path, list) -> Folder(path, list) }
            .sortedBy { it.path.lowercase() }

        return LibrarySnapshot(
            tracks = sortedTracks,
            albums = albums,
            artists = artists,
            folders = folders,
            scannedAt = scannedAt,
            scanDurationMs = scanDurationMs,
            minDurationSec = minDurationSec,
        )
    }

    private fun Cursor.toTrack(collection: Uri, idx: ColumnIndexes): Track? {
        val id = getLong(idx.id)
        if (id <= 0) return null
        val dataPath = getString(idx.data)
        val displayName = getString(idx.displayName)
        val relativePath = if (idx.relativePath >= 0) getString(idx.relativePath) else null
        val rawTitle = getString(idx.title)
        val fallbackName = displayName ?: dataPath?.substringAfterLast('/')
        val title = cleanTitle(rawTitle, fallbackName)
        val rawArtist = getString(idx.artist)?.takeIf { it.isNotBlank() && it != "<unknown>" }
        val albumArtist = getString(idx.albumArtist)?.takeIf { it.isNotBlank() && it != "<unknown>" }
        val artist = (rawArtist ?: albumArtist ?: "Unknown Artist").trim()
        val album = getString(idx.album)?.takeIf { it.isNotBlank() && it != "<unknown>" }?.trim()
            ?: "Unknown Album"
        val albumId = getLong(idx.albumId)
        val duration = getLong(idx.duration)
        if (duration <= 0) return null
        val folder = when {
            !dataPath.isNullOrBlank() -> normalizeFolder(dataPath.substringBeforeLast('/'))
            !relativePath.isNullOrBlank() -> normalizeFolder(relativePath.trimEnd('/'))
            else -> "Music"
        }
        return Track(
            id = id,
            title = title,
            artist = artist,
            album = album,
            albumId = albumId,
            duration = duration,
            uri = ContentUris.withAppendedId(collection, id).toString(),
            folder = folder,
            dateAdded = getLong(idx.dateAdded).coerceAtLeast(0L) * 1000L,
            trackNumber = getInt(idx.trackNumber).let { if (it > 1000) it % 1000 else it },
            year = getInt(idx.year).coerceAtLeast(0),
            size = getLong(idx.size),
            mimeType = getString(idx.mimeType).orEmpty(),
        )
    }

    private fun cleanTitle(rawTitle: String?, fallbackName: String?): String {
        val candidate = rawTitle?.trim()
        if (!candidate.isNullOrBlank() && candidate != "<unknown>") return candidate
        return fallbackName
            ?.substringBeforeLast('.')
            ?.replace('_', ' ')
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: "Untitled"
    }

    private fun normalizeFolder(path: String): String {
        var value = path.trim().removePrefix("file://")
        value = value.removePrefix("/storage/emulated/0")
        value = value.removePrefix("/sdcard")
        if (value.startsWith("/storage/")) {
            // Removable volumes look like /storage/1234-ABCD/Music/Album.
            // Drop the volume identifier so folders group across SD cards.
            value = value.removePrefix("/storage/").substringAfter('/', "")
        }
        return value.trim('/').ifBlank { "Music" }
    }

    private fun writeCache(snapshot: LibrarySnapshot) {
        val temp = File(cacheFile.parentFile, cacheFile.name + ".tmp")
        DataOutputStream(BufferedOutputStream(FileOutputStream(temp))).use { out ->
            out.writeInt(MAGIC)
            out.writeInt(VERSION)
            out.writeLong(snapshot.scannedAt)
            out.writeLong(snapshot.scanDurationMs)
            out.writeInt(snapshot.minDurationSec)
            out.writeInt(snapshot.tracks.size)
            snapshot.tracks.forEach { track ->
                out.writeLong(track.id)
                out.writeString(track.title)
                out.writeString(track.artist)
                out.writeString(track.album)
                out.writeLong(track.albumId)
                out.writeLong(track.duration)
                out.writeString(track.uri)
                out.writeString(track.folder)
                out.writeLong(track.dateAdded)
                out.writeInt(track.trackNumber)
                out.writeInt(track.year)
                out.writeLong(track.size)
                out.writeString(track.mimeType)
            }
        }
        if (cacheFile.exists()) cacheFile.delete()
        if (!temp.renameTo(cacheFile)) {
            temp.copyTo(cacheFile, overwrite = true)
            temp.delete()
        }
    }

    private fun readCache(): LibrarySnapshot? {
        if (!cacheFile.exists()) return null
        DataInputStream(BufferedInputStream(FileInputStream(cacheFile))).use { input ->
            if (input.readInt() != MAGIC) return null
            if (input.readInt() != VERSION) return null
            val scannedAt = input.readLong()
            val scanDurationMs = input.readLong()
            val minDurationSec = input.readInt()
            val count = input.readInt()
            if (count < 0 || count > 500_000) return null
            val tracks = ArrayList<Track>(count)
            repeat(count) {
                tracks += Track(
                    id = input.readLong(),
                    title = input.readString(),
                    artist = input.readString(),
                    album = input.readString(),
                    albumId = input.readLong(),
                    duration = input.readLong(),
                    uri = input.readString(),
                    folder = input.readString(),
                    dateAdded = input.readLong(),
                    trackNumber = input.readInt(),
                    year = input.readInt(),
                    size = input.readLong(),
                    mimeType = input.readString(),
                )
            }
            return buildSnapshot(tracks, scannedAt, scanDurationMs, minDurationSec)
        }
    }

    private fun DataOutputStream.writeString(value: String) {
        val bytes = value.toByteArray(Charsets.UTF_8)
        writeInt(bytes.size)
        write(bytes)
    }

    private fun DataInputStream.readString(): String {
        val size = readInt()
        if (size < 0 || size > 4 * 1024 * 1024) throw IllegalStateException("Corrupt library cache")
        val bytes = ByteArray(size)
        readFully(bytes)
        return String(bytes, Charsets.UTF_8)
    }

    private class ColumnIndexes(cursor: Cursor) {
        val id = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
        val title = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
        val artist = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
        val albumArtist = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ARTIST)
        val album = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
        val albumId = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
        val duration = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
        val data = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
        val displayName = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
        val dateAdded = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
        val trackNumber = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TRACK)
        val year = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.YEAR)
        val size = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
        val mimeType = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE)
        val relativePath = if (Build.VERSION.SDK_INT >= 29) {
            cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.RELATIVE_PATH)
        } else {
            -1
        }
    }

    companion object {
        private const val MAGIC = 0x4D414E41
        private const val VERSION = 2
    }
}
