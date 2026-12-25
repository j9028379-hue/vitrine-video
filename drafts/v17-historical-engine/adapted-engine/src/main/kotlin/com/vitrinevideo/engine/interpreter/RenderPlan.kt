package com.vitrinevideo.engine.interpreter

import com.vitrinevideo.engine.capabilities.CapabilityId

data class ViewportSpec(
    val cx: Double,
    val cy: Double,
    val zoom: Double
)

data class GridCellCut(
    val atFrame: Int,
    val order: List<Int>
)

/** Declared crop-centre keyframe; progress is scene-local, 0..1. */
data class ViewportKeyframe(
    val progress: Double,
    val cx: Double,
    val cy: Double = 0.5
)

/** Declared effect keyframe in absolute timeline frames. */
data class EffectKeyframe(
    val frame: Int,
    val value: Double
)

enum class EffectKind(val wireName: String, val capability: CapabilityId) {
    ZOOM("zoom", CapabilityId.VIDEO_EFFECT_ZOOM),
    VEIL("color_veil", CapabilityId.VIDEO_EFFECT_COLOR_VEIL),
    GLOW("local_glow", CapabilityId.VIDEO_EFFECT_LOCAL_GLOW),
    FREEZE_CROSSFADE("freeze_crossfade", CapabilityId.VIDEO_EFFECT_FREEZE_CROSSFADE),
    BLURRED_OVERLAY("blurred_overlay", CapabilityId.VIDEO_EFFECT_BLURRED_OVERLAY),
    SCRIM("text_scrim", CapabilityId.VIDEO_EFFECT_TEXT_SCRIM),
    FINAL_FADE("final_fade", CapabilityId.VIDEO_EFFECT_FINAL_FADE)
}

enum class EffectStage(val wireName: String) {
    COMPOSITE("composite"),
    FINAL("final")
}

/**
 * Declarative visual effect converted from a package's own montage contract.
 * Every numeric value comes from the contract; the engine never supplies a
 * creative default for a declared effect.
 */
data class VisualEffectSpec(
    val id: String,
    val operation: String,
    val kind: EffectKind,
    val startFrame: Int,
    val endFrameExcluded: Int,
    val zoom: Pair<Double, Double>? = null,
    val colorHex: String? = null,
    val opacityKeyframes: List<EffectKeyframe> = emptyList(),
    val alphaKeyframes: List<EffectKeyframe> = emptyList(),
    val centerStart: Pair<Double, Double>? = null,
    val centerEnd: Pair<Double, Double>? = null,
    val radiusXY: Pair<Double, Double>? = null,
    val zoomCopy: Pair<Double, Double>? = null,
    val sigmaMaxPx: Double = 0.0,
    val centerY: Double = 0.5,
    val spreadY: Double = 0.15,
    val strength: Double = 0.0,
    val visibilityRampFrames: Int = 0,
    val stage: EffectStage = EffectStage.COMPOSITE
)

/**
 * One declared optical accent placed on a hard cut (`source_effect_events`), complete: push, travel,
 * directional blur, softness, colour split, highlight bloom, warm flash and light sweep. The ZOOM,
 * VEIL and BLURRED_OVERLAY entries a contract derives from the same event are not drawn a second time.
 */
data class CutImpactSpec(
    val id: String,
    val startFrame: Int,
    val cutFrame: Int,
    val endFrameExcluded: Int,
    val direction: Int = 0,
    val zoomExtra: Double = 0.0,
    val translationPx: Double = 0.0,
    val directionalBlurPx: Double = 0.0,
    val chromaticShiftPx: Double = 0.0,
    val bloomAlpha: Double = 0.0,
    val sweepAlpha: Double = 0.0,
    val sweepOrientation: String = "",
    val softnessPx: Double = 0.0,
    val flashAlpha: Double = 0.0,
    /** Declared flash colour; empty keeps the original engine amber (255, 174, 58). */
    val flashColorHex: String = ""
) {
    /** `impact_transition_state`: never 0 on the first or last frame of the window, 1 around the cut. */
    fun intensityAt(frame: Int): Double = when {
        frame < startFrame || frame >= endFrameExcluded -> 0.0
        frame < cutFrame -> (frame - startFrame + 1).toDouble() / (cutFrame - startFrame).coerceAtLeast(1)
        else -> 1.0 - (frame - cutFrame).toDouble() / (endFrameExcluded - cutFrame).coerceAtLeast(1)
    }.coerceIn(0.0, 1.0)

    /** Position in the window, used by the light sweep. */
    fun windowProgressAt(frame: Int): Double =
        ((frame - startFrame).toDouble() / (endFrameExcluded - startFrame - 1).coerceAtLeast(1)).coerceIn(0.0, 1.0)

    /** The outgoing plan leaves in the declared direction, the incoming one arrives from the other side. */
    fun phaseSignAt(frame: Int): Int = if (frame < cutFrame) 1 else -1
}

