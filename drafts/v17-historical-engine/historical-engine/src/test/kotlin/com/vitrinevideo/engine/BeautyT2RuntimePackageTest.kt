package com.vitrinevideo.engine

import com.vitrinevideo.engine.capture.SceneCaptureDescriptor
import com.vitrinevideo.engine.capture.SceneRecordingStatus
import com.vitrinevideo.engine.form.TemplateFormValidationException
import com.vitrinevideo.engine.form.TemplateJobAssembler
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage
import com.vitrinevideo.engine.pkg.TemplatePackageLoader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.security.MessageDigest

class BeautyT2RuntimePackageTest {
    @get:Rule val tmp = TemporaryFolder()

    private fun load() = TemplatePackageLoader.importZip(
        zipFile = TestAssetLocator.projectFile("vitrine-video-app/src/main/assets/packages/BEAUTE-T2-3.0.0.zip"),
        storageRoot = tmp.newFolder("package-cache"),
        musicLibraryRoot = TestAssetLocator.projectFile("vitrine-video-app/src/main/assets/music")
    )

    @Test
    fun loaderVerifiesStandaloneIdentityFourSceneUniversalPlanAndIsolatedMusic() {
        val pkg = load()
        assertEquals("BEAUTE-T2", pkg.templateId)
        assertEquals("3.0.0", pkg.version)
        for (id in listOf("BEAUTE-COIFFEUR-T2", "BEAUTE-COIFFEUSE-T2", "BEAUTE-ESTHETICIENNE-T2")) {
            assertTrue("package should accept its Beauty specialty session ID: $id", pkg.acceptsSessionTemplateId(id))
        }
        assertNull("T3 contract is routed through the universal parser, not the legacy layered plan adapter", pkg.layeredMontageSpec)
        assertTrue(pkg.manifest.files.none { it.relativePath.endsWith("modele-visuel.mjs") || it.relativePath.endsWith("lettrage.mjs") })
        assertEquals(900, pkg.renderPlan.totalFrames)
        assertEquals(720, pkg.renderPlan.width)
        assertEquals(1280, pkg.renderPlan.height)
        assertEquals(30, pkg.renderPlan.fps)
        assertEquals(listOf("S1", "S2", "S3", "S4"), pkg.renderPlan.scenes.map { it.id })
        assertEquals(listOf(6, 8, 7, 9), pkg.captureGuides.map { it.durationSec })
        assertEquals("BEAUTE-T2", pkg.renderPlan.templateId)
        assertEquals("beaute_T2_t3_afrobeat_v1_0_0", pkg.renderPlan.audioProfileId)
        assertTrue(pkg.renderPlan.includeCaptureAudio)
        assertEquals(setOf("salon", "ville", "contact", "prix"), pkg.formSpec.keys())
        assertEquals(setOf("salon", "ville", "contact"), pkg.formSpec.requiredKeys())
        assertEquals("beaute_T2_t3_afrobeat_v1_0_0", pkg.audioProfile?.id)
        assertEquals("cycle_4_apres_succes", pkg.audioProfile?.rotationMode)
        assertEquals(listOf(1, 2, 3, 4), pkg.audioProfile?.tracks?.map { it.number })
        val mix = pkg.audioProfile!!.mix
        assertTrue(mix.includeCaptureVoice)
        assertEquals(-3.0, mix.bgGainDb, 0.0001)
        assertEquals(-10.0, mix.underSpeechGainDb, 0.0001)
        assertEquals(120, mix.attackMs)
        assertEquals(450, mix.releaseMs)
        assertEquals(0.0, mix.voiceGainDb, 0.0001)
        assertEquals("AAC stereo 48 kHz", mix.deliveryFormat)
        val windows = pkg.renderPlan.textOverlay?.windows.orEmpty()
        assertTrue(windows.isNotEmpty())
        assertTrue(windows.all { it.fieldKey in setOf("salon", "ville", "contact", "prix") })
        assertEquals(setOf("salon", "ville", "contact", "prix"), windows.map { it.fieldKey }.toSet())
        assertTrue(windows.none { it.editorialVariants.isNotEmpty() || it.variantStartFrames.isNotEmpty() || it.variantEndFrames.isNotEmpty() })
        val price = windows.first { it.fieldKey == "prix" }
        assertEquals(null, price.pricePrefixWhenAbsent)
        assertEquals(null, price.appendCurrencyWhenAbsent)
        assertEquals(setOf("salon", "ville", "contact", "prix"), pkg.jobSchemaConstraints?.allowedResponseKeys)
        assertTrue(pkg.jobSchemaConstraints?.conditionalResponseRules.isNullOrEmpty())
        assertEquals(setOf("salon", "ville", "contact"), pkg.jobSchemaConstraints?.requiredResponses)
        assertTrue(pkg.manifest.files.none { it.relativePath.contains("fixtures/media/") })
        val questions = File(pkg.packageDir, "templates/beauty/beaute-t2/form/questions.json").readText()
        assertTrue(questions.contains("\"champs\""))
        assertTrue(!questions.contains("conditional") && !questions.contains("contactConfirme") && !questions.contains("prixMode"))
    }

