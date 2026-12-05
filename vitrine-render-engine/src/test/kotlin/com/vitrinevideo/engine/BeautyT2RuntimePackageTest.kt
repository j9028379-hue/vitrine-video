package com.vitrinevideo.engine

import com.vitrinevideo.engine.capture.SceneCaptureDescriptor
import com.vitrinevideo.engine.capture.SceneRecordingStatus
import com.vitrinevideo.engine.form.TemplateFormValidationException
import com.vitrinevideo.engine.form.TemplateJobAssembler
import com.vitrinevideo.engine.pkg.TemplatePackageLoader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.security.MessageDigest

class BeautyT2RuntimePackageTest {
    @get:Rule val tmp = TemporaryFolder()

    private fun load() = TemplatePackageLoader.importZip(
        zipFile = TestAssetLocator.projectFile("vitrine-video-app/src/main/assets/packages/BEAUTE-T2-2.0.4-rc.1.zip"),
        storageRoot = tmp.newFolder("package-cache"),
        musicLibraryRoot = TestAssetLocator.projectFile("vitrine-video-app/src/main/assets/music")
    )

    @Test
    fun loaderVerifiesRuntimePackageOfficialPlanCaptureContractAndMusic() {
        val pkg = load()
        assertEquals("BEAUTE-T2", pkg.templateId)
        assertEquals("2.0.4-rc.1", pkg.version)
        assertTrue(pkg.acceptsSessionTemplateId("BEAUTE-COIFFEUR-T2"))
        assertEquals(22, pkg.manifest.files.size)
        assertEquals("a4bcb1974da1bebb095a4e4b8b9edbbb7f3a889bf2adc7ad75a51afbe212054d", pkg.layeredMontageSpec?.sourceSha256)
        assertEquals(18, pkg.layeredMontageSpec?.segments?.size)
        assertEquals(23, pkg.layeredMontageSpec?.layerCount)
        assertEquals(7, pkg.layeredMontageSpec?.impacts?.size)
        assertEquals(900, pkg.renderPlan.totalFrames)
        assertEquals(listOf(6, 8, 7, 9), pkg.captureGuides.map { it.durationSec })
        assertEquals(listOf("S1", "S2", "S3", "S4"), pkg.renderPlan.scenes.map { it.id })
        assertEquals(listOf(6, 8, 7, 9), pkg.renderPlan.scenes.map { (it.minCaptureDurationUs!! / 1_000_000L).toInt() })
        assertFalse(pkg.renderPlan.includeCaptureAudio)
        assertEquals(setOf("salon", "ville", "contact", "prix"), pkg.formSpec.keys())
        assertEquals(setOf("salon", "ville", "contact"), pkg.formSpec.requiredKeys())
        assertEquals("coiffure-en-etapes", pkg.audioProfile?.id)
        assertEquals(listOf(1, 2, 3, 4), pkg.audioProfile?.tracks?.map { it.number })
        assertEquals(4, pkg.jobSchemaConstraints?.conditionalResponseRules?.size)
        assertTrue(pkg.manifest.files.any { it.relativePath == "ingenierie/plan.json" })
        assertTrue(pkg.manifest.files.none { it.relativePath.contains("fixtures/media/") })
        assertTrue(File(pkg.packageDir, "assets/texte/DancingScript-Variable.ttf").isFile)
    }

    @Test
    fun conditionalContactAndPricePublicationRequireExplicitConsentAndChannel() {
        val pkg = load()
        val base = mapOf("salon" to "Salon", "ville" to "Kandi", "contact" to "+229 01 23 45 67 89")
        assertInvalid(pkg, base)
        assertInvalid(pkg, base + mapOf("canal" to "email", "contactConfirme" to "true"))
        val authorized = base + mapOf("canal" to "whatsapp", "contactConfirme" to "true")
        assertEquals("whatsapp", TemplateJobAssembler.validateResponses(pkg, authorized)["canal"])
        assertInvalid(pkg, authorized + mapOf("prix" to "2500"))
        assertInvalid(pkg, authorized + mapOf("prix" to "2500", "prixConfirme" to "true", "prixMode" to "fixe"))
        val priceAuthorized = authorized + mapOf("prix" to "2500", "prixConfirme" to "true", "prixMode" to "minimum")
        assertEquals("2500", TemplateJobAssembler.validateResponses(pkg, priceAuthorized)["prix"])
        assertEquals("", TemplateJobAssembler.validateResponses(pkg, authorized)["prix"])
    }

    @Test
    fun jobAssemblerPassesVerifiedLayerPlanAndFourCapturesIntoRenderRequest() {
        val pkg = load()
        val session = "session-t2-test"
        val captures = listOf("S1", "S2", "S3", "S4").mapIndexed { index, scene ->
            val file = File(tmp.root, "$scene.mp4").apply { writeBytes(byteArrayOf(0, 1, 2, index.toByte())) }
            SceneCaptureDescriptor(
                sessionId = session,
                templateId = "BEAUTE-COIFFEUR-T2",
                templateVersion = "2.0.4-rc.1",
                sceneId = scene,
                localVideoPath = file.absolutePath,
                durationUs = listOf(6L, 8L, 7L, 9L)[index] * 1_000_000L,
                width = 720,
                height = 1280,
                rotation = 0,
                audioPresent = true,
                sha256 = sha256(file.readBytes()),
                recordingStatus = SceneRecordingStatus.COMPLETED,
                validatedByMerchant = true
            )
        }
        val assembled = TemplateJobAssembler.assemble(
            pkg = pkg,
            sessionId = session,
            rawResponses = mapOf("salon" to "Salon", "ville" to "Kandi", "contact" to "+229 01 23 45 67 89", "canal" to "telephone", "contactConfirme" to "true"),
            captures = captures,
            outputDir = tmp.newFolder("render-out"),
            rotationDbFile = File(tmp.root, "music.db"),
            visitedScreens = (1..12).toList()
        )
        assertNotNull(assembled.renderRequest.layeredMontageSpec)
        assertEquals("BEAUTE-T2", assembled.renderRequest.templateId)
        assertEquals(listOf("S1", "S2", "S3", "S4"), assembled.renderRequest.captures.map { it.sceneId })
    }

    private fun assertInvalid(pkg: com.vitrinevideo.engine.pkg.LoadedTemplatePackage, responses: Map<String, String>) {
        val failure = runCatching { TemplateJobAssembler.validateResponses(pkg, responses) }.exceptionOrNull()
        assertTrue("Expected conditional response rejection", failure is TemplateFormValidationException)
        assertTrue(failure!!.message.orEmpty().contains("requis ou invalide"))
    }

    private fun sha256(bytes: ByteArray): String = MessageDigest.getInstance("SHA-256")
        .digest(bytes).joinToString("") { "%02x".format(it.toInt() and 0xff) }
}
