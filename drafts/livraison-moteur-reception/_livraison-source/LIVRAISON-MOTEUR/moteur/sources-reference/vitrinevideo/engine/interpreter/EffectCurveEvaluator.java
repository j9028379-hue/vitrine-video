package com.vitrinevideo.engine.interpreter;

import androidx.camera.video.AudioStats;
import androidx.core.app.NotificationCompat;
import androidx.media3.extractor.text.ttml.TtmlNode;
import java.util.List;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;

/* compiled from: EffectCurveEvaluator.kt */
@Metadata(d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\u0006\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u000b\n\u0002\u0018\u0002\n\u0002\b\u0002\bÆ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u001c\u0010\u0004\u001a\u00020\u00052\f\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\b0\u00072\u0006\u0010\t\u001a\u00020\nJ4\u0010\u000b\u001a\u00020\u00052\u0014\u0010\f\u001a\u0010\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u0005\u0018\u00010\r2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000e\u001a\u00020\n2\u0006\u0010\u000f\u001a\u00020\nJ&\u0010\u0010\u001a\u00020\u00052\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000e\u001a\u00020\n2\u0006\u0010\u000f\u001a\u00020\n2\u0006\u0010\u0011\u001a\u00020\nJX\u0010\u0012\u001a\u0010\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u0005\u0018\u00010\r2\u0014\u0010\u0013\u001a\u0010\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u0005\u0018\u00010\r2\u0014\u0010\u0014\u001a\u0010\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u0005\u0018\u00010\r2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u0015\u001a\u00020\n2\u0006\u0010\u0016\u001a\u00020\nJ\u001c\u0010\u0017\u001a\u00020\u00052\f\u0010\u0018\u001a\b\u0012\u0004\u0012\u00020\u00190\u00072\u0006\u0010\u001a\u001a\u00020\u0005¨\u0006\u001b"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/EffectCurveEvaluator;", "", "<init>", "()V", "valueAt", "", "frames", "", "Lcom/vitrinevideo/engine/interpreter/EffectKeyframe;", "frame", "", "rampAt", "zoom", "Lkotlin/Pair;", "startFrame", "endFrameExcluded", "visibilityAt", "rampFrames", "pairAt", TtmlNode.START, TtmlNode.END, "fromFrame", "toFrameExcluded", "viewportCxAt", "keys", "Lcom/vitrinevideo/engine/interpreter/ViewportKeyframe;", NotificationCompat.CATEGORY_PROGRESS, "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class EffectCurveEvaluator {
    public static final EffectCurveEvaluator INSTANCE = new EffectCurveEvaluator();

    private EffectCurveEvaluator() {
    }

    public final double valueAt(List<EffectKeyframe> frames, int frame) {
        Intrinsics.checkNotNullParameter(frames, "frames");
        if (frames.isEmpty()) {
            return AudioStats.AUDIO_AMPLITUDE_NONE;
        }
        if (frame <= ((EffectKeyframe) CollectionsKt.first((List) frames)).getFrame()) {
            return ((EffectKeyframe) CollectionsKt.first((List) frames)).getValue();
        }
        if (frame >= ((EffectKeyframe) CollectionsKt.last((List) frames)).getFrame()) {
            return ((EffectKeyframe) CollectionsKt.last((List) frames)).getValue();
        }
        int size = frames.size();
        for (int i = 1; i < size; i++) {
            EffectKeyframe effectKeyframe = frames.get(i - 1);
            EffectKeyframe effectKeyframe2 = frames.get(i);
            int frame2 = effectKeyframe.getFrame();
            if (frame <= effectKeyframe2.getFrame() && frame2 <= frame) {
                return effectKeyframe.getValue() + ((effectKeyframe2.getValue() - effectKeyframe.getValue()) * ((frame - effectKeyframe.getFrame()) / Math.max(1, effectKeyframe2.getFrame() - effectKeyframe.getFrame())));
            }
        }
        return ((EffectKeyframe) CollectionsKt.last((List) frames)).getValue();
    }

    public final double rampAt(Pair<Double, Double> zoom, int frame, int startFrame, int endFrameExcluded) {
        if (zoom == null) {
            return 1.0d;
        }
        return zoom.getFirst().doubleValue() + ((zoom.getSecond().doubleValue() - zoom.getFirst().doubleValue()) * RangesKt.coerceIn((frame - startFrame) / Math.max(1, (endFrameExcluded - startFrame) - 1), AudioStats.AUDIO_AMPLITUDE_NONE, 1.0d));
    }

    public final double visibilityAt(int frame, int startFrame, int endFrameExcluded, int rampFrames) {
        if (rampFrames <= 0) {
            return 1.0d;
        }
        double d = rampFrames;
        return Math.max(AudioStats.AUDIO_AMPLITUDE_NONE, Math.min(1.0d, Math.min((frame - startFrame) / d, ((endFrameExcluded - 1) - frame) / d)));
    }

    public final Pair<Double, Double> pairAt(Pair<Double, Double> start, Pair<Double, Double> end, int frame, int fromFrame, int toFrameExcluded) {
        if (start == null || end == null) {
            return start == null ? end : start;
        }
        double dCoerceIn = RangesKt.coerceIn((frame - fromFrame) / Math.max(1, (toFrameExcluded - fromFrame) - 1), AudioStats.AUDIO_AMPLITUDE_NONE, 1.0d);
        return TuplesKt.to(Double.valueOf(start.getFirst().doubleValue() + ((end.getFirst().doubleValue() - start.getFirst().doubleValue()) * dCoerceIn)), Double.valueOf(start.getSecond().doubleValue() + ((end.getSecond().doubleValue() - start.getSecond().doubleValue()) * dCoerceIn)));
    }

    public final double viewportCxAt(List<ViewportKeyframe> keys, double progress) {
        Intrinsics.checkNotNullParameter(keys, "keys");
        if (keys.isEmpty()) {
            return 0.5d;
        }
        if (progress <= ((ViewportKeyframe) CollectionsKt.first((List) keys)).getProgress()) {
            return ((ViewportKeyframe) CollectionsKt.first((List) keys)).getCx();
        }
        if (progress >= ((ViewportKeyframe) CollectionsKt.last((List) keys)).getProgress()) {
            return ((ViewportKeyframe) CollectionsKt.last((List) keys)).getCx();
        }
        int size = keys.size();
        for (int i = 1; i < size; i++) {
            ViewportKeyframe viewportKeyframe = keys.get(i - 1);
            ViewportKeyframe viewportKeyframe2 = keys.get(i);
            double progress2 = viewportKeyframe.getProgress();
            if (progress <= viewportKeyframe2.getProgress() && progress2 <= progress) {
                double progress3 = viewportKeyframe2.getProgress() - viewportKeyframe.getProgress();
                return viewportKeyframe.getCx() + ((viewportKeyframe2.getCx() - viewportKeyframe.getCx()) * (progress3 <= AudioStats.AUDIO_AMPLITUDE_NONE ? 1.0d : (progress - viewportKeyframe.getProgress()) / progress3));
            }
        }
        return ((ViewportKeyframe) CollectionsKt.last((List) keys)).getCx();
    }
}
