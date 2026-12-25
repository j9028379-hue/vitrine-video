package com.vitrinevideo.engine

import com.vitrinevideo.engine.audio.VoiceCleaner
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Random
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.sin
import kotlin.math.sqrt

/** Synthetic voice-like syllables in steady street noise. Real intelligibility still needs a real phone. */
class VoiceCleanerTest {
    private val rate = 48_000
    private val syllable = rate / 5
    private val period = rate * 2 / 5

    private fun voice(level: Double): DoubleArray {
        var phase = 0.0
        return DoubleArray(rate * 8) { i ->
            phase += 2 * PI * (130.0 + 30.0 * sin(2 * PI * i / (rate * 1.7))) / rate
            sample(level, i, phase)
        }
    }

    private fun sample(level: Double, i: Int, phase: Double): Double {
        val inPhrase = (i / rate) % 4 != 3
        val at = i % period
        if (!inPhrase || at >= syllable) return 0.0
        return level * sin(PI * at / syllable) * (1..22).sumOf { h -> sin(phase * h) / (1.0 + 0.35 * h) }
    }

    private fun noise(level: Double): DoubleArray {
        val random = Random(7)
        var low = 0.0
        return DoubleArray(rate * 8) { i ->
            low = 0.93 * low + 0.07 * random.nextGaussian()
            level * (low * 4.0 + 0.25 * random.nextGaussian() + 0.5 * sin(2 * PI * 45 * i / rate))
        }
    }

    private fun stereo(x: DoubleArray) = ShortArray(x.size * 2) { (x[it / 2] * 32767).toInt().coerceIn(-32768, 32767).toShort() }
    private fun rms(x: ShortArray, from: Int, count: Int): Double {
        var sum = 0.0
        for (i in from until from + count) sum += (x[i * 2] / 32768.0).let { it * it }
        return sqrt(sum / count)
    }
    private fun db(x: Double) = 20 * log10(x)

    @Test
    fun noisyTakeBecomesClearWithoutLosingASyllable() {
        val clean = voice(0.05)
        val dirt = noise(0.03)
        val mixed = stereo(DoubleArray(clean.size) { clean[it] + dirt[it] })
        val out = VoiceCleaner.cleanStereo(mixed, rate)
        assertEquals("La voix reste synchronisée", mixed.size, out.size)
        val pause = 3 * rate + rate / 4
        val length = rate / 2
        val before = db(rms(mixed, 0, 2 * rate) / rms(mixed, pause, length))
        val after = db(rms(out, 0, 2 * rate) / rms(out, pause, length))
        println("rapport voix/bruit: %.1f dB -> %.1f dB".format(before, after))
        assertTrue("Le bruit doit nettement baisser: $before -> $after", after - before >= 8.0)
        val reference = stereo(clean)
        val gains = (0 until 20).filter { (it * period / rate) % 4 != 3 && ((it * period + syllable) / rate) % 4 != 3 }.map { s ->
            db(rms(out, s * period, syllable) / rms(reference, s * period, syllable))
        }
        println("gain par syllabe: %.1f à %.1f dB".format(gains.min(), gains.max()))
        assertTrue("Aucune syllabe ne disparaît: $gains", gains.max() - gains.min() < 3.0)
        assertTrue(out.all { abs(it.toInt()) <= 32767 * 0.9 })
    }

    @Test
    fun quietAndLoudTakesReachTheSameLevel() {
        val levels = listOf(0.02, 0.05, 0.12).map { level ->
            db(rms(VoiceCleaner.cleanStereo(stereo(voice(level)), rate), 0, 2 * rate))
        }
        println("niveaux: $levels")
        assertTrue("$levels", levels.max() - levels.min() < 3.0)
    }

    @Test
    fun takeWithoutSpeechIsNeverRaised() {
        val source = stereo(noise(0.03))
        val out = VoiceCleaner.cleanStereo(source, rate)
        assertTrue(rms(out, rate, 6 * rate) < rms(source, rate, 6 * rate) * 0.5)
        assertTrue(VoiceCleaner.cleanStereo(ShortArray(rate * 2), rate).all { it.toInt() == 0 })
    }
}
