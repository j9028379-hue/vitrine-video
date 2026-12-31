package com.vitrinevideo.engine

import com.vitrinevideo.engine.interpreter.CutSegmentSpec
import com.vitrinevideo.engine.interpreter.RenderPlan
import com.vitrinevideo.engine.interpreter.SceneSpec
import com.vitrinevideo.engine.interpreter.TransitionSpec
import com.vitrinevideo.engine.interpreter.TransitionType
import com.vitrinevideo.engine.motion.MotionFamily
import com.vitrinevideo.engine.motion.MotionPlanRewriter
import com.vitrinevideo.engine.motion.MotionProfile
import com.vitrinevideo.engine.motion.MotionRegistry
import com.vitrinevideo.engine.motion.MotionShaderMapping
import com.vitrinevideo.engine.motion.MotionTransition
import com.vitrinevideo.engine.motion.PerformanceClass
import com.vitrinevideo.engine.motion.PriceBadge
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Ordre fondateur §3 : le ResolvedMotionPlan doit atteindre le shader.
 * Ces tests prouvent la chaîne JVM complète profil chargé → registre →
 * réécriture du RenderPlan → sélection du mode shader (MotionShaderMapping,
 * même table que VitrineSceneGlEffect), sans toucher au reste du plan.
 */
class MotionPlanRewriterTest {

    private fun planWithCutJoint(): RenderPlan = RenderPlan(
        templateId = "COMMERCE-T3",
        version = "1.0.0",
        fps = 30,
        width = 720,
        height = 1280,
        totalFrames = 900,
        scenes = listOf(
            SceneSpec("S1", 0, 180, shots = listOf(CutSegmentSpec("P1", "S1", 0, 180, 0, 180))),
            SceneSpec("S2", 180, 420, shots = listOf(CutSegmentSpec("P2", "S2", 180, 420, 180, 240))),
            SceneSpec("S3", 420, 900, shots = listOf(CutSegmentSpec("P3", "S3", 420, 900, 420, 480)))
        ),
        transitions = listOf(
            TransitionSpec(startFrame = 180, durationFrames = 18, type = TransitionType.CUT, motifId = "zoom_produit")
        ),
        textOverlay = null,
        colorMode = "source_native",
        audioProfileId = "test-rewriter",
        requiredCapabilities = emptySet(),
        unknownCapabilities = emptyList()
    )

    private fun profileOf(vararg transitions: MotionTransition) = MotionProfile(
        packageId = "COMMERCE-T3",
        priceBadge = PriceBadge(enabled = true),
        transitions = transitions.toList()
    )

    @Test
    fun matchedCutJointReceivesMotionStampReachingShaderMode21() {
        val plan = planWithCutJoint()
        val profile = profileOf(
            MotionTransition(
                id = "ct3_zoom_produit", family = MotionFamily.ZOOM_RADIAL,
                contractMotif = "zoom_produit", params = mapOf("zoom_from" to 0.7)
            )
        )
        val resolved = MotionRegistry.resolve(profile, plan)!!
        val entry = resolved.transitions[0]
        assertTrue(entry.supportedNow)
        assertEquals("gl_motion_mode_zoom_radial_standard", entry.component)
        assertEquals(21, MotionShaderMapping.motionMode(entry.effectiveFamily, entry.variant))

        val effective = MotionPlanRewriter.apply(plan, profile, resolved)
        assertEquals(1, effective.transitions.size)
        val stamped = effective.transitions[0]
        assertEquals("ZOOM_RADIAL", stamped.motionFamily)
        assertEquals("standard", stamped.motionVariant)
        assertTrue(stamped.motionParamsJson.contains("0.7"))
        // Le plan d'origine n'est jamais muté.
        assertEquals("", plan.transitions[0].motionFamily)
        assertEquals(plan.scenes, effective.scenes)
    }

