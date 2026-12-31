package com.vitrinevideo.engine

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.zip.ZipFile

/**
 * Stabilisation V2 — preuve déterministe des progressions de transitions
 * RESTAURATION-T3 (modes moteur 18/19/20) : les courbes déclarées par le
 * contrat candidat sont évaluées par la fonction de production
 * `VitrineSceneGlEffect.sourceCurveValue` (celle qui alimente les
 * uniformes par tuile/panneau) aux frames de début, milieu et fin, avec
 * les staggers déclarés. Progression monotone quand le contrat la déclare,
 * aucune valeur hors bornes. L'échantillonnage GPU lui-même reste une
 * validation sur l'appareil du fondateur (pas de GL en tests JVM).
 *
 * Adaptations connues (documentées dans AUDIT.md §6), non couvertes par ce
 * test : offsets temporels de source non échantillonnables en architecture
 * mono-image (modes 18/19), rectangles de panneaux non déclarés (mode 19),
 * matte sujet du mode 20 (overlay temporel).
 */
class R3TransitionProgressionTest {

    private fun transitionsByFamily(): Map<String, JSONObject> {
        val contract = ZipFile(TestAssetLocator.packageZip("RESTAURATION-T3-1.0.0.zip")).use { zip ->
            JSONObject(
                zip.getInputStream(
                    zip.getEntry("templates/restauration/restauration-t3/montage/contrat-candidat.json")
                ).bufferedReader().use { it.readText() }
            )
        }
        val plan = com.vitrinevideo.engine.interpreter.ContratCandidatParser.parse(contract)
        return plan.transitions.associate { transition ->
            transition.sourceFamily to JSONObject(transition.sourceParametersJson)
        }
    }

    private fun valueAt(curve: JSONArray, localFrame: Int, easing: String): Double =
        com.vitrinevideo.engine.video.VitrineSceneGlEffect.sourceCurveValue(curve, localFrame, easing)

    private fun assertMonotonicNonDecreasing(label: String, values: List<Double>) {
        for (i in 1 until values.size) {
            assertTrue("$label doit être non décroissante (index $i: ${values[i - 1]} -> ${values[i]})", values[i] >= values[i - 1] - 1e-9)
        }
    }

    private fun assertMonotonicNonIncreasing(label: String, values: List<Double>) {
        for (i in 1 until values.size) {
            assertTrue("$label doit être non croissante (index $i: ${values[i - 1]} -> ${values[i]})", values[i] <= values[i - 1] + 1e-9)
        }
    }

    @Test
    fun mode18TiledGridDeclaredCurvesProgressPerTile() {
        val params = transitionsByFamily().getValue("R4_TILED_GRID_INTRO")
        val entry = params.getJSONObject("entry")
        val easing = entry.getString("easing")
        val stagger = entry.getInt("tile_stagger_frames")
        val opacity = entry.getJSONArray("tile_opacity")
        val gridScale = entry.getJSONArray("grid_scale")
        val luma = entry.getJSONArray("luma_multiplier")

        fun tileOpacity(tile: Int, frame: Int): Double {
            val local = frame - tile * stagger
            return if (local < 0) 0.0 else valueAt(opacity, local, easing)
        }

        // Bornes déclarées aux frames de début et de fin.
        assertEquals(0.15, tileOpacity(0, 0), 0.001)
        assertEquals(0.0, tileOpacity(11, 0), 0.001)
        assertEquals(0.15, tileOpacity(11, 11), 0.001)
        assertEquals(1.0, tileOpacity(0, 17), 0.001)
        assertEquals(1.22, valueAt(gridScale, 0, easing), 0.001)
        assertEquals(1.0, valueAt(gridScale, 17, easing), 0.001)
        assertEquals(0.55, valueAt(luma, 0, easing), 0.001)
        assertEquals(1.0, valueAt(luma, 17, easing), 0.001)
        // Progression monotone par tuile (stagger inclus), scale décroissant, luma croissant.
        for (tile in listOf(0, 5, 11)) {
            assertMonotonicNonDecreasing("opacité tuile $tile", (0..17).map { tileOpacity(tile, it) })
        }
        assertMonotonicNonIncreasing("grid_scale", (0..17).map { valueAt(gridScale, it, easing) })
        assertMonotonicNonDecreasing("luma", (0..17).map { valueAt(luma, it, easing) })
        // Aucune opacité hors [0,1] sur la fenêtre déclarée.
        assertTrue((0..11).all { tile -> (0..17).all { tileOpacity(tile, it) in 0.0..1.0 } })
    }

