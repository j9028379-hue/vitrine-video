package com.vitrinevideo.engine

import com.vitrinevideo.engine.interpreter.LayeredMontageParser
import com.vitrinevideo.engine.timeline.LayeredTimelineScheduler
import com.vitrinevideo.engine.video.LayeredFrameGeometryEvaluator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LayeredTimelineSchedulerTest {
    private fun spec() = LayeredMontageParser.parse(
        javaClass.getResourceAsStream("/beauty-t2/official-plan.json")!!
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
    )

    @Test
    fun schedulesAllTwentyThreeLayersWithoutSerializingOverlaps() {
        val schedule = LayeredTimelineScheduler.schedule(spec())
        assertEquals(18, schedule.lanes.first().size)
        assertEquals(23, schedule.layerCount)
        assertEquals(3, schedule.maximumConcurrentLayers)
        assertEquals(900, schedule.totalFrames)
        assertTrue(schedule.lanes.flatten().none { it.selectedReuse })
        assertTrue(schedule.lanes.flatten().all { layer ->
            layer.sourceStartFrame >= 0 && layer.sourceEndFrameExclusive > layer.sourceStartFrame &&
                layer.outputStartFrame < layer.outputEndFrameExclusive
        })
        val overlapped = schedule.lanes.flatten().filter { it.segmentId == "geste-en-cadres" }
        assertEquals(3, overlapped.size)
        assertEquals(3, overlapped.map { it.lane }.distinct().size)
    }

    @Test
    fun rectKeyframesPanZoomAndAllSevenImpactsAreEvaluatedOnTheirDeclaredFrames() {
        val schedule = LayeredTimelineScheduler.schedule(spec())
        val panel = schedule.lanes.flatten().single { it.segmentId == "geste-en-cadres" && it.layerId.endsWith("#1") }
        val initial = LayeredFrameGeometryEvaluator.evaluate(panel, 0, 30, 720, 1280)
        assertEquals(728.0, initial.x, 0.00001)
        val moved = LayeredFrameGeometryEvaluator.evaluate(panel, 5, 30, 720, 1280)
        assertEquals(302.0, moved.x, 0.00001)
        assertEquals(418.0, moved.width, 0.00001)
        assertEquals(1.0360480841472577, moved.zoom, 0.00001)

        val closing = schedule.lanes.first().single { it.segmentId == "resultat-dos" }
        assertEquals(0, LayeredFrameGeometryEvaluator.localFrameAtPresentationTimeUs(closing, 581L * 1_000_000L / 30L, 30))
        assertEquals(6, LayeredFrameGeometryEvaluator.localFrameAtPresentationTimeUs(closing, 587L * 1_000_000L / 30L, 30))
        val impactAt = LayeredFrameGeometryEvaluator.evaluate(closing, 0, 30, 720, 1280, schedule.impacts, applyImpact = true)
        assertEquals(0.25, impactAt.impactPower, 0.00001)
        assertEquals(0.50, impactAt.impactPivotX, 0.00001)
        val after = LayeredFrameGeometryEvaluator.evaluate(closing, 6, 30, 720, 1280, schedule.impacts, applyImpact = true)
        assertEquals(0.0, after.impactPower, 0.00001)
    }

    @Test
    fun reuseChoiceChangesOnlyS3SourceBindingAndKeepsEveryFrameTransform() {
        val original = LayeredTimelineScheduler.schedule(spec(), reuseS3FromS2 = false)
        val reused = LayeredTimelineScheduler.schedule(spec(), reuseS3FromS2 = true)
        assertEquals(23, reused.layerCount)
        assertTrue(reused.selectedS3FromS2)
        val originalS3 = original.lanes.flatten().filter { it.sourceSceneId == "S3" }
        val reusedS3 = reused.lanes.flatten().filter { it.selectedReuse }
        assertEquals(6, originalS3.size)
        assertEquals(originalS3.size, reusedS3.size)
        assertTrue(reusedS3.all { it.sourceSceneId == "S2" })
        for (actual in reusedS3) {
            val sourceLayer = spec().segments.single { it.id == actual.segmentId }
                .layers.single { it.id == actual.layerId }
            val declared = requireNotNull(sourceLayer.reuseVariant)
            assertEquals(declared.sourceStartFrame, actual.sourceStartFrame)
            assertEquals(declared.sourceRate, actual.sourceRate, 0.00001)
            assertEquals(declared.anchorX, actual.anchorX, 0.00001)
            assertEquals(declared.anchorY, actual.anchorY, 0.00001)
            assertEquals(declared.zoomStart, actual.zoomStart, 0.00001)
            assertEquals(declared.zoomEnd, actual.zoomEnd, 0.00001)
            assertEquals(sourceLayer.rectKeyframes, actual.rectKeyframes)
        }
        assertFalse(reusedS3.any { it.sourceSceneId == "S3" })
    }
}
