package com.vitrinevideo.engine.rotation

import android.content.Context
import com.vitrinevideo.engine.interpreter.TextMotionGroupSpec
import com.vitrinevideo.engine.interpreter.TextOverlaySpec
import com.vitrinevideo.engine.interpreter.TextStyleSpec
import com.vitrinevideo.engine.interpreter.TextWindowSpec
import org.json.JSONObject

/** Where and when one answer of the chosen template appears inside a borrowed montage. */
data class AnswerSlot(
    val answerKey: String,
    /** Index of the donor text slot that lends its font, colour and movement. */
    val donorWindow: Int,
    val startFrame: Int,
    val endFrameExcluded: Int,
    val y: Double,
    val centerX: Double?,
    val leftX: Double?,
    val fontSizePx: Double,
    val maxWidthPx: Double,
    val maxLines: Int,
    val revealFrames: Int?,
    val exitFrames: Int
)

data class AnswerSlotMap(
    val targetTemplateId: String,
    val montageTemplateId: String,
    val montagePlanSha256: String,
    val answerKeys: List<String>,
    val slots: List<AnswerSlot>,
    /** Answers the template collects but never writes on the video, whatever the montage. */
    val notShownKeys: List<String> = emptyList()
) {
    private val shownKeys: List<String> get() = answerKeys - notShownKeys.toSet()

    /** Null when the map fits this exact form and montage; otherwise the reason to refuse it. */
    fun refusal(planSha256: String, formKeys: List<String>, donorWindowCount: Int, totalFrames: Int): String? = when {
        planSha256 != montagePlanSha256 -> "prepared text map belongs to another version of the montage"
        // Same questions, whatever order the JSON reader lists them in; the slots carry the display order.
        formKeys.size != answerKeys.size || formKeys.toSet() != answerKeys.toSet() -> "prepared text map belongs to another version of the form"
        !answerKeys.containsAll(notShownKeys) -> "prepared text map hides an unknown answer"
        slots.map { it.answerKey }.toSet() != shownKeys.toSet() -> "prepared text map does not place every shown answer"
        slots.any { it.donorWindow !in 0 until donorWindowCount } -> "prepared text map names an unknown slot"
        slots.any { it.startFrame < 0 || it.endFrameExcluded > totalFrames || it.startFrame >= it.endFrameExcluded } ->
            "prepared text map leaves the video"
        slots.zipWithNext().any { (a, b) -> b.startFrame < a.endFrameExcluded } -> "prepared text map stacks answers"
        else -> null
    }

    /**
     * Last lock before a borrowed montage may be scheduled: null when every text block can only
     * write an answer of the chosen template; otherwise what would come from somewhere else.
     */
    fun foreignWording(overlay: TextOverlaySpec): String? {
        val allowed = shownKeys.toSet()
        val block = overlay.windows.firstOrNull {
            it.fieldKey !in allowed || overlay.fieldBindings[it.fieldKey] != listOf(it.fieldKey) ||
                it.templateLines != null || it.whiteTextTemplate != null || it.accentTextTemplate != null ||
                it.conditionTextTemplate != null || it.textKind != null || it.editorialVariants.isNotEmpty()
        }
        return when {
            block != null -> "borrowed montage would write its own words in '${block.fieldKey}'"
            overlay.fieldBindings.keys != allowed -> "borrowed montage reads an unknown answer"
            overlay.decorations.isNotEmpty() -> "borrowed montage keeps a decoration of its own words"
            else -> null
        }
    }

    /**
     * Fills the borrowed montage with the prepared placement. Nothing is decided here: fonts,
     * colours and movements are the montage's own, times and positions are read from the map.
     */
    fun apply(montage: TextOverlaySpec, target: TextOverlaySpec?): TextOverlaySpec {
        val groups = mutableListOf<TextMotionGroupSpec>()
        val windows = slots.map { slot ->
            val donor = montage.windows[slot.donorWindow]
            val native = target?.windows?.firstOrNull { it.fieldKey == slot.answerKey }
            val group = montage.motionGroups.firstOrNull { it.id == donor.motionGroupId }?.let { source ->
                source.copy(
                    id = "${source.id}@${slot.startFrame}",
                    startFrame = slot.startFrame,
                    revealEndFrame = slot.startFrame + (slot.revealFrames ?: 1),
                    endFrameExcluded = slot.endFrameExcluded,
                    holdThroughFrame = null
                ).also { groups += it }
            }
            val isPrice = slot.answerKey == "prix"
            TextWindowSpec(
                startFrame = slot.startFrame,
                endFrameExcluded = slot.endFrameExcluded,
                fieldKey = slot.answerKey,
                entryAnim = donor.entryAnim,
                exitFadeFrames = slot.exitFrames,
                enterFrames = slot.revealFrames ?: donor.enterFrames,
                // The former price stays crossed out, as in the promotion template itself.
                strikethrough = slot.answerKey == "habituel",
                customY = slot.y,
                centerX = slot.centerX,
                leftXPx = slot.leftX,
                maxLines = slot.maxLines,
                fontRelativePath = donor.fontRelativePath,
                fontSha256 = donor.fontSha256,
                fallbackFontRelativePath = donor.fallbackFontRelativePath,
                fontFamilyOverride = donor.fontFamilyOverride,
                declaredWeight = donor.declaredWeight,
                trackingPx = donor.trackingPx,
                inkColorHex = donor.inkColorHex,
                reliefColorHex = donor.reliefColorHex,
                sourceMotionName = donor.sourceMotionName,
                motionGroupId = group?.id.orEmpty(),
                scrimId = donor.scrimId,
                overrideStyle = TextStyleSpec(
                    fontSizePx = slot.fontSizePx, maxWidthPx = slot.maxWidthPx,
                    lineSpacingPx = slot.fontSizePx * LINE_STEP, twoLineBaseY = slot.y,
                    singleLineBaseY = slot.y, emRefPx = slot.fontSizePx
                ),
                applyCaseMode = true,
                // How an answer is worded stays the chosen template's rule.
                // A template that writes its contact without that label never gains one here.
                skipAutoWhatsappPrefix = native != null &&
                    (native.skipAutoWhatsappPrefix || native.templateLines != null ||
                        target.fieldBindings[native.fieldKey] == null),
                appendCurrencyWhenAbsent = native?.appendCurrencyWhenAbsent,
                groupNumericPrice = native?.groupNumericPrice ?: false,
                pricePrefixWhenAbsent = native?.pricePrefixWhenAbsent,
                priceCurrencyFontRelativePath = donor.priceCurrencyFontRelativePath.takeIf { isPrice },
                priceCurrencySizePx = donor.priceCurrencySizePx.takeIf { isPrice },
                priceCurrencyGapPx = if (isPrice) donor.priceCurrencyGapPx else 0.0
            )
        }
        return montage.copy(
            endSectionStyle = null,
            endSectionStartFrame = null,
            fieldBindings = shownKeys.associateWith { listOf(it) },
            maxLinesByField = emptyMap(),
            windows = windows,
            motionGroups = groups,
            // Drawn around the other template's words, so they would underline nothing here.
            decorations = emptyList()
        )
    }

    companion object {
        const val LINE_STEP = 1.12
    }
}

