package com.vitrinevideo.engine

import com.vitrinevideo.engine.graphics.TextFieldResolver
import com.vitrinevideo.engine.interpreter.RenderPlan
import com.vitrinevideo.engine.interpreter.TextDecorationSpec
import com.vitrinevideo.engine.interpreter.TextWindowSpec
import com.vitrinevideo.engine.rotation.AnswerSlotMaps
import com.vitrinevideo.engine.rotation.MontageProfile
import com.vitrinevideo.engine.rotation.MontageProfileRegistry
import com.vitrinevideo.engine.rotation.UniversalMontageAdapter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** A borrowed montage lends its structure, fonts, colours and transitions; never a word of its own. */
class BorrowedMontageCarriesNoTextTest {
    private val poison = "TEXTE-ETRANGER"

    @Test
    fun noWordOfTheOtherTemplateReachesTheVideo() {
        val work = File.createTempFile("borrowed", "").apply { delete(); mkdirs() }
        try {
            val packages = loadShippedPackages(work)
            val sources = MontageProfileRegistry.fromPackages(packages).profiles
            val maps = AnswerSlotMaps.parse(
                File(TestAssetLocator.projectFile("vitrine-render-engine/src/main/assets/rotation"),
                    "answer-slot-maps-1.0.0.json").readText()
            )
            var pairs = 0
            for (target in packages) {
                val keys = target.formSpec.questions.map { it.key }.distinct()
                val answers = keys.associateWith { "reponse$it" }
                val ownWords = words(target.renderPlan, answers)
                for (source in sources.filter { it.sourceStyleTemplateId != target.templateId }) {
                    val name = "${target.templateId} <- ${source.sourceStyleTemplateId}"
                    val map = maps.find(target.templateId, source.sourceStyleTemplateId)!!
                    fun adapt(from: MontageProfile) =
                        UniversalMontageAdapter.adapt(target.templateId, target, answers, from, map)

                    val clean = adapt(source)
                    assertTrue("$name ${clean.compatibilityReport.reasons}", clean.compatibilityReport.compatible)
                    val extra = words(clean.adaptedPlan, answers) - ownWords
                    assertEquals("$name ajoute des mots", emptySet<String>(), extra)

                    // Every place where the other file could hold a text is filled with a foreign one.
                    val dirty = adapt(contaminated(source))
                    assertTrue(name, dirty.compatibilityReport.compatible)
                    assertEquals(name, clean.adaptedPlan, dirty.adaptedPlan)
                    assertTrue(name, !dirty.adaptedPlan.toString().contains(poison))
                    assertTrue(name, !dirty.compatibilityReport.toString().contains(poison))

                    // The lock refuses each kind of foreign wording on its own.
                    val overlay = clean.adaptedPlan.textOverlay!!
                    assertEquals(name, null, map.foreignWording(overlay))
                    val changes = listOf<(TextWindowSpec) -> TextWindowSpec>(
                        { it.copy(fieldKey = poison) }, { it.copy(templateLines = listOf(poison)) },
                        { it.copy(whiteTextTemplate = poison) }, { it.copy(accentTextTemplate = poison) },
                        { it.copy(conditionTextTemplate = poison) }, { it.copy(textKind = "prix") },
                        { it.copy(editorialVariants = mapOf("A" to poison)) }
                    )
                    for (change in changes) assertNotNull(name, map.foreignWording(
                        overlay.copy(windows = overlay.windows.dropLast(1) + change(overlay.windows.last()))))
                    assertNotNull(name, map.foreignWording(overlay.copy(fieldBindings = overlay.fieldBindings + (poison to listOf(poison)))))
                    assertNotNull(name, map.foreignWording(overlay.copy(decorations = listOf(
                        TextDecorationSpec(poison, 0, 1, 0.0, 0.0, 1.0, 1.0, "#FFFFFF")))))
                    pairs++
                }
            }
            assertEquals(110, pairs)
        } finally { work.deleteRecursively() }
    }

    private fun words(plan: RenderPlan, answers: Map<String, String>): Set<String> = plan.textOverlay!!.let { overlay ->
        overlay.windows.flatMap {
            (TextFieldResolver.resolveFieldText(it, overlay, answers) + "\n" + it.conditionTextTemplate.orEmpty())
                .lowercase().split(Regex("\\s+"))
        }.filter { it.isNotBlank() }.toSet() + answers.values.map { it.lowercase() }
    }

    private fun contaminated(source: MontageProfile): MontageProfile {
        val plan = source.sourcePlan
        val overlay = plan.textOverlay!!
        return source.copy(
            sourceForm = source.sourceForm.copy(questions = source.sourceForm.questions.map { it.copy(example = poison) }),
            sourcePlan = plan.copy(
                statusLabel = poison,
                sourcePlanJson = "{\"texte\":\"$poison\"}",
                scenes = plan.scenes.map { it.copy(role = poison) },
                textOverlay = overlay.copy(
                    fieldBindings = overlay.fieldBindings + (poison to listOf(poison)),
                    maxLinesByField = overlay.maxLinesByField + (poison to 1),
                    windows = overlay.windows.map {
                        it.copy(
                            fieldKey = poison, templateLines = listOf(poison), whiteTextTemplate = poison,
                            accentTextTemplate = poison, conditionTextTemplate = poison, textKind = poison,
                            editorialVariants = mapOf("A" to poison), pricePrefixWhenAbsent = poison,
                            appendCurrencyWhenAbsent = poison, joinSeparator = poison
                        )
                    },
                    decorations = listOf(TextDecorationSpec(poison, 0, 1, 0.0, 0.0, 1.0, 1.0, "#FFFFFF"))
                )
            )
        )
    }
}
