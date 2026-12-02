package com.manacode.manaudio.playback

import android.os.SystemClock
import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.exoplayer.audio.TeeAudioProcessor
import com.manacode.manaudio.data.CavaFrame
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * A CAVA-style FFT visualizer fed directly by the decoded PCM stream.
 * No microphone permission, no audio capture, no privacy indicator.
 */
class CavaTap(private val bus: CavaBus) : TeeAudioProcessor.AudioBufferSink {

    @Volatile
    private var playing = false

    private var sampleRate = 44_100
    private var channelCount = 2
    private var encoding = C.ENCODING_PCM_16BIT
    private var analysisJob: Job? = null

    private val lock = Any()
    private val ring = FloatArray(RING_SIZE)
    private var writeIndex = 0

    @Volatile
    private var lastSignalAt = 0L
    @Volatile
    private var hasEverHadSignal = false

    private val fft = Fft(FFT_SIZE)
    private val window = FloatArray(FFT_SIZE) { index ->
        (0.5 - 0.5 * cos(2.0 * PI * index / (FFT_SIZE - 1))).toFloat()
    }
    private val real = FloatArray(FFT_SIZE)
    private val imag = FloatArray(FFT_SIZE)
    private val samples = FloatArray(FFT_SIZE)
    private val values = FloatArray(BANDS)
    private val peaks = FloatArray(BANDS)
    private var bandEdges = buildBandEdges(sampleRate)

    fun processor(): AudioProcessor = TeeAudioProcessor(this)

    fun setPlaying(value: Boolean) {
        playing = value
    }

    fun start(scope: CoroutineScope) {
        if (analysisJob != null) return
        analysisJob = scope.launch(Dispatchers.Default) {
            while (isActive) {
                delay(FRAME_MS)
                analyze()
            }
        }
    }

    fun stop() {
        analysisJob?.cancel()
        analysisJob = null
        CavaBus.reset()
    }

    override fun flush(sampleRate: Int, channelCount: Int, encoding: Int) {
        this.sampleRate = sampleRate.coerceAtLeast(8_000)
        this.channelCount = channelCount.coerceAtLeast(1)
        this.encoding = encoding
        this.bandEdges = buildBandEdges(this.sampleRate)
        synchronized(lock) {
            ring.fill(0f)
            writeIndex = 0
        }
        hasEverHadSignal = false
        lastSignalAt = 0L
    }

    override fun handleBuffer(buffer: ByteBuffer) {
        if (buffer.remaining() <= 0) return
        val duplicate = buffer.duplicate().order(ByteOrder.LITTLE_ENDIAN)
        var signal = false

        synchronized(lock) {
            when (encoding) {
                C.ENCODING_PCM_16BIT -> {
                    val frames = duplicate.remaining() / (2 * channelCount)
                    repeat(frames) {
                        var sum = 0f
                        repeat(channelCount) {
                            if (duplicate.remaining() >= 2) {
                                sum += duplicate.short / 32768f
                            }
                        }
                        val value = sum / channelCount
                        if (abs(value) > 0.0015f) signal = true
                        ring[writeIndex] = value
                        writeIndex = (writeIndex + 1) % ring.size
                    }
                }
                C.ENCODING_PCM_FLOAT -> {
                    val floatBuffer = duplicate.asFloatBuffer()
                    val frames = floatBuffer.remaining() / channelCount
                    repeat(frames) {
                        var sum = 0f
                        repeat(channelCount) {
                            if (floatBuffer.hasRemaining()) sum += floatBuffer.get()
                        }
                        val value = sum / channelCount
                        if (abs(value) > 0.0015f) signal = true
                        ring[writeIndex] = value
                        writeIndex = (writeIndex + 1) % ring.size
                    }
                }
                C.ENCODING_PCM_8BIT -> {
                    val frames = duplicate.remaining() / channelCount
                    repeat(frames) {
                        var sum = 0f
                        repeat(channelCount) {
                            if (duplicate.hasRemaining()) {
                                sum += ((duplicate.get().toInt() and 0xFF) - 128) / 128f
                            }
                        }
                        val value = sum / channelCount
                        if (abs(value) > 0.0015f) signal = true
                        ring[writeIndex] = value
                        writeIndex = (writeIndex + 1) % ring.size
                    }
                }
            }
        }

        if (signal) {
            hasEverHadSignal = true
            lastSignalAt = SystemClock.elapsedRealtime()
        }
    }

