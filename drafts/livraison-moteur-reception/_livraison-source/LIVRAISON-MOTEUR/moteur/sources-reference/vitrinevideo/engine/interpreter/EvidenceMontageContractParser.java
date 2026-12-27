package com.vitrinevideo.engine.interpreter;

import androidx.camera.video.AudioStats;
import androidx.media3.extractor.text.ttml.TtmlNode;
import com.vitrinevideo.engine.capabilities.CapabilityId;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* compiled from: EvidenceMontageContractParser.kt */
@Metadata(d1 = {"\u0000L\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\"\n\u0002\u0010\u000e\n\u0002\b\u0006\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u0006\n\u0000\bÆ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u000e\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000fJ\u001a\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u000e\u001a\u00020\u000f2\n\b\u0002\u0010\u0012\u001a\u0004\u0018\u00010\u0006J\u001e\u0010\u0013\u001a\b\u0012\u0004\u0012\u00020\u00150\u00142\u0006\u0010\u0016\u001a\u00020\u00172\u0006\u0010\u0018\u001a\u00020\u0019H\u0002J\u001c\u0010\u001a\u001a\u000e\u0012\u0004\u0012\u00020\u001c\u0012\u0004\u0012\u00020\u001c0\u001b2\u0006\u0010\u0016\u001a\u00020\u0017H\u0002R\u0014\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\b\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\n\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001d"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/EvidenceMontageContractParser;", "", "<init>", "()V", "zoomOperations", "", "", "veilOperations", "glowOperations", "freezeOperations", "blurOperations", "finalOperations", "canParse", "", "json", "Lorg/json/JSONObject;", "parse", "Lcom/vitrinevideo/engine/interpreter/RenderPlan;", "renderScript", "absoluteKeyframes", "", "Lcom/vitrinevideo/engine/interpreter/EffectKeyframe;", "arr", "Lorg/json/JSONArray;", "startFrame", "", "pairFrom", "Lkotlin/Pair;", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class EvidenceMontageContractParser {
    public static final EvidenceMontageContractParser INSTANCE = new EvidenceMontageContractParser();
    private static final Set<String> zoomOperations = SetsKt.setOf((Object[]) new String[]{"revelation_par_geste", "coupe_recadrage", "retour_plan_entier", "coupe_detail", "tenue_finale"});
    private static final Set<String> veilOperations = SetsKt.setOf((Object[]) new String[]{"voile_chaud", "passage_assombri"});
    private static final Set<String> glowOperations = SetsKt.setOf("reflet_local_mobile");
    private static final Set<String> freezeOperations = SetsKt.setOf("fondu_aligne_deux_echelles");
    private static final Set<String> blurOperations = SetsKt.setOf("surimpression_floue");
    private static final Set<String> finalOperations = SetsKt.setOf("fondu_noir");

    private EvidenceMontageContractParser() {
    }

    public final boolean canParse(JSONObject json) {
        Intrinsics.checkNotNullParameter(json, "json");
        return json.has("format_propose") && json.has("scenes") && json.has("effets") && json.has("cadrage");
    }

    public static /* synthetic */ RenderPlan parse$default(EvidenceMontageContractParser evidenceMontageContractParser, JSONObject jSONObject, String str, int i, Object obj) {
        if ((i & 2) != 0) {
            str = null;
        }
        return evidenceMontageContractParser.parse(jSONObject, str);
    }

    public final RenderPlan parse(JSONObject json, String renderScript) {
        String str;
        String str2;
        int i;
        String str3;
        int i2;
        String str4;
        ArrayList arrayList;
        List<VisualEffectSpec> listEmptyList;
        int i3;
        int i4;
        TextOverlaySpec textOverlay;
        JSONArray jSONArray;
        Pair pair;
        EvidenceMontageContractParser evidenceMontageContractParser;
        List<EffectKeyframe> listEmptyList2;
        List<EffectKeyframe> listEmptyList3;
        String str5;
        String str6;
        Pair pair2;
        int i5;
        Pair pair3;
        Pair pair4;
        ArrayList arrayList2;
        EffectKind effectKind;
        Intrinsics.checkNotNullParameter(json, "json");
        Set setMutableSetOf = SetsKt.mutableSetOf(CapabilityId.VIDEO_SCENE_TRIM, CapabilityId.VIDEO_CROP_ZOOM, CapabilityId.VIDEO_MOTION_CURVE, CapabilityId.VIDEO_VIEWPORT_TRAJECTORY, CapabilityId.COLOR_SOURCE_NATIVE, CapabilityId.TEXT_STYLED_WINDOWS, CapabilityId.EXPORT_MP4_H264_AAC);
        ArrayList arrayList3 = new ArrayList();
        JSONObject jSONObject = json.getJSONObject("format_propose");
        int i6 = jSONObject.getInt("fps");
        int i7 = jSONObject.getInt("frames");
        int i8 = jSONObject.getInt("width");
        int i9 = jSONObject.getInt("height");
        JSONObject jSONObject2 = json.getJSONObject("cadrage");
        double dOptDouble = jSONObject2.optDouble("zoom_max", 1.0d);
        JSONArray jSONArray2 = jSONObject2.getJSONArray("trajectoires");
        JSONArray jSONArray3 = json.getJSONArray("scenes");
        ArrayList arrayList4 = new ArrayList();
        int length = jSONArray3.length();
        int i10 = 0;
        while (true) {
            str = "";
            str2 = "getString(...)";
            i = i7;
            str3 = "optString(...)";
            i2 = i6;
            str4 = TtmlNode.ATTR_ID;
            if (i10 >= length) {
                break;
            }
            int i11 = length;
            JSONObject jSONObject3 = jSONArray3.getJSONObject(i10);
            JSONArray jSONArray4 = jSONArray3;
            JSONArray jSONArray5 = jSONObject3.getJSONArray("images_sortie");
            int i12 = i8;
            JSONArray jSONArray6 = jSONObject3.getJSONArray("images_source");
            int i13 = i9;
            int i14 = jSONArray5.getInt(0);
            int i15 = jSONArray5.getInt(1);
            JSONArray jSONArray7 = jSONArray2.getJSONArray(i10);
            JSONArray jSONArray8 = jSONArray2;
            IntRange intRangeUntil = RangesKt.until(0, jSONArray7.length());
            ArrayList arrayList5 = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRangeUntil, 10));
            Iterator<Integer> it = intRangeUntil.iterator();
            while (it.hasNext()) {
                JSONArray jSONArray9 = jSONArray7.getJSONArray(((IntIterator) it).nextInt());
                arrayList5.add(new ViewportKeyframe(jSONArray9.getDouble(0), jSONArray9.getDouble(1), AudioStats.AUDIO_AMPLITUDE_NONE, 4, null));
                it = it;
                jSONArray7 = jSONArray7;
            }
            ArrayList arrayList6 = arrayList5;
            ArrayList arrayList7 = arrayList4;
            String string = jSONObject3.getString(TtmlNode.ATTR_ID);
            Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
            String strOptString = jSONObject3.optString("fonction", "");
            Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
            ArrayList arrayList8 = arrayList4;
            String str7 = jSONObject3.getString(TtmlNode.ATTR_ID) + "_P1";
            String string2 = jSONObject3.getString(TtmlNode.ATTR_ID);
            Intrinsics.checkNotNullExpressionValue(string2, "getString(...)");
            int i16 = jSONArray6.getInt(0);
            int i17 = jSONArray6.getInt(1);
            ViewportKeyframe viewportKeyframe = (ViewportKeyframe) CollectionsKt.firstOrNull((List) arrayList6);
            arrayList7.add(new SceneSpec(string, i14, i15, strOptString, null, CollectionsKt.listOf(new CutSegmentSpec(str7, string2, i16, i17, i14, i15, 0, AudioStats.AUDIO_AMPLITUDE_NONE, new ViewportSpec(viewportKeyframe != null ? viewportKeyframe.getCx() : 0.5d, 0.5d, 1.0d), null, null, arrayList6, dOptDouble, 1728, null)), null, 80, null));
            i10++;
            i7 = i;
            length = i11;
            jSONArray3 = jSONArray4;
            i6 = i2;
            i8 = i12;
            i9 = i13;
            jSONArray2 = jSONArray8;
            arrayList4 = arrayList8;
        }
        ArrayList arrayList9 = arrayList4;
        int i18 = i8;
        int i19 = i9;
        ArrayList arrayList10 = new ArrayList();
        ArrayList arrayList11 = new ArrayList();
        JSONArray jSONArray10 = json.getJSONArray("effets");
        int length2 = jSONArray10.length();
        int i20 = 0;
        while (i20 < length2) {
            JSONObject jSONObject4 = jSONArray10.getJSONObject(i20);
            String string3 = jSONObject4.getString(str4);
            String string4 = jSONObject4.getString("operation");
            JSONArray jSONArray11 = jSONObject4.getJSONArray("images_t2");
            int i21 = jSONArray11.getInt(0);
            int i22 = jSONArray11.getInt(1);
            if (jSONObject4.has("zoom")) {
                JSONArray jSONArray12 = jSONObject4.getJSONArray("zoom");
                jSONArray = jSONArray10;
                pair = TuplesKt.to(Double.valueOf(jSONArray12.getDouble(0)), Double.valueOf(jSONArray12.getDouble(1)));
            } else {
                jSONArray = jSONArray10;
                pair = null;
            }
            int i23 = length2;
            if (jSONObject4.has("opacite")) {
                JSONArray jSONArray13 = jSONObject4.getJSONArray("opacite");
                Intrinsics.checkNotNullExpressionValue(jSONArray13, "getJSONArray(...)");
                evidenceMontageContractParser = this;
                listEmptyList2 = evidenceMontageContractParser.absoluteKeyframes(jSONArray13, i21);
            } else {
                evidenceMontageContractParser = this;
                listEmptyList2 = CollectionsKt.emptyList();
            }
            String str8 = str4;
            if (jSONObject4.has("alpha_entrant")) {
                JSONArray jSONArray14 = jSONObject4.getJSONArray("alpha_entrant");
                Intrinsics.checkNotNullExpressionValue(jSONArray14, "getJSONArray(...)");
                listEmptyList3 = evidenceMontageContractParser.absoluteKeyframes(jSONArray14, i21);
            } else {
                listEmptyList3 = CollectionsKt.emptyList();
            }
            String str9 = str;
            if (jSONObject4.has("centre_xy")) {
                JSONArray jSONArray15 = jSONObject4.getJSONArray("centre_xy");
                str5 = str2;
                str6 = str3;
                JSONArray jSONArray16 = jSONArray15.getJSONArray(0);
                Intrinsics.checkNotNullExpressionValue(jSONArray16, "getJSONArray(...)");
                Pair<Double, Double> pairPairFrom = evidenceMontageContractParser.pairFrom(jSONArray16);
                JSONArray jSONArray17 = jSONArray15.getJSONArray(1);
                Intrinsics.checkNotNullExpressionValue(jSONArray17, "getJSONArray(...)");
                pair2 = TuplesKt.to(pairPairFrom, evidenceMontageContractParser.pairFrom(jSONArray17));
            } else {
                str5 = str2;
                str6 = str3;
                pair2 = null;
            }
            if (jSONObject4.has("rayon_xy")) {
                JSONArray jSONArray18 = jSONObject4.getJSONArray("rayon_xy");
                i5 = 1;
                pair3 = TuplesKt.to(Double.valueOf(jSONArray18.getDouble(0)), Double.valueOf(jSONArray18.getDouble(1)));
            } else {
                i5 = 1;
                pair3 = null;
            }
            if (jSONObject4.has("zoom_sortant")) {
                JSONArray jSONArray19 = jSONObject4.getJSONArray("zoom_sortant");
                pair4 = TuplesKt.to(Double.valueOf(jSONArray19.getDouble(0)), Double.valueOf(jSONArray19.getDouble(1)));
            } else {
                int i24 = i5;
                if (jSONObject4.has("zoom_copie")) {
                    JSONArray jSONArray20 = jSONObject4.getJSONArray("zoom_copie");
                    pair4 = TuplesKt.to(Double.valueOf(jSONArray20.getDouble(0)), Double.valueOf(jSONArray20.getDouble(i24)));
                } else {
                    pair4 = null;
                }
            }
            if (zoomOperations.contains(string4)) {
                effectKind = EffectKind.ZOOM;
            } else if (veilOperations.contains(string4)) {
                effectKind = EffectKind.VEIL;
            } else if (glowOperations.contains(string4)) {
                effectKind = EffectKind.GLOW;
            } else if (freezeOperations.contains(string4)) {
                effectKind = EffectKind.FREEZE_CROSSFADE;
            } else if (blurOperations.contains(string4)) {
                effectKind = EffectKind.BLURRED_OVERLAY;
            } else if (finalOperations.contains(string4)) {
                effectKind = EffectKind.FINAL_FADE;
            } else {
                arrayList2 = arrayList11;
                arrayList3.add("effect." + string4);
                i20++;
                arrayList11 = arrayList2;
                jSONArray10 = jSONArray;
                length2 = i23;
                str4 = str8;
                str = str9;
                str3 = str6;
                str2 = str5;
            }
            Set set = setMutableSetOf;
            set.add(effectKind.getCapability());
            if (effectKind == EffectKind.FREEZE_CROSSFADE) {
                set.add(CapabilityId.TRANSITION_CROSSFADE);
                TransitionType transitionType = TransitionType.CROSSFADE;
                Intrinsics.checkNotNull(string3);
                arrayList11.add(new TransitionSpec(i21, i22 - i21, transitionType, string3, null, false, AudioStats.AUDIO_AMPLITUDE_NONE, null, null, null, null, null, 0, null, null, null, null, null, 262128, null));
            }
            ArrayList arrayList12 = arrayList10;
            Intrinsics.checkNotNull(string3);
            Intrinsics.checkNotNull(string4);
            String strOptString2 = jSONObject4.optString("couleur_sRGB");
            Intrinsics.checkNotNull(strOptString2);
            arrayList2 = arrayList11;
            arrayList12.add(new VisualEffectSpec(string3, string4, effectKind, i21, i22, pair, !StringsKt.isBlank(strOptString2) ? strOptString2 : null, listEmptyList2, listEmptyList3, pair2 != null ? (Pair) pair2.getFirst() : null, pair2 != null ? (Pair) pair2.getSecond() : null, pair3, pair4, jSONObject4.optDouble("sigma_max_px", AudioStats.AUDIO_AMPLITUDE_NONE), AudioStats.AUDIO_AMPLITUDE_NONE, AudioStats.AUDIO_AMPLITUDE_NONE, AudioStats.AUDIO_AMPLITUDE_NONE, 0, effectKind == EffectKind.FINAL_FADE ? EffectStage.FINAL : EffectStage.COMPOSITE, 245760, null));
            i20++;
            arrayList11 = arrayList2;
            jSONArray10 = jSONArray;
            length2 = i23;
            str4 = str8;
            str = str9;
            str3 = str6;
            str2 = str5;
        }
        ArrayList arrayList13 = arrayList11;
        String str10 = str2;
        String str11 = str;
        String str12 = str3;
        String str13 = renderScript;
        if (str13 == null || StringsKt.isBlank(str13)) {
            arrayList = arrayList9;
            listEmptyList = CollectionsKt.emptyList();
        } else {
            arrayList = arrayList9;
            listEmptyList = RenderScriptTextLayoutParser.INSTANCE.parseEffects(renderScript, arrayList);
        }
        ArrayList arrayList14 = arrayList10;
        ArrayList arrayList15 = new ArrayList();
        for (Object obj : listEmptyList) {
            if (((VisualEffectSpec) obj).getKind() == EffectKind.SCRIM) {
                arrayList15.add(obj);
            }
        }
        CollectionsKt.addAll(arrayList14, arrayList15);
        if (str13 == null || StringsKt.isBlank(str13)) {
            i3 = i18;
            i4 = i19;
            textOverlay = null;
        } else {
            i3 = i18;
            i4 = i19;
            textOverlay = RenderScriptTextLayoutParser.INSTANCE.parseTextOverlay(renderScript, arrayList, i3, i4);
        }
        String string5 = json.getString("template_id");
        Intrinsics.checkNotNullExpressionValue(string5, str10);
        String strOptString3 = json.optString("version", "1.0.0");
        Intrinsics.checkNotNullExpressionValue(strOptString3, str12);
        String strOptString4 = json.optString("statut", str11);
        Intrinsics.checkNotNullExpressionValue(strOptString4, str12);
        String strOptString5 = json.optString("audio_profile", str11);
        Intrinsics.checkNotNullExpressionValue(strOptString5, str12);
        return new RenderPlan(string5, strOptString3, strOptString4, i2, i3, i4, i, arrayList, arrayList13, textOverlay, "source_native", null, strOptString5, setMutableSetOf, arrayList3, null, null, arrayList10, false, null, 886784, null);
    }

    private final List<EffectKeyframe> absoluteKeyframes(JSONArray arr, int startFrame) throws JSONException {
        IntRange intRangeUntil = RangesKt.until(0, arr.length());
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRangeUntil, 10));
        Iterator<Integer> it = intRangeUntil.iterator();
        while (it.hasNext()) {
            JSONArray jSONArray = arr.getJSONArray(((IntIterator) it).nextInt());
            arrayList.add(new EffectKeyframe(jSONArray.getInt(0) + startFrame, jSONArray.getDouble(1)));
        }
        return arrayList;
    }

    private final Pair<Double, Double> pairFrom(JSONArray arr) {
        return TuplesKt.to(Double.valueOf(arr.getDouble(0)), Double.valueOf(arr.getDouble(1)));
    }
}
