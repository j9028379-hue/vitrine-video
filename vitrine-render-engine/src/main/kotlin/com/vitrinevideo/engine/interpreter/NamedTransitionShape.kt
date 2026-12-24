package com.vitrinevideo.engine.interpreter

/**
 * Transitions a contract describes by name ("T02 center_window_expand") without numeric curves.
 * Each name has its own drawing; none falls back to a look-alike primitive.
 */
enum class NamedTransitionShape(val effectName: String, val shaderMode: Int) {
    ASYMMETRIC_OBLIQUE_OPEN("asymmetric_oblique_open", 21),
    CENTER_WINDOW_EXPAND("center_window_expand", 22),
    WARM_LUMINANCE_FLASH("warm_luminance_flash", 23),
    THREE_OBLIQUE_SHUTTERS("three_oblique_shutters", 24),
    STAGGERED_HORIZONTAL_BANDS("staggered_horizontal_bands", 25),
    DIAGONAL_DESATURATED_TO_COLOR("diagonal_desaturated_to_color", 26);

    val family: String get() = "NAMED_$name"

    companion object {
        fun fromEffectName(effect: String): NamedTransitionShape? =
            values().firstOrNull { it.effectName == effect.trim().substringAfterLast(' ') }

        fun fromFamily(family: String): NamedTransitionShape? = values().firstOrNull { it.family == family }
    }
}
