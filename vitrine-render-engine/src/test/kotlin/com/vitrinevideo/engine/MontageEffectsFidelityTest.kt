package com.vitrinevideo.engine

import com.vitrinevideo.engine.interpreter.NamedTransitionShape
import com.vitrinevideo.engine.interpreter.RenderPlan
import com.vitrinevideo.engine.interpreter.TransitionType
import com.vitrinevideo.engine.rotation.AnswerSlotMaps
import com.vitrinevideo.engine.rotation.MontageProfileRegistry
import com.vitrinevideo.engine.rotation.TemplateMontageCompatibilityRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** What a montage contract declares is what the engine draws, natively and when borrowed. */
class MontageEffectsFidelityTest {
    @Test
    fun declaredEffectsAreReadAndSurviveEveryBorrowing() {
        val work = File.createTempFile("effects", "").apply { delete(); mkdirs() }
        try {
            val packages = loadShippedPackages(work)
            assertEquals(11, packages.size)
            val t2 = packages.single { it.templateId.startsWith("RESTAURATION-T2") }.renderPlan
            assertEquals(
                listOf(
                    TransitionType.BANDE_OBLIQUE_RECUL, TransitionType.CASE_VERS_PLEIN_CADRE, TransitionType.ECLAT_COLORE,
                    TransitionType.LAMELLES_OUVERTURE, TransitionType.FENTE_HORIZONTALE, TransitionType.BALAYAGE_DIAGONAL
                ), t2.transitions.map { it.type }
            )
            assertEquals(NamedTransitionShape.values().toList(), t2.transitions.map { NamedTransitionShape.fromFamily(it.sourceFamily) })
            val accented = packages.filter { it.renderPlan.cutImpacts.isNotEmpty() }
            assertEquals(2, accented.size)
            for (pkg in accented) {
                val plan = pkg.renderPlan
                assertEquals(13, plan.cutImpacts.size)
                assertOnCuts(pkg.templateId, plan)
                val whip = plan.cutImpacts.single { it.id == "golden_whip_reveal" }
                // special_menu_style.py, impact_transition_state: full at the cut, never null inside the window.
                assertEquals(1.0, whip.intensityAt(whip.cutFrame), 0.0)
                assertEquals(1.0, whip.intensityAt(whip.cutFrame - 1), 0.0)
                assertEquals(1.0 / (whip.cutFrame - whip.startFrame), whip.intensityAt(whip.startFrame), 1e-9)
                assertEquals(1.0 / (whip.endFrameExcluded - whip.cutFrame), whip.intensityAt(whip.endFrameExcluded - 1), 1e-9)
                assertEquals(listOf(14.0, 10.0, 3.0, 0.22, 0.08, 0.082),
                    listOf(whip.directionalBlurPx, whip.translationPx, whip.chromaticShiftPx, whip.sweepAlpha, whip.bloomAlpha, whip.zoomExtra))
                assertEquals("diagonal_forward", whip.sweepOrientation)
            }

            val maps = AnswerSlotMaps.parse(File(TestAssetLocator.projectFile("vitrine-render-engine/src/main/assets/rotation"), "answer-slot-maps-1.0.0.json").readText())
            val registry = MontageProfileRegistry.fromPackages(packages)
            val native = packages.associate { it.templateId to it.renderPlan }
            var pairs = 0
            for (target in packages) {
                val answers = target.formSpec.questions.map { it.key }.associateWith { "x" }
                val profiles = TemplateMontageCompatibilityRegistry(registry, maps).evaluate(target.templateId, target, answers).validProfiles
                for (profile in profiles.filter { it.sourceStyleTemplateId != target.templateId }) {
                    assertSameMontage("${target.templateId} <- ${profile.sourceStyleTemplateId}", native.getValue(profile.sourceStyleTemplateId), profile.adaptedPlan)
                    pairs++
                }
            }
            println("montages empruntés vérifiés: $pairs")
            assertTrue(pairs >= 70)
        } finally { work.deleteRecursively() }
    }