data class GridLayoutSpec(
    val dividerPx: Int,
    val backgroundColorHex: String = "#111111",
    val viewports: List<ViewportSpec>,
    val cellCuts: List<GridCellCut>,
    val rows: Int = 2,
    val columns: Int = 2
)

data class FrameStyleCut(
    val atFrame: Int,
    val style: String,
    val zoom: Double? = null,
    val viewports: List<ViewportSpec> = emptyList()
)

data class MotionSpec(
    val type: String, // "none", "zoom_in", "zoom_out", "pan_h", "pan_v", "diagonale", "punch"
    val startScale: Double = 1.0,
    val endScale: Double = 1.0,
    val startPanX: Double = 0.0,
    val endPanX: Double = 0.0,
    val startPanY: Double = 0.0,
    val endPanY: Double = 0.0,
    val startAngleDeg: Double = 0.0,
    val endAngleDeg: Double = 0.0,
    val easing: String = "smoothstep",
    /** When > 0, pans are fractions of this share of the free crop margin instead of pixels. */
    val panOfMargin: Double = 0.0,
    /** Fraction of the shot after which the camera is locked. */
    val holdAfter: Double = 1.0
)

/** Shared, explicit easing registry. Unknown values fail closed instead of becoming smoothstep. */
object MotionEasing {
    fun apply(name: String, raw: Double): Double {
        val t = raw.coerceIn(0.0, 1.0)
        return when (name) {
            "linear" -> t
            "smoothstep" -> t * t * (3.0 - 2.0 * t)
            "easeInOutSine" -> -(kotlin.math.cos(Math.PI * t) - 1.0) / 2.0
            "easeInOutQuad" -> if (t < 0.5) 2.0 * t * t else 1.0 - Math.pow(-2.0 * t + 2.0, 2.0) / 2.0
            "easeInOutCubic" -> if (t < 0.5) 4.0 * t * t * t else 1.0 - Math.pow(-2.0 * t + 2.0, 3.0) / 2.0
            else -> throw IllegalArgumentException("Easing de mouvement non pris en charge: $name")
        }
    }
}

data class CutSegmentSpec(
    val shotId: String,
    val sceneId: String,
    val sourceInFrame: Int,
    val sourceOutFrame: Int,
    val outStartFrame: Int,
    val outEndFrameExcluded: Int,
    val freezeTailFrames: Int = 0,
    /** Source-frame advance per output frame; 1.0 is normal playback, below 1.0 is slow motion. */
    val playbackSpeed: Double = 1.0,
    val viewport: ViewportSpec = ViewportSpec(0.5, 0.5, 1.0),
    val motion: MotionSpec = MotionSpec("none"),
    val gridLayout: GridLayoutSpec? = null,
    /** Declared crop-centre trajectory; empty for legacy T1/T3/T4 contracts. */
    val viewportKeyframes: List<ViewportKeyframe> = emptyList(),
    val maxZoom: Double = 1.0
) {
    /** Maps an output-frame index to the source-frame sample dictated by the source plan. */
    fun sourceFrameAtOutputFrame(outputFrame: Int): Int {
        require(outputFrame in outStartFrame until outEndFrameExcluded) {
            "Output frame $outputFrame is outside shot $shotId"
        }
        return sourceInFrame + kotlin.math.floor((outputFrame - outStartFrame) * playbackSpeed).toInt()
    }

    /** Exclusive source-frame end needed to sample the final output frame. */
    fun requiredSourceOutFrameExclusive(): Int =
        sourceFrameAtOutputFrame(outEndFrameExcluded - 1) + 1
}

data class SceneSpec(
    val id: String,
    val startFrame: Int,
    val endFrameExcluded: Int,
    val role: String = "",
    val raccordMode: String = "",
    val shots: List<CutSegmentSpec>,
    /** Optional package-declared minimum source capture duration, distinct from edited output length. */
    val minCaptureDurationUs: Long? = null
)

