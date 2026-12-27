package com.vitrinevideo.app;

import android.content.Context;
import android.util.Log;
import android.webkit.WebView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.core.app.NotificationCompat;
import com.vitrinevideo.app.flow.SessionLifecycleManager;
import com.vitrinevideo.app.flow.TemplatePackageRepository;
import com.vitrinevideo.engine.api.RenderListener;
import com.vitrinevideo.engine.api.RenderOutcome;
import com.vitrinevideo.engine.api.RenderProgress;
import java.io.File;
import java.io.IOException;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: MainActivity.kt */
@Metadata(d1 = {"\u0000'\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000*\u0001\u0000\b\n\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H\u0016J\u0010\u0010\u0006\u001a\u00020\u00032\u0006\u0010\u0007\u001a\u00020\bH\u0016J\u0010\u0010\t\u001a\u00020\u00032\u0006\u0010\n\u001a\u00020\u000bH\u0016¨\u0006\f"}, d2 = {"com/vitrinevideo/app/MainActivity$launchRealMontageRender$1$outcome$1", "Lcom/vitrinevideo/engine/api/RenderListener;", "onProgress", "", NotificationCompat.CATEGORY_PROGRESS, "Lcom/vitrinevideo/engine/api/RenderProgress;", "onCompleted", "result", "Lcom/vitrinevideo/engine/api/RenderOutcome$Success;", "onFailed", "error", "Lcom/vitrinevideo/engine/api/RenderOutcome$Failure;", "vitrine-video-app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class MainActivity$launchRealMontageRender$1$outcome$1 implements RenderListener {
    final /* synthetic */ String $renderSessionId;
    final /* synthetic */ MainActivity this$0;

    MainActivity$launchRealMontageRender$1$outcome$1(MainActivity mainActivity, String str) {
        this.this$0 = mainActivity;
        this.$renderSessionId = str;
    }

    @Override // com.vitrinevideo.engine.api.RenderListener
    public void onProgress(final RenderProgress progress) {
        Intrinsics.checkNotNullParameter(progress, "progress");
        Log.d("VitrineRender", progress.getStage() + " " + progress.getPercent() + "% " + progress.getMessage());
        final MainActivity mainActivity = this.this$0;
        mainActivity.runOnUiThread(new Runnable() { // from class: com.vitrinevideo.app.MainActivity$launchRealMontageRender$1$outcome$1$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity$launchRealMontageRender$1$outcome$1.onProgress$lambda$0(mainActivity, progress);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onProgress$lambda$0(MainActivity mainActivity, RenderProgress renderProgress) {
        TextView textView = mainActivity.rndPercentText;
        TextView textView2 = null;
        if (textView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rndPercentText");
            textView = null;
        }
        textView.setText(renderProgress.getPercent() + "%");
        ProgressBar progressBar = mainActivity.rndProgressBar;
        if (progressBar == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rndProgressBar");
            progressBar = null;
        }
        progressBar.setProgress(renderProgress.getPercent());
        TextView textView3 = mainActivity.rndStageText;
        if (textView3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rndStageText");
        } else {
            textView2 = textView3;
        }
        textView2.setText(mainActivity.merchantRenderStage(renderProgress));
    }

    @Override // com.vitrinevideo.engine.api.RenderListener
    public void onCompleted(final RenderOutcome.Success result) throws IOException {
        Intrinsics.checkNotNullParameter(result, "result");
        final File file = new File(result.getResult().getOutputPath());
        TemplatePackageRepository templatePackageRepository = TemplatePackageRepository.INSTANCE;
        Context applicationContext = this.this$0.getApplicationContext();
        Intrinsics.checkNotNullExpressionValue(applicationContext, "getApplicationContext(...)");
        String str = this.$renderSessionId;
        SessionLifecycleManager sessionLifecycleManager = this.this$0.sessionManager;
        SessionLifecycleManager sessionLifecycleManager2 = null;
        if (sessionLifecycleManager == null) {
            Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
            sessionLifecycleManager = null;
        }
        final String strPublishFinalVideo = templatePackageRepository.publishFinalVideo(applicationContext, file, str, sessionLifecycleManager.getTemplateId());
        this.this$0.lastRenderedMp4 = file;
        this.this$0.lastPublishedLocation = strPublishFinalVideo;
        SessionLifecycleManager sessionLifecycleManager3 = this.this$0.sessionManager;
        if (sessionLifecycleManager3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
        } else {
            sessionLifecycleManager2 = sessionLifecycleManager3;
        }
        sessionLifecycleManager2.onRenderSucceededAndVerified(file, strPublishFinalVideo);
        final MainActivity mainActivity = this.this$0;
        mainActivity.runOnUiThread(new Runnable() { // from class: com.vitrinevideo.app.MainActivity$launchRealMontageRender$1$outcome$1$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity$launchRealMontageRender$1$outcome$1.onCompleted$lambda$1(mainActivity, result, file, strPublishFinalVideo);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCompleted$lambda$1(MainActivity mainActivity, RenderOutcome.Success success, File file, String str) {
        WebView webView = mainActivity.webView;
        if (webView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("webView");
            webView = null;
        }
        webView.evaluateJavascript("window.VitrineNativeCallback && window.VitrineNativeCallback.resetSessionToBlank('s-intro');", null);
        mainActivity.showFinalPlayer(success, file, str);
    }

    @Override // com.vitrinevideo.engine.api.RenderListener
    public void onFailed(final RenderOutcome.Failure error) {
        Intrinsics.checkNotNullParameter(error, "error");
        SessionLifecycleManager sessionLifecycleManager = this.this$0.sessionManager;
        if (sessionLifecycleManager == null) {
            Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
            sessionLifecycleManager = null;
        }
        sessionLifecycleManager.onRenderFailed();
        final MainActivity mainActivity = this.this$0;
        mainActivity.runOnUiThread(new Runnable() { // from class: com.vitrinevideo.app.MainActivity$launchRealMontageRender$1$outcome$1$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity$launchRealMontageRender$1$outcome$1.onFailed$lambda$2(error, mainActivity);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onFailed$lambda$2(RenderOutcome.Failure failure, MainActivity mainActivity) {
        Log.e("VitrineRender", "[" + failure.getError().getStage() + "/" + failure.getError().getCode() + "] " + failure.getError().getMessage());
        mainActivity.showRenderError(failure.getError().getMessage());
    }
}
