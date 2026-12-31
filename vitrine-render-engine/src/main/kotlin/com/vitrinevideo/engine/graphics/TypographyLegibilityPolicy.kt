package com.vitrinevideo.engine.graphics

import com.vitrinevideo.engine.interpreter.TextOverlaySpec
import com.vitrinevideo.engine.interpreter.TextStyleSpec
import com.vitrinevideo.engine.interpreter.TextWindowSpec
import java.util.Locale

/** Rôle typographique d'une fenêtre, déduit du contrat du package (jamais inventé). */
enum class TypographyRole(val floorPx: Double) {
    SHOP_NAME(40.0),
    PRODUCT(40.0),
    TITLE(40.0),
    CATCHPHRASE(36.0),
    PRICE(44.0),
    OLD_PRICE(32.0),
    PROMOTION(40.0),
    DISTRICT(32.0),
    PHONE(40.0),
    CALL_TO_ACTION(36.0),
    CONTENT(32.0),
    MENTION(28.0),
    UNKNOWN(28.0)
}

/**
 * Controlled, copy-only typography policy for legibility on phone screens.
 *
 * Applied to a COPY of the parsed [TextOverlaySpec] at overlay construction
 * time (render and live preview alike). The parsed master plan is never
 * mutated, package JSON files are never rewritten, and every identity-bearing
 * property (fonts, colours, relief, positions, anchors, frame windows,
 * transitions, animations) is preserved verbatim. The ONLY properties this
 * policy may change on the copy are text sizes and, proportionally, the line
 * spacing declared by the same style — plus, when a window's commercial role
 * requires a higher start size than its (possibly shared) style provides, a
 * per-window `overrideStyle` created on the copy and a raised
 * `minFontSizePx` floor copied onto that window.
 *
 * Two combined rules decide the start size of every window:
 * - V1 gentle scaling by declared size ([scaleFor]): below 28px raised to
 *   28px, [28,56) multiplied by 1.15, >= 56px untouched;
 * - V2 role floor ([TypographyRole.floorPx]): the start size is raised to
 *   the floor of the window's role when the V1 result is still below it
 *   (shop name / product / phone / price / promotion need a larger minimum
 *   than a mere label). Roles come from the package contract itself
 *   (field keys, fixed template copy, T4 text kinds), never invented.
 *
 * Paired price blocks (before/after struck prices) share ONE factor derived
 * from the after-price, so their exact size ratio is never altered. The
 * separate currency size of a split price lockup follows the factor of its
 * own window. Width limits ([TextStyleSpec.maxWidthPx]), height caps,
 * `emRefPx` (wave trajectories) and baselines are never modified: the
 * fitting in [TextFieldResolver.layoutWindow] still decides the final size
 * inside the declared window, with the copied role floor as its minimum.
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
     * Commercial role of a window, derived deterministically from its own
     * contract data: field key, fixed template copy and T4 text kind.
     */
    fun roleOf(window: TextWindowSpec): TypographyRole {
        when (window.textKind?.lowercase(Locale.ROOT)) {
            "prix" -> return TypographyRole.PRICE
            "annonce" -> return TypographyRole.PROMOTION
            "produit" -> return TypographyRole.PRODUCT
            "detail" -> return TypographyRole.TITLE
            "adresse" -> return TypographyRole.SHOP_NAME
            "contact" -> return TypographyRole.PHONE
        }
        val key = window.fieldKey.lowercase(Locale.ROOT)
        val byKey = when (key) {
            "nom", "salon", "commerce", "boutique" -> TypographyRole.SHOP_NAME
            "produit", "service" -> TypographyRole.PRODUCT
            "prix", "promo" -> TypographyRole.PRICE
            "habituel" -> TypographyRole.OLD_PRICE
            "accroche" -> TypographyRole.CATCHPHRASE
            "offre" -> TypographyRole.PROMOTION
            "contenu", "demonstration", "detail", "geste", "resultat" -> TypographyRole.CONTENT
            "detail_heading", "result_heading" -> TypographyRole.TITLE
            "offer_label" -> TypographyRole.MENTION
            "quartier", "ville", "localisation" -> TypographyRole.DISTRICT
            "whatsapp", "contact", "numero", "telephone", "phone" -> TypographyRole.PHONE
            else -> null
        }
        if (byKey != null) return byKey
        // Fixed merchant-facing copy declared by the template itself.
        val fixedText = window.templateLines?.joinToString(" ")?.trim().orEmpty()
        if (fixedText.isNotBlank() && !fixedText.contains("{")) {
            val upper = fixedText.uppercase(Locale.ROOT)
            if (upper.contains("COMMANDER") || upper.contains("ECRIS-NOUS") || upper.contains("ÉCRIS-NOUS")) {
                return TypographyRole.CALL_TO_ACTION
            }
            if (upper.contains("WHATSAPP") && fixedText.any { it.isLetter() }) {
                return TypographyRole.CALL_TO_ACTION
            }
            return if (fixedText.length <= 24) TypographyRole.MENTION else TypographyRole.CONTENT
        }
        return TypographyRole.UNKNOWN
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
            val scaled = scaledWindow(spec, window, newDefault, newEndStyle)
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

    /** [style] raised so its font size reaches at least [floorPx], spacing proportionally. */
    private fun raisedToFloor(style: TextStyleSpec, floorPx: Double): TextStyleSpec {
        if (style.fontSizePx >= floorPx || style.fontSizePx <= 0.0) return style
        val factor = floorPx / style.fontSizePx
        return style.copy(
            fontSizePx = floorPx,
            lineSpacingPx = style.lineSpacingPx * factor
        )
    }

    private fun scaledWindow(
        spec: TextOverlaySpec,
        window: TextWindowSpec,
        copiedDefault: TextStyleSpec,
        copiedEndStyle: TextStyleSpec?
    ): TextWindowSpec {
        var result = window
        val role = roleOf(window)
        val floorPx = role.floorPx

        // --- Start size: V1 scaling, then the role floor, on the COPY only. ---
        val originalOverride = window.overrideStyle
        val windowFactor: Double
        if (originalOverride != null) {
            var style = scaledStyle(originalOverride)
            style = raisedToFloor(style, floorPx)
            windowFactor = if (originalOverride.fontSizePx > 0.0) {
                style.fontSizePx / originalOverride.fontSizePx
            } else 1.0
            if (style !== originalOverride) result = result.copy(overrideStyle = style)
        } else {
            // Shared style: only materialise a per-window override when the
            // role floor exceeds what the copied shared style already gives.
            val useEndStyle = spec.endSectionStyle != null &&
                spec.endSectionStartFrame != null &&
                window.startFrame >= spec.endSectionStartFrame
            val sharedOriginal = if (useEndStyle) spec.endSectionStyle!! else spec.defaultStyle
            val sharedCopied = if (useEndStyle) (copiedEndStyle ?: copiedDefault) else copiedDefault
            val sharedFactor = if (sharedOriginal.fontSizePx > 0.0) {
                sharedCopied.fontSizePx / sharedOriginal.fontSizePx
            } else 1.0
            if (sharedCopied.fontSizePx < floorPx) {
                val style = raisedToFloor(sharedCopied, floorPx)
                result = result.copy(overrideStyle = style)
                windowFactor = if (sharedCopied.fontSizePx > 0.0) style.fontSizePx / sharedOriginal.fontSizePx else sharedFactor
            } else {
                windowFactor = sharedFactor
            }
        }

        // Role floor becomes the window's fitting minimum on the copy.
        val declaredMin = window.minFontSizePx ?: 0.0
        if (floorPx > declaredMin) {
            result = result.copy(minFontSizePx = floorPx)
        }

        // Split price/currency lockup: the currency size follows its window factor.
        window.priceCurrencySizePx?.let { size ->
            if (windowFactor != 1.0) {
                result = result.copy(priceCurrencySizePx = size * windowFactor)
            }
        }
        // Paired struck-price block: one shared factor (from the after-price,
        // raised to the PRICE floor when needed) so the before/after
        // hierarchy ratio is preserved exactly.
        val before = window.beforePriceFontPx
        val after = window.afterPriceFontPx
        if (before != null && after != null) {
            var priceFactor = scaleFor(after)
            if (after > 0.0 && after * priceFactor < TypographyRole.PRICE.floorPx) {
                priceFactor = TypographyRole.PRICE.floorPx / after
            }
            if (priceFactor != 1.0) {
                result = result.copy(
                    beforePriceFontPx = before * priceFactor,
                    afterPriceFontPx = after * priceFactor
                )
            }
        } else if (before != null) {
            var f = scaleFor(before)
            if (before > 0.0 && before * f < TypographyRole.OLD_PRICE.floorPx) {
                f = TypographyRole.OLD_PRICE.floorPx / before
            }
            if (f != 1.0) result = result.copy(beforePriceFontPx = before * f)
        } else if (after != null) {
            var f = scaleFor(after)
            if (after > 0.0 && after * f < TypographyRole.PRICE.floorPx) {
                f = TypographyRole.PRICE.floorPx / after
            }
            if (f != 1.0) result = result.copy(afterPriceFontPx = after * f)
        }
        window.conditionFontPx?.let { size ->
            var f = scaleFor(size)
            if (size > 0.0 && size * f < TypographyRole.MENTION.floorPx) {
                f = TypographyRole.MENTION.floorPx / size
            }
            if (f != 1.0) result = result.copy(conditionFontPx = size * f)
        }
        return result
    }
}
