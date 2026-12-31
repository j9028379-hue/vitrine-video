package com.vitrinevideo.engine.motion

import com.vitrinevideo.engine.interpreter.TransitionType

/**
 * Single source of truth mapping Motion families to the engine rendering
 * paths that actually draw them (Motion Design order §3):
 *
 * - contract source families (`R2_`/`R4_` declared by R-T2/R-T3 packages) map
 *   to the historical `uSourceMode` shader numbers of
 *   `VitrineSceneGlEffect.sourceFamilyMode` — keep both tables in sync;
 * - plan transition types map to the closest Motion family, for honest
 *   evidence labelling when the plan's own geometry renders the joint;
 * - motion-only families (declared by a profile on a joint without a source
 *   family) map to dedicated motion shader modes 21–28.
 *
 * A family only appears here when a real shader/overlay path draws it.
 * `supportedNow` in [MotionRegistry] is derived from these tables plus the
 * resolved window — never from the mere presence of a JSON declaration.
 */
object MotionShaderMapping {

    /** One contract source family: shader mode number + Motion family it draws. */
    data class SourceMode(val mode: Int, val family: MotionFamily)

    /** Contract source families (R2_/R4_) → historical uSourceMode + family. */
    val SOURCE_FAMILY_MODES: Map<String, SourceMode> = mapOf(
        "R2_GEOMETRIC_ARROW_MASK" to SourceMode(2, MotionFamily.MASK_GEOMETRIC),
        "R2_RADIAL_ZOOM" to SourceMode(3, MotionFamily.ZOOM_RADIAL),
        "R2_HARD_ACTION_MATCH_CUT" to SourceMode(5, MotionFamily.HARD_CUT),
        "R4_ORANGE_FLASH" to SourceMode(4, MotionFamily.FLASH),
        "R2_DIAGONAL_ROTATING_WIPE" to SourceMode(16, MotionFamily.DIAGONAL_WIPE),
        "R4_KALEIDOSCOPE_MOSAIC" to SourceMode(10, MotionFamily.TILES),
        "R4_ROTATING_MASK" to SourceMode(12, MotionFamily.ROTATING_MASK),
        "R4_RADIAL_BLUR" to SourceMode(13, MotionFamily.RADIAL_BLUR),
        "R4_WHIP_ZOOM" to SourceMode(14, MotionFamily.WHIP),
        "R2_FLASH_TRANSITION" to SourceMode(7, MotionFamily.FLASH),
        "R4_SOFT_OVERLAY_BLEND" to SourceMode(8, MotionFamily.SOFT_BLEND),
        "R4_MULTI_PANEL_MATCH_CUT" to SourceMode(15, MotionFamily.PANELS),
        "R2_SELECTIVE_COLOR_REVEAL" to SourceMode(17, MotionFamily.SELECTIVE_COLOR),
        "R4_TILED_GRID_INTRO" to SourceMode(18, MotionFamily.TILES),
        "R2_MULTI_PANEL_SPLIT" to SourceMode(19, MotionFamily.PANELS),
        "R4_BACKGROUND_FADE_TO_BLACK" to SourceMode(20, MotionFamily.FINALE)
    )

