package com.vitrinevideo.engine

import com.vitrinevideo.engine.interpreter.RenderPlan
import com.vitrinevideo.engine.interpreter.TextWindowSpec
import com.vitrinevideo.engine.rotation.AnswerSlot
import com.vitrinevideo.engine.rotation.AnswerSlotMap
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Prepares `rotation/answer-slot-maps-1.0.0.json` once, before the application is built.
 * The application only reads that file: it never computes a placement itself.
 *
 * One answer at a time, in form order. The two last answers and the contact close the video one
 * after the other; the contact comes last, larger and longer. Look comes from the borrowed montage.
 */
internal object AnswerSlotMapGenerator {
    const val SAFE_TOP = 90.0
    const val SAFE_BOTTOM = 1190.0
    const val GAP = 4
    const val MIN_READING = 66
    private const val WIDTH = 720.0
    private const val EDGE = 40.0
    private val contactKeys = setOf("whatsapp", "contact")
    private val families = listOf(
        setOf("nom", "salon", "commerce", "boutique"), setOf("produit", "prestation", "offre"),
        setOf("prix", "habituel", "promo"), setOf("ville", "quartier", "localisation"),
        contactKeys, setOf("accroche", "demonstration", "contenu")
    )
    private val prices = setOf("prix", "habituel", "promo")
    private val longAnswers = setOf("accroche", "demonstration", "contenu")

    /** Founder decision, 2026-12-23: Beauty T1 asks for the service but no video ever shows it. */
    val NOT_SHOWN = mapOf("BEAUTE-T1-ADAPTE" to listOf("prestation"))

    private data class Beat(val key: String, val slot: Int, var start: Int, var end: Int)

    fun split(keys: List<String>): Pair<List<String>, List<String>> {
        val contact = keys.filter { it in contactKeys }
        val closing = (keys.takeLast(2) - contact.toSet()) + contact
        return (keys - closing.toSet()) to closing
    }

    fun generate(targetId: String, keys: List<String>, target: RenderPlan, montageId: String, montage: RenderPlan, sha: String): AnswerSlotMap {
        val overlay = montage.textOverlay!!
        fun mapped(frame: Int): Int {
            val i = montage.scenes.indexOfLast { it.startFrame <= frame }.coerceAtLeast(0)
            val from = montage.scenes[i]
            val to = target.scenes[i]
            return to.startFrame + ((frame - from.startFrame).toDouble() * (to.endFrameExcluded - to.startFrame) /
                (from.endFrameExcluded - from.startFrame)).roundToInt()
        }
        val all = overlay.windows.indices.toList()
        val usable = all.filterNot { fixedWording(overlay.windows[it]) }.ifEmpty { all }
            .sortedBy { overlay.windows[it].startFrame }
        val lastScene = target.scenes.last().startFrame
        val notShown = NOT_SHOWN[targetId].orEmpty()
        val (opening, closing) = split(keys - notShown.toSet())

        // The montage's own rhythm: slots that appear together form one moment.
        val moments = mutableListOf<MutableList<Int>>()
        for (index in usable.filter { mapped(overlay.windows[it].startFrame) < lastScene - 15 }) {
            val start = mapped(overlay.windows[index].startFrame)
            val last = moments.lastOrNull()
            if (last == null || (start >= last.maxOf { mapped(overlay.windows[it].endFrameExcluded) } &&
                    start - mapped(overlay.windows[last.first()].startFrame) >= MIN_READING)) moments += mutableListOf(index)
            else last += index
        }
        fun start(moment: List<Int>) = mapped(overlay.windows[moment.first()].startFrame)
        fun end(moment: List<Int>) = moment.maxOf { mapped(overlay.windows[it].endFrameExcluded) }

        val beats = mutableListOf<Beat>()
        if (opening.size <= moments.size) moments.forEachIndexed { m, moment ->
            val key = opening[m * opening.size / moments.size]
            beats += Beat(key, style(key, overlay.windows, moment, usable), start(moment), end(moment))
        } else {
            // More answers than moments: equal reading time for each, up to the last scene.
            val from = start(moments.first())
            opening.forEachIndexed { i, key ->
                fun at(n: Int) = from + (lastScene - GAP - from) * n / opening.size
                val moment = moments.lastOrNull { start(it) <= at(i) } ?: moments.first()
                beats += Beat(key, style(key, overlay.windows, moment, usable), at(i), at(i + 1) - GAP)
            }
        }
        arrange(beats, 0, lastScene - GAP)

        val closingSlots = usable.filter { mapped(overlay.windows[it].startFrame) >= lastScene - 15 }.ifEmpty { listOf(usable.last()) }
        val first = closingSlots.minOf { mapped(overlay.windows[it].startFrame) }.coerceIn(lastScene, lastScene + 8)
        val weights = closing.map { if (it in contactKeys) 1.35 else 1.0 }
        var spent = 0.0
        closing.forEachIndexed { i, key ->
            val span = target.totalFrames - first
            val from = first + (span * spent / weights.sum()).roundToInt()
            spent += weights[i]
            val to = first + (span * spent / weights.sum()).roundToInt() - if (i == closing.lastIndex) 0 else GAP
            beats += Beat(key, style(key, overlay.windows, closingSlots, usable), from, to)
        }
        val slots = beats.map { beat -> place(beat, overlay.windows[beat.slot], overlay.defaultStyle.fontSizePx,
            overlay.defaultStyle.maxWidthPx, overlay.defaultStyle.singleLineBaseY,
            overlay.motionGroups.firstOrNull { it.id == overlay.windows[beat.slot].motionGroupId }
                ?.let { mapped(it.revealEndFrame) - mapped(it.startFrame) } ?: overlay.windows[beat.slot].enterFrames) }
        return AnswerSlotMap(targetId, montageId, sha, keys, slots, notShown)
    }

