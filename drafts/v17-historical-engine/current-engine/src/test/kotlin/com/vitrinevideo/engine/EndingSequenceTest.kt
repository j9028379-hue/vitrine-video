package com.vitrinevideo.engine

import com.vitrinevideo.engine.graphics.TextFieldResolver
import com.vitrinevideo.engine.graphics.TextMotionEvaluator
import com.vitrinevideo.engine.interpreter.ActiveScrims
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Every template, own montage: the answers of scene 4 follow each other and the contact closes. */
class EndingSequenceTest {
    private val expected = mapOf(
        "BEAUTE-T1-ADAPTE" to listOf("salon", "ville", "contact"),
        "BEAUTE-T2" to listOf("salon", "ville", "prix", "contact"),
        "BEAUTE-T4-ADAPTE" to listOf("salon", "contact"),
        "COMMERCE-T1" to listOf("nom", "quartier", "whatsapp"),
        "COMMERCE-T2" to listOf("nom", "quartier", "whatsapp"),
        "COMMERCE-T3" to listOf("prix", "nom", "quartier", "whatsapp"),
        "COMMERCE-T4" to listOf("commerce", "localisation", "whatsapp"),
        "RESTAURATION-T1" to listOf("prix", "quartier", "whatsapp"),
        "RESTAURATION-T2" to listOf("prix", "quartier", "whatsapp"),
        "RESTAURATION-T3" to listOf("prix", "quartier", "whatsapp"),
        "RESTAURATION-T5" to listOf("nom", "quartier", "whatsapp")
    )

    @Test
    fun answersFollowEachOtherAndContactIsLast() {
        val work = File.createTempFile("ending", "").apply { delete(); mkdirs() }
        try {
            val packages = loadShippedPackages(work)
            assertEquals(11, packages.size)
            for (pkg in packages) {
                val id = pkg.templateId
                val plan = pkg.renderPlan
                val overlay = plan.textOverlay!!
                val answers = pkg.formSpec.questions.associate { it.key to "  Réponse ${it.key} n° 1, ÀÇ  " }
                fun shown(frame: Int) = overlay.windows
                    .filter { frame in it.startFrame until it.endFrameExcluded }
                    .map { TextFieldResolver.resolveFieldText(it, overlay, answers) }
                val closing = plan.scenes.last().startFrame until plan.totalFrames
                val order = mutableListOf<String>()
                for (frame in closing) {
                    val keys = answers.keys.filter { key -> shown(frame).any { it.contains(answers.getValue(key).trim(), ignoreCase = true) } }
                    assertTrue("$id image $frame: $keys", keys.size <= 1)
                    keys.forEach { if (order.lastOrNull() != it) order += it }
                }
                assertEquals(id, expected.getValue(id), order)
                assertEquals(id, order.distinct(), order)
                assertTrue(id, order.last() in setOf("contact", "whatsapp"))

                for (window in overlay.windows.filter { it.startFrame >= closing.first && it.fieldKey in answers }) {
                    val length = window.endFrameExcluded - window.startFrame
                    val isContact = window.fieldKey in setOf("contact", "whatsapp")
                    assertTrue("$id ${window.fieldKey} $length", length >= if (isContact) 76 else 44)
                    val group = overlay.motionGroups.singleOrNull { it.id == window.motionGroupId } ?: continue
                    assertEquals(id, window.startFrame to window.endFrameExcluded, group.startFrame to group.endFrameExcluded)
                    val readable = (window.startFrame until window.endFrameExcluded).count {
                        (TextMotionEvaluator.evaluate(group, it, plan.width, plan.totalFrames)?.opacity ?: 0f) > 0.5f
                    }
                    assertTrue("$id ${window.fieldKey} $readable", readable >= 29)
                }
                if (id == "RESTAURATION-T1") overlay.windows.single { it.fieldKey == "nom" }.let {
                    assertEquals(56, it.overrideStyle!!.fontSizePx.toInt())
                    assertEquals(0 to 60, it.startFrame to it.endFrameExcluded)
                }
                if (id == "RESTAURATION-T1" || id == "RESTAURATION-T2") overlay.windows.filter { it.startFrame >= closing.first }
                    .forEach { assertEquals("$id ${it.fieldKey}", 1, ActiveScrims.at(overlay, it.startFrame + 1).size) }
            }
        } finally { work.deleteRecursively() }
    }
}
