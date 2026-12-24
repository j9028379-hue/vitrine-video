package com.vitrinevideo.engine.video

import com.vitrinevideo.engine.interpreter.CutSegmentSpec
import com.vitrinevideo.engine.interpreter.EffectCurveEvaluator
import com.vitrinevideo.engine.interpreter.EffectKind
import com.vitrinevideo.engine.interpreter.EffectStage
import com.vitrinevideo.engine.interpreter.MontageLook
import com.vitrinevideo.engine.interpreter.MotionEasing
import com.vitrinevideo.engine.interpreter.NamedTransitionShape
import com.vitrinevideo.engine.interpreter.RenderPlan
import com.vitrinevideo.engine.interpreter.TransitionSpec
import com.vitrinevideo.engine.interpreter.VisualEffectSpec
import kotlin.math.max

/** Crop of one output frame inside its take: zoom, normalized travel and angle. */
data class ShotTransform(val zoom: Float, val panX: Float, val panY: Float, val angleDeg: Float)

/** Camera path of a shot, the same for the live take and for a picture read ahead of a cut. */
object ShotCamera {
    /** [aspectX]/[aspectY]: share of the source covered by the output format before any zoom. */
    fun at(plan: RenderPlan, shot: CutSegmentSpec, frame: Int, aspectX: Double, aspectY: Double): ShotTransform {
        val m = shot.motion
        val len = max(1, shot.outEndFrameExcluded - shot.outStartFrame - 1)
        val raw = ((frame - shot.outStartFrame).toDouble() / len / m.holdAfter).coerceIn(0.0, 1.0)
        val t = MotionEasing.apply(m.easing, raw)
        val accent = plan.cutImpacts.firstOrNull { frame in it.startFrame until it.endFrameExcluded }
        val declaredZoom = accent?.let { 1.0 + it.zoomExtra * it.intensityAt(frame) }
            ?: plan.visualEffects.firstOrNull {
                it.kind == EffectKind.ZOOM && it.stage == EffectStage.COMPOSITE &&
                    frame in it.startFrame until it.endFrameExcluded && !MontageFrames.isAccentCopy(plan, it)
            }?.let { EffectCurveEvaluator.rampAt(it.zoom, frame, it.startFrame, it.endFrameExcluded) }
        val still = m.type == "none"
        val shotScale = if (still) shot.viewport.zoom
            else (m.startScale + (m.endScale - m.startScale) * t) * shot.viewport.zoom
        val followsPath = shot.viewportKeyframes.isNotEmpty()
        val scale = if (followsPath) {
            val declared = declaredZoom ?: 1.0
            minOf(declared, shot.maxZoom.takeIf { it > 0.0 } ?: declared) * shot.viewport.zoom
        } else shotScale * (declaredZoom ?: 1.0)
        val x = m.startPanX + (m.endPanX - m.startPanX) * t
        val y = m.startPanY + (m.endPanY - m.startPanY) * t
        val panX: Double
        val panY: Double
        when {
            still -> { panX = 0.0; panY = 0.0 }
            m.panOfMargin > 0.0 -> {
                panX = x * m.panOfMargin * (1.0 - aspectX / scale)
                panY = y * m.panOfMargin * (1.0 - aspectY / scale)
            }
            else -> { panX = x / plan.width * aspectX; panY = y / plan.height * aspectY }
        }
        return ShotTransform(
            zoom = scale.toFloat(),
            panX = if (followsPath) (EffectCurveEvaluator.viewportCxAt(shot.viewportKeyframes, t) - 0.5).toFloat() else panX.toFloat(),
            panY = panY.toFloat(),
            angleDeg = if (still) 0f else (m.startAngleDeg + (m.endAngleDeg - m.startAngleDeg) * t).toFloat()
        )
    }

    fun aspect(inputWidth: Int, inputHeight: Int, outWidth: Int, outHeight: Int): Pair<Float, Float> {
        val input = inputWidth.toFloat() / max(1, inputHeight)
        val output = outWidth.toFloat() / max(1, outHeight)
        return when {
            input > output -> (output / input) to 1f
            input < output -> 1f to (input / output)
            else -> 1f to 1f
        }
    }
}

/** A picture of the next scene that must be on screen before the decoder has reached it. */
data class IncomingPicture(val sceneId: String, val sourceFrame: Int, val outputFrame: Int) {
    val key: String get() = "$sceneId@$sourceFrame"
}

/** Which picture each output frame of a montage needs, and which renderer draws each transition. */
object MontageFrames {
    /** Source families whose second layer is the next scene when the event ends on a cut. */
    private val crossSceneFamilies = setOf("R4_ORANGE_FLASH", "R4_KALEIDOSCOPE_MOSAIC", "R4_RADIAL_BLUR")

    /** T01-T06 and the T5 whip work on the finished picture: they are not drawn by the scene shader. */
    fun isMontageTransition(transition: TransitionSpec): Boolean =
        transition.slideWhip || NamedTransitionShape.fromFamily(transition.sourceFamily) != null

    /** False when the scene shader alone gives the finished picture. */
    fun needsFinishedPicturePass(plan: RenderPlan): Boolean =
        plan.look != MontageLook.NONE || plan.stableTailStartFrame != null || plan.cutImpacts.isNotEmpty() ||
            plan.textOverlay?.scrims.orEmpty().isNotEmpty() ||
            plan.transitions.any { it.sourceFamily == BACKGROUND_FADE || NamedTransitionShape.fromFamily(it.sourceFamily) != null }

