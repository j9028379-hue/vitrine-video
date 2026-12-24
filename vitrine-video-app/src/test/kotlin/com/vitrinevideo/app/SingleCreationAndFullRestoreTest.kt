package com.vitrinevideo.app

import com.vitrinevideo.app.flow.CaptureSource
import com.vitrinevideo.app.flow.CapturedSceneTake
import com.vitrinevideo.app.flow.LocalTestEntitlementStore
import com.vitrinevideo.app.flow.NativeSurface
import com.vitrinevideo.app.flow.SessionLifecycleManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

/** Founder rules V4.4: one linear creation, no per-template storage, exact resume on every screen. */
class SingleCreationAndFullRestoreTest {
    private fun folder(): File = Files.createTempDirectory("vitrine-session").toFile()

    private fun reopen(dir: File) = SessionLifecycleManager(dir).also { assertTrue(it.initialize()) }

    private fun film(manager: SessionLifecycleManager, scene: Int, tag: String): File {
        val file = File(manager.currentSessionCaptureDir(), "S${scene + 1}_$tag.mp4").apply { writeText("$tag-$scene") }
        manager.onSceneRecordingCompleted(
            CapturedSceneTake(
                sceneIndex = scene, sceneId = "S${scene + 1}", filePath = file.path, durationUs = 9_000_000L,
                width = 1080, height = 1920, rotation = 0, audioPresent = true, sha256 = "$tag-$scene",
                source = CaptureSource.CAMERAX_REAL, validatedByMerchant = false, recordedAtEpochMs = 1L
            )
        )
        return file
    }

    @Test
    fun everyScreenIsRestoredEvenBeforeAnyAnswer() {
        for (screen in SessionLifecycleManager.RESTORABLE_UI_SCREENS) {
            val dir = folder()
            SessionLifecycleManager(dir).apply { initialize(); recordUiScreen(screen) }
            assertEquals(screen, reopen(dir).lastUiScreenId)
        }
    }

    @Test
    fun anotherTemplateContinuesTheSingleCreationWithoutPerTemplateStorage() {
        val dir = folder()
        val manager = SessionLifecycleManager(dir).apply { initialize() }
        manager.selectTemplate("COMMERCE-T1")
        manager.updateResponses(mapOf("nom" to "Chez Awa"))
        val firstId = manager.creationId
        manager.selectTemplate("COMMERCE-T1")
        assertEquals(firstId, manager.creationId)

        manager.selectTemplate("RESTAURATION-T2")
        assertTrue(firstId != manager.creationId)
        assertEquals("Chez Awa", manager.responses["nom"])
        val reopened = reopen(dir)
        assertEquals("RESTAURATION-T2", reopened.templateId)
        assertEquals("Chez Awa", reopened.responses["nom"])
        assertEquals(listOf("active_session.json"), reopened.checkpointsDir.list().orEmpty().toList())
    }

    @Test
    fun scenesOfAFinishedVideoNeverEnterAnotherTemplate() {
        val dir = folder()
        val manager = SessionLifecycleManager(dir).apply { initialize() }
        manager.selectTemplate("COMMERCE-T1")
        val takes = (0..3).map { film(manager, it, "done").also { _ -> manager.acceptScene(it) } }
        val video = File(dir, "Film.mp4").apply { writeText("final") }
        manager.onRenderSucceededAndVerified(video, "private:film")
        assertTrue(takes.all { it.isFile })

        manager.selectTemplate("COMMERCE-T2")
        assertTrue(manager.progression.allValidatedTakes().isEmpty())
        assertTrue(takes.none { it.exists() })
        assertTrue(video.isFile)
    }

    @Test
    fun startOverErasesEverythingDoneSoFar() {
        val dir = folder()
        val manager = SessionLifecycleManager(dir).apply { initialize() }
        manager.selectTemplate("COMMERCE-T1")
        manager.updateResponses(mapOf("nom" to "Chez Awa"))
        manager.selectTemplate("COMMERCE-T2")
        val take = film(manager, 0, "erased"); manager.acceptScene(0)

        manager.startNewBlankSession()

        assertFalse(take.exists())
        assertTrue(manager.responses.isEmpty())
        assertFalse(manager.activeCheckpointFile.exists())
        manager.selectTemplate("COMMERCE-T1")
        assertTrue(manager.responses.isEmpty())
        assertTrue(manager.progression.allValidatedTakes().isEmpty())
    }

    @Test
    fun cameraAndUnvalidatedTakeSurviveAFullProcessDeath() {
        val dir = folder()
        val manager = SessionLifecycleManager(dir).apply { initialize() }
        manager.selectTemplate("COMMERCE-T1")
        manager.updateResponses(mapOf("nom" to "Chez Awa"))
        film(manager, 0, "a"); manager.acceptScene(0)
        manager.recordUiScene(1)
        manager.recordNativeSurface(NativeSurface.CAMERA)
        reopen(dir).let {
            assertEquals(NativeSurface.CAMERA, it.lastNativeSurface)
            assertEquals(1, it.lastSceneIndex)
        }

        val take = film(manager, 1, "a")
        manager.recordNativeSurface(NativeSurface.REVIEW)
        val review = reopen(dir)
        assertEquals(NativeSurface.REVIEW, review.lastNativeSurface)
        assertEquals(take.path, review.progression.getReviewableTake(1)?.filePath)
        assertFalse("A take is validated only by the merchant", review.progression.hasValidatedScene(1))

        // "Refaire" replaces this scene only.
        review.markUiRestoreComplete()
        review.retakeScene(1)
        assertFalse(take.exists())
        assertTrue(review.progression.hasValidatedScene(0))
        assertNull(reopen(dir).progression.getReviewableTake(1))
    }

    @Test
    fun interruptedRenderIsRememberedWithItsFourScenes() {
        val dir = folder()
        val manager = SessionLifecycleManager(dir).apply { initialize() }
        manager.selectTemplate("COMMERCE-T1")
        for (scene in 0..3) { film(manager, scene, "r"); manager.acceptScene(scene) }
        manager.recordNativeSurface(NativeSurface.RENDERING)
        val reopened = reopen(dir)
        assertEquals(NativeSurface.RENDERING, reopened.lastNativeSurface)
        assertEquals(4, reopened.progression.allValidatedTakes().size)
    }

    @Test
    fun testPointEndsTheSimulatedPassAndNothingElse() {
        val store = LocalTestEntitlementStore(File(folder(), "e.properties"), { 1_000_000L })
        assertNull("Free videos never open the ended-Pass screen", store.expirePass().expiredPass)
        store.activatePass("express")
        val ended = store.expirePass()
        assertNull(ended.pass)
        assertEquals("express", ended.expiredPass)
        assertEquals(3, ended.creditsRemaining)
        assertNull(store.activatePass("pro").expiredPass)
    }
}
