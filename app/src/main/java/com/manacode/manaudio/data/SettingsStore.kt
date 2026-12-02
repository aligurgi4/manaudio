package com.manacode.manaudio.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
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
        val darkMode = prefs.getBoolean(KEY_DARK_MODE, true)
        val accentKey = prefs.getString(KEY_ACCENT, "mono")?.takeIf { it in ACCENT_KEYS } ?: "mono"
        val cavaStyle = CavaStyle.fromKey(prefs.getString(KEY_CAVA_STYLE, null))
        val reduceMotion = prefs.getBoolean(KEY_REDUCE_MOTION, false)
        val savedProfiles = readProfiles()
        val profiles = if (savedProfiles.isEmpty()) {
            listOf(PersonalizationProfile(
                darkMode = darkMode,
                accentKey = accentKey,
                cavaStyle = cavaStyle,
                showMiniCava = prefs.getBoolean(KEY_MINI_CAVA, true),
                reduceMotion = reduceMotion,
            ))
        } else savedProfiles
        val activeProfileId = prefs.getString(KEY_ACTIVE_PROFILE, "default")
            ?.takeIf { id -> profiles.any { it.id == id } } ?: profiles.first().id
        val bands = prefs.getString(KEY_EQ_BANDS, null)
            ?.split(',')
            ?.mapNotNull { it.toFloatOrNull() }
            ?.takeIf { it.size == 5 }
            ?: listOf(0f, 0f, 0f, 0f, 0f)

        return AppSettings(
            darkMode = darkMode,
            accentKey = accentKey,
            activeProfileId = activeProfileId,
            profiles = profiles,
            language = prefs.getString(KEY_LANGUAGE, "en")?.takeIf { it == "fa" } ?: "en",
            cavaStyle = cavaStyle,
            showMiniCava = prefs.getBoolean(KEY_MINI_CAVA, true),
            reduceMotion = reduceMotion,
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
        val previous = _settings.value
        var updated = transform(previous)
        if (updated.activeProfileId == previous.activeProfileId && (
                updated.darkMode != previous.darkMode || updated.accentKey != previous.accentKey ||
                    updated.cavaStyle != previous.cavaStyle || updated.showMiniCava != previous.showMiniCava ||
                    updated.reduceMotion != previous.reduceMotion
            )
        ) {
            updated = updated.copy(profiles = updated.profiles.map { profile ->
                if (profile.id == updated.activeProfileId) profile.copy(
                    darkMode = updated.darkMode,
                    accentKey = updated.accentKey,
                    cavaStyle = updated.cavaStyle,
                    showMiniCava = updated.showMiniCava,
                    reduceMotion = updated.reduceMotion,
                ) else profile
            })
        }
        _settings.value = updated
        prefs.edit()
            .putBoolean(KEY_DARK_MODE, updated.darkMode)
            .putString(KEY_ACCENT, updated.accentKey)
            .putString(KEY_ACTIVE_PROFILE, updated.activeProfileId)
            .putString(KEY_PROFILES, encodeProfiles(updated.profiles))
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
    fun setAccent(key: String) = update { it.copy(accentKey = key.takeIf { it in ACCENT_KEYS } ?: "mono") }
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

    fun createProfile(name: String) = update { current ->
        val profile = PersonalizationProfile(
            id = java.util.UUID.randomUUID().toString(),
            name = name.trim().take(28).ifBlank { "Profile ${current.profiles.size + 1}" },
            darkMode = current.darkMode,
            accentKey = current.accentKey,
            cavaStyle = current.cavaStyle,
            showMiniCava = current.showMiniCava,
            reduceMotion = current.reduceMotion,
        )
        current.copy(activeProfileId = profile.id, profiles = current.profiles + profile)
    }

    fun renameActiveProfile(name: String) = update { current ->
        val safeName = name.trim().take(28)
        if (safeName.isBlank()) current else current.copy(profiles = current.profiles.map {
            if (it.id == current.activeProfileId) it.copy(name = safeName) else it
        })
    }

    fun activateProfile(id: String) = update { current ->
        val profile = current.profiles.firstOrNull { it.id == id } ?: return@update current
        current.copy(
            activeProfileId = profile.id,
            darkMode = profile.darkMode,
            accentKey = profile.accentKey,
            cavaStyle = profile.cavaStyle,
            showMiniCava = profile.showMiniCava,
            reduceMotion = profile.reduceMotion,
        )
    }

    fun restoreDefaultProfile() = update { current ->
        val defaults = PersonalizationProfile()
        val profiles = current.profiles.map { if (it.id == "default") defaults else it }
            .ifEmpty { listOf(defaults) }
            .let { items -> if (items.any { it.id == "default" }) items else listOf(defaults) + items }
        current.copy(
            activeProfileId = "default",
            darkMode = defaults.darkMode,
            accentKey = defaults.accentKey,
            cavaStyle = defaults.cavaStyle,
            showMiniCava = defaults.showMiniCava,
            reduceMotion = defaults.reduceMotion,
            profiles = profiles,
        )
    }

    fun saveLastSession(trackId: Long, position: Long) {
        prefs.edit()
            .putLong(KEY_LAST_TRACK, trackId)
            .putLong(KEY_LAST_POSITION, position.coerceAtLeast(0L))
            .apply()
    }

    fun lastTrackId(): Long = prefs.getLong(KEY_LAST_TRACK, -1L)
    fun lastPosition(): Long = prefs.getLong(KEY_LAST_POSITION, 0L)

    private fun readProfiles(): List<PersonalizationProfile> = runCatching {
        val array = JSONArray(prefs.getString(KEY_PROFILES, "[]"))
        (0 until array.length()).mapNotNull { index ->
            val item = array.optJSONObject(index) ?: return@mapNotNull null
            val id = item.optString("id").takeIf(String::isNotBlank) ?: return@mapNotNull null
            PersonalizationProfile(
                id = id,
                name = item.optString("name", "Profile").take(28),
                darkMode = item.optBoolean("darkMode", true),
                accentKey = item.optString("accentKey", "mono").takeIf { it in ACCENT_KEYS } ?: "mono",
                cavaStyle = CavaStyle.fromKey(item.optString("cavaStyle")),
                showMiniCava = item.optBoolean("showMiniCava", true),
                reduceMotion = item.optBoolean("reduceMotion", false),
            )
        }
    }.getOrDefault(emptyList())

    private fun encodeProfiles(profiles: List<PersonalizationProfile>): String = JSONArray().apply {
        profiles.forEach { profile -> put(JSONObject().apply {
            put("id", profile.id)
            put("name", profile.name)
            put("darkMode", profile.darkMode)
            put("accentKey", profile.accentKey)
            put("cavaStyle", profile.cavaStyle.key)
            put("showMiniCava", profile.showMiniCava)
            put("reduceMotion", profile.reduceMotion)
        }) }
    }.toString()

    companion object {
        private const val KEY_DARK_MODE = "dark_mode"
        private const val KEY_ACCENT = "personalization_accent"
        private const val KEY_ACTIVE_PROFILE = "personalization_active_profile"
        private const val KEY_PROFILES = "personalization_profiles"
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
        private val ACCENT_KEYS = setOf("mono", "amber", "blue", "violet", "teal")
    }
}
