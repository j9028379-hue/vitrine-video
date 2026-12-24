package com.vitrinevideo.engine

import com.vitrinevideo.engine.graphics.TextFieldResolver
import com.vitrinevideo.engine.graphics.TextMotionEvaluator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Beauté T2 and T4, own montage: the answers of scene 4 follow each other and the contact closes. */
class BeautyEndingSequenceTest {
    @Test
    fun answersFollowEachOtherAndContactIsLast() {
        val work = File.createTempFile("ending", "").apply { delete(); mkdirs() }
        try {
            val packages = loadShippedPackages(work).associateBy { it.templateId }
            for ((id, order) in mapOf(
                "BEAUTE-T2" to listOf("salon", "ville", "prix", "contact"),
                "BEAUTE-T4-ADAPTE" to listOf("salon", "contact")
            )) {
                val pkg = packages.getValue(id)
                val plan = pkg.renderPlan
                val overlay = plan.textOverlay!!
                val answers = pkg.formSpec.questions.associate { it.key to "  Réponse ${it.key} n° 1, ÀÇ  " }
                val closing = overlay.windows.filter { it.endFrameExcluded > plan.scenes.last().startFrame }
                assertEquals(id, order, closing.map { it.fieldKey })
                closing.zipWithNext().forEach { (a, b) -> assertTrue(id, a.endFrameExcluded <= b.startFrame) }
                assertTrue(id, closing.first().startFrame >= plan.scenes.last().startFrame)
                assertTrue(id, closing.last().endFrameExcluded - closing.last().startFrame >= 90)
                assertEquals(id, 66.0, closing.last().overrideStyle!!.fontSizePx, 0.0)
                for (window in closing) {
                    assertEquals(id, answers.getValue(window.fieldKey).trim(),
                        TextFieldResolver.resolveFieldText(window, overlay, answers).removePrefix("WhatsApp\n"))
                    val group = overlay.motionGroups.single { it.id == window.motionGroupId }
                    assertEquals(id, window.startFrame to window.endFrameExcluded, group.startFrame to group.endFrameExcluded)
                    val visible = (window.startFrame until window.endFrameExcluded).count {
                        (TextMotionEvaluator.evaluate(group, it, plan.width, plan.totalFrames)?.opacity ?: 0f) > 0.95f
                    }
                    assertTrue("$id ${window.fieldKey} $visible", visible >= 30)
                }
            }
        } finally { work.deleteRecursively() }
    }
}
