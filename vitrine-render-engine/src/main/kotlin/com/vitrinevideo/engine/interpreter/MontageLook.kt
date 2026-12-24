package com.vitrinevideo.engine.interpreter

import kotlin.math.max

/** Picture treatment written in the montage's own source engine; it follows the montage when borrowed. */
enum class MontageLook {
    NONE,

    /** `look_pipeline` warm_low_key_food_cinema_v1, cut accents, closing dim. */
    RESTAURATION_T1,

    /** `warm_grade`, then the six named transitions. */
    RESTAURATION_T2,

    /** `eq` + `unsharp` before the transitions, vignette after them. */
    RESTAURATION_T3,

    /** Bottom readability gradient; the still tail is declared by the contract. */
    RESTAURATION_T5
}

/**
 * Darkening under one text block. Linear: [top]/[bottom] fade out at [topReach] and start at
 * [bottomStart] (fractions of the height). Elliptic when [strength] > 0.
 */
data class TextScrimSpec(
    val id: String,
    val top: Double = 0.0,
    val bottom: Double = 0.0,
    val topReach: Double = 0.58,
    val bottomStart: Double = 0.42,
    val centerY: Double = 0.5,
    val strength: Double = 0.0,
    val sigmaY: Double = 0.2,
    val sigmaX: Double = 0.65
)

/** Values of the original Restauration engines that the packaged contracts do not repeat. */
internal object RestaurationOriginals {
    fun look(templateId: String): MontageLook = when (templateId) {
        "RESTAURATION-T1" -> MontageLook.RESTAURATION_T1
        "RESTAURATION-T2" -> MontageLook.RESTAURATION_T2
        "RESTAURATION-T3" -> MontageLook.RESTAURATION_T3
        "RESTAURATION-T5" -> MontageLook.RESTAURATION_T5
        else -> MontageLook.NONE
    }

    /** Original camera path of a scene; null when the original keeps the frame still. */
    fun camera(look: MontageLook, sceneIndex: Int, frames: Int): MotionSpec? = when (look) {
        MontageLook.RESTAURATION_T2 -> {
            // render_silent.py, scene_frame: linear, progress = local time / scene duration.
            val last = (frames - 1).toDouble() / max(1, frames)
            fun move(z0: Double, z1: Double, x0: Double, dx: Double, y0: Double, dy: Double) = MotionSpec(
                "zoom_in", startScale = z0, endScale = z0 + (z1 - z0) * last,
                startPanX = x0, endPanX = x0 + dx * last, startPanY = y0, endPanY = y0 + dy * last,
                easing = "linear", panOfMargin = 0.35
            )
            when (sceneIndex) {
                0 -> move(1.015, 1.070, -0.12, 0.22, 0.02, 0.0)
                1 -> move(1.035, 1.055, 0.08, -0.12, -0.08, 0.14)
                2 -> move(1.020, 1.055, -0.06, 0.12, 0.01, 0.0)
                else -> move(1.018, 1.050, 0.0, 0.0, -0.03, 0.07)
            }
        }
        MontageLook.RESTAURATION_T5 -> when (sceneIndex) {
            // runtime_visual.py, _cover_with_motion: pull on S2, lock on S4, push elsewhere.
            1 -> MotionSpec("zoom_out", 1.055, 1.015, -5.0, 5.0, 4.0, -4.0, easing = "linear")
            3 -> MotionSpec("zoom_in", 1.025, 1.043, -5.0, 1.6, 4.0, -1.28, easing = "linear", holdAfter = 0.66)
            else -> MotionSpec("zoom_in", 1.01, 1.055, -5.0, 5.0, 4.0, -4.0, easing = "linear")
        }
        else -> null
    }

    /** `T2_G01_IDENTITY_nom` belongs to the block `T2_G01_IDENTITY`, `T1_G01_HERO` to `G01_HERO`. */
    fun scrimId(look: MontageLook, block: String): String = when (look) {
        MontageLook.RESTAURATION_T1 -> when (block) {
            "G01_HERO", "G01_LABEL" -> "G01"
            "G02_PRICE", "G03_HOOK" -> block
            // Each answer of the ending has its own group: `G05_CTA_PRIX` keeps the darkening of `G05_CTA`.
            else -> listOf("G04_LOCATION", "G05_CTA").firstOrNull { block == it || block.startsWith("${it}_") }.orEmpty()
        }
        MontageLook.RESTAURATION_T2 -> block
        else -> ""
    }

    fun scrims(look: MontageLook): List<TextScrimSpec> = when (look) {
        MontageLook.RESTAURATION_T1 -> listOf(
            TextScrimSpec("G01", centerY = 0.31, strength = 0.18, sigmaY = 0.19),
            TextScrimSpec("G02_PRICE", centerY = 0.73, strength = 0.20, sigmaY = 0.18),
            TextScrimSpec("G03_HOOK", centerY = 0.26, strength = 0.18, sigmaY = 0.20),
            TextScrimSpec("G04_LOCATION", centerY = 0.27, strength = 0.20, sigmaY = 0.22),
            TextScrimSpec("G05_CTA", centerY = 0.68, strength = 0.28, sigmaY = 0.30)
        )
        MontageLook.RESTAURATION_T2 -> listOf(
            TextScrimSpec("T2_G01_IDENTITY", 0.48, 0.05, 0.55, 0.45),
            TextScrimSpec("T2_G02_OFFER", 0.42, 0.52, 0.55, 0.45),
            TextScrimSpec("T2_G03_REVEAL", 0.52, 0.08, 0.55, 0.45),
            TextScrimSpec("T2_G04_FINAL", 0.50, 0.58, 0.55, 0.45)
        )
        else -> emptyList()
    }

    /** `stable_tail_frames` [810, 899] of the R-T5 contract: the last picture of S4 stays still. */
    fun stableTailStart(look: MontageLook): Int? = if (look == MontageLook.RESTAURATION_T5) 810 else null
}

/** Scrims on screen at one frame: those of the active text groups, each counted once. */
object ActiveScrims {
    fun at(overlay: TextOverlaySpec?, frame: Int): List<TextScrimSpec> {
        if (overlay == null) return emptyList()
        val group = overlay.motionGroups.firstOrNull {
            frame in it.startFrame until it.endFrameExcluded && (it.scrimTop > 0.0 || it.scrimBottom > 0.0)
        }?.let { TextScrimSpec(it.id, it.scrimTop, it.scrimBottom) }
        val declared = overlay.windows
            .filter { it.scrimId.isNotEmpty() && frame in it.startFrame until it.endFrameExcluded }
            .map { it.scrimId }.distinct()
            .mapNotNull { id -> overlay.scrims.firstOrNull { it.id == id } }
        return listOfNotNull(group) + declared
    }
}
