package com.vitrinevideo.app

import com.vitrinevideo.app.flow.CaptureSource
import com.vitrinevideo.app.flow.CapturedSceneTake
import com.vitrinevideo.app.flow.SessionLifecycleManager
import com.vitrinevideo.app.flow.TestSceneLot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

class TestSceneLotTest {
    private fun film(manager: SessionLifecycleManager) = (0..3).forEach { scene ->
        val file = File(manager.currentSessionCaptureDir(), "S${scene + 1}.mp4").apply { writeText("prise-$scene") }
        manager.onSceneRecordingCompleted(
            CapturedSceneTake(
                sceneIndex = scene, sceneId = "S${scene + 1}", filePath = file.path, durationUs = 11_000_000L,
                width = 720, height = 1280, rotation = 0, audioPresent = true, sha256 = "abc$scene",
                source = CaptureSource.CAMERAX_REAL, validatedByMerchant = false, recordedAtEpochMs = 1L
            )
        )
        manager.acceptScene(scene)
    }

    @Test
    fun keptScenesComeBackAfterAFinishedVideoAndARestart() {
        val dir = Files.createTempDirectory("vitrine-lot").toFile()
        val lot = TestSceneLot(dir)
        assertTrue("No scene is supplied by the application", lot.load().isEmpty())
        val manager = SessionLifecycleManager(dir).apply { initialize(); selectTemplate("COMMERCE-T1") }
        film(manager)
        lot.save(manager.progression.allValidatedTakes())
        manager.onRenderSucceededAndVerified(File(dir, "final.mp4").apply { writeText("video") }, "private")

        // Same template again, straight from the result.
        val second = manager.creationId
        assertTrue(manager.installTestLot(lot.load()))
        assertEquals(second, manager.creationId)

        manager.quitTemplate(keepResponses = false)
        assertTrue(manager.getConsumedCaptureHashes().contains("abc0"))
        assertTrue(manager.selectTemplate("COMMERCE-T3"))
        assertTrue(manager.installTestLot(lot.load()))
        assertTrue(manager.progression.isAllScenesValidated())
        assertFalse(manager.getConsumedCaptureHashes().contains("abc0"))
        val inside = manager.currentSessionCaptureDir().canonicalPath
        assertTrue(manager.progression.allValidatedTakes().all { File(it.filePath).canonicalPath.startsWith(inside) })

        val reopened = SessionLifecycleManager(dir).apply { initialize() }
        assertEquals(4, reopened.progression.allValidatedTakes().size)
        assertEquals(4, TestSceneLot(dir).load().size)
    }

    @Test
    fun anIncompleteLotIsRefusedAndTheOldOneStays() {
        val dir = Files.createTempDirectory("vitrine-lot").toFile()
        val manager = SessionLifecycleManager(dir).apply { initialize() }
        film(manager)
        val lot = TestSceneLot(dir)
        lot.save(manager.progression.allValidatedTakes())
        assertTrue(runCatching { lot.save(manager.progression.allValidatedTakes().take(3)) }.isFailure)
        assertEquals(4, lot.load().size)
        assertFalse(manager.installTestLot(lot.load().take(2)))
    }
}
