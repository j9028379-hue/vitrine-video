package com.vitrinevideo.engine.graphics;

import androidx.camera.video.AudioStats;
import com.vitrinevideo.engine.interpreter.TextEntryAnim;
import com.vitrinevideo.engine.interpreter.TextOverlaySpec;
import com.vitrinevideo.engine.interpreter.TextWindowSpec;
import com.vitrinevideo.engine.interpreter.WaveKeyframe;
import com.vitrinevideo.engine.interpreter.WaveSpec;
import java.util.List;
import kotlin.Metadata;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;

/* compiled from: WaveCurveEvaluator.kt */
@Metadata(d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0006\n\u0000\n\u0002\u0010\u0007\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0006\bÆ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u001c\u0010\u0004\u001a\u00020\u00052\f\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\b0\u00072\u0006\u0010\t\u001a\u00020\nJ\u001e\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\u0012J>\u0010\u0013\u001a\u00020\u00052\u0006\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u00122\u0006\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0017\u001a\u00020\u00122\u0006\u0010\u0018\u001a\u00020\u00122\u0006\u0010\u0019\u001a\u00020\f2\u0006\u0010\u001a\u001a\u00020\n¨\u0006\u001b"}, d2 = {"Lcom/vitrinevideo/engine/graphics/WaveCurveEvaluator;", "", "<init>", "()V", "interpolateWave", "Lcom/vitrinevideo/engine/graphics/CharTransform;", "keyframes", "", "Lcom/vitrinevideo/engine/interpreter/WaveKeyframe;", "ageRefFrames", "", "evaluateLineAlpha", "", "window", "Lcom/vitrinevideo/engine/interpreter/TextWindowSpec;", "spec", "Lcom/vitrinevideo/engine/interpreter/TextOverlaySpec;", "frame", "", "evaluateCharTransform", "wave", "Lcom/vitrinevideo/engine/interpreter/WaveSpec;", "startFrame", "lineIndex", "nonSpaceCharIndexBefore", "fontSizePx", "emRefPx", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class WaveCurveEvaluator {
    public static final WaveCurveEvaluator INSTANCE = new WaveCurveEvaluator();

    /* compiled from: WaveCurveEvaluator.kt */
    @Metadata(k = 3, mv = {2, 0, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[TextEntryAnim.values().length];
            try {
                iArr[TextEntryAnim.COUPE.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                iArr[TextEntryAnim.FONDU.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                iArr[TextEntryAnim.SLIDE_POP.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                iArr[TextEntryAnim.VAGUE.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                iArr[TextEntryAnim.PLUME.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                iArr[TextEntryAnim.VAGUE_REVEAL.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                iArr[TextEntryAnim.LEVER.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    private WaveCurveEvaluator() {
    }

    public final CharTransform interpolateWave(List<WaveKeyframe> keyframes, double ageRefFrames) {
        Intrinsics.checkNotNullParameter(keyframes, "keyframes");
        if (keyframes.isEmpty()) {
            return new CharTransform(0.0f, 0.0f, 0.0f, 1.0f, 1.0f);
        }
        if (ageRefFrames < AudioStats.AUDIO_AMPLITUDE_NONE) {
            return new CharTransform(0.0f, 0.0f, 0.0f, 0.0f, 0.0f);
        }
        WaveKeyframe waveKeyframe = (WaveKeyframe) CollectionsKt.last((List) keyframes);
        if (ageRefFrames >= waveKeyframe.getAgeRefFrames()) {
            return new CharTransform((float) waveKeyframe.getDxPx(), (float) waveKeyframe.getDyPx(), (float) waveKeyframe.getRotationDeg(), (float) waveKeyframe.getScale(), 1.0f);
        }
        int size = keyframes.size() - 1;
        int i = 0;
        while (i < size) {
            WaveKeyframe waveKeyframe2 = keyframes.get(i);
            i++;
            WaveKeyframe waveKeyframe3 = keyframes.get(i);
            if (ageRefFrames >= waveKeyframe2.getAgeRefFrames() && ageRefFrames <= waveKeyframe3.getAgeRefFrames()) {
                double ageRefFrames2 = (ageRefFrames - waveKeyframe2.getAgeRefFrames()) / Math.max(1.0E-6d, waveKeyframe3.getAgeRefFrames() - waveKeyframe2.getAgeRefFrames());
                return new CharTransform((float) (waveKeyframe2.getDxPx() + ((waveKeyframe3.getDxPx() - waveKeyframe2.getDxPx()) * ageRefFrames2)), (float) (waveKeyframe2.getDyPx() + ((waveKeyframe3.getDyPx() - waveKeyframe2.getDyPx()) * ageRefFrames2)), (float) (waveKeyframe2.getRotationDeg() + ((waveKeyframe3.getRotationDeg() - waveKeyframe2.getRotationDeg()) * ageRefFrames2)), (float) (waveKeyframe2.getScale() + ((waveKeyframe3.getScale() - waveKeyframe2.getScale()) * ageRefFrames2)), 1.0f);
            }
        }
        return new CharTransform(0.0f, 0.0f, 0.0f, 1.0f, 1.0f);
    }

    public final float evaluateLineAlpha(TextWindowSpec window, TextOverlaySpec spec, int frame) {
        float fMin;
        Intrinsics.checkNotNullParameter(window, "window");
        Intrinsics.checkNotNullParameter(spec, "spec");
        if (frame < window.getStartFrame() || frame >= window.getEndFrameExcluded()) {
            return 0.0f;
        }
        switch (WhenMappings.$EnumSwitchMapping$0[window.getEntryAnim().ordinal()]) {
            case 1:
            case 4:
            case 5:
            case 6:
                fMin = 1.0f;
                break;
            case 2:
                fMin = Math.min(1.0f, (frame - window.getStartFrame()) / Math.max(1, spec.getFadeFrames()));
                break;
            case 3:
                fMin = Math.min(1.0f, (frame - window.getStartFrame()) / Math.max(1, spec.getFadeFrames()));
                break;
            case 7:
                float fMin2 = Math.min(1.0f, (frame - window.getStartFrame()) / Math.max(1, window.getEnterFrames() != null ? r6.intValue() : 1));
                float f = 1.0f - fMin2;
                fMin = (1.0f - ((f * f) * f)) * fMin2;
                break;
            default:
                throw new NoWhenBranchMatchedException();
        }
        if (window.getExitFadeFrames() > 0) {
            fMin = Math.min(fMin, (window.getEndFrameExcluded() - frame) / window.getExitFadeFrames());
        }
        return RangesKt.coerceIn(fMin, 0.0f, 1.0f);
    }

    public final CharTransform evaluateCharTransform(WaveSpec wave, int startFrame, int frame, int lineIndex, int nonSpaceCharIndexBefore, float fontSizePx, double emRefPx) {
        Intrinsics.checkNotNullParameter(wave, "wave");
        float fMax = (float) (fontSizePx / Math.max(1.0d, emRefPx));
        CharTransform charTransformInterpolateWave = interpolateWave(wave.getKeyframes(), ((frame - startFrame) / Math.max(0.01d, wave.getTimeAdaptation())) - ((nonSpaceCharIndexBefore * wave.getCharIntervalRefFrames()) + (lineIndex * wave.getLinePauseRefFrames())));
        return new CharTransform(charTransformInterpolateWave.getDxPx() * fMax, charTransformInterpolateWave.getDyPx() * fMax, charTransformInterpolateWave.getRotationDeg(), charTransformInterpolateWave.getScale(), charTransformInterpolateWave.getAlpha());
    }
}
