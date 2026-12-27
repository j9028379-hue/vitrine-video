package com.vitrinevideo.app.flow;

import com.vitrinevideo.engine.form.TemplateFormValidationException;
import com.vitrinevideo.engine.form.TemplateJobAssembler;
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.json.JSONObject;

/* compiled from: AppCaptureContract.kt */
@Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010$\n\u0002\u0010\u000e\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0002\bÆ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J$\u0010\u0004\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00060\u00052\u0006\u0010\u0007\u001a\u00020\u00062\b\b\u0002\u0010\b\u001a\u00020\u0006J0\u0010\t\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00060\u00052\u0012\u0010\n\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00060\u00052\b\b\u0002\u0010\b\u001a\u00020\u0006J.\u0010\u000b\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00060\u00052\u0006\u0010\f\u001a\u00020\r2\u0012\u0010\u000e\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00060\u0005¨\u0006\u000f"}, d2 = {"Lcom/vitrinevideo/app/flow/MockupResponseMapper;", "", "<init>", "()V", "parseFromWebJson", "", "", "rawJson", "templateId", "normalizeRawResponses", "raw", "validateAgainstPackage", "pkg", "Lcom/vitrinevideo/engine/pkg/LoadedTemplatePackage;", "responses", "vitrine-video-app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class MockupResponseMapper {
    public static final MockupResponseMapper INSTANCE = new MockupResponseMapper();

    private MockupResponseMapper() {
    }

    public static /* synthetic */ Map parseFromWebJson$default(MockupResponseMapper mockupResponseMapper, String str, String str2, int i, Object obj) {
        if ((i & 2) != 0) {
            str2 = "COMMERCE-T3";
        }
        return mockupResponseMapper.parseFromWebJson(str, str2);
    }

    public final Map<String, String> parseFromWebJson(String rawJson, String templateId) {
        Intrinsics.checkNotNullParameter(rawJson, "rawJson");
        Intrinsics.checkNotNullParameter(templateId, "templateId");
        JSONObject jSONObject = new JSONObject(rawJson);
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        Iterator<String> itKeys = jSONObject.keys();
        while (itKeys.hasNext()) {
            String next = itKeys.next();
            Object objOpt = jSONObject.opt(next);
            if (!(objOpt instanceof String)) {
                throw new TemplateFormValidationException("RESPONSE_VALUE_NOT_TEXT", "La réponse '" + next + "' doit être une chaîne de texte.");
            }
            linkedHashMap.put(next, objOpt);
        }
        return normalizeRawResponses(linkedHashMap, templateId);
    }

    public static /* synthetic */ Map normalizeRawResponses$default(MockupResponseMapper mockupResponseMapper, Map map, String str, int i, Object obj) {
        if ((i & 2) != 0) {
            str = "COMMERCE-T3";
        }
        return mockupResponseMapper.normalizeRawResponses(map, str);
    }

    /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
    /* JADX WARN: Removed duplicated region for block: B:21:0x005a  */
    /* JADX WARN: Removed duplicated region for block: B:51:0x011f  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public final java.util.Map<java.lang.String, java.lang.String> normalizeRawResponses(java.util.Map<java.lang.String, java.lang.String> r6, java.lang.String r7) {
        /*
            Method dump skipped, instructions count: 344
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vitrinevideo.app.flow.MockupResponseMapper.normalizeRawResponses(java.util.Map, java.lang.String):java.util.Map");
    }

    public final Map<String, String> validateAgainstPackage(LoadedTemplatePackage pkg, Map<String, String> responses) {
        Intrinsics.checkNotNullParameter(pkg, "pkg");
        Intrinsics.checkNotNullParameter(responses, "responses");
        return TemplateJobAssembler.INSTANCE.validateResponses(pkg, responses);
    }
}
