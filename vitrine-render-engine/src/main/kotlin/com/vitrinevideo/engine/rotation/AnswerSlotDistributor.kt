package com.vitrinevideo.engine.rotation

import com.vitrinevideo.engine.interpreter.TextMotionGroupSpec
import com.vitrinevideo.engine.interpreter.TextOverlaySpec
import com.vitrinevideo.engine.interpreter.TextStyleSpec
import com.vitrinevideo.engine.interpreter.TextWindowSpec
import kotlin.math.max
import kotlin.math.min

/**
 * Pours the merchant's own answers into the text slots of a montage borrowed from another template.
 *
 * The borrowed montage supplies when, where and how a text appears. The chosen template keeps its
 * questions, answers, order and fonts. Slots are filled by position, never by question name, so no
 * answer is dropped when the two templates ask different things. The other template's own wording
 * (labels, calls to action) is never copied.
 */
object AnswerSlotDistributor {
    /** Answers appear inside this vertical zone of a 1280 px high frame. */
    const val SAFE_TOP = 90.0
    const val SAFE_BOTTOM = 1190.0
    private const val FRAME_HEIGHT = 1280.0
    private const val FRAME_WIDTH = 720.0
    private const val LINE_STEP = 1.12
    private const val GAP = 14.0
    private const val EDGE = 40.0
    private const val CLOSING_LEAD = 15
    private const val MIN_READING = 60
    private const val CLOSING_ANSWERS = 2
    private val contactKeys = setOf("whatsapp", "contact", "telephone", "phone")
    private val longAnswerKeys = setOf("accroche", "demonstration", "contenu", "description")

    private data class Moment(val slots: List<TextWindowSpec>) {
        val start: Int = slots.minOf { it.startFrame }
        val end: Int = slots.maxOf { it.endFrameExcluded }
    }

    /** Opening answers in form order; the two last ones, and always the contact, close the video. */
    fun split(answerKeys: List<String>): Pair<List<String>, List<String>> {
        val contact = answerKeys.filter { it in contactKeys }
        val closing = (answerKeys.takeLast(CLOSING_ANSWERS) - contact.toSet()) + contact
        return (answerKeys - closing.toSet()) to closing
    }

    fun distribute(
        montage: TextOverlaySpec,
        target: TextOverlaySpec?,
        answerKeys: List<String>,
        totalFrames: Int,
        lastSceneStart: Int,
        width: Int,
        height: Int,
        mapFrame: (Int) -> Int
    ): TextOverlaySpec {
        require(answerKeys.isNotEmpty()) { "Aucune réponse à placer" }
        val sx = width / FRAME_WIDTH
        val sy = height / FRAME_HEIGHT
        val moments = moments(montage.windows.filterNot(::isFixedWording).ifEmpty { montage.windows }.map {
            val start = mapFrame(it.startFrame).coerceIn(0, totalFrames - 1)
            it.copy(startFrame = start, endFrameExcluded = mapFrame(it.endFrameExcluded).coerceIn(start + 1, totalFrames))
        }, lastSceneStart - CLOSING_LEAD)
        require(moments.isNotEmpty()) { "Le montage ne prévoit aucun emplacement de texte" }
        val closingMoments = moments.filter { it.start >= lastSceneStart - CLOSING_LEAD }.ifEmpty { listOf(moments.last()) }
        val openingMoments = moments - closingMoments.toSet()
        val (opening, closing) = if (openingMoments.isEmpty()) emptyList<String>() to answerKeys else split(answerKeys)
        val plan = assign(openingMoments, opening) + assign(closingMoments, closing)

        val donorGroups = montage.motionGroups.associateBy { it.id }
        val groups = linkedMapOf<String, TextMotionGroupSpec>()
        val windows = mutableListOf<TextWindowSpec>()
        plan.forEachIndexed { index, (moment, keys) ->
            if (keys.isEmpty()) return@forEachIndexed
            // Several answers need time to be read: the moment may last until the next one.
            val limit = plan.getOrNull(index + 1)?.first?.start?.minus(2) ?: totalFrames
            val end = max(moment.end, min(limit, moment.start + MIN_READING + 30 * (keys.size - 1)))
            val placed = keys.mapIndexed { i, key ->
                answerWindow(moment, i, key, end, target, montage, sx, sy)
            }
            // Every answer of a moment starts and ends with it, so its movement does too.
            val animated = placed.map { window ->
                val group = donorGroups[window.motionGroupId] ?: return@map window.copy(motionGroupId = "")
                val reveal = mapFrame(group.revealEndFrame) - mapFrame(group.startFrame)
                val id = "${group.id}@${moment.start}"
                groups[id] = group.copy(
                    id = id, startFrame = moment.start, endFrameExcluded = end, holdThroughFrame = null,
                    revealEndFrame = moment.start + reveal.coerceIn(1, max(1, (end - moment.start) / 3))
                )
                window.copy(motionGroupId = id)
            }
            windows += stack(animated, sy)
        }
        return montage.copy(
            // Typography belongs to the chosen template: its fonts are the only ones available.
            fontFamily = target?.fontFamily ?: montage.fontFamily,
            fontWeight = target?.fontWeight ?: montage.fontWeight,
            fontRelativePath = target?.fontRelativePath.orEmpty(),
            fontSha256 = target?.fontSha256.orEmpty(),
            extraFontPaths = target?.extraFontPaths.orEmpty(),
            extraFontSha256s = target?.extraFontSha256s.orEmpty(),
            endSectionStyle = null,
            endSectionStartFrame = null,
            fieldBindings = answerKeys.associateWith { listOf(it) },
            maxLinesByField = emptyMap(),
            windows = windows,
            motionGroups = groups.values.toList(),
            // Drawn around the other template's words, so they would underline nothing here.
            decorations = emptyList()
        )
    }

