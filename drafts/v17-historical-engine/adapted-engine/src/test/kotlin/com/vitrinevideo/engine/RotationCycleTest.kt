package com.vitrinevideo.engine

import com.vitrinevideo.engine.rotation.RotationCycle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RotationCycleTest {
    private val songs = (1..30).map { "titre-$it" }
    private val montages = (1..12).map { "montage-$it" }

    private fun play(list: List<String>, count: Int, start: RotationCycle = RotationCycle()): Pair<List<String>, RotationCycle> {
        var cycle = start
        val heard = (1..count).map { cycle.next(list).also { item -> cycle = cycle.afterVerifiedVideo(list, item) } }
        return heard to cycle
    }

    @Test
    fun bothListsPlayInOrderThenRestartAtOne() {
        val (videos, montageCycle) = play(montages, 25)
        assertEquals(montages + montages + montages.first(), videos)
        assertEquals(3, montageCycle.number)
        val (heard, songCycle) = play(songs, 61)
        assertEquals(songs + songs + songs.first(), heard)
        assertEquals(3, songCycle.number)
        assertEquals(listOf(songs.first()), songCycle.used)
    }

    @Test
    fun finishedListIsEmptiedAtOnce() {
        val (_, cycle) = play(montages, 12)
        assertEquals(RotationCycle(2), cycle)
        assertEquals(montages.first(), cycle.next(montages))
    }

    @Test
    fun unreadableSongIsPassedOverAndTheNextOneFollowsTheSongReallyUsed() {
        val (_, before) = play(songs, 4)
        val broken = RotationCycle.passedOver(songs, songs[4], songs[6])
        assertEquals(listOf(songs[4], songs[5]), broken)
        val after = before.afterVerifiedVideo(songs, songs[6], broken)
        assertEquals(songs[7], after.next(songs))
        assertEquals(broken, after.skipped)
        assertTrue(songs[4] !in after.used)
    }

    @Test
    fun unreadableLastSongClosesTheLapAndItsReplacementOpensTheNextOne() {
        val (_, before) = play(songs, 29)
        val broken = RotationCycle.passedOver(songs, songs[29], songs[1])
        assertEquals(listOf(songs[29], songs[0]), broken)
        val after = before.afterVerifiedVideo(songs, songs[1], broken)
        assertEquals(RotationCycle(2, used = listOf(songs[1]), skipped = listOf(songs[0])), after)
        assertEquals(songs[2], after.next(songs))
    }

    @Test
    fun aNewListNeverReplaysWhatWasAlreadyUsed() {
        val (_, before) = play(montages, 5)
        val changed = montages.drop(1) + "nouveau"
        assertEquals(montages[5], before.onNewList(changed).next(changed))
    }
}
