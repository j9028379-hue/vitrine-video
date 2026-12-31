package com.vitrinevideo.engine.graphics

import com.vitrinevideo.engine.interpreter.TextOverlaySpec
import com.vitrinevideo.engine.interpreter.TextWindowSpec
import java.util.Locale

data class ResolvedTextWindow(
    val spec: TextWindowSpec,
    val lines: List<String>,
    val fontSizePx: Float,
    val baseY: Float,
    /** Minimal vertical displacement applied by [TextOverlapRepair] when this
     *  window demonstrably overlapped a simultaneous neighbour (0 = untouched). */
    val shiftYPx: Float = 0f,
    /** Per-window fitting diagnostic (null when the text fits): attached to
     *  THIS resolved window only — never shared through global mutable state,
     *  so diagnostics cannot leak from one render into the next. */
    val fittingDiagnostic: TextFieldResolver.FittingDiagnostic? = null,
    /** Set when this window could not be fully separated inside the canvas
     *  (see [TextOverlapRepair]); null in every separable composition. */
    val unresolvedOverlapDiagnostic: UnresolvedOverlapDiagnostic? = null
)

/**
 * Pure Kotlin text resolver & multi-line wrapper implementing:
 * - `liaison_champs` resolution
 * - Optional field omission (e.g. empty `prix` -> omitted cleanly, never placeholder text)
 * - Template placeholders `{key}` (for T5-style inline `lignes`)
 * - 1..N line balanced splitting + font auto-shrink fitting within `largeur_max_px`
 */
object TextFieldResolver {

    /**
     * Absolute legibility floor (px on the 720-wide render canvas). Fitting may
     * never shrink a text below this size: a reduction that reaches the floor
     * without resolving the overflow is not a fit, it is unreadable text.
     * Declared sizes below the floor still start at their declared size (the
     * fitting loops only shrink); the copy-level legibility policy is what
     * raises small declared sizes before layout.
     */
    const val ABSOLUTE_MIN_FONT_PX: Float = 24f

    /**
     * Precise per-window diagnostic produced when a legible size cannot fit
     * the window (V2 safety rule): the field and the exact dimensions that
     * do not fit are reported on the resolved window itself, instead of a
     * silent overflow, an overlap or a microscopic shrinkage. The merchant's
     * text content is deliberately NOT stored (only its length): diagnostics
     * identify the window (field key + frame range + dimensions), never the
     * commercial copy. A correctly fitted window carries no diagnostic.
     */
    data class FittingDiagnostic(
        val fieldKey: String,
        val textLength: Int,
        val finalSizePx: Float,
        val minimumSizePx: Float,
        val maxWidthPx: Float,
        val widestLinePx: Float,
        val maxHeightPx: Float?,
        val occupiedHeightPx: Float,
        val frames: String
    )

    private fun diagnoseIfDoesNotFit(
        window: TextWindowSpec,
        spec: TextOverlaySpec,
        text: String,
        finalSize: Float,
        minimumSize: Float,
        maxW: Float,
        lines: List<String>,
        measureWidth: (String, Float) -> Float,
        maxHeight: Float
    ): FittingDiagnostic? {
        val widest = lines.maxOfOrNull { measureWidth(it, finalSize) } ?: 0f
        val occupied = lines.size * lineSpacingPxAt(window, spec, finalSize)
        val widthOverflow = widest > maxW
        val heightOverflow = maxHeight.isFinite() && occupied > maxHeight
        if (!widthOverflow && !heightOverflow) return null
        return FittingDiagnostic(
            fieldKey = window.fieldKey,
            textLength = text.length,
            finalSizePx = finalSize,
            minimumSizePx = minimumSize,
            maxWidthPx = maxW,
            widestLinePx = widest,
            maxHeightPx = if (maxHeight.isFinite()) maxHeight else null,
            occupiedHeightPx = occupied,
            frames = "${window.startFrame}..${window.endFrameExcluded}"
        )
    }