/**
 * The placements prepared in advance for every template and every borrowed montage. A pair without
 * a valid map is never scheduled: the rotation uses another montage instead of improvising one.
 */
class AnswerSlotMaps(maps: List<AnswerSlotMap>) {
    private val byPair = maps.associateBy { it.targetTemplateId to it.montageTemplateId }

    fun find(targetTemplateId: String, montageTemplateId: String): AnswerSlotMap? =
        byPair[targetTemplateId to montageTemplateId]

    companion object {
        const val ASSET_PATH = "rotation/answer-slot-maps-1.0.0.json"

        fun load(context: Context): AnswerSlotMaps =
            parse(context.assets.open(ASSET_PATH).bufferedReader().use { it.readText() })

        fun parse(json: String): AnswerSlotMaps {
            val root = JSONObject(json)
            require(root.getString("schema_version") == "1.0.0") { "Version de mappage inconnue" }
            val rows = root.getJSONArray("maps")
            return AnswerSlotMaps((0 until rows.length()).map { i ->
                val row = rows.getJSONObject(i)
                val keys = row.getJSONArray("answers")
                val texts = row.getJSONArray("texts")
                AnswerSlotMap(
                    targetTemplateId = row.getString("template"),
                    montageTemplateId = row.getString("montage"),
                    montagePlanSha256 = row.getString("montage_plan_sha256"),
                    answerKeys = (0 until keys.length()).map { keys.getString(it) },
                    slots = (0 until texts.length()).map { j ->
                        val text = texts.getJSONObject(j)
                        fun optional(name: String): Double? = if (text.has(name)) text.getDouble(name) else null
                        AnswerSlot(
                            answerKey = text.getString("answer"),
                            donorWindow = text.getInt("slot"),
                            startFrame = text.getInt("start"),
                            endFrameExcluded = text.getInt("end"),
                            y = text.getDouble("y"),
                            centerX = optional("center_x"),
                            leftX = optional("left_x"),
                            fontSizePx = text.getDouble("size"),
                            maxWidthPx = text.getDouble("max_width"),
                            maxLines = text.getInt("max_lines"),
                            revealFrames = if (text.has("reveal")) text.getInt("reveal") else null,
                            exitFrames = text.getInt("exit")
                        )
                    },
                    notShownKeys = row.optJSONArray("not_shown")?.let { hidden ->
                        (0 until hidden.length()).map { hidden.getString(it) }
                    }.orEmpty()
                )
            })
        }
    }
}