enum class TransitionType(val wireName: String, val capability: CapabilityId) {
    CUT("cut_sec", CapabilityId.TRANSITION_CUT),
    QUATRE_VOLETS("quatre_volets", CapabilityId.TRANSITION_QUATRE_VOLETS),
    CASE_VERS_PLEIN_CADRE("case_vers_plein_cadre", CapabilityId.TRANSITION_CASE_VERS_PLEIN_CADRE),
    BALAYAGE_DIAGONAL("balayage_diagonal", CapabilityId.TRANSITION_BALAYAGE_DIAGONAL),
    WIPE_DIRECTIONNEL("wipe_directionnel", CapabilityId.TRANSITION_WIPE_DIRECTIONNEL),
    CROSSFADE("fondu_court_crossfade", CapabilityId.TRANSITION_CROSSFADE),
    RADIAL_IRIS("radial_iris", CapabilityId.TRANSITION_RADIAL_IRIS),
    DIAGONAL_PUSH("diagonal_push", CapabilityId.TRANSITION_DIAGONAL_PUSH),
    SPLIT_SLIDE("split_slide", CapabilityId.TRANSITION_SPLIT_SLIDE),
    PUNCH("punch_cut", CapabilityId.TRANSITION_PUNCH),
    LAMELLES_OUVERTURE("lamelles_ouverture", CapabilityId.TRANSITION_LAMELLES_OUVERTURE),
    LAMELLES_FERMETURE("lamelles_fermeture", CapabilityId.TRANSITION_LAMELLES_FERMETURE),
    ECLAT_COLORE("eclat_colore", CapabilityId.TRANSITION_ECLAT_COLORE),
    PAPIER_OBLIQUE("papier_oblique", CapabilityId.TRANSITION_PAPIER_OBLIQUE),
    POUSSEE_VOILE("poussee_voile", CapabilityId.TRANSITION_POUSSEE_VOILE),
    FENTE_HORIZONTALE("fente_horizontale", CapabilityId.TRANSITION_FENTE_HORIZONTALE),
    TRANCHE_PIP("tranche_pip", CapabilityId.TRANSITION_TRANCHE_PIP),
    BANDE_OBLIQUE_RECUL("bande_oblique_recul", CapabilityId.TRANSITION_BANDE_OBLIQUE_RECUL)
}

data class TransitionSpec(
    val startFrame: Int,
    val durationFrames: Int,
    val type: TransitionType,
    val motifId: String = "",
    /** Declared wipe travel. "left" reveals incoming from the right edge; "right" from the left. */
    val direction: String = "right",
    /**
     * Declared full-frame travel: both frames slide together across the whole
     * canvas (dish swipe / camera whip) instead of a hard mask wipe. Optional and
     * off by default, so every existing contract keeps its exact geometry.
     */
    val slideWhip: Boolean = false,
    /** Motion-blur strength in destination pixels at mid-transition; 0 disables it. */
    val whipBlurPx: Double = 5.0,
    /** Optional source-family metadata and easing; empty legacy values retain historical behavior. */
    val sourceFamily: String = "",
    val sourceVariant: String = "",
    val sourceScene: String = "",
    val sourceProfile: String = "",
    val sourceFramesInclusive: List<Int> = emptyList(),
    val sourceDurationFrames: Int = 0,
    val sourceParametersJson: String = "",
    /** Generic normalized geometry parameters; interpreted by the selected transition capability. */
    val geometryParameters: List<Double> = emptyList(),
    /** Optional source-declared color inputs for parameterized transition geometry. */
    val primaryColorHex: String = "",
    val secondaryColorHex: String = "",
    val accentColorHex: String = "",
    /** Exact declared length and start offset in frames when the seconds do not fall on whole frames. */
    val exactDurationFrames: Double = 0.0,
    val exactLeadFrames: Double = 0.0
)

data class TextStyleSpec(
    val fontSizePx: Double,
    val maxWidthPx: Double,
    val lineSpacingPx: Double,
    val twoLineBaseY: Double,
    val singleLineBaseY: Double,
    val emRefPx: Double,
    val alignTopBand: Boolean = false
)

data class TextReliefSpec(
    val shadowColorRgba: String,
    val shadowDxPx: Double,
    val shadowDyPx: Double,
    val shadowBlurPx: Double,
    val strokeColorRgba: String,
    val strokeWidthPx: Double,
    /** The declared width is the part visible around the letter, and an unblurred shadow is a solid copy. */
    val solidOutline: Boolean = false
)

