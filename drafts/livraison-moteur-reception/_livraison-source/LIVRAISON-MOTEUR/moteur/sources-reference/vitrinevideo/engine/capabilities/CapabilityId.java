package com.vitrinevideo.engine.capabilities;

import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

/* JADX WARN: Failed to restore enum class, 'enum' modifier and super class removed */
/* JADX WARN: Unknown enum class pattern. Please report as an issue! */
/* compiled from: CapabilityId.kt */
@Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\u000e\n\u0002\b7\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u0019\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003¢\u0006\u0004\b\u0005\u0010\u0006R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\bj\u0002\b\nj\u0002\b\u000bj\u0002\b\fj\u0002\b\rj\u0002\b\u000ej\u0002\b\u000fj\u0002\b\u0010j\u0002\b\u0011j\u0002\b\u0012j\u0002\b\u0013j\u0002\b\u0014j\u0002\b\u0015j\u0002\b\u0016j\u0002\b\u0017j\u0002\b\u0018j\u0002\b\u0019j\u0002\b\u001aj\u0002\b\u001bj\u0002\b\u001cj\u0002\b\u001dj\u0002\b\u001ej\u0002\b\u001fj\u0002\b j\u0002\b!j\u0002\b\"j\u0002\b#j\u0002\b$j\u0002\b%j\u0002\b&j\u0002\b'j\u0002\b(j\u0002\b)j\u0002\b*j\u0002\b+j\u0002\b,j\u0002\b-j\u0002\b.j\u0002\b/j\u0002\b0j\u0002\b1j\u0002\b2j\u0002\b3j\u0002\b4j\u0002\b5j\u0002\b6j\u0002\b7j\u0002\b8j\u0002\b9¨\u0006:"}, d2 = {"Lcom/vitrinevideo/engine/capabilities/CapabilityId;", "", "wireName", "", "description", "<init>", "(Ljava/lang/String;ILjava/lang/String;Ljava/lang/String;)V", "getWireName", "()Ljava/lang/String;", "getDescription", "VIDEO_SCENE_TRIM", "VIDEO_SOURCE_SPEED", "VIDEO_CROP_ZOOM", "VIDEO_MOTION_CURVE", "VIDEO_FREEZE_TAIL", "VIDEO_GRID_2X2_SINGLE_SOURCE", "VIDEO_VIEWPORT_TRAJECTORY", "VIDEO_EFFECT_ZOOM", "VIDEO_EFFECT_COLOR_VEIL", "VIDEO_EFFECT_LOCAL_GLOW", "VIDEO_EFFECT_FREEZE_CROSSFADE", "VIDEO_EFFECT_BLURRED_OVERLAY", "VIDEO_EFFECT_TEXT_SCRIM", "VIDEO_EFFECT_FINAL_FADE", "COLOR_SOURCE_NATIVE", "TRANSITION_CUT", "TRANSITION_QUATRE_VOLETS", "TRANSITION_CASE_VERS_PLEIN_CADRE", "TRANSITION_BALAYAGE_DIAGONAL", "TRANSITION_WIPE_DIRECTIONNEL", "TRANSITION_CROSSFADE", "TRANSITION_RADIAL_IRIS", "TRANSITION_DIAGONAL_PUSH", "TRANSITION_SPLIT_SLIDE", "TRANSITION_PUNCH", "TRANSITION_LAMELLES_OUVERTURE", "TRANSITION_LAMELLES_FERMETURE", "TRANSITION_ECLAT_COLORE", "TRANSITION_PAPIER_OBLIQUE", "TRANSITION_POUSSEE_VOILE", "TRANSITION_FENTE_HORIZONTALE", "TRANSITION_TRANCHE_PIP", "TRANSITION_BANDE_OBLIQUE_RECUL", "TEXT_STYLED_WINDOWS", "TEXT_MOTION_GROUP_REVEAL", "TEXT_ANIM_COUPE", "TEXT_ANIM_FONDU", "TEXT_ANIM_VAGUE_CHAR", "TEXT_ANIM_SLIDE_POP", "TEXT_ANIM_PLUME", "TEXT_ANIM_LEVER", "TEXT_ANIM_VAGUE_REVEAL", "TEXT_MULTI_FONT", "TEXT_STRIKETHROUGH", "AUDIO_CAPTURES_DUCKING", "AUDIO_MUSIC_ONLY", "AUDIO_CYCLIC_ROTATION", "EXPORT_MP4_H264_AAC", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class CapabilityId {
    private static final /* synthetic */ EnumEntries $ENTRIES;
    private static final /* synthetic */ CapabilityId[] $VALUES;
    private final String description;
    private final String wireName;
    public static final CapabilityId VIDEO_SCENE_TRIM = new CapabilityId("VIDEO_SCENE_TRIM", 0, "video.scene_trim", "Trimming and sequential composition of capture clips by frame range");
    public static final CapabilityId VIDEO_SOURCE_SPEED = new CapabilityId("VIDEO_SOURCE_SPEED", 1, "video.source_speed", "Frame-accurate source playback speed remapping within output shot durations");
    public static final CapabilityId VIDEO_CROP_ZOOM = new CapabilityId("VIDEO_CROP_ZOOM", 2, "video.crop_zoom", "Normalized center-crop (cx, cy, zoom) and aspect-ratio framing");
    public static final CapabilityId VIDEO_MOTION_CURVE = new CapabilityId("VIDEO_MOTION_CURVE", 3, "video.motion_curve", "Continuous per-shot zoom/pan keyframes (zoom_in, zoom_out, pan_h, pan_v, diagonale, punch)");
    public static final CapabilityId VIDEO_FREEZE_TAIL = new CapabilityId("VIDEO_FREEZE_TAIL", 4, "video.freeze_tail", "Extending short source shots by holding tail frame");
    public static final CapabilityId VIDEO_GRID_2X2_SINGLE_SOURCE = new CapabilityId("VIDEO_GRID_2X2_SINGLE_SOURCE", 5, "video.grid_2x2_single_source", "2x2 multi-viewport grid from single clip with divider and cell permutations");
    public static final CapabilityId VIDEO_VIEWPORT_TRAJECTORY = new CapabilityId("VIDEO_VIEWPORT_TRAJECTORY", 6, "video.viewport_trajectory", "Declared normalized crop-centre trajectory per scene with frame-accurate interpolation");
    public static final CapabilityId VIDEO_EFFECT_ZOOM = new CapabilityId("VIDEO_EFFECT_ZOOM", 7, "video.effect_zoom", "Declared per-effect zoom ramp with maximum-zoom clamp");
    public static final CapabilityId VIDEO_EFFECT_COLOR_VEIL = new CapabilityId("VIDEO_EFFECT_COLOR_VEIL", 8, "video.effect_color_veil", "Declared colour veil with keyframed opacity composited over the scene");
    public static final CapabilityId VIDEO_EFFECT_LOCAL_GLOW = new CapabilityId("VIDEO_EFFECT_LOCAL_GLOW", 9, "video.effect_local_glow", "Declared mobile local reflection/glow with radial falloff and screen blending");
    public static final CapabilityId VIDEO_EFFECT_FREEZE_CROSSFADE = new CapabilityId("VIDEO_EFFECT_FREEZE_CROSSFADE", 10, "video.effect_freeze_crossfade", "Crossfade from a held outgoing frame with declared zoom-out and incoming alpha ramp");
    public static final CapabilityId VIDEO_EFFECT_BLURRED_OVERLAY = new CapabilityId("VIDEO_EFFECT_BLURRED_OVERLAY", 11, "video.effect_blurred_overlay", "Declared blurred duplicate overlay with keyframed opacity");
    public static final CapabilityId VIDEO_EFFECT_TEXT_SCRIM = new CapabilityId("VIDEO_EFFECT_TEXT_SCRIM", 12, "video.effect_text_scrim", "Declared localized darkening band behind merchant text");
    public static final CapabilityId VIDEO_EFFECT_FINAL_FADE = new CapabilityId("VIDEO_EFFECT_FINAL_FADE", 13, "video.effect_final_fade", "Declared final fade applied after text compositing");
    public static final CapabilityId COLOR_SOURCE_NATIVE = new CapabilityId("COLOR_SOURCE_NATIVE", 14, "color.source_native", "Pass-through native camera color space without forced tint");
    public static final CapabilityId TRANSITION_CUT = new CapabilityId("TRANSITION_CUT", 15, "transition.cut", "Hard cut between scenes or shots");
    public static final CapabilityId TRANSITION_QUATRE_VOLETS = new CapabilityId("TRANSITION_QUATRE_VOLETS", 16, "transition.quatre_volets", "4-quadrant staggered wipe reveal");
    public static final CapabilityId TRANSITION_CASE_VERS_PLEIN_CADRE = new CapabilityId("TRANSITION_CASE_VERS_PLEIN_CADRE", 17, "transition.case_vers_plein_cadre", "Bottom-left cell expanding to full frame");
    public static final CapabilityId TRANSITION_BALAYAGE_DIAGONAL = new CapabilityId("TRANSITION_BALAYAGE_DIAGONAL", 18, "transition.balayage_diagonal", "Diagonal left-to-right sweep reveal");
    public static final CapabilityId TRANSITION_WIPE_DIRECTIONNEL = new CapabilityId("TRANSITION_WIPE_DIRECTIONNEL", 19, "transition.wipe_directionnel", "Horizontal/vertical directional wipe");
    public static final CapabilityId TRANSITION_CROSSFADE = new CapabilityId("TRANSITION_CROSSFADE", 20, "transition.crossfade", "Alpha crossfade transition");
    public static final CapabilityId TRANSITION_RADIAL_IRIS = new CapabilityId("TRANSITION_RADIAL_IRIS", 21, "transition.radial_iris", "Parameterized radial iris transition with preserved outgoing frame and declared centre");
    public static final CapabilityId TRANSITION_DIAGONAL_PUSH = new CapabilityId("TRANSITION_DIAGONAL_PUSH", 22, "transition.diagonal_push", "Parameterized diagonal full-frame push with a moving edge accent");
    public static final CapabilityId TRANSITION_SPLIT_SLIDE = new CapabilityId("TRANSITION_SPLIT_SLIDE", 23, "transition.split_slide", "Two-panel source-defined split slide that converges to the incoming frame");
    public static final CapabilityId TRANSITION_PUNCH = new CapabilityId("TRANSITION_PUNCH", 24, "transition.punch", "Speed-ramp zoom punch transition");
    public static final CapabilityId TRANSITION_LAMELLES_OUVERTURE = new CapabilityId("TRANSITION_LAMELLES_OUVERTURE", 25, "transition.lamelles_ouverture", "Diagonal slats opening with rotating mint ring");
    public static final CapabilityId TRANSITION_LAMELLES_FERMETURE = new CapabilityId("TRANSITION_LAMELLES_FERMETURE", 26, "transition.lamelles_fermeture", "Diagonal slats closing with rotating ring and fade-out");
    public static final CapabilityId TRANSITION_ECLAT_COLORE = new CapabilityId("TRANSITION_ECLAT_COLORE", 27, "transition.eclat_colore", "Zoom push with RGB chromatic split and pastel highlight glow");
    public static final CapabilityId TRANSITION_PAPIER_OBLIQUE = new CapabilityId("TRANSITION_PAPIER_OBLIQUE", 28, "transition.papier_oblique", "Oblique wavy paper peel with light edge and drop shadow");
    public static final CapabilityId TRANSITION_POUSSEE_VOILE = new CapabilityId("TRANSITION_POUSSEE_VOILE", 29, "transition.poussee_voile", "Zoom push + horizontal shift with bright veil blend");
    public static final CapabilityId TRANSITION_FENTE_HORIZONTALE = new CapabilityId("TRANSITION_FENTE_HORIZONTALE", 30, "transition.fente_horizontale", "Horizontal wavy slit reveal with bright rim flash");
    public static final CapabilityId TRANSITION_TRANCHE_PIP = new CapabilityId("TRANSITION_TRANCHE_PIP", 31, "transition.tranche_pip", "Expanding picture-in-picture slice to full frame");
    public static final CapabilityId TRANSITION_BANDE_OBLIQUE_RECUL = new CapabilityId("TRANSITION_BANDE_OBLIQUE_RECUL", 32, "transition.bande_oblique_recul", "Darkened tail + diagonal band sweep with zoom-out pull-back");
    public static final CapabilityId TEXT_STYLED_WINDOWS = new CapabilityId("TEXT_STYLED_WINDOWS", 33, "text.styled_windows", "Timed text overlays with TTF font, wrapping, auto-fit, stroke, shadow and absent-field omission");
    public static final CapabilityId TEXT_MOTION_GROUP_REVEAL = new CapabilityId("TEXT_MOTION_GROUP_REVEAL", 34, "text.motion_group_reveal", "Plan-authored shared horizontal mask reveal with optional vertical settle per text window");
    public static final CapabilityId TEXT_ANIM_COUPE = new CapabilityId("TEXT_ANIM_COUPE", 35, "text.anim.coupe", "Instant text entry");
    public static final CapabilityId TEXT_ANIM_FONDU = new CapabilityId("TEXT_ANIM_FONDU", 36, "text.anim.fondu", "Alpha fade-in text entry");
    public static final CapabilityId TEXT_ANIM_VAGUE_CHAR = new CapabilityId("TEXT_ANIM_VAGUE_CHAR", 37, "text.anim.vague_char", "Per-character keyframed wave (dx, dy, rotation, scale)");
    public static final CapabilityId TEXT_ANIM_SLIDE_POP = new CapabilityId("TEXT_ANIM_SLIDE_POP", 38, "text.anim.slide_pop", "Block fade/slide/pop animation");
    public static final CapabilityId TEXT_ANIM_PLUME = new CapabilityId("TEXT_ANIM_PLUME", 39, "text.anim.plume", "Left-to-right slanted feather wipe reveal with cubic ease");
    public static final CapabilityId TEXT_ANIM_LEVER = new CapabilityId("TEXT_ANIM_LEVER", 40, "text.anim.lever", "Upward vertical slide with cubic fade-in");
    public static final CapabilityId TEXT_ANIM_VAGUE_REVEAL = new CapabilityId("TEXT_ANIM_VAGUE_REVEAL", 41, "text.anim.vague_reveal", "Slanted wave wipe reveal with horizontal drift");
    public static final CapabilityId TEXT_MULTI_FONT = new CapabilityId("TEXT_MULTI_FONT", 42, "text.multi_font", "Per-window font selection and automatic missing-glyph fallback font");
    public static final CapabilityId TEXT_STRIKETHROUGH = new CapabilityId("TEXT_STRIKETHROUGH", 43, "text.strikethrough", "Strikethrough line rendering (e.g. crossed-out regular price)");
    public static final CapabilityId AUDIO_CAPTURES_DUCKING = new CapabilityId("AUDIO_CAPTURES_DUCKING", 44, "audio.captures_ducking", "Capture audio alignment with RMS VAD music ducking and peak limiting");
    public static final CapabilityId AUDIO_MUSIC_ONLY = new CapabilityId("AUDIO_MUSIC_ONLY", 45, "audio.music_only", "Music bed only without capture audio");
    public static final CapabilityId AUDIO_CYCLIC_ROTATION = new CapabilityId("AUDIO_CYCLIC_ROTATION", 46, "audio.cyclic_rotation", "Transactional SQLite cyclic track rotation (committed on success)");
    public static final CapabilityId EXPORT_MP4_H264_AAC = new CapabilityId("EXPORT_MP4_H264_AAC", 47, "export.mp4_h264_aac", "H.264/AVC + AAC MP4 export with faststart");

    private static final /* synthetic */ CapabilityId[] $values() {
        return new CapabilityId[]{VIDEO_SCENE_TRIM, VIDEO_SOURCE_SPEED, VIDEO_CROP_ZOOM, VIDEO_MOTION_CURVE, VIDEO_FREEZE_TAIL, VIDEO_GRID_2X2_SINGLE_SOURCE, VIDEO_VIEWPORT_TRAJECTORY, VIDEO_EFFECT_ZOOM, VIDEO_EFFECT_COLOR_VEIL, VIDEO_EFFECT_LOCAL_GLOW, VIDEO_EFFECT_FREEZE_CROSSFADE, VIDEO_EFFECT_BLURRED_OVERLAY, VIDEO_EFFECT_TEXT_SCRIM, VIDEO_EFFECT_FINAL_FADE, COLOR_SOURCE_NATIVE, TRANSITION_CUT, TRANSITION_QUATRE_VOLETS, TRANSITION_CASE_VERS_PLEIN_CADRE, TRANSITION_BALAYAGE_DIAGONAL, TRANSITION_WIPE_DIRECTIONNEL, TRANSITION_CROSSFADE, TRANSITION_RADIAL_IRIS, TRANSITION_DIAGONAL_PUSH, TRANSITION_SPLIT_SLIDE, TRANSITION_PUNCH, TRANSITION_LAMELLES_OUVERTURE, TRANSITION_LAMELLES_FERMETURE, TRANSITION_ECLAT_COLORE, TRANSITION_PAPIER_OBLIQUE, TRANSITION_POUSSEE_VOILE, TRANSITION_FENTE_HORIZONTALE, TRANSITION_TRANCHE_PIP, TRANSITION_BANDE_OBLIQUE_RECUL, TEXT_STYLED_WINDOWS, TEXT_MOTION_GROUP_REVEAL, TEXT_ANIM_COUPE, TEXT_ANIM_FONDU, TEXT_ANIM_VAGUE_CHAR, TEXT_ANIM_SLIDE_POP, TEXT_ANIM_PLUME, TEXT_ANIM_LEVER, TEXT_ANIM_VAGUE_REVEAL, TEXT_MULTI_FONT, TEXT_STRIKETHROUGH, AUDIO_CAPTURES_DUCKING, AUDIO_MUSIC_ONLY, AUDIO_CYCLIC_ROTATION, EXPORT_MP4_H264_AAC};
    }

    public static EnumEntries<CapabilityId> getEntries() {
        return $ENTRIES;
    }

    private CapabilityId(String str, int i, String str2, String str3) {
        this.wireName = str2;
        this.description = str3;
    }

    public final String getDescription() {
        return this.description;
    }

    public final String getWireName() {
        return this.wireName;
    }

    static {
        CapabilityId[] capabilityIdArr$values = $values();
        $VALUES = capabilityIdArr$values;
        $ENTRIES = EnumEntriesKt.enumEntries(capabilityIdArr$values);
    }

    public static CapabilityId valueOf(String str) {
        return (CapabilityId) Enum.valueOf(CapabilityId.class, str);
    }

    public static CapabilityId[] values() {
        return (CapabilityId[]) $VALUES.clone();
    }
}
