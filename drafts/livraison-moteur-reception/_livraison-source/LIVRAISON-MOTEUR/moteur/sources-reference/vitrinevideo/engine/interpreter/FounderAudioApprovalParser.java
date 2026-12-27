package com.vitrinevideo.engine.interpreter;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* compiled from: FounderAudioApprovalParser.kt */
@Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010 \n\u0000\bÆ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u000e\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0007J\u0014\u0010\b\u001a\b\u0012\u0004\u0012\u00020\u00050\t2\u0006\u0010\u0006\u001a\u00020\u0007¨\u0006\n"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/FounderAudioApprovalParser;", "", "<init>", "()V", "parse", "Lcom/vitrinevideo/engine/interpreter/FounderAudioApproval;", "rawJson", "", "parseAll", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class FounderAudioApprovalParser {
    public static final FounderAudioApprovalParser INSTANCE = new FounderAudioApprovalParser();

    private FounderAudioApprovalParser() {
    }

    public final FounderAudioApproval parse(String rawJson) {
        Intrinsics.checkNotNullParameter(rawJson, "rawJson");
        FounderAudioApproval founderAudioApproval = (FounderAudioApproval) CollectionsKt.firstOrNull((List) parseAll(rawJson));
        if (founderAudioApproval != null) {
            return founderAudioApproval;
        }
        throw new IllegalStateException("Aucune approbation fondateur exploitable".toString());
    }

    public final List<FounderAudioApproval> parseAll(String rawJson) throws JSONException {
        JSONArray jSONArrayOptJSONArray;
        JSONArray jSONArray;
        int i;
        Intrinsics.checkNotNullParameter(rawJson, "rawJson");
        JSONObject jSONObject = new JSONObject(rawJson);
        ArrayList arrayList = new ArrayList();
        JSONArray jSONArrayOptJSONArray2 = jSONObject.optJSONArray("records");
        if (jSONArrayOptJSONArray2 == null) {
            return CollectionsKt.emptyList();
        }
        int length = jSONArrayOptJSONArray2.length();
        int i2 = 0;
        int i3 = 0;
        while (i3 < length) {
            JSONObject jSONObject2 = jSONArrayOptJSONArray2.getJSONObject(i3);
            JSONArray jSONArrayOptJSONArray3 = jSONObject2.optJSONArray("approved_track_numbers");
            if (jSONArrayOptJSONArray3 == null || (jSONArrayOptJSONArray = jSONObject2.optJSONArray("approved_files")) == null) {
                jSONArray = jSONArrayOptJSONArray2;
                i = length;
            } else {
                ArrayList arrayList2 = arrayList;
                String strOptString = jSONObject.optString("approval_id", "");
                Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
                String strOptString2 = jSONObject.optString("decision_date", "");
                Intrinsics.checkNotNullExpressionValue(strOptString2, "optString(...)");
                String strOptString3 = jSONObject2.optString("profile_id", "");
                Intrinsics.checkNotNullExpressionValue(strOptString3, "optString(...)");
                String strOptString4 = jSONObject2.optString("template_id", "");
                Intrinsics.checkNotNullExpressionValue(strOptString4, "optString(...)");
                jSONArray = jSONArrayOptJSONArray2;
                IntRange intRangeUntil = RangesKt.until(i2, jSONArrayOptJSONArray3.length());
                i = length;
                ArrayList arrayList3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRangeUntil, 10));
                Iterator<Integer> it = intRangeUntil.iterator();
                while (it.hasNext()) {
                    arrayList3.add(Integer.valueOf(jSONArrayOptJSONArray3.getInt(((IntIterator) it).nextInt())));
                }
                Set set = CollectionsKt.toSet(arrayList3);
                i2 = 0;
                IntRange intRangeUntil2 = RangesKt.until(0, jSONArrayOptJSONArray.length());
                ArrayList arrayList4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRangeUntil2, 10));
                Iterator<Integer> it2 = intRangeUntil2.iterator();
                while (it2.hasNext()) {
                    arrayList4.add(jSONArrayOptJSONArray.getString(((IntIterator) it2).nextInt()));
                }
                Set set2 = CollectionsKt.toSet(arrayList4);
                String strOptString5 = jSONObject2.optString("technical_mix_state_in_source", "");
                Intrinsics.checkNotNullExpressionValue(strOptString5, "optString(...)");
                String strOptString6 = jSONObject.optString("declaration", "");
                Intrinsics.checkNotNullExpressionValue(strOptString6, "optString(...)");
                arrayList2.add(new FounderAudioApproval(strOptString, strOptString2, strOptString3, strOptString4, set, set2, strOptString5, strOptString6));
            }
            i3++;
            jSONArrayOptJSONArray2 = jSONArray;
            length = i;
        }
        return arrayList;
    }
}
