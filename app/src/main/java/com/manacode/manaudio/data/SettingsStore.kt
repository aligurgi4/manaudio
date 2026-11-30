package com.manacode.manaudio.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsStore(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("manaudio_settings", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    /** Synchronous snapshot for playback and scanning code. */
    val value: AppSettings get() = _settings.value

    private fun readSettings(): AppSettings {
        val bands = prefs.getString(KEY_EQ_BANDS, null)
            ?.split(',')
            ?.mapNotNull { it.toFloatOrNull() }
            ?.takeIf { it.size == 5 }
            ?: listOf(0f, 0f, 0f, 0f, 0f)

        return AppSettings(
            darkMode = prefs.getBoolean(KEY_DARK_MODE, true),
            language = prefs.getString(KEY_LANGUAGE, "en")?.takeIf { it == "fa" } ?: "en",
            cavaStyle = CavaStyle.fromKey(prefs.getString(KEY_CAVA_STYLE, null)),
            showMiniCava = prefs.getBoolean(KEY_MINI_CAVA, true),
            reduceMotion = prefs.getBoolean(KEY_REDUCE_MOTION, false),
            autoScanOnLaunch = prefs.getBoolean(KEY_AUTO_SCAN, true),
            minDurationSec = prefs.getInt(KEY_MIN_DURATION, 20),
            resumeLastSession = prefs.getBoolean(KEY_RESUME, true),
            skipSilence = prefs.getBoolean(KEY_SKIP_SILENCE, false),
            playbackSpeed = prefs.getFloat(KEY_SPEED, 1f),
            equalizerEnabled = prefs.getBoolean(KEY_EQ_ENABLED, false),
            equalizerPreset = prefs.getInt(KEY_EQ_PRESET, 0),
            equalizerBands = bands,
            bassBoost = prefs.getInt(KEY_BASS, 0),
            sleepTimerEnd = prefs.getLong(KEY_SLEEP_END, 0L),
            notificationPermissionAsked = prefs.getBoolean(KEY_NOTIF_ASKED, false),
        )
    }

    fun update(transform: (AppSettings) -> AppSettings) {
        val updated = transform(_settings.value)
        _settings.value = updated
        prefs.edit()
            .putBoolean(KEY_DARK_MODE, updated.darkMode)
            .putString(KEY_LANGUAGE, updated.language)
            .putString(KEY_CAVA_STYLE, updated.cavaStyle.key)
            .putBoolean(KEY_MINI_CAVA, updated.showMiniCava)
            .putBoolean(KEY_REDUCE_MOTION, updated.reduceMotion)
            .putBoolean(KEY_AUTO_SCAN, updated.autoScanOnLaunch)
            .putInt(KEY_MIN_DURATION, updated.minDurationSec)
            .putBoolean(KEY_RESUME, updated.resumeLastSession)
            .putBoolean(KEY_SKIP_SILENCE, updated.skipSilence)
            .putFloat(KEY_SPEED, updated.playbackSpeed)
            .putBoolean(KEY_EQ_ENABLED, updated.equalizerEnabled)
            .putInt(KEY_EQ_PRESET, updated.equalizerPreset)
            .putString(KEY_EQ_BANDS, updated.equalizerBands.joinToString(","))
            .putInt(KEY_BASS, updated.bassBoost)
            .putLong(KEY_SLEEP_END, updated.sleepTimerEnd)
            .putBoolean(KEY_NOTIF_ASKED, updated.notificationPermissionAsked)
            .apply()
    }

    fun setCavaStyle(style: CavaStyle) = update { it.copy(cavaStyle = style) }
    fun setDarkMode(enabled: Boolean) = update { it.copy(darkMode = enabled) }
    fun setLanguage(language: String) = update { it.copy(language = if (language == "fa") "fa" else "en") }
    fun setMiniCava(enabled: Boolean) = update { it.copy(showMiniCava = enabled) }
    fun setReduceMotion(enabled: Boolean) = update { it.copy(reduceMotion = enabled) }
    fun setAutoScan(enabled: Boolean) = update { it.copy(autoScanOnLaunch = enabled) }
    fun setMinDuration(seconds: Int) = update { it.copy(minDurationSec = seconds) }
    fun setResumeLastSession(enabled: Boolean) = update { it.copy(resumeLastSession = enabled) }
    fun setSkipSilence(enabled: Boolean) = update { it.copy(skipSilence = enabled) }
    fun setPlaybackSpeed(speed: Float) = update { it.copy(playbackSpeed = speed) }
    fun setEqualizerEnabled(enabled: Boolean) = update { it.copy(equalizerEnabled = enabled) }
    fun setEqualizerPreset(preset: Int) = update { it.copy(equalizerPreset = preset) }
    fun setEqualizerBands(bands: List<Float>) = update {
        it.copy(equalizerBands = bands, equalizerPreset = EqualizerPresets.CUSTOM)
    }
    fun setBassBoost(value: Int) = update { it.copy(bassBoost = value.coerceIn(0, 1000)) }
    fun setSleepTimerEnd(end: Long) = update { it.copy(sleepTimerEnd = end) }
    fun setNotificationPermissionAsked(asked: Boolean) = update {
        it.copy(notificationPermissionAsked = asked)
    }

    fun saveLastSession(trackId: Long, position: Long) {
        prefs.edit()
            .putLong(KEY_LAST_TRACK, trackId)
            .putLong(KEY_LAST_POSITION, position.coerceAtLeast(0L))
            .apply()
    }

    fun lastTrackId(): Long = prefs.getLong(KEY_LAST_TRACK, -1L)
    fun lastPosition(): Long = prefs.getLong(KEY_LAST_POSITION, 0L)

    companion object {
        private const val KEY_DARK_MODE = "dark_mode"
        private const val KEY_LANGUAGE = "language"
        private const val KEY_CAVA_STYLE = "cava_style"
        private const val KEY_MINI_CAVA = "mini_cava"
        private const val KEY_REDUCE_MOTION = "reduce_motion"
        private const val KEY_AUTO_SCAN = "auto_scan"
        private const val KEY_MIN_DURATION = "min_duration"
        private const val KEY_RESUME = "resume_last"
        private const val KEY_SKIP_SILENCE = "skip_silence"
        private const val KEY_SPEED = "speed"
        private const val KEY_EQ_ENABLED = "eq_enabled"
        private const val KEY_EQ_PRESET = "eq_preset"
        private const val KEY_EQ_BANDS = "eq_bands"
        private const val KEY_BASS = "bass_boost"
        private const val KEY_SLEEP_END = "sleep_end"
        private const val KEY_NOTIF_ASKED = "notif_asked"
        private const val KEY_LAST_TRACK = "last_track"
        private const val KEY_LAST_POSITION = "last_position"
    }
}