    /**
     * Effective line spacing for [window] at a concrete [fontSizePx]: the
     * declared spacing of the effective style scaled by sz/declaredSize.
     * Single source of truth shared by fitting ([layoutWindow]) and drawing
     * (overlay), so the height a text occupies while fitting is exactly the
     * height it occupies on screen. At the declared size this returns the
     * declared spacing unchanged, preserving every existing composition.
     */
    fun lineSpacingPxAt(
        window: TextWindowSpec,
        spec: TextOverlaySpec,
        fontSizePx: Float
    ): Float {
        val useEndStyle = spec.endSectionStyle != null &&
            spec.endSectionStartFrame != null &&
            window.startFrame >= spec.endSectionStartFrame
        val style = window.overrideStyle ?: if (useEndStyle) spec.endSectionStyle!! else spec.defaultStyle
        val declared = style.fontSizePx.toFloat()
        val base = style.lineSpacingPx.toFloat()
        return if (declared > 0f) base * (fontSizePx / declared) else base
    }

    fun resolveFieldText(
        window: TextWindowSpec,
        spec: TextOverlaySpec,
        responses: Map<String, String>
    ): String {
        if (window.whiteTextTemplate != null || window.accentTextTemplate != null) {
            fun render(template: String?): String = template.orEmpty().replace(Regex("\\{([a-zA-Z0-9_]+)\\}")) { m ->
                responses[m.groupValues[1]]?.trim().orEmpty()
            }.trim()
            val toCase: (String) -> String = if (spec.caseMode.equals("majuscules", ignoreCase = true)) {
                { it.uppercase(Locale.ROOT) }
            } else {
                { it }
            }
            val white = toCase(render(window.whiteTextTemplate))
            val accent = toCase(render(window.accentTextTemplate))
            return listOf(white, accent).filter { it.isNotBlank() }.joinToString(" ")
        }
        val tplLines = window.templateLines
        if (tplLines != null) {
            val rendered = tplLines.map { line ->
                Regex("\\{([a-zA-Z0-9_]+)\\}").replace(line) { m ->
                    displayValue(m.groupValues[1], responses[m.groupValues[1]], window)
                }.trim()
            }.filter { it.isNotEmpty() }
            return rendered.joinToString("\n")
        }

        val keys = spec.fieldBindings[window.fieldKey]
        if (keys == null) {
            return displayValue(window.fieldKey, responses[window.fieldKey], window)
        }
        val resolvedValues = keys.mapNotNull { k -> displayValue(k, responses[k], window).takeIf { it.isNotEmpty() } }
        val values = if (window.firstNonEmptyBinding) resolvedValues.take(1) else resolvedValues
        if (values.isEmpty()) return ""
        val joined = values.joinToString(window.joinSeparator)
        return if (!window.skipAutoWhatsappPrefix && (window.fieldKey == "contact" || window.fieldKey == "whatsapp") &&
            !joined.startsWith("WhatsApp", ignoreCase = true)
        ) {
            "WhatsApp\n$joined"
        } else {
            joined
        }
    }

    /** Applies only display transforms declared on this text window; source answers are never mutated. */
    private fun displayValue(key: String, raw: String?, window: TextWindowSpec): String {
        var value = raw?.trim().orEmpty()
        if (key == "prix" && window.groupNumericPrice && value.isNotEmpty()) {
            val groupedInteger = Regex("^[0-9]+$|^[0-9]{1,3}(?:[ \u00A0,.'’][0-9]{3})+$")
            if (groupedInteger.matches(value)) {
                val digits = value.replace(Regex("[ \u00A0,.'’]"), "")
                value = digits.reversed().chunked(3).joinToString("\u00A0").reversed()
            }
        }
        val prefix = window.pricePrefixWhenAbsent
        if (key == "prix" && prefix != null && value.isNotEmpty() &&
            !value.startsWith(prefix, ignoreCase = true)
        ) {
            value = "$prefix $value"
        }
        val currency = window.appendCurrencyWhenAbsent
        if (key == "prix" && currency != null && value.isNotEmpty() &&
            !value.contains(currency, ignoreCase = true)
        ) {
            value = "$value $currency"
        }
        return value
    }

