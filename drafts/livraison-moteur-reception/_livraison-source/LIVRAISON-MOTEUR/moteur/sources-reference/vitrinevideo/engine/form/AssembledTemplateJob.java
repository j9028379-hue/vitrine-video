package com.vitrinevideo.engine.form;

import com.vitrinevideo.engine.api.RenderRequest;
import com.vitrinevideo.engine.capture.GuidedCaptureSession;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.json.JSONObject;

/* compiled from: TemplateJobAssembler.kt */
@Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\r\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001B\u001f\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0004\b\b\u0010\tJ\t\u0010\u0010\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0011\u001a\u00020\u0005HÆ\u0003J\t\u0010\u0012\u001a\u00020\u0007HÆ\u0003J'\u0010\u0013\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u0007HÆ\u0001J\u0013\u0010\u0014\u001a\u00020\u00152\b\u0010\u0016\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0017\u001a\u00020\u0018HÖ\u0001J\t\u0010\u0019\u001a\u00020\u001aHÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000bR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\rR\u0011\u0010\u0006\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000f¨\u0006\u001b"}, d2 = {"Lcom/vitrinevideo/engine/form/AssembledTemplateJob;", "", "jobJson", "Lorg/json/JSONObject;", "guidedSession", "Lcom/vitrinevideo/engine/capture/GuidedCaptureSession;", "renderRequest", "Lcom/vitrinevideo/engine/api/RenderRequest;", "<init>", "(Lorg/json/JSONObject;Lcom/vitrinevideo/engine/capture/GuidedCaptureSession;Lcom/vitrinevideo/engine/api/RenderRequest;)V", "getJobJson", "()Lorg/json/JSONObject;", "getGuidedSession", "()Lcom/vitrinevideo/engine/capture/GuidedCaptureSession;", "getRenderRequest", "()Lcom/vitrinevideo/engine/api/RenderRequest;", "component1", "component2", "component3", "copy", "equals", "", "other", "hashCode", "", "toString", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class AssembledTemplateJob {
    private final GuidedCaptureSession guidedSession;
    private final JSONObject jobJson;
    private final RenderRequest renderRequest;

    public static /* synthetic */ AssembledTemplateJob copy$default(AssembledTemplateJob assembledTemplateJob, JSONObject jSONObject, GuidedCaptureSession guidedCaptureSession, RenderRequest renderRequest, int i, Object obj) {
        if ((i & 1) != 0) {
            jSONObject = assembledTemplateJob.jobJson;
        }
        if ((i & 2) != 0) {
            guidedCaptureSession = assembledTemplateJob.guidedSession;
        }
        if ((i & 4) != 0) {
            renderRequest = assembledTemplateJob.renderRequest;
        }
        return assembledTemplateJob.copy(jSONObject, guidedCaptureSession, renderRequest);
    }

    /* renamed from: component1, reason: from getter */
    public final JSONObject getJobJson() {
        return this.jobJson;
    }

    /* renamed from: component2, reason: from getter */
    public final GuidedCaptureSession getGuidedSession() {
        return this.guidedSession;
    }

    /* renamed from: component3, reason: from getter */
    public final RenderRequest getRenderRequest() {
        return this.renderRequest;
    }

    public final AssembledTemplateJob copy(JSONObject jobJson, GuidedCaptureSession guidedSession, RenderRequest renderRequest) {
        Intrinsics.checkNotNullParameter(jobJson, "jobJson");
        Intrinsics.checkNotNullParameter(guidedSession, "guidedSession");
        Intrinsics.checkNotNullParameter(renderRequest, "renderRequest");
        return new AssembledTemplateJob(jobJson, guidedSession, renderRequest);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof AssembledTemplateJob)) {
            return false;
        }
        AssembledTemplateJob assembledTemplateJob = (AssembledTemplateJob) other;
        return Intrinsics.areEqual(this.jobJson, assembledTemplateJob.jobJson) && Intrinsics.areEqual(this.guidedSession, assembledTemplateJob.guidedSession) && Intrinsics.areEqual(this.renderRequest, assembledTemplateJob.renderRequest);
    }

    public int hashCode() {
        return (((this.jobJson.hashCode() * 31) + this.guidedSession.hashCode()) * 31) + this.renderRequest.hashCode();
    }

    public String toString() {
        return "AssembledTemplateJob(jobJson=" + this.jobJson + ", guidedSession=" + this.guidedSession + ", renderRequest=" + this.renderRequest + ")";
    }

    public AssembledTemplateJob(JSONObject jobJson, GuidedCaptureSession guidedSession, RenderRequest renderRequest) {
        Intrinsics.checkNotNullParameter(jobJson, "jobJson");
        Intrinsics.checkNotNullParameter(guidedSession, "guidedSession");
        Intrinsics.checkNotNullParameter(renderRequest, "renderRequest");
        this.jobJson = jobJson;
        this.guidedSession = guidedSession;
        this.renderRequest = renderRequest;
    }

    public final JSONObject getJobJson() {
        return this.jobJson;
    }

    public final GuidedCaptureSession getGuidedSession() {
        return this.guidedSession;
    }

    public final RenderRequest getRenderRequest() {
        return this.renderRequest;
    }
}
