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

/** Founder rules V4.3: one kept draft per template, exact resume on every screen, no silent erasure. */
class TemplateDraftAndFullRestoreTest {
    private fun folder(): File = Files.createTempDirectory("vitrine-drafts").toFile()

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
    fun changingTemplateKeepsEveryDraftWithItsScenesAcrossRestarts() {
        val dir = folder()
        val manager = SessionLifecycleManager(dir).apply { initialize() }
        manager.selectTemplate("COMMERCE-T1")
        manager.updateResponses(mapOf("nom" to "Chez Awa"))
        val validated = film(manager, 0, "t1"); manager.acceptScene(0)
        val pending = film(manager, 1, "t1")
        val firstId = manager.creationId

        manager.selectTemplate("RESTAURATION-T2")
        assertTrue(manager.responses.isEmpty())
        assertTrue(manager.progression.allValidatedTakes().isEmpty())
        manager.updateResponses(mapOf("nom" to "Maquis Kandi"))

        // Full process death with two drafts: the startup sweep must not touch the parked one.
        val reopened = reopen(dir)
        assertEquals("RESTAURATION-T2", reopened.templateId)
        assertEquals("Maquis Kandi", reopened.responses["nom"])
        assertTrue(validated.isFile && pending.isFile)

        reopened.markUiRestoreComplete()
        reopened.selectTemplate("COMMERCE-T1")
        assertEquals(firstId, reopened.creationId)
        assertEquals("Chez Awa", reopened.responses["nom"])
        assertTrue(reopened.progression.hasValidatedScene(0))
        assertFalse(reopened.progression.hasValidatedScene(1))
        assertEquals(pending.path, reopened.progression.getReviewableTake(1)?.filePath)

        reopened.selectTemplate("RESTAURATION-T2")
        assertEquals("Maquis Kandi", reopened.responses["nom"])
    }

    @Test
    fun startOverErasesOnlyTheCurrentTemplate() {
        val dir = folder()
        val manager = SessionLifecycleManager(dir).apply { initialize() }
        manager.selectTemplate("COMMERCE-T1")
        manager.updateResponses(mapOf("nom" to "Chez Awa"))
        val kept = film(manager, 0, "kept"); manager.acceptScene(0)
        manager.selectTemplate("COMMERCE-T2")
        manager.updateResponses(mapOf("nom" to "Autre"))
        val erased = film(manager, 0, "erased"); manager.acceptScene(0)

        manager.startNewBlankSession()

        assertFalse(erased.exists())
        assertTrue(manager.responses.isEmpty())
        assertTrue(kept.isFile)
        manager.selectTemplate("COMMERCE-T1")
        assertEquals("Chez Awa", manager.responses["nom"])
        manager.selectTemplate("COMMERCE-T2")
        assertTrue(manager.responses.isEmpty())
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
    fun unreadableDraftIsKeptAsideAndNoSceneFolderIsDeleted() {
        val dir = folder()
        val manager = SessionLifecycleManager(dir).apply { initialize() }
        manager.selectTemplate("COMMERCE-T1")
        manager.updateResponses(mapOf("nom" to "Chez Awa"))
        val take = film(manager, 0, "x"); manager.acceptScene(0)
        manager.selectTemplate("COMMERCE-T2")
        File(manager.draftsDir, "COMMERCE-T1.json").writeText("{broken")

        val reopened = reopen(dir)
        assertTrue(take.isFile)
        reopened.selectTemplate("COMMERCE-T1")
        assertTrue(reopened.responses.isEmpty())
        assertTrue(File(reopened.draftsDir, "COMMERCE-T1.json.unreadable").isFile)
        reopen(dir)
        assertTrue(take.isFile)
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
