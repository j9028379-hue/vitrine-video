package com.vitrinevideo.engine

import com.vitrinevideo.engine.capabilities.CapabilityId
import com.vitrinevideo.engine.interpreter.EngineeringSpecParser
import com.vitrinevideo.engine.interpreter.UniversalJsonInterpreter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.json.JSONObject

class SourcePlaybackSpeedTest {

    private fun engineeringSpec(speed: Double) = JSONObject().apply {
        put("spec_version", "1.2")
        put("gabarit", JSONObject().put("id", "BEAUTE-T1"))
        put("units", JSONObject().put("fps", 30).put("total_frames", 100))
        put("audio", JSONObject().put("include_capture_audio", false))
        put("scenes", org.json.JSONArray().put(JSONObject().put("id", "S1").put("frames", 100)))
        put("movements", org.json.JSONArray().put(JSONObject().apply {
            put("id", "beauty-zoom")
            put("nom", "zoom_in_lent")
            put("parametres", JSONObject().put("k_ratio", org.json.JSONArray().put(1.05).put(1.09)))
        }))
        put("plans", org.json.JSONArray().put(JSONObject().apply {
            put("id", "P10")
            put("scene", "S1")
            put("source_in_f", 10)
            put("source_out_f", 110)
            put("out_start_f", 0)
            put("out_end_f", 100)
            put("speed", speed)
            put("anchor", org.json.JSONArray().put(0.58).put(0.45))
            put("movement", "beauty-zoom")
        }))
    }

    @Test
    fun preservesSourceSpeedAndMapsOutputFramesToSourceFrames() {
        val plan = UniversalJsonInterpreter.parsePartitionJson(engineeringSpec(0.48).toString())
        val shot = plan.scenes.single().shots.single()

        assertEquals(0.48, shot.playbackSpeed, 0.0)
        assertEquals(10, shot.sourceFrameAtOutputFrame(0))
        assertEquals(10 + kotlin.math.floor(50 * 0.48).toInt(), shot.sourceFrameAtOutputFrame(50))
        assertEquals(10 + kotlin.math.floor(99 * 0.48).toInt(), shot.sourceFrameAtOutputFrame(99))
        assertEquals(58, shot.requiredSourceOutFrameExclusive())
        assertTrue(plan.requiredCapabilities.contains(CapabilityId.VIDEO_SOURCE_SPEED))
        assertEquals(100, plan.totalFrames)
        assertTrue(!plan.includeCaptureAudio)
        assertEquals(0.58, shot.viewport.cx, 0.0)
        assertEquals(0.45, shot.viewport.cy, 0.0)
        assertEquals(1.05, shot.motion.startScale, 0.0)
        assertEquals(1.09, shot.motion.endScale, 0.0)
    }

    @Test
    fun normalSpeedRetainsIdentitySourceMappingWithoutNewCapability() {
        val plan = UniversalJsonInterpreter.parsePartitionJson(engineeringSpec(1.0).toString())
        val shot = plan.scenes.single().shots.single()

        assertEquals(1.0, shot.playbackSpeed, 0.0)
        assertEquals(73, shot.sourceFrameAtOutputFrame(63))
        assertTrue(!plan.requiredCapabilities.contains(CapabilityId.VIDEO_SOURCE_SPEED))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsSpeedThatCannotFitDeclaredSourceWindow() {
        UniversalJsonInterpreter.parsePartitionJson(engineeringSpec(1.01).put("plans", org.json.JSONArray().put(
            JSONObject().apply {
                put("id", "P10")
                put("scene", "S1")
                put("source_in_f", 10)
                put("source_out_f", 20)
                put("out_start_f", 0)
                put("out_end_f", 100)
                put("speed", 1.01)
            }
        )).toString())
    }
}
