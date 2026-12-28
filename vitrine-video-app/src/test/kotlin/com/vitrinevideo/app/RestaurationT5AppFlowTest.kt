package com.vitrinevideo.app

import com.vitrinevideo.app.flow.CaptureProgressionStateMachine
import com.vitrinevideo.app.flow.CaptureSource
import com.vitrinevideo.app.flow.CapturedSceneTake
import com.vitrinevideo.app.flow.MockupResponseMapper
import com.vitrinevideo.app.flow.RealSessionViolationException
import com.vitrinevideo.app.flow.TemplateCatalogue
import com.vitrinevideo.engine.form.TemplateJobAssembler
import com.vitrinevideo.engine.pkg.TemplatePackageLoader
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Restauration T5 in the existing app: exact six answers, 12 screens and shared readiness. */
class RestaurationT5AppFlowTest {

    private fun assetsRoot(): File {
        val candidates = listOf(File("src/main/assets"), File("vitrine-video-app/src/main/assets"))
        return candidates.firstOrNull { it.isDirectory }
            ?: error("assets root not found from ${File(".").absolutePath}")
    }

    private fun load() = TemplatePackageLoader.importZip(
        File(assetsRoot(), "packages/RESTAURATION-T5-1.0.0.zip"),
        kotlin.io.path.createTempDirectory("t5_app_pkg").toFile(),
        File(assetsRoot(), "music")
    )

    @Test
    fun catalogueUsesExactDisplayNameAndNoRestaurationT4() {
        assertEquals("RESTAURATION-T5", TemplateCatalogue.RESTAURATION_T5)
        assertTrue(TemplateCatalogue.isSupported(TemplateCatalogue.RESTAURATION_T5))
        assertEquals("Formule, combo et offre", TemplateCatalogue.displayName(TemplateCatalogue.RESTAURATION_T5, true))
        assertEquals("Formule, combo et offre", TemplateCatalogue.displayName(TemplateCatalogue.RESTAURATION_T5, false))
        assertEquals(
            setOf("COMMERCE-T1", "COMMERCE-T2", "COMMERCE-T3", "COMMERCE-T4", "RESTAURATION-T1", "RESTAURATION-T2", "RESTAURATION-T3", "RESTAURATION-T5", "BEAUTE-T1-ADAPTE", "BEAUTE-T2") + TemplateCatalogue.BEAUTY_IDS,
            TemplateCatalogue.SUPPORTED_IDS
        )
        assertFalse(TemplateCatalogue.SUPPORTED_IDS.contains("RESTAURATION-T4"))
    }

