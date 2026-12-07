package com.vitrinevideo.engine

import com.vitrinevideo.engine.pkg.TemplatePackageLoader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.security.MessageDigest

/** Guards the active independent Beauty T1 adaptation without changing either source package. */
class BeautyT1CommerceT2AdaptationTest {
    @get:Rule val tmp = TemporaryFolder()

    @Test
    fun beautyAdaptationLoadsT2VisualContractAndBeautyFiveFieldGuide() {
        val zip = TestAssetLocator.packageZip("BEAUTE-T1-ADAPTE-1.0.0.zip")
        val pkg = TemplatePackageLoader.importZip(zip, tmp.newFolder("beauty-t1-adapted"))

        assertEquals("BEAUTE-T1-ADAPTE", pkg.templateId)
        assertEquals("1.0.0", pkg.version)
        assertEquals(setOf("BEAUTE-T1-ADAPTE", "BEAUTE-COIFFEUR-T1", "BEAUTE-COIFFEUSE-T1", "BEAUTE-ESTHETICIENNE-T1"),
            pkg.compatibleCaptureTemplateIds)
        assertTrue(pkg.acceptsSessionTemplateId("BEAUTE-COIFFEUR-T1"))
        assertTrue(pkg.acceptsSessionTemplateId("BEAUTE-COIFFEUSE-T1"))
        assertTrue(pkg.acceptsSessionTemplateId("BEAUTE-ESTHETICIENNE-T1"))
        assertFalse(pkg.acceptsSessionTemplateId("BEAUTE-T1"))

        assertEquals(listOf("salon", "service", "ville", "contact", "prix"), pkg.formSpec.questions.map { it.key })
        assertEquals(setOf("salon", "service"), pkg.formSpec.requiredKeys())
        assertEquals(listOf("S1", "S2", "S3", "S4"), pkg.renderPlan.scenes.map { it.id })
        assertEquals(listOf(6_000_000L, 7_000_000L, 7_000_000L, 7_000_000L),
            pkg.renderPlan.scenes.map { it.minCaptureDurationUs })
        assertEquals(listOf(1.0, 0.875, 1.0, 7.0 / 9.0),
            pkg.renderPlan.scenes.map { it.shots.single().playbackSpeed })
        assertEquals(720, pkg.renderPlan.width)
        assertEquals(1280, pkg.renderPlan.height)
        assertEquals(30, pkg.renderPlan.fps)
        assertEquals(900, pkg.renderPlan.totalFrames)
        assertEquals(13, pkg.renderPlan.visualEffects.count { it.operation != "ombre_portee_texte" })
        assertEquals("beauty_t1_commerce_t2_cycle_v1", pkg.renderPlan.audioProfileId)
        assertFalse(pkg.renderPlan.includeCaptureAudio)
        assertTrue(pkg.renderPlan.unknownCapabilities.isEmpty())
        assertEquals(4, pkg.captureGuides.size)

        val overlay = pkg.renderPlan.textOverlay
        assertNotNull(overlay)
        assertTrue(overlay!!.windows.map { it.fieldKey }.containsAll(listOf("salon", "service", "ville", "contact", "prix")))
        assertTrue(overlay.windows.none { it.fieldKey.contains("produit") || it.fieldKey.contains("whatsapp") })

        val audio = pkg.audioProfile
        assertNotNull(audio)
        assertEquals("beauty_t1_commerce_t2_cycle_v1", audio!!.id)
        assertEquals("cycle_4_apres_succes", audio.rotationMode)
        assertEquals(listOf(1, 2, 3, 4), audio.approvedNumbers)
        assertEquals(listOf("162190", "303023", "260353", "300338"), audio.tracks.map { it.externalId })
        assertTrue(audio.voiceApproved)
        assertTrue(audio.mixApproved)
        for (track in audio.tracks) {
            val materialized = pkg.resolvePackageRelative(track.relativePath)
            assertTrue("missing decrypted private track ${track.number}", materialized.isFile)
            assertEquals(track.sha256, sha256(materialized.readBytes()))
        }
    }

    private fun sha256(bytes: ByteArray): String = MessageDigest.getInstance("SHA-256")
        .digest(bytes).joinToString("") { "%02x".format(it.toInt() and 0xff) }
}
