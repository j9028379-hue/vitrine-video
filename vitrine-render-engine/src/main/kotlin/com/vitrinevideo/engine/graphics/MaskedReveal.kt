package com.vitrinevideo.engine.graphics

import kotlin.math.max

/**
 * Safe progressive masked assembly of merchant values (price / phone):
 * the final value is built group by group, each group appearing whole in
 * its final position while the not-yet-revealed suffix stays covered by an
 * opaque mask drawn by the overlay. A partially built amount or number is
 * therefore never readable as a (false) complete commercial value, and the
 * currency suffix is only revealed attached to the last digit group.
 *
 * Pure logic only — tokenisation, visibility thresholds and the reveal
 * clock — so the safety invariants are unit-testable without a canvas.
 */
object MaskedReveal {

    /**
     * Splits [value] into reveal tokens: each token is a non-digit run
     * (separator/prefix) attached to the following digit run. A trailing
     * non-digit run (currency) attaches to the last token, so the currency
     * is never detached from its amount. A value without digits is one token.
     */
    fun tokenize(value: String): List<String> {
        if (value.isEmpty()) return emptyList()
        val runs = ArrayList<String>()
        var i = 0
        while (i < value.length) {
            val digit = value[i].isDigit()
            var j = i
            while (j < value.length && value[j].isDigit() == digit) j++
            runs += value.substring(i, j)
            i = j
        }
        val out = ArrayList<String>()
        var pending = ""
        for (run in runs) {
            if (run.first().isDigit()) {
                out += pending + run
                pending = ""
            } else {
                pending += run
            }
        }
        if (pending.isNotEmpty()) {
            if (out.isEmpty()) out += pending else out[out.lastIndex] = out.last() + pending
        }
        return out
    }

    /**
     * Number of leading characters visible at [progress] in [0..1]: whole
     * tokens only, token `i` (of `n`) visible once progress reaches
     * `(i + 1) / n`. At progress < 1 the last token stays hidden, so a
     * single-group value is revealed as one block at the very end.
     */
    fun visibleCharCount(value: String, progress: Float): Int {
        val tokens = tokenize(value)
        if (tokens.isEmpty()) return 0
        val p = progress.coerceIn(0f, 1f)
        if (p >= 1f) return value.length
        var chars = 0
        tokens.forEachIndexed { index, token ->
            if (p >= (index + 1f) / tokens.size) chars += token.length
        }
        return chars
    }

    /**
     * Reveal clock: cubic ease-out over the window entry duration, with a
     * minimum assembly span so digit groups are actually seen assembling
     * even when the contract entry itself is an instant cut.
     */
    fun revealProgress(elapsedFrames: Int, enterFrames: Int?): Float {
        val duration = max(enterFrames ?: 0, 18)
        val raw = (elapsedFrames.coerceAtLeast(0).toFloat() / duration).coerceIn(0f, 1f)
        return 1f - (1f - raw) * (1f - raw) * (1f - raw)
    }
}
