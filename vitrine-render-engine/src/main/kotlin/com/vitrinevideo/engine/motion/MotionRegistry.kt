package com.vitrinevideo.engine.motion

import com.vitrinevideo.engine.interpreter.RenderPlan

/**
 * Resolves a package [MotionProfile] against the real [RenderPlan] of a render.
 *
 * Resolution rules (deterministic, additive — never modifies the plan):
 * - a missing profile, or a profile whose package id does not match the plan's
 *   template id, resolves to `null` (historical behaviour, strictly preserved);
 * - a declared transition matching a real plan transition (by contract motif or
 *   declared engine transition type) inherits the plan window, which stays
 *   authoritative — effects never fire outside real contract windows;
 * - an explicit profile window is clamped to `[0, totalFrames]`;
 * - a transition whose performance class exceeds the device ceiling resolves
 *   to its named fallback family;
 * - families without an engine rendering path yet stay declared with
 *   `supportedNow = false` and a filterable note, instead of pretending to render.
 */
object MotionRegistry {

    /** Technical package ids covered by a Motion profile (one per delivered ZIP). */
    val PACKAGE_IDS: Set<String> = setOf(
        "BEAUTE-T1",
        "COMMERCE-T1",
        "COMMERCE-T2",
        "COMMERCE-T3",
        "COMMERCE-T4",
        "RESTAURATION-T1",
        "RESTAURATION-T2",
        "RESTAURATION-T3",
        "RESTAURATION-T5"
    )

    /**
     * Families with an actual engine rendering path today (shader modes 18/19/20,
     * historical TransitionType geometry, temporal overlays, freeze/slat finales).
     * Everything else remains declared in profiles until its shader lands.
     */
    val SUPPORTED_NOW: Set<MotionFamily> = setOf(
        MotionFamily.TILES,
        MotionFamily.PANELS,
        MotionFamily.FLASH,
        MotionFamily.SOFT_BLEND,
        MotionFamily.HARD_CUT,
        MotionFamily.VEIL,
        MotionFamily.MASK_GEOMETRIC,
        MotionFamily.DIAGONAL_WIPE,
        MotionFamily.WHIP,
        MotionFamily.FINALE
    )

    data class ResolvedTransition(
        val id: String,
        val declaredFamily: MotionFamily,
        val effectiveFamily: MotionFamily,
        val startFrame: Int,
        val endFrameExclusive: Int,
        /** "plan" (real contract window), "profile" (declared, in bounds), "clamped", or "none". */
        val windowSource: String,
        val performanceClass: PerformanceClass,
        val gatedToFallback: Boolean,
        val evidenceLevel: Int,
        val supportedNow: Boolean,
        val note: String
    )

    data class ResolvedMotionPlan(
        val packageId: String,
        val profileVersion: String,
        val transitions: List<ResolvedTransition>,
        val badgeEnabled: Boolean,
        val finaleStrategy: String
    )

    fun resolve(
        profile: MotionProfile?,
        plan: RenderPlan,
        performanceCeiling: PerformanceClass = PerformanceClass.P1
    ): ResolvedMotionPlan? {
        if (profile == null) return null
        if (profile.packageId != plan.templateId) return null

        val resolved = profile.transitions.map { spec ->
            val match = plan.transitions.firstOrNull { transition ->
                (spec.contractTransition.isNotBlank() &&
                    (transition.type.name.equals(spec.contractTransition, ignoreCase = true) ||
                        transition.type.wireName.equals(spec.contractTransition, ignoreCase = true))) ||
                    (spec.contractMotif.isNotBlank() &&
                        transition.motifId.equals(spec.contractMotif, ignoreCase = true))
            }
            val declaredStart = spec.startFrame
            val declaredEnd = spec.endFrameExclusive
            val (start, end, source) = when {
                match != null -> Triple(
                    match.startFrame,
                    match.startFrame + match.durationFrames,
                    "plan"
                )
                declaredStart >= 0 && declaredEnd > declaredStart -> {
                    val clampedStart = declaredStart.coerceIn(0, plan.totalFrames)
                    val clampedEnd = declaredEnd.coerceIn(0, plan.totalFrames)
                    if (clampedStart == declaredStart && clampedEnd == declaredEnd) {
                        Triple(declaredStart, declaredEnd, "profile")
                    } else {
                        Triple(clampedStart, clampedEnd, "clamped")
                    }
                }
                else -> Triple(-1, -1, "none")
            }

            val gated = spec.performanceClass.rank > performanceCeiling.rank
            val effective = if (gated) spec.fallbackFamily else spec.family
            val supported = effective in SUPPORTED_NOW
            val note = when {
                gated -> "performance_gate_to_${spec.fallbackFamily.name.lowercase()}"
                source == "none" -> "declared_only_no_plan_window"
                !supported -> "declared_family_not_yet_shader_supported"
                else -> "ok"
            }
            ResolvedTransition(
                id = spec.id,
                declaredFamily = spec.family,
                effectiveFamily = effective,
                startFrame = start,
                endFrameExclusive = end,
                windowSource = source,
                performanceClass = spec.performanceClass,
                gatedToFallback = gated,
                evidenceLevel = spec.evidenceLevel,
                supportedNow = supported,
                note = note
            )
        }

        return ResolvedMotionPlan(
            packageId = profile.packageId,
            profileVersion = profile.profileVersion,
            transitions = resolved,
            badgeEnabled = profile.priceBadge.enabled,
            finaleStrategy = profile.finale.strategy
        )
    }
}
