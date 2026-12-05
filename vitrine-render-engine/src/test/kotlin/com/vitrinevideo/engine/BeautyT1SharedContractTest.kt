package com.vitrinevideo.engine

import com.vitrinevideo.engine.interpreter.MotionEasing
import com.vitrinevideo.engine.interpreter.UniversalJsonInterpreter
import com.vitrinevideo.engine.interpreter.TransitionType
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.zip.ZipFile

/** Verifies the derived package through the same generic interpreter used by production. */
class BeautyT1SharedContractTest {
    private fun packageZip() = TestAssetLocator.packageZip("BEAUTE-T1-1.0.1.zip")

    @Test
    fun generatedCommonContractRetainsShotWindowsSpeedsTransitionsAndTextComposition() {
        ZipFile(packageZip()).use { zip ->
            val entry = zip.getEntry("templates/beauty/beauty-t1/montage/contrat-candidat.json")
                ?: error("Derived common runtime contract missing from package")
            val raw = zip.getInputStream(entry).bufferedReader(Charsets.UTF_8).use { it.readText() }
            val contract = JSONObject(raw)
            assertEquals("BEAUTE-T1", contract.getString("template_id"))
            assertEquals(12, contract.getJSONArray("plans").length())
            assertEquals(11, contract.getJSONArray("raccords").length())
            assertEquals(24, contract.getJSONArray("calques").length())

            // This is deliberately the public generic route; no Beauty-specific parser is called.
            val plan = UniversalJsonInterpreter.parsePartitionJson(raw)
            assertEquals("BEAUTE-T1", plan.templateId)
            assertEquals("1.0.1", plan.version)
            assertEquals(listOf("S1", "S2", "S3", "S4"), plan.scenes.map { it.id })
            assertEquals(listOf(6_000_000L, 7_000_000L, 7_000_000L, 7_000_000L), plan.scenes.map { it.minCaptureDurationUs })
            assertEquals((1..12).map { "P%02d".format(it) }, plan.scenes.flatMap { it.shots }.map { it.shotId })
            assertEquals(listOf(0.48, 0.46, 0.73), plan.scenes.flatMap { it.shots }.takeLast(3).map { it.playbackSpeed })
            val p10 = plan.scenes.flatMap { it.shots }.first { it.shotId == "P10" }
            assertEquals(156, p10.sourceInFrame)
            assertEquals(202, p10.sourceOutFrame)
            assertEquals("smoothstep", p10.motion.easing)
            assertTrue(plan.requiredCapabilities.any { it.name == "VIDEO_SOURCE_SPEED" })

            assertEquals(listOf(
                "split_slide", "iris_vert", "cut_geste", "cut_geste", "match_outil", "cut_geste",
                "iris_vert", "match_profil", "ui_push", "cut_geste", "rail_vert"
            ), plan.transitions.map { it.motifId })
            assertEquals(TransitionType.SPLIT_SLIDE, plan.transitions.first().type)
            assertEquals(33, plan.transitions.first().startFrame)
            assertEquals(TransitionType.RADIAL_IRIS, plan.transitions.first { it.motifId == "iris_vert" }.type)
            assertEquals(TransitionType.DIAGONAL_PUSH, plan.transitions.first { it.motifId == "ui_push" }.type)
            assertTrue(plan.transitions.filter { it.durationFrames == 0 }.all { it.type == TransitionType.CUT })
            assertEquals(listOf(555.0 / 720.0, 211.0 / 1280.0, 720.0 / 1280.0),
                plan.transitions.first { it.motifId == "iris_vert" }.geometryParameters)

            val overlay = requireNotNull(plan.textOverlay)
            assertEquals(listOf("service"), overlay.fieldBindings["geste"])
            assertEquals(listOf("ville", "prix"), overlay.fieldBindings["location_price"])
            assertEquals("templates/beauty/beauty-t1/assets/fonts/DMSerifDisplay-Regular.ttf", overlay.fontRelativePath)
            assertEquals(24, overlay.motionGroups.size)
            assertEquals(3, overlay.decorations.size)
            assertEquals("horizontal_mask_reveal", overlay.motionGroups.first().motionName)
        }
    }

    @Test
    fun sharedEasingEvaluatorDistinguishesDeclaredCurvesAndRejectsUnknownCurve() {
        assertEquals(0.25, MotionEasing.apply("linear", 0.25), 0.000001)
        assertEquals(0.15625, MotionEasing.apply("smoothstep", 0.25), 0.000001)
        assertTrue(kotlin.math.abs(MotionEasing.apply("easeInOutSine", 0.25) - 0.25) > 0.02)
        val failure = runCatching { MotionEasing.apply("beauty_magic_ease", 0.5) }.exceptionOrNull()
        assertTrue(failure is IllegalArgumentException)
    }
}
