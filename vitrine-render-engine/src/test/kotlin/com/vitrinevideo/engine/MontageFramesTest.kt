package com.vitrinevideo.engine

import com.vitrinevideo.engine.interpreter.ActiveScrims
import com.vitrinevideo.engine.interpreter.MontageLook
import com.vitrinevideo.engine.interpreter.RenderPlan
import com.vitrinevideo.engine.interpreter.SourceCurve
import com.vitrinevideo.engine.video.GradeMeasure
import com.vitrinevideo.engine.video.MontageFrames
import com.vitrinevideo.engine.video.ShotCamera
import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Values computed with the original Restauration engines, read back from the shipped packages. */
class MontageFramesTest {
    private fun plans(check: (Map<String, RenderPlan>) -> Unit) {
        val work = File.createTempFile("frames", "").apply { delete(); mkdirs() }
        try {
            check(loadShippedPackages(work).associate { it.templateId to it.renderPlan })
        } finally { work.deleteRecursively() }
    }

    @Test
    fun everyMontageKeepsItsOwnTreatment() = plans { plans ->
        val looks = plans.filterValues { it.look != MontageLook.NONE }.mapValues { it.value.look }
        assertEquals(mapOf(
            "RESTAURATION-T1" to MontageLook.RESTAURATION_T1, "RESTAURATION-T2" to MontageLook.RESTAURATION_T2,
            "RESTAURATION-T3" to MontageLook.RESTAURATION_T3, "RESTAURATION-T5" to MontageLook.RESTAURATION_T5
        ), looks)
        assertEquals(810, plans.getValue("RESTAURATION-T5").stableTailStartFrame)
        for ((name, plan) in plans) for (frame in 0 until plan.totalFrames)
            assertTrue("$name $frame", ActiveScrims.at(plan.textOverlay, frame).size <= 3)
        for (name in listOf("RESTAURATION-T1", "RESTAURATION-T2")) {
            val plan = plans.getValue(name)
            val seen = (0 until plan.totalFrames).flatMap { ActiveScrims.at(plan.textOverlay, it) }.map { it.id }.toSet()
            println("$name voiles: $seen")
            assertEquals(name, plan.textOverlay!!.scrims.map { it.id }.toSet(), seen)
        }
    }

    @Test
    fun arrivingPicturesFollowTheOriginals() = plans { plans ->
        val t2 = plans.getValue("RESTAURATION-T2")
        val t2Pictures = MontageFrames.incomingByFrame(t2)
        assertEquals((174 until 180) + (414 until 420) + (624 until 630), t2Pictures.keys.toList())
        assertEquals(listOf("S2@0", "S3@0", "S4@0"), MontageFrames.requiredPictures(t2).map { it.key.uppercase() })
        // 5.79 s, 0.42 s: seconds of the contract, not rounded frames.
        assertEquals((174 / 30.0 - 5.79) / 0.42, MontageFrames.progress(t2.transitions[1], 174), 1e-6)

        val t3 = plans.getValue("RESTAURATION-T3")
        val t3Pictures = MontageFrames.incomingByFrame(t3)
        assertEquals((171 until 180) + (408 until 420) + (617 until 630), t3Pictures.keys.toList())
        assertEquals((0..8).toList(), (171 until 180).map { t3Pictures.getValue(it).sourceFrame - t3Pictures.getValue(171).sourceFrame })

        val t5 = plans.getValue("RESTAURATION-T5")
        assertEquals(listOf(183, 423, 633), MontageFrames.whips(t5).map { MontageFrames.whipArrival(t5, it).outputFrame })
    }

    @Test
    fun camerasFollowTheOriginalFormulas() = plans { plans ->
        val t2 = plans.getValue("RESTAURATION-T2")
        val shot = t2.scenes[0].shots.single()
        for (frame in listOf(0, 60, 179)) {
            val p = frame / 180.0
            val zoom = 1.015 + 0.055 * p
            val got = ShotCamera.at(t2, shot, frame, 1.0, 1.0)
            assertEquals(zoom, got.zoom.toDouble(), 1e-4)
            assertEquals((-0.12 + 0.22 * p) * 0.35 * (1 - 1 / zoom), got.panX.toDouble(), 1e-4)
        }
        val t3 = plans.getValue("RESTAURATION-T3")
        t3.scenes.forEach { scene ->
            assertEquals(1f, ShotCamera.at(t3, scene.shots.single(), scene.startFrame + 40, 1.0, 1.0).zoom, 0.0001f)
        }
    }

    @Test
    fun exposureIsMeasuredThenBounded() {
        val grey = GradeMeasure.sample(IntArray(100) { 0xFF4A4A4A.toInt() })
        val neutral = GradeMeasure.grade(listOf(grey, grey, grey))
        assertEquals(1.0f, neutral.red, 0.01f)
        val dark = GradeMeasure.grade(listOf(GradeMeasure.sample(IntArray(10) { 0xFF0A0A0A.toInt() })))
        assertEquals(1.18f, dark.green, 0.001f)
        val blue = GradeMeasure.grade(listOf(GradeMeasure.sample(IntArray(10) { 0xFF4040A0.toInt() })))
        assertEquals(0.94 / 1.06, (blue.blue / blue.red).toDouble(), 0.001)
    }

    @Test
    fun declaredCurvesKeepTheirKeys() {
        val curve = JSONArray("""[{"frame":0,"value":1},{"frame":7,"value":0.55},{"frame":14,"value":0.18}]""")
        listOf(0 to 1.0, 7 to 0.55, 14 to 0.18, 20 to 0.18).forEach { (frame, value) ->
            assertEquals(value, SourceCurve.valueAt(curve, frame, "sine_in"), 1e-9)
        }
    }

    @Test
    fun aPictureCutDoesNotCutTheVoice() {
        fun window(scene: String, from: Int, to: Int, start: Int, end: Int) =
            com.vitrinevideo.engine.audio.BeautyT1CaptureAudioComposer.VoiceWindow(scene, from, to, start, end)
        val joined = com.vitrinevideo.engine.audio.BeautyT1CaptureAudioComposer.joinContinuous(
            listOf(window("S1", 0, 87, 0, 100), window("S1", 87, 175, 100, 200), window("S1", 30, 60, 200, 230), window("S2", 60, 90, 230, 260))
        )
        assertEquals(listOf(window("S1", 0, 175, 0, 200), window("S1", 30, 60, 200, 230), window("S2", 60, 90, 230, 260)), joined)
    }
}
