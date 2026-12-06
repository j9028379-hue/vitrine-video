package com.vitrinevideo.engine

import com.vitrinevideo.engine.capture.SceneCaptureDescriptor
import com.vitrinevideo.engine.capture.SceneRecordingStatus
import com.vitrinevideo.engine.form.TemplateFormValidationException
import com.vitrinevideo.engine.form.TemplateJobAssembler
import com.vitrinevideo.engine.pkg.TemplatePackageLoader
import org.junit.Assert.assertEquals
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
        assertTrue(pkg.manifest.files.none { it.relativePath.endsWith("modele-visuel.mjs") || it.relativePath.endsWith("lettrage.mjs") })
        assertEquals("a4bcb1974da1bebb095a4e4b8b9edbbb7f3a889bf2adc7ad75a51afbe212054d", pkg.layeredMontageSpec?.sourceSha256)
        assertEquals(18, pkg.layeredMontageSpec?.segments?.size)
        assertEquals(23, pkg.layeredMontageSpec?.layerCount)
        assertEquals(7, pkg.layeredMontageSpec?.impacts?.size)
        assertEquals(900, pkg.renderPlan.totalFrames)
        assertEquals(listOf(6, 8, 7, 9), pkg.captureGuides.map { it.durationSec })
        assertEquals(listOf("S1", "S2", "S3", "S4"), pkg.renderPlan.scenes.map { it.id })
        assertEquals(listOf(6, 8, 7, 9), pkg.renderPlan.scenes.map { (it.minCaptureDurationUs!! / 1_000_000L).toInt() })
        assertTrue(pkg.renderPlan.includeCaptureAudio)
        assertEquals(setOf("salon", "ville", "contact", "prix"), pkg.formSpec.keys())
        assertEquals(setOf("salon", "ville", "contact"), pkg.formSpec.requiredKeys())
        assertEquals("coiffure-en-etapes", pkg.audioProfile?.id)
        assertEquals(listOf(1, 2, 3, 4), pkg.audioProfile?.tracks?.map { it.number })
        val t2Mix = pkg.audioProfile!!.mix
        assertTrue(t2Mix.includeCaptureVoice)
        assertEquals(-3.0, t2Mix.bgGainDb, 0.0001)
        assertEquals(-10.0, t2Mix.underSpeechGainDb, 0.0001)
        assertEquals(120, t2Mix.attackMs)
        assertEquals(450, t2Mix.releaseMs)
        assertEquals(0.0, t2Mix.voiceGainDb, 0.0001)
        assertEquals("AAC-LC stereo 48 kHz", t2Mix.deliveryFormat)
        val t2Windows = pkg.renderPlan.textOverlay?.windows.orEmpty()
        assertEquals(listOf("salon", "ville", "prix", "contact"), t2Windows.map { it.fieldKey })
        assertTrue(t2Windows.all { it.editorialVariants.isEmpty() && it.variantStartFrames.isEmpty() && it.variantEndFrames.isEmpty() })
        assertTrue(t2Windows.all { it.entryAnim == com.vitrinevideo.engine.interpreter.TextEntryAnim.VAGUE })
        assertEquals(mapOf("salon" to listOf("salon"), "ville" to listOf("ville"), "prix" to listOf("prix"), "contact" to listOf("contact")), pkg.renderPlan.textOverlay?.fieldBindings)
        assertEquals(listOf(0, 78, 635, 780), t2Windows.map { it.startFrame })
        assertEquals(listOf(75, 176, 780, 900), t2Windows.map { it.endFrameExcluded })
        assertEquals(null, t2Windows.first { it.fieldKey == "prix" }.pricePrefixWhenAbsent)
        assertEquals(null, t2Windows.first { it.fieldKey == "prix" }.appendCurrencyWhenAbsent)
        assertTrue(pkg.renderPlan.textOverlay?.wave?.keyframes?.isNotEmpty() == true)
        assertEquals(setOf("salon", "ville", "contact", "prix"), pkg.jobSchemaConstraints?.allowedResponseKeys)
        assertTrue(pkg.jobSchemaConstraints?.conditionalResponseRules.isNullOrEmpty())
        assertEquals(setOf("salon", "ville", "contact"), pkg.jobSchemaConstraints?.requiredResponses)
        assertTrue(pkg.manifest.files.any { it.relativePath == "ingenierie/plan.json" })
        assertTrue(pkg.manifest.files.none { it.relativePath.contains("fixtures/media/") })
        val runtimeQuestions = File(pkg.packageDir, "form/questions.json").readText()
        assertTrue(runtimeQuestions.contains("\"fields\""))
        assertTrue(!runtimeQuestions.contains("conditional") && !runtimeQuestions.contains("contactConfirme") && !runtimeQuestions.contains("prixMode"))
    }

    @Test
    fun fourMerchantValuesAreProgressiveAndMusicDoesNotSelectText() {
        val pkg = load()
        val overlay = pkg.renderPlan.textOverlay!!
        val expected = listOf("salon", "ville", "prix", "contact")
        assertEquals(expected, overlay.windows.map { it.fieldKey })
        assertEquals(expected, overlay.windows.sortedBy { it.startFrame }.map { it.fieldKey })
        assertTrue(overlay.windows.zipWithNext().all { (a, b) -> a.endFrameExcluded <= b.startFrame })
        assertTrue(overlay.windows.none { it.editorialVariants.isNotEmpty() })
        for (key in expected) {
            val window = overlay.windows.single { it.fieldKey == key }
            val resolved = com.vitrinevideo.engine.graphics.TextFieldResolver.resolveFieldText(
                window, overlay, mapOf(key to "Réponse $key", "__editorial_variant" to "D")
            )
            if (key == "prix") {
                assertEquals("Réponse prix", resolved)
            } else {
                assertEquals("Réponse $key", if (key == "contact") resolved.removePrefix("WhatsApp\n") else resolved)
            }
        }
        val price = overlay.windows.first { it.fieldKey == "prix" }
        assertTrue(com.vitrinevideo.engine.graphics.TextFieldResolver.resolveFieldText(price, overlay, mapOf("prix" to "")).isEmpty())
        val contact = overlay.windows.first { it.fieldKey == "contact" }
        assertEquals(null, com.vitrinevideo.engine.graphics.TextFieldResolver.layoutWindow(contact, overlay, mapOf("contact" to "")) { text, size -> text.length * size })
        assertEquals("2500", com.vitrinevideo.engine.graphics.TextFieldResolver.resolveFieldText(
            price, overlay, mapOf("prix" to "2500")
        ))
        assertEquals("À partir de 1 250 FCFA", com.vitrinevideo.engine.graphics.TextFieldResolver.resolveFieldText(
            price, overlay, mapOf("prix" to "À partir de 1 250 FCFA", "__editorial_variant" to "A")
        ))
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
            rawResponses = mapOf("salon" to "Salon", "ville" to "Kandi", "contact" to "+229 01 23 45 67 89"),
            captures = captures,
            outputDir = tmp.newFolder("render-out"),
            rotationDbFile = File(tmp.root, "music.db"),
            visitedScreens = (1..12).toList()
        )
        assertNotNull(assembled.renderRequest.layeredMontageSpec)
        val jobResponses = assembled.jobJson.getJSONObject("reponses")
        assertEquals(setOf("salon", "ville", "contact", "prix"), jobResponses.keys().asSequence().toSet())
        assertEquals("", jobResponses.getString("prix"))
        assertEquals("BEAUTE-T2", assembled.renderRequest.templateId)
        assertEquals(listOf("S1", "S2", "S3", "S4"), assembled.renderRequest.captures.map { it.sceneId })
    }

    private fun assertInvalid(pkg: com.vitrinevideo.engine.pkg.LoadedTemplatePackage, responses: Map<String, String>) {
        val failure = runCatching { TemplateJobAssembler.validateResponses(pkg, responses) }.exceptionOrNull()
        assertTrue("Expected conditional response rejection", failure is TemplateFormValidationException)
        assertTrue(failure!!.message.orEmpty().isNotBlank())
    }

    private fun sha256(bytes: ByteArray): String = MessageDigest.getInstance("SHA-256")
        .digest(bytes).joinToString("") { "%02x".format(it.toInt() and 0xff) }
}