    /** Plan transition type → closest Motion family (evidence labelling only). */
    val PLAN_TYPE_FAMILY: Map<TransitionType, MotionFamily> = mapOf(
        TransitionType.CUT to MotionFamily.HARD_CUT,
        TransitionType.PUNCH to MotionFamily.HARD_CUT,
        TransitionType.QUATRE_VOLETS to MotionFamily.MASK_GEOMETRIC,
        TransitionType.CASE_VERS_PLEIN_CADRE to MotionFamily.MASK_GEOMETRIC,
        TransitionType.BALAYAGE_DIAGONAL to MotionFamily.DIAGONAL_WIPE,
        TransitionType.WIPE_DIRECTIONNEL to MotionFamily.DIAGONAL_WIPE,
        TransitionType.CROSSFADE to MotionFamily.SOFT_BLEND,
        TransitionType.RADIAL_IRIS to MotionFamily.MASK_GEOMETRIC,
        TransitionType.DIAGONAL_PUSH to MotionFamily.MASK_GEOMETRIC,
        TransitionType.SPLIT_SLIDE to MotionFamily.PANELS,
        TransitionType.LAMELLES_OUVERTURE to MotionFamily.MASK_GEOMETRIC,
        TransitionType.LAMELLES_FERMETURE to MotionFamily.MASK_GEOMETRIC,
        TransitionType.ECLAT_COLORE to MotionFamily.FLASH,
        TransitionType.PAPIER_OBLIQUE to MotionFamily.MASK_GEOMETRIC,
        TransitionType.POUSSEE_VOILE to MotionFamily.VEIL,
        TransitionType.FENTE_HORIZONTALE to MotionFamily.MASK_GEOMETRIC,
        TransitionType.TRANCHE_PIP to MotionFamily.MASK_GEOMETRIC,
        TransitionType.BANDE_OBLIQUE_RECUL to MotionFamily.DIAGONAL_WIPE
    )

    /**
     * Motion-only shader modes (uSourceMode 21–28 in VitrineSceneGlEffect),
     * drawn when a profile declares the family on a joint whose plan
     * transition carries no contract source family and no geometric type
     * (CUT/PUNCH) or on a validated profile window at a real scene joint.
     */
    val MOTION_MODES: Map<MotionFamily, Int> = mapOf(
        MotionFamily.ZOOM_RADIAL to 21,
        MotionFamily.ROTATING_MASK to 22,
        MotionFamily.RADIAL_BLUR to 23,
        MotionFamily.SELECTIVE_COLOR to 24,
        MotionFamily.DIAGONAL_WIPE to 25,
        MotionFamily.MASK_GEOMETRIC to 26,
        MotionFamily.WHIP to 27,
        MotionFamily.PANELS to 28
    )

    /**
     * Families with a cheaper same-identity "light" variant: when the
     * declared performance class exceeds the device ceiling, the registry
     * keeps the family and downgrades the variant instead of cutting to a
     * hard cut (founder order §3/§8: identity preserved on modest phones).
     * Costly families shed work in light mode (fewer blur taps / streaks);
     * single-sample families (24 SELECTIVE_COLOR, 22 ROTATING_MASK,
     * 25 DIAGONAL_WIPE, 26 MASK_GEOMETRIC, 28 PANELS) cost the same in both
     * variants, so light simply keeps their identity under a P0 ceiling.
     */
    val LIGHT_VARIANT_FAMILIES: Set<MotionFamily> = setOf(
        MotionFamily.ZOOM_RADIAL,
        MotionFamily.RADIAL_BLUR,
        MotionFamily.WHIP,
        MotionFamily.SELECTIVE_COLOR,
        MotionFamily.ROTATING_MASK,
        MotionFamily.DIAGONAL_WIPE,
        MotionFamily.MASK_GEOMETRIC,
        MotionFamily.PANELS
    )

    fun hasMotionPath(family: MotionFamily): Boolean = family in MOTION_MODES

    /** uSourceMode for a motion-driven transition; 0 when no motion path exists. */
    fun motionMode(family: MotionFamily, variant: String): Int = MOTION_MODES[family] ?: 0

    /** Stable component identifier recorded in the resolved plan (evidence chain). */
    fun sourceComponent(mode: Int): String = "gl_source_mode_$mode"

    fun motionComponent(family: MotionFamily, variant: String): String =
        "gl_motion_mode_${family.name.lowercase()}_${if (variant == "light") "light" else "standard"}"

    fun planTypeComponent(type: TransitionType): String = "gl_plan_type:${type.name}"

    const val HARD_CUT_COMPONENT: String = "gl_hard_cut"
    const val NO_COMPONENT: String = "none"
}