    @Test
    fun bridgeEnablesR4AndCollectsExactlySixOfficialKeys() {
        val root = File(assetsRoot(), "mockup/v17")
        val bridge = File(root, "android-v17-bridge.js").readText()
        val questions = File(root, "suite/questions-v10.js").readText()
        val guide = File(root, "scenes/guide.html").readText()
        assertTrue(bridge.contains("r4: 'RESTAURATION-T5'"))
        assertTrue(bridge.contains("case 'r4'"))
        assertTrue(questions.contains("\"r4\""))
        listOf("q-nom", "q-produit", "q-accroche", "q-prix", "q-whatsapp", "q-quartier").forEach {
            assertTrue("R4 question missing: $it", questions.contains("\"$it\""))
        }
        assertTrue(guide.contains("guide-scene-image"))
        assertTrue(guide.contains("guide-audio-panel"))
        assertTrue(guide.contains("flow-start"))
        assertFalse(bridge.contains("RESTAURATION-T4"))
        assertFalse(bridge.contains("startWithCountdown"))
        val sourceRoot = listOf(File("src/main/kotlin"), File("vitrine-video-app/src/main/kotlin")).first { it.isDirectory }
        assertTrue(File(sourceRoot, "com/vitrinevideo/app/MainActivity.kt").readText().contains("RecordingCountdown"))
    }
    @Test
    fun storefrontAndCameraSurfacesCarryNoTechnicalOrTestWording() {
        val root = File(assetsRoot(), "mockup/v17")
        val ui = listOf(
            "parcours/parcours.js", "formats/formats.js", "suite/suite.js",
            "scenes/guide.html", "scenes/guide.js", "resultat/index.html", "resultat/resultat.js"
        ).joinToString("\n") { File(root, it).readText() }
        val bridge = File(root, "android-v17-bridge.js").readText()
        listOf("TEST T5", "screen_id", "route_key", "connected by the engineer", "La maquette du parcours").forEach {
            assertFalse("merchant UI must not show '$it'", ui.contains(it) || bridge.contains(it))
        }
        for (required in listOf(
            "guide-audio-toggle", "guide-audio-back", "guide-audio-forward",
            "guide-audio-seek", "guide-audio-current", "guide-audio-duration",
            "guide-scene-image", "vitrine:scene-action"
        )) {
            assertTrue("approved V17 guide element missing: $required", ui.contains(required) || bridge.contains(required))
        }
    }
    @Test
    fun t5SceneGuideShowsTheImageImmediatelyUnderTheHeader() {
        val root = File(assetsRoot(), "mockup/v17")
        val html = File(root, "scenes/guide.html").readText()
        val headerAt = html.indexOf("guide-readable-header")
        val imageAt = html.indexOf("guide-scene-image")
        val audioAt = html.indexOf("guide-audio-panel")
        val startAt = html.indexOf("flow-start")
        assertTrue(headerAt >= 0)
        assertTrue(headerAt < imageAt)
        assertTrue(imageAt < audioAt)
        assertTrue(audioAt < startAt)
        val guideJs = File(root, "scenes/guide.js").readText()
        assertTrue(guideJs.contains("video.poster"))
        assertTrue(guideJs.contains("audioSrc"))
        assertTrue(guideJs.contains("start-filming"))
        val data = File(root, "scenes/donnees-scenes.js").readText()
        for (n in 1..4) {
            assertTrue(data.contains("assets/video/scenes/restauration/T4/S$n"))
            assertTrue(data.contains("assets/audio/r4-scene$n-guide.mp3"))
            assertTrue(File(root, "scenes/assets/video/scenes/restauration/T4/S$n.mp4").isFile)
        }
    }
    @Test
    fun finalScreenUsesOnlyTheOfficialLot17ResultAndHidesNativeDiagnostics() {
        val activity = File(
            listOf(File("src/main/kotlin"), File("vitrine-video-app/src/main/kotlin")).first { it.isDirectory },
            "com/vitrinevideo/app/MainActivity.kt"
        ).readText()
        val resultPage = File(assetsRoot(), "mockup/v17/resultat/index.html").readText()

        // The verified format proof stays in the engine report and logcat only;
        // the merchant sees the official Lot 17 result document.
        for (hidden in listOf("Format vérifié", "Verified format", "Codecs :", "Codecs:")) {
            assertFalse("native result path must not show '$hidden'", activity.contains("\"$hidden"))
        }
        assertTrue(activity.contains("window.VitrineNativeCallback && window.VitrineNativeCallback.showFinalResult"))
        assertTrue(activity.contains("FileProvider.getUriForFile"))
        assertTrue(activity.contains("VitrineResult"))
        assertTrue(resultPage.contains("Ta publicité est prête !"))
        assertTrue(resultPage.contains("data-action=\"share\""))
        assertTrue(resultPage.contains("data-action=\"save\""))
        // Internal template IDs and native legacy final-player diagnostics must
        // not be part of the visible Lot 17 result path.
        assertFalse(activity.contains("Ta publicité \$" + "renderedTemplate"))
        assertFalse(activity.contains("VitrineFinalPlayer"))
    }

