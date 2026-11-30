package com.manacode.manaudio.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class LibraryStore(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("manaudio_library", Context.MODE_PRIVATE)

    private val _favorites = MutableStateFlow(readFavorites())
    val favorites: StateFlow<Set<Long>> = _favorites.asStateFlow()

    private val _playlists = MutableStateFlow(readPlaylists())
    val playlists: StateFlow<List<Playlist>> = _playlists.asStateFlow()

    private val _recent = MutableStateFlow(readRecent())
    val recent: StateFlow<List<Long>> = _recent.asStateFlow()

    private val _playCounts = MutableStateFlow(readPlayCounts())
    val playCounts: StateFlow<Map<Long, Int>> = _playCounts.asStateFlow()

    private fun readFavorites(): Set<Long> =
        prefs.getStringSet(KEY_FAVORITES, emptySet())
            .orEmpty()
            .mapNotNull { it.toLongOrNull() }
            .toSet()

    private fun readPlaylists(): List<Playlist> {
        val raw = prefs.getString(KEY_PLAYLISTS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val ids = obj.optJSONArray("trackIds") ?: JSONArray()
                    add(
                        Playlist(
                            id = obj.getString("id"),
                            name = obj.getString("name"),
                            trackIds = buildList {
                                for (j in 0 until ids.length()) add(ids.getLong(j))
                            },
                            createdAt = obj.optLong("createdAt", 0L),
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun readRecent(): List<Long> {
        val raw = prefs.getString(KEY_RECENT, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList { for (i in 0 until array.length()) add(array.getLong(i)) }
        }.getOrDefault(emptyList())
    }

    private fun readPlayCounts(): Map<Long, Int> {
        val raw = prefs.getString(KEY_PLAY_COUNTS, null) ?: return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                obj.keys().forEach { key ->
                    key.toLongOrNull()?.let { put(it, obj.optInt(key, 0)) }
                }
            }
        }.getOrDefault(emptyMap())
    }

    fun toggleFavorite(trackId: Long): Boolean {
        val current = _favorites.value
        val next = if (trackId in current) current - trackId else current + trackId
        _favorites.value = next
        prefs.edit().putStringSet(KEY_FAVORITES, next.map { it.toString() }.toSet()).apply()
        return trackId in next
    }

    fun isFavorite(trackId: Long): Boolean = trackId in _favorites.value

    fun recordPlay(trackId: Long) {
        if (trackId <= 0) return
        synchronized(this) {
            val nextRecent = (listOf(trackId) + _recent.value.filterNot { it == trackId }).take(80)
            _recent.value = nextRecent
            prefs.edit().putString(KEY_RECENT, JSONArray(nextRecent).toString()).apply()

            val counts = _playCounts.value.toMutableMap()
            counts[trackId] = (counts[trackId] ?: 0) + 1
            _playCounts.value = counts
            val json = JSONObject()
            counts.forEach { (id, count) -> json.put(id.toString(), count) }
            prefs.edit().putString(KEY_PLAY_COUNTS, json.toString()).apply()
        }
    }

    fun clearHistory() {
        _recent.value = emptyList()
        _playCounts.value = emptyMap()
        prefs.edit().remove(KEY_RECENT).remove(KEY_PLAY_COUNTS).apply()
    }

    fun createPlaylist(name: String): Playlist? {
        val clean = name.trim().take(64)
        if (clean.isBlank()) return null
        val playlist = Playlist(
            id = UUID.randomUUID().toString(),
            name = clean,
            trackIds = emptyList(),
            createdAt = System.currentTimeMillis(),
        )
        val next = _playlists.value + playlist
        persistPlaylists(next)
        return playlist
    }

    fun renamePlaylist(id: String, name: String) {
        val clean = name.trim().take(64)
        if (clean.isBlank()) return
        persistPlaylists(_playlists.value.map { if (it.id == id) it.copy(name = clean) else it })
    }

    fun deletePlaylist(id: String) {
        persistPlaylists(_playlists.value.filterNot { it.id == id })
    }

    fun addTracksToPlaylist(playlistId: String, trackIds: List<Long>): Boolean {
        val playlist = _playlists.value.firstOrNull { it.id == playlistId } ?: return false
        val merged = (playlist.trackIds + trackIds).distinct()
        if (merged.size == playlist.trackIds.size) return false
        persistPlaylists(_playlists.value.map {
            if (it.id == playlistId) it.copy(trackIds = merged) else it
        })
        return true
    }

    fun removeTrackFromPlaylist(playlistId: String, trackId: Long) {
        persistPlaylists(_playlists.value.map {
            if (it.id == playlistId) it.copy(trackIds = it.trackIds.filterNot { id -> id == trackId }) else it
        })
    }

    private fun persistPlaylists(playlists: List<Playlist>) {
        _playlists.value = playlists
        val array = JSONArray()
        playlists.forEach { playlist ->
            array.put(
                JSONObject()
                    .put("id", playlist.id)
                    .put("name", playlist.name)
                    .put("trackIds", JSONArray(playlist.trackIds))
                    .put("createdAt", playlist.createdAt)
            )
        }
        prefs.edit().putString(KEY_PLAYLISTS, array.toString()).apply()
    }

    companion object {
        private const val KEY_FAVORITES = "favorites"
        private const val KEY_PLAYLISTS = "playlists"
        private const val KEY_RECENT = "recent"
        private const val KEY_PLAY_COUNTS = "play_counts"
    }
}
