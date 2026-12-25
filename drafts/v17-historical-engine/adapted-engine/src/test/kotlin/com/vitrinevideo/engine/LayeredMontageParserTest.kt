package com.vitrinevideo.engine

import com.vitrinevideo.engine.interpreter.LayeredMontageParser
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LayeredMontageParserTest {
    private fun officialPlan(): String =
        javaClass.getResourceAsStream("/beauty-t2/official-plan.json")!!
            .bufferedReader(Charsets.UTF_8).use { it.readText() }

    @Test
    fun sourcePlanConvertsLosslesslyToTypedLayeredTimeline() {
        val raw = officialPlan()
        val spec = LayeredMontageParser.parse(raw)
        assertEquals("COIFFURE-T2", spec.sourceTemplateId)
        assertEquals("2.0.0-revue.4", spec.revision)
        assertEquals(720, spec.width)
        assertEquals(1280, spec.height)
        assertEquals(30, spec.fps)
        assertEquals(900, spec.totalFrames)
        assertEquals(mapOf("S1" to 180, "S2" to 210, "S3" to 210, "S4" to 210), spec.sourceSceneFrames)
        assertEquals(18, spec.segments.size)
        assertEquals(23, spec.layerCount)
        assertEquals(7, spec.impacts.size)
        assertEquals("a4bcb1974da1bebb095a4e4b8b9edbbb7f3a889bf2adc7ad75a51afbe212054d", spec.sourceSha256)
        assertTrue(spec.sourceJson.contains("\"schema\": \"vv.coiffure.plan/3\""))
        assertEquals(listOf(0, 24, 61, 115, 147, 192, 221, 274, 347, 389, 447, 492, 581, 631, 670, 721, 766, 817), spec.segments.map { it.outputStartFrame })
        assertEquals(900, spec.segments.last().outputEndFrameExclusive)
        assertEquals(listOf("detail-plein-cadre", "detail-raies", "detail-pointes"), spec.detailReviewSegmentIds)

        val frameComposition = spec.segments.single { it.id == "geste-en-cadres" }
        assertEquals(3, frameComposition.layers.size)
        val firstS3 = frameComposition.layers[1]
        assertEquals("S3", firstS3.sourceSceneId)
        assertEquals(17, firstS3.activeStartFrame)
        assertEquals(73, firstS3.activeEndFrameExclusive)
        assertEquals(3, firstS3.rectKeyframes.size)
        assertEquals("S2", firstS3.reuseVariant?.sourceSceneId)
        assertEquals(149, firstS3.reuseVariant?.sourceStartFrame)
        val panReuse = frameComposition.layers[2].reuseVariant
        assertNotNull(panReuse)
        assertEquals(57, panReuse!!.pan?.frame)
        assertEquals(5, frameComposition.layers[2].rectKeyframes.size)

        val effect = spec.impacts.single { it.atFrame == 581 }
        assertEquals(6, effect.afterFrames)
        assertEquals(0.25, effect.power, 0.00001)
        assertEquals(0.5, effect.pivotX, 0.00001)
    }

    @Test
    fun sourceParserRejectsUnknownLayerOperationInsteadOfDroppingIt() {
        val root = JSONObject(officialPlan())
        root.getJSONArray("shots").getJSONObject(0).getJSONArray("layers")
            .getJSONObject(0).put("blend_mode", "screen")
        val failure = runCatching { LayeredMontageParser.parse(root) }.exceptionOrNull()
        assertNotNull(failure)
        assertTrue(failure!!.message.orEmpty().contains("Propriétés de couche non prises en charge"))
    }

    @Test
    fun parserDoesNotConvertAFieldToAnImplicitVisualDefault() {
        val root = JSONObject(officialPlan())
        root.getJSONArray("shots").getJSONObject(0).getJSONArray("layers")
            .getJSONObject(0).remove("anchor")
        val failure = runCatching { LayeredMontageParser.parse(root) }.exceptionOrNull()
        assertNotNull(failure)
        assertFalse(failure!!.message.isNullOrBlank())
    }
}