data class WaveKeyframe(
    val ageRefFrames: Double,
    val dxPx: Double,
    val dyPx: Double,
    val rotationDeg: Double,
    val scale: Double
)

data class WaveSpec(
    val keyframes: List<WaveKeyframe>,
    val charIntervalRefFrames: Double,
    val linePauseRefFrames: Double,
    val timeAdaptation: Double
)

enum class TextEntryAnim(val wireName: String, val capability: CapabilityId) {
    COUPE("coupe", CapabilityId.TEXT_ANIM_COUPE),
    FONDU("fondu", CapabilityId.TEXT_ANIM_FONDU),
    VAGUE("vague", CapabilityId.TEXT_ANIM_VAGUE_CHAR),
    SLIDE_POP("slide_pop", CapabilityId.TEXT_ANIM_SLIDE_POP),
    PLUME("plume", CapabilityId.TEXT_ANIM_PLUME),
    LEVER("lever", CapabilityId.TEXT_ANIM_LEVER),
    VAGUE_REVEAL("vague_reveal", CapabilityId.TEXT_ANIM_VAGUE_REVEAL)
}

data class TextWindowSpec(
    val startFrame: Int,
    val endFrameExcluded: Int,
    val fieldKey: String,
    val templateLines: List<String>? = null, // e.g. T5 ["« {avis_client} »", "— {client}"]
    val entryAnim: TextEntryAnim,
    val exitFadeFrames: Int = 0,
    val enterFrames: Int? = null,
    val strikethrough: Boolean = false,
    val customY: Double? = null,
    val centerX: Double? = null,
    val maxLines: Int? = null,
    val maxHeightPx: Double? = null,
    val fontRelativePath: String? = null,
    /** Generic system-family override (e.g. `serif`); never a merchant value. */
    val fontFamilyOverride: String? = null,
    val leftXPx: Double? = null,
    val fallbackFontRelativePath: String? = null,
    val fontSha256: String? = null,
    val inkColorHex: String? = null,
    val reliefColorHex: String? = null,
    val skipAutoWhatsappPrefix: Boolean = false,
    /** Presentation alternatives such as contact-or-city use the first populated field only. */
    val firstNonEmptyBinding: Boolean = false,
    /**
     * Declared variable-font weight for this text window (0 = inherit the
     * template-level weight). Restauration T5 declares 800/900 Playfair; other
     * templates leave it unset so their current rendering is untouched.
     */
    val declaredWeight: Int = 0,
    /** Tracking declared in physical pixels by the source typography contract. */
    val trackingPx: Double = 0.0,
    /** Font-size floor from the source role, used by its width-fitting policy. */
    val minFontSizePx: Double? = null,
    /** Verbatim movement name from the motion source contract. */
    val sourceMotionName: String = "",
    /** ID of the source-defined group animation that owns this text window. */
    val motionGroupId: String = "",
    val overrideStyle: TextStyleSpec? = null,
    /** T4 source-specific paired copy; kept as templates rather than flattened into demo text. */
    val textKind: String? = null,
    val whiteTextTemplate: String? = null,
    val accentTextTemplate: String? = null,
    val whiteColorHex: String? = null,
    val accentColorHex: String? = null,
    val beforePriceFontPx: Double? = null,
    val afterPriceFontPx: Double? = null,
    val conditionTextTemplate: String? = null,
    val conditionFontPx: Double? = null,
    /** Contract-declared display-only price suffix; merchant payload remains unchanged. */
    val appendCurrencyWhenAbsent: String? = null,
    /** Contract-declared grouping for an all-numeric price display; never validates input syntax. */
    val groupNumericPrice: Boolean = false,
    /** Optional second typeface for a contract-declared number/currency lockup. */
    val priceCurrencyFontRelativePath: String? = null,
    val priceCurrencySizePx: Double? = null,
    val priceCurrencyGapPx: Double = 0.0,
    /** Merchant-facing prefix for a price when the source policy calls for one and it is absent. */
    val pricePrefixWhenAbsent: String? = null,
    /** Field joiner declared by a layout window (e.g. city · price); defaults to a new line. */
    val joinSeparator: String = "\n",
    /** Fixed editorial copy keyed by the selected package music variant (A/B/C/D). */
    val editorialVariants: Map<String, String> = emptyMap(),
    /** Optional per-variant source beats; they never alter capture durations. */
    val variantStartFrames: Map<String, Int> = emptyMap(),
    val variantEndFrames: Map<String, Int> = emptyMap(),
    /** Applies the montage's own letter case to a plain answer placed by a prepared text map. */
    val applyCaseMode: Boolean = false,
    /** Darkening drawn under this block while it is on screen. */
    val scrimId: String = ""
)