    const val BACKGROUND_FADE = "R4_BACKGROUND_FADE_TO_BLACK"

    /** ZOOM, VEIL and BLURRED_OVERLAY entries a contract derives from an accent it also declares whole. */
    fun isAccentCopy(plan: RenderPlan, effect: VisualEffectSpec): Boolean =
        effect.kind in setOf(EffectKind.ZOOM, EffectKind.VEIL, EffectKind.BLURRED_OVERLAY) &&
            plan.cutImpacts.any { it.startFrame == effect.startFrame }

    /** First frame of the next scene when [transition] leads to it; null inside a single scene. */
    fun cutOf(plan: RenderPlan, transition: TransitionSpec): Int? {
        val end = transition.startFrame + transition.durationFrames
        return plan.scenes.map { it.startFrame }.firstOrNull { it > transition.startFrame && it <= end }
    }

    fun isCrossScene(plan: RenderPlan, transition: TransitionSpec): Boolean =
        transition.sourceFamily in crossSceneFamilies && cutOf(plan, transition) != null

    /** Position of a named transition, in the declared seconds and not in rounded frames. */
    fun progress(transition: TransitionSpec, frame: Int): Double {
        val length = transition.exactDurationFrames.takeIf { it > 0.0 } ?: transition.durationFrames.toDouble()
        return ((frame - transition.startFrame + transition.exactLeadFrames) / length).coerceIn(0.0, 1.0)
    }

    /** Output frame -> picture of the next scene to show there. */
    fun incomingByFrame(plan: RenderPlan): Map<Int, IncomingPicture> {
        val result = sortedMapOf<Int, IncomingPicture>()
        for (transition in plan.transitions) {
            val cut = cutOf(plan, transition) ?: continue
            val frames = transition.startFrame until cut
            when {
                // The arriving scene waits on its first picture until the cut.
                NamedTransitionShape.fromFamily(transition.sourceFamily) != null ->
                    frames.forEach { result[it] = picture(plan, cut) }
                // The arriving scene already plays from its first picture during the event.
                isCrossScene(plan, transition) ->
                    frames.forEach { result[it] = picture(plan, cut + it - transition.startFrame) }
            }
        }
        return result
    }

    /** The whip joins two still, finished pictures: its first frame and its last one. */
    fun whipArrival(plan: RenderPlan, transition: TransitionSpec): IncomingPicture =
        picture(plan, transition.startFrame + transition.durationFrames - 1)

    fun whips(plan: RenderPlan): List<TransitionSpec> = plan.transitions.filter { it.slideWhip && it.durationFrames > 1 }

    fun requiredPictures(plan: RenderPlan): List<IncomingPicture> =
        (incomingByFrame(plan).values + whips(plan).map { whipArrival(plan, it) }).distinctBy { it.key }

    private fun picture(plan: RenderPlan, outputFrame: Int): IncomingPicture {
        val scene = plan.scenes.first { outputFrame in it.startFrame until it.endFrameExcluded }
        val shot = scene.shots.first { outputFrame in it.outStartFrame until it.outEndFrameExcluded }
        return IncomingPicture(scene.id, shot.sourceFrameAtOutputFrame(outputFrame), outputFrame)
    }
}

/** Fixed exposure and white balance of one take (`scene_grade_parameters`), in RGB order. */
data class SceneGrade(val red: Float = 1f, val green: Float = 1f, val blue: Float = 1f)

object GradeMeasure {
    const val STRIDE = 15
    const val PROXY_WIDTH = 135
    const val PROXY_HEIGHT = 240

    /** [median] luma 0..1 and mean R, G, B 0..255 of one sampled picture. */
    data class Sample(val median: Double, val red: Double, val green: Double, val blue: Double)

    fun sample(argb: IntArray): Sample {
        require(argb.isNotEmpty())
        val luma = DoubleArray(argb.size)
        var r = 0.0
        var g = 0.0
        var b = 0.0
        argb.forEachIndexed { i, color ->
            val cr = color shr 16 and 255
            val cg = color shr 8 and 255
            val cb = color and 255
            r += cr; g += cg; b += cb
            luma[i] = (0.2126 * cr + 0.7152 * cg + 0.0722 * cb) / 255.0
        }
        return Sample(median(luma), r / argb.size, g / argb.size, b / argb.size)
    }

    fun grade(samples: List<Sample>): SceneGrade {
        require(samples.isNotEmpty()) { "Aucune image analysable" }
        val exposure = (0.29 / max(median(samples.map { it.median }.toDoubleArray()), 0.02)).coerceIn(0.82, 1.18)
        val means = listOf<(Sample) -> Double>({ it.red }, { it.green }, { it.blue })
            .map { channel -> median(samples.map(channel).toDoubleArray()) }
        val common = max(means.average(), 1.0)
        val gains = means.map { (exposure * (common / max(it, 1.0)).coerceIn(0.94, 1.06)).toFloat() }
        return SceneGrade(gains[0], gains[1], gains[2])
    }

    private fun median(values: DoubleArray): Double {
        values.sort()
        val mid = values.size / 2
        return if (values.size % 2 == 1) values[mid] else (values[mid - 1] + values[mid]) / 2.0
    }
}
