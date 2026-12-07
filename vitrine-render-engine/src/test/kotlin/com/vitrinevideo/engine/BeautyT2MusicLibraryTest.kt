package com.vitrinevideo.engine

import com.vitrinevideo.engine.audio.CyclicRotationAlgorithm
import com.vitrinevideo.engine.security.InternalMusicLibrary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.security.MessageDigest

class BeautyT2MusicLibraryTest {
    @get:Rule val tmp = TemporaryFolder()

    @Test
    fun allFourIndependentT3SourceTracksDecryptAndRotateWithoutCrossTemplateState() {
        val musicRoot = TestAssetLocator.projectFile("vitrine-video-app/src/main/assets/music")
        val manifest = requireNotNull(InternalMusicLibrary.read(musicRoot, "BEAUTE-T2", "3.0.0"))
        assertEquals("beaute_T2_t3_afrobeat_v1_0_0", manifest.audioProfile)
        assertEquals("HMAC_SHA256_CTR_V1", manifest.cipher)
        assertEquals(listOf(1, 2, 3, 4), manifest.entries.map { it.number })
        assertEquals(
            listOf("f84455f2611bdd54c3907d1f13f90b1561f0bbff04b4d8279f51364b14579e21", "6ae8005d99dd67001b47a8137b1be4224d262b2e6bce8cc6b5f776c53e2251fc", "729e2c20058d005c432160297f8243b72026ed89cb26b85bc60f880b9bd8eedf", "7128e7da92c1bf9b94b9973a8c190994bec2c227d55860f81e0db19a77e7ee87"),
            manifest.entries.map { it.sha256 }
        )
        val materializedRoot = tmp.newFolder("t2-audio")
        val resources = InternalMusicLibrary.materialize(manifest, musicRoot, materializedRoot)
        assertEquals(listOf(1, 2, 3, 4), resources.keys.toList())
        assertEquals(listOf(0.0, 0.0, 0.0, 0.0), resources.values.map { it.startSec })
        for ((index, resource) in resources.values.withIndex()) {
            val file = File(materializedRoot, resource.relativePath)
            assertTrue("decrypted audio resource missing", file.isFile)
            assertEquals(resource.bytes, file.length())
            assertEquals(resource.sha256, sha256(file.readBytes()))
            assertEquals("ID3", file.readBytes().copyOfRange(0, 3).toString(Charsets.US_ASCII))
            assertTrue("unexpected source track", manifest.entries[index].sourceSha256 == resource.sha256)
        }

        var previous: Int? = null
        val rotation = (0..4).map { CyclicRotationAlgorithm.nextTrackNumber(previous, manifest.entries.map { it.number }).also { previous = it } }
        assertEquals(listOf(1, 2, 3, 4, 1), rotation)
    }

    private fun sha256(bytes: ByteArray): String = MessageDigest.getInstance("SHA-256")
        .digest(bytes).joinToString("") { "%02x".format(it.toInt() and 0xff) }
}
