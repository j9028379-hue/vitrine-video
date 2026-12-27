package com.vitrinevideo.engine.capture;

import com.vitrinevideo.engine.interpreter.CutSegmentSpec;
import com.vitrinevideo.engine.interpreter.SceneSpec;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;

/* compiled from: SceneCaptureValidator.kt */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\t\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\bÆ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u000e\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\tJ\u0016\u0010\n\u001a\u00020\u00052\u0006\u0010\b\u001a\u00020\t2\u0006\u0010\u000b\u001a\u00020\u0007J\u000e\u0010\f\u001a\u00020\r2\u0006\u0010\b\u001a\u00020\tR\u000e\u0010\u0004\u001a\u00020\u0005X\u0086T¢\u0006\u0002\n\u0000¨\u0006\u000e"}, d2 = {"Lcom/vitrinevideo/engine/capture/CaptureDurationPolicy;", "", "<init>", "()V", "DURATION_TOLERANCE_US", "", "requiredSourceFrames", "", "scene", "Lcom/vitrinevideo/engine/interpreter/SceneSpec;", "requiredDurationUs", "fps", "allowsFrozenTail", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class CaptureDurationPolicy {
    public static final long DURATION_TOLERANCE_US = 150000;
    public static final CaptureDurationPolicy INSTANCE = new CaptureDurationPolicy();

    private CaptureDurationPolicy() {
    }

    public final int requiredSourceFrames(SceneSpec scene) {
        Intrinsics.checkNotNullParameter(scene, "scene");
        if (scene.getShots().isEmpty()) {
            return scene.getEndFrameExcluded() - scene.getStartFrame();
        }
        Iterator<T> it = scene.getShots().iterator();
        if (!it.hasNext()) {
            throw new NoSuchElementException();
        }
        int sourceOutFrame = ((CutSegmentSpec) it.next()).getSourceOutFrame();
        while (it.hasNext()) {
            int sourceOutFrame2 = ((CutSegmentSpec) it.next()).getSourceOutFrame();
            if (sourceOutFrame < sourceOutFrame2) {
                sourceOutFrame = sourceOutFrame2;
            }
        }
        Iterator<T> it2 = scene.getShots().iterator();
        if (!it2.hasNext()) {
            throw new NoSuchElementException();
        }
        int sourceInFrame = ((CutSegmentSpec) it2.next()).getSourceInFrame();
        while (it2.hasNext()) {
            int sourceInFrame2 = ((CutSegmentSpec) it2.next()).getSourceInFrame();
            if (sourceInFrame > sourceInFrame2) {
                sourceInFrame = sourceInFrame2;
            }
        }
        return Math.max(0, sourceOutFrame - sourceInFrame);
    }

    public final long requiredDurationUs(SceneSpec scene, int fps) {
        Intrinsics.checkNotNullParameter(scene, "scene");
        Long minCaptureDurationUs = scene.getMinCaptureDurationUs();
        return minCaptureDurationUs != null ? minCaptureDurationUs.longValue() : (requiredSourceFrames(scene) * 1000000) / RangesKt.coerceAtLeast(fps, 1);
    }

    public final boolean allowsFrozenTail(SceneSpec scene) {
        Intrinsics.checkNotNullParameter(scene, "scene");
        List<CutSegmentSpec> shots = scene.getShots();
        if ((shots instanceof Collection) && shots.isEmpty()) {
            return false;
        }
        Iterator<T> it = shots.iterator();
        while (it.hasNext()) {
            if (((CutSegmentSpec) it.next()).getFreezeTailFrames() > 0) {
                return true;
            }
        }
        return false;
    }
}
