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
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.File

/** Restauration T2 reachable in the existing app, with neutral cards and six exact fields. */
class RestaurationT2AppFlowTest {

    private fun assetsRoot(): File {
        val candidates = listOf(File("src/main/assets"), File("vitrine-video-app/src/main/assets"))
        return candidates.firstOrNull { it.isDirectory }
            ?: error("assets root not found from ${File(".").absolutePath}")
    }

    @Test
    fun restaurationIdsAreT1T2T3T5AndNoDomainIdCollides() {
        assertEquals("RESTAURATION-T1", TemplateCatalogue.RESTAURATION_T1)
        assertEquals("RESTAURATION-T2", TemplateCatalogue.RESTAURATION_T2)
        assertTrue(TemplateCatalogue.isSupported("COMMERCE-T1"))
        assertTrue(TemplateCatalogue.isSupported("COMMERCE-T2"))
        assertTrue(TemplateCatalogue.isSupported("COMMERCE-T3"))
        assertTrue(TemplateCatalogue.isSupported("COMMERCE-T4"))
        assertTrue(TemplateCatalogue.isSupported("RESTAURATION-T2"))
        assertEquals(19, TemplateCatalogue.SUPPORTED_IDS.size)
        assertEquals(10, TemplateCatalogue.BEAUTY_IDS.size)
        assertTrue(TemplateCatalogue.isSupported("RESTAURATION-T3"))
        assertEquals(
            setOf("RESTAURATION-T1", "RESTAURATION-T2", "RESTAURATION-T3", "RESTAURATION-T5"),
            TemplateCatalogue.SUPPORTED_IDS.filter { it.startsWith("RESTAURATION-T") }.toSet()
        )
        assertFalse(TemplateCatalogue.SUPPORTED_IDS.contains("RESTAURATION-T4"))
        val html = File(assetsRoot(), "mockup/vitrine-video-maquette.html").readText()
        assertFalse(html.contains("témoignage client", ignoreCase = true))
        assertFalse(html.contains("Témoignage", ignoreCase = true))
    }

    @Test
    fun collectedSixFieldsMapExactlyAndEmptyAccrocheStaysEmpty() {
        val answers = linkedMapOf(
            "nom" to "Chez Maman",
            "produit" to "Poulet braisé",
            "prix" to "2500",
            "whatsapp" to "+229 01 97 00 00 00",
            "quartier" to "Kandi, marché",
            "accroche" to ""
        )
        val mapped = MockupResponseMapper.parseFromWebJson(JSONObject(answers).toString(), TemplateCatalogue.RESTAURATION_T2)
        assertEquals(answers, mapped)
        assertEquals("", mapped["accroche"])
        val legacy = MockupResponseMapper.normalizeRawResponses(
            mapOf("nom" to "Chez Maman", "produit" to "Poulet", "prix" to "2500",
                "whatsapp" to "+229", "quartier" to "Kandi", "demonstration" to "Libre"),
            TemplateCatalogue.RESTAURATION_T2
        )
        assertFalse(legacy.containsKey("demonstration"))
        assertEquals("Libre", legacy["accroche"])
    }

    @Test
    fun mappedAnswersPassTheBundledRestaurantT2RenderJobSchema() {
        val root = assetsRoot()
        val pkg = TemplatePackageLoader.importZip(
            File(root, "packages/RESTAURATION-T2-1.0.0.zip"),
            kotlin.io.path.createTempDirectory("resto_t2_schema").toFile(),
            File(root, "music")
        )
        val answers = mapOf(
            "nom" to "Chez Maman", "produit" to "Poulet braisé", "prix" to "2500",
            "whatsapp" to "+229 01 97 00 00 00", "quartier" to "Kandi", "accroche" to "Viens goûter"
        )
        val validated = TemplateJobAssembler.validateResponses(pkg, answers)
        assertEquals(6, validated.size)
        assertEquals("Viens goûter", validated["accroche"])
        assertTrue(runCatching { TemplateJobAssembler.validateResponses(pkg, answers + ("accroche" to "")) }.isFailure)
        val voices = JSONObject(pkg.resolvePackageRelative("audio/voix.json").readText())
        assertEquals("captured_scene_audio", voices.getJSONArray("clips").getJSONObject(0).getString("source"))
        assertTrue(voices.getString("clips_policy").contains("No registered synthetic narration"))
        assertEquals(false, voices.getBoolean("music_template_default"))
        assertEquals(1.0, voices.getDouble("source_speed"), 0.0001)
    }

