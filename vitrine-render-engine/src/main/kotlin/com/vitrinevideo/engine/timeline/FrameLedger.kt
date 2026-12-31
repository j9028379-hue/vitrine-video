package com.vitrinevideo.engine.timeline

import com.vitrinevideo.engine.interpreter.RenderPlan

/**
 * Frame-level accounting of a [RenderPlan] (Motion Design Phase 0).
 *
 * Every value is derived from the plan itself — shot output spans, declared
 * source ranges, freeze tails and playback speeds — never invented and never
 * measured from a rendered file. Field semantics:
 *
 * - [planTotalFrames]: the plan's declared total (`totalFrames`).
 * - [shotsOutputFrames]: sum of shot output spans. For a well-formed plan it
 *   equals [planTotalFrames]; a mismatch is visible here instead of hidden.
 * - [frozenFrames]: sum of declared freeze tails, clamped to each shot length.
 * - [liveOutputFrames]: [shotsOutputFrames] minus [frozenFrames].
 * - [sourceFramesSampledDistinct]: number of distinct source-frame indices
 *   sampled over live (non-frozen) output frames, summed per shot. With slow
 *   motion (speed < 1) several output frames share one source frame; with
 *   fast playback (speed > 1) source frames are skipped.
 * - [sourceRangeRequired]: sum over shots of the source range the plan says
 *   is required to sample the whole shot ([CutSegmentSpec.requiredSourceOutFrameExclusive]).
 * - [sourceRangeDeclared]: sum over shots of the declared source range
 *   (`sourceOutFrame - sourceInFrame`).
 * - [declaredBeyondRequired]: declared minus required range. Positive values
 *   are declared source frames the plan does not need to sample; negative
 *   values flag a plan whose declared range is too short for its own mapping.
 * - [freezeStartFrame]: first output frame of the earliest freeze tail, or null.
 * - [ctaStartFrame]: start frame of the earliest text window whose field key
 *   is `cta` (case-insensitive), or null when the plan has no CTA window.
 * - [lastFrame]: index of the last declared output frame.
 *
 * Capture lengths are not part of the plan, so "source frames never read"
 * cannot be derived here and is deliberately absent.
 */
data class FrameLedger(
    val planTotalFrames: Int,
    val shotsOutputFrames: Int,
    val frozenFrames: Int,
    val liveOutputFrames: Int,
    val sourceFramesSampledDistinct: Int,
    val sourceRangeRequired: Int,
    val sourceRangeDeclared: Int,
    val declaredBeyondRequired: Int,
    val freezeStartFrame: Int?,
    val ctaStartFrame: Int?,
    val lastFrame: Int
) {
    companion object {
        fun from(plan: RenderPlan): FrameLedger {
            var shotsOutputFrames = 0
            var frozenFrames = 0
            var sourceFramesSampledDistinct = 0
            var sourceRangeRequired = 0
            var sourceRangeDeclared = 0
            var freezeStartFrame: Int? = null

            for (scene in plan.scenes) {
                for (shot in scene.shots) {
                    val outFrames = (shot.outEndFrameExcluded - shot.outStartFrame).coerceAtLeast(0)
                    val freeze = shot.freezeTailFrames.coerceIn(0, outFrames)
                    shotsOutputFrames += outFrames
                    frozenFrames += freeze

                    if (freeze > 0) {
                        val candidate = shot.outEndFrameExcluded - freeze
                        val current = freezeStartFrame
                        if (current == null || candidate < current) freezeStartFrame = candidate
                    }

                    val liveFrames = outFrames - freeze
                    if (liveFrames > 0) {
                        val seen = HashSet<Int>()
                        var frame = shot.outStartFrame
                        val liveEnd = shot.outStartFrame + liveFrames
                        while (frame < liveEnd) {
                            seen += shot.sourceFrameAtOutputFrame(frame)
                            frame++
                        }
                        sourceFramesSampledDistinct += seen.size
                    }

                    if (outFrames > 0) {
                        sourceRangeRequired +=
                            (shot.requiredSourceOutFrameExclusive() - shot.sourceInFrame).coerceAtLeast(0)
                    }
                    sourceRangeDeclared += (shot.sourceOutFrame - shot.sourceInFrame).coerceAtLeast(0)
                }
            }

            val ctaStartFrame = plan.textOverlay?.windows
                ?.filter { it.fieldKey.equals("cta", ignoreCase = true) }
                ?.minOfOrNull { it.startFrame }

            return FrameLedger(
                planTotalFrames = plan.totalFrames,
                shotsOutputFrames = shotsOutputFrames,
                frozenFrames = frozenFrames,
                liveOutputFrames = shotsOutputFrames - frozenFrames,
                sourceFramesSampledDistinct = sourceFramesSampledDistinct,
                sourceRangeRequired = sourceRangeRequired,
                sourceRangeDeclared = sourceRangeDeclared,
                declaredBeyondRequired = sourceRangeDeclared - sourceRangeRequired,
                freezeStartFrame = freezeStartFrame,
                ctaStartFrame = ctaStartFrame,
                lastFrame = plan.totalFrames - 1
            )
        }
    }
}
