package com.vitrinevideo.engine

import com.vitrinevideo.engine.audio.GlobalMusicCatalog
import com.vitrinevideo.engine.audio.MusicAlternativeAttempt
import com.vitrinevideo.engine.audio.MusicAlternativeExhaustedException
import com.vitrinevideo.engine.rotation.MusicSongFallback
import com.vitrinevideo.engine.rotation.MusicTrackSelection
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class MusicSongFallbackTest {
    private val pool = (1..30).map(::song)

    @Test
    fun readableReservedSongIsKept() {
        val result = MusicSongFallback.firstPlayable(pool, "song-7") { it.key }
        assertEquals("song-7", result.value)
        assertEquals(0, result.skippedAttempts.size)
    }

    @Test
    fun damagedSongsAreSkippedInOrderAndWrapAfterThirty() {
        val tried = mutableListOf<String>()
        val result = MusicSongFallback.firstPlayable(pool, "song-29") { song ->
            tried += song.key
            if (song.catalogueNumber >= 29) throw damaged(song)
            song.key
        }
        assertEquals(listOf("song-29", "song-30", "song-1"), tried)
        assertEquals("song-1", result.song.key)
        assertEquals(2, result.skippedAttempts.size)
    }

    @Test
    fun everySongIsTriedOnceBeforeGivingUp() {
        var tried = 0
        val failure = assertThrows(MusicAlternativeExhaustedException::class.java) {
            MusicSongFallback.firstPlayable(pool, "song-5") { song -> tried++; throw damaged(song) }
        }
        assertEquals(30, tried)
        assertEquals(30, failure.attempts.size)
    }

    @Test
    fun otherFailuresAreNotHidden() {
        var tried = 0
        assertThrows(IllegalStateException::class.java) {
            MusicSongFallback.firstPlayable(pool, "song-1") { tried++; throw IllegalStateException("bug") }
        }
        assertEquals(1, tried)
    }

    private fun damaged(song: MusicTrackSelection) = MusicAlternativeExhaustedException(
        song.key, listOf(MusicAlternativeAttempt(song.assetSha256, true, false, "damaged"))
    )

    private fun song(number: Int): MusicTrackSelection {
        val sha = number.toString().padStart(64, '0')
        val version = GlobalMusicCatalog.Version(
            "fixture", sha, 0.0, 0.0, 30.0, 30.0, null, null, null, null, 0, 0, JSONObject().put("kind", "vault")
        )
        val track = GlobalMusicCatalog.Track(number, "song-$number", "t", "a", "c", "https://l", listOf(version))
        return MusicTrackSelection(
            "song-$number", number, "t", "c", "https://l", sha, "fixture", track, version, number,
            listOf(version), "song-$number"
        )
    }
}