    @Test
    fun countdownComponentIsSharedByEveryShippedTemplate() {
        val activity = File(
            listOf(File("src/main/kotlin"), File("vitrine-video-app/src/main/kotlin")).first { it.isDirectory },
            "com/vitrinevideo/app/MainActivity.kt"
        ).readText()
        val component = File(
            listOf(File("src/main/kotlin"), File("vitrine-video-app/src/main/kotlin")).first { it.isDirectory },
            "com/vitrinevideo/app/camera/RecordingCountdown.kt"
        ).readText()
        // One shared component, no template branch.
        assertFalse(component.contains("RESTAURATION-T5"))
        assertFalse(component.contains("COMMERCE-T"))
        // It runs before CameraX starts and after the merchant's tap.
        assertTrue(activity.contains("recordingCountdown.start { beginCameraRecording() }"))
        assertTrue(activity.contains("private fun beginCameraRecording()"))
        assertTrue(activity.contains("recordingCountdown.isRunning) return"))
        assertTrue(activity.indexOf("recordingCountdown.start {") < activity.indexOf("cameraRecorder.startRecording("))
        // The take's own duration still starts on the real CameraX start.
        assertTrue(component.contains("\"3\", \"2\", \"1\""))
        assertTrue(component.contains("ON FILME !"))
    }

    @Test
    fun merchantAnswersValidateAgainstTheBundledSixFieldSchema() {
        val pkg = load()
        val answers = linkedMapOf(
            "nom" to "Cantine Kandi",
            "offre" to "Formule du jour",
            "contenu" to "1 plat, 1 boisson, 1 accompagnement",
            "prix" to "5 000 FCFA",
            "whatsapp" to "+229 01 97 00 00 00",
            "quartier" to "Kandi marché"
        )
        val mapped = MockupResponseMapper.parseFromWebJson(JSONObject(answers).toString(), TemplateCatalogue.RESTAURATION_T5)
        assertEquals(answers, mapped)
        assertEquals(6, TemplateJobAssembler.validateResponses(pkg, mapped).size)
        assertThrows(com.vitrinevideo.engine.form.TemplateFormValidationException::class.java) {
            TemplateJobAssembler.validateResponses(pkg, mapped + ("produit" to "inventé"))
        }
    }

    private fun take(index: Int, durationUs: Long, source: CaptureSource = CaptureSource.CAMERAX_REAL): CapturedSceneTake {
        val file = kotlin.io.path.createTempFile("t5_scene_s${index + 1}", ".mp4").toFile().apply { writeText("camera take") }
        return CapturedSceneTake(
            sceneIndex = index,
            sceneId = "S${index + 1}",
            filePath = file.absolutePath,
            durationUs = durationUs,
            width = 720,
            height = 1280,
            rotation = 0,
            audioPresent = false,
            sha256 = "b".repeat(64),
            source = source,
            validatedByMerchant = false,
            recordedAtEpochMs = 1L
        )
    }

    @Test
    fun readinessUsesEngineDurationsAndRejectsShortOrOutOfOrderTakes() {
        val pkg = load()
        val progression = CaptureProgressionStateMachine()
        progression.configureRequirements(pkg)
        assertFalse(progression.canOpenSceneCamera(1))
        progression.onRecordingCompleted(take(0, 6_050_000L))
        progression.acceptScene(0)
        assertTrue(progression.canOpenSceneCamera(1))
        progression.onRecordingCompleted(take(1, 7_700_000L))
        assertThrows(RealSessionViolationException::class.java) { progression.acceptScene(1) }
        assertFalse(progression.isAllScenesValidated())
        progression.retakeScene(1)
        progression.onRecordingCompleted(take(1, 8_100_000L))
        progression.acceptScene(1)
        progression.onRecordingCompleted(take(2, 7_050_000L))
        progression.acceptScene(2)
        progression.onRecordingCompleted(take(3, 9_050_000L))
        progression.acceptScene(3)
        assertTrue(progression.isAllScenesValidated())
        assertTrue(progression.allValidatedTakes().all { it.source == CaptureSource.CAMERAX_REAL })
        assertEquals(12, progression.visitedScreens().size)
    }
}
