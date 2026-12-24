package com.vitrinevideo.engine

import com.vitrinevideo.engine.graphics.TextFieldResolver
import com.vitrinevideo.engine.graphics.TextMotionEvaluator
import com.vitrinevideo.engine.graphics.WaveCurveEvaluator
import com.vitrinevideo.engine.interpreter.RenderPlan
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage
import com.vitrinevideo.engine.pkg.TemplatePackageLoader
import com.vitrinevideo.engine.rotation.AnswerSlotDistributor
import com.vitrinevideo.engine.rotation.InternalMontageRecipe
import com.vitrinevideo.engine.rotation.MontageProfileRegistry
import com.vitrinevideo.engine.rotation.TemplateMontageCompatibilityRegistry
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** The eleven shipped packages: twelve usable positions that keep the merchant's answers and takes. */
class MontageRotationKeepsAnswersTest {
    @Test
    fun everyTemplateHasTwelvePositionsWithoutLosingAnAnswer() {
        val work = File.createTempFile("rotation", "").apply { delete(); mkdirs() }
        try { verify(loadShippedPackages(work)) } finally { work.deleteRecursively() }
    }

    @Test
    fun lastTwoAnswersAndContactCloseTheVideo() {
        assertEquals(
            listOf("salon", "ville") to listOf("prix", "contact"),
            AnswerSlotDistributor.split(listOf("salon", "ville", "contact", "prix"))
        )
        assertEquals(
            listOf("nom", "produit", "prix") to listOf("quartier", "accroche", "whatsapp"),
            AnswerSlotDistributor.split(listOf("nom", "produit", "prix", "whatsapp", "quartier", "accroche"))
        )
    }

    private fun verify(packages: List<LoadedTemplatePackage>) {
        assertEquals(11, packages.size)
        for (target in packages) {
            val registry = MontageProfileRegistry.fromPackages(
                packages, internalRecipes = InternalMontageRecipe.fromTargetVariants(target)
            )
            val keys = target.formSpec.questions.map { it.key }
            val answers = keys.associateWith { "x" }
            val report = TemplateMontageCompatibilityRegistry(registry).evaluate(target.templateId, target, answers)
            assertEquals(target.templateId, "READY", report.status)
            assertEquals(target.templateId, 12, report.validProfiles.size)
            assertEquals(target.templateId, report.validProfiles.first().sourceStyleTemplateId)
            val native = target.renderPlan
            var borrowed = 0
            for (profile in report.validProfiles) {
                val plan = profile.adaptedPlan
                val name = "${target.templateId} <- ${profile.sourceStyleTemplateId} ${profile.recipePosition}"
                assertEquals(name, native.templateId, plan.templateId)
                assertEquals(name, native.totalFrames, plan.totalFrames)
                assertEquals(name, native.includeCaptureAudio, plan.includeCaptureAudio)
                // The take is read at the same moment as in the native montage, voice included.
                assertTrue(name, takeReading(native).zip(takeReading(plan)).all { (a, b) -> b in a - 1..a })
                if (profile.recipePosition != null || profile.sourceStyleTemplateId == target.templateId) {
                    assertEquals(name, native.textOverlay, plan.textOverlay)
                    assertEquals(name, native.transitions, plan.transitions)
                    assertEquals(name, native.visualEffects, plan.visualEffects)
                } else {
                    borrowed++
                    verifyBorrowed(name, keys, plan, native)
                }
            }
            assertTrue(target.templateId, borrowed >= 7)
        }
    }

