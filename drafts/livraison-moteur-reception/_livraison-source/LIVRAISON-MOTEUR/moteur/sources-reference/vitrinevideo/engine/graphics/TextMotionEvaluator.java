package com.vitrinevideo.engine.graphics;

import androidx.camera.video.AudioStats;
import com.vitrinevideo.engine.interpreter.TextMotionGroupSpec;
import java.util.Set;
import kotlin.Metadata;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;

/* compiled from: TextMotionEvaluator.kt */
@Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\"\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0002\bÆ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u001e\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\fJ(\u0010\u000e\u001a\u0004\u0018\u00010\u000f2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\u0010\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\fJ\u000e\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u0012R\u0014\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0014"}, d2 = {"Lcom/vitrinevideo/engine/graphics/TextMotionEvaluator;", "", "<init>", "()V", "SUPPORTED_SOURCE_MOTIONS", "", "", "needsFrameUpdate", "", "group", "Lcom/vitrinevideo/engine/interpreter/TextMotionGroupSpec;", "frame", "", "totalFrames", "evaluate", "Lcom/vitrinevideo/engine/graphics/TextMotionFrame;", "canvasWidth", "smooth", "", "value", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class TextMotionEvaluator {
    public static final TextMotionEvaluator INSTANCE = new TextMotionEvaluator();
    private static final Set<String> SUPPORTED_SOURCE_MOTIONS = SetsKt.setOf((Object[]) new String[]{"left_to_right_mask_plus_soft_rise", "split_reveal_with_price_settle", "center_bloom_and_signature", "sequential_identity_contact_lockup", "horizontal_mask_reveal"});

    private TextMotionEvaluator() {
    }

    public final boolean needsFrameUpdate(TextMotionGroupSpec group, int frame, int totalFrames) {
        Intrinsics.checkNotNullParameter(group, "group");
        return frame < group.getRevealEndFrame() || (group.getEndFrameExcluded() != totalFrames && frame >= group.getEndFrameExcluded() + (-18));
    }

    public final TextMotionFrame evaluate(TextMotionGroupSpec group, int frame, int canvasWidth, int totalFrames) {
        Intrinsics.checkNotNullParameter(group, "group");
        if (!SUPPORTED_SOURCE_MOTIONS.contains(group.getMotionName())) {
            throw new IllegalArgumentException(("Unsupported RESTAURATION-T3 source motion: " + group.getMotionName()).toString());
        }
        if (group.getRisePx() < AudioStats.AUDIO_AMPLITUDE_NONE || group.getPriceRisePx() < AudioStats.AUDIO_AMPLITUDE_NONE) {
            throw new IllegalArgumentException(("Negative source motion geometry for " + group.getId()).toString());
        }
        if (frame < group.getStartFrame() || frame >= group.getEndFrameExcluded()) {
            return null;
        }
        float fSmooth = smooth(RangesKt.coerceIn(((frame - group.getStartFrame()) + 1) / Math.max(1, group.getRevealEndFrame() - group.getStartFrame()), 0.0f, 1.0f));
        return new TextMotionFrame(fSmooth, RangesKt.coerceIn(((group.getEndFrameExcluded() != totalFrames && frame >= group.getEndFrameExcluded() + (-18)) ? smooth(RangesKt.coerceIn((group.getEndFrameExcluded() - frame) / 18.0f, 0.0f, 1.0f)) : 1.0f) * fSmooth, 0.0f, 1.0f), (float) Math.rint((1.0f - fSmooth) * group.getRisePx()), Intrinsics.areEqual(group.getMotionName(), "split_reveal_with_price_settle") ? (int) ((1.0f - fSmooth) * group.getPriceRisePx()) : 0.0f, (float) Math.rint(canvasWidth * fSmooth));
    }

    public final float smooth(float value) {
        float fCoerceIn = RangesKt.coerceIn(value, 0.0f, 1.0f);
        return fCoerceIn * fCoerceIn * (3.0f - (fCoerceIn * 2.0f));
    }
}
