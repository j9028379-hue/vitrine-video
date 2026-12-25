package com.vitrinevideo.engine.interpreter

/**
 * Transitions a contract describes by name ("T02 center_window_expand") without numeric curves.
 * Each one is drawn with the geometry of its original engine (`transitions.py`), never a look-alike.
 */
enum class NamedTransitionShape(val effectName: String) {
    ASYMMETRIC_OBLIQUE_OPEN("asymmetric_oblique_open"),
    CENTER_WINDOW_EXPAND("center_window_expand"),
    WARM_LUMINANCE_FLASH("warm_luminance_flash"),
    THREE_OBLIQUE_SHUTTERS("three_oblique_shutters"),
    STAGGERED_HORIZONTAL_BANDS("staggered_horizontal_bands"),
    DIAGONAL_DESATURATED_TO_COLOR("diagonal_desaturated_to_color");

    val family: String get() = "NAMED_$name"

    companion object {
        fun fromEffectName(effect: String): NamedTransitionShape? =
            values().firstOrNull { it.effectName == effect.trim().substringAfterLast(' ') }

        fun fromFamily(family: String): NamedTransitionShape? = values().firstOrNull { it.family == family }
    }
}
