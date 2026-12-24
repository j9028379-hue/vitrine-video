package com.vitrinevideo.engine

import com.vitrinevideo.engine.interpreter.RenderPlan
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage
import com.vitrinevideo.engine.pkg.TemplatePackageLoader
import com.vitrinevideo.engine.rotation.InternalMontageRecipe
import com.vitrinevideo.engine.rotation.MontageProfileRegistry
import com.vitrinevideo.engine.rotation.TemplateMontageCompatibilityRegistry
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

/** The eleven shipped packages: twelve usable positions, each with the target's texts and cuts. */
class InternalRotationKeepsTargetPlanTest {
    @Test
    fun everyTemplateHasTwelvePositionsThatOnlyChangeFraming() {
        val work = File.createTempFile("rotation", "").apply { delete(); mkdirs() }
        try { verify(loadShippedPackages(work)) } finally { work.deleteRecursively() }
    }

    private fun verify(packages: List<LoadedTemplatePackage>) {
        assertEquals(11, packages.size)
        for (target in packages) {
            val registry = MontageProfileRegistry.fromPackages(
                packages, internalRecipes = InternalMontageRecipe.fromTargetVariants(target)
            )
            val answers = target.formSpec.questions.associate { it.key to "x" }
            val report = TemplateMontageCompatibilityRegistry(registry).evaluate(target.templateId, target, answers)
            assertEquals(target.templateId, "READY", report.status)
            assertEquals(target.templateId, 12, report.validProfiles.size)
            assertEquals((2..12).toList(), report.validProfiles.drop(1).map { it.recipePosition })
            val native = target.renderPlan
            for (profile in report.validProfiles) {
                val plan = profile.adaptedPlan
                assertEquals(native.templateId, plan.templateId)
                assertEquals(native.textOverlay, plan.textOverlay)
                assertEquals(native.transitions, plan.transitions)
                assertEquals(native.visualEffects, plan.visualEffects)
                assertEquals(native.totalFrames, plan.totalFrames)
                assertEquals(native.includeCaptureAudio, plan.includeCaptureAudio)
                assertEquals(timing(native), timing(plan))
            }
        }
    }

    private fun timing(plan: RenderPlan) = plan.scenes.map { scene ->
        listOf(scene.id, scene.startFrame, scene.endFrameExcluded) to scene.shots.map {
            listOf(it.outStartFrame, it.outEndFrameExcluded, it.sourceInFrame, it.sourceOutFrame, it.playbackSpeed)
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