    private fun assertOnCuts(name: String, plan: RenderPlan) {
        val cuts = plan.scenes.flatMap { it.shots }.map { it.outStartFrame }.toSet()
        for (impact in plan.cutImpacts) assertTrue("$name ${impact.id} ${impact.cutFrame} hors coupe", impact.cutFrame in cuts)
    }

    private fun assertSameMontage(name: String, source: RenderPlan, plan: RenderPlan) {
        val transitions = source.transitions.sortedBy { it.startFrame }
        assertEquals(name, transitions.map { listOf(it.type, it.durationFrames, it.direction, it.sourceFamily, it.sourceParametersJson,
            it.primaryColorHex, it.secondaryColorHex, it.accentColorHex, it.whipBlurPx, it.geometryParameters) },
            plan.transitions.map { listOf(it.type, it.durationFrames, it.direction, it.sourceFamily, it.sourceParametersJson,
                it.primaryColorHex, it.secondaryColorHex, it.accentColorHex, it.whipBlurPx, it.geometryParameters) })
        val sourceCuts = source.scenes.map { it.startFrame }.drop(1)
        val cuts = plan.scenes.map { it.startFrame }.drop(1)
        transitions.zip(plan.transitions).forEach { (a, b) ->
            assertTrue("$name ${b.motifId}", b.startFrame >= 0 && b.startFrame + b.durationFrames <= plan.totalFrames)
            sourceCuts.forEachIndexed { i, cut ->
                if (cut in a.startFrame..(a.startFrame + a.durationFrames))
                    assertEquals("$name ${b.motifId} suit la coupe", cut - a.startFrame, cuts[i] - b.startFrame)
            }
        }
        transitions.zipWithNext().zip(plan.transitions.zipWithNext()).forEach { (a, b) ->
            if (a.first.startFrame + a.first.durationFrames <= a.second.startFrame)
                assertTrue("$name ${b.second.motifId} chevauche", b.first.startFrame + b.first.durationFrames <= b.second.startFrame)
        }
        assertEquals(name, source.scenes.map { s -> s.shots.map { listOf(it.viewport, it.motion, it.viewportKeyframes, it.gridLayout?.viewports) } },
            plan.scenes.map { s -> s.shots.map { listOf(it.viewport, it.motion, it.viewportKeyframes, it.gridLayout?.viewports) } })
        assertEquals(name, source.visualEffects.map { listOf(it.kind, it.zoom, it.colorHex, it.sigmaMaxPx, it.opacityKeyframes.map { k -> k.value }) },
            plan.visualEffects.map { listOf(it.kind, it.zoom, it.colorHex, it.sigmaMaxPx, it.opacityKeyframes.map { k -> k.value }) })
        assertEquals(name, source.frameStyleCuts.size, plan.frameStyleCuts.size)
        assertEquals(name, source.cutImpacts.map { it.copy(startFrame = 0, cutFrame = it.cutFrame - it.startFrame, endFrameExcluded = it.endFrameExcluded - it.startFrame) },
            plan.cutImpacts.map { it.copy(startFrame = 0, cutFrame = it.cutFrame - it.startFrame, endFrameExcluded = it.endFrameExcluded - it.startFrame) })
        assertOnCuts(name, plan)
        plan.cutImpacts.zipWithNext().forEach { (a, b) -> assertTrue("$name ${b.id} chevauche", a.endFrameExcluded <= b.startFrame) }
        source.cutImpacts.zip(plan.cutImpacts).forEach { (a, b) ->
            val own = source.visualEffects.indices.filter { source.visualEffects[it].startFrame == a.startFrame }
            assertTrue("$name ${b.id} zoom et voile", own.isNotEmpty() && own.all { plan.visualEffects[it].startFrame == b.startFrame &&
                plan.visualEffects[it].endFrameExcluded - b.startFrame == source.visualEffects[it].endFrameExcluded - a.startFrame })
        }
        assertEquals(name, source.textOverlay?.fontRelativePath, plan.textOverlay?.fontRelativePath)
        assertEquals(name, source.textOverlay?.colorHex, plan.textOverlay?.colorHex)
        assertEquals(name, source.colorGrading, plan.colorGrading)
    }
}
