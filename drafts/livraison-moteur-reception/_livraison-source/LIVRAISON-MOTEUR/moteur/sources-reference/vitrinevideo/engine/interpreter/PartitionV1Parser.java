package com.vitrinevideo.engine.interpreter;

import androidx.core.os.EnvironmentCompat;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.json.JSONObject;

/* compiled from: PartitionV1Parser.kt */
@Metadata(d1 = {"\u0000t\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u0006\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010#\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010!\n\u0000\bÆ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u000e\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0007J\u000e\u0010\b\u001a\u00020\t2\u0006\u0010\u0006\u001a\u00020\u0007JX\u0010\n\u001a\b\u0012\u0004\u0012\u00020\f0\u000b2\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\u00102\b\u0010\u0012\u001a\u0004\u0018\u00010\u00132\u0018\u0010\u0014\u001a\u0014\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020\u0010\u0012\u0004\u0012\u00020\u00160\u00150\u000b2\f\u0010\u0017\u001a\b\u0012\u0004\u0012\u00020\u00180\u000bH\u0002J\u0012\u0010\u0019\u001a\u0004\u0018\u00010\u001a2\u0006\u0010\u001b\u001a\u00020\u000eH\u0002JJ\u0010\u001c\u001a\u00020\u001d2\u0006\u0010\u001e\u001a\u00020\u00072\f\u0010\u001f\u001a\b\u0012\u0004\u0012\u00020 0\u000b2\u0006\u0010!\u001a\u00020\u00102\u0006\u0010\"\u001a\u00020\u00102\f\u0010#\u001a\b\u0012\u0004\u0012\u00020%0$2\f\u0010&\u001a\b\u0012\u0004\u0012\u00020\u000e0'H\u0002¨\u0006("}, d2 = {"Lcom/vitrinevideo/engine/interpreter/PartitionV1Parser;", "", "<init>", "()V", "canParse", "", "json", "Lorg/json/JSONObject;", "parse", "Lcom/vitrinevideo/engine/interpreter/RenderPlan;", "buildSceneShots", "", "Lcom/vitrinevideo/engine/interpreter/CutSegmentSpec;", "sceneId", "", "debut", "", "finExclue", "grid", "Lcom/vitrinevideo/engine/interpreter/GridLayoutSpec;", "zoomEvents", "Lkotlin/Pair;", "", "frameStyleCuts", "Lcom/vitrinevideo/engine/interpreter/FrameStyleCut;", "mapTransitionType", "Lcom/vitrinevideo/engine/interpreter/TransitionType;", "wire", "parseTextSpec", "Lcom/vitrinevideo/engine/interpreter/TextOverlaySpec;", "t", "scenes", "Lcom/vitrinevideo/engine/interpreter/SceneSpec;", "width", "height", "required", "", "Lcom/vitrinevideo/engine/capabilities/CapabilityId;", EnvironmentCompat.MEDIA_UNKNOWN, "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class PartitionV1Parser {
    public static final PartitionV1Parser INSTANCE = new PartitionV1Parser();

    private PartitionV1Parser() {
    }

    public final boolean canParse(JSONObject json) {
        Intrinsics.checkNotNullParameter(json, "json");
        return json.has("template_id") && json.has("scenes") && json.has("dimensions") && json.has("fps");
    }

    /* JADX WARN: Removed duplicated region for block: B:134:0x03fb  */
    /* JADX WARN: Removed duplicated region for block: B:143:0x0436  */
    /* JADX WARN: Removed duplicated region for block: B:223:0x03fe A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:62:0x017a  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public final com.vitrinevideo.engine.interpreter.RenderPlan parse(org.json.JSONObject r58) {
        /*
            Method dump skipped, instructions count: 1771
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vitrinevideo.engine.interpreter.PartitionV1Parser.parse(org.json.JSONObject):com.vitrinevideo.engine.interpreter.RenderPlan");
    }

    /* JADX WARN: Removed duplicated region for block: B:38:0x0141  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private final java.util.List<com.vitrinevideo.engine.interpreter.CutSegmentSpec> buildSceneShots(java.lang.String r41, int r42, int r43, com.vitrinevideo.engine.interpreter.GridLayoutSpec r44, java.util.List<kotlin.Pair<java.lang.Integer, java.lang.Double>> r45, java.util.List<com.vitrinevideo.engine.interpreter.FrameStyleCut> r46) {
        /*
            Method dump skipped, instructions count: 887
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vitrinevideo.engine.interpreter.PartitionV1Parser.buildSceneShots(java.lang.String, int, int, com.vitrinevideo.engine.interpreter.GridLayoutSpec, java.util.List, java.util.List):java.util.List");
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code restructure failed: missing block: B:10:0x001d, code lost:
    
        if (r2.equals("crossfade") == false) goto L51;
     */
    /* JADX WARN: Code restructure failed: missing block: B:13:0x0027, code lost:
    
        if (r2.equals("cut_sec") == false) goto L51;
     */
    /* JADX WARN: Code restructure failed: missing block: B:20:0x003f, code lost:
    
        if (r2.equals("wipe_directionnel") == false) goto L51;
     */
    /* JADX WARN: Code restructure failed: missing block: B:23:0x0048, code lost:
    
        if (r2.equals("fondu") == false) goto L51;
     */
    /* JADX WARN: Code restructure failed: missing block: B:26:0x0051, code lost:
    
        if (r2.equals("coupe") == false) goto L51;
     */
    /* JADX WARN: Code restructure failed: missing block: B:29:0x005a, code lost:
    
        if (r2.equals("cut") == false) goto L51;
     */
    /* JADX WARN: Code restructure failed: missing block: B:33:0x0066, code lost:
    
        if (r2.equals("wipe_geometrique") == false) goto L51;
     */
    /* JADX WARN: Code restructure failed: missing block: B:37:0x0072, code lost:
    
        if (r2.equals("zoom_punch") == false) goto L51;
     */
    /* JADX WARN: Code restructure failed: missing block: B:40:0x007b, code lost:
    
        if (r2.equals("punch_cut") == false) goto L51;
     */
    /* JADX WARN: Code restructure failed: missing block: B:44:0x0087, code lost:
    
        if (r2.equals("fondu_court_crossfade") == false) goto L51;
     */
    /* JADX WARN: Code restructure failed: missing block: B:55:?, code lost:
    
        return com.vitrinevideo.engine.interpreter.TransitionType.CUT;
     */
    /* JADX WARN: Code restructure failed: missing block: B:56:?, code lost:
    
        return com.vitrinevideo.engine.interpreter.TransitionType.WIPE_DIRECTIONNEL;
     */
    /* JADX WARN: Code restructure failed: missing block: B:57:?, code lost:
    
        return com.vitrinevideo.engine.interpreter.TransitionType.PUNCH;
     */
    /* JADX WARN: Code restructure failed: missing block: B:58:?, code lost:
    
        return com.vitrinevideo.engine.interpreter.TransitionType.CROSSFADE;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private final com.vitrinevideo.engine.interpreter.TransitionType mapTransitionType(java.lang.String r2) {
        /*
            r1 = this;
            int r0 = r2.hashCode()
            switch(r0) {
                case -1118814982: goto L8d;
                case -1085649185: goto L81;
                case -1046639695: goto L75;
                case -304923198: goto L6c;
                case -197388505: goto L60;
                case 98882: goto L54;
                case 94851390: goto L4b;
                case 97614870: goto L42;
                case 733127342: goto L39;
                case 889429608: goto L2b;
                case 1128234196: goto L21;
                case 1397903036: goto L17;
                case 1533033478: goto L9;
                default: goto L7;
            }
        L7:
            goto L99
        L9:
            java.lang.String r0 = "quatre_volets"
            boolean r2 = r2.equals(r0)
            if (r2 != 0) goto L13
            goto L99
        L13:
            com.vitrinevideo.engine.interpreter.TransitionType r2 = com.vitrinevideo.engine.interpreter.TransitionType.QUATRE_VOLETS
            goto L9a
        L17:
            java.lang.String r0 = "crossfade"
            boolean r2 = r2.equals(r0)
            if (r2 != 0) goto L8a
            goto L99
        L21:
            java.lang.String r0 = "cut_sec"
            boolean r2 = r2.equals(r0)
            if (r2 != 0) goto L5d
            goto L99
        L2b:
            java.lang.String r0 = "case_vers_plein_cadre"
            boolean r2 = r2.equals(r0)
            if (r2 != 0) goto L35
            goto L99
        L35:
            com.vitrinevideo.engine.interpreter.TransitionType r2 = com.vitrinevideo.engine.interpreter.TransitionType.CASE_VERS_PLEIN_CADRE
            goto L9a
        L39:
            java.lang.String r0 = "wipe_directionnel"
            boolean r2 = r2.equals(r0)
            if (r2 != 0) goto L69
            goto L99
        L42:
            java.lang.String r0 = "fondu"
            boolean r2 = r2.equals(r0)
            if (r2 != 0) goto L8a
            goto L99
        L4b:
            java.lang.String r0 = "coupe"
            boolean r2 = r2.equals(r0)
            if (r2 != 0) goto L5d
            goto L99
        L54:
            java.lang.String r0 = "cut"
            boolean r2 = r2.equals(r0)
            if (r2 != 0) goto L5d
            goto L99
        L5d:
            com.vitrinevideo.engine.interpreter.TransitionType r2 = com.vitrinevideo.engine.interpreter.TransitionType.CUT
            goto L9a
        L60:
            java.lang.String r0 = "wipe_geometrique"
            boolean r2 = r2.equals(r0)
            if (r2 != 0) goto L69
            goto L99
        L69:
            com.vitrinevideo.engine.interpreter.TransitionType r2 = com.vitrinevideo.engine.interpreter.TransitionType.WIPE_DIRECTIONNEL
            goto L9a
        L6c:
            java.lang.String r0 = "zoom_punch"
            boolean r2 = r2.equals(r0)
            if (r2 != 0) goto L7e
            goto L99
        L75:
            java.lang.String r0 = "punch_cut"
            boolean r2 = r2.equals(r0)
            if (r2 != 0) goto L7e
            goto L99
        L7e:
            com.vitrinevideo.engine.interpreter.TransitionType r2 = com.vitrinevideo.engine.interpreter.TransitionType.PUNCH
            goto L9a
        L81:
            java.lang.String r0 = "fondu_court_crossfade"
            boolean r2 = r2.equals(r0)
            if (r2 != 0) goto L8a
            goto L99
        L8a:
            com.vitrinevideo.engine.interpreter.TransitionType r2 = com.vitrinevideo.engine.interpreter.TransitionType.CROSSFADE
            goto L9a
        L8d:
            java.lang.String r0 = "balayage_diagonal"
            boolean r2 = r2.equals(r0)
            if (r2 != 0) goto L96
            goto L99
        L96:
            com.vitrinevideo.engine.interpreter.TransitionType r2 = com.vitrinevideo.engine.interpreter.TransitionType.BALAYAGE_DIAGONAL
            goto L9a
        L99:
            r2 = 0
        L9a:
            return r2
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vitrinevideo.engine.interpreter.PartitionV1Parser.mapTransitionType(java.lang.String):com.vitrinevideo.engine.interpreter.TransitionType");
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code restructure failed: missing block: B:85:0x03fd, code lost:
    
        if (r5.equals("pop") == false) goto L92;
     */
    /* JADX WARN: Code restructure failed: missing block: B:88:0x0406, code lost:
    
        if (r5.equals("slide_pop") == false) goto L92;
     */
    /* JADX WARN: Code restructure failed: missing block: B:90:0x0409, code lost:
    
        r5 = com.vitrinevideo.engine.interpreter.TextEntryAnim.SLIDE_POP;
     */
    /* JADX WARN: Removed duplicated region for block: B:92:0x0412  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private final com.vitrinevideo.engine.interpreter.TextOverlaySpec parseTextSpec(org.json.JSONObject r101, java.util.List<com.vitrinevideo.engine.interpreter.SceneSpec> r102, int r103, int r104, java.util.Set<com.vitrinevideo.engine.capabilities.CapabilityId> r105, java.util.List<java.lang.String> r106) throws org.json.JSONException {
        /*
            Method dump skipped, instructions count: 1842
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vitrinevideo.engine.interpreter.PartitionV1Parser.parseTextSpec(org.json.JSONObject, java.util.List, int, int, java.util.Set, java.util.List):com.vitrinevideo.engine.interpreter.TextOverlaySpec");
    }
}
