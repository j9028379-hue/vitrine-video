package com.vitrinevideo.engine.motion

/**
 * Motion Design profiles (global modernisation, additive to the protected packages).
 *
 * A profile is an independent, versioned JSON configuration living outside the
 * nine delivered ZIPs: it never modifies a package contract. It declares, per
 * package, which transition families to use, in which frame windows, with which
 * role colours, how the price badge and product title are presented, the finale
 * strategy, performance classes and fallbacks. Resolution against the real
 * [com.vitrinevideo.engine.interpreter.RenderPlan] happens in [MotionRegistry];
 * anything absent, unknown or incompatible resolves deterministically to a
 * named fallback — never to unpredictable behaviour.
 */

/** Common transition families shared by every package profile. */
enum class MotionFamily {
    TILES,
    PANELS,
    MASK_GEOMETRIC,
    FLASH,
    SOFT_BLEND,
    WHIP,
    ZOOM_RADIAL,
    RADIAL_BLUR,
    SELECTIVE_COLOR,
    ROTATING_MASK,
    DIAGONAL_WIPE,
    HARD_CUT,
    VEIL,
    FINALE;

    companion object {
        /** Unknown names deterministically resolve to [HARD_CUT] (always renderable). */
        fun parseOrFallback(name: String?): MotionFamily =
            values().firstOrNull { it.name.equals(name?.trim().orEmpty(), ignoreCase = true) } ?: HARD_CUT
    }
}

/** Coarse device-cost classes (Motion Design budgets). P2 stays off until measured on a real device. */
enum class PerformanceClass(val rank: Int) {
    P0(0),
    P1(1),
    P2(2);

    companion object {
        fun parseOrDefault(name: String?, fallback: PerformanceClass = P1): PerformanceClass =
            values().firstOrNull { it.name.equals(name?.trim().orEmpty(), ignoreCase = true) } ?: fallback
    }
}

/**
 * Commercial price badge (founder signature): an inclined ribbon behind the
 * price, white bold text on strong orange (adapted per package palette).
 * [currencyAttached] is a safety invariant: a badge that could detach the
 * currency suffix is disabled by the parser, deterministically.
 */
data class PriceBadge(
    val enabled: Boolean = false,
    val shape: String = "angled_ribbon",
    val backgroundHex: String = "#F06B2D",
    val backgroundRole: String = "price_orange",
    val textHex: String = "#FFFFFF",
    val shearFactor: Float = 0.35f,
    val shadow: Boolean = true,
    val currencyAttached: Boolean = true,
    /** Safe reveal modes only: the full value appears as one block (see MotionProfileParser). */
    val reveal: String = "block_masked"
)

/** Product / dish / service name presentation. */
data class ProductTitle(
    val style: String = "contract",
    val slightRotationDeg: Float = 0f,
    val reveal: String = "contract"
)

/** How merchant values are revealed. Partial prices or phone numbers are never interpretable. */
data class TextReveal(
    val priceMode: String = "block_masked",
    val phoneMode: String = "block_masked"
)

/** Ending strategy of the film (freeze, selective dimming, slat closure, plain scene end...). */
data class Finale(
    val strategy: String = "scene_end",
    val params: Map<String, Double> = emptyMap()
)

/**
 * One declared transition of a profile.
 *
 * [contractMotif] matches `TransitionSpec.motifId` of the historical contract;
 * [contractTransition] matches a `TransitionType` name/wire name. When either
 * matches a real plan transition, the plan window is authoritative. Explicit
 * [startFrame]/[endFrameExclusive] windows are validated/clamped against the
 * plan by the registry; `-1` means "no explicit window declared".
 */
data class MotionTransition(
    val id: String,
    val family: MotionFamily,
    val contractMotif: String = "",
    val contractTransition: String = "",
    val startFrame: Int = -1,
    val endFrameExclusive: Int = -1,
    val performanceClass: PerformanceClass = PerformanceClass.P1,
    val evidenceLevel: Int = 1,
    val fallbackFamily: MotionFamily = MotionFamily.HARD_CUT,
    val colorHex: String = "",
    val params: Map<String, Double> = emptyMap()
)

/** Versioned Motion configuration of one technical package. */
data class MotionProfile(
    val packageId: String,
    val profileVersion: String = "1.0.0",
    val palette: Map<String, String> = emptyMap(),
    val priceBadge: PriceBadge = PriceBadge(),
    val productTitle: ProductTitle = ProductTitle(),
    val textReveal: TextReveal = TextReveal(),
    val finale: Finale = Finale(),
    val transitions: List<MotionTransition> = emptyList(),
    /** Free-form notes (e.g. timeline approval state preserved from the package contract). */
    val notes: Map<String, String> = emptyMap()
)
