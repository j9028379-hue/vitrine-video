package com.vitrinevideo.engine.graphics

import com.vitrinevideo.engine.interpreter.TextOverlaySpec
import kotlin.math.max

/**
 * Minimal-displacement vertical de-overlap repair (V2).
 *
 * The audit of the eight production packages showed simultaneous text
 * windows whose glyph boxes overlap at rest (the end-of-video stack is the
 * worst case: a two-line product, the fixed CTA, the price, the phone and
 * the shop name all crowd the last frames). Instead of touching package
 * JSON (forbidden: master contracts stay byte-identical), the renderer
 * computes, on its COPY of the layout, the smallest vertical shifts that
 * separate every demonstrably overlapping simultaneous pair:
 *
 * - only windows that overlap in TIME and in HORIZONTAL glyph span and
 *   whose rest boxes actually intersect are moved ("zones distinctes");
 * - within a conflict cluster the windows keep their order and their
 *   relative spacing as much as possible: a downward pass pushes each
 *   window just enough; if the cluster would leave the canvas, an upward
 *   pass pulls it back from the bottom edge, then a final pass anchors the
 *   first window at the top edge. Gaps never go below 0px;
 * - windows outside any conflict are returned UNTOUCHED (same instance),
 *   so conforming templates render pixel-identically;
 * - T4 windows (`textKind != null`) are excluded: they are drawn by their
 *   own cursor layout, not by `baseY`.
 *
 * Rest boxes mirror the renderer exactly: first baseline =
 * `baseY + shift`, line step from [TextFieldResolver.lineSpacingPxAt],
 * centre offset as in the draw loop; ascent/descent use conservative
 * factors of the final font size. Entry/rise animations are transient
 * motions over the rest layout and are preserved as designed.
 */
object TextOverlapRepair {

    /** Minimum vertical gap kept between repaired neighbours (px). */
    const val MIN_GAP_PX: Float = 2f

    private const val ASCENT_FACTOR = 1.15f
    private const val DESCENT_FACTOR = 0.45f

    /**
     * Returns [windows] with `shiftYPx` set on the copies of windows that
     * had to move. [measureWidth] measures a line of a resolved window at
     * its final size (renderer paint) for the horizontal span test.
     */
    fun repair(
        windows: List<ResolvedTextWindow>,
        spec: TextOverlaySpec,
        canvasWidthPx: Float,
        canvasHeightPx: Int,
        measureWidth: (ResolvedTextWindow, String) -> Float
    ): List<ResolvedTextWindow> {
        val candidates = windows.filter { it.spec.textKind == null }
        if (candidates.size < 2) return windows

        fun lineStep(rw: ResolvedTextWindow): Float =
            TextFieldResolver.lineSpacingPxAt(rw.spec, spec, rw.fontSizePx)

        fun top(rw: ResolvedTextWindow): Float {
            val centerOffset = max(0, rw.lines.size - 2) / 2f
            return rw.baseY - centerOffset * lineStep(rw) - rw.fontSizePx * ASCENT_FACTOR
        }

        fun bottom(rw: ResolvedTextWindow): Float {
            val centerOffset = max(0, rw.lines.size - 2) / 2f
            val lastBaseline = rw.baseY + (max(0, rw.lines.size - 1) - centerOffset) * lineStep(rw)
            return lastBaseline + rw.fontSizePx * DESCENT_FACTOR
        }

        fun xSpan(rw: ResolvedTextWindow): Pair<Float, Float> {
            val widest = rw.lines.maxOfOrNull { measureWidth(rw, it) } ?: 0f
            val left = rw.spec.leftXPx?.toFloat()
                ?: ((rw.spec.centerX?.toFloat() ?: canvasWidthPx * 0.5f) - widest * 0.5f)
            return left to (left + widest)
        }

        fun timeOverlap(a: ResolvedTextWindow, b: ResolvedTextWindow): Boolean =
            a.spec.startFrame < b.spec.endFrameExcluded && b.spec.startFrame < a.spec.endFrameExcluded

        fun xOverlap(a: ResolvedTextWindow, b: ResolvedTextWindow): Boolean {
            val (aL, aR) = xSpan(a); val (bL, bR) = xSpan(b)
            return aL < bR && bL < aR
        }

        // Union-find clusters of demonstrably overlapping simultaneous windows.
        val parent = IntArray(candidates.size) { it }
        fun find(i: Int): Int {
            var r = i
            while (parent[r] != r) r = parent[r]
            var c = i
            while (parent[c] != r) { val n = parent[c]; parent[c] = r; c = n }
            return r
        }
        var anyConflict = false
        for (i in candidates.indices) {
            for (j in i + 1 until candidates.size) {
                val a = candidates[i]; val b = candidates[j]
                if (!timeOverlap(a, b) || !xOverlap(a, b)) continue
                val overlap = minOf(bottom(a), bottom(b)) - maxOf(top(a), top(b))
                if (overlap > 0f) {
                    anyConflict = true
                    val ra = find(i); val rb = find(j)
                    if (ra != rb) parent[rb] = ra
                }
            }
        }
        if (!anyConflict) return windows

        val shifts = HashMap<ResolvedTextWindow, Float>()
        val heightPx = canvasHeightPx.toFloat()
        candidates.withIndex().groupBy { find(it.index) }.values
            .map { entries -> entries.map { it.value } }
            .filter { it.size >= 2 }
            .forEach { cluster ->
                val ordered = cluster.sortedBy { top(it) }
                val shift = HashMap<ResolvedTextWindow, Float>().apply {
                    ordered.forEach { put(it, 0f) }
                }
                // Downward pass: each window just enough below its predecessor.
                var prevBottom = Float.NEGATIVE_INFINITY
                for (rw in ordered) {
                    val effTop = top(rw) + shift.getValue(rw)
                    if (effTop < prevBottom + MIN_GAP_PX) {
                        shift[rw] = shift.getValue(rw) + (prevBottom + MIN_GAP_PX - effTop)
                    }
                    prevBottom = bottom(rw) + shift.getValue(rw)
                }
                // Upward pass when the cluster leaves the canvas at the bottom.
                if (ordered.isNotEmpty() && bottom(ordered.last()) + shift.getValue(ordered.last()) > heightPx) {
                    var nextTop = Float.POSITIVE_INFINITY
                    for (rw in ordered.asReversed()) {
                        var ns = shift.getValue(rw)
                        val effBottom = bottom(rw) + ns
                        if (effBottom > nextTop - MIN_GAP_PX) {
                            ns -= effBottom - (nextTop - MIN_GAP_PX)
                        }
                        if (rw === ordered.last() && bottom(rw) + ns > heightPx) {
                            ns -= bottom(rw) + ns - heightPx
                        }
                        shift[rw] = ns
                        nextTop = top(rw) + ns
                    }
                }
                // Final anchor: the first window never leaves the top edge.
                val first = ordered.first()
                val firstTop = top(first) + shift.getValue(first)
                if (firstTop < 0f) {
                    val d = -firstTop
                    ordered.forEach { shift[it] = shift.getValue(it) + d }
                }
                shifts.putAll(shift)
            }

        if (shifts.isEmpty()) return windows
        return windows.map { rw ->
            val s = shifts[rw]
            if (s != null && s != 0f) rw.copy(shiftYPx = s) else rw
        }
    }
}
