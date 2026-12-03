package com.vitrinevideo.app

import com.vitrinevideo.app.flow.AppExecutionMode
import com.vitrinevideo.app.flow.CaptureProgressionStateMachine
import com.vitrinevideo.app.flow.CapturedSceneTake
import com.vitrinevideo.app.flow.CaptureSource
import com.vitrinevideo.app.flow.MockupResponseMapper
import com.vitrinevideo.app.flow.TemplateCatalogue
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Phase 1 Beauty coverage: approved route matrix and untouched guide assets only. */
class BeautyCaptureFlowTest {
    private fun assetsRoot(): File {
        val candidates = listOf(File("src/main/assets"), File("vitrine-video-app/src/main/assets"))
        return candidates.firstOrNull { it.isDirectory }
            ?: error("assets root not found from ${File(".").absolutePath}")
    }

    @Test
    fun catalogueContainsExactlyTheNineApprovedBeautyCaptureOnlyIds() {
        val expected = setOf(
            "BEAUTE-COIFFEUR-T1", "BEAUTE-COIFFEUR-T2", "BEAUTE-COIFFEUR-T4",
            "BEAUTE-COIFFEUSE-T1", "BEAUTE-COIFFEUSE-T2", "BEAUTE-COIFFEUSE-T4",
            "BEAUTE-ESTHETICIENNE-T1", "BEAUTE-ESTHETICIENNE-T2", "BEAUTE-ESTHETICIENNE-T4"
        )
        assertEquals(expected, TemplateCatalogue.BEAUTY_IDS)
        expected.forEach {
            assertTrue(TemplateCatalogue.isSupported(it))
            assertTrue(TemplateCatalogue.isBeautyCaptureOnly(it))
            assertNull(com.vitrinevideo.app.flow.TemplatePackageRepository.packageAssetPath(it))
        }
        assertFalse(TemplateCatalogue.isBeautyCaptureOnly("BEAUTE-COIFFEUR-T3"))
        assertFalse(TemplateCatalogue.isBeautyCaptureOnly("BEAUTE-ESTHETICIENNE-T3"))
    }

    @Test
    fun beautyFormResponsesPassThroughWithoutIntroducingRenderSchemaAssumptions() {
        val source = linkedMapOf("q-nom" to "Studio", "q-produit" to "Tresses", "q-prix" to "", "q-quartier" to "Kandi", "q-whatsapp" to "+229 01 00 00 00")
        val json = JSONObject(source).toString()
        TemplateCatalogue.BEAUTY_IDS.forEach { id ->
            assertEquals(source, MockupResponseMapper.parseFromWebJson(json, id))
        }
    }

    @Test
    fun existingSequentialCaptureProgressionAcceptsFourBeautyScenesInOrder() {
        val progression = CaptureProgressionStateMachine(executionMode = AppExecutionMode.TECHNICAL_TEST)
        for (index in 0..3) {
            assertTrue(progression.canOpenSceneCamera(index))
            progression.onRecordingCompleted(
                CapturedSceneTake(
                    sceneIndex = index,
                    sceneId = "S${index + 1}",
                    filePath = "/tmp/beauty-scene-${index + 1}.mp4",
                    durationUs = 1_000_000L,
                    width = 720,
                    height = 1280,
                    rotation = 0,
                    audioPresent = true,
                    sha256 = "beauty-fixture-$index",
                    source = CaptureSource.TECHNICAL_FIXTURE,
                    validatedByMerchant = false,
                    recordedAtEpochMs = index.toLong()
                )
            )
            progression.acceptScene(index)
        }
        assertTrue(progression.isAllScenesValidated())
    }

    @Test
    fun eachApprovedBeautyRouteResolvesFourSpecialtyImagesAndMappedGuideAudio() {
        val root = File(assetsRoot(), "mockup/assets")
        val specialties = listOf("coiffeur", "coiffeuse", "estheticienne")
        val formats = listOf("b1", "b2", "b4")
        val imagePaths = mutableSetOf<String>()
        for (specialty in specialties) for (format in formats) {
            for (scene in 1..4) {
                val image = "images/$format-$specialty-scene$scene-portrait.webp"
                val audioStem = when (format) {
                    "b1" -> if (specialty == "estheticienne") "b1-estheticienne" else "b1-coiffeur"
                    "b2" -> "b2-coiffeur"
                    else -> "b4-commun"
                }
                val suffix = if (format == "b4") "-guide-v2.mp3" else "-guide.mp3"
                val audio = "audio/$audioStem-scene$scene$suffix"
                assertTrue("Missing $image", File(root, image).isFile)
                assertTrue("Missing $audio", File(root, audio).isFile)
                imagePaths += image
            }
        }
        assertEquals("each specialty/template route has four separate images", 36, imagePaths.size)
    }