    fun layoutWindow(
        window: TextWindowSpec,
        spec: TextOverlaySpec,
        responses: Map<String, String>,
        measureWidth: (text: String, fontSizePx: Float) -> Float
    ): ResolvedTextWindow? {
        val text = resolveFieldText(window, spec, responses)
        if (text.isBlank()) return null

        val useEndStyle = spec.endSectionStyle != null &&
            spec.endSectionStartFrame != null &&
            window.startFrame >= spec.endSectionStartFrame
        val style = window.overrideStyle ?: if (useEndStyle) spec.endSectionStyle!! else spec.defaultStyle

        val maxLines = window.maxLines ?: spec.maxLinesByField[window.fieldKey] ?: 2
        val maxW = style.maxWidthPx.toFloat()
        var sz = style.fontSizePx.toFloat()
        val minimumSize = maxOf(ABSOLUTE_MIN_FONT_PX, window.minFontSizePx?.toFloat() ?: ABSOLUTE_MIN_FONT_PX)

        var lines = splitBalancedLines(text, maxLines, sz, maxW, measureWidth)
        while (sz > minimumSize && lines.any { measureWidth(it, sz) > maxW }) {
            sz -= 1f
            lines = splitBalancedLines(text, maxLines, sz, maxW, measureWidth)
        }
        val maxHeight = window.maxHeightPx?.toFloat() ?: Float.POSITIVE_INFINITY
        // Height fitting must converge: the effective line spacing follows sz
        // proportionally, so each step actually reduces the occupied height.
        // (The previous fixed-spacing loop could never satisfy its condition
        // and collapsed any multi-line text to the hard floor.)
        while (sz > minimumSize && lines.size * lineSpacingPxAt(window, spec, sz) > maxHeight) sz -= 1f

        val fittingDiagnostic = diagnoseIfDoesNotFit(window, spec, text, sz, minimumSize, maxW, lines, measureWidth, maxHeight)

        val baseY = when {
            window.customY != null -> window.customY.toFloat()
            lines.size == 1 -> style.singleLineBaseY.toFloat()
            else -> style.twoLineBaseY.toFloat()
        }

        return ResolvedTextWindow(
            spec = window,
            lines = lines,
            fontSizePx = sz,
            baseY = baseY,
            fittingDiagnostic = fittingDiagnostic
        )
    }

    private fun splitBalancedLines(
        text: String,
        maxLines: Int,
        fontSizePx: Float,
        maxWidthPx: Float,
        measureWidth: (String, Float) -> Float
    ): List<String> {
        if ('\n' in text) {
            return text.split('\n').map { it.trim() }.filter { it.isNotEmpty() }
        }
        val words = text.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (words.isEmpty()) return emptyList()
        if (measureWidth(text.trim(), fontSizePx) <= maxWidthPx || maxLines <= 1 || words.size == 1) {
            return listOf(words.joinToString(" "))
        }
        if (maxLines == 2) {
            var bestIdx = 1
            var bestMax = Float.MAX_VALUE
            for (i in 1 until words.size) {
                val l1 = words.subList(0, i).joinToString(" ")
                val l2 = words.subList(i, words.size).joinToString(" ")
                val m = maxOf(measureWidth(l1, fontSizePx), measureWidth(l2, fontSizePx))
                if (m < bestMax) {
                    bestMax = m
                    bestIdx = i
                }
            }
            return listOf(
                words.subList(0, bestIdx).joinToString(" "),
                words.subList(bestIdx, words.size).joinToString(" ")
            )
        }
        if (maxLines == 3 && words.size >= 3) {
            var bestSplit: List<String>? = null
            var bestMax = Float.MAX_VALUE
            for (i in 1 until words.size - 1) {
                for (j in i + 1 until words.size) {
                    val l1 = words.subList(0, i).joinToString(" ")
                    val l2 = words.subList(i, j).joinToString(" ")
                    val l3 = words.subList(j, words.size).joinToString(" ")
                    val m = maxOf(
                        measureWidth(l1, fontSizePx),
                        measureWidth(l2, fontSizePx),
                        measureWidth(l3, fontSizePx)
                    )
                    if (m < bestMax) {
                        bestMax = m
                        bestSplit = listOf(l1, l2, l3)
                    }
                }
            }
            if (bestSplit != null) return bestSplit
        }
        // Greedy line wrapping up to maxLines
        val out = mutableListOf<String>()
        var current = StringBuilder()
        for (w in words) {
            val candidate = if (current.isEmpty()) w else "$current $w"
            if (current.isNotEmpty() && measureWidth(candidate, fontSizePx) > maxWidthPx && out.size + 1 < maxLines) {
                out += current.toString()
                current = StringBuilder(w)
            } else {
                if (current.isNotEmpty()) current.append(' ')
                current.append(w)
            }
        }
        if (current.isNotEmpty()) out += current.toString()
        return out
    }
}