    private fun verifyBorrowed(name: String, keys: List<String>, plan: RenderPlan, native: RenderPlan) {
        val overlay = plan.textOverlay!!
        assertEquals(name, keys.toSet(), overlay.windows.map { it.fieldKey }.toSet())
        assertEquals(name, native.textOverlay!!.fontRelativePath, overlay.fontRelativePath)
        val closing = AnswerSlotDistributor.split(keys).second
        val lastScene = plan.scenes.last().startFrame
        for (window in overlay.windows) {
            assertTrue(name, window.startFrame >= 0 && window.endFrameExcluded <= plan.totalFrames)
            assertTrue("$name ${window.fieldKey} trop court", window.endFrameExcluded - window.startFrame >= 40)
            if (window.fieldKey in closing) assertTrue(name, window.startFrame >= lastScene - 15)
            val (above, below) = AnswerSlotDistributor.extent(window)
            assertTrue(name, window.customY!! - above >= AnswerSlotDistributor.SAFE_TOP - 0.01)
            assertTrue(name, window.customY!! + below <= AnswerSlotDistributor.SAFE_BOTTOM + 0.01)
            val width = window.overrideStyle!!.maxWidthPx
            assertTrue("$name largeur $width", width >= 380.0)
            window.leftXPx?.let { assertTrue(name, it >= 30.0 && it + width <= 690.0) }
            window.centerX?.let { assertTrue(name, it - width / 2 >= 30.0 && it + width / 2 <= 690.0) }
            // Fully visible long enough to be read, entry and exit animations included.
            val group = overlay.motionGroups.firstOrNull { it.id == window.motionGroupId }
            val visible = (window.startFrame until window.endFrameExcluded).count { frame ->
                (if (group != null) TextMotionEvaluator.evaluate(group, frame, plan.width, plan.totalFrames)?.opacity ?: 0f
                else WaveCurveEvaluator.evaluateLineAlpha(window, overlay, frame)) > 0.95f
            }
            assertTrue("$name ${window.fieldKey} visible $visible", visible >= 25)
            val shown = TextFieldResolver.resolveFieldText(window, overlay, keys.associateWith { "valeur-$it" })
            assertTrue("$name ${window.fieldKey}", "valeur-${window.fieldKey}" in shown)
            overlay.windows.filter { it !== window && it.startFrame < window.endFrameExcluded &&
                window.startFrame < it.endFrameExcluded && it.customY!! >= window.customY!! }.forEach { other ->
                assertTrue("$name chevauchement", other.customY!! - AnswerSlotDistributor.extent(other).first >=
                    window.customY!! + below - 0.01)
            }
        }
        for (transition in plan.transitions) {
            assertTrue(name, transition.startFrame + transition.durationFrames <= plan.totalFrames)
            // Effects that read a take must stay inside the scene they name.
            if (transition.sourceFamily in setOf("R4_TILED_GRID_INTRO", "R2_MULTI_PANEL_SPLIT")) {
                val scene = plan.scenes.single { it.id == transition.sourceScene }
                assertTrue("$name ${transition.sourceFamily}", transition.startFrame >= scene.startFrame &&
                    transition.startFrame + transition.durationFrames <= scene.endFrameExcluded)
            }
        }
    }

    /** Take frame shown at every output frame; also proves there is neither hole nor overlap. */
    private fun takeReading(plan: RenderPlan): List<Int> = plan.scenes.flatMap { scene ->
        val shots = scene.shots.sortedBy { it.outStartFrame }
        assertEquals(scene.startFrame, shots.first().outStartFrame)
        assertEquals(scene.endFrameExcluded, shots.last().outEndFrameExcluded)
        shots.zipWithNext().forEach { (a, b) -> assertEquals(a.outEndFrameExcluded, b.outStartFrame) }
        shots.flatMap { shot ->
            assertEquals(shot.sourceOutFrame, shot.requiredSourceOutFrameExclusive())
            (shot.outStartFrame until shot.outEndFrameExcluded).map(shot::sourceFrameAtOutputFrame)
        }
    }

    private fun loadShippedPackages(work: File): List<LoadedTemplatePackage> {
        val assets = TestAssetLocator.projectFile("vitrine-video-app/src/main/assets")
        val music = File(work, "music")
        File(assets, "music").copyRecursively(music)
        // Same derived index as TemplatePackageRepository.ensureBeautyT4MusicLibrary.
        val index = JSONObject(File(music, "RESTAURATION-T1/1.0.0/library.json").readText())
        index.put("template_id", "BEAUTE-T4-ADAPTE").put("version", "1.0.0")
            .put("audio_profile", "beaute_t4_t1_music_cycle_v1")
        val tracks = index.getJSONArray("tracks")
        for (i in 0 until tracks.length()) tracks.getJSONObject(i)
            .put("vault_template_id", "RESTAURATION-T1").put("vault_version", "1.0.0")
        File(music, "BEAUTE-T4-ADAPTE/1.0.0").apply { mkdirs() }.resolve("library.json").writeText(index.toString())
        return File(assets, "packages").listFiles()!!.filter { it.extension == "zip" }.sorted()
            .map { TemplatePackageLoader.importZip(it, File(work, "installed"), music) }
    }
}
