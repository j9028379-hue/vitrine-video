package com.vitrinevideo.engine.motion

import com.vitrinevideo.engine.interpreter.RenderPlan
import com.vitrinevideo.engine.interpreter.TransitionSpec
import com.vitrinevideo.engine.interpreter.TransitionType
import org.json.JSONObject

/**
 * Applies a [MotionRegistry.ResolvedMotionPlan] to the real [RenderPlan]
 * (founder order §3: the resolved plan must reach the shader, not just the
 * badge overlay). Pure function of (plan, profile, resolved plan):
 *
 * - a motion-mode transition matched to a plan transition stamps that spec
 *   with `motionFamily`/`motionVariant`/`motionParamsJson` (the shader then
 *   selects modes 21–24 and suppresses the plain mask path);
 * - a motion-mode transition on a validated profile window inserts a CUT
 *   [TransitionSpec] carrying the motion stamps, sorted into the timeline,
 *   only when it overlaps no existing plan transition;
 * - source-mode and plan-type driven transitions are left byte-identical:
 *   the contract already renders them, the registry records the component.
 *
 * Nothing else in the plan changes (scenes, shots, texts, audio untouched).
 * When nothing motion-driven applies, the original plan instance is returned.
 */
object MotionPlanRewriter {

    fun apply(
        plan: RenderPlan,
        profile: MotionProfile,
        resolved: MotionRegistry.ResolvedMotionPlan
    ): RenderPlan {
        val motionEntries = resolved.transitions.filter {
            it.supportedNow && it.component.startsWith("gl_motion_mode")
        }
        if (motionEntries.isEmpty()) return plan

        val profileById = profile.transitions.associateBy { it.id }
        val rewritten = plan.transitions.toMutableList()
        val additions = ArrayList<TransitionSpec>()

        for (entry in motionEntries) {
            val spec = profileById[entry.id] ?: continue
            val paramsJson = buildParamsJson(spec)
            when (entry.windowSource) {
                "plan" -> {
                    val index = entry.planTransitionIndex
                    if (index in rewritten.indices) {
                        val current = rewritten[index]
                        if (current.sourceFamily.isBlank()) {
                            rewritten[index] = current.copy(
                                motionFamily = entry.effectiveFamily.name,
                                motionVariant = entry.variant,
                                motionParamsJson = paramsJson,
                                primaryColorHex = spec.colorHex.ifBlank { current.primaryColorHex }
                            )
                        }
                    }
                }
                "profile_joint" -> {
                    val s = entry.startFrame
                    val e = entry.endFrameExclusive
                    // Zero-duration plan cuts draw nothing: they never block an insertion.
                    val overlaps = rewritten.any { t ->
                        t.durationFrames > 0 && s < t.startFrame + t.durationFrames && t.startFrame < e
                    } || additions.any { t ->
                        s < t.startFrame + t.durationFrames && t.startFrame < e
                    }
                    if (!overlaps && s >= 0 && e > s) {
                        additions += TransitionSpec(
                            startFrame = s,
                            durationFrames = e - s,
                            type = TransitionType.CUT,
                            motifId = "motion:${entry.id}",
                            primaryColorHex = spec.colorHex,
                            motionFamily = entry.effectiveFamily.name,
                            motionVariant = entry.variant,
                            motionParamsJson = paramsJson
                        )
                    }
                }
            }
        }

        if (additions.isEmpty() && rewritten == plan.transitions) return plan
        val merged = (rewritten + additions).sortedBy { it.startFrame }
        return plan.copy(transitions = merged)
    }

    private fun buildParamsJson(spec: MotionTransition): String {
        val json = JSONObject()
        spec.params.forEach { (key, value) -> json.put(key, value) }
        if (spec.colorHex.isNotBlank()) json.put("color_hex", spec.colorHex)
        return json.toString()
    }
}