    private fun analyze() {
        val active = playing
        val now = SystemClock.elapsedRealtime()
        val live = active && hasEverHadSignal && now - lastSignalAt < 1_800L

        if (!active || !live) {
            var energy = 0f
            for (i in values.indices) {
                values[i] = max(0f, values[i] - 0.055f)
                peaks[i] = max(values[i], peaks[i] - 0.035f)
                energy += values[i]
            }
            energy /= values.size
            CavaBus.publish(
                CavaFrame(
                    bars = values.toList(),
                    peaks = peaks.toList(),
                    energy = energy,
                    active = active,
                    live = false,
                )
            )
            return
        }

        synchronized(lock) {
            val start = (writeIndex - FFT_SIZE + ring.size) % ring.size
            for (i in 0 until FFT_SIZE) {
                samples[i] = ring[(start + i) % ring.size]
            }
        }

        for (i in 0 until FFT_SIZE) {
            real[i] = samples[i] * window[i]
            imag[i] = 0f
        }
        fft.transform(real, imag)

        var energy = 0f
        for (band in 0 until BANDS) {
            val startBin = bandEdges[band]
            val endBin = bandEdges[band + 1].coerceAtLeast(startBin + 1)
            var peakMagnitude = 0f
            for (bin in startBin until min(endBin, FFT_SIZE / 2)) {
                val re = real[bin]
                val im = imag[bin]
                val magnitude = sqrt(re * re + im * im)
                if (magnitude > peakMagnitude) peakMagnitude = magnitude
            }
            val normalized = ((20f * log10(peakMagnitude / (FFT_SIZE * 0.20f) + 1e-8f) + 52f) / 52f)
                .coerceIn(0f, 1f)
            val target = normalized.pow(1.15f)
            val current = values[band]
            values[band] = if (target > current) {
                current + (target - current) * 0.62f
            } else {
                max(target, current - 0.085f)
            }
            peaks[band] = max(values[band], peaks[band] - 0.022f)
            energy += values[band]
        }
        energy /= BANDS

        CavaBus.publish(
            CavaFrame(
                bars = values.toList(),
                peaks = peaks.toList(),
                energy = energy,
                active = true,
                live = true,
            )
        )
    }

    private fun buildBandEdges(rate: Int): IntArray {
        val low = 45.0
        val high = min(16_000.0, rate / 2.0 - 200.0).coerceAtLeast(low * 2)
        val edges = IntArray(BANDS + 1)
        for (i in 0..BANDS) {
            val freq = low * (high / low).pow(i.toDouble() / BANDS)
            edges[i] = ((freq * FFT_SIZE / rate).toInt()).coerceIn(1, FFT_SIZE / 2 - 1)
        }
        for (i in 1 until edges.size) {
            if (edges[i] <= edges[i - 1]) edges[i] = edges[i - 1] + 1
        }
        return edges
    }

    private class Fft(private val size: Int) {
        private val levels: Int
        private val cosTable: FloatArray
        private val sinTable: FloatArray
        private val reversed = IntArray(size)

        init {
            var n = size
            var l = 0
            while (n > 1) {
                n = n shr 1
                l++
            }
            levels = l
            cosTable = FloatArray(size / 2) { cos(2.0 * PI * it / size).toFloat() }
            sinTable = FloatArray(size / 2) { sin(2.0 * PI * it / size).toFloat() }
            for (i in 0 until size) {
                var value = i
                var result = 0
                repeat(levels) {
                    result = (result shl 1) or (value and 1)
                    value = value shr 1
                }
                reversed[i] = result
            }
        }

        fun transform(real: FloatArray, imag: FloatArray) {
            for (i in 0 until size) {
                val j = reversed[i]
                if (j > i) {
                    var temp = real[i]
                    real[i] = real[j]
                    real[j] = temp
                    temp = imag[i]
                    imag[i] = imag[j]
                    imag[j] = temp
                }
            }

            var step = 2
            while (step <= size) {
                val half = step / 2
                val tableStep = size / step
                var start = 0
                while (start < size) {
                    var tableIndex = 0
                    for (i in start until start + half) {
                        val cosValue = cosTable[tableIndex]
                        val sinValue = sinTable[tableIndex]
                        val other = i + half
                        val tReal = real[other] * cosValue + imag[other] * sinValue
                        val tImag = imag[other] * cosValue - real[other] * sinValue
                        real[other] = real[i] - tReal
                        imag[other] = imag[i] - tImag
                        real[i] += tReal
                        imag[i] += tImag
                        tableIndex += tableStep
                    }
                    start += step
                }
                step = step shl 1
            }
        }
    }

    companion object {
        private const val FFT_SIZE = 2048
        private const val BANDS = 36
        private const val RING_SIZE = 1 shl 14
        private const val FRAME_MS = 33L
    }
}
