package com.manacode.manaudio.playback

import android.app.PendingIntent
import android.content.Intent
import android.media.AudioManager
import android.os.Bundle
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.CommandButton
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionCommands
import androidx.media3.session.SessionResult
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.manacode.manaudio.MainActivity
import com.manacode.manaudio.ManaudioApplication
import com.manacode.manaudio.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class PlaybackService : MediaSessionService() {

    private lateinit var player: ExoPlayer
    private var mediaSession: MediaSession? = null
    private lateinit var equalizer: EqualizerController
    private lateinit var app: ManaudioApplication
    private lateinit var cavaTap: CavaTap
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var sleepJob: Job? = null
    private var lastRecordedTrackId = -1L
    private var lastButtonSignature = ""

    override fun onCreate() {
        super.onCreate()
        app = application as ManaudioApplication
        cavaTap = CavaTap(CavaBus)

        player = ExoPlayer.Builder(this)
            .setRenderersFactory(CavaRenderersFactory(this, cavaTap))
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                true,
            )
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .setSkipSilenceEnabled(app.settings.value.skipSilence)
            .build()

        val audioManager = getSystemService(AudioManager::class.java)
        val sessionId = audioManager?.generateAudioSessionId() ?: 0
        if (sessionId > 0) {
            player.setAudioSessionId(sessionId)
        }
        player.setPlaybackSpeed(app.settings.value.playbackSpeed)

        equalizer = EqualizerController(sessionId)
        equalizer.apply(app.settings.value)

        val openPlayer = Intent(this, MainActivity::class.java).apply {
            action = MainActivity.ACTION_OPEN_PLAYER
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        val sessionActivity = PendingIntent.getActivity(
            this,
            0,
            openPlayer,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        mediaSession = MediaSession.Builder(this, player)
            .setSessionActivity(sessionActivity)
            .setCallback(SessionCallback())
            .setMediaButtonPreferences(buildMediaButtons())
            .build()

        val notificationProvider = DefaultMediaNotificationProvider.Builder(this)
            .setChannelId(CHANNEL_ID)
            .setChannelName(R.string.notification_channel_name)
            .build()
            .apply { setSmallIcon(R.drawable.ic_notification) }
        setMediaNotificationProvider(notificationProvider)

        player.addListener(object : Player.Listener {
            override fun onEvents(player: Player, events: Player.Events) {
                if (
                    events.containsAny(
                        Player.EVENT_SHUFFLE_MODE_ENABLED_CHANGED,
                        Player.EVENT_REPEAT_MODE_CHANGED,
                        Player.EVENT_IS_PLAYING_CHANGED,
                    )
                ) {
                    updateMediaButtons()
                }
                if (events.containsAny(Player.EVENT_PLAYBACK_STATE_CHANGED, Player.EVENT_IS_PLAYING_CHANGED)) {
                    cavaTap.setPlaying(player.isPlaying)
                    if (player.playbackState == Player.STATE_READY) equalizer.attach()
                }
                if (events.containsAny(Player.EVENT_MEDIA_ITEM_TRANSITION, Player.EVENT_TIMELINE_CHANGED)) {
                    recordCurrentTrack()
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                cavaTap.setPlaying(isPlaying)
                if (isPlaying) {
                    equalizer.attach()
                    recordCurrentTrack()
                }
                saveLastSession()
                updateMediaButtons()
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    equalizer.attach()
                }
                if (playbackState == Player.STATE_ENDED) {
                    saveLastSession()
                }
            }

            override fun onMediaItemTransition(mediaItem: androidx.media3.common.MediaItem?, reason: Int) {
                recordCurrentTrack()
                saveLastSession()
            }

            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                saveLastSession()
            }
        })

        cavaTap.start(serviceScope)
        scheduleSleepTimer(app.settings.value.sleepTimerEnd)
        serviceScope.launch {
            while (isActive) {
                delay(5_000L)
                if (player.isPlaying) saveLastSession()
            }
        }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onTaskRemoved(rootIntent: Intent?) {
        if (!player.playWhenReady) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        saveLastSession()
        sleepJob?.cancel()
        serviceScope.cancel()
        cavaTap.stop()
        equalizer.release()
        mediaSession?.release()
        mediaSession = null
        player.release()
        super.onDestroy()
    }

    private fun recordCurrentTrack() {
        val trackId = player.currentMediaItem?.mediaId?.toLongOrNull() ?: return
        if (trackId <= 0 || trackId == lastRecordedTrackId) return
        lastRecordedTrackId = trackId
        app.libraryStore.recordPlay(trackId)
    }

    private fun saveLastSession() {
        val trackId = player.currentMediaItem?.mediaId?.toLongOrNull() ?: return
        val position = player.currentPosition.coerceAtLeast(0L)
        app.settings.saveLastSession(trackId, position)
    }

    private fun buildMediaButtons(): List<CommandButton> {
        val shuffleOn = player.shuffleModeEnabled
        val shuffle = CommandButton.Builder(
            if (shuffleOn) CommandButton.ICON_SHUFFLE_ON else CommandButton.ICON_SHUFFLE_OFF,
        )
            .setDisplayName(if (shuffleOn) "Shuffle on" else "Shuffle off")
            .setSessionCommand(SessionCommand(ManaudioCommands.TOGGLE_SHUFFLE, Bundle.EMPTY))
            .build()

        val previous = CommandButton.Builder(CommandButton.ICON_PREVIOUS)
            .setDisplayName("Previous")
            .setPlayerCommand(Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM)
            .build()

        val playPause = CommandButton.Builder(
            if (player.isPlaying) CommandButton.ICON_PAUSE else CommandButton.ICON_PLAY,
        )
            .setDisplayName(if (player.isPlaying) "Pause" else "Play")
            .setPlayerCommand(Player.COMMAND_PLAY_PAUSE)
            .build()

        val next = CommandButton.Builder(CommandButton.ICON_NEXT)
            .setDisplayName("Next")
            .setPlayerCommand(Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM)
            .build()

        val repeatIcon = when (player.repeatMode) {
            Player.REPEAT_MODE_ONE -> CommandButton.ICON_REPEAT_ONE
            Player.REPEAT_MODE_ALL -> CommandButton.ICON_REPEAT_ALL
            else -> CommandButton.ICON_REPEAT_OFF
        }
        val repeat = CommandButton.Builder(repeatIcon)
            .setDisplayName("Repeat")
            .setSessionCommand(SessionCommand(ManaudioCommands.CYCLE_REPEAT, Bundle.EMPTY))
            .build()

        return listOf(shuffle, previous, playPause, next, repeat)
    }

    private fun updateMediaButtons() {
        val signature = "${player.shuffleModeEnabled}:${player.repeatMode}:${player.isPlaying}"
        if (signature == lastButtonSignature) return
        lastButtonSignature = signature
        runCatching { mediaSession?.setMediaButtonPreferences(buildMediaButtons()) }
    }

    private fun applyEqualizerFromBundle(bundle: Bundle) {
        val bands = bundle.getFloatArray("bands")
            ?.takeIf { it.size == 5 }
            ?.toList()
            ?: app.settings.value.equalizerBands
        val updated = app.settings.value.copy(
            equalizerEnabled = bundle.getBoolean("enabled", app.settings.value.equalizerEnabled),
            equalizerBands = bands,
            bassBoost = bundle.getInt("bass", app.settings.value.bassBoost),
        )
        equalizer.apply(updated)
    }

    private fun setSleepTimer(minutes: Int) {
        if (minutes <= 0) {
            cancelSleepTimer()
            return
        }
        val end = System.currentTimeMillis() + minutes * 60_000L
        app.settings.setSleepTimerEnd(end)
        scheduleSleepTimer(end)
    }

    private fun cancelSleepTimer() {
        sleepJob?.cancel()
        sleepJob = null
        app.settings.setSleepTimerEnd(0L)
    }

    private fun scheduleSleepTimer(end: Long) {
        sleepJob?.cancel()
        sleepJob = null
        if (end <= 0L) return
        val remaining = end - System.currentTimeMillis()
        if (remaining <= 0L) {
            app.settings.setSleepTimerEnd(0L)
            return
        }
        sleepJob = serviceScope.launch {
            delay(remaining)
            player.pause()
            saveLastSession()
            app.settings.setSleepTimerEnd(0L)
        }
    }

    private inner class SessionCallback : MediaSession.Callback {
        override fun onConnect(
            session: MediaSession,
            controller: MediaSession.ControllerInfo,
        ): MediaSession.ConnectionResult {
            val custom = SessionCommands.Builder()
                .add(SessionCommand(ManaudioCommands.EQ_UPDATE, Bundle.EMPTY))
                .add(SessionCommand(ManaudioCommands.SET_SKIP_SILENCE, Bundle.EMPTY))
                .add(SessionCommand(ManaudioCommands.SLEEP_TIMER, Bundle.EMPTY))
                .add(SessionCommand(ManaudioCommands.SLEEP_CANCEL, Bundle.EMPTY))
                .add(SessionCommand(ManaudioCommands.TOGGLE_SHUFFLE, Bundle.EMPTY))
                .add(SessionCommand(ManaudioCommands.CYCLE_REPEAT, Bundle.EMPTY))
                .add(SessionCommand(ManaudioCommands.SET_EQ, Bundle.EMPTY))
                .add(SessionCommand(ManaudioCommands.SET_BASS, Bundle.EMPTY))
                .build()
            return MediaSession.ConnectionResult.AcceptedResultBuilder(session)
                .setAvailableSessionCommands(custom)
                .setMediaButtonPreferences(buildMediaButtons())
                .build()
        }

        override fun onCustomCommand(
            session: MediaSession,
            controller: MediaSession.ControllerInfo,
            customCommand: SessionCommand,
            args: Bundle,
        ): ListenableFuture<SessionResult> {
            when (customCommand.customAction) {
                ManaudioCommands.EQ_UPDATE -> applyEqualizerFromBundle(args)
                ManaudioCommands.SET_SKIP_SILENCE -> {
                    val enabled = args.getBoolean("enabled", false)
                    player.skipSilenceEnabled = enabled
                }
                ManaudioCommands.SLEEP_TIMER -> setSleepTimer(args.getInt("minutes", 0))
                ManaudioCommands.SLEEP_CANCEL -> cancelSleepTimer()
                ManaudioCommands.TOGGLE_SHUFFLE -> {
                    player.shuffleModeEnabled = !player.shuffleModeEnabled
                    updateMediaButtons()
                }
                ManaudioCommands.CYCLE_REPEAT -> {
                    player.repeatMode = when (player.repeatMode) {
                        Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                        Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                        else -> Player.REPEAT_MODE_OFF
                    }
                    updateMediaButtons()
                }
                ManaudioCommands.SET_EQ -> {
                    val enabled = args.getBoolean("enabled", false)
                    app.settings.setEqualizerEnabled(enabled)
                    equalizer.apply(app.settings.value)
                }
                ManaudioCommands.SET_BASS -> {
                    val value = args.getInt("value", 0)
                    app.settings.setBassBoost(value)
                    equalizer.apply(app.settings.value)
                }
                else -> return Futures.immediateFuture(
                    SessionResult(SessionResult.RESULT_ERROR_NOT_SUPPORTED)
                )
            }
            return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
        }
    }

    companion object {
        const val CHANNEL_ID = "manaudio_playback"
    }
}
