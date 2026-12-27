package com.vitrinevideo.engine

import com.vitrinevideo.engine.audio.SharedMusicCycleAlgorithm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class SharedMusicCycleTest {
    @Test fun `catalog order is stable sequential and uses every song exactly once`() {
        val songs = (1..30).toList()
        val order = SharedMusicCycleAlgorithm.nextOrder(songs, previous = null)
        assertEquals(songs, order)
        assertEquals(songs.size, order.toSet().size)
    }

    @Test fun `completed N cycle returns to 1 without repeating the boundary`() {
        val order = SharedMusicCycleAlgorithm.nextOrder((1..5).toList(), previous = 5)
        assertEquals(listOf(1, 2, 3, 4, 5), order)
        assertNotEquals(5, order.first())
    }

    @Test fun `migrated state ending at 1 rotates sequentially to avoid boundary repeat`() {
        val order = SharedMusicCycleAlgorithm.nextOrder(listOf(1, 2, 3, 4), previous = 1)
        assertEquals(listOf(2, 3, 4, 1), order)
        assertNotEquals(1, order.first())
        assertEquals(1, order.last())
    }

    @Test fun `single song is the unavoidable boundary repeat`() {
        assertEquals(listOf(1), SharedMusicCycleAlgorithm.nextOrder(listOf(1), previous = 1))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `duplicate stable song numbers rejected`() {
        SharedMusicCycleAlgorithm.nextOrder(listOf(1, 1), previous = null)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `noncanonical rotation numbers rejected`() {
        SharedMusicCycleAlgorithm.nextOrder(listOf(2, 1), previous = null)
    }
}
