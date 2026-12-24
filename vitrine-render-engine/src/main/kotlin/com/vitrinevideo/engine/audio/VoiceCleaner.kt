package com.vitrinevideo.engine.audio

import java.io.File
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tanh

/**
 * Makes one recorded take clear before it is mixed: rumble filter, noise reduction tuned to the
 * place where the take was filmed, then one common speech level for the four scenes.
 *
 * There is deliberately no gate: a bin is attenuated by at most [MAX_REDUCTION] and never muted,
 * so the start and the end of words stay. The sample count never changes, so neither does the
 * synchronisation with the picture. The merchant's own video file is not modified.
 */
internal object VoiceCleaner {
    private const val SIZE = 1024
    private const val HOP = SIZE / 2
    /** -16 dB. */
    private const val MAX_REDUCTION = 0.16
    private const val HIGH_PASS_START_HZ = 60.0
    private const val HIGH_PASS_END_HZ = 90.0
    private const val POWER_SMOOTHING = 0.7
    /** The quiet moments of a take, whatever the merchant says, are its background noise. */
    private const val NOISE_PERCENTILE = 0.15
    private const val NOISE_BIAS = 1.3
    private const val NOISE_WINDOW_SEC = 1.5
    private const val NOISE_STEP_SEC = 0.25
    private const val PRIOR_SMOOTHING = 0.96
    private const val SPEECH_TARGET_RMS = 0.1 // -20 dBFS
    private const val MIN_GAIN = 0.5 // -6 dB
    private const val MAX_GAIN = 8.0 // +18 dB
    private const val MIN_SPEECH_SEC = 0.3
    private const val LIMIT_KNEE = 0.7
    private const val LIMIT_PEAK = 0.89

    /** Interleaved little-endian 16-bit stereo, rewritten in place. */
    fun cleanStereoPcm16File(file: File, sampleRateHz: Int) {
        val bytes = file.readBytes()
        require(bytes.size % 4 == 0) { "PCM de capture invalide: ${file.name}" }
        val pcm = ShortArray(bytes.size / 2) {
            ((bytes[it * 2 + 1].toInt() shl 8) or (bytes[it * 2].toInt() and 0xff)).toShort()
        }
        val cleaned = cleanStereo(pcm, sampleRateHz)
        for (i in cleaned.indices) {
            bytes[i * 2] = cleaned[i].toInt().toByte()
            bytes[i * 2 + 1] = (cleaned[i].toInt() shr 8).toByte()
        }
        file.writeBytes(bytes)
    }

    fun cleanStereo(pcm: ShortArray, sampleRateHz: Int): ShortArray {
        require(pcm.size % 2 == 0 && sampleRateHz > 0)
        val samples = pcm.size / 2
        if (samples < SIZE) return pcm.copyOf()
        val left = FloatArray(samples)
        val right = FloatArray(samples)
        reduceNoise(pcm, samples, sampleRateHz, left, right)
        val gain = speechGain(left, right, sampleRateHz)
        return ShortArray(pcm.size) { i ->
            val x = (if (i % 2 == 0) left[i / 2] else right[i / 2]) * gain
            (limit(x) * 32767.0).toInt().coerceIn(-32768, 32767).toShort()
        }
    }

