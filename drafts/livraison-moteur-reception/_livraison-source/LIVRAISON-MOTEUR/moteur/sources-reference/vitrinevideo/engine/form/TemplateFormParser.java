package com.vitrinevideo.engine.form;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* compiled from: TemplateFormContract.kt */
@Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\bÆ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u000e\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0007J\u000e\u0010\b\u001a\u00020\t2\u0006\u0010\u0006\u001a\u00020\u0007¨\u0006\n"}, d2 = {"Lcom/vitrinevideo/engine/form/TemplateFormParser;", "", "<init>", "()V", "parseQuestions", "Lcom/vitrinevideo/engine/form/TemplateFormSpec;", "rawJson", "", "parseRenderJobSchema", "Lcom/vitrinevideo/engine/form/RenderJobSchemaConstraints;", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class TemplateFormParser {
    public static final TemplateFormParser INSTANCE = new TemplateFormParser();

    private TemplateFormParser() {
    }

    public final TemplateFormSpec parseQuestions(String rawJson) throws JSONException {
        JSONArray jSONArray;
        String str;
        ArrayList arrayList;
        String str2;
        Intrinsics.checkNotNullParameter(rawJson, "rawJson");
        String str3 = "cle";
        String str4 = "question";
        String str5 = "champs";
        String str6 = "";
        if (StringsKt.startsWith$default(StringsKt.trimStart((CharSequence) rawJson).toString(), "[", false, 2, (Object) null)) {
            JSONArray jSONArray2 = new JSONArray(rawJson);
            ArrayList arrayList2 = new ArrayList();
            int length = jSONArray2.length();
            int i = 0;
            while (i < length) {
                int i2 = length;
                JSONObject jSONObject = jSONArray2.getJSONObject(i);
                String strOptString = jSONObject.optString(str4, "");
                JSONArray jSONArrayOptJSONArray = jSONObject.optJSONArray(str5);
                if (jSONArrayOptJSONArray == null) {
                    arrayList = arrayList2;
                    jSONArray = jSONArray2;
                    str2 = str3;
                    str = str4;
                } else {
                    jSONArray = jSONArray2;
                    int length2 = jSONArrayOptJSONArray.length();
                    str = str4;
                    int i3 = 0;
                    while (i3 < length2) {
                        int i4 = length2;
                        JSONObject jSONObject2 = jSONArrayOptJSONArray.getJSONObject(i3);
                        JSONArray jSONArray3 = jSONArrayOptJSONArray;
                        String strOptString2 = jSONObject2.optString(str3, "");
                        Intrinsics.checkNotNullExpressionValue(strOptString2, "optString(...)");
                        String string = StringsKt.trim((CharSequence) strOptString2).toString();
                        if (string.length() == 0) {
                            throw new TemplateFormValidationException("FORM_INVALID_KEY", "Clé vide à l'index " + i + "/" + i3 + " de form/questions.json");
                        }
                        String str7 = str3;
                        ArrayList arrayList3 = arrayList2;
                        String strOptString3 = strOptString;
                        String str8 = str5;
                        if (StringsKt.isBlank(strOptString3)) {
                            strOptString3 = jSONObject2.optString("libelle", string);
                        }
                        ArrayList arrayList4 = arrayList2;
                        String str9 = strOptString3;
                        Intrinsics.checkNotNullExpressionValue(str9, "ifBlank(...)");
                        String strOptString4 = jSONObject2.optString("exemple", "");
                        Intrinsics.checkNotNullExpressionValue(strOptString4, "optString(...)");
                        boolean zOptBoolean = jSONObject2.optBoolean("obligatoire", true);
                        String strOptString5 = jSONObject2.optString("type", "texte");
                        Intrinsics.checkNotNullExpressionValue(strOptString5, "optString(...)");
                        arrayList3.add(new TemplateFormQuestion(string, str9, strOptString4, zOptBoolean, strOptString5));
                        i3++;
                        length2 = i4;
                        jSONArrayOptJSONArray = jSONArray3;
                        str3 = str7;
                        str5 = str8;
                        arrayList2 = arrayList4;
                    }
                    arrayList = arrayList2;
                    str2 = str3;
                }
                i++;
                length = i2;
                jSONArray2 = jSONArray;
                str4 = str;
                str3 = str2;
                str5 = str5;
                arrayList2 = arrayList;
            }
            ArrayList arrayList5 = arrayList2;
            if (arrayList5.isEmpty()) {
                throw new TemplateFormValidationException("FORM_EMPTY_QUESTIONS", "Aucune question définie dans form/questions.json");
            }
            return new TemplateFormSpec("Formulaire gabarit", arrayList5);
        }
        String str10 = "cle";
        JSONObject jSONObject3 = new JSONObject(rawJson);
        String strOptString6 = jSONObject3.optString("titre", "");
        String str11 = StringsKt.isBlank(strOptString6) ? "Formulaire gabarit" : strOptString6;
        if (!jSONObject3.has("champs") && !jSONObject3.has("questions")) {
            ArrayList arrayList6 = new ArrayList();
            Iterator<String> itKeys = jSONObject3.keys();
            while (itKeys.hasNext()) {
                String next = itKeys.next();
                Object objOpt = jSONObject3.opt(next);
                if (objOpt instanceof String) {
                    Intrinsics.checkNotNull(next);
                    arrayList6.add(new TemplateFormQuestion(next, (String) objOpt, "", true, "texte"));
                }
            }
            if (arrayList6.isEmpty()) {
                throw new TemplateFormValidationException("FORM_MISSING_QUESTIONS", "Aucune question valide dans form/questions.json");
            }
            Intrinsics.checkNotNull(str11);
            return new TemplateFormSpec(str11, arrayList6);
        }
        JSONArray jSONArrayOptJSONArray2 = jSONObject3.optJSONArray("champs");
        if (jSONArrayOptJSONArray2 == null && (jSONArrayOptJSONArray2 = jSONObject3.optJSONArray("questions")) == null) {
            throw new TemplateFormValidationException("FORM_MISSING_QUESTIONS", "Tableau 'champs'/'questions' absent de form/questions.json");
        }
        if (jSONArrayOptJSONArray2.length() == 0) {
            throw new TemplateFormValidationException("FORM_EMPTY_QUESTIONS", "Aucune question définie dans form/questions.json");
        }
        IntRange intRangeUntil = RangesKt.until(0, jSONArrayOptJSONArray2.length());
        ArrayList arrayList7 = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRangeUntil, 10));
        Iterator<Integer> it = intRangeUntil.iterator();
        while (it.hasNext()) {
            int iNextInt = ((IntIterator) it).nextInt();
            JSONObject jSONObject4 = jSONArrayOptJSONArray2.getJSONObject(iNextInt);
            JSONArray jSONArray4 = jSONArrayOptJSONArray2;
            String str12 = str10;
            String strOptString7 = jSONObject4.optString(str12, str6);
            Intrinsics.checkNotNullExpressionValue(strOptString7, "optString(...)");
            String string2 = StringsKt.trim((CharSequence) strOptString7).toString();
            if (string2.length() == 0) {
                throw new TemplateFormValidationException("FORM_INVALID_KEY", "Clé vide à l'index " + iNextInt + " de form/questions.json");
            }
            Iterator<Integer> it2 = it;
            str10 = str12;
            String strOptString8 = jSONObject4.optString("question", string2);
            Intrinsics.checkNotNullExpressionValue(strOptString8, "optString(...)");
            String strOptString9 = jSONObject4.optString("exemple", str6);
            Intrinsics.checkNotNullExpressionValue(strOptString9, "optString(...)");
            boolean zOptBoolean2 = jSONObject4.optBoolean("obligatoire", true);
            String strOptString10 = jSONObject4.optString("type", "texte");
            Intrinsics.checkNotNullExpressionValue(strOptString10, "optString(...)");
            arrayList7.add(new TemplateFormQuestion(string2, strOptString8, strOptString9, zOptBoolean2, strOptString10));
            jSONArrayOptJSONArray2 = jSONArray4;
            it = it2;
            str6 = str6;
        }
        Intrinsics.checkNotNull(str11);
        return new TemplateFormSpec(str11, arrayList7);
    }

    public final RenderJobSchemaConstraints parseRenderJobSchema(String rawJson) {
        String str;
        String str2;
        JSONObject jSONObject;
        JSONArray jSONArray;
        String str3;
        boolean z;
        List listEmptyList;
        String strOptString;
        JSONArray jSONArray2;
        List list;
        JSONObject jSONObjectOptJSONObject;
        String str4;
        JSONObject jSONObjectOptJSONObject2;
        String strOptString2;
        String strOptString3;
        String strOptString4;
        String strOptString5;
        Intrinsics.checkNotNullParameter(rawJson, "rawJson");
        String str5 = "properties";
        JSONObject jSONObjectOptJSONObject3 = new JSONObject(rawJson).optJSONObject("properties");
        if (jSONObjectOptJSONObject3 == null) {
            jSONObjectOptJSONObject3 = new JSONObject();
        }
        JSONObject jSONObjectOptJSONObject4 = jSONObjectOptJSONObject3.optJSONObject("template_id");
        if (jSONObjectOptJSONObject4 == null || (strOptString5 = jSONObjectOptJSONObject4.optString("const", "")) == null) {
            str = null;
        } else {
            String str6 = strOptString5;
            if (StringsKt.isBlank(str6)) {
                str6 = null;
            }
            str = str6;
        }
        JSONObject jSONObjectOptJSONObject5 = jSONObjectOptJSONObject3.optJSONObject("template_version");
        if (jSONObjectOptJSONObject5 == null || (strOptString4 = jSONObjectOptJSONObject5.optString("const", "")) == null) {
            str2 = null;
        } else {
            String str7 = strOptString4;
            if (StringsKt.isBlank(str7)) {
                str7 = null;
            }
            str2 = str7;
        }
        String str8 = jSONObjectOptJSONObject3.has("merchant_payload") ? "merchant_payload" : "reponses";
        JSONObject jSONObjectOptJSONObject6 = jSONObjectOptJSONObject3.optJSONObject(str8);
        if (jSONObjectOptJSONObject6 == null) {
            jSONObjectOptJSONObject6 = new JSONObject();
        }
        JSONArray jSONArrayOptJSONArray = jSONObjectOptJSONObject6.optJSONArray("required");
        if (jSONArrayOptJSONArray == null) {
            jSONArrayOptJSONArray = new JSONArray();
        }
        IntRange intRangeUntil = RangesKt.until(0, jSONArrayOptJSONArray.length());
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRangeUntil, 10));
        Iterator<Integer> it = intRangeUntil.iterator();
        while (it.hasNext()) {
            arrayList.add(jSONArrayOptJSONArray.getString(((IntIterator) it).nextInt()));
        }
        Set set = CollectionsKt.toSet(arrayList);
        JSONObject jSONObjectOptJSONObject7 = jSONObjectOptJSONObject6.optJSONObject("properties");
        if (jSONObjectOptJSONObject7 == null) {
            jSONObjectOptJSONObject7 = new JSONObject();
        }
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        Iterator<String> itKeys = jSONObjectOptJSONObject7.keys();
        while (itKeys.hasNext()) {
            linkedHashSet.add(itKeys.next());
        }
        boolean zOptBoolean = jSONObjectOptJSONObject6.optBoolean("additionalProperties", true);
        JSONObject jSONObjectOptJSONObject8 = jSONObjectOptJSONObject3.optJSONObject("captures");
        if (jSONObjectOptJSONObject8 == null) {
            jSONObjectOptJSONObject8 = new JSONObject();
        }
        boolean zHas = jSONObjectOptJSONObject8.has("properties");
        if (zHas) {
            JSONObject jSONObjectOptJSONObject9 = jSONObjectOptJSONObject8.optJSONObject("properties");
            if (jSONObjectOptJSONObject9 == null) {
                jSONObjectOptJSONObject9 = new JSONObject();
            }
            jSONObject = jSONObjectOptJSONObject9;
        } else {
            JSONObject jSONObjectOptJSONObject10 = jSONObjectOptJSONObject8.optJSONObject("items");
            if (jSONObjectOptJSONObject10 == null || (jSONObject = jSONObjectOptJSONObject10.optJSONObject("properties")) == null) {
                jSONObject = new JSONObject();
            }
        }
        JSONObject jSONObjectOptJSONObject11 = jSONObject.optJSONObject("scene");
        if (jSONObjectOptJSONObject11 == null || (jSONArray = jSONObjectOptJSONObject11.optJSONArray("enum")) == null) {
            jSONArray = new JSONArray();
        }
        JSONArray jSONArrayOptJSONArray2 = jSONObjectOptJSONObject8.optJSONArray("required");
        if (jSONArrayOptJSONArray2 == null) {
            jSONArrayOptJSONArray2 = new JSONArray();
        }
        if (jSONArray.length() <= 0) {
            str3 = str8;
            z = zOptBoolean;
            if (jSONArrayOptJSONArray2.length() <= 0) {
                listEmptyList = CollectionsKt.emptyList();
            } else {
                IntRange intRangeUntil2 = RangesKt.until(0, jSONArrayOptJSONArray2.length());
                ArrayList arrayList2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRangeUntil2, 10));
                Iterator<Integer> it2 = intRangeUntil2.iterator();
                while (it2.hasNext()) {
                    arrayList2.add(jSONArrayOptJSONArray2.getString(((IntIterator) it2).nextInt()));
                }
                listEmptyList = arrayList2;
            }
        } else {
            IntRange intRangeUntil3 = RangesKt.until(0, jSONArray.length());
            str3 = str8;
            z = zOptBoolean;
            ArrayList arrayList3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRangeUntil3, 10));
            Iterator<Integer> it3 = intRangeUntil3.iterator();
            while (it3.hasNext()) {
                arrayList3.add(jSONArray.getString(((IntIterator) it3).nextInt()));
            }
            listEmptyList = arrayList3;
        }
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        JSONObject jSONObjectOptJSONObject12 = jSONObject.optJSONObject("sha256");
        if (jSONObjectOptJSONObject12 == null || (strOptString = jSONObjectOptJSONObject12.optString("pattern", "")) == null) {
            strOptString = "";
        }
        Iterator<String> itKeys2 = jSONObject.keys();
        while (itKeys2.hasNext()) {
            List list2 = listEmptyList;
            String next = itKeys2.next();
            LinkedHashSet linkedHashSet2 = linkedHashSet;
            JSONObject jSONObjectOptJSONObject13 = jSONObject.optJSONObject(next);
            if (jSONObjectOptJSONObject13 == null || (jSONObjectOptJSONObject2 = jSONObjectOptJSONObject13.optJSONObject(str5)) == null) {
                str4 = str5;
            } else {
                str4 = str5;
                JSONObject jSONObjectOptJSONObject14 = jSONObjectOptJSONObject2.optJSONObject("uri");
                if (jSONObjectOptJSONObject14 != null && (strOptString3 = jSONObjectOptJSONObject14.optString("const", "")) != null) {
                    if (StringsKt.isBlank(strOptString3)) {
                        strOptString3 = null;
                    }
                    if (strOptString3 != null) {
                        linkedHashMap.put(next, strOptString3);
                    }
                }
                if (StringsKt.isBlank(strOptString)) {
                    JSONObject jSONObjectOptJSONObject15 = jSONObjectOptJSONObject2.optJSONObject("sha256");
                    strOptString = (jSONObjectOptJSONObject15 == null || (strOptString2 = jSONObjectOptJSONObject15.optString("pattern", "")) == null) ? "" : strOptString2;
                }
            }
            linkedHashSet = linkedHashSet2;
            listEmptyList = list2;
            str5 = str4;
        }
        List list3 = listEmptyList;
        LinkedHashSet linkedHashSet3 = linkedHashSet;
        if (StringsKt.isBlank(strOptString)) {
            strOptString = "^[0-9a-f]{64}$";
        }
        JSONObject jSONObjectOptJSONObject16 = jSONObjectOptJSONObject3.optJSONObject("ecrans");
        if (jSONObjectOptJSONObject16 == null || (jSONObjectOptJSONObject = jSONObjectOptJSONObject16.optJSONObject("items")) == null || (jSONArray2 = jSONObjectOptJSONObject.optJSONArray("enum")) == null) {
            jSONArray2 = new JSONArray();
        }
        if (jSONArray2.length() > 0) {
            IntRange intRangeUntil4 = RangesKt.until(0, jSONArray2.length());
            ArrayList arrayList4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRangeUntil4, 10));
            Iterator<Integer> it4 = intRangeUntil4.iterator();
            while (it4.hasNext()) {
                arrayList4.add(Integer.valueOf(jSONArray2.getInt(((IntIterator) it4).nextInt())));
            }
            list = arrayList4;
        } else {
            int iOptInt = jSONObjectOptJSONObject16 != null ? jSONObjectOptJSONObject16.optInt("minItems", 0) : 0;
            list = iOptInt > 0 ? CollectionsKt.toList(new IntRange(1, iOptInt)) : CollectionsKt.emptyList();
        }
        return new RenderJobSchemaConstraints(str, str2, set, MapsKt.emptyMap(), linkedHashSet3, z, list3, new Regex(strOptString), list, MapsKt.emptyMap(), MapsKt.emptyMap(), str3, zHas, linkedHashMap);
    }
}