    @Test
    fun cardsAreNeutralAtRestAndActiveOnlyAfterAUserClick() {
        val html = File(assetsRoot(), "mockup/vitrine-video-maquette.html").readText()
        val bridge = File(assetsRoot(), "mockup/android-bridge.js").readText()
        assertFalse("No card may be preselected in markup", html.contains("format-card--featured"))
        assertTrue(html.contains("selectedFormat: null"))
        assertTrue(html.contains("function applyFormatCardSelection()"))
        assertTrue(html.contains("const selected=Boolean(state.selectedFormat)&&card.dataset.format===state.selectedFormat;"))
        assertTrue(html.contains("card.classList.toggle(\"is-selected\",selected)"))
        assertTrue(html.contains("state.selectedFormat=selectedFormat"))
        assertTrue(html.contains(".format-card.is-selected"))
        assertTrue(html.contains("state.selectedFormat=null"))
        assertTrue(bridge.contains("RESTAURATION-T2"))
        assertTrue(bridge.contains(".format-card[data-format=\"r2\"]"))
    }

    @Test
    fun bridgeBlocksUnavailableRestaurationTemplatesButEnablesT2AndT5() {
        val bridge = File(assetsRoot(), "mockup/android-bridge.js").readText()
        assertTrue(bridge.contains("sector !== \"commerce\" && sector !== \"resto\""))
        assertTrue(bridge.contains("[\"t1\", \"t2\", \"t3\", \"t4\", \"r1\", \"r2\", \"r3\", \"r4\", \"b1\", \"b2\", \"b4\"].includes(fmt)"))
        assertFalse(bridge.contains("\"r1\"].includes(fmt)"))
        assertTrue(bridge.contains("fmt === \"r2\" ? \"RESTAURATION-T2\""))
        assertTrue(bridge.contains("activeTemplateFormat === \"t2\" || activeTemplateFormat === \"r2\""))
        assertFalse(bridge.contains("window.VitrineAndroid.onTemplateSelected(\"RESTAURATION-T4\")"))
    }

    private fun loadT2() = TemplatePackageLoader.importZip(
        File(assetsRoot(), "packages/RESTAURATION-T2-1.0.0.zip"),
        kotlin.io.path.createTempDirectory("resto_t2_ready").toFile(),
        File(assetsRoot(), "music")
    )

    private fun take(index: Int, durationUs: Long): CapturedSceneTake {
        val file = kotlin.io.path.createTempFile("scene_s${index + 1}", ".mp4").toFile()
        file.writeText("camera take")
        return CapturedSceneTake(
            sceneIndex = index,
            sceneId = "S${index + 1}",
            filePath = file.absolutePath,
            durationUs = durationUs,
            width = 720,
            height = 1280,
            rotation = 0,
            audioPresent = true,
            sha256 = "abcdef0123456789".repeat(4),
            source = CaptureSource.CAMERAX_REAL,
            validatedByMerchant = false,
            recordedAtEpochMs = 1_760_000_000_000L + index
        )
    }

    @Test
    fun fourScenesReadyOnlyAfterEngineContractValidation() {
        val progression = CaptureProgressionStateMachine()
        progression.configureRequirements(loadT2())
        val durations = listOf(6_000_000L, 8_377_000L, 7_000_000L, 9_000_000L)
        assertFalse(progression.isAllScenesValidated())
        durations.forEachIndexed { index, durationUs ->
            progression.onRecordingCompleted(take(index, durationUs))
            progression.acceptScene(index)
        }
        assertTrue(progression.isAllScenesValidated())
        assertTrue(progression.invalidReadySceneIndexes().isEmpty())
    }

    @Test
    fun shortSecondSceneCannotMakeTheMontageButtonReady() {
        val progression = CaptureProgressionStateMachine()
        progression.configureRequirements(loadT2())
        progression.onRecordingCompleted(take(0, 6_000_000L))
        progression.acceptScene(0)
        progression.onRecordingCompleted(take(1, 7_000_000L))
        val failure = assertThrows(RealSessionViolationException::class.java) {
            progression.acceptScene(1)
        }
        assertEquals("CAPTURE_DURATION_TOO_SHORT", failure.code)
        assertFalse(progression.isAllScenesValidated())
    }
}
