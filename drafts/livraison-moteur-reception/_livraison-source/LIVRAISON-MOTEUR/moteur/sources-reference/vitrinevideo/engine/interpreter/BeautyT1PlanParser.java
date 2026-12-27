package com.vitrinevideo.engine.interpreter;

import androidx.camera.video.AudioStats;
import androidx.core.app.NotificationCompat;
import androidx.media3.common.C;
import androidx.media3.exoplayer.analytics.AnalyticsListener;
import androidx.media3.extractor.text.ttml.TtmlNode;
import com.vitrinevideo.engine.capabilities.CapabilityId;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import kotlin.Metadata;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* compiled from: BeautyT1PlanParser.kt */
@Metadata(d1 = {"\u0000@\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010 \n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010#\n\u0002\u0018\u0002\n\u0000\bÆ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u000e\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\fJ\u001a\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000b\u001a\u00020\f2\n\b\u0002\u0010\u000f\u001a\u0004\u0018\u00010\fJ&\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\f2\u0006\u0010\u000f\u001a\u00020\f2\f\u0010\u0013\u001a\b\u0012\u0004\u0012\u00020\u00150\u0014H\u0002R\u000e\u0010\u0004\u001a\u00020\u0005X\u0086T¢\u0006\u0002\n\u0000R\u0014\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\u00050\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\b\u001a\b\u0012\u0004\u0012\u00020\u00050\u0007X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0016"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/BeautyT1PlanParser;", "", "<init>", "()V", "PACKAGE_ID", "", "requiredStages", "", "expectedCuts", "canParse", "", "json", "Lorg/json/JSONObject;", "parse", "Lcom/vitrinevideo/engine/interpreter/RenderPlan;", "contract", "buildTextOverlay", "Lcom/vitrinevideo/engine/interpreter/TextOverlaySpec;", "planJson", "required", "", "Lcom/vitrinevideo/engine/capabilities/CapabilityId;", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class BeautyT1PlanParser {
    public static final String PACKAGE_ID = "BEAUTE-T1";
    public static final BeautyT1PlanParser INSTANCE = new BeautyT1PlanParser();
    private static final List<String> requiredStages = CollectionsKt.listOf((Object[]) new String[]{"hook", "offer", "cut", "cut_close", "cut_alt", "detail", "detail_close", "result", "result_close", "booking", "action", "lockup"});
    private static final List<String> expectedCuts = CollectionsKt.listOf((Object[]) new String[]{"split_slide", "iris_vert", "cut_geste", "cut_geste", "match_outil", "cut_geste", "iris_vert", "match_profil", "ui_push", "cut_geste", "rail_vert"});

    /* compiled from: BeautyT1PlanParser.kt */
    @Metadata(k = 3, mv = {2, 0, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[TransitionType.values().length];
            try {
                iArr[TransitionType.RADIAL_IRIS.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                iArr[TransitionType.DIAGONAL_PUSH.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    private BeautyT1PlanParser() {
    }

    public final boolean canParse(JSONObject json) {
        Intrinsics.checkNotNullParameter(json, "json");
        return Intrinsics.areEqual(json.optString("schema"), "vv.coiffure.plan/1.0") && Intrinsics.areEqual(json.optString("template_id"), "T2") && Intrinsics.areEqual(json.optString("version"), "1.0.1") && json.has("shots") && json.has("cuts");
    }

    public static /* synthetic */ RenderPlan parse$default(BeautyT1PlanParser beautyT1PlanParser, JSONObject jSONObject, JSONObject jSONObject2, int i, Object obj) {
        if ((i & 2) != 0) {
            jSONObject2 = null;
        }
        return beautyT1PlanParser.parse(jSONObject, jSONObject2);
    }

    /* JADX WARN: Code restructure failed: missing block: B:115:0x0334, code lost:
    
        throw new java.lang.IllegalArgumentException("Failed requirement.".toString());
     */
    /* JADX WARN: Code restructure failed: missing block: B:117:0x033e, code lost:
    
        throw new java.lang.IllegalArgumentException("Failed requirement.".toString());
     */
    /* JADX WARN: Code restructure failed: missing block: B:119:0x0348, code lost:
    
        throw new java.lang.IllegalArgumentException("Failed requirement.".toString());
     */
    /* JADX WARN: Code restructure failed: missing block: B:121:0x0352, code lost:
    
        throw new java.lang.IllegalArgumentException("Failed requirement.".toString());
     */
    /* JADX WARN: Removed duplicated region for block: B:206:0x0646  */
    /* JADX WARN: Removed duplicated region for block: B:227:0x0695  */
    /* JADX WARN: Removed duplicated region for block: B:248:0x06ce  */
    /* JADX WARN: Removed duplicated region for block: B:251:0x06fd  */
    /* JADX WARN: Removed duplicated region for block: B:252:0x06ff  */
    /* JADX WARN: Removed duplicated region for block: B:254:0x0702  */
    /* JADX WARN: Removed duplicated region for block: B:255:0x0709  */
    /* JADX WARN: Removed duplicated region for block: B:258:0x071d  */
    /* JADX WARN: Removed duplicated region for block: B:262:0x0754  */
    /* JADX WARN: Removed duplicated region for block: B:265:0x0799  */
    /* JADX WARN: Removed duplicated region for block: B:268:0x07a5  */
    /* JADX WARN: Removed duplicated region for block: B:272:0x07b4  */
    /* JADX WARN: Removed duplicated region for block: B:273:0x07bd  */
    /* JADX WARN: Removed duplicated region for block: B:276:0x07c6  */
    /* JADX WARN: Removed duplicated region for block: B:277:0x07cf  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public final com.vitrinevideo.engine.interpreter.RenderPlan parse(org.json.JSONObject r92, org.json.JSONObject r93) {
        /*
            Method dump skipped, instructions count: 2413
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vitrinevideo.engine.interpreter.BeautyT1PlanParser.parse(org.json.JSONObject, org.json.JSONObject):com.vitrinevideo.engine.interpreter.RenderPlan");
    }

    private final TextOverlaySpec buildTextOverlay(JSONObject planJson, JSONObject contract, Set<CapabilityId> required) throws JSONException {
        JSONObject jSONObject = planJson.getJSONObject("design");
        JSONArray jSONArray = jSONObject.getJSONArray("safe");
        double d = jSONArray.getDouble(0);
        double d2 = jSONArray.getDouble(2);
        double d3 = d2 - d;
        double d4 = (d + d2) / 2.0d;
        JSONObject jSONObject2 = jSONObject.getJSONObject("palette");
        String string = jSONObject2.getString("mint");
        String str = "assets/fonts/DMSerifDisplay-Regular.ttf";
        Map mapMapOf = MapsKt.mapOf(TuplesKt.to("assets/fonts/DMSerifDisplay-Regular.ttf", "8cc3643535edf039aa5d95440a8542735e9197e4f4b8d9303e980fefbf5ab616"), TuplesKt.to("assets/fonts/PinyonScript-Regular.ttf", "4aab130a6ed27f8b8117738c84a5602edf9300cdcc0651a9a65bf96f451ac29a"), TuplesKt.to("assets/fonts/PlusJakartaSans-Variable.ttf", "89b3fb38aa0d275d7a731d0d817a4f1622b316b4d7fbdedcf02ee9099ff68bc8"));
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        JSONArray jSONArray2 = contract.getJSONObject("merchant_input").getJSONArray("fields");
        if (jSONArray2.length() != 5) {
            throw new IllegalArgumentException("Failed requirement.".toString());
        }
        IntRange intRangeUntil = RangesKt.until(0, jSONArray2.length());
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRangeUntil, 10));
        Iterator<Integer> it = intRangeUntil.iterator();
        while (it.hasNext()) {
            arrayList.add(jSONArray2.getJSONObject(((IntIterator) it).nextInt()).getString(TtmlNode.ATTR_ID));
        }
        if (!Intrinsics.areEqual(arrayList, CollectionsKt.listOf((Object[]) new String[]{"salon", NotificationCompat.CATEGORY_SERVICE, "ville", "contact", "prix"}))) {
            throw new IllegalArgumentException("Failed requirement.".toString());
        }
        int length = jSONArray2.length();
        int i = 0;
        while (i < length) {
            int i2 = length;
            JSONObject jSONObject3 = jSONArray2.getJSONObject(i);
            JSONArray jSONArray3 = jSONArray2;
            JSONArray jSONArray4 = jSONObject3.getJSONArray("render_targets");
            Map map = mapMapOf;
            int length2 = jSONArray4.length();
            String str2 = str;
            int i3 = 0;
            while (i3 < length2) {
                linkedHashMap.put(jSONArray4.getString(i3), CollectionsKt.listOf(jSONObject3.getString(TtmlNode.ATTR_ID)));
                i3++;
                length2 = length2;
                jSONArray4 = jSONArray4;
                jSONObject = jSONObject;
            }
            i++;
            length = i2;
            jSONArray2 = jSONArray3;
            mapMapOf = map;
            str = str2;
        }
        JSONObject jSONObject4 = jSONObject;
        Map map2 = mapMapOf;
        String str3 = str;
        linkedHashMap.putAll(MapsKt.linkedMapOf(TuplesKt.to("salon", CollectionsKt.listOf("salon")), TuplesKt.to(NotificationCompat.CATEGORY_SERVICE, CollectionsKt.listOf(NotificationCompat.CATEGORY_SERVICE)), TuplesKt.to("ville", CollectionsKt.listOf("ville")), TuplesKt.to("contact", CollectionsKt.listOf("contact")), TuplesKt.to("prix", CollectionsKt.listOf("prix")), TuplesKt.to("geste", CollectionsKt.listOf(NotificationCompat.CATEGORY_SERVICE)), TuplesKt.to("detail", CollectionsKt.listOf(NotificationCompat.CATEGORY_SERVICE)), TuplesKt.to("resultat", CollectionsKt.listOf(NotificationCompat.CATEGORY_SERVICE)), TuplesKt.to("booking_cta", CollectionsKt.listOf(NotificationCompat.CATEGORY_SERVICE)), TuplesKt.to("action_cta", CollectionsKt.listOf("salon")), TuplesKt.to("contact_or_service", CollectionsKt.listOf((Object[]) new String[]{"contact", NotificationCompat.CATEGORY_SERVICE})), TuplesKt.to("contact_or_city", CollectionsKt.listOf((Object[]) new String[]{"contact", "ville"})), TuplesKt.to("location_price", CollectionsKt.listOf((Object[]) new String[]{"ville", "prix"})), TuplesKt.to("signature_cta", CollectionsKt.emptyList())));
        JSONObject jSONObject5 = contract.getJSONObject("renderer").getJSONObject("binding_fields");
        for (String str4 : CollectionsKt.listOf((Object[]) new String[]{"salon", NotificationCompat.CATEGORY_SERVICE, "ville", "contact", "prix"})) {
            if (!Intrinsics.areEqual(jSONObject5.getString(str4), str4)) {
                throw new IllegalArgumentException("Failed requirement.".toString());
            }
        }
        ArrayList arrayList2 = new ArrayList();
        ArrayList arrayList3 = new ArrayList();
        JSONArray jSONArray5 = planJson.getJSONArray("shots");
        int i4 = jSONObject4.getJSONObject("motion").getInt("hook_ease");
        JSONObject jSONObject6 = jSONArray5.getJSONObject(0);
        int i5 = jSONObject6.getInt("in");
        int i6 = jSONObject6.getInt("out");
        int i7 = i5 + 1;
        buildTextOverlay$add$default(str3, "#fff5df", d3, arrayList2, map2, arrayList3, required, "salon", i5, i6, d4, 907.0d, 70.0d, "assets/fonts/PinyonScript-Regular.ttf", "#dbc393", d3 - 26.0d, 2, true, null, i7, i4 + 7, 14.0d, null, false, false, null, 63176704, null);
        double d5 = d3 - 20.0d;
        buildTextOverlay$add$default(str3, "#fff5df", d3, arrayList2, map2, arrayList3, required, NotificationCompat.CATEGORY_SERVICE, i5, i6, d4, 1032.0d, 40.0d, str3, "#fff5df", d5, 2, true, null, i5 + 10, i4 + 6, 14.0d, null, false, false, null, 63176704, null);
        Intrinsics.checkNotNull(string);
        buildTextOverlay$add$default(str3, "#fff5df", d3, arrayList2, map2, arrayList3, required, "ville", i5, i6, d4, 1122.0d, 23.0d, "assets/fonts/PlusJakartaSans-Variable.ttf", string, d3 - 35.0d, 2, true, null, i5 + 17, 17, 14.0d, null, false, false, null, 63176704, null);
        JSONObject jSONObject7 = jSONArray5.getJSONObject(1);
        int i8 = jSONObject7.getInt("in");
        int i9 = jSONObject7.getInt("out");
        double d6 = d + 27;
        double d7 = d3 - 54;
        buildTextOverlay$add$default(str3, "#fff5df", d3, arrayList2, map2, arrayList3, required, "offer_label", i8, i9, d6, 861.0d, 23.0d, "assets/fonts/PlusJakartaSans-Variable.ttf", "#dbc393", d7, 1, false, "LA PRESTATION", i8, 18, 50.0d, null, false, false, null, 63045632, null);
        buildTextOverlay$add$default(str3, "#fff5df", d3, arrayList2, map2, arrayList3, required, NotificationCompat.CATEGORY_SERVICE, i8, i9, d6, 922.0d, 49.0d, str3, "#fff5df", d7, 2, false, null, i8 + 4, 19, 50.0d, null, false, false, null, 63307776, null);
        buildTextOverlay$add$default(str3, "#fff5df", d3, arrayList2, map2, arrayList3, required, "prix", i8, i9, d6, 1015.0d, 66.0d, str3, "#dbc393", d7, 1, false, null, i8 + 11, 19, 50.0d, null, false, false, null, 63307776, null);
        buildTextOverlay$add$default(str3, "#fff5df", d3, arrayList2, map2, arrayList3, required, "ville", i8, i9, d6, 1059.0d, 23.0d, "assets/fonts/PlusJakartaSans-Variable.ttf", string, d7, 1, false, null, i8 + 19, 19, 50.0d, null, false, false, null, 63307776, null);
        int i10 = jSONArray5.getJSONObject(2).getInt("in");
        int i11 = jSONArray5.getJSONObject(5).getInt("in");
        int i12 = jSONArray5.getJSONObject(7).getInt("in");
        int i13 = jSONArray5.getJSONObject(9).getInt("in");
        int i14 = jSONArray5.getJSONObject(10).getInt("in");
        int i15 = jSONArray5.getJSONObject(11).getInt("in");
        double d8 = d3 - 18.0d;
        buildTextOverlay$add$default(str3, "#fff5df", d3, arrayList2, map2, arrayList3, required, NotificationCompat.CATEGORY_SERVICE, i10, i11, d, 984.0d, 56.0d, str3, "#fff5df", d8, 2, false, null, i10 + 3, 22, AudioStats.AUDIO_AMPLITUDE_NONE, null, false, false, null, 65404928, null);
        double d9 = d3 - 14.0d;
        int i16 = i10 + 15;
        buildTextOverlay$add$default(str3, "#fff5df", d3, arrayList2, map2, arrayList3, required, "geste", i10, i11, d, 1069.0d, 31.0d, "assets/fonts/PlusJakartaSans-Variable.ttf", string, d9, 2, false, null, i16, 23, AudioStats.AUDIO_AMPLITUDE_NONE, null, false, false, null, 65404928, null);
        buildTextOverlay$add$default(str3, "#fff5df", d3, arrayList2, map2, arrayList3, required, "prix", i10, i15, d, 1108.0d, 23.0d, "assets/fonts/PlusJakartaSans-Variable.ttf", "#dbc393", d8, 1, false, null, i16, 23, AudioStats.AUDIO_AMPLITUDE_NONE, null, false, false, null, 65404928, null);
        buildTextOverlay$add$default(str3, "#fff5df", d3, arrayList2, map2, arrayList3, required, "detail_heading", i11, i12, d, 984.0d, 56.0d, str3, "#fff5df", d8, 2, false, "Tout est dans le détail", i11 + 3, 22, AudioStats.AUDIO_AMPLITUDE_NONE, null, false, false, null, 65142784, null);
        buildTextOverlay$add$default(str3, "#fff5df", d3, arrayList2, map2, arrayList3, required, "detail", i11, i12, d, 1069.0d, 31.0d, "assets/fonts/PlusJakartaSans-Variable.ttf", string, d9, 2, false, null, i11 + 15, 23, AudioStats.AUDIO_AMPLITUDE_NONE, null, false, false, null, 65404928, null);
        buildTextOverlay$add$default(str3, "#fff5df", d3, arrayList2, map2, arrayList3, required, "result_heading", i12, i13, d, 984.0d, 56.0d, str3, "#fff5df", d8, 2, false, "Le résultat", i12 + 3, 22, AudioStats.AUDIO_AMPLITUDE_NONE, null, false, false, null, 65142784, null);
        buildTextOverlay$add$default(str3, "#fff5df", d3, arrayList2, map2, arrayList3, required, "resultat", i12, i13, d, 1069.0d, 31.0d, "assets/fonts/PlusJakartaSans-Variable.ttf", string, d9, 2, false, null, i12 + 15, 23, AudioStats.AUDIO_AMPLITUDE_NONE, null, false, false, null, 65404928, null);
        int i17 = jSONArray5.getJSONObject(9).getInt("out");
        int i18 = i13 + ((int) ((i17 - i13) * jSONObject4.getJSONObject("motion").getDouble("booking_select_at")));
        double d10 = d + 26;
        double d11 = d3 - 52;
        buildTextOverlay$add$default(str3, "#fff5df", d3, arrayList2, map2, arrayList3, required, "ville", i13, i17, d10, 908.0d, 23.0d, "assets/fonts/PlusJakartaSans-Variable.ttf", "#dbc393", d11, 2, false, null, i13, 12, 120.0d, null, false, false, null, 63307776, null);
        buildTextOverlay$add$default(str3, "#fff5df", d3, arrayList2, map2, arrayList3, required, "booking_cta", i13, i17, d10, 969.0d, 51.0d, str3, "#fff5df", d11, 2, false, null, i13 + 2, 22, 120.0d, null, false, false, null, 63307776, null);
        buildTextOverlay$add$default(str3, "#fff5df", d3, arrayList2, map2, arrayList3, required, "contact_or_service", i13, i17, d10, 1052.0d, 25.0d, "assets/fonts/PlusJakartaSans-Variable.ttf", string, d11, 2, false, null, i13 + 11, 22, 120.0d, null, false, true, null, 46530560, null);
        buildTextOverlay$add$default(str3, "#fff5df", d3, arrayList2, map2, arrayList3, required, "action_cta", i14, i15, d, 989.0d, 61.0d, str3, "#fff5df", d8, 2, false, null, i14 + 3, 22, AudioStats.AUDIO_AMPLITUDE_NONE, null, false, false, null, 65404928, null);
        buildTextOverlay$add$default(str3, "#fff5df", d3, arrayList2, map2, arrayList3, required, "contact_or_city", i14, i15, d, 1071.0d, 28.0d, "assets/fonts/PlusJakartaSans-Variable.ttf", string, d8, 3, false, null, i14 + 14, 19, AudioStats.AUDIO_AMPLITUDE_NONE, null, false, true, null, 48627712, null);
        JSONObject jSONObject8 = jSONObject4.getJSONObject("motion").getJSONObject("lockup_reponses");
        int i19 = jSONObject8.getInt("entree_images");
        JSONObject jSONObject9 = jSONObject8.getJSONObject("delais_images");
        buildTextOverlay$add$default(str3, "#fff5df", d3, arrayList2, map2, arrayList3, required, "salon", i15, 900, d4, 697.0d, 60.0d, "assets/fonts/PinyonScript-Regular.ttf", "#dbc393", d3 - 22.0d, 2, true, null, jSONObject9.getInt("nom") + i15, i19, AudioStats.AUDIO_AMPLITUDE_NONE, null, false, false, null, 65273856, null);
        buildTextOverlay$add$default(str3, "#fff5df", d3, arrayList2, map2, arrayList3, required, NotificationCompat.CATEGORY_SERVICE, i15, 900, d4, 810.0d, 36.0d, str3, "#fff5df", d5, 2, true, null, jSONObject9.getInt(NotificationCompat.CATEGORY_SERVICE) + i15, i19, AudioStats.AUDIO_AMPLITUDE_NONE, null, false, false, null, 65273856, null);
        buildTextOverlay$add$default(str3, "#fff5df", d3, arrayList2, map2, arrayList3, required, "location_price", i15, 900, d4, 883.0d, 24.0d, "assets/fonts/PlusJakartaSans-Variable.ttf", "#dbc393", d3 - 25.0d, 2, true, null, jSONObject9.getInt("lieu_prix") + i15, i19, AudioStats.AUDIO_AMPLITUDE_NONE, "  ·  ", false, false, null, 61079552, null);
        double d12 = d3 - 44.0d;
        buildTextOverlay$add$default(str3, "#fff5df", d3, arrayList2, map2, arrayList3, required, "signature_cta", i15, 900, d4, 975.0d, 39.0d, str3, "#fff5df", d12, 2, true, null, jSONObject9.getInt("action") + i15, i19, AudioStats.AUDIO_AMPLITUDE_NONE, null, false, false, null, 65273856, null);
        buildTextOverlay$add$default(str3, "#fff5df", d3, arrayList2, map2, arrayList3, required, "contact", i15, 900, d4, 1043.0d, 25.0d, "assets/fonts/PlusJakartaSans-Variable.ttf", string, d12, 3, true, null, jSONObject9.getInt("contact") + i15, i19, AudioStats.AUDIO_AMPLITUDE_NONE, null, true, false, null, 56885248, null);
        String string2 = jSONObject2.getString("light");
        Intrinsics.checkNotNullExpressionValue(string2, "getString(...)");
        List listListOf = CollectionsKt.listOf((Object[]) new TextDecorationSpec[]{new TextDecorationSpec("hook-rule", i7, i6, d + (d3 * 0.35d), 825.0d, 0.3d * d3, 1.5d, "#dbc393", null, null, AudioStats.AUDIO_AMPLITUDE_NONE, 1792, null), new TextDecorationSpec("booking-selection-rail", i13, i17, d6, 1003.0d, 80.0d, 3.0d, string2, "#dbc393", Integer.valueOf(i18), AudioStats.AUDIO_AMPLITUDE_NONE, 1024, null), new TextDecorationSpec("lockup-rule", i15, 900, d4 - 35.0d, 961.0d, 70.0d, 1.5d, "#dbc393", null, null, AudioStats.AUDIO_AMPLITUDE_NONE, 1792, null)});
        LinkedHashMap linkedHashMap2 = new LinkedHashMap();
        for (Object obj : arrayList2) {
            String fieldKey = ((TextWindowSpec) obj).getFieldKey();
            Object obj2 = linkedHashMap2.get(fieldKey);
            if (obj2 == null) {
                obj2 = (List) new ArrayList();
                linkedHashMap2.put(fieldKey, obj2);
            }
            ((List) obj2).add(obj);
        }
        LinkedHashMap linkedHashMap3 = new LinkedHashMap(MapsKt.mapCapacity(linkedHashMap2.size()));
        for (Map.Entry entry : linkedHashMap2.entrySet()) {
            Object key = entry.getKey();
            Iterator it2 = ((List) entry.getValue()).iterator();
            if (!it2.hasNext()) {
                throw new NoSuchElementException();
            }
            Integer maxLines = ((TextWindowSpec) it2.next()).getMaxLines();
            int iIntValue = maxLines != null ? maxLines.intValue() : 1;
            while (it2.hasNext()) {
                Integer maxLines2 = ((TextWindowSpec) it2.next()).getMaxLines();
                int iIntValue2 = maxLines2 != null ? maxLines2.intValue() : 1;
                if (iIntValue < iIntValue2) {
                    iIntValue = iIntValue2;
                }
            }
            linkedHashMap3.put(key, Integer.valueOf(iIntValue));
        }
        return new TextOverlaySpec(C.SANS_SERIF_NAME, 400, str3, (String) MapsKt.getValue(map2, str3), MapsKt.mapOf(TuplesKt.to("script", "assets/fonts/PinyonScript-Regular.ttf"), TuplesKt.to("sans", "assets/fonts/PlusJakartaSans-Variable.ttf")), MapsKt.mapOf(TuplesKt.to("script", MapsKt.getValue(map2, "assets/fonts/PinyonScript-Regular.ttf")), TuplesKt.to("sans", MapsKt.getValue(map2, "assets/fonts/PlusJakartaSans-Variable.ttf"))), "#fff5df", "centre", null, new TextStyleSpec(36.0d, d3, 42.0d, 810.0d, 810.0d, 36.0d, false, 64, null), null, null, new BandExportSpec(0, 1280), new TextReliefSpec("#cc041a1b", AudioStats.AUDIO_AMPLITUDE_NONE, 3.0d, 5.0d, "#ff1a211a", 2.0d), null, linkedHashMap, linkedHashMap3, arrayList2, 0, null, null, null, null, null, null, null, false, arrayList3, listListOf, 133693696, null);
    }

    static /* synthetic */ void buildTextOverlay$add$default(String str, String str2, double d, List list, Map map, List list2, Set set, String str3, int i, int i2, double d2, double d3, double d4, String str4, String str5, double d5, int i3, boolean z, String str6, int i4, int i5, double d6, String str7, boolean z2, boolean z3, String str8, int i6, Object obj) {
        String str9;
        String str10 = (i6 & 8192) != 0 ? str : str4;
        String str11 = (i6 & 16384) != 0 ? str2 : str5;
        double d7 = (32768 & i6) != 0 ? d - 20.0d : d5;
        int i7 = (65536 & i6) != 0 ? 2 : i3;
        boolean z4 = (131072 & i6) != 0 ? false : z;
        String str12 = (262144 & i6) != 0 ? null : str6;
        int i8 = (524288 & i6) != 0 ? i : i4;
        int i9 = (1048576 & i6) != 0 ? 1 : i5;
        double d8 = (2097152 & i6) != 0 ? 0.0d : d6;
        String str13 = (4194304 & i6) != 0 ? "\n" : str7;
        boolean z5 = (8388608 & i6) != 0 ? false : z2;
        boolean z6 = (16777216 & i6) != 0 ? false : z3;
        if ((i6 & 33554432) != 0) {
            str9 = "beauty_" + str3 + "_" + i;
        } else {
            str9 = str8;
        }
        buildTextOverlay$add(str, str2, d, list, map, list2, set, str3, i, i2, d2, d3, d4, str10, str11, d7, i7, z4, str12, i8, i9, d8, str13, z5, z6, str9);
    }

    private static final void buildTextOverlay$add(String str, String str2, double d, List<TextWindowSpec> list, Map<String, String> map, List<TextMotionGroupSpec> list2, Set<CapabilityId> set, String str3, int i, int i2, double d2, double d3, double d4, String str4, String str5, double d5, int i3, boolean z, String str6, int i4, int i5, double d6, String str7, boolean z2, boolean z3, String str8) {
        if (i < 0 || i >= i2 || i2 > 900 || i5 < 1 || i4 < i) {
            throw new IllegalArgumentException("Failed requirement.".toString());
        }
        int iCoerceAtMost = RangesKt.coerceAtMost(i4 + i5, i2);
        list.add(new TextWindowSpec(i, i2, str3, str6 != null ? CollectionsKt.listOf(str6) : null, TextEntryAnim.COUPE, 0, Integer.valueOf(i5), false, Double.valueOf(d3), z ? Double.valueOf(d2) : null, Integer.valueOf(i3), Double.valueOf(i3 * d4 * 1.3d), str4, null, z ? null : Double.valueOf(d2), null, (String) MapsKt.getValue(map, str4), str5, null, z2, z3, 0, AudioStats.AUDIO_AMPLITUDE_NONE, null, null, str8, new TextStyleSpec(d4, d5, d4 * 1.16d, d3, d3, d4, false, 64, null), null, null, null, null, null, null, null, null, null, null, false, null, null, AudioStats.AUDIO_AMPLITUDE_NONE, null, str7, -102457184, AnalyticsListener.EVENT_DRM_KEYS_LOADED, null));
        list2.add(new TextMotionGroupSpec(str8, "horizontal_mask_reveal", i4, iCoerceAtMost, i2, null, null, d6, AudioStats.AUDIO_AMPLITUDE_NONE, AudioStats.AUDIO_AMPLITUDE_NONE, AudioStats.AUDIO_AMPLITUDE_NONE, 1888, null));
        set.add(CapabilityId.TEXT_MOTION_GROUP_REVEAL);
    }
}