    /** The montage's slot for the same kind of answer lends its look; otherwise the slot of that moment. */
    private fun style(key: String, windows: List<TextWindowSpec>, moment: List<Int>, usable: List<Int>): Int {
        val family = families.firstOrNull { key in it }.orEmpty()
        fun same(i: Int) = fieldOf(windows[i]) in family
        return moment.firstOrNull(::same) ?: usable.firstOrNull(::same) ?: moment.first()
    }

    private fun fieldOf(window: TextWindowSpec): String {
        val texts = window.templateLines.orEmpty() + listOfNotNull(window.whiteTextTemplate, window.accentTextTemplate)
        return texts.firstNotNullOfOrNull { Regex("\\{([a-zA-Z0-9_]+)\\}").find(it)?.groupValues?.get(1) } ?: window.fieldKey
    }

    /** Words written by the other template itself, without any merchant answer. */
    private fun fixedWording(window: TextWindowSpec): Boolean {
        val texts = window.templateLines ?: listOfNotNull(window.whiteTextTemplate, window.accentTextTemplate)
        return texts.isNotEmpty() && texts.none { '{' in it }
    }

    /** Never two answers together, and always enough time to read each of them. */
    private fun arrange(beats: List<Beat>, from: Int, until: Int) {
        var cursor = from
        for (beat in beats) {
            beat.start = max(beat.start, cursor)
            beat.end = max(beat.end, beat.start + MIN_READING)
            cursor = beat.start + MIN_READING + GAP
        }
        var limit = until
        for (beat in beats.reversed()) {
            beat.end = min(beat.end, limit)
            beat.start = min(beat.start, beat.end - MIN_READING)
            limit = beat.start - GAP
        }
        require(beats.first().start >= from) { "Trop de réponses pour la durée du montage" }
    }

    private fun place(beat: Beat, slot: TextWindowSpec, size0: Double, width0: Double, y0: Double, reveal: Int?): AnswerSlot {
        val isContact = beat.key in contactKeys
        val declared = slot.overrideStyle
        val size = (declared?.fontSizePx ?: size0).coerceIn(if (isContact) 66.0 else 44.0, 84.0)
        val width = minOf(
            max(declared?.maxWidthPx ?: width0, 560.0), WIDTH - 2 * EDGE,
            slot.leftXPx?.let { WIDTH - EDGE - it } ?: WIDTH, slot.centerX?.let { 2 * (min(it, WIDTH - it) - EDGE) } ?: WIDTH
        )
        // A phone number or a price is never cut in two: it stays on one line.
        val lines = if (beat.key in longAnswers) 3 else if (isContact || beat.key in prices) 1 else 2
        val (above, below) = extent(size, lines)
        val y = (slot.customY ?: declared?.singleLineBaseY ?: y0).coerceIn(SAFE_TOP + above, SAFE_BOTTOM - below)
        return AnswerSlot(beat.key, beat.slot, beat.start, beat.end, round(y), slot.centerX, slot.leftXPx, round(size), round(width), lines,
            reveal?.coerceIn(1, (beat.end - beat.start) / 4), min(slot.exitFadeFrames, (beat.end - beat.start) / 5))
    }

    fun extent(size: Double, lines: Int): Pair<Double, Double> {
        val step = size * AnswerSlotMap.LINE_STEP
        val shift = max(0, lines - 2) / 2.0
        return (size + shift * step) to ((lines - 1 - shift) * step + size * 0.3)
    }

    private fun round(value: Double) = Math.round(value * 10) / 10.0

    fun toJson(maps: List<AnswerSlotMap>): String = buildString {
        append("{\n  \"schema_version\": \"1.0.0\",\n")
        append("  \"rule\": \"One answer at a time. The last two answers, then the contact, close the video. Times in frames at 30 per second.\",\n")
        append("  \"maps\": [\n")
        append(maps.joinToString(",\n") { map ->
            "    {\"template\": \"${map.targetTemplateId}\", \"montage\": \"${map.montageTemplateId}\", " +
                "\"montage_plan_sha256\": \"${map.montagePlanSha256}\",\n     \"answers\": [" +
                map.answerKeys.joinToString(", ") { "\"$it\"" } + "],\n" +
                (if (map.notShownKeys.isEmpty()) "" else "     \"not_shown\": [" + map.notShownKeys.joinToString(", ") { "\"$it\"" } + "],\n") + "     \"texts\": [\n" +
                map.slots.joinToString(",\n") { s ->
                    "      {\"answer\": \"${s.answerKey}\", \"slot\": ${s.donorWindow}, \"start\": ${s.startFrame}, \"end\": ${s.endFrameExcluded}, " +
                        "\"y\": ${s.y}, " + (s.centerX?.let { "\"center_x\": $it, " } ?: "") + (s.leftX?.let { "\"left_x\": $it, " } ?: "") +
                        "\"exit\": ${s.exitFrames}, \"size\": ${s.fontSizePx}, \"max_width\": ${s.maxWidthPx}, \"max_lines\": ${s.maxLines}" +
                        (s.revealFrames?.let { ", \"reveal\": $it" } ?: "") + "}"
                } + "\n     ]}"
        })
        append("\n  ]\n}\n")
    }
}
