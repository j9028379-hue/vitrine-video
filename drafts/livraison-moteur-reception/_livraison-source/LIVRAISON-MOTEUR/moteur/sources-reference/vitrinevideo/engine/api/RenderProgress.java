package com.vitrinevideo.engine.api;

import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: RenderContracts.kt */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\r\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0086\b\u0018\u00002\u00020\u0001B\u001f\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0004\b\b\u0010\tJ\t\u0010\u0010\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0011\u001a\u00020\u0005HÆ\u0003J\t\u0010\u0012\u001a\u00020\u0007HÆ\u0003J'\u0010\u0013\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u0007HÆ\u0001J\u0013\u0010\u0014\u001a\u00020\u00152\b\u0010\u0016\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0017\u001a\u00020\u0005HÖ\u0001J\t\u0010\u0018\u001a\u00020\u0007HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000bR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\rR\u0011\u0010\u0006\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000f¨\u0006\u0019"}, d2 = {"Lcom/vitrinevideo/engine/api/RenderProgress;", "", "stage", "Lcom/vitrinevideo/engine/api/RenderStage;", "percent", "", "message", "", "<init>", "(Lcom/vitrinevideo/engine/api/RenderStage;ILjava/lang/String;)V", "getStage", "()Lcom/vitrinevideo/engine/api/RenderStage;", "getPercent", "()I", "getMessage", "()Ljava/lang/String;", "component1", "component2", "component3", "copy", "equals", "", "other", "hashCode", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class RenderProgress {
    private final String message;
    private final int percent;
    private final RenderStage stage;

    public static /* synthetic */ RenderProgress copy$default(RenderProgress renderProgress, RenderStage renderStage, int i, String str, int i2, Object obj) {
        if ((i2 & 1) != 0) {
            renderStage = renderProgress.stage;
        }
        if ((i2 & 2) != 0) {
            i = renderProgress.percent;
        }
        if ((i2 & 4) != 0) {
            str = renderProgress.message;
        }
        return renderProgress.copy(renderStage, i, str);
    }

    /* renamed from: component1, reason: from getter */
    public final RenderStage getStage() {
        return this.stage;
    }

    /* renamed from: component2, reason: from getter */
    public final int getPercent() {
        return this.percent;
    }

    /* renamed from: component3, reason: from getter */
    public final String getMessage() {
        return this.message;
    }

    public final RenderProgress copy(RenderStage stage, int percent, String message) {
        Intrinsics.checkNotNullParameter(stage, "stage");
        Intrinsics.checkNotNullParameter(message, "message");
        return new RenderProgress(stage, percent, message);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof RenderProgress)) {
            return false;
        }
        RenderProgress renderProgress = (RenderProgress) other;
        return this.stage == renderProgress.stage && this.percent == renderProgress.percent && Intrinsics.areEqual(this.message, renderProgress.message);
    }

    public int hashCode() {
        return (((this.stage.hashCode() * 31) + this.percent) * 31) + this.message.hashCode();
    }

    public String toString() {
        return "RenderProgress(stage=" + this.stage + ", percent=" + this.percent + ", message=" + this.message + ")";
    }

    public RenderProgress(RenderStage stage, int i, String message) {
        Intrinsics.checkNotNullParameter(stage, "stage");
        Intrinsics.checkNotNullParameter(message, "message");
        this.stage = stage;
        this.percent = i;
        this.message = message;
    }

    public final RenderStage getStage() {
        return this.stage;
    }

    public final int getPercent() {
        return this.percent;
    }

    public final String getMessage() {
        return this.message;
    }
}