data class ColorGradingSpec(
    val mode: String = "source_native",
    val addedTint: Boolean = false,
    val decorativeBorder: Boolean = false,
    val tintHex: String? = null,
    val tintOpacity: Double = 0.0,
    val borderColorHex: String? = null,
    val borderWidthPx: Int = 0
) {
    val isNativeColorPreserved: Boolean
        get() = mode == "source_native" && !addedTint

    val shouldRenderAddedTint: Boolean
        get() = addedTint && tintOpacity > 0.0 && !tintHex.isNullOrBlank()

    val shouldRenderDecorativeBorder: Boolean
        get() = decorativeBorder && borderWidthPx > 0
}

data class BandExportSpec(
    val topPx: Int,
    val heightPx: Int
)

data class TextMotionGroupSpec(
    val id: String,
    val motionName: String,
    val startFrame: Int,
    val revealEndFrame: Int,
    val endFrameExcluded: Int,
    val holdThroughFrame: Int? = null,
    val opacityAtEnd: Double? = null,
    val risePx: Double = 0.0,
    val priceRisePx: Double = 0.0,
    val scrimTop: Double = 0.0,
    val scrimBottom: Double = 0.0
)

data class TextDecorationSpec(
    val id: String,
    val startFrame: Int,
    val endFrameExcluded: Int,
    val xPx: Double,
    val yPx: Double,
    val widthPx: Double,
    val heightPx: Double,
    val colorHex: String,
    val alternateColorHex: String? = null,
    val colorSwitchFrame: Int? = null,
    val cornerRadiusPx: Double = 0.0
)

data class TextOverlaySpec(
    val fontFamily: String,
    val fontWeight: Int,
    val fontRelativePath: String,
    val fontSha256: String = "",
    val extraFontPaths: Map<String, String> = emptyMap(),
    val extraFontSha256s: Map<String, String> = emptyMap(),
    val colorHex: String,
    val alignment: String = "centre",
    val absentPriceRule: String = "",
    val defaultStyle: TextStyleSpec,
    val endSectionStyle: TextStyleSpec?,
    val endSectionStartFrame: Int?,
    val exportBand: BandExportSpec,
    val relief: TextReliefSpec,
    val wave: WaveSpec?,
    val fieldBindings: Map<String, List<String>>,
    val maxLinesByField: Map<String, Int>,
    val windows: List<TextWindowSpec>,
    val fadeFrames: Int = 16,
    val outlineColorHex: String? = null,
    val outlineWidthPx: Double? = null,
    val shadowOffsetYPx: Double? = null,
    val defaultTextY: Double? = null,
    val accentColorHex: String? = null,
    /** Verbatim `texte.casse` value from the partition; drives capitalization at draw time. */
    val caseMode: String = "",
    /** Verbatim `texte.prix_barre_px` value; null means the engine legacy fallback applies. */
    val strikethroughWidthPx: Double? = null,
    /** Verbatim `texte.condition_si_non_vide` value. */
    val conditionOnlyIfNonEmpty: Boolean = false,
    /** Source-defined named group motions; empty for legacy partitions. */
    val motionGroups: List<TextMotionGroupSpec> = emptyList(),
    /** Generic plan-authored vector decorations; empty preserves all existing templates. */
    val decorations: List<TextDecorationSpec> = emptyList(),
    /** Darkening under the text blocks, linked by [TextWindowSpec.scrimId]. */
    val scrims: List<TextScrimSpec> = emptyList()
)

