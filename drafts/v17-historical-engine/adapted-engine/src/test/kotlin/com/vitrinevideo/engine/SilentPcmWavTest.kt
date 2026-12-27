package com.vitrinevideo.engine

import com.vitrinevideo.engine.audio.SilentPcmWav
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

class SilentPcmWavTest {
    @Test
    fun writesExactStereoPcm16AudioDurationForMedia3Sequence() {
        val file = File.createTempFile("vitrine-silence", ".wav")
        try {
            SilentPcmWav.write(file, durationUs = 30_000_000L, sampleRateHz = 48_000, channels = 2)
            val bytes = file.readBytes()
            assertEquals("RIFF", String(bytes, 0, 4, Charsets.US_ASCII))
            assertEquals("WAVE", String(bytes, 8, 4, Charsets.US_ASCII))
            assertEquals("fmt ", String(bytes, 12, 4, Charsets.US_ASCII))
            assertEquals("data", String(bytes, 36, 4, Charsets.US_ASCII))
            val header = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
            assertEquals(1, header.getShort(20).toInt()) // PCM
            assertEquals(2, header.getShort(22).toInt()) // stereo
            assertEquals(48_000, header.getInt(24))
            assertEquals(192_000, header.getInt(28))
            assertEquals(4, header.getShort(32).toInt()) // block align
            assertEquals(16, header.getShort(34).toInt())
            assertEquals(5_760_000, header.getInt(40))
            assertEquals(5_760_044, bytes.size)
            assertTrue(bytes.copyOfRange(44, bytes.size).all { it == 0.toByte() })
        } finally {
            file.delete()
        }
    }
}
