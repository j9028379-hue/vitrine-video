package com.vitrinevideo.engine.audio

import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream

/** Writes a finite, stereo PCM16 silence source for Media3 audio-only composition sequences. */
internal object SilentPcmWav {
    fun write(file: File, durationUs: Long, sampleRateHz: Int, channels: Int = 2) {
        require(durationUs > 0) { "Audio silence duration must be positive" }
        require(sampleRateHz in 8_000..192_000) { "Unsupported PCM sample rate: $sampleRateHz" }
        require(channels == 2) { "Vitrine audio mix requires stereo PCM" }

        val frames = (durationUs * sampleRateHz + 500_000L) / 1_000_000L
        val dataBytesLong = frames * channels * 2L
        require(dataBytesLong <= Int.MAX_VALUE - 36L) { "PCM silence WAV exceeds RIFF size limit" }
        val dataBytes = dataBytesLong.toInt()
        file.parentFile?.mkdirs()
        try {
            BufferedOutputStream(FileOutputStream(file)).use { out ->
                fun le16(value: Int) {
                    out.write(value and 0xff)
                    out.write((value ushr 8) and 0xff)
                }
                fun le32(value: Int) {
                    out.write(value and 0xff)
                    out.write((value ushr 8) and 0xff)
                    out.write((value ushr 16) and 0xff)
                    out.write((value ushr 24) and 0xff)
                }
                out.write("RIFF".toByteArray(Charsets.US_ASCII))
                le32(dataBytes + 36)
                out.write("WAVEfmt ".toByteArray(Charsets.US_ASCII))
                le32(16)
                le16(1) // WAVE_FORMAT_PCM
                le16(channels)
                le32(sampleRateHz)
                le32(sampleRateHz * channels * 2)
                le16(channels * 2)
                le16(16)
                out.write("data".toByteArray(Charsets.US_ASCII))
                le32(dataBytes)
                val zeros = ByteArray(64 * 1024)
                var remaining = dataBytes
                while (remaining > 0) {
                    val count = minOf(remaining, zeros.size)
                    out.write(zeros, 0, count)
                    remaining -= count
                }
            }
        } catch (failure: Throwable) {
            file.delete()
            throw failure
        }
    }
}
