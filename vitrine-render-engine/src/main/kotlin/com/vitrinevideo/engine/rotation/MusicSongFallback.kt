package com.vitrinevideo.engine.rotation

import com.vitrinevideo.engine.audio.MusicAlternativeAttempt
import com.vitrinevideo.engine.audio.MusicAlternativeExhaustedException

/** First playable song of a rotation pool, with the evidence of every unreadable song before it. */
data class MusicSongFallbackResult<T>(
    val song: MusicTrackSelection,
    val value: T,
    val skippedAttempts: List<MusicAlternativeAttempt>
)

/**
 * Keeps the render going when a song file is damaged: starts with the reserved song, then follows
 * the stable catalogue order and wraps around. Only an exhausted song moves on; any other failure
 * (cancellation, programming error) is rethrown untouched.
 */
object MusicSongFallback {
    fun <T> firstPlayable(
        pool: List<MusicTrackSelection>,
        reservedKey: String,
        attempt: (MusicTrackSelection) -> T
    ): MusicSongFallbackResult<T> {
        val start = pool.indexOfFirst { it.key == reservedKey }
        require(start >= 0) { "Piste réservée absente du pool musical" }
        val skipped = mutableListOf<MusicAlternativeAttempt>()
        var last: MusicAlternativeExhaustedException? = null
        for (offset in pool.indices) {
            if (Thread.currentThread().isInterrupted) throw InterruptedException("Rendu annulé")
            val song = pool[(start + offset) % pool.size]
            try {
                return MusicSongFallbackResult(song, attempt(song), skipped.toList())
            } catch (failure: MusicAlternativeExhaustedException) {
                skipped += failure.attempts
                last = failure
            }
        }
        throw MusicAlternativeExhaustedException(reservedKey, skipped.toList(), last)
    }
}
