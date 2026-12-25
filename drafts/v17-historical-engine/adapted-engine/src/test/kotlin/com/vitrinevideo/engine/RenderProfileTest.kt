package com.vitrinevideo.engine

import com.vitrinevideo.engine.video.DeviceFacts
import com.vitrinevideo.engine.video.RenderProfile
import com.vitrinevideo.engine.video.RenderProfile.ESSENTIAL
import com.vitrinevideo.engine.video.RenderProfile.LIGHT
import com.vitrinevideo.engine.video.RenderProfile.NORMAL
import com.vitrinevideo.engine.video.RenderProfileMemory
import com.vitrinevideo.engine.video.RenderProfileRetry
import com.vitrinevideo.engine.video.RenderProfileSelector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class RenderProfileTest {
    private fun choose(ram: Long, short: Boolean = false, cores: Int = 8, encoder: Boolean? = true) =
        RenderProfileSelector.select(DeviceFacts(ram, short, cores, encoder), 2048)

    @Test
    fun goodPhoneKeepsTheNormalFile() {
        assertEquals(NORMAL, choose(3_700))
        assertEquals("a silent encoder is not a weak one", NORMAL, choose(3_700, encoder = null))
        assertEquals("unknown memory is not small memory", NORMAL, choose(0))
        assertEquals(720 to 1280, NORMAL.outputSize(720, 1280))
        assertEquals(4_000_000, minOf(4_000_000, NORMAL.maxVideoBitrateBps))
    }

    @Test
    fun smallPhoneGetsALighterFileInTheSameShape() {
        assertEquals(LIGHT, choose(1_900))
        assertEquals(LIGHT, choose(3_700, short = true))
        assertEquals(LIGHT, choose(2_800, cores = 4))
        assertEquals(LIGHT, choose(3_700, encoder = false))
        assertEquals(ESSENTIAL, choose(950))
        assertEquals(576 to 1024, LIGHT.outputSize(720, 1280))
        assertEquals(432 to 768, ESSENTIAL.outputSize(720, 1280))
        for (profile in RenderProfile.entries) {
            val (width, height) = profile.outputSize(720, 1280)
            assertEquals(width * 16, height * 9)
            assertEquals(0, width % 16 + height % 16)
        }
    }

    @Test
    fun technicalFailureStepsDownThenStops() {
        val tried = mutableListOf<RenderProfile>()
        val used = RenderProfileRetry.run(NORMAL, { true }, {}) { tried += it; if (it != ESSENTIAL) error("encoder"); it }
        assertEquals(ESSENTIAL, used)
        assertEquals(listOf(NORMAL, LIGHT, ESSENTIAL), tried)

        tried.clear()
        assertTrue(runCatching { RenderProfileRetry.run(LIGHT, { true }, {}) { tried += it; error("encoder") } }.isFailure)
        assertEquals(listOf(LIGHT, ESSENTIAL), tried)

        tried.clear()
        assertTrue(runCatching { RenderProfileRetry.run(NORMAL, { false }, {}) { tried += it; error("cancelled") } }.isFailure)
        assertEquals(listOf(NORMAL), tried)
    }

    @Test
    fun renderStoppedByAndroidStartsLighterNextTime() {
        val file = File.createTempFile("render-profile", ".properties").also { it.delete() }
        try {
            fun memory() = RenderProfileMemory(file)
            assertEquals(NORMAL, memory().begin(NORMAL))
            assertEquals("stopped once: lighter now", LIGHT, memory().begin(NORMAL))
            memory().end()
            assertEquals("a single stop is not a rule", NORMAL, memory().begin(NORMAL))
            assertEquals(LIGHT, memory().begin(NORMAL))
            memory().end()
            assertEquals("stopped twice: stays lighter", LIGHT, memory().begin(NORMAL))
            memory().end()
            file.delete()
            memory().begin(NORMAL); memory().begin(NORMAL); memory().end()
            memory().begin(NORMAL); memory().succeeded(NORMAL); memory().end()
            memory().begin(NORMAL); memory().begin(NORMAL); memory().end()
            assertEquals("a good phone closed by hand comes back to normal", NORMAL, memory().begin(NORMAL))
            assertEquals("never heavier than the phone allows", ESSENTIAL, memory().begin(ESSENTIAL))
        } finally {
            file.delete()
        }
    }
}
