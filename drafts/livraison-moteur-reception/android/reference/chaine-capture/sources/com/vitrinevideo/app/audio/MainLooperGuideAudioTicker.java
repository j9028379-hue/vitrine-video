package com.vitrinevideo.app.audio;

import android.os.Handler;
import android.os.Looper;
import androidx.media3.extractor.text.ttml.TtmlNode;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: GuideAudioPlayer.kt */
@Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\u0011\u0012\b\b\u0002\u0010\u0002\u001a\u00020\u0003¢\u0006\u0004\b\u0004\u0010\u0005J\u001e\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000b2\f\u0010\f\u001a\b\u0012\u0004\u0012\u00020\t0\rH\u0016J\b\u0010\u000e\u001a\u00020\tH\u0016R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0006\u001a\u0004\u0018\u00010\u0007X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u000f"}, d2 = {"Lcom/vitrinevideo/app/audio/MainLooperGuideAudioTicker;", "Lcom/vitrinevideo/app/audio/GuideAudioTicker;", "handler", "Landroid/os/Handler;", "<init>", "(Landroid/os/Handler;)V", "runnable", "Ljava/lang/Runnable;", TtmlNode.START, "", "intervalMs", "", "onTick", "Lkotlin/Function0;", "stop", "vitrine-video-app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class MainLooperGuideAudioTicker implements GuideAudioTicker {
    private final Handler handler;
    private Runnable runnable;

    /* JADX WARN: Multi-variable type inference failed */
    public MainLooperGuideAudioTicker() {
        this(null, 1, 0 == true ? 1 : 0);
    }

    public MainLooperGuideAudioTicker(Handler handler) {
        Intrinsics.checkNotNullParameter(handler, "handler");
        this.handler = handler;
    }

    public /* synthetic */ MainLooperGuideAudioTicker(Handler handler, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this((i & 1) != 0 ? new Handler(Looper.getMainLooper()) : handler);
    }

    @Override // com.vitrinevideo.app.audio.GuideAudioTicker
    public void start(final long intervalMs, final Function0<Unit> onTick) {
        Intrinsics.checkNotNullParameter(onTick, "onTick");
        stop();
        Runnable runnable = new Runnable() { // from class: com.vitrinevideo.app.audio.MainLooperGuideAudioTicker$start$task$1
            @Override // java.lang.Runnable
            public void run() {
                onTick.invoke();
                if (this.runnable == this) {
                    this.handler.postDelayed(this, intervalMs);
                }
            }
        };
        this.runnable = runnable;
        this.handler.postDelayed(runnable, intervalMs);
    }

    @Override // com.vitrinevideo.app.audio.GuideAudioTicker
    public void stop() {
        Runnable runnable = this.runnable;
        if (runnable != null) {
            this.handler.removeCallbacks(runnable);
        }
        this.runnable = null;
    }
}