data class AudioMixConfig(
    val profileId: String,
    val includeCaptureVoice: Boolean,
    val targetLufs: Double = -16.0,
    val bgGainDb: Double = -3.0,
    val underSpeechGainDb: Double = -10.0,
    val attackMs: Int = 120,
    val releaseMs: Int = 450,
    val speechMarginDb: Double = -6.0,
    val peakLimitDb: Double = -2.6,
    val minimumVoiceMusicGapDb: Double? = null,
    /** Declared ducking depth (music bed reduction under speech), when the contract states it. */
    val duckDepthDb: Double? = null,
    val voiceGainDb: Double = 0.0,
    val attackCurve: String = "",
    val releaseCurve: String = "",
    val truePeakMaxDbtp: Double? = null,
    val deliveryFormat: String = "",
    /** Declared speech/music quality target, retained for reporting; not a command to attenuate the music bed further. */
    val minimumSpeechToMusicDb: Double? = null,
    /** Optional profile-owned VAD threshold; null preserves legacy engine defaults. */
    val voiceVadThresholdDbfs: Double? = null,
    /** Optional profile-owned silence hold before the music release envelope starts. */
    val voiceHoldMs: Int? = null,
    /** Profile-owned music fades applied to the final render timeline. */
    val musicFadeInMs: Int = 0,
    val musicFadeOutMs: Int = 0,
    val musicDurationMs: Int = 0,
    /** Measured integrated loudness and true peak of the selected approved source, when declared. */
    val sourceMusicLufs: Double? = null,
    val sourceMusicTruePeakDbtp: Double? = null
)

data class ApprovedTrack(
    val number: Int,
    val title: String,
    val artist: String,
    val licence: String,
    val credit: String,
    val relativePath: String,
    val sha256: String,
    val preMeasuredLufs: Double? = null,
    val preMeasuredTruePeakDbtp: Double? = null,
    val sourceStartSec: Double = 0.0,
    val originalSourceStartSec: Double = sourceStartSec,
    val targetLufs: Double? = null,
    val truePeakLimitDbtp: Double? = null,
    val fadeInMs: Int = 0,
    val fadeOutMs: Int = 0,
    val externalId: String = ""
)

data class AudioProfileSpec(
    val id: String,
    val version: String,
    val status: String,
    val rotationMode: String,
    val approvedNumbers: List<Int>,
    val voiceApproved: Boolean,
    val mixApproved: Boolean,
    val tracks: List<ApprovedTrack>,
    val mix: AudioMixConfig,
    /** Explicit founder approval record, never inferred from a technical mix flag. */
    val founderApprovalId: String = "",
    val founderApprovedTrackNumbers: Set<Int> = emptySet(),
    val founderApprovedFiles: Set<String> = emptySet()
) {
    /** True only when an explicit versioned record covers every playable track. */
    val hasFounderApprovedSelection: Boolean
        get() = founderApprovalId.isNotBlank() &&
            founderApprovedTrackNumbers.isNotEmpty() &&
            tracks.isNotEmpty() &&
            tracks.all { it.number in founderApprovedTrackNumbers && it.relativePath in founderApprovedFiles }
}

data class RenderPlan(
    val templateId: String,
    val version: String,
    val statusLabel: String = "",
    val fps: Int,
    val width: Int,
    val height: Int,
    val totalFrames: Int,
    val scenes: List<SceneSpec>,
    val transitions: List<TransitionSpec>,
    val textOverlay: TextOverlaySpec?,
    val colorMode: String,
    val colorGrading: ColorGradingSpec = ColorGradingSpec(mode = colorMode),
    val audioProfileId: String,
    val requiredCapabilities: Set<CapabilityId>,
    val unknownCapabilities: List<String>,
    val frameStyleCuts: List<FrameStyleCut> = emptyList(),
    /** Verbatim `effets.type` value (e.g. `coupe_franche`); cuts stay hard unless a `liaison` says otherwise. */
    val cutMode: String = "",
    /** Declared non-transition visual effects, converted verbatim from the package contract. */
    val visualEffects: List<VisualEffectSpec> = emptyList(),
    /** Declared optical accents carried by hard cuts. */
    val cutImpacts: List<CutImpactSpec> = emptyList(),
    /** Picture treatment of the montage itself; it follows the montage when it is borrowed. */
    val look: MontageLook = MontageLook.NONE,
    /** First frame of a declared still ending; the previous picture is held from there. */
    val stableTailStartFrame: Int? = null,
    /** Whether source capture audio may be retained; false still permits a silent AAC export track. */
    val includeCaptureAudio: Boolean = true,
    /** Exact source plan JSON for audit/replay when adapting a historical template identity. */
    val sourcePlanJson: String = "",
    /** Runtime assignment metadata; null before rotation preparation. */
    val rotationMetadata: RenderRotationMetadata? = null
) {
    val durationSec: Double get() = totalFrames.toDouble() / fps.toDouble()
}