    /** Text written by the other template itself, without any merchant answer. */
    private fun isFixedWording(window: TextWindowSpec): Boolean {
        val templates = window.templateLines ?: listOfNotNull(window.whiteTextTemplate, window.accentTextTemplate)
        return templates.isNotEmpty() && window.textKind == null && templates.none { '{' in it }
    }

    private fun moments(windows: List<TextWindowSpec>, closingStart: Int): List<Moment> {
        val result = mutableListOf<MutableList<TextWindowSpec>>()
        var end = -1
        for (window in windows.sortedWith(compareBy({ it.startFrame }, { it.endFrameExcluded }))) {
            // A flash of text is joined to the next one: two short moments cannot be read.
            val readable = result.isNotEmpty() && window.startFrame - result.last().first().startFrame >= MIN_READING
            val entersClosing = result.isNotEmpty() && window.startFrame >= closingStart &&
                result.last().first().startFrame < closingStart
            if (result.isEmpty() || entersClosing || (window.startFrame >= end && readable)) result += mutableListOf<TextWindowSpec>()
            result.last() += window
            end = max(end, window.endFrameExcluded)
        }
        return result.map(::Moment)
    }

    /** Balanced, ordered filling: answers share a moment, or stay on screen over several moments. */
    private fun assign(moments: List<Moment>, keys: List<String>): List<Pair<Moment, List<String>>> {
        if (moments.isEmpty()) return emptyList()
        if (keys.isEmpty()) return moments.map { it to emptyList() }
        return if (keys.size >= moments.size) moments.mapIndexed { m, moment ->
            moment to keys.filterIndexed { k, _ -> k * moments.size / keys.size == m }
        } else moments.mapIndexed { m, moment -> moment to listOf(keys[m * keys.size / moments.size]) }
    }

