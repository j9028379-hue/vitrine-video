package com.vitrinevideo.engine

import com.vitrinevideo.engine.interpreter.RenderPlan
import com.vitrinevideo.engine.motion.MotionPlanRewriter
import com.vitrinevideo.engine.motion.MotionProfile
import com.vitrinevideo.engine.motion.MotionProfileParser
import com.vitrinevideo.engine.motion.MotionProfileStore
import com.vitrinevideo.engine.motion.MotionRegistry
import com.vitrinevideo.engine.motion.MotionShaderMapping
import com.vitrinevideo.engine.pkg.TemplatePackageLoader
import com.vitrinevideo.engine.video.sourceParametersForMode
import org.json.JSONException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * Régression fondateur : COMMERCE-T2 bloqué à 31 % (« Video frame processing
 * error ») dès la première frame du rendu.
 *
 * Cause racine démontrée : `setSourceFamilyUniforms` parsait
 * `transition.sourceParametersJson` (vide par construction pour les
 * transitions motion 21–28 estampillées/insérées par MotionPlanRewriter)
 * AVANT la branche motion — `JSONObject("")` levait JSONException à la frame
 * 0 du ZOOM_RADIAL (ct2_arrivee, frames 0–180), absorbée par Media3 en
 * ERROR_CODE_VIDEO_FRAME_PROCESSING_FAILED.
 *
 * Ces tests exercent le chemin exact resolve -> rewrite -> sélection des
 * paramètres de l'effect, sur les neuf packages livrés — sans GL : tout mode
 * motion résolu doit sélectionner ses paramètres sans jamais parser le JSON
 * source vide, et les modes déclarés par contrat restent stricts.
 */
class MotionModeRenderRegressionTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private val zipByPackage = mapOf(
        "BEAUTE-T1" to "BEAUTE-T1-1.0.1.zip",
        "COMMERCE-T1" to "COMMERCE-T1-2.0.0.zip",
        "COMMERCE-T2" to "COMMERCE-T2-1.0.0.zip",
        "COMMERCE-T3" to "COMMERCE-T3-1.0.0.zip",
        "COMMERCE-T4" to "COMMERCE-T4-1.0.0.zip",
        "RESTAURATION-T1" to "RESTAURATION-T1-1.0.0.zip",
        "RESTAURATION-T2" to "RESTAURATION-T2-1.0.0.zip",
        "RESTAURATION-T3" to "RESTAURATION-T3-1.0.0.zip",
        "RESTAURATION-T5" to "RESTAURATION-T5-1.0.0.zip"
    )

    private fun deliveredProfile(packageId: String): MotionProfile {
        val file: File = TestAssetLocator.projectFile(
            "vitrine-video-app/src/main/assets/${MotionProfileStore.assetPath(packageId)}"
        )
        assertTrue("profil absent: ${file.path}", file.isFile)
        val profile = MotionProfileParser.parse(file.readText())
        assertNotNull("profil illisible: $packageId", profile)
        assertEquals(packageId, profile!!.packageId)
        return profile
    }

    private fun deliveredPlan(zipName: String, folder: String): RenderPlan =
        TemplatePackageLoader.importZip(
            TestAssetLocator.packageZip(zipName),
            tmp.newFolder(folder),
            TestAssetLocator.projectFile("vitrine-video-app/src/main/assets/music")
        ).renderPlan

    private fun effectivePlanFor(packageId: String): Pair<RenderPlan, MotionRegistry.ResolvedMotionPlan> {
        val plan = deliveredPlan(checkNotNull(zipByPackage[packageId]), "regr-$packageId")
        val profile = deliveredProfile(packageId)
        val resolved = MotionRegistry.resolve(profile, plan)!!
        val effective = MotionPlanRewriter.apply(plan, profile, resolved)
        return effective to resolved
    }

    @Test
    fun everyMotionModeTransitionAcrossAllPackagesSelectsParamsSafely() {
        var motionEntries = 0
        zipByPackage.keys.forEach { packageId ->
            val (effective, resolved) = effectivePlanFor(packageId)
            resolved.transitions
                .filter { it.component.startsWith("gl_motion_mode_") }
                .forEach { entry ->
                    motionEntries++
                    assertTrue("$packageId/${entry.id} : supportedNow requis", entry.supportedNow)
                    val mode = MotionShaderMapping.motionMode(entry.effectiveFamily, entry.variant)
                    assertTrue(
                        "$packageId/${entry.id} : mode motion inattendu $mode",
                        mode in 21..28
                    )
                    val spec = effective.transitions.firstOrNull {
                        it.motionFamily == entry.effectiveFamily.name && it.startFrame == entry.startFrame
                    }
                    assertNotNull(
                        "$packageId/${entry.id} : spec motion introuvable dans le plan effectif " +
                            "(start=${entry.startFrame}, family=${entry.effectiveFamily})",
                        spec
                    )
                    // LE chemin du crash fondateur : la sélection des paramètres
                    // source de l'effect ne doit jamais lever pour un mode motion,
                    // alors même que sourceParametersJson est vide par construction.
                    try {
                        val params = sourceParametersForMode(mode, spec!!.sourceParametersJson)
                        assertEquals(
                            "$packageId/${entry.id} : params motion inattendus",
                            0, params.length()
                        )
                    } catch (t: Throwable) {
                        fail("$packageId/${entry.id} : mode $mode lève ${t.javaClass.simpleName} (${t.message}) — régression T2")
                    }
                }
        }
        // Garde anti-vacuité : BEAUTE-T1, RESTAURATION-T1 et COMMERCE-T2 livrent
        // au moins six transitions motion réelles (21–28) au total.
        assertTrue("couverture motion insuffisante: $motionEntries entrées", motionEntries >= 6)
    }

    @Test
    fun commerceT2FounderRegressionZoomRadicalAtFrameZero() {
        val (effective, resolved) = effectivePlanFor("COMMERCE-T2")
        val arrivee = resolved.transitions.first { it.id == "ct2_arrivee" }
        assertEquals("gl_motion_mode_zoom_radial_standard", arrivee.component)
        assertEquals("profile_joint", arrivee.windowSource)
        assertEquals(0, arrivee.startFrame)
        assertEquals(180, arrivee.endFrameExclusive)

        val spec = effective.transitions.firstOrNull {
            it.startFrame == 0 && it.motionFamily == "ZOOM_RADIAL"
        }
        assertNotNull("spec ZOOM_RADIAL frame 0 introuvable", spec)
        // Avant correctif : JSONObject("") levait JSONException ici même,
        // dès la frame 0 — le rendu mourait à 31 %.
        val params = sourceParametersForMode(21, spec!!.sourceParametersJson)
        assertEquals(0, params.length())
    }

    @Test
    fun declaredModesKeepStrictSourceParams() {
        // Contrats déclarés (modes source ≤ 20) : le JSON du contrat reste
        // obligatoire et strictement parsé — un JSON vide doit lever.
        try {
            sourceParametersForMode(3, "")
            fail("mode 3 avec JSON vide : JSONException attendue")
        } catch (expected: JSONException) {
            // comportement contractuel attendu
        }
        val parsed = sourceParametersForMode(
            3, """{"anchor":"detected_product_center_or_frame_center"}"""
        )
        assertEquals("detected_product_center_or_frame_center", parsed.getString("anchor"))
    }

    @Test
    fun allMotionModesIgnoreSourceJsonEntirely() {
        MotionShaderMapping.MOTION_MODES.values.sorted().forEach { mode ->
            assertEquals("$mode/vide", 0, sourceParametersForMode(mode, "").length())
            assertEquals("$mode/invalide", 0, sourceParametersForMode(mode, "pas-du-json").length())
        }
        assertEquals(setOf(21, 22, 23, 24, 25, 26, 27, 28), MotionShaderMapping.MOTION_MODES.values.toSet())
    }
}
