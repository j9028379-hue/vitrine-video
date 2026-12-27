package com.vitrinevideo.engine.preview;

import android.net.Uri;
import androidx.camera.video.AudioStats;
import androidx.media3.common.MediaItem;
import com.vitrinevideo.engine.capture.SceneCaptureDescriptor;
import com.vitrinevideo.engine.interpreter.CutSegmentSpec;
import com.vitrinevideo.engine.interpreter.RenderPlan;
import com.vitrinevideo.engine.interpreter.SceneSpec;
import com.vitrinevideo.engine.timeline.TimelineEngine;
import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;

/* compiled from: VitrinePreviewController.kt */
@Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010$\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\bÆ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J(\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u00052\u0006\u0010\u0007\u001a\u00020\b2\u0012\u0010\t\u001a\u000e\u0012\u0004\u0012\u00020\u000b\u0012\u0004\u0012\u00020\f0\nJ\u000e\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u0006¨\u0006\u0010"}, d2 = {"Lcom/vitrinevideo/engine/preview/PreviewTimelineMapper;", "", "<init>", "()V", "buildShotSpecs", "", "Lcom/vitrinevideo/engine/preview/PreviewShotItemSpec;", "plan", "Lcom/vitrinevideo/engine/interpreter/RenderPlan;", "capturesByScene", "", "", "Lcom/vitrinevideo/engine/capture/SceneCaptureDescriptor;", "toMediaItem", "Landroidx/media3/common/MediaItem;", "spec", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class PreviewTimelineMapper {
    public static final PreviewTimelineMapper INSTANCE = new PreviewTimelineMapper();

    private PreviewTimelineMapper() {
    }

    public final List<PreviewShotItemSpec> buildShotSpecs(RenderPlan plan, Map<String, SceneCaptureDescriptor> capturesByScene) {
        Intrinsics.checkNotNullParameter(plan, "plan");
        Intrinsics.checkNotNullParameter(capturesByScene, "capturesByScene");
        TimelineEngine timelineEngine = new TimelineEngine(plan);
        List<SceneSpec> scenes = plan.getScenes();
        ArrayList arrayList = new ArrayList();
        Iterator it = scenes.iterator();
        while (it.hasNext()) {
            SceneSpec sceneSpec = (SceneSpec) it.next();
            SceneCaptureDescriptor sceneCaptureDescriptor = capturesByScene.get(sceneSpec.getId());
            if (sceneCaptureDescriptor == null) {
                throw new IllegalArgumentException("Capture manquante pour la scène " + sceneSpec.getId());
            }
            File file = new File(sceneCaptureDescriptor.getLocalVideoPath());
            List<CutSegmentSpec> listListOf = sceneSpec.getShots().isEmpty() ? CollectionsKt.listOf(new CutSegmentSpec(sceneSpec.getId() + "_P1", sceneSpec.getId(), 0, sceneSpec.getEndFrameExcluded() - sceneSpec.getStartFrame(), sceneSpec.getStartFrame(), sceneSpec.getEndFrameExcluded(), 0, AudioStats.AUDIO_AMPLITUDE_NONE, null, null, null, null, AudioStats.AUDIO_AMPLITUDE_NONE, 8128, null)) : sceneSpec.getShots();
            long j = 0;
            long durationUs = sceneCaptureDescriptor.getDurationUs() > 0 ? sceneCaptureDescriptor.getDurationUs() / 1000 : Long.MAX_VALUE;
            List<CutSegmentSpec> list = listListOf;
            ArrayList arrayList2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(list, 10));
            for (CutSegmentSpec cutSegmentSpec : list) {
                long jFrameToUs = timelineEngine.frameToUs(cutSegmentSpec.getOutEndFrameExcluded()) - timelineEngine.frameToUs(cutSegmentSpec.getOutStartFrame());
                long jCoerceAtLeast = RangesKt.coerceAtLeast(timelineEngine.frameToUs(cutSegmentSpec.getSourceInFrame()) / 1000, j);
                long j2 = jCoerceAtLeast + 1;
                arrayList2.add(new PreviewShotItemSpec(cutSegmentSpec.getShotId(), sceneSpec.getId(), file, jCoerceAtLeast, RangesKt.coerceAtLeast(Math.min(RangesKt.coerceAtLeast(timelineEngine.frameToUs(cutSegmentSpec.getSourceOutFrame()) / 1000, j2), durationUs), j2), jFrameToUs, cutSegmentSpec.getOutStartFrame(), cutSegmentSpec.getOutEndFrameExcluded()));
                it = it;
                j = 0;
                file = file;
                durationUs = durationUs;
            }
            CollectionsKt.addAll(arrayList, arrayList2);
        }
        return arrayList;
    }

    public final MediaItem toMediaItem(PreviewShotItemSpec spec) {
        Intrinsics.checkNotNullParameter(spec, "spec");
        MediaItem mediaItemBuild = new MediaItem.Builder().setMediaId(spec.getShotId()).setUri(Uri.fromFile(spec.getVideoFile())).setClippingConfiguration(new MediaItem.ClippingConfiguration.Builder().setStartPositionMs(spec.getClipStartMs()).setEndPositionMs(spec.getClipEndMs()).build()).build();
        Intrinsics.checkNotNullExpressionValue(mediaItemBuild, "build(...)");
        return mediaItemBuild;
    }
}
