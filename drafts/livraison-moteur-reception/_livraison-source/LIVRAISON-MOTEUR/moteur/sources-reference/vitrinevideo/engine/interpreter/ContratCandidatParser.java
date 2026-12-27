package com.vitrinevideo.engine.interpreter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* compiled from: ContratCandidatParser.kt */
@Metadata(d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\bÆ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u000e\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0007J\u0018\u0010\b\u001a\u00020\t2\u0006\u0010\u0006\u001a\u00020\u00072\b\b\u0002\u0010\n\u001a\u00020\u000bJ\u0018\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u000e0\r2\b\u0010\u000f\u001a\u0004\u0018\u00010\u0010H\u0002J\u001a\u0010\u0011\u001a\u00020\u000b2\b\u0010\u0012\u001a\u0004\u0018\u00010\u00102\u0006\u0010\u0013\u001a\u00020\u000bH\u0002¨\u0006\u0014"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/ContratCandidatParser;", "", "<init>", "()V", "canParse", "", "json", "Lorg/json/JSONObject;", "parse", "Lcom/vitrinevideo/engine/interpreter/RenderPlan;", "assetRoot", "", "parseVisualEffects", "", "Lcom/vitrinevideo/engine/interpreter/VisualEffectSpec;", "arr", "Lorg/json/JSONArray;", "rgbHex", "rgb", "fallback", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class ContratCandidatParser {
    public static final ContratCandidatParser INSTANCE = new ContratCandidatParser();

    private ContratCandidatParser() {
    }

    public final boolean canParse(JSONObject json) {
        Intrinsics.checkNotNullParameter(json, "json");
        String strOptString = json.optString("template_id");
        Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
        return !StringsKt.isBlank(strOptString) && json.has("scenes") && json.has("effets") && json.has("typographie");
    }

    public static /* synthetic */ RenderPlan parse$default(ContratCandidatParser contratCandidatParser, JSONObject jSONObject, String str, int i, Object obj) {
        if ((i & 2) != 0) {
            str = "templates/commerce/commerce-t1/assets/fonts/";
        }
        return contratCandidatParser.parse(jSONObject, str);
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code restructure failed: missing block: B:84:0x0447, code lost:
    
        throw new java.lang.IllegalArgumentException(("Scène " + r3 + ": intervalle sortie_s discontinu ou invalide").toString());
     */
    /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue
    java.lang.NullPointerException: Cannot invoke "java.util.List.iterator()" because the return value of "jadx.core.dex.visitors.regions.SwitchOverStringVisitor$SwitchData.getNewCases()" is null
    	at jadx.core.dex.visitors.regions.SwitchOverStringVisitor.restoreSwitchOverString(SwitchOverStringVisitor.java:109)
    	at jadx.core.dex.visitors.regions.SwitchOverStringVisitor.visitRegion(SwitchOverStringVisitor.java:66)
    	at jadx.core.dex.visitors.regions.DepthRegionTraversal.traverseIterativeStepInternal(DepthRegionTraversal.java:77)
    	at jadx.core.dex.visitors.regions.DepthRegionTraversal.traverseIterativeStepInternal(DepthRegionTraversal.java:82)
     */
    /* JADX WARN: Removed duplicated region for block: B:294:0x0ad9  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public final com.vitrinevideo.engine.interpreter.RenderPlan parse(org.json.JSONObject r128, java.lang.String r129) throws org.json.JSONException {
        /*
            Method dump skipped, instructions count: 4040
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vitrinevideo.engine.interpreter.ContratCandidatParser.parse(org.json.JSONObject, java.lang.String):com.vitrinevideo.engine.interpreter.RenderPlan");
    }

    private static final String parse$fontFile(JSONObject jSONObject, String str, String str2, String str3) {
        String strOptString = jSONObject.optString(str3, "");
        Intrinsics.checkNotNull(strOptString);
        if (StringsKt.isBlank(strOptString)) {
            strOptString = null;
        }
        if (strOptString != null) {
            return strOptString;
        }
        if (Intrinsics.areEqual(str3, "script")) {
            Intrinsics.checkNotNull(str);
            return str;
        }
        Intrinsics.checkNotNull(str2);
        return str2;
    }

    private static final String parse$fontHash(JSONObject jSONObject, JSONObject jSONObject2, String str) {
        String strOptString = jSONObject.optString(str, "");
        if (StringsKt.isBlank(strOptString)) {
            String strOptString2 = jSONObject2.optString(str, "");
            Intrinsics.checkNotNull(strOptString2);
            if (!new Regex("^[0-9a-fA-F]{64}$").matches(strOptString2)) {
                strOptString2 = null;
            }
            strOptString = strOptString2 != null ? strOptString2 : "";
        }
        return strOptString;
    }

    /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
    /* JADX WARN: Removed duplicated region for block: B:37:0x00a4 A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:63:0x014e A[ADDED_TO_REGION, REMOVE, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private final java.util.List<com.vitrinevideo.engine.interpreter.VisualEffectSpec> parseVisualEffects(org.json.JSONArray r33) throws org.json.JSONException {
        /*
            Method dump skipped, instructions count: 426
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vitrinevideo.engine.interpreter.ContratCandidatParser.parseVisualEffects(org.json.JSONArray):java.util.List");
    }

    private static final Pair<Double, Double> parseVisualEffects$pair(JSONObject jSONObject, String str) {
        JSONArray jSONArrayOptJSONArray = jSONObject.optJSONArray(str);
        if (jSONArrayOptJSONArray == null) {
            return null;
        }
        if (jSONArrayOptJSONArray.length() < 2) {
            throw new IllegalArgumentException((str + " requires two values").toString());
        }
        return TuplesKt.to(Double.valueOf(jSONArrayOptJSONArray.getDouble(0)), Double.valueOf(jSONArrayOptJSONArray.getDouble(1)));
    }

    private static final List<EffectKeyframe> parseVisualEffects$keys(JSONObject jSONObject, String str) throws JSONException {
        JSONArray jSONArrayOptJSONArray = jSONObject.optJSONArray(str);
        if (jSONArrayOptJSONArray == null) {
            return CollectionsKt.emptyList();
        }
        IntRange intRangeUntil = RangesKt.until(0, jSONArrayOptJSONArray.length());
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRangeUntil, 10));
        Iterator<Integer> it = intRangeUntil.iterator();
        while (it.hasNext()) {
            JSONArray jSONArray = jSONArrayOptJSONArray.getJSONArray(((IntIterator) it).nextInt());
            arrayList.add(new EffectKeyframe(jSONArray.getInt(0), jSONArray.getDouble(1)));
        }
        return arrayList;
    }

    private final String rgbHex(JSONArray rgb, String fallback) {
        if (rgb == null || rgb.length() < 3) {
            return fallback;
        }
        String str = String.format("#%02X%02X%02X", Arrays.copyOf(new Object[]{Integer.valueOf(RangesKt.coerceIn(rgb.getInt(0), 0, 255)), Integer.valueOf(RangesKt.coerceIn(rgb.getInt(1), 0, 255)), Integer.valueOf(RangesKt.coerceIn(rgb.getInt(2), 0, 255))}, 3));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        return str;
    }
}
