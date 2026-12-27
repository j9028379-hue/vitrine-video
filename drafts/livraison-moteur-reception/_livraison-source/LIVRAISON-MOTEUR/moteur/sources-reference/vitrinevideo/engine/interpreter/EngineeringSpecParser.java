package com.vitrinevideo.engine.interpreter;

import androidx.camera.video.AudioStats;
import androidx.media3.extractor.text.ttml.TtmlNode;
import com.vitrinevideo.engine.capabilities.CapabilityId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Set;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.Intrinsics;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* compiled from: EngineeringSpecParser.kt */
@Metadata(d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u0006\n\u0000\n\u0002\u0010#\n\u0002\u0018\u0002\n\u0000\bÆ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u000e\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0007J\u000e\u0010\b\u001a\u00020\t2\u0006\u0010\u0006\u001a\u00020\u0007J8\u0010\n\u001a\u0004\u0018\u00010\u000b2\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\r2\u0006\u0010\u000f\u001a\u00020\u00102\f\u0010\u0011\u001a\b\u0012\u0004\u0012\u00020\u00130\u0012H\u0002¨\u0006\u0014"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/EngineeringSpecParser;", "", "<init>", "()V", "canParse", "", "json", "Lorg/json/JSONObject;", "parse", "Lcom/vitrinevideo/engine/interpreter/RenderPlan;", "parseTextBlocks", "Lcom/vitrinevideo/engine/interpreter/TextOverlaySpec;", "width", "", "height", "scaleTo720", "", "required", "", "Lcom/vitrinevideo/engine/capabilities/CapabilityId;", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class EngineeringSpecParser {
    public static final EngineeringSpecParser INSTANCE = new EngineeringSpecParser();

    private EngineeringSpecParser() {
    }

    public final boolean canParse(JSONObject json) {
        Intrinsics.checkNotNullParameter(json, "json");
        return json.has("gabarit") && json.has("plans") && json.has("units");
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue
    java.lang.NullPointerException: Cannot invoke "java.util.List.iterator()" because the return value of "jadx.core.dex.visitors.regions.SwitchOverStringVisitor$SwitchData.getNewCases()" is null
    	at jadx.core.dex.visitors.regions.SwitchOverStringVisitor.restoreSwitchOverString(SwitchOverStringVisitor.java:109)
    	at jadx.core.dex.visitors.regions.SwitchOverStringVisitor.visitRegion(SwitchOverStringVisitor.java:66)
    	at jadx.core.dex.visitors.regions.DepthRegionTraversal.traverseIterativeStepInternal(DepthRegionTraversal.java:77)
    	at jadx.core.dex.visitors.regions.DepthRegionTraversal.traverseIterativeStepInternal(DepthRegionTraversal.java:82)
     */
    /* JADX WARN: Removed duplicated region for block: B:154:0x0509  */
    /* JADX WARN: Removed duplicated region for block: B:158:0x0515  */
    /* JADX WARN: Removed duplicated region for block: B:169:0x0536  */
    /* JADX WARN: Removed duplicated region for block: B:170:0x0539  */
    /* JADX WARN: Removed duplicated region for block: B:37:0x011e  */
    /* JADX WARN: Removed duplicated region for block: B:74:0x01ef  */
    /* JADX WARN: Removed duplicated region for block: B:82:0x0228  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public final com.vitrinevideo.engine.interpreter.RenderPlan parse(org.json.JSONObject r72) {
        /*
            Method dump skipped, instructions count: 1596
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vitrinevideo.engine.interpreter.EngineeringSpecParser.parse(org.json.JSONObject):com.vitrinevideo.engine.interpreter.RenderPlan");
    }

    private final TextOverlaySpec parseTextBlocks(JSONObject json, int width, int height, double scaleTo720, Set<CapabilityId> required) throws JSONException {
        double d;
        double dDoubleValue;
        JSONArray jSONArrayOptJSONArray = json.optJSONArray("text_blocks");
        if (jSONArrayOptJSONArray == null) {
            return null;
        }
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        JSONArray jSONArrayOptJSONArray2 = json.optJSONArray("graphic_blocks");
        if (jSONArrayOptJSONArray2 != null) {
            int length = jSONArrayOptJSONArray2.length();
            for (int i = 0; i < length; i++) {
                JSONObject jSONObject = jSONArrayOptJSONArray2.getJSONObject(i);
                linkedHashMap.put(jSONObject.getString(TtmlNode.ATTR_ID), jSONObject);
            }
        }
        Set<CapabilityId> set = required;
        set.add(CapabilityId.TEXT_STYLED_WINDOWS);
        set.add(CapabilityId.TEXT_ANIM_SLIDE_POP);
        LinkedHashMap linkedHashMap2 = new LinkedHashMap();
        ArrayList arrayList = new ArrayList();
        int length2 = jSONArrayOptJSONArray.length();
        for (int i2 = 0; i2 < length2; i2++) {
            JSONObject jSONObject2 = jSONArrayOptJSONArray.getJSONObject(i2);
            String string = jSONObject2.getString("champ");
            JSONObject jSONObject3 = (JSONObject) linkedHashMap.get(jSONObject2.optString("bloc", ""));
            JSONObject jSONObjectOptJSONObject = jSONObject3 != null ? jSONObject3.optJSONObject("nominal") : null;
            Double dValueOf = jSONObjectOptJSONObject != null ? Double.valueOf((jSONObjectOptJSONObject.getDouble("y_min") + jSONObjectOptJSONObject.getDouble("y_max")) * 0.5d * scaleTo720) : null;
            double dOptDouble = jSONObject3 != null ? jSONObject3.optDouble("text_px_720", 48.0d) : 48.0d;
            linkedHashMap2.put(string, CollectionsKt.listOf(string));
            ArrayList arrayList2 = arrayList;
            int i3 = jSONObject2.getInt("start_f");
            int i4 = jSONObject2.getInt("end_f");
            Intrinsics.checkNotNull(string);
            TextEntryAnim textEntryAnim = TextEntryAnim.SLIDE_POP;
            double d2 = width * 0.84d;
            double d3 = dOptDouble * 1.15d;
            if (dValueOf != null) {
                dDoubleValue = dValueOf.doubleValue();
                d = 0.5d;
            } else {
                d = 0.5d;
                dDoubleValue = height * 0.5d;
            }
            arrayList2.add(new TextWindowSpec(i3, i4, string, null, textEntryAnim, 0, null, false, dValueOf, null, null, null, null, null, null, null, null, null, null, false, false, 0, AudioStats.AUDIO_AMPLITUDE_NONE, null, null, null, new TextStyleSpec(dOptDouble, d2, d3, dDoubleValue, dValueOf != null ? dValueOf.doubleValue() : height * d, dOptDouble, false, 64, null), null, null, null, null, null, null, null, null, null, null, false, null, null, AudioStats.AUDIO_AMPLITUDE_NONE, null, null, -67109144, 2047, null));
        }
        double d4 = height;
        return new TextOverlaySpec("Montserrat", 800, "docs/assets/Montserrat.ttf", null, null, null, "#FFFFFF", null, null, new TextStyleSpec(48.0d, width * 0.84d, 55.0d, d4 * 0.45d, d4 * 0.5d, 48.0d, false, 64, null), null, null, new BandExportSpec(0, height), new TextReliefSpec("rgba(0,0,0,0.45)", AudioStats.AUDIO_AMPLITUDE_NONE, 3.0d, 10.0d, "rgba(0,0,0,0.6)", 2.0d), null, linkedHashMap2, MapsKt.emptyMap(), arrayList, 8, null, null, null, null, null, null, null, false, null, null, 536347064, null);
    }
}
