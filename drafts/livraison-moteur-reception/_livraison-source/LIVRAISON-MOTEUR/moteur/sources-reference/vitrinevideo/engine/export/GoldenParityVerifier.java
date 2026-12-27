package com.vitrinevideo.engine.export;

import androidx.media3.extractor.text.ttml.TtmlNode;
import com.vitrinevideo.engine.graphics.TextFieldResolver;
import com.vitrinevideo.engine.interpreter.RenderPlan;
import com.vitrinevideo.engine.interpreter.SceneSpec;
import com.vitrinevideo.engine.interpreter.TextOverlaySpec;
import com.vitrinevideo.engine.interpreter.TextWindowSpec;
import com.vitrinevideo.engine.interpreter.TransitionSpec;
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;
import kotlin.Metadata;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* compiled from: GoldenParityVerifier.kt */
@Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010$\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\bÆ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J>\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u00072\u0012\u0010\b\u001a\u000e\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020\n0\t2\u0006\u0010\u000b\u001a\u00020\f2\b\u0010\r\u001a\u0004\u0018\u00010\f2\b\u0010\u000e\u001a\u0004\u0018\u00010\f¨\u0006\u000f"}, d2 = {"Lcom/vitrinevideo/engine/export/GoldenParityVerifier;", "", "<init>", "()V", "verifyPlanAndTextBindings", "Lcom/vitrinevideo/engine/export/ParityCheckSummary;", "pkg", "Lcom/vitrinevideo/engine/pkg/LoadedTemplatePackage;", "responses", "", "", "goldenControleJson", "Lorg/json/JSONObject;", "goldenTitresJson", "goldenPreuveChampsJson", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class GoldenParityVerifier {
    public static final GoldenParityVerifier INSTANCE = new GoldenParityVerifier();

    private GoldenParityVerifier() {
    }

    public final ParityCheckSummary verifyPlanAndTextBindings(LoadedTemplatePackage pkg, Map<String, String> responses, JSONObject goldenControleJson, JSONObject goldenTitresJson, JSONObject goldenPreuveChampsJson) throws JSONException {
        String str;
        JSONObject jSONObject;
        JSONObject jSONObject2;
        Object next;
        String str2;
        String str3;
        String str4;
        String str5;
        String str6;
        ArrayList arrayList;
        String str7;
        Intrinsics.checkNotNullParameter(pkg, "pkg");
        Intrinsics.checkNotNullParameter(responses, "responses");
        Intrinsics.checkNotNullParameter(goldenControleJson, "goldenControleJson");
        ArrayList arrayList2 = new ArrayList();
        ArrayList arrayList3 = new ArrayList();
        RenderPlan renderPlan = pkg.getRenderPlan();
        JSONArray jSONArrayOptJSONArray = goldenControleJson.optJSONArray("dimensions");
        String str8 = "";
        String str9 = " != ";
        if (jSONArrayOptJSONArray != null && jSONArrayOptJSONArray.length() == 2) {
            int i = jSONArrayOptJSONArray.getInt(0);
            int i2 = jSONArrayOptJSONArray.getInt(1);
            if (renderPlan.getWidth() == i && renderPlan.getHeight() == i2) {
                arrayList2.add("dimensions=" + renderPlan.getWidth() + "x" + renderPlan.getHeight());
            } else {
                arrayList3.add("dimensions: " + renderPlan.getWidth() + "x" + renderPlan.getHeight() + " != " + i + "x" + i2);
            }
        } else {
            String strOptString = goldenControleJson.optString("format", "");
            Intrinsics.checkNotNull(strOptString);
            if (strOptString.length() > 0) {
                String str10 = renderPlan.getWidth() + "x" + renderPlan.getHeight();
                if (Intrinsics.areEqual(str10, strOptString)) {
                    arrayList2.add("format=" + str10);
                } else {
                    arrayList3.add("format: " + str10 + " != " + strOptString);
                }
            }
        }
        if (goldenControleJson.has("fps")) {
            int i3 = goldenControleJson.getInt("fps");
            if (renderPlan.getFps() == i3) {
                arrayList2.add("fps=" + renderPlan.getFps());
            } else {
                arrayList3.add("fps: " + renderPlan.getFps() + " != " + i3);
            }
        }
        if (goldenControleJson.has("duree_s")) {
            double d = goldenControleJson.getDouble("duree_s");
            if (Math.abs(renderPlan.getDurationSec() - d) < 0.01d) {
                arrayList2.add("duree_s=" + renderPlan.getDurationSec());
            } else {
                arrayList3.add("duree_s: " + renderPlan.getDurationSec() + " != " + d);
            }
        }
        String str11 = goldenControleJson.has("frames") ? "frames" : "images";
        if (goldenControleJson.has(str11)) {
            int i4 = goldenControleJson.getInt(str11);
            if (renderPlan.getTotalFrames() == i4) {
                arrayList2.add("frames=" + renderPlan.getTotalFrames());
            } else {
                arrayList3.add("frames: " + renderPlan.getTotalFrames() + " != " + i4);
            }
        }
        JSONArray jSONArrayOptJSONArray2 = goldenControleJson.optJSONArray("scenes");
        String str12 = "..";
        String str13 = "debut";
        if (jSONArrayOptJSONArray2 != null) {
            if (renderPlan.getScenes().size() != jSONArrayOptJSONArray2.length()) {
                arrayList3.add("scenes.size: " + renderPlan.getScenes().size() + " != " + jSONArrayOptJSONArray2.length());
            } else {
                int length = jSONArrayOptJSONArray2.length();
                int i5 = 0;
                while (i5 < length) {
                    JSONObject jSONObject3 = jSONArrayOptJSONArray2.getJSONObject(i5);
                    SceneSpec sceneSpec = renderPlan.getScenes().get(i5);
                    int i6 = length;
                    String strOptString2 = jSONObject3.optString("scene", str8);
                    if (StringsKt.isBlank(strOptString2)) {
                        strOptString2 = jSONObject3.getString(TtmlNode.ATTR_ID);
                    }
                    String str14 = strOptString2;
                    JSONArray jSONArray = jSONArrayOptJSONArray2;
                    int i7 = jSONObject3.getInt(str13);
                    String str15 = str8;
                    int i8 = jSONObject3.getInt("fin_exclue");
                    String str16 = str13;
                    if (Intrinsics.areEqual(sceneSpec.getId(), str14) && sceneSpec.getStartFrame() == i7 && sceneSpec.getEndFrameExcluded() == i8) {
                        arrayList2.add("scene[" + str14 + "]=" + sceneSpec.getStartFrame() + str12 + sceneSpec.getEndFrameExcluded());
                        arrayList = arrayList2;
                        str6 = str12;
                        str7 = str9;
                    } else {
                        str6 = str12;
                        arrayList = arrayList2;
                        str7 = str9;
                        arrayList3.add("scene[" + i5 + "]: (" + sceneSpec.getId() + "," + sceneSpec.getStartFrame() + "," + sceneSpec.getEndFrameExcluded() + ") != (" + str14 + "," + i7 + "," + i8 + ")");
                    }
                    i5++;
                    length = i6;
                    jSONArrayOptJSONArray2 = jSONArray;
                    str8 = str15;
                    str13 = str16;
                    str12 = str6;
                    arrayList2 = arrayList;
                    str9 = str7;
                }
            }
        }
        ArrayList arrayList4 = arrayList2;
        String str17 = str12;
        String str18 = str8;
        String str19 = str13;
        String str20 = str9;
        JSONArray jSONArrayOptJSONArray3 = goldenControleJson.optJSONArray("transitions");
        if (jSONArrayOptJSONArray3 != null) {
            if (renderPlan.getTransitions().size() != jSONArrayOptJSONArray3.length()) {
                int size = renderPlan.getTransitions().size();
                int length2 = jSONArrayOptJSONArray3.length();
                StringBuilder sb = new StringBuilder("transitions.size: ");
                sb.append(size);
                str3 = str20;
                sb.append(str3);
                sb.append(length2);
                arrayList3.add(sb.toString());
            } else {
                str3 = str20;
                int length3 = jSONArrayOptJSONArray3.length();
                int i9 = 0;
                while (i9 < length3) {
                    JSONObject jSONObject4 = jSONArrayOptJSONArray3.getJSONObject(i9);
                    TransitionSpec transitionSpec = renderPlan.getTransitions().get(i9);
                    String string = jSONObject4.getString("type");
                    String str21 = str19;
                    int i10 = jSONObject4.getInt(str21);
                    int i11 = jSONObject4.getInt(jSONObject4.has("duree") ? "duree" : "duree_images");
                    JSONArray jSONArray2 = jSONArrayOptJSONArray3;
                    int i12 = length3;
                    if (Intrinsics.areEqual(transitionSpec.getType().getWireName(), string) && transitionSpec.getStartFrame() == i10 && transitionSpec.getDurationFrames() == i11) {
                        arrayList4.add("transition[" + string + "]@" + i10 + "/" + i11);
                        str5 = str3;
                        str4 = str21;
                    } else {
                        str4 = str21;
                        str5 = str3;
                        arrayList3.add("transition[" + i9 + "]: (" + transitionSpec.getType().getWireName() + "@" + transitionSpec.getStartFrame() + "/" + transitionSpec.getDurationFrames() + ") != (" + string + "@" + i10 + "/" + i11 + ")");
                    }
                    i9++;
                    jSONArrayOptJSONArray3 = jSONArray2;
                    length3 = i12;
                    str3 = str5;
                    str19 = str4;
                }
            }
            str = str3;
        } else {
            str = str20;
        }
        TextOverlaySpec textOverlay = renderPlan.getTextOverlay();
        if (textOverlay != null && goldenTitresJson != null) {
            for (TextWindowSpec textWindowSpec : textOverlay.getWindows()) {
                if (goldenTitresJson.has(textWindowSpec.getFieldKey())) {
                    String string2 = goldenTitresJson.getString(textWindowSpec.getFieldKey());
                    String strResolveFieldText = TextFieldResolver.INSTANCE.resolveFieldText(textWindowSpec, textOverlay, responses);
                    if (Intrinsics.areEqual(strResolveFieldText, string2)) {
                        arrayList4.add("titre[" + textWindowSpec.getFieldKey() + "]");
                    } else {
                        arrayList3.add("titre[" + textWindowSpec.getFieldKey() + "]: '" + strResolveFieldText + "' != '" + string2 + "'");
                    }
                }
            }
        }
        if (textOverlay == null || (jSONObject2 = goldenPreuveChampsJson) == null) {
            jSONObject = goldenControleJson;
        } else {
            jSONObject = goldenControleJson;
            boolean zOptBoolean = jSONObject.optBoolean("prix_affiche", true);
            Iterator<T> it = textOverlay.getWindows().iterator();
            while (true) {
                if (!it.hasNext()) {
                    next = null;
                    break;
                }
                next = it.next();
                if (Intrinsics.areEqual(((TextWindowSpec) next).getFieldKey(), "prix")) {
                    break;
                }
            }
            TextWindowSpec textWindowSpec2 = (TextWindowSpec) next;
            if (textWindowSpec2 != null) {
                boolean z = TextFieldResolver.INSTANCE.layoutWindow(textWindowSpec2, textOverlay, responses, new Function2() { // from class: com.vitrinevideo.engine.export.GoldenParityVerifier$$ExternalSyntheticLambda0
                    @Override // kotlin.jvm.functions.Function2
                    public final Object invoke(Object obj, Object obj2) {
                        return Float.valueOf(GoldenParityVerifier.verifyPlanAndTextBindings$lambda$2((String) obj, ((Float) obj2).floatValue()));
                    }
                }) != null;
                if (z == zOptBoolean) {
                    arrayList4.add("prix_affiche=" + z);
                } else {
                    arrayList3.add("prix_affiche: " + z + str + zOptBoolean);
                }
                Map<String, String> mutableMap = MapsKt.toMutableMap(responses);
                str2 = str18;
                mutableMap.put("prix", str2);
                if (TextFieldResolver.INSTANCE.layoutWindow(textWindowSpec2, textOverlay, mutableMap, new Function2() { // from class: com.vitrinevideo.engine.export.GoldenParityVerifier$$ExternalSyntheticLambda1
                    @Override // kotlin.jvm.functions.Function2
                    public final Object invoke(Object obj, Object obj2) {
                        return Float.valueOf(GoldenParityVerifier.verifyPlanAndTextBindings$lambda$4((String) obj, ((Float) obj2).floatValue()));
                    }
                }) == null) {
                    arrayList4.add("sans_prix.prix_affiche=false");
                } else {
                    arrayList3.add("sans_prix.prix_affiche: true != false");
                }
            } else {
                str2 = str18;
            }
            for (TextWindowSpec textWindowSpec3 : textOverlay.getWindows()) {
                JSONObject jSONObjectOptJSONObject = jSONObject2.optJSONObject(textWindowSpec3.getFieldKey());
                if (jSONObjectOptJSONObject != null) {
                    String strOptString3 = jSONObjectOptJSONObject.optString("valeur", str2);
                    String strResolveFieldText2 = TextFieldResolver.INSTANCE.resolveFieldText(textWindowSpec3, textOverlay, responses);
                    int iOptInt = jSONObjectOptJSONObject.optInt("image_decodee", -1);
                    if (Intrinsics.areEqual(strResolveFieldText2, strOptString3)) {
                        int startFrame = textWindowSpec3.getStartFrame();
                        if (iOptInt < textWindowSpec3.getEndFrameExcluded() && startFrame <= iOptInt) {
                            arrayList4.add("preuve[" + textWindowSpec3.getFieldKey() + "]@" + iOptInt);
                        }
                    }
                    arrayList3.add("preuve[" + textWindowSpec3.getFieldKey() + "]: text='" + strResolveFieldText2 + "' vs '" + strOptString3 + "', frame=" + iOptInt + " not in " + textWindowSpec3.getStartFrame() + str17 + textWindowSpec3.getEndFrameExcluded());
                    textOverlay = textOverlay;
                    jSONObject2 = goldenPreuveChampsJson;
                }
            }
        }
        if (jSONObject.has("teintes_ajoutees")) {
            boolean z2 = jSONObject.getBoolean("teintes_ajoutees");
            boolean shouldRenderAddedTint = renderPlan.getColorGrading().getShouldRenderAddedTint();
            if (shouldRenderAddedTint == z2 && Intrinsics.areEqual(renderPlan.getColorGrading().getMode(), "source_native") && !renderPlan.getColorGrading().getDecorativeBorder()) {
                arrayList4.add("etalonnage=" + renderPlan.getColorGrading().getMode() + "(teinte=" + renderPlan.getColorGrading().getAddedTint() + ",bordure=" + renderPlan.getColorGrading().getDecorativeBorder() + ")");
            } else {
                arrayList3.add("etalonnage: mode=" + renderPlan.getColorGrading().getMode() + ", teinte=" + shouldRenderAddedTint + " (exp=" + z2 + "), bordure=" + renderPlan.getColorGrading().getDecorativeBorder());
            }
        }
        return new ParityCheckSummary(arrayList3.isEmpty(), arrayList4, arrayList3);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final float verifyPlanAndTextBindings$lambda$2(String s, float f) {
        Intrinsics.checkNotNullParameter(s, "s");
        return s.length() * f * 0.5f;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final float verifyPlanAndTextBindings$lambda$4(String s, float f) {
        Intrinsics.checkNotNullParameter(s, "s");
        return s.length() * f * 0.5f;
    }
}
