package com.vitrinevideo.engine

import com.vitrinevideo.engine.audio.GlobalMusicCatalog
import com.vitrinevideo.engine.audio.MusicAlternativeAttemptFailure
import com.vitrinevideo.engine.audio.MusicAlternativeExhaustedException
import com.vitrinevideo.engine.audio.MusicAlternativeSelector
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class MusicAlternativeSelectorTest {
    @Test
    fun pcmFailureAfterVerifiedMaterializationUsesTheNextVersionOfTheSameSong() {
        val first = version("0".repeat(64))
        val second = version("f".repeat(64))
        val attempted = mutableListOf<String>()

        val selected = MusicAlternativeSelector.select("pixabay:300338", listOf(second, first)) { candidate ->
            attempted += candidate.sha256
            if (candidate.sha256 == first.sha256) {
                throw MusicAlternativeAttemptFailure(
                    materializedAndShaVerified = true,
                    pcmDecoded = false,
                    cause = IllegalStateException("fixture PCM decoder failure")
                )
            }
            "decoded:${candidate.sha256}"
        }

        assertEquals(listOf(first.sha256, second.sha256), attempted)
        assertEquals(second.sha256, selected.version.sha256)
        assertEquals("decoded:${second.sha256}", selected.value)
        assertEquals(2, selected.attempts.size)
        assertTrue(selected.attempts.first().materializedAndShaVerified)
        assertFalse(selected.attempts.first().pcmDecoded)
        assertTrue(selected.attempts.last().pcmDecoded)
    }

    @Test
    fun allPcmAlternativesFailWithEvidenceAndNeverReturnASelectedFile() {
        val versions = listOf(version("1".repeat(64)), version("2".repeat(64)))
        val failure = assertThrows(MusicAlternativeExhaustedException::class.java) {
            MusicAlternativeSelector.select("stable-song", versions) {
                throw MusicAlternativeAttemptFailure(
                    materializedAndShaVerified = true,
                    pcmDecoded = false,
                    cause = IllegalStateException("unreadable PCM")
                )
            }
        }
        assertEquals("stable-song", failure.stableTrackId)
        assertEquals(2, failure.attempts.size)
        assertTrue(failure.attempts.all { it.materializedAndShaVerified && !it.pcmDecoded })
        assertTrue(failure.message!!.contains("unreadable PCM"))
    }

    private fun version(sha256: String) = GlobalMusicCatalog.Version(
        sourceTemplate = "fixture",
        sha256 = sha256,
        startSec = 0.0,
        originalStartSec = 0.0,
        durationSec = 30.0,
        playableDurationSec = 30.0,
        lufs = -16.0,
        truePeakDbtp = -2.0,
        targetLufs = -16.0,
        trackPeakLimitDbtp = -2.0,
        fadeInMs = 0,
        fadeOutMs = 0,
        source = JSONObject().put("kind", "vault")
    )
}
