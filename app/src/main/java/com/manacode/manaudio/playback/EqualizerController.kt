package com.manacode.manaudio.playback

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import com.manacode.manaudio.data.AppSettings
import kotlin.math.roundToInt

class EqualizerController(private val sessionId: Int) {

    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var lastSettings: AppSettings? = null

    fun attach() {
        ensureEffects()
        lastSettings?.let { applyInternal(it) }
    }

    fun apply(settings: AppSettings) {
        lastSettings = settings
        ensureEffects()
        applyInternal(settings)
    }

    private fun ensureEffects() {
        if (sessionId <= 0) return
        if (equalizer == null) {
            equalizer = runCatching { Equalizer(0, sessionId) }.getOrNull()
        }
        if (bassBoost == null) {
            bassBoost = runCatching { BassBoost(0, sessionId) }.getOrNull()
        }
    }

    private fun applyInternal(settings: AppSettings) {
        val effect = equalizer ?: return
        runCatching {
            effect.enabled = settings.equalizerEnabled
            if (settings.equalizerEnabled) {
                val range = effect.bandLevelRange
                val maxLevel = range.getOrElse(1) { 1500 }.toFloat()
                val numBands = effect.numberOfBands.toInt()
                if (numBands > 0) {
                    for (band in 0 until numBands) {
                        val uiIndex = (band * 5 / numBands).coerceIn(0, 4)
                        val db = settings.equalizerBands.getOrElse(uiIndex) { 0f }
                        val level = (db / 12f * maxLevel).roundToInt()
                            .coerceIn(range.getOrElse(0) { -1500 }.toInt(), maxLevel.toInt())
                        effect.setBandLevel(band.toShort(), level.toShort())
                    }
                }
            }
        }

        val boost = bassBoost ?: return
        runCatching {
            boost.enabled = settings.bassBoost > 0
            if (settings.bassBoost > 0) {
                boost.setStrength(settings.bassBoost.coerceIn(0, 1000).toShort())
            }
        }
    }

    fun release() {
        runCatching { equalizer?.release() }
        runCatching { bassBoost?.release() }
        equalizer = null
        bassBoost = null
    }
}
