package com.vitrinevideo.engine

import com.vitrinevideo.engine.audio.SharedMusicCycleAlgorithm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class SharedMusicCycleTest {
    @Test fun `cycle order contains each stable song exactly once`() {
        val songs = (1..30).toList()
        val order = SharedMusicCycleAlgorithm.nextOrder(songs, previous = null) { it.reversed() }
        assertEquals(songs.toSet(), order.toSet())
        assertEquals(songs.size, order.size)
    }

    @Test fun `cycle boundary swaps away prior song where possible`() {
        val order = SharedMusicCycleAlgorithm.nextOrder(listOf(1, 2, 3), previous = 3) { listOf(3, 1, 2) }
        assertNotEquals(3, order.first())
        assertEquals(setOf(1, 2, 3), order.toSet())
    }

    @Test fun `single song is the unavoidable boundary repeat`() {
        assertEquals(listOf(7), SharedMusicCycleAlgorithm.nextOrder(listOf(7), previous = 7) { it })
    }

    @Test(expected = IllegalArgumentException::class)
    fun `duplicate stable song numbers rejected`() {
        SharedMusicCycleAlgorithm.nextOrder(listOf(1, 1), previous = null)
    }
}
