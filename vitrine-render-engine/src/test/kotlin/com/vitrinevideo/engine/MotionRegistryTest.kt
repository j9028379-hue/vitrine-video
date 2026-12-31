package com.vitrinevideo.engine

import com.vitrinevideo.engine.interpreter.CutSegmentSpec
import com.vitrinevideo.engine.interpreter.RenderPlan
import com.vitrinevideo.engine.interpreter.SceneSpec
import com.vitrinevideo.engine.interpreter.TransitionSpec
import com.vitrinevideo.engine.interpreter.TransitionType
import com.vitrinevideo.engine.motion.MotionFamily
import com.vitrinevideo.engine.motion.MotionProfile
import com.vitrinevideo.engine.motion.MotionProfileParser
import com.vitrinevideo.engine.motion.MotionProfileStore
import com.vitrinevideo.engine.motion.MotionRegistry
import com.vitrinevideo.engine.motion.MotionTransition
import com.vitrinevideo.engine.motion.PerformanceClass
import com.vitrinevideo.engine.motion.PriceBadge
import com.vitrinevideo.engine.pkg.TemplatePackageLoader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * Motion Design global : résolution déterministe profil × RenderPlan réel.
 * Inclut la correction G1 (RESTAURATION-T2 rend ses six transitions déclarées)
 * et la couverture des neuf packages livrés avec leurs profils additifs.
 */
class MotionRegistryTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private fun syntheticPlan(
        templateId: String = "COMMERCE-T1",
        totalFrames: Int = 900,
        transitions: List<TransitionSpec> = emptyList()
    ): RenderPlan = RenderPlan(
        templateId = templateId,
        version = "1.0.0",
        fps = 30,
        width = 720,
        height = 1280,
        totalFrames = totalFrames,
        scenes = listOf(
            SceneSpec("S1", 0, totalFrames, shots = listOf(CutSegmentSpec("P1", "S1", 0, totalFrames, 0, totalFrames)))
        ),
        transitions = transitions,
        textOverlay = null,
        colorMode = "source_native",
        audioProfileId = "test-motion",
        requiredCapabilities = emptySet(),
        unknownCapabilities = emptyList()
    )

    private fun profileOf(packageId: String, vararg transitions: MotionTransition) = MotionProfile(
        packageId = packageId,
        priceBadge = PriceBadge(enabled = true),
        transitions = transitions.toList()
    )

    @Test
    fun nullOrMismatchedProfileResolvesToNull() {
        val plan = syntheticPlan()
        assertNull(MotionRegistry.resolve(null, plan))
        assertNull(MotionRegistry.resolve(profileOf("COMMERCE-T9"), plan))
    }

    @Test
    fun planWindowIsAuthoritativeOverProfileWindow() {
        val plan = syntheticPlan(
            transitions = listOf(
                TransitionSpec(startFrame = 174, durationFrames = 12, type = TransitionType.BANDE_OBLIQUE_RECUL, motifId = "A")
            )
        )
        val profile = profileOf(
            "COMMERCE-T1",
            MotionTransition(id = "t", family = MotionFamily.DIAGONAL_WIPE, contractMotif = "A", startFrame = 0, endFrameExclusive = 13)
        )
        val resolved = MotionRegistry.resolve(profile, plan)!!
        val transition = resolved.transitions[0]
        assertEquals("plan", transition.windowSource)
        assertEquals(174, transition.startFrame)
        assertEquals(186, transition.endFrameExclusive)
    }

    @Test
    fun explicitWindowIsClampedToPlanBounds() {
        val profile = profileOf(
            "COMMERCE-T1",
            MotionTransition(id = "t", family = MotionFamily.FLASH, startFrame = 850, endFrameExclusive = 1200)
        )
        val resolved = MotionRegistry.resolve(profile, syntheticPlan())!!
        val transition = resolved.transitions[0]
        assertEquals("clamped", transition.windowSource)
        assertEquals(850, transition.startFrame)
        assertEquals(900, transition.endFrameExclusive)
    }

    @Test
    fun p2TransitionsGateToNamedFallbackBelowCeiling() {
        val profile = profileOf(
            "COMMERCE-T1",
            MotionTransition(
                id = "blur", family = MotionFamily.RADIAL_BLUR,
                startFrame = 100, endFrameExclusive = 120,
                performanceClass = PerformanceClass.P2, fallbackFamily = MotionFamily.SOFT_BLEND
            )
        )
        val plan = syntheticPlan()
        val gated = MotionRegistry.resolve(profile, plan, PerformanceClass.P1)!!.transitions[0]
        assertTrue(gated.gatedToFallback)
        assertEquals(MotionFamily.SOFT_BLEND, gated.effectiveFamily)
        assertEquals("performance_gate_to_soft_blend", gated.note)

        val allowed = MotionRegistry.resolve(profile, plan, PerformanceClass.P2)!!.transitions[0]
        assertTrue(!allowed.gatedToFallback)
        assertEquals(MotionFamily.RADIAL_BLUR, allowed.effectiveFamily)
    }

    @Test
    fun declaredOnlyTransitionIsMarkedWithoutPlanWindow() {
        val profile = profileOf(
            "COMMERCE-T1",
            MotionTransition(id = "future", family = MotionFamily.SELECTIVE_COLOR)
        )
        val resolved = MotionRegistry.resolve(profile, syntheticPlan())!!
        val transition = resolved.transitions[0]
        assertEquals("none", transition.windowSource)
        assertEquals(-1, transition.startFrame)
        assertTrue(!transition.supportedNow)
        assertEquals("declared_only_no_plan_window", transition.note)
    }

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

    private fun deliveredPlan(zipName: String, folder: String) =
        TemplatePackageLoader.importZip(
            TestAssetLocator.packageZip(zipName),
            tmp.newFolder(folder),
            TestAssetLocator.projectFile("vitrine-video-app/src/main/assets/music")
        ).renderPlan

    @Test
    fun allNinePackagesResolveWithBadgeAndTransitions() {
        val zipByPackage = mapOf(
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
        assertEquals(MotionRegistry.PACKAGE_IDS, zipByPackage.keys)
        zipByPackage.forEach { (packageId, zipName) ->
            val plan = deliveredPlan(zipName, "motion-$packageId")
            assertEquals("$packageId : templateId du plan", packageId, plan.templateId)
            val profile = deliveredProfile(packageId)
            val resolved = MotionRegistry.resolve(profile, plan)
            assertNotNull("$packageId : résolution nulle", resolved)
            assertTrue("$packageId : badge de prix activé", resolved!!.badgeEnabled)
            assertTrue("$packageId : transitions déclarées", resolved.transitions.isNotEmpty())
            assertTrue(
                "$packageId : aucune fenêtre hors film",
                resolved.transitions.all { it.startFrame in -1 until 900 && it.endFrameExclusive <= 900 }
            )
        }
    }

    @Test
    fun restaurationT2DeclaredTransitionsReachThePlan() {
        // Correction G1 : les six transition_moteur déclarées deviennent les
        // TransitionSpec du plan (auparavant ignorées au profit des motifs A-F).
        val plan = deliveredPlan("RESTAURATION-T2-1.0.0.zip", "motion-rt2-g1")
        val types = plan.transitions.map { it.type }
        assertEquals(
            listOf(
                TransitionType.BANDE_OBLIQUE_RECUL,
                TransitionType.CASE_VERS_PLEIN_CADRE,
                TransitionType.ECLAT_COLORE,
                TransitionType.LAMELLES_OUVERTURE,
                TransitionType.FENTE_HORIZONTALE,
                TransitionType.BALAYAGE_DIAGONAL
            ),
            types
        )
        assertTrue(plan.transitions.all { it.durationFrames > 0 && it.startFrame in 0 until 900 })
        assertEquals(0, plan.transitions.first().startFrame)
    }

    @Test
    fun restaurationT3ResolvesSeventeenEventsWithFinaleStrategy() {
        val plan = deliveredPlan("RESTAURATION-T3-1.0.0.zip", "motion-rt3")
        val profile = deliveredProfile("RESTAURATION-T3")
        val resolved = MotionRegistry.resolve(profile, plan)!!
        assertEquals(17, resolved.transitions.size)
        assertEquals("background_dim_never_black", resolved.finaleStrategy)
        val e01 = resolved.transitions.first { it.id.startsWith("E01") }
        val e11 = resolved.transitions.first { it.id.startsWith("E11") }
        val e13 = resolved.transitions.first { it.id.startsWith("E13") }
        assertEquals(MotionFamily.TILES, e01.effectiveFamily)
        assertEquals(0, e01.startFrame)
        assertEquals(MotionFamily.PANELS, e11.effectiveFamily)
        assertEquals(453, e11.startFrame)
        // E13 est P2 : au plafond P1 par défaut, repli déterministe HARD_CUT.
        assertTrue(e13.gatedToFallback)
        assertEquals(MotionFamily.HARD_CUT, e13.effectiveFamily)
        val allowed = MotionRegistry.resolve(profile, plan, PerformanceClass.P2)!!
        val e13Allowed = allowed.transitions.first { it.id.startsWith("E13") }
        assertEquals(MotionFamily.RADIAL_BLUR, e13Allowed.effectiveFamily)
    }

    @Test
    fun commerceT1MotifsStillMapThroughHistoricalPath() {
        // Non-régression : sans transition_moteur déclaré, les motifs A-H de
        // COMMERCE-T1 continuent de produire leurs huit transitions historiques.
        val plan = deliveredPlan("COMMERCE-T1-2.0.0.zip", "motion-ct1-motifs")
        val motifs = plan.transitions.map { it.motifId }
        assertEquals(listOf("A", "B", "C", "D", "E", "F", "G", "H"), motifs)
    }
}
