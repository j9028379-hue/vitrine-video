package com.vitrinevideo.engine

import com.vitrinevideo.engine.api.RenderTimingLog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/**
 * Phase 0 Motion Design : le journal de durées local est purement technique
 * (noms d'étapes + durées), déterministe sous horloge injectée, et ne stocke
 * jamais de message d'exception (donnée potentiellement commerciale).
 */
class RenderTimingLogTest {

    @Test
    fun measureRecordsStageDurationAndReturnsResult() {
        var now = 1_000L
        val log = RenderTimingLog { now }
        val result = log.measure("stage") {
            now = 1_450L
            42
        }
        assertEquals(42, result)
        assertEquals(450L, log.snapshot().stages["stage"])
        assertNull(log.snapshot().errorStage)
        assertNull(log.snapshot().errorClass)
    }

    @Test
    fun measureRethrowsAndRecordsOnlyExceptionClassName() {
        val log = RenderTimingLog { 500L }
        try {
            log.measure("boom_stage") { throw IllegalStateException("message sensible") }
            fail("l'exception doit être relancée")
        } catch (e: IllegalStateException) {
            assertEquals("message sensible", e.message)
        }
        val snapshot = log.snapshot()
        assertEquals("boom_stage", snapshot.errorStage)
        assertEquals("IllegalStateException", snapshot.errorClass)
        assertEquals(0L, snapshot.stages["boom_stage"])
        // Aucun message d'exception n'est conservé dans le snapshot.
        assertTrue(snapshot.toString().contains("IllegalStateException"))
        assertTrue(!snapshot.toString().contains("message sensible"))
    }

    @Test
    fun marksAndDurationBetween() {
        var now = 100L
        val log = RenderTimingLog { now }
        log.mark("a")
        now = 260L
        log.mark("b")
        assertEquals(160L, log.snapshot().durationBetween("a", "b"))
        assertNull(log.snapshot().durationBetween("a", "absent"))
        assertNull(log.snapshot().durationBetween("absent", "b"))
    }

    @Test
    fun snapshotIsDefensiveCopy() {
        var now = 0L
        val log = RenderTimingLog { now }
        log.measure("s") { now = 10L }
        val first = log.snapshot()
        log.measure("s") { now = 70L }
        // Le premier snapshot n'est pas affecté par les mesures suivantes.
        assertEquals(10L, first.stages["s"])
        assertEquals(60L, log.snapshot().stages["s"])
    }

    @Test
    fun defaultMonotonicClockRecordsNonNegativeDurations() {
        val log = RenderTimingLog()
        log.mark("start")
        var sink = 0
        repeat(1_000) { sink += it }
        log.mark("end")
        val duration = log.snapshot().durationBetween("start", "end")
        assertTrue(duration != null && duration >= 0L)
        assertTrue(sink >= 0)
    }

    @Test
    fun measureOverwritesSameStageWithLatestDuration() {
        var now = 0L
        val log = RenderTimingLog { now }
        log.measure("stage") { now = 30L }
        log.measure("stage") { now = 100L }
        assertEquals(70L, log.snapshot().stages["stage"])
    }
}
