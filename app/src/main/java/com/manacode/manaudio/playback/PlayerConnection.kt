package com.manacode.manaudio.playback

import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.manacode.manaudio.art.ArtworkProvider
import com.manacode.manaudio.data.AppSettings
import com.manacode.manaudio.data.PlayerUiState
import com.manacode.manaudio.data.Track
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class QueueEntry(
    val index: Int,
    val trackId: Long,
    val title: String,
    val artist: String,
    val album: String,
    val artworkUri: String?,
    val duration: Long,
)

class PlayerConnection(
    private val context: Context,
    private val scope: CoroutineScope,
) {
    private val _state = MutableStateFlow(PlayerUiState())
    val state: StateFlow<PlayerUiState> = _state.asStateFlow()

    private var controller: MediaController? = null
    private var future: ListenableFuture<MediaController>? = null
    private var positionJob: Job? = null
    private val pendingActions = ArrayDeque<(MediaController) -> Unit>()

    private val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            sync(player)
        }

        override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
            _state.update { it.copy(error = error.message ?: "Playback error") }
        }
    }

    fun connect() {
        if (future != null) return
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        runCatching {
            future = MediaController.Builder(context, token).buildAsync()
            future?.addListener(
                {
                    runCatching {
                        val connected = future?.get() ?: return@runCatching
                        controller = connected
                        connected.addListener(listener)
                        sync(connected)
                        startPositionUpdates()
                        while (pendingActions.isNotEmpty()) {
                            pendingActions.removeFirst().invoke(connected)
                        }
                    }.onFailure { error ->
                        _state.update {
                            it.copy(error = error.message ?: "Player unavailable")
                        }
                    }
                },
                ContextCompat.getMainExecutor(context),
            )
        }.onFailure { error ->
            _state.update { it.copy(error = error.message ?: "Player unavailable") }
        }
    }

    private fun startPositionUpdates() {
        if (positionJob?.isActive == true) return
        positionJob = scope.launch(Dispatchers.Main.immediate) {
            while (isActive) {
                val player = controller
                if (player != null) {
                    val duration = player.duration.takeIf { it != C.TIME_UNSET && it > 0 }
                        ?: player.currentMediaItem?.mediaMetadata?.durationMs
                        ?: 0L
                    _state.update {
                        it.copy(
                            position = player.currentPosition.coerceAtLeast(0L),
                            buffered = player.bufferedPosition.coerceAtLeast(0L),
                            duration = duration,
                            queueSize = player.mediaItemCount,
                            currentIndex = player.currentMediaItemIndex,
                            hasNext = player.hasNextMediaItem(),
                            hasPrevious = player.hasPreviousMediaItem(),
                        )
                    }
                }
                delay(500)
            }
        }
    }

    private fun sync(player: Player) {
        val metadata = player.currentMediaItem?.mediaMetadata
        val trackId = player.currentMediaItem?.mediaId?.toLongOrNull() ?: -1L
        _state.value = PlayerUiState(
            connected = controller?.isConnected == true,
            playing = player.isPlaying,
            playWhenReady = player.playWhenReady,
            playbackState = player.playbackState,
            trackId = trackId,
            title = metadata?.title?.toString().orEmpty(),
            artist = metadata?.artist?.toString().orEmpty(),
            album = metadata?.albumTitle?.toString().orEmpty(),
            artworkUri = metadata?.artworkUri?.toString(),
            duration = player.duration.takeIf { it != C.TIME_UNSET && it > 0 }
                ?: metadata?.durationMs
                ?: 0L,
            position = player.currentPosition.coerceAtLeast(0L),
            buffered = player.bufferedPosition.coerceAtLeast(0L),
            shuffle = player.shuffleModeEnabled,
            repeatMode = player.repeatMode,
            hasNext = player.hasNextMediaItem(),
            hasPrevious = player.hasPreviousMediaItem(),
            queueSize = player.mediaItemCount,
            currentIndex = player.currentMediaItemIndex,
            error = player.playerError?.message,
        )
    }

    private fun runOrQueue(action: (MediaController) -> Unit) {
        val player = controller
        if (player != null) action(player) else pendingActions.addLast(action)
    }

    private fun mediaItem(track: Track): MediaItem {
        val extras = Bundle().apply {
            putString("folder", track.folder)
            putString("mime", track.mimeType)
            putLong("size", track.size)
            putInt("year", track.year)
            putInt("trackNumber", track.trackNumber)
        }
        return MediaItem.Builder()
            .setUri(track.uri)
            .setMediaId(track.id.toString())
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(track.title)
                    .setArtist(track.displayArtist)
                    .setAlbumTitle(track.displayAlbum)
                    .setArtworkUri(ArtworkProvider.uri(context, track.id))
                    .setDurationMs(track.duration)
                    .setIsPlayable(true)
                    .setExtras(extras)
                    .build()
            )
            .build()
    }

    fun playTracks(tracks: List<Track>, startIndex: Int = 0, shuffle: Boolean = false) {
        if (tracks.isEmpty()) return
        val items = tracks.map(::mediaItem)
        runOrQueue { player ->
            player.setMediaItems(items, startIndex.coerceIn(0, items.lastIndex), 0L)
            player.shuffleModeEnabled = shuffle
            player.prepare()
            player.play()
        }
    }

    fun restore(tracks: List<Track>, startIndex: Int, position: Long) {
        if (tracks.isEmpty()) return
        val items = tracks.map(::mediaItem)
        runOrQueue { player ->
            player.setMediaItems(items, startIndex.coerceIn(0, items.lastIndex), position.coerceAtLeast(0L))
            player.shuffleModeEnabled = false
            player.prepare()
            player.playWhenReady = false
        }
    }

    fun playPlaylist(tracks: List<Track>, shuffle: Boolean = false) {
        if (tracks.isEmpty()) return
        val start = if (shuffle) tracks.indices.random() else 0
        playTracks(tracks, start, shuffle)
    }

    fun playNext(tracks: List<Track>) {
        if (tracks.isEmpty()) return
        val items = tracks.map(::mediaItem)
        runOrQueue { player ->
            if (player.mediaItemCount == 0) {
                player.setMediaItems(items)
                player.prepare()
                player.play()
            } else {
                val index = (player.currentMediaItemIndex + 1).coerceIn(0, player.mediaItemCount)
                player.addMediaItems(index, items)
            }
        }
    }

    fun addToQueue(tracks: List<Track>) {
        if (tracks.isEmpty()) return
        val items = tracks.map(::mediaItem)
        runOrQueue { player ->
            if (player.mediaItemCount == 0) {
                player.setMediaItems(items)
                player.prepare()
            } else {
                player.addMediaItems(items)
            }
        }
    }

    fun togglePlayPause() {
        runOrQueue { player ->
            when {
                player.isPlaying || player.playWhenReady -> player.pause()
                player.playbackState == Player.STATE_IDLE && player.mediaItemCount > 0 -> {
                    player.prepare()
                    player.play()
                }
                else -> player.play()
            }
        }
    }

    fun next() {
        runOrQueue { player ->
            if (player.hasNextMediaItem()) player.seekToNextMediaItem()
            else if (player.mediaItemCount > 0) {
                player.seekTo(0, 0L)
                player.play()
            }
        }
    }

    fun previous() {
        runOrQueue { player ->
            if (player.currentPosition > 3_500L) {
                player.seekTo(0L)
            } else if (player.hasPreviousMediaItem()) {
                player.seekToPreviousMediaItem()
            } else {
                player.seekTo(0L)
            }
        }
    }

    fun seekTo(positionMs: Long) {
        runOrQueue { it.seekTo(positionMs.coerceAtLeast(0L)) }
    }

    fun seekToFraction(fraction: Float) {
        val duration = _state.value.duration
        if (duration > 0) seekTo((duration * fraction.coerceIn(0f, 1f)).toLong())
    }

    fun toggleShuffle() {
        runOrQueue { it.shuffleModeEnabled = !it.shuffleModeEnabled }
    }

    fun cycleRepeat() {
        runOrQueue { player ->
            player.repeatMode = when (player.repeatMode) {
                Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                else -> Player.REPEAT_MODE_OFF
            }
        }
    }

    fun setSpeed(speed: Float) {
        runOrQueue { it.setPlaybackSpeed(speed) }
    }

    fun setSkipSilence(enabled: Boolean) {
        runOrQueue { player ->
            player.sendCustomCommand(
                SessionCommand(ManaudioCommands.SET_SKIP_SILENCE, Bundle.EMPTY),
                Bundle().apply { putBoolean("enabled", enabled) },
            )
        }
    }

    fun updateEqualizer(settings: AppSettings) {
        runOrQueue { player ->
            player.sendCustomCommand(
                SessionCommand(ManaudioCommands.EQ_UPDATE, Bundle.EMPTY),
                Bundle().apply {
                    putBoolean("enabled", settings.equalizerEnabled)
                    putFloatArray("bands", settings.equalizerBands.toFloatArray())
                    putInt("bass", settings.bassBoost)
                },
            )
        }
    }

    fun setSleepTimer(minutes: Int) {
        runOrQueue { player ->
            player.sendCustomCommand(
                SessionCommand(ManaudioCommands.SLEEP_TIMER, Bundle.EMPTY),
                Bundle().apply { putInt("minutes", minutes) },
            )
        }
    }

    fun cancelSleepTimer() {
        runOrQueue { player ->
            player.sendCustomCommand(
                SessionCommand(ManaudioCommands.SLEEP_CANCEL, Bundle.EMPTY),
                Bundle.EMPTY,
            )
        }
    }

    fun queueCount(): Int = controller?.mediaItemCount ?: 0

    fun currentQueueIndex(): Int = controller?.currentMediaItemIndex ?: -1

    fun queueEntry(index: Int): QueueEntry? {
        val player = controller ?: return null
        if (index < 0 || index >= player.mediaItemCount) return null
        val item = player.getMediaItemAt(index)
        val metadata = item.mediaMetadata
        return QueueEntry(
            index = index,
            trackId = item.mediaId.toLongOrNull() ?: -1L,
            title = metadata.title?.toString().orEmpty(),
            artist = metadata.artist?.toString().orEmpty(),
            album = metadata.albumTitle?.toString().orEmpty(),
            artworkUri = metadata.artworkUri?.toString(),
            duration = metadata.durationMs ?: 0L,
        )
    }

    fun jumpToQueueIndex(index: Int) {
        runOrQueue { player ->
            if (index in 0 until player.mediaItemCount) {
                player.seekTo(index, 0L)
                player.play()
            }
        }
    }

    fun removeQueueItem(index: Int) {
        runOrQueue { player ->
            if (index in 0 until player.mediaItemCount) player.removeMediaItem(index)
        }
    }

    fun clearQueue() {
        runOrQueue { player ->
            player.stop()
            player.clearMediaItems()
        }
    }

    fun stop() {
        runOrQueue { it.stop() }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }
}