    @Test
    fun mode19MultiPanelSplitDeclaredCurvesProgressPerPanel() {
        val params = transitionsByFamily().getValue("R2_MULTI_PANEL_SPLIT")
        val easing = params.getString("easing")
        val stagger = params.getInt("panel_stagger_frames")
        val opacity = params.getJSONArray("panel_opacity")
        val scale = params.getJSONArray("panel_scale")
        val merge = params.getJSONArray("merge_progress")

        fun panelOpacity(panel: Int, frame: Int): Double {
            val local = frame - panel * stagger
            return if (local < 0) 0.0 else valueAt(opacity, local, easing)
        }

        // Bornes déclarées : opacité 0->1 (f0-6), scale 0.72->1 (f0-8), merge 0->1 (f8-13).
        assertEquals(0.0, panelOpacity(0, 0), 0.001)
        assertEquals(0.0, panelOpacity(4, 3), 0.001)
        assertEquals(1.0, panelOpacity(4, 10), 0.001)
        assertEquals(0.72, valueAt(scale, 0, easing), 0.001)
        assertEquals(1.0, valueAt(scale, 8, easing), 0.001)
        assertEquals(0.0, valueAt(merge, 0, easing), 0.001)
        assertEquals(0.0, valueAt(merge, 8, easing), 0.001)
        assertEquals(1.0, valueAt(merge, 13, easing), 0.001)
        for (panel in 0..4) {
            assertMonotonicNonDecreasing("opacité panneau $panel", (0..13).map { panelOpacity(panel, it) })
        }
        assertMonotonicNonDecreasing("panel_scale", (0..13).map { valueAt(scale, it, easing) })
        assertMonotonicNonDecreasing("merge_progress", (0..13).map { valueAt(merge, it, easing) })
        assertTrue((0..13).all { valueAt(merge, it, easing) in 0.0..1.0 })
    }

    @Test
    fun mode20BackgroundFadeDeclaredCurvesProgress() {
        val params = transitionsByFamily().getValue("R4_BACKGROUND_FADE_TO_BLACK")
        val easing = params.getString("easing")
        val luma = params.getJSONArray("background_luma_multiplier")
        val saturation = params.getJSONArray("background_saturation_multiplier")
        val blur = params.getJSONArray("background_blur_px")

        assertEquals(1.0, valueAt(luma, 0, easing), 0.001)
        assertEquals(0.55, valueAt(luma, 7, easing), 0.001)
        assertEquals(0.18, valueAt(luma, 14, easing), 0.001)
        assertEquals(1.0, valueAt(saturation, 0, easing), 0.001)
        assertEquals(0.72, valueAt(saturation, 14, easing), 0.001)
        assertEquals(0.0, valueAt(blur, 0, easing), 0.001)
        assertEquals(7.0, valueAt(blur, 14, easing), 0.001)
        assertMonotonicNonIncreasing("luma fond", (0..14).map { valueAt(luma, it, easing) })
        assertMonotonicNonIncreasing("saturation fond", (0..14).map { valueAt(saturation, it, easing) })
        assertMonotonicNonDecreasing("blur fond", (0..14).map { valueAt(blur, it, easing) })
        // Le contrat protège le sujet : aucun paramètre de fondu ne cible le texte.
        assertEquals(1.0, params.getDouble("hero_subject_opacity"), 0.001)
        assertEquals(1.0, params.getDouble("cta_group_opacity"), 0.001)
    }
}
