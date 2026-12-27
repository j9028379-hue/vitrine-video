package com.vitrinevideo.app.camera;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.exifinterface.media.ExifInterface;
import androidx.media3.extractor.metadata.icy.IcyHeaders;
import androidx.media3.extractor.text.ttml.TtmlNode;
import java.util.List;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: RecordingCountdown.kt */
@Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0002\b\u0005\n\u0002\u0010\b\n\u0002\b\u0003\u0018\u0000 \u00192\u00020\u0001:\u0001\u0019B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\f\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005¢\u0006\u0004\b\u0007\u0010\bJ\u0014\u0010\u0010\u001a\u00020\u00112\f\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\u00110\u0005J\u0006\u0010\u0013\u001a\u00020\u0011J&\u0010\u0014\u001a\u00020\u00112\u0006\u0010\u0015\u001a\u00020\f2\u0006\u0010\u0016\u001a\u00020\u00172\f\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\u00110\u0005H\u0002J\b\u0010\u0018\u001a\u00020\fH\u0002R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u000b\u001a\u0004\u0018\u00010\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u0011\u0010\u000e\u001a\u00020\u00068F¢\u0006\u0006\u001a\u0004\b\u000e\u0010\u000f¨\u0006\u001a"}, d2 = {"Lcom/vitrinevideo/app/camera/RecordingCountdown;", "", "host", "Landroid/view/ViewGroup;", "isFrench", "Lkotlin/Function0;", "", "<init>", "(Landroid/view/ViewGroup;Lkotlin/jvm/functions/Function0;)V", "mainHandler", "Landroid/os/Handler;", "overlay", "Landroid/widget/TextView;", "running", "isRunning", "()Z", TtmlNode.START, "", "onFinished", "cancel", "advance", "view", "index", "", "buildOverlay", "Companion", "vitrine-video-app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class RecordingCountdown {
    public static final long FINAL_HOLD_MS = 450;
    public static final long STEP_MS = 700;
    private final ViewGroup host;
    private final Function0<Boolean> isFrench;
    private final Handler mainHandler;
    private TextView overlay;
    private boolean running;
    private static final List<String> SEQUENCE = CollectionsKt.listOf((Object[]) new String[]{ExifInterface.GPS_MEASUREMENT_3D, ExifInterface.GPS_MEASUREMENT_2D, IcyHeaders.REQUEST_HEADER_ENABLE_METADATA_VALUE});

    public RecordingCountdown(ViewGroup host, Function0<Boolean> isFrench) {
        Intrinsics.checkNotNullParameter(host, "host");
        Intrinsics.checkNotNullParameter(isFrench, "isFrench");
        this.host = host;
        this.isFrench = isFrench;
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    /* renamed from: isRunning, reason: from getter */
    public final boolean getRunning() {
        return this.running;
    }

    public final void start(Function0<Unit> onFinished) {
        Intrinsics.checkNotNullParameter(onFinished, "onFinished");
        if (this.running) {
            return;
        }
        this.running = true;
        TextView textViewBuildOverlay = buildOverlay();
        this.overlay = textViewBuildOverlay;
        this.host.addView(textViewBuildOverlay);
        advance(textViewBuildOverlay, 0, onFinished);
    }

    public final void cancel() {
        this.mainHandler.removeCallbacksAndMessages(null);
        TextView textView = this.overlay;
        if (textView != null) {
            this.host.removeView(textView);
        }
        this.overlay = null;
        this.running = false;
    }

    private final void advance(final TextView view, final int index, final Function0<Unit> onFinished) {
        List<String> list = SEQUENCE;
        if (index < list.size()) {
            view.setText(list.get(index));
            this.mainHandler.postDelayed(new Runnable() { // from class: com.vitrinevideo.app.camera.RecordingCountdown$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    RecordingCountdown.advance$lambda$1(this.f$0, view, index, onFinished);
                }
            }, 700L);
        } else {
            view.setText(this.isFrench.invoke().booleanValue() ? "ON FILME !" : "WE'RE FILMING!");
            this.mainHandler.postDelayed(new Runnable() { // from class: com.vitrinevideo.app.camera.RecordingCountdown$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    RecordingCountdown.advance$lambda$2(this.f$0, view, onFinished);
                }
            }, 450L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void advance$lambda$1(RecordingCountdown recordingCountdown, TextView textView, int i, Function0 function0) {
        recordingCountdown.advance(textView, i + 1, function0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void advance$lambda$2(RecordingCountdown recordingCountdown, TextView textView, Function0 function0) {
        recordingCountdown.host.removeView(textView);
        recordingCountdown.overlay = null;
        recordingCountdown.running = false;
        function0.invoke();
    }

    private final TextView buildOverlay() {
        float f = this.host.getResources().getDisplayMetrics().density;
        TextView textView = new TextView(this.host.getContext());
        textView.setText((CharSequence) CollectionsKt.first((List) SEQUENCE));
        textView.setTextColor(-1);
        textView.setTypeface(Typeface.DEFAULT, 1);
        textView.setTextSize(2, 76.0f);
        textView.setGravity(17);
        textView.setLetterSpacing(0.04f);
        textView.setShadowLayer(6.0f * f, 0.0f, f * 2.0f, Color.argb(120, 0, 0, 0));
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(Color.argb(140, 10, 21, 80));
        textView.setBackground(gradientDrawable);
        textView.setClickable(false);
        textView.setFocusable(false);
        textView.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        return textView;
    }
}