    @Test
    fun profileJointWindowInsertsMotionCutTransitionSorted() {
        val plan = planWithCutJoint()
        val profile = profileOf(
            MotionTransition(
                id = "zoom_s3", family = MotionFamily.ZOOM_RADIAL,
                startFrame = 420, endFrameExclusive = 438
            )
        )
        val resolved = MotionRegistry.resolve(profile, plan)!!
        assertEquals("profile_joint", resolved.transitions[0].windowSource)
        val effective = MotionPlanRewriter.apply(plan, profile, resolved)
        assertEquals(listOf(180, 420), effective.transitions.map { it.startFrame })
        val inserted = effective.transitions[1]
        assertEquals(TransitionType.CUT, inserted.type)
        assertEquals(18, inserted.durationFrames)
        assertEquals("ZOOM_RADIAL", inserted.motionFamily)
        assertEquals("motion:zoom_s3", inserted.motifId)
        assertEquals(21, MotionShaderMapping.motionMode(MotionFamily.ZOOM_RADIAL, inserted.motionVariant))
    }

    @Test
    fun overlappingProfileWindowNeverShadowsPlanTransition() {
        val plan = planWithCutJoint()
        val profile = profileOf(
            MotionTransition(
                id = "zoom_overlap", family = MotionFamily.ZOOM_RADIAL,
                startFrame = 180, endFrameExclusive = 198
            )
        )
        val resolved = MotionRegistry.resolve(profile, plan)!!
        val entry = resolved.transitions[0]
        assertEquals("none", entry.component)
        assertEquals("profile_window_overlaps_plan_transition", entry.note)
        assertTrue(!entry.supportedNow)
        val effective = MotionPlanRewriter.apply(plan, profile, resolved)
        assertEquals(1, effective.transitions.size)
        assertEquals("", effective.transitions[0].motionFamily)
    }

    @Test
    fun sourceFamilyTransitionStaysUntouchedByRewriter() {
        val plan = planWithCutJoint().copy(
            transitions = listOf(
                TransitionSpec(
                    startFrame = 180, durationFrames = 18, type = TransitionType.CUT,
                    motifId = "tiles", sourceFamily = "R4_TILED_GRID_INTRO"
                )
            )
        )
        val profile = profileOf(
            MotionTransition(id = "tiles", family = MotionFamily.TILES, contractMotif = "tiles")
        )
        val resolved = MotionRegistry.resolve(profile, plan)!!
        assertEquals("gl_source_mode_18", resolved.transitions[0].component)
        val effective = MotionPlanRewriter.apply(plan, profile, resolved)
        assertEquals("", effective.transitions[0].motionFamily)
        assertEquals("R4_TILED_GRID_INTRO", effective.transitions[0].sourceFamily)
    }

    @Test
    fun p2FamilyBelowCeilingStampsLightVariantMode23() {
        val plan = planWithCutJoint()
        val profile = profileOf(
            MotionTransition(
                id = "flou", family = MotionFamily.RADIAL_BLUR, contractMotif = "zoom_produit",
                performanceClass = PerformanceClass.P2, fallbackFamily = MotionFamily.SOFT_BLEND
            )
        )
        val resolved = MotionRegistry.resolve(profile, plan, PerformanceClass.P1)!!
        val entry = resolved.transitions[0]
        assertEquals("light", entry.variant)
        assertEquals(23, MotionShaderMapping.motionMode(entry.effectiveFamily, entry.variant))
        val effective = MotionPlanRewriter.apply(plan, profile, resolved)
        assertEquals("RADIAL_BLUR", effective.transitions[0].motionFamily)
        assertEquals("light", effective.transitions[0].motionVariant)
    }

    @Test
    fun diagonalWipeOnCutJointStampsMotionMode25() {
        val plan = planWithCutJoint()
        val profile = profileOf(
            MotionTransition(
                id = "bandes", family = MotionFamily.DIAGONAL_WIPE, contractMotif = "zoom_produit"
            )
        )
        val resolved = MotionRegistry.resolve(profile, plan)!!
        val entry = resolved.transitions[0]
        assertEquals("gl_motion_mode_diagonal_wipe_standard", entry.component)
        assertEquals(25, MotionShaderMapping.motionMode(entry.effectiveFamily, entry.variant))
        val effective = MotionPlanRewriter.apply(plan, profile, resolved)
        assertEquals("DIAGONAL_WIPE", effective.transitions[0].motionFamily)
    }
}