    /** Both channels share one transform (left = real, right = imaginary) and one gain curve. */
    private fun reduceNoise(pcm: ShortArray, samples: Int, rate: Int, left: FloatArray, right: FloatArray) {
        val window = DoubleArray(SIZE) { sqrt(0.5 - 0.5 * cos(2.0 * PI * it / SIZE)) }
        // One extra block on each side: the first and last syllables are fully reconstructed.
        val frames = (samples + HOP - 1) / HOP + 1
        val bins = HOP + 1
        val re = DoubleArray(SIZE)
        val im = DoubleArray(SIZE)
        fun transform(frame: Int) {
            val start = (frame - 1) * HOP
            for (i in 0 until SIZE) {
                val at = start + i
                val inside = at in 0 until samples
                re[i] = if (inside) pcm[at * 2] / 32768.0 * window[i] else 0.0
                im[i] = if (inside) pcm[at * 2 + 1] / 32768.0 * window[i] else 0.0
            }
            fft(re, im, inverse = false)
        }
        fun power(k: Int): Double {
            val m = (SIZE - k) % SIZE
            return 0.5 * (re[k] * re[k] + im[k] * im[k] + re[m] * re[m] + im[m] * im[m])
        }

        val smoothed = Array(frames) { FloatArray(bins) }
        for (f in 0 until frames) {
            transform(f)
            for (k in 0 until bins) {
                val previous = if (f == 0) power(k) else smoothed[f - 1][k].toDouble()
                smoothed[f][k] = (POWER_SMOOTHING * previous + (1.0 - POWER_SMOOTHING) * power(k)).toFloat()
            }
        }
        val step = max(1, (NOISE_STEP_SEC * rate / HOP).toInt())
        val half = max(1, (NOISE_WINDOW_SEC * rate / HOP).toInt())
        val noise = Array((frames - 1) / step + 1) { s ->
            // Near the edges the window keeps its full length; padded border blocks are ignored.
            val last = max(1, frames - 2)
            val from = min(max(1, s * step - half), max(1, last - 2 * half))
            val to = min(last, from + 2 * half)
            val column = FloatArray(to - from + 1)
            FloatArray(bins) { k ->
                for (f in from..to) column[f - from] = smoothed[f][k]
                column.sort()
                (column[(NOISE_PERCENTILE * (column.size - 1)).toInt()] * NOISE_BIAS).toFloat()
            }
        }
        val highPass = DoubleArray(bins) { k ->
            ((k.toDouble() * rate / SIZE - HIGH_PASS_START_HZ) / (HIGH_PASS_END_HZ - HIGH_PASS_START_HZ)).coerceIn(0.0, 1.0)
        }
        val priorPower = DoubleArray(bins)
        val gains = DoubleArray(bins)
        for (f in 0 until frames) {
            transform(f)
            val floorNoise = noise[f / step]
            for (k in 0 until bins) {
                val n = max(floorNoise[k].toDouble(), 1e-12)
                val p = power(k)
                val prior = PRIOR_SMOOTHING * priorPower[k] / n + (1.0 - PRIOR_SMOOTHING) * max(p / n - 1.0, 0.0)
                val instant = max(p / n - 1.0, 0.0)
                // A word that starts is let through at once instead of waiting for the average.
                val snr = if (instant > 6.0) max(prior, instant) else prior
                gains[k] = max(MAX_REDUCTION, snr / (1.0 + snr))
                priorPower[k] = gains[k] * gains[k] * p
            }
            for (k in 0 until bins) {
                val g = (gains[max(0, k - 1)] + 2.0 * gains[k] + gains[min(bins - 1, k + 1)]) * 0.25 * highPass[k]
                re[k] *= g
                im[k] *= g
                if (k in 1 until HOP) {
                    re[SIZE - k] *= g
                    im[SIZE - k] *= g
                }
            }
            fft(re, im, inverse = true)
            val start = (f - 1) * HOP
            for (i in 0 until SIZE) {
                val at = start + i
                if (at in 0 until samples) {
                    left[at] += (re[i] * window[i]).toFloat()
                    right[at] += (im[i] * window[i]).toFloat()
                }
            }
        }
    }

    /** Same loudness for a merchant far from or close to the phone; a take without speech is not raised. */
    private fun speechGain(left: FloatArray, right: FloatArray, rate: Int): Float {
        val block = rate / 50
        val levels = DoubleArray(left.size / block) { b ->
            var sum = 0.0
            for (i in b * block until (b + 1) * block) sum += (left[i] * left[i] + right[i] * right[i]).toDouble()
            sum / (2 * block)
        }
        if (levels.isEmpty()) return 1f
        val sorted = levels.sortedArray()
        val quiet = sorted[(NOISE_PERCENTILE * (sorted.size - 1)).toInt()]
        // Speech stands at least 9 dB above what remains of the background, and above -50 dBFS.
        val speech = levels.filter { it > max(quiet * 8.0, 1e-5) }
        if (speech.size * block < MIN_SPEECH_SEC * rate) return 1f
        return (SPEECH_TARGET_RMS / sqrt(speech.average())).coerceIn(MIN_GAIN, MAX_GAIN).toFloat()
    }

    private fun limit(x: Float): Double {
        val a = abs(x.toDouble())
        if (a <= LIMIT_KNEE) return x.toDouble()
        val room = LIMIT_PEAK - LIMIT_KNEE
        val shaped = LIMIT_KNEE + room * tanh((a - LIMIT_KNEE) / room)
        return if (x < 0f) -shaped else shaped
    }

    private val twiddleRe = DoubleArray(SIZE / 2) { cos(2.0 * PI * it / SIZE) }
    private val twiddleIm = DoubleArray(SIZE / 2) { -sin(2.0 * PI * it / SIZE) }

    private fun fft(re: DoubleArray, im: DoubleArray, inverse: Boolean) {
        var j = 0
        for (i in 1 until SIZE) {
            var bit = SIZE shr 1
            while (j and bit != 0) { j = j xor bit; bit = bit shr 1 }
            j = j or bit
            if (i < j) {
                val r = re[i]; re[i] = re[j]; re[j] = r
                val m = im[i]; im[i] = im[j]; im[j] = m
            }
        }
        var length = 2
        while (length <= SIZE) {
            val half = length / 2
            val stride = SIZE / length
            var start = 0
            while (start < SIZE) {
                for (k in 0 until half) {
                    val wr = twiddleRe[k * stride]
                    val wi = if (inverse) -twiddleIm[k * stride] else twiddleIm[k * stride]
                    val a = start + k
                    val b = a + half
                    val xr = re[b] * wr - im[b] * wi
                    val xi = re[b] * wi + im[b] * wr
                    re[b] = re[a] - xr
                    im[b] = im[a] - xi
                    re[a] += xr
                    im[a] += xi
                }
                start += length
            }
            length *= 2
        }
        if (inverse) for (i in 0 until SIZE) { re[i] /= SIZE.toDouble(); im[i] /= SIZE.toDouble() }
    }
}
