package com.vitrinevideo.engine.motion

import com.vitrinevideo.engine.interpreter.RenderPlan
import com.vitrinevideo.engine.interpreter.TransitionType

/**
 * Resolves a package [MotionProfile] against the real [RenderPlan] of a render.
 *
 * Resolution rules (deterministic, additive — never modifies the plan; the
 * plan rewrite itself is [MotionPlanRewriter]'s job):
 * - a missing profile, or a profile whose package id does not match the plan's
 *   template id, resolves to `null` (historical behaviour, strictly preserved);
 * - a declared transition matching a real plan transition (by contract motif or
 *   declared engine transition type) inherits the plan window, which stays
 *   authoritative — effects never fire outside real contract windows;
 * - an explicit profile window is accepted only when it starts on a real joint
 *   of the plan (scene start or plan-transition boundary) and ends before the
 *   next scene joint — a plain clamp to `[0, totalFrames]` is NOT enough
 *   (founder order §3); a profile window overlapping an existing plan
 *   transition is rejected for rendering (no shadowing, no double effect);
 * - each resolved transition names its realising component: the contract
 *   source-family shader mode, the plan transition geometry, a dedicated
 *   motion shader mode (21–24), the hard cut itself, or `none` when nothing
 *   draws the declared family. `supportedNow` is true only when a component
 *   actually draws the effective family inside a validated window;
 * - a transition whose performance class exceeds the device ceiling keeps its
 *   family through a cheaper light variant when one exists (identity
 *   preserved on modest phones), otherwise it resolves to its named fallback.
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
     * Families with an actual engine rendering path today (contract shader
     * modes, historical TransitionType geometry, motion shader modes 21–24,
     * temporal overlays, freeze/slat finales). Per-transition `supportedNow`
     * additionally requires a realising component and a validated window.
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
        MotionFamily.ZOOM_RADIAL,
        MotionFamily.RADIAL_BLUR,
        MotionFamily.SELECTIVE_COLOR,
        MotionFamily.ROTATING_MASK,
        MotionFamily.FINALE
    )

    data class ResolvedTransition(
        val id: String,
        val declaredFamily: MotionFamily,
        val effectiveFamily: MotionFamily,
        val startFrame: Int,
        val endFrameExclusive: Int,
        /** "plan" (real contract window), "profile_joint" (validated on a real joint), or "none". */
        val windowSource: String,
        val performanceClass: PerformanceClass,
        val gatedToFallback: Boolean,
        val evidenceLevel: Int,
        val supportedNow: Boolean,
        val note: String,
        /** Index of the matched plan transition, or -1 when none matched. */
        val planTransitionIndex: Int = -1,
        /** Realising component: gl_source_mode_N, gl_plan_type:X, gl_motion_mode_*, gl_hard_cut, none. */
        val component: String = MotionShaderMapping.NO_COMPONENT,
        /** "standard" or "light" (cheaper same-identity variant under a lower ceiling). */
        val variant: String = "standard",
        /** Profile parameters carried to the shader uniforms by the rewriter. */
        val params: Map<String, Double> = emptyMap()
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

        val sceneStarts = plan.scenes.map { it.startFrame }.sorted()
        // Real joints of this plan: scene starts and plan-transition boundaries.
        val joints = sortedSetOf<Int>().apply {
            addAll(sceneStarts)
            plan.transitions.forEach { t ->
                add(t.startFrame)
                add(t.startFrame + t.durationFrames)
            }
        }

        val resolved = profile.transitions.map { spec ->
            // Matching: motif/type predicate first; when several plan transitions
            // share the same motif or type (e.g. R-T3 DIA/PUSH/Q repeat), the
            // declared profile window disambiguates — the candidate starting
            // closest to the declared start wins, deterministically.
            val candidates = plan.transitions.indices.filter { idx ->
                val transition = plan.transitions[idx]
                (spec.contractTransition.isNotBlank() &&
                    (transition.type.name.equals(spec.contractTransition, ignoreCase = true) ||
                        transition.type.wireName.equals(spec.contractTransition, ignoreCase = true))) ||
                    (spec.contractMotif.isNotBlank() &&
                        transition.motifId.equals(spec.contractMotif, ignoreCase = true))
            }
            val matchIndex = when {
                candidates.isEmpty() -> -1
                spec.startFrame >= 0 && spec.endFrameExclusive > spec.startFrame ->
                    candidates.minByOrNull { idx ->
                        kotlin.math.abs(plan.transitions[idx].startFrame - spec.startFrame)
                    } ?: candidates.first()
                else -> candidates.first()
            }
            val match = if (matchIndex >= 0) plan.transitions[matchIndex] else null

            var windowSource = "none"
            var start = -1
            var end = -1
            var windowNote = if (spec.startFrame >= 0 && spec.endFrameExclusive > spec.startFrame)
                "profile_window_not_on_real_joint" else "declared_only_no_plan_window"
            if (match != null) {
                start = match.startFrame
                end = match.startFrame + match.durationFrames
                windowSource = "plan"
            } else if (spec.startFrame >= 0 && spec.endFrameExclusive > spec.startFrame) {
                val s = spec.startFrame
                val e = spec.endFrameExclusive
                val nextSceneJoint = sceneStarts.firstOrNull { it > s } ?: plan.totalFrames
                if (s in joints && e <= nextSceneJoint && e <= plan.totalFrames) {
                    start = s
                    end = e
                    windowSource = "profile_joint"
                }
            }

            val sourceMode = match?.let { MotionShaderMapping.SOURCE_FAMILY_MODES[it.sourceFamily] }
            var effective = spec.family
            var component = MotionShaderMapping.NO_COMPONENT
            var variant = "standard"
            var gated = false
            var note = "ok"

            when {
                match != null && sourceMode != null -> {
                    // The contract's declared source family renders this joint
                    // through its historical shader mode: plan authoritative.
                    component = MotionShaderMapping.sourceComponent(sourceMode.mode)
                    effective = sourceMode.family
                    note = if (spec.family == effective) "ok" else "source_family_authoritative"
                }
                match != null && match.type != TransitionType.CUT && match.type != TransitionType.PUNCH -> {
                    // The plan's geometric transition renders this joint.
                    val family = if (match.slideWhip) MotionFamily.WHIP
                        else MotionShaderMapping.PLAN_TYPE_FAMILY[match.type] ?: MotionFamily.MASK_GEOMETRIC
                    component = MotionShaderMapping.planTypeComponent(match.type)
                    effective = family
                    note = if (spec.family == effective) "ok" else "plan_type_authoritative"
                }
                else -> {
                    // Motion candidate: CUT/PUNCH joint or validated profile window.
                    val overCeiling = spec.performanceClass.rank > performanceCeiling.rank
                    if (overCeiling && spec.family in MotionShaderMapping.LIGHT_VARIANT_FAMILIES) {
                        gated = true
                        variant = "light"
                        effective = spec.family
                        component = MotionShaderMapping.motionComponent(effective, variant)
                        note = "performance_gate_light_variant"
                    } else if (overCeiling) {
                        gated = true
                        effective = spec.fallbackFamily
                        when {
                            effective == MotionFamily.HARD_CUT -> {
                                component = MotionShaderMapping.HARD_CUT_COMPONENT
                                note = "performance_gate_to_hard_cut"
                            }
                            MotionShaderMapping.hasMotionPath(effective) -> {
                                component = MotionShaderMapping.motionComponent(effective, "standard")
                                note = "performance_gate_to_${effective.name.lowercase()}"
                            }
                            else -> {
                                component = MotionShaderMapping.NO_COMPONENT
                                note = "performance_gate_to_${effective.name.lowercase()}_no_motion_path"
                            }
                        }
                    } else if (spec.family == MotionFamily.HARD_CUT) {
                        effective = spec.family
                        component = MotionShaderMapping.HARD_CUT_COMPONENT
                        note = "ok"
                    } else if (MotionShaderMapping.hasMotionPath(spec.family)) {
                        effective = spec.family
                        component = MotionShaderMapping.motionComponent(effective, "standard")
                        note = "ok"
                    } else {
                        effective = spec.family
                        component = MotionShaderMapping.NO_COMPONENT
                        note = "no_motion_path_on_cut_joint"
                    }
                    // A profile window may never shadow a real plan transition.
                    // Zero-duration cuts draw nothing themselves: they never block.
                    if (windowSource == "profile_joint" && component != MotionShaderMapping.NO_COMPONENT) {
                        val overlaps = plan.transitions.any { t ->
                            t.durationFrames > 0 &&
                                start < t.startFrame + t.durationFrames && t.startFrame < end
                        }
                        if (overlaps) {
                            component = MotionShaderMapping.NO_COMPONENT
                            note = "profile_window_overlaps_plan_transition"
                        }
                    }
                }
            }
            // Sans fenêtre validée, la raison de non-résolution prime sur le
            // défaut de chemin motion : `no_motion_path_on_cut_joint` ne
            // décrit qu'un joint de coupe réellement matché (ex. rt1_voiles,
            // déclaratif sans fenêtre, reste `declared_only_no_plan_window`).
            if (windowSource == "none" && note == "no_motion_path_on_cut_joint" && match == null) {
                note = windowNote
            }
            if (windowSource == "none" && note == "ok") note = windowNote
            val supported = component != MotionShaderMapping.NO_COMPONENT && windowSource != "none"

            ResolvedTransition(
                id = spec.id,
                declaredFamily = spec.family,
                effectiveFamily = effective,
                startFrame = start,
                endFrameExclusive = end,
                windowSource = windowSource,
                performanceClass = spec.performanceClass,
                gatedToFallback = gated,
                evidenceLevel = spec.evidenceLevel,
                supportedNow = supported,
                note = note,
                planTransitionIndex = matchIndex,
                component = component,
                variant = variant,
                params = spec.params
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