    private fun answerWindow(
        moment: Moment,
        index: Int,
        key: String,
        end: Int,
        target: TextOverlaySpec?,
        montage: TextOverlaySpec,
        sx: Double,
        sy: Double
    ): TextWindowSpec {
        val slots = moment.slots.sortedBy { baseY(it, montage) }
        val slot = slots[min(index, slots.lastIndex)]
        val size = ((slot.overrideStyle ?: montage.defaultStyle).fontSizePx * sy).coerceIn(34.0 * sy, 76.0 * sy)
        val declared = (slot.overrideStyle ?: montage.defaultStyle).maxWidthPx
        // The full text width must stay inside the frame, whatever the slot's alignment.
        val maxWidth = minOf(
            declared, 620.0,
            slot.leftXPx?.let { FRAME_WIDTH - EDGE - it } ?: Double.MAX_VALUE,
            slot.centerX?.let { 2 * (min(it, FRAME_WIDTH - it) - EDGE) } ?: Double.MAX_VALUE
        )
        val native = target?.windows?.firstOrNull { it.fieldKey == key }
        return TextWindowSpec(
            startFrame = moment.start,
            endFrameExcluded = end,
            fieldKey = key,
            entryAnim = slot.entryAnim,
            // The former price stays crossed out, as in the promotion template itself.
            strikethrough = key == "habituel",
            exitFadeFrames = slot.exitFadeFrames,
            enterFrames = slot.enterFrames,
            customY = baseY(slot, montage) * sy,
            centerX = slot.centerX?.times(sx),
            leftXPx = slot.leftXPx?.times(sx),
            maxLines = if (key in longAnswerKeys) 3 else 2,
            inkColorHex = slot.inkColorHex ?: montage.colorHex,
            reliefColorHex = slot.reliefColorHex,
            motionGroupId = slot.motionGroupId,
            sourceMotionName = slot.sourceMotionName,
            overrideStyle = style(size, maxWidth * sx, 0.0),
            // How a price is written stays the chosen template's rule.
            appendCurrencyWhenAbsent = native?.appendCurrencyWhenAbsent,
            groupNumericPrice = native?.groupNumericPrice ?: false,
            pricePrefixWhenAbsent = native?.pricePrefixWhenAbsent
        )
    }

    private fun baseY(window: TextWindowSpec, montage: TextOverlaySpec): Double =
        window.customY ?: (window.overrideStyle ?: montage.defaultStyle).singleLineBaseY

    private fun style(size: Double, maxWidth: Double, y: Double) = TextStyleSpec(
        fontSizePx = size, maxWidthPx = maxWidth, lineSpacingPx = size * LINE_STEP,
        twoLineBaseY = y, singleLineBaseY = y, emRefPx = size
    )

    /** Space above the baseline anchor and below it when every allowed line is used. */
    internal fun extent(window: TextWindowSpec): Pair<Double, Double> {
        val size = window.overrideStyle!!.fontSizePx
        val step = window.overrideStyle.lineSpacingPx
        val lines = window.maxLines ?: 2
        val shift = max(0, lines - 2) / 2.0
        return (size + shift * step) to ((lines - 1 - shift) * step + size * 0.3)
    }

    /** Keeps the montage's positions, then moves or shrinks only what would overlap or leave the frame. */
    private fun stack(windows: List<TextWindowSpec>, sy: Double): List<TextWindowSpec> {
        val top = SAFE_TOP * sy
        val bottom = SAFE_BOTTOM * sy
        val gap = GAP * sy
        fun height(w: TextWindowSpec) = extent(w).let { it.first + it.second }
        val needed = windows.sumOf(::height)
        val room = bottom - top - gap * (windows.size - 1)
        val scale = min(1.0, room / needed)
        val sized = windows.map {
            it.copy(overrideStyle = style(it.overrideStyle!!.fontSizePx * scale, it.overrideStyle.maxWidthPx, 0.0))
        }
        val tops = DoubleArray(sized.size)
        var cursor = top
        sized.forEachIndexed { i, w ->
            tops[i] = max(cursor, w.customY!! - extent(w).first)
            cursor = tops[i] + height(w) + gap
        }
        var floor = bottom
        for (i in sized.indices.reversed()) {
            tops[i] = min(tops[i], floor - height(sized[i]))
            floor = tops[i] - gap
        }
        return sized.mapIndexed { i, w ->
            val y = tops[i] + extent(w).first
            w.copy(customY = y, overrideStyle = style(w.overrideStyle!!.fontSizePx, w.overrideStyle.maxWidthPx, y))
        }
    }
}