    @Test
    fun officialBeautyScreensUseReferenceArtAndVisibleT3KeepsTechnicalB4Route() {
        val root = File(assetsRoot(), "mockup/assets")
        val html = File(assetsRoot(), "mockup/vitrine-video-maquette.html").readText()
        val referenceArt = listOf(
            "images/beauty-ui/specialty-coiffeur.png", "images/beauty-ui/specialty-coiffeuse.png",
            "images/beauty-ui/specialty-estheticienne.png", "images/beauty-ui/icon-specialty-banner.png", "images/beauty-ui/icon-coiffeur.png",
            "images/beauty-ui/icon-coiffeuse.png", "images/beauty-ui/icon-estheticienne.png",
            "images/beauty-ui/template-b1.png", "images/beauty-ui/template-b2.png", "images/beauty-ui/template-b4.png"
        )
        referenceArt.forEach {
            assertTrue("Missing reference crop $it", File(root, it).isFile)
            assertTrue("Reference crop is not rendered by the official screen: $it", html.contains(it))
        }
        listOf("Quelle est votre spécialité ?", "Choisissez votre activité pour voir", "Coiffeur", "Coiffeuse", "Esthéticienne", "Suivant").forEach {
            assertTrue("Missing final specialty-screen copy: $it", html.contains(it))
        }
        listOf("T1 — Vitrine simple", "T2 — Avant / Après", "T3 — Ma boutique &amp; mon service",
            "Montre ton travail simplement, du début à la fin.",
            "Filme avant de commencer, puis montre le résultat final.",
            "Parle de ton activité, filme l’intérieur puis montre ta boutique dehors.").forEach {
            assertTrue("Missing final template-screen copy: $it", html.contains(it))
        }
        assertTrue(html.contains("data-format=\"b1\" data-sector=\"beaute\""))
        assertTrue(html.contains("data-format=\"b2\" data-sector=\"beaute\""))
        assertTrue(html.contains("data-format=\"b4\" data-sector=\"beaute\""))
        assertTrue(html.contains("state.specialty=card.dataset.specialty"))
        assertTrue(html.contains("flow.specialty=state.specialty"))
    }

    @Test
    fun officialWebFlowUsesNativeCaptureAndDoesNotLaunchBeautyMontage() {
        val html = File(assetsRoot(), "mockup/vitrine-video-maquette.html").readText()
        val bridge = File(assetsRoot(), "mockup/android-bridge.js").readText()
        val mainActivity = File(assetsRoot(), "../kotlin/com/vitrinevideo/app/MainActivity.kt").readText()
        assertTrue(html.contains("id=\"s-specialty\""))
        listOf("coiffeur", "coiffeuse", "estheticienne").forEach { assertTrue(html.contains("data-specialty=\"$it\"")) }
        assertTrue(html.contains("data-format=\"b1\" data-sector=\"beaute\""))
        assertTrue(html.contains("data-format=\"b2\" data-sector=\"beaute\""))
        assertTrue(html.contains("data-format=\"b4\" data-sector=\"beaute\""))
        assertTrue(html.contains("b1-estheticienne"))
        assertTrue(html.contains("b1-coiffeur"))
        assertTrue(html.contains("b2-coiffeur"))
        assertTrue(html.contains("b4-commun"))
        assertTrue(bridge.contains("sector !== \"beaute\""))
        assertTrue(bridge.contains("window.VitrineAndroid.openSceneCamera(sceneIdx)"))
        assertTrue(bridge.contains("BEAUTE-\${String(window.__vitrineFlow"))
        assertTrue(mainActivity.contains("TemplateCatalogue.isBeautyCaptureOnly(sessionManager.templateId)"))
        assertTrue(mainActivity.contains("setBeautyCaptureComplete()"))
        assertTrue(mainActivity.contains("openSceneCamera(sceneIndex)"))
    }
}
