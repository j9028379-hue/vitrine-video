package com.vitrinevideo.engine.api;

import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: RenderContracts.kt */
@Metadata(d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\b6\u0018\u00002\u00020\u0001:\u0002\u0004\u0005B\t\b\u0004¢\u0006\u0004\b\u0002\u0010\u0003\u0082\u0001\u0002\u0006\u0007¨\u0006\b"}, d2 = {"Lcom/vitrinevideo/engine/api/RenderOutcome;", "", "<init>", "()V", "Success", "Failure", "Lcom/vitrinevideo/engine/api/RenderOutcome$Failure;", "Lcom/vitrinevideo/engine/api/RenderOutcome$Success;", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public abstract class RenderOutcome {
    public /* synthetic */ RenderOutcome(DefaultConstructorMarker defaultConstructorMarker) {
        this();
    }

    private RenderOutcome() {
    }

    /* compiled from: RenderContracts.kt */
    @Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\n\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001B\u0017\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0004\b\u0006\u0010\u0007J\t\u0010\f\u001a\u00020\u0003HÆ\u0003J\t\u0010\r\u001a\u00020\u0005HÆ\u0003J\u001d\u0010\u000e\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u0005HÆ\u0001J\u0013\u0010\u000f\u001a\u00020\u00102\b\u0010\u0011\u001a\u0004\u0018\u00010\u0012HÖ\u0003J\t\u0010\u0013\u001a\u00020\u0014HÖ\u0001J\t\u0010\u0015\u001a\u00020\u0016HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000b¨\u0006\u0017"}, d2 = {"Lcom/vitrinevideo/engine/api/RenderOutcome$Success;", "Lcom/vitrinevideo/engine/api/RenderOutcome;", "result", "Lcom/vitrinevideo/engine/api/RenderResult;", "report", "Lcom/vitrinevideo/engine/api/RenderReport;", "<init>", "(Lcom/vitrinevideo/engine/api/RenderResult;Lcom/vitrinevideo/engine/api/RenderReport;)V", "getResult", "()Lcom/vitrinevideo/engine/api/RenderResult;", "getReport", "()Lcom/vitrinevideo/engine/api/RenderReport;", "component1", "component2", "copy", "equals", "", "other", "", "hashCode", "", "toString", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    public static final /* data */ class Success extends RenderOutcome {
        private final RenderReport report;
        private final RenderResult result;

        public static /* synthetic */ Success copy$default(Success success, RenderResult renderResult, RenderReport renderReport, int i, Object obj) {
            if ((i & 1) != 0) {
                renderResult = success.result;
            }
            if ((i & 2) != 0) {
                renderReport = success.report;
            }
            return success.copy(renderResult, renderReport);
        }

        /* renamed from: component1, reason: from getter */
        public final RenderResult getResult() {
            return this.result;
        }

        /* renamed from: component2, reason: from getter */
        public final RenderReport getReport() {
            return this.report;
        }

        public final Success copy(RenderResult result, RenderReport report) {
            Intrinsics.checkNotNullParameter(result, "result");
            Intrinsics.checkNotNullParameter(report, "report");
            return new Success(result, report);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Success)) {
                return false;
            }
            Success success = (Success) other;
            return Intrinsics.areEqual(this.result, success.result) && Intrinsics.areEqual(this.report, success.report);
        }

        public int hashCode() {
            return (this.result.hashCode() * 31) + this.report.hashCode();
        }

        public String toString() {
            return "Success(result=" + this.result + ", report=" + this.report + ")";
        }

        public final RenderResult getResult() {
            return this.result;
        }

        public final RenderReport getReport() {
            return this.report;
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public Success(RenderResult result, RenderReport report) {
            super(null);
            Intrinsics.checkNotNullParameter(result, "result");
            Intrinsics.checkNotNullParameter(report, "report");
            this.result = result;
            this.report = report;
        }
    }

    /* compiled from: RenderContracts.kt */
    @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001B\u000f\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0004\b\u0004\u0010\u0005J\t\u0010\b\u001a\u00020\u0003HÆ\u0003J\u0013\u0010\t\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\n\u001a\u00020\u000b2\b\u0010\f\u001a\u0004\u0018\u00010\rHÖ\u0003J\t\u0010\u000e\u001a\u00020\u000fHÖ\u0001J\t\u0010\u0010\u001a\u00020\u0011HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0006\u0010\u0007¨\u0006\u0012"}, d2 = {"Lcom/vitrinevideo/engine/api/RenderOutcome$Failure;", "Lcom/vitrinevideo/engine/api/RenderOutcome;", "error", "Lcom/vitrinevideo/engine/api/RenderError;", "<init>", "(Lcom/vitrinevideo/engine/api/RenderError;)V", "getError", "()Lcom/vitrinevideo/engine/api/RenderError;", "component1", "copy", "equals", "", "other", "", "hashCode", "", "toString", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    public static final /* data */ class Failure extends RenderOutcome {
        private final RenderError error;

        public static /* synthetic */ Failure copy$default(Failure failure, RenderError renderError, int i, Object obj) {
            if ((i & 1) != 0) {
                renderError = failure.error;
            }
            return failure.copy(renderError);
        }

        /* renamed from: component1, reason: from getter */
        public final RenderError getError() {
            return this.error;
        }

        public final Failure copy(RenderError error) {
            Intrinsics.checkNotNullParameter(error, "error");
            return new Failure(error);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            return (other instanceof Failure) && Intrinsics.areEqual(this.error, ((Failure) other).error);
        }

        public int hashCode() {
            return this.error.hashCode();
        }

        public String toString() {
            return "Failure(error=" + this.error + ")";
        }

        public final RenderError getError() {
            return this.error;
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public Failure(RenderError error) {
            super(null);
            Intrinsics.checkNotNullParameter(error, "error");
            this.error = error;
        }
    }
}
