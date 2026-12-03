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
import javax.imageio.ImageIO

/** Beauty T1 shared-package routing; T2/T4 remain capture-only. */
class BeautyCaptureFlowTest {
    private fun assetsRoot(): File {
        val candidates = listOf(File("src/main/assets"), File("vitrine-video-app/src/main/assets"))
        return candidates.firstOrNull { it.isDirectory }
            ?: error("assets root not found from ${File(".").absolutePath}")
    }

    @Test
    fun beautyT1ResolvesToOneSharedPackageWhileT2AndT4StayCaptureOnly() {
        val expected = setOf(
            "BEAUTE-COIFFEUR-T1", "BEAUTE-COIFFEUR-T2", "BEAUTE-COIFFEUR-T4",
            "BEAUTE-COIFFEUSE-T1", "BEAUTE-COIFFEUSE-T2", "BEAUTE-COIFFEUSE-T4",
            "BEAUTE-ESTHETICIENNE-T1", "BEAUTE-ESTHETICIENNE-T2", "BEAUTE-ESTHETICIENNE-T4"
        )
        assertEquals(expected, TemplateCatalogue.BEAUTY_IDS)
        expected.forEach { assertTrue(TemplateCatalogue.isSupported(it)) }
        TemplateCatalogue.BEAUTY_CAPTURE_ONLY_IDS.forEach {
            assertTrue(TemplateCatalogue.isBeautyCaptureOnly(it))
            assertNull(com.vitrinevideo.app.flow.TemplatePackageRepository.packageAssetPath(it))
        }
        listOf(
            TemplateCatalogue.BEAUTY_COIFFEUR_T1,
            TemplateCatalogue.BEAUTY_COIFFEUSE_T1,
            TemplateCatalogue.BEAUTY_ESTHETICIENNE_T1
        ).forEach {
            assertFalse(TemplateCatalogue.isBeautyCaptureOnly(it))
            assertEquals("packages/BEAUTE-T1-1.0.1.zip", com.vitrinevideo.app.flow.TemplatePackageRepository.packageAssetPath(it))
        }
        assertFalse(TemplateCatalogue.isBeautyCaptureOnly("BEAUTE-COIFFEUR-T3"))
        assertFalse(TemplateCatalogue.isBeautyCaptureOnly("BEAUTE-ESTHETICIENNE-T3"))
    }

    @Test
    fun beautyT1MapsSharedFormAliasesToTheFiveOfficialContractKeysWithoutInventingValues() {
        val sharedForm = linkedMapOf(
            "nom" to "Studio",
            "produit" to "Tresses",
            "prix" to "",
            "quartier" to "Kandi",
            "whatsapp" to "+229 01 00 00 00"
        )
        val expected = linkedMapOf(
            "salon" to "Studio",
            "service" to "Tresses",
            "prix" to "",
            "ville" to "Kandi",
            "contact" to "+229 01 00 00 00"
        )
        listOf(
            TemplateCatalogue.BEAUTY_COIFFEUR_T1,
            TemplateCatalogue.BEAUTY_COIFFEUSE_T1,
            TemplateCatalogue.BEAUTY_ESTHETICIENNE_T1
        ).forEach { id ->
            assertEquals(expected, MockupResponseMapper.parseFromWebJson(JSONObject(sharedForm).toString(), id))
        }

        val alreadyCanonical = linkedMapOf("salon" to "Atelier", "service" to "Soin", "prix" to "")
        assertEquals(alreadyCanonical, MockupResponseMapper.normalizeRawResponses(alreadyCanonical, TemplateCatalogue.BEAUTY_COIFFEUR_T1))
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
    fun referenceArtOnlyRemovesTheThreeTechnicalPrefixesAndKeepsAllTitles() {
        val image = ImageIO.read(File(assetsRoot(), "mockup/assets/images/beauty-ui/ecran-des-presentation-gabarit-reference.png"))
        assertEquals(861, image.width)
        assertEquals(1827, image.height)

        val prefixBoxes = listOf(
            intArrayOf(69, 872, 153, 907),
            intArrayOf(464, 869, 553, 905),
            intArrayOf(118, 1393, 219, 1433)
        )
        prefixBoxes.forEach { (left, top, right, bottom) ->
            for (y in top until bottom) for (x in left until right) {
                val color = image.getRGB(x, y)
                val red = (color shr 16) and 0xff
                val green = (color shr 8) and 0xff
                val blue = color and 0xff
                assertFalse("Technical prefix remains at $x,$y", red < 90 && green < 110 && blue < 180)
            }
        }
        val titleBoxes = listOf(
            intArrayOf(157, 875, 362, 912),
            intArrayOf(558, 872, 789, 910),
            intArrayOf(224, 1397, 737, 1437)
        )
        titleBoxes.forEach { (left, top, right, bottom) ->
            assertTrue("A Beauty title was erased", (top until bottom).any { y ->
                (left until right).any { x ->
                    val color = image.getRGB(x, y)
                    ((color shr 16) and 0xff) < 90 && ((color shr 8) and 0xff) < 110 && (color and 0xff) < 180
                }
            })
        }
    }

    @Test
    fun officialBeautyScreensUseReferenceArtAndVisibleT3KeepsTechnicalB4Route() {
        val root = File(assetsRoot(), "mockup/assets")
        val html = File(assetsRoot(), "mockup/vitrine-video-maquette.html").readText()
        val referenceArt = listOf(
            "images/beauty-ui/specialty-coiffeur.png", "images/beauty-ui/specialty-coiffeuse.png",
            "images/beauty-ui/specialty-estheticienne.png", "images/beauty-ui/icon-specialty-banner.png", "images/beauty-ui/icon-coiffeur.png",
            "images/beauty-ui/icon-coiffeuse.png", "images/beauty-ui/icon-estheticienne.png",
            "images/beauty-ui/ecran-des-presentation-gabarit-reference.png"
        )
        referenceArt.forEach {
            assertTrue("Missing reference crop $it", File(root, it).isFile)
            assertTrue("Reference crop is not rendered by the official screen: $it", html.contains(it))
        }
        listOf("Quelle est votre spécialité ?", "Choisissez votre activité pour voir", "Coiffeur", "Coiffeuse", "Esthéticienne", "Suivant").forEach {
            assertTrue("Missing final specialty-screen copy: $it", html.contains(it))
        }
        assertTrue(html.contains("id=\"beauty-reference-screen\""))
        assertTrue(html.contains("object-fit:contain"))
        assertTrue(html.contains("beauty-hotspot--t1"))
        assertTrue(html.contains("beauty-hotspot--t2"))
        assertTrue(html.contains("beauty-hotspot--t3"))
        listOf("aria-label=\"Vitrine simple\"", "aria-label=\"Avant / Après\"", "aria-label=\"Ma boutique &amp; mon service\"").forEach {
            assertTrue("Missing exact Beauty title: $it", html.contains(it))
        }
        assertTrue(html.contains("data-format=\"b1\""))
        assertTrue(html.contains("data-format=\"b2\""))
        assertTrue(html.contains("data-format=\"b4\""))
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
        assertTrue(html.contains("data-format=\"b1\""))
        assertTrue(html.contains("data-format=\"b2\""))
        assertTrue(html.contains("data-format=\"b4\""))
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