    @Test
    fun fourAnswersAreProgressiveOptionalPriceIsOmittedWhenBlankAndNoFixedTextIsInvented() {
        val pkg = load()
        val overlay = requireNotNull(pkg.renderPlan.textOverlay)
        val keys = overlay.windows.map { it.fieldKey }.toSet()
        assertEquals(setOf("salon", "ville", "contact", "prix"), keys)
        for (key in keys) {
            val window = overlay.windows.first { it.fieldKey == key }
            val resolved = com.vitrinevideo.engine.graphics.TextFieldResolver.resolveFieldText(
                window, overlay, mapOf(key to "Réponse $key")
            )
            assertTrue("response placeholder not rendered for $key", resolved.contains("Réponse $key"))
        }
        val price = overlay.windows.first { it.fieldKey == "prix" }
        assertEquals("", com.vitrinevideo.engine.graphics.TextFieldResolver.resolveFieldText(price, overlay, mapOf("prix" to "")))
        assertEquals("2500 FCFA", com.vitrinevideo.engine.graphics.TextFieldResolver.resolveFieldText(price, overlay, mapOf("prix" to "2500 FCFA")))
    }

    @Test
    fun exactlyFourCommercialAnswersAreAcceptedWithOptionalPrice() {
        val pkg = load()
        val required = linkedMapOf("salon" to "Salon", "ville" to "Kandi", "contact" to "+229 01 23 45 67 89")
        val noPrice = TemplateJobAssembler.validateResponses(pkg, required)
        assertEquals(listOf("salon", "ville", "contact", "prix"), noPrice.keys.toList())
        assertEquals("", noPrice["prix"])
        val withPrice = TemplateJobAssembler.validateResponses(pkg, required + ("prix" to "À partir de 2 500 FCFA"))
        assertEquals("À partir de 2 500 FCFA", withPrice["prix"])
        assertInvalid(pkg, required - "contact")
        assertInvalid(pkg, required + ("canal" to "whatsapp"))
        assertInvalid(pkg, required + ("contactConfirme" to "true"))
        assertInvalid(pkg, required + ("prixConfirme" to "true"))
        assertInvalid(pkg, required + ("prixMode" to "minimum"))
    }

    @Test
    fun jobAssemblerPassesFourCapturesAndAnswersIntoUniversalRenderRequest() {
        val pkg = load()
        val session = "session-beaute-t2-test"
        val captures = listOf("S1", "S2", "S3", "S4").mapIndexed { index, scene ->
            val file = File(tmp.root, "$scene.mp4").apply { writeBytes(byteArrayOf(0, 1, 2, index.toByte())) }
            SceneCaptureDescriptor(
                sessionId = session,
                templateId = "BEAUTE-COIFFEUSE-T2",
                templateVersion = "3.0.0",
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
            rawResponses = mapOf("salon" to "Salon", "ville" to "Kandi", "contact" to "+229 01 23 45 67 89"),
            captures = captures,
            outputDir = tmp.newFolder("render-out"),
            rotationDbFile = File(tmp.root, "music.db"),
            visitedScreens = (1..12).toList()
        )
        assertNull(assembled.renderRequest.layeredMontageSpec)
        val responses = assembled.jobJson.getJSONObject("merchant_payload")
        assertEquals(setOf("salon", "ville", "contact", "prix"), responses.keys().asSequence().toSet())
        assertEquals("", responses.getString("prix"))
        assertEquals("BEAUTE-T2", assembled.renderRequest.templateId)
        assertEquals(listOf("S1", "S2", "S3", "S4"), assembled.renderRequest.captures.map { it.sceneId })
    }

    private fun assertInvalid(pkg: LoadedTemplatePackage, responses: Map<String, String>) {
        val failure = runCatching { TemplateJobAssembler.validateResponses(pkg, responses) }.exceptionOrNull()
        assertTrue("Expected undeclared/missing response rejection", failure is TemplateFormValidationException)
        assertTrue(failure!!.message.orEmpty().isNotBlank())
    }

    private fun sha256(bytes: ByteArray): String = MessageDigest.getInstance("SHA-256")
        .digest(bytes).joinToString("") { "%02x".format(it.toInt() and 0xff) }
}
