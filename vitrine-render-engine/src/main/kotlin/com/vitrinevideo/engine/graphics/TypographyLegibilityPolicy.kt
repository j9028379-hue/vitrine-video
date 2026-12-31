package com.vitrinevideo.engine.graphics

import com.vitrinevideo.engine.interpreter.TextOverlaySpec
import com.vitrinevideo.engine.interpreter.TextStyleSpec

/**
 * Controlled, copy-only typography policy for legibility on phone screens.
 *
 * Applied to a COPY of the parsed [TextOverlaySpec] at overlay construction
 * time (render and live preview alike). The parsed master plan is never
 * mutated, package JSON files are never rewritten, and every identity-bearing
 * property (fonts, colours, relief, positions, anchors, frame windows,
 * transitions, animations) is preserved verbatim. The ONLY properties this
 * policy may change on the copy are text sizes and, proportionally, the line
 * spacing declared by the same style:
 *
 * - declared size < [MIN_READABLE_FONT_PX]: raised to [MIN_READABLE_FONT_PX]
 *   (the smallest size that stays readable on a phone; e.g. a 21px price
 *   label or a 12px shop-name micro-caption becomes readable without
 *   redesigning the window, and the window's width fitting still applies);
 * - [MIN_READABLE_FONT_PX] <= declared size < [SMALL_TEXT_CEILING_PX]:
 *   multiplied by [SMALL_TEXT_SCALE] (+15%), the gentle enlargement reserved
 *   to secondary texts (catchlines, districts, calls to action...);
 * - declared size >= [SMALL_TEXT_CEILING_PX]: untouched. Titles, hero products
 *   and main prices keep their exact declared size, so the visual hierarchy
 *   and every designer-approved proportion are preserved.
 *
 * Paired price blocks (before/after struck prices) share ONE factor derived
 * from the after-price, so their exact size ratio is never altered. The
 * separate currency size of a split price lockup follows the factor of its
 * own window style. Width limits ([TextStyleSpec.maxWidthPx]), height caps,
 * `emRefPx` (wave trajectories) and baselines are never modified: the normal
 * fitting in [TextFieldResolver.layoutWindow] still decides the final size
 * inside the declared window.
 */
object TypographyLegibilityPolicy {

    /** Smallest readable declared size on the 720px-wide render canvas. */
    const val MIN_READABLE_FONT_PX: Double = 28.0

    /** Enlargement reserved to small (but already readable) declared sizes. */
    const val SMALL_TEXT_SCALE: Double = 1.15

    /** At or above this declared size, the designer's size is already legible and stays exact. */
    const val SMALL_TEXT_CEILING_PX: Double = 56.0

    /** Factor applied to one declared size. Always >= 1.0: this policy never shrinks. */
    fun scaleFor(declaredFontSizePx: Double): Double = when {
        declaredFontSizePx <= 0.0 -> 1.0
        declaredFontSizePx < MIN_READABLE_FONT_PX -> MIN_READABLE_FONT_PX / declaredFontSizePx
        declaredFontSizePx < SMALL_TEXT_CEILING_PX -> SMALL_TEXT_SCALE
        else -> 1.0
    }

    /**
     * Returns a legibility-adjusted COPY of [spec]. The receiver is never
     * mutated. When no declared size needs adjustment the receiver itself is
     * returned (no allocation, identical rendering).
     */
    fun applyToSpec(spec: TextOverlaySpec): TextOverlaySpec {
        val newDefault = scaledStyle(spec.defaultStyle)
        val newEndStyle = spec.endSectionStyle?.let { scaledStyle(it) }
        var windowsChanged = false
        val newWindows = spec.windows.map { window ->
            val scaled = scaledWindow(window)
            if (scaled !== window) windowsChanged = true
            scaled
        }
        val stylesChanged = newDefault !== spec.defaultStyle || newEndStyle !== spec.endSectionStyle
        if (!stylesChanged && !windowsChanged) return spec
        return spec.copy(
            defaultStyle = newDefault,
            endSectionStyle = newEndStyle,
            windows = newWindows
        )
    }

    private fun scaledStyle(style: TextStyleSpec): TextStyleSpec {
        val factor = scaleFor(style.fontSizePx)
        if (factor == 1.0) return style
        return style.copy(
            fontSizePx = style.fontSizePx * factor,
            lineSpacingPx = style.lineSpacingPx * factor
        )
    }

    private fun scaledWindow(window: com.vitrinevideo.engine.interpreter.TextWindowSpec): com.vitrinevideo.engine.interpreter.TextWindowSpec {
        var result = window
        val override = window.overrideStyle
        val overrideFactor = override?.let { scaleFor(it.fontSizePx) } ?: 1.0
        if (override != null && overrideFactor != 1.0) {
            result = result.copy(overrideStyle = scaledStyle(override))
        }
        // Split price/currency lockup: the currency size follows its window style factor.
        window.priceCurrencySizePx?.let { size ->
            if (overrideFactor != 1.0) {
                result = result.copy(priceCurrencySizePx = size * overrideFactor)
            }
        }
        // Paired struck-price block: one shared factor (from the after-price)
        // so the before/after hierarchy ratio is preserved exactly.
        val before = window.beforePriceFontPx
        val after = window.afterPriceFontPx
        if (before != null && after != null) {
            val priceFactor = scaleFor(after)
            if (priceFactor != 1.0) {
                result = result.copy(
                    beforePriceFontPx = before * priceFactor,
                    afterPriceFontPx = after * priceFactor
                )
            }
        } else if (before != null) {
            val f = scaleFor(before)
            if (f != 1.0) result = result.copy(beforePriceFontPx = before * f)
        } else if (after != null) {
            val f = scaleFor(after)
            if (f != 1.0) result = result.copy(afterPriceFontPx = after * f)
        }
        window.conditionFontPx?.let { size ->
            val f = scaleFor(size)
            if (f != 1.0) result = result.copy(conditionFontPx = size * f)
        }
        return result
    }
}
