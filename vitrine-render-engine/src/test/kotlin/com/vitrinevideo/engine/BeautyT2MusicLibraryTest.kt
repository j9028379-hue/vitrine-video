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
    fun allFourPinnedT2AacBedsDecryptAndRotateWithoutT1Tracks() {
        val musicRoot = TestAssetLocator.projectFile("vitrine-video-app/src/main/assets/music")
        val manifest = requireNotNull(InternalMusicLibrary.read(musicRoot, "BEAUTE-T2", "2.0.4-rc.1"))
        assertEquals("coiffure-en-etapes", manifest.audioProfile)
        assertEquals("HMAC_SHA256_CTR_V1", manifest.cipher)
        assertEquals(listOf(1, 2, 3, 4), manifest.entries.map { it.number })
        assertEquals(
            listOf("e6c9f21e2d9dd3b66156197eb491f6a3767e7597f0f49abc38e3662827865c0e", "6a05fe7670a0f8c32c3aa07e6ea00a13198a1bdeffbfbdbbfc8925a3d6b09fe9", "592680399f40d785ea70649838612ea4343b6cd24c1dc14ed2051d943a9a7f25", "92b80ae9456c2d7793abbdf383e584166c9ebaf207c8830fc45c752e617bcdac"),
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
            assertEquals("ftyp", file.readBytes().copyOfRange(4, 8).toString(Charsets.US_ASCII))
            assertTrue("unexpected source track", manifest.entries[index].sourceSha256 == resource.sha256)
        }

        var previous: Int? = null
        val rotation = (0..4).map { CyclicRotationAlgorithm.nextTrackNumber(previous, manifest.entries.map { it.number }).also { previous = it } }
        assertEquals(listOf(1, 2, 3, 4, 1), rotation)
    }

    private fun sha256(bytes: ByteArray): String = MessageDigest.getInstance("SHA-256")
        .digest(bytes).joinToString("") { "%02x".format(it.toInt() and 0xff) }
}
