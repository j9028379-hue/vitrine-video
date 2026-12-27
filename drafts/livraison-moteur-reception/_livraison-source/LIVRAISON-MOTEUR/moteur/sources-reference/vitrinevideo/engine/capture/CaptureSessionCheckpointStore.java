package com.vitrinevideo.engine.capture;

import com.vitrinevideo.engine.capture.SceneCaptureDescriptor;
import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import kotlin.Metadata;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.io.FilesKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* compiled from: GuidedCaptureContract.kt */
@Metadata(d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0010$\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\bÆ\u0002\u0018\u00002\u00020\u0001:\u0001\u0016B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003JP\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\t2\u0006\u0010\u000b\u001a\u00020\t2\u0006\u0010\f\u001a\u00020\r2\f\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\u00100\u000f2\u0012\u0010\u0011\u001a\u000e\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\t0\u0012J\u001e\u0010\u0013\u001a\u0004\u0018\u00010\u00142\u0006\u0010\u0006\u001a\u00020\u00072\f\u0010\u0015\u001a\b\u0012\u0004\u0012\u00020\t0\u000f¨\u0006\u0017"}, d2 = {"Lcom/vitrinevideo/engine/capture/CaptureSessionCheckpointStore;", "", "<init>", "()V", "saveCheckpoint", "", "checkpointFile", "Ljava/io/File;", "sessionId", "", "templateId", "templateVersion", "state", "Lcom/vitrinevideo/engine/capture/CaptureSessionState;", "captures", "", "Lcom/vitrinevideo/engine/capture/SceneCaptureDescriptor;", "responses", "", "loadResumeState", "Lcom/vitrinevideo/engine/capture/CaptureSessionCheckpointStore$ResumeSnapshot;", "expectedSceneIds", "ResumeSnapshot", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class CaptureSessionCheckpointStore {
    public static final CaptureSessionCheckpointStore INSTANCE = new CaptureSessionCheckpointStore();

    private CaptureSessionCheckpointStore() {
    }

    public final void saveCheckpoint(File checkpointFile, String sessionId, String templateId, String templateVersion, CaptureSessionState state, List<SceneCaptureDescriptor> captures, Map<String, String> responses) throws JSONException {
        Intrinsics.checkNotNullParameter(checkpointFile, "checkpointFile");
        Intrinsics.checkNotNullParameter(sessionId, "sessionId");
        Intrinsics.checkNotNullParameter(templateId, "templateId");
        Intrinsics.checkNotNullParameter(templateVersion, "templateVersion");
        Intrinsics.checkNotNullParameter(state, "state");
        Intrinsics.checkNotNullParameter(captures, "captures");
        Intrinsics.checkNotNullParameter(responses, "responses");
        File parentFile = checkpointFile.getParentFile();
        if (parentFile != null) {
            parentFile.mkdirs();
        }
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("session_id", sessionId);
        jSONObject.put("template_id", templateId);
        jSONObject.put("template_version", templateVersion);
        jSONObject.put("session_state", state.name());
        jSONObject.put("responses", new JSONObject(responses));
        JSONArray jSONArray = new JSONArray();
        Iterator<T> it = captures.iterator();
        while (it.hasNext()) {
            jSONArray.put(((SceneCaptureDescriptor) it.next()).toJson());
        }
        Unit unit = Unit.INSTANCE;
        jSONObject.put("captures", jSONArray);
        File file = new File(checkpointFile.getParentFile(), checkpointFile.getName() + ".tmp");
        String string = jSONObject.toString(2);
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        FilesKt.writeText$default(file, string, null, 2, null);
        if (checkpointFile.exists()) {
            checkpointFile.delete();
        }
        if (file.renameTo(checkpointFile)) {
            return;
        }
        FilesKt.copyTo$default(file, checkpointFile, true, 0, 4, null);
        file.delete();
    }

    public final ResumeSnapshot loadResumeState(File checkpointFile, List<String> expectedSceneIds) throws JSONException {
        Object objM792constructorimpl;
        Object objM792constructorimpl2;
        Object objM792constructorimpl3;
        Intrinsics.checkNotNullParameter(checkpointFile, "checkpointFile");
        Intrinsics.checkNotNullParameter(expectedSceneIds, "expectedSceneIds");
        Object obj = null;
        if (!checkpointFile.exists()) {
            return null;
        }
        try {
            Result.Companion companion = Result.INSTANCE;
            CaptureSessionCheckpointStore captureSessionCheckpointStore = this;
            objM792constructorimpl = Result.m792constructorimpl(new JSONObject(FilesKt.readText$default(checkpointFile, null, 1, null)));
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            objM792constructorimpl = Result.m792constructorimpl(ResultKt.createFailure(th));
        }
        if (Result.m798isFailureimpl(objM792constructorimpl)) {
            objM792constructorimpl = null;
        }
        JSONObject jSONObject = (JSONObject) objM792constructorimpl;
        if (jSONObject == null) {
            return null;
        }
        JSONArray jSONArrayOptJSONArray = jSONObject.optJSONArray("captures");
        if (jSONArrayOptJSONArray == null) {
            jSONArrayOptJSONArray = new JSONArray();
        }
        IntRange intRangeUntil = RangesKt.until(0, jSONArrayOptJSONArray.length());
        ArrayList arrayList = new ArrayList();
        Iterator<Integer> it = intRangeUntil.iterator();
        while (it.hasNext()) {
            int iNextInt = ((IntIterator) it).nextInt();
            try {
                Result.Companion companion3 = Result.INSTANCE;
                SceneCaptureDescriptor.Companion companion4 = SceneCaptureDescriptor.INSTANCE;
                JSONObject jSONObject2 = jSONArrayOptJSONArray.getJSONObject(iNextInt);
                Intrinsics.checkNotNullExpressionValue(jSONObject2, "getJSONObject(...)");
                objM792constructorimpl3 = Result.m792constructorimpl(companion4.fromJson(jSONObject2));
            } catch (Throwable th2) {
                Result.Companion companion5 = Result.INSTANCE;
                objM792constructorimpl3 = Result.m792constructorimpl(ResultKt.createFailure(th2));
            }
            if (Result.m798isFailureimpl(objM792constructorimpl3)) {
                objM792constructorimpl3 = null;
            }
            SceneCaptureDescriptor sceneCaptureDescriptor = (SceneCaptureDescriptor) objM792constructorimpl3;
            if (sceneCaptureDescriptor != null) {
                arrayList.add(sceneCaptureDescriptor);
            }
        }
        ArrayList arrayList2 = arrayList;
        ArrayList arrayList3 = new ArrayList();
        for (Object obj2 : arrayList2) {
            SceneCaptureDescriptor sceneCaptureDescriptor2 = (SceneCaptureDescriptor) obj2;
            if (sceneCaptureDescriptor2.getRecordingStatus() == SceneRecordingStatus.COMPLETED) {
                File file = new File(sceneCaptureDescriptor2.getLocalVideoPath());
                if (file.exists() && file.length() > 0) {
                    arrayList3.add(obj2);
                }
            }
        }
        ArrayList arrayList4 = arrayList3;
        ArrayList arrayList5 = new ArrayList(CollectionsKt.collectionSizeOrDefault(arrayList4, 10));
        Iterator it2 = arrayList4.iterator();
        while (it2.hasNext()) {
            arrayList5.add(((SceneCaptureDescriptor) it2.next()).getSceneId());
        }
        Set set = CollectionsKt.toSet(arrayList5);
        Iterator<T> it3 = expectedSceneIds.iterator();
        while (true) {
            if (!it3.hasNext()) {
                break;
            }
            Object next = it3.next();
            if (!set.contains((String) next)) {
                obj = next;
                break;
            }
        }
        String str = (String) obj;
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        JSONObject jSONObjectOptJSONObject = jSONObject.optJSONObject("responses");
        if (jSONObjectOptJSONObject != null) {
            Iterator<String> itKeys = jSONObjectOptJSONObject.keys();
            while (itKeys.hasNext()) {
                String next2 = itKeys.next();
                linkedHashMap.put(next2, jSONObjectOptJSONObject.optString(next2, ""));
            }
        }
        String string = jSONObject.getString("session_id");
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        String string2 = jSONObject.getString("template_id");
        Intrinsics.checkNotNullExpressionValue(string2, "getString(...)");
        String strOptString = jSONObject.optString("template_version", "1.0.0");
        Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
        try {
            Result.Companion companion6 = Result.INSTANCE;
            CaptureSessionCheckpointStore captureSessionCheckpointStore2 = this;
            String strOptString2 = jSONObject.optString("session_state", "INTERRUPTED");
            Intrinsics.checkNotNullExpressionValue(strOptString2, "optString(...)");
            objM792constructorimpl2 = Result.m792constructorimpl(CaptureSessionState.valueOf(strOptString2));
        } catch (Throwable th3) {
            Result.Companion companion7 = Result.INSTANCE;
            objM792constructorimpl2 = Result.m792constructorimpl(ResultKt.createFailure(th3));
        }
        CaptureSessionState captureSessionState = CaptureSessionState.INTERRUPTED;
        if (Result.m798isFailureimpl(objM792constructorimpl2)) {
            objM792constructorimpl2 = captureSessionState;
        }
        CaptureSessionState captureSessionState2 = (CaptureSessionState) objM792constructorimpl2;
        ArrayList arrayList6 = new ArrayList();
        for (Object obj3 : arrayList2) {
            if (set.contains(((SceneCaptureDescriptor) obj3).getSceneId())) {
                arrayList6.add(obj3);
            }
        }
        return new ResumeSnapshot(string, string2, strOptString, captureSessionState2, arrayList6, str, linkedHashMap);
    }

    /* compiled from: GuidedCaptureContract.kt */
    @Metadata(d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010$\n\u0002\b\u0016\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001BS\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\f\u0010\b\u001a\b\u0012\u0004\u0012\u00020\n0\t\u0012\b\u0010\u000b\u001a\u0004\u0018\u00010\u0003\u0012\u0012\u0010\f\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\r¢\u0006\u0004\b\u000e\u0010\u000fJ\t\u0010\u001b\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001c\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001d\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001e\u001a\u00020\u0007HÆ\u0003J\u000f\u0010\u001f\u001a\b\u0012\u0004\u0012\u00020\n0\tHÆ\u0003J\u000b\u0010 \u001a\u0004\u0018\u00010\u0003HÆ\u0003J\u0015\u0010!\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\rHÆ\u0003Jc\u0010\"\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u00072\u000e\b\u0002\u0010\b\u001a\b\u0012\u0004\u0012\u00020\n0\t2\n\b\u0002\u0010\u000b\u001a\u0004\u0018\u00010\u00032\u0014\b\u0002\u0010\f\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\rHÆ\u0001J\u0013\u0010#\u001a\u00020$2\b\u0010%\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010&\u001a\u00020'HÖ\u0001J\t\u0010(\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u0011R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0011R\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0011R\u0011\u0010\u0006\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0015R\u0017\u0010\b\u001a\b\u0012\u0004\u0012\u00020\n0\t¢\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0017R\u0013\u0010\u000b\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0011R\u001d\u0010\f\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\r¢\u0006\b\n\u0000\u001a\u0004\b\u0019\u0010\u001a¨\u0006)"}, d2 = {"Lcom/vitrinevideo/engine/capture/CaptureSessionCheckpointStore$ResumeSnapshot;", "", "sessionId", "", "templateId", "templateVersion", "state", "Lcom/vitrinevideo/engine/capture/CaptureSessionState;", "completedCaptures", "", "Lcom/vitrinevideo/engine/capture/SceneCaptureDescriptor;", "nextSceneToCapture", "responses", "", "<init>", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Lcom/vitrinevideo/engine/capture/CaptureSessionState;Ljava/util/List;Ljava/lang/String;Ljava/util/Map;)V", "getSessionId", "()Ljava/lang/String;", "getTemplateId", "getTemplateVersion", "getState", "()Lcom/vitrinevideo/engine/capture/CaptureSessionState;", "getCompletedCaptures", "()Ljava/util/List;", "getNextSceneToCapture", "getResponses", "()Ljava/util/Map;", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "copy", "equals", "", "other", "hashCode", "", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    public static final /* data */ class ResumeSnapshot {
        private final List<SceneCaptureDescriptor> completedCaptures;
        private final String nextSceneToCapture;
        private final Map<String, String> responses;
        private final String sessionId;
        private final CaptureSessionState state;
        private final String templateId;
        private final String templateVersion;

        public static /* synthetic */ ResumeSnapshot copy$default(ResumeSnapshot resumeSnapshot, String str, String str2, String str3, CaptureSessionState captureSessionState, List list, String str4, Map map, int i, Object obj) {
            if ((i & 1) != 0) {
                str = resumeSnapshot.sessionId;
            }
            if ((i & 2) != 0) {
                str2 = resumeSnapshot.templateId;
            }
            String str5 = str2;
            if ((i & 4) != 0) {
                str3 = resumeSnapshot.templateVersion;
            }
            String str6 = str3;
            if ((i & 8) != 0) {
                captureSessionState = resumeSnapshot.state;
            }
            CaptureSessionState captureSessionState2 = captureSessionState;
            if ((i & 16) != 0) {
                list = resumeSnapshot.completedCaptures;
            }
            List list2 = list;
            if ((i & 32) != 0) {
                str4 = resumeSnapshot.nextSceneToCapture;
            }
            String str7 = str4;
            if ((i & 64) != 0) {
                map = resumeSnapshot.responses;
            }
            return resumeSnapshot.copy(str, str5, str6, captureSessionState2, list2, str7, map);
        }

        /* renamed from: component1, reason: from getter */
        public final String getSessionId() {
            return this.sessionId;
        }

        /* renamed from: component2, reason: from getter */
        public final String getTemplateId() {
            return this.templateId;
        }

        /* renamed from: component3, reason: from getter */
        public final String getTemplateVersion() {
            return this.templateVersion;
        }

        /* renamed from: component4, reason: from getter */
        public final CaptureSessionState getState() {
            return this.state;
        }

        public final List<SceneCaptureDescriptor> component5() {
            return this.completedCaptures;
        }

        /* renamed from: component6, reason: from getter */
        public final String getNextSceneToCapture() {
            return this.nextSceneToCapture;
        }

        public final Map<String, String> component7() {
            return this.responses;
        }

        public final ResumeSnapshot copy(String sessionId, String templateId, String templateVersion, CaptureSessionState state, List<SceneCaptureDescriptor> completedCaptures, String nextSceneToCapture, Map<String, String> responses) {
            Intrinsics.checkNotNullParameter(sessionId, "sessionId");
            Intrinsics.checkNotNullParameter(templateId, "templateId");
            Intrinsics.checkNotNullParameter(templateVersion, "templateVersion");
            Intrinsics.checkNotNullParameter(state, "state");
            Intrinsics.checkNotNullParameter(completedCaptures, "completedCaptures");
            Intrinsics.checkNotNullParameter(responses, "responses");
            return new ResumeSnapshot(sessionId, templateId, templateVersion, state, completedCaptures, nextSceneToCapture, responses);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof ResumeSnapshot)) {
                return false;
            }
            ResumeSnapshot resumeSnapshot = (ResumeSnapshot) other;
            return Intrinsics.areEqual(this.sessionId, resumeSnapshot.sessionId) && Intrinsics.areEqual(this.templateId, resumeSnapshot.templateId) && Intrinsics.areEqual(this.templateVersion, resumeSnapshot.templateVersion) && this.state == resumeSnapshot.state && Intrinsics.areEqual(this.completedCaptures, resumeSnapshot.completedCaptures) && Intrinsics.areEqual(this.nextSceneToCapture, resumeSnapshot.nextSceneToCapture) && Intrinsics.areEqual(this.responses, resumeSnapshot.responses);
        }

        public int hashCode() {
            int iHashCode = ((((((((this.sessionId.hashCode() * 31) + this.templateId.hashCode()) * 31) + this.templateVersion.hashCode()) * 31) + this.state.hashCode()) * 31) + this.completedCaptures.hashCode()) * 31;
            String str = this.nextSceneToCapture;
            return ((iHashCode + (str == null ? 0 : str.hashCode())) * 31) + this.responses.hashCode();
        }

        public String toString() {
            return "ResumeSnapshot(sessionId=" + this.sessionId + ", templateId=" + this.templateId + ", templateVersion=" + this.templateVersion + ", state=" + this.state + ", completedCaptures=" + this.completedCaptures + ", nextSceneToCapture=" + this.nextSceneToCapture + ", responses=" + this.responses + ")";
        }

        public ResumeSnapshot(String sessionId, String templateId, String templateVersion, CaptureSessionState state, List<SceneCaptureDescriptor> completedCaptures, String str, Map<String, String> responses) {
            Intrinsics.checkNotNullParameter(sessionId, "sessionId");
            Intrinsics.checkNotNullParameter(templateId, "templateId");
            Intrinsics.checkNotNullParameter(templateVersion, "templateVersion");
            Intrinsics.checkNotNullParameter(state, "state");
            Intrinsics.checkNotNullParameter(completedCaptures, "completedCaptures");
            Intrinsics.checkNotNullParameter(responses, "responses");
            this.sessionId = sessionId;
            this.templateId = templateId;
            this.templateVersion = templateVersion;
            this.state = state;
            this.completedCaptures = completedCaptures;
            this.nextSceneToCapture = str;
            this.responses = responses;
        }

        public final String getSessionId() {
            return this.sessionId;
        }

        public final String getTemplateId() {
            return this.templateId;
        }

        public final String getTemplateVersion() {
            return this.templateVersion;
        }

        public final CaptureSessionState getState() {
            return this.state;
        }

        public final List<SceneCaptureDescriptor> getCompletedCaptures() {
            return this.completedCaptures;
        }

        public final String getNextSceneToCapture() {
            return this.nextSceneToCapture;
        }

        public final Map<String, String> getResponses() {
            return this.responses;
        }
    }
}
