package com.vitrinevideo.engine.api;

import androidx.core.app.NotificationCompat;
import com.vitrinevideo.engine.api.RenderOutcome;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: RenderContracts.kt */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\bf\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H\u0016J\u0010\u0010\u0006\u001a\u00020\u00032\u0006\u0010\u0007\u001a\u00020\bH\u0016J\u0010\u0010\t\u001a\u00020\u00032\u0006\u0010\n\u001a\u00020\u000bH\u0016¨\u0006\f"}, d2 = {"Lcom/vitrinevideo/engine/api/RenderListener;", "", "onProgress", "", NotificationCompat.CATEGORY_PROGRESS, "Lcom/vitrinevideo/engine/api/RenderProgress;", "onCompleted", "result", "Lcom/vitrinevideo/engine/api/RenderOutcome$Success;", "onFailed", "error", "Lcom/vitrinevideo/engine/api/RenderOutcome$Failure;", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public interface RenderListener {

    /* compiled from: RenderContracts.kt */
    @Metadata(k = 3, mv = {2, 0, 0}, xi = 48)
    public static final class DefaultImpls {
        public static void onCompleted(RenderListener renderListener, RenderOutcome.Success result) {
            Intrinsics.checkNotNullParameter(result, "result");
        }

        public static void onFailed(RenderListener renderListener, RenderOutcome.Failure error) {
            Intrinsics.checkNotNullParameter(error, "error");
        }

        public static void onProgress(RenderListener renderListener, RenderProgress progress) {
            Intrinsics.checkNotNullParameter(progress, "progress");
        }
    }

    void onCompleted(RenderOutcome.Success result);

    void onFailed(RenderOutcome.Failure error);

    void onProgress(RenderProgress progress);
}
