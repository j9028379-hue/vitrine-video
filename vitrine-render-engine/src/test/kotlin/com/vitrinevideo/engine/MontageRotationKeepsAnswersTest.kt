package com.vitrinevideo.engine

import com.vitrinevideo.engine.graphics.TextFieldResolver
import com.vitrinevideo.engine.graphics.TextMotionEvaluator
import com.vitrinevideo.engine.graphics.WaveCurveEvaluator
import com.vitrinevideo.engine.interpreter.RenderPlan
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage
import com.vitrinevideo.engine.pkg.TemplatePackageLoader
import com.vitrinevideo.engine.rotation.AnswerSlotMaps
import com.vitrinevideo.engine.rotation.MontageProfile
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
            AnswerSlotMapGenerator.split(listOf("salon", "ville", "contact", "prix"))
        )
        assertEquals(
            listOf("nom", "produit", "prix") to listOf("quartier", "accroche", "whatsapp"),
            AnswerSlotMapGenerator.split(listOf("nom", "produit", "prix", "whatsapp", "quartier", "accroche"))
        )
    }

    private fun verify(packages: List<LoadedTemplatePackage>) {
        assertEquals(11, packages.size)
        val sources = MontageProfileRegistry.fromPackages(packages).profiles
        val file = File(TestAssetLocator.projectFile("vitrine-render-engine/src/main/assets/rotation"), "answer-slot-maps-1.0.0.json")
        val writing = System.getenv("WRITE_SLOT_MAPS") == "1"
        val delivered = if (writing) null else AnswerSlotMaps.parse(file.readText())
        // The desktop JSON library forgets the order of the questions, Android keeps it: compare in the delivered order.
        fun questions(target: LoadedTemplatePackage, montage: String): List<String> {
            val keys = target.formSpec.questions.map { it.key }.distinct()
            return delivered?.find(target.templateId, montage)?.answerKeys?.takeIf { it.toSet() == keys.toSet() } ?: keys
        }
        val generated = AnswerSlotMapGenerator.toJson(packages.flatMap { target ->
            sources.filter { it.sourceStyleTemplateId != target.templateId }.map { montage ->
                AnswerSlotMapGenerator.generate(
                    target.templateId, questions(target, montage.sourceStyleTemplateId), target.renderPlan,
                    montage.sourceStyleTemplateId, montage.sourcePlan, montage.sourcePlanHash
                )
            }
        })
        if (writing) file.writeText(generated)
        assertEquals("Le mappage livré doit être celui préparé pour ces paquets", generated, file.readText())
        val maps = AnswerSlotMaps.parse(file.readText())
        for (target in packages) {
            val registry = MontageProfileRegistry.fromPackages(
                packages, internalRecipes = InternalMontageRecipe.fromTargetVariants(target)
            )
            val keys = target.formSpec.questions.map { it.key }
            val answers = keys.associateWith { "x" }
            val report = TemplateMontageCompatibilityRegistry(registry, maps).evaluate(target.templateId, target, answers)
            assertEquals(target.templateId, "READY", report.status)
            assertEquals(target.templateId, 12, report.validProfiles.size)
            assertEquals(target.templateId, report.validProfiles.first().sourceStyleTemplateId)
            val native = target.renderPlan
            var borrowed = 0
            for (profile in report.validProfiles) {
                val plan = profile.adaptedPlan
                val name = "${target.templateId} <- ${profile.sourceStyleTemplateId} ${profile.recipePosition}"
                val hidden = AnswerSlotMapGenerator.NOT_SHOWN[target.templateId].orEmpty()
                val overlay = plan.textOverlay!!
                val written = overlay.windows.joinToString("\n") {
                    TextFieldResolver.resolveFieldText(it, overlay, keys.associateWith { key -> "valeur-$key" }) + it.conditionTextTemplate.orEmpty()
                }
                hidden.forEach { assertTrue("$name montre $it", !written.contains(it, ignoreCase = true)) }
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
                    val ordered = maps.find(target.templateId, profile.sourceStyleTemplateId)!!.answerKeys
                    verifyBorrowed(name, ordered - hidden.toSet(), plan, sources.single { it.sourceStyleTemplateId == profile.sourceStyleTemplateId })
                }
            }
            assertTrue(target.templateId, borrowed >= 7)
        }
    }

    private fun verifyBorrowed(name: String, keys: List<String>, plan: RenderPlan, montage: MontageProfile) {
        val overlay = plan.textOverlay!!
        assertEquals(name, keys.toSet(), overlay.windows.map { it.fieldKey }.toSet())
        // The borrowed montage keeps its own fonts, and they exist in its own package.
        val own = montage.sourcePlan.textOverlay!!
        assertEquals(name, own.fontRelativePath, overlay.fontRelativePath)
        assertEquals(name, own.fontFamily, overlay.fontFamily)
        assertEquals(name, own.extraFontPaths, overlay.extraFontPaths)
        (listOf(overlay.fontRelativePath) + overlay.extraFontPaths.values + overlay.windows.mapNotNull { it.fontRelativePath })
            .filter { it.isNotBlank() }.forEach { assertTrue("$name $it", File(montage.sourcePackageDir, it).isFile) }
        val closing = AnswerSlotMapGenerator.split(keys).second
        assertEquals(name, closing, overlay.windows.filter { it.startFrame >= plan.scenes.last().startFrame }.map { it.fieldKey })
        assertEquals(name, closing.last(), overlay.windows.last().fieldKey)
        overlay.windows.zipWithNext().forEach { (a, b) -> assertTrue("$name deux textes ensemble", a.endFrameExcluded < b.startFrame) }
        overlay.windows.takeLast(closing.size).zipWithNext().forEach { (a, b) ->
            assertTrue("$name enchaînement ${b.startFrame - a.startFrame}", b.startFrame - a.startFrame >= 70)
        }
        val contact = overlay.windows.last()
        assertTrue("$name contact", contact.endFrameExcluded - contact.startFrame >= 98 && contact.overrideStyle!!.fontSizePx >= 66.0)
        for (window in overlay.windows) {
            assertTrue(name, window.startFrame >= 0 && window.endFrameExcluded <= plan.totalFrames)
            val style = window.overrideStyle!!
            val (above, below) = AnswerSlotMapGenerator.extent(style.fontSizePx, window.maxLines!!)
            assertTrue(name, window.customY!! - above >= AnswerSlotMapGenerator.SAFE_TOP - 0.2)
            assertTrue(name, window.customY!! + below <= AnswerSlotMapGenerator.SAFE_BOTTOM + 0.2)
            window.leftXPx?.let { assertTrue(name, it >= 30.0 && it + style.maxWidthPx <= 690.0) }
            window.centerX?.let { assertTrue(name, it - style.maxWidthPx / 2 >= 30.0 && it + style.maxWidthPx / 2 <= 690.0) }
            // Fully visible long enough to be read, entry and exit animations included.
            val group = overlay.motionGroups.firstOrNull { it.id == window.motionGroupId }
            val visible = (window.startFrame until window.endFrameExcluded).count { frame ->
                (if (group != null) TextMotionEvaluator.evaluate(group, frame, plan.width, plan.totalFrames)?.opacity ?: 0f
                else WaveCurveEvaluator.evaluateLineAlpha(window, overlay, frame)) > 0.95f
            }
            assertTrue("$name ${window.fieldKey} visible $visible", visible >= 30)
            val shown = TextFieldResolver.resolveFieldText(window, overlay, keys.associateWith { "valeur-$it" })
            assertTrue("$name ${window.fieldKey}", shown.contains("valeur-${window.fieldKey}", ignoreCase = true))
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
}

/** Every package shipped in the app, with its local music, installed in [work]. */
internal fun loadShippedPackages(work: File): List<LoadedTemplatePackage> {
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
