package com.vitrinevideo.engine.preview;

import android.content.Context;
import android.view.SurfaceView;
import androidx.media3.common.Effect;
import androidx.media3.effect.OverlayEffect;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.extractor.ts.PsExtractor;
import com.vitrinevideo.engine.capture.SceneCaptureDescriptor;
import com.vitrinevideo.engine.graphics.VitrineBitmapTextOverlay;
import com.vitrinevideo.engine.interpreter.RenderPlan;
import com.vitrinevideo.engine.interpreter.TextOverlaySpec;
import com.vitrinevideo.engine.interpreter.UniversalJsonInterpreter;
import com.vitrinevideo.engine.video.VitrineSceneGlEffect;
import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;

/* compiled from: VitrinePreviewController.kt */
@Metadata(d1 = {"\u0000t\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010$\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0002\n\u0002\b\n\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0007\u0018\u00002\u00020\u0001B\u000f\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0004\b\u0004\u0010\u0005JN\u0010\u0018\u001a\u00020\t2\u0006\u0010\u0019\u001a\u00020\u001a2\u0006\u0010\u001b\u001a\u00020\u001a2\f\u0010\u001c\u001a\b\u0012\u0004\u0012\u00020\u00120\r2\u0012\u0010\u001d\u001a\u000e\u0012\u0004\u0012\u00020\u0011\u0012\u0004\u0012\u00020\u00110\u001e2\n\b\u0002\u0010\u001f\u001a\u0004\u0018\u00010 2\b\b\u0002\u0010!\u001a\u00020\"J\u0010\u0010#\u001a\u00020$2\b\u0010\u001f\u001a\u0004\u0018\u00010 J\u001a\u0010%\u001a\u00020$2\u0012\u0010&\u001a\u000e\u0012\u0004\u0012\u00020\u0011\u0012\u0004\u0012\u00020\u00110\u001eJ\u0016\u0010'\u001a\u00020$2\u0006\u0010(\u001a\u00020\u00112\u0006\u0010)\u001a\u00020\u0012J\u000e\u0010*\u001a\u00020$2\u0006\u0010+\u001a\u00020\u0016J\u0006\u0010,\u001a\u00020$J\u0006\u0010-\u001a\u00020$J\b\u0010.\u001a\u0004\u0018\u00010/J\u0006\u00100\u001a\u00020$R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0006\u001a\u0004\u0018\u00010\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\b\u001a\u0004\u0018\u00010\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u000e0\rX\u0082\u000e¢\u0006\u0002\n\u0000R*\u0010\u000f\u001a\u001e\u0012\u0004\u0012\u00020\u0011\u0012\u0004\u0012\u00020\u00120\u0010j\u000e\u0012\u0004\u0012\u00020\u0011\u0012\u0004\u0012\u00020\u0012`\u0013X\u0082\u0004¢\u0006\u0002\n\u0000R*\u0010\u0014\u001a\u001e\u0012\u0004\u0012\u00020\u0011\u0012\u0004\u0012\u00020\u00110\u0010j\u000e\u0012\u0004\u0012\u00020\u0011\u0012\u0004\u0012\u00020\u0011`\u0013X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u0016X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0017\u001a\u00020\u0016X\u0082\u000e¢\u0006\u0002\n\u0000¨\u00061"}, d2 = {"Lcom/vitrinevideo/engine/preview/VitrinePreviewController;", "", "context", "Landroid/content/Context;", "<init>", "(Landroid/content/Context;)V", "player", "Landroidx/media3/exoplayer/ExoPlayer;", "currentPlan", "Lcom/vitrinevideo/engine/interpreter/RenderPlan;", "currentOverlay", "Lcom/vitrinevideo/engine/graphics/VitrineBitmapTextOverlay;", "currentShots", "", "Lcom/vitrinevideo/engine/preview/PreviewShotItemSpec;", "capturesMap", "Ljava/util/LinkedHashMap;", "", "Lcom/vitrinevideo/engine/capture/SceneCaptureDescriptor;", "Lkotlin/collections/LinkedHashMap;", "currentResponses", "textUpdates", "", "sceneReplacements", "prepare", "partitionJsonFile", "Ljava/io/File;", "resourcesDir", "captures", "initialResponses", "", "surfaceView", "Landroid/view/SurfaceView;", "loopPlayback", "", "attachSurfaceView", "", "updateResponses", "newResponses", "replaceSceneCapture", "sceneId", "newCapture", "seekToFrame", "frameIndex", "play", "pause", "metrics", "Lcom/vitrinevideo/engine/preview/LocalPreviewMetrics;", "release", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class VitrinePreviewController {
    private final LinkedHashMap<String, SceneCaptureDescriptor> capturesMap;
    private final Context context;
    private VitrineBitmapTextOverlay currentOverlay;
    private RenderPlan currentPlan;
    private final LinkedHashMap<String, String> currentResponses;
    private List<PreviewShotItemSpec> currentShots;
    private ExoPlayer player;
    private int sceneReplacements;
    private int textUpdates;

    public VitrinePreviewController(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        this.context = context;
        this.currentShots = CollectionsKt.emptyList();
        this.capturesMap = new LinkedHashMap<>();
        this.currentResponses = new LinkedHashMap<>();
    }

    public static /* synthetic */ RenderPlan prepare$default(VitrinePreviewController vitrinePreviewController, File file, File file2, List list, Map map, SurfaceView surfaceView, boolean z, int i, Object obj) {
        if ((i & 16) != 0) {
            surfaceView = null;
        }
        SurfaceView surfaceView2 = surfaceView;
        if ((i & 32) != 0) {
            z = true;
        }
        return vitrinePreviewController.prepare(file, file2, list, map, surfaceView2, z);
    }

    public final RenderPlan prepare(File partitionJsonFile, File resourcesDir, List<SceneCaptureDescriptor> captures, Map<String, String> initialResponses, SurfaceView surfaceView, boolean loopPlayback) {
        Intrinsics.checkNotNullParameter(partitionJsonFile, "partitionJsonFile");
        Intrinsics.checkNotNullParameter(resourcesDir, "resourcesDir");
        Intrinsics.checkNotNullParameter(captures, "captures");
        Intrinsics.checkNotNullParameter(initialResponses, "initialResponses");
        release();
        RenderPlan partition$default = UniversalJsonInterpreter.parsePartition$default(UniversalJsonInterpreter.INSTANCE, partitionJsonFile, null, 2, null);
        this.currentPlan = partition$default;
        this.capturesMap.clear();
        for (SceneCaptureDescriptor sceneCaptureDescriptor : captures) {
            this.capturesMap.put(sceneCaptureDescriptor.getSceneId(), sceneCaptureDescriptor);
        }
        this.currentResponses.clear();
        this.currentResponses.putAll(initialResponses);
        List<PreviewShotItemSpec> listBuildShotSpecs = PreviewTimelineMapper.INSTANCE.buildShotSpecs(partition$default, this.capturesMap);
        this.currentShots = listBuildShotSpecs;
        List<PreviewShotItemSpec> list = listBuildShotSpecs;
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(list, 10));
        Iterator<T> it = list.iterator();
        while (it.hasNext()) {
            arrayList.add(PreviewTimelineMapper.INSTANCE.toMediaItem((PreviewShotItemSpec) it.next()));
        }
        ArrayList arrayList2 = arrayList;
        List<Effect> listMutableListOf = CollectionsKt.mutableListOf(new VitrineSceneGlEffect(partition$default));
        TextOverlaySpec textOverlay = partition$default.getTextOverlay();
        if (textOverlay != null) {
            Pair<VitrineBitmapTextOverlay, OverlayEffect> pairCreateDynamicOverlay = VitrineBitmapTextOverlay.INSTANCE.createDynamicOverlay(partition$default, textOverlay, this.currentResponses, resourcesDir);
            VitrineBitmapTextOverlay vitrineBitmapTextOverlayComponent1 = pairCreateDynamicOverlay.component1();
            OverlayEffect overlayEffectComponent2 = pairCreateDynamicOverlay.component2();
            this.currentOverlay = vitrineBitmapTextOverlayComponent1;
            listMutableListOf.add(overlayEffectComponent2);
        }
        ExoPlayer exoPlayerBuild = new ExoPlayer.Builder(this.context).build();
        exoPlayerBuild.setRepeatMode(loopPlayback ? 2 : 0);
        exoPlayerBuild.setVideoEffects(listMutableListOf);
        exoPlayerBuild.setMediaItems(arrayList2);
        if (surfaceView != null) {
            exoPlayerBuild.setVideoSurfaceView(surfaceView);
        }
        exoPlayerBuild.prepare();
        exoPlayerBuild.setPlayWhenReady(true);
        Intrinsics.checkNotNullExpressionValue(exoPlayerBuild, "apply(...)");
        this.player = exoPlayerBuild;
        return partition$default;
    }

    public final void attachSurfaceView(SurfaceView surfaceView) {
        ExoPlayer exoPlayer = this.player;
        if (exoPlayer != null) {
            exoPlayer.setVideoSurfaceView(surfaceView);
        }
    }

    public final void updateResponses(Map<String, String> newResponses) {
        Intrinsics.checkNotNullParameter(newResponses, "newResponses");
        this.currentResponses.clear();
        this.currentResponses.putAll(newResponses);
        VitrineBitmapTextOverlay vitrineBitmapTextOverlay = this.currentOverlay;
        if (vitrineBitmapTextOverlay != null) {
            vitrineBitmapTextOverlay.updateResponses(this.currentResponses);
        }
        this.textUpdates++;
        ExoPlayer exoPlayer = this.player;
        if (exoPlayer == null || exoPlayer.isPlaying()) {
            return;
        }
        exoPlayer.seekTo(exoPlayer.getCurrentPosition());
    }

    public final void replaceSceneCapture(String sceneId, SceneCaptureDescriptor newCapture) {
        ExoPlayer exoPlayer;
        int iNextIndex;
        Intrinsics.checkNotNullParameter(sceneId, "sceneId");
        Intrinsics.checkNotNullParameter(newCapture, "newCapture");
        RenderPlan renderPlan = this.currentPlan;
        if (renderPlan == null || (exoPlayer = this.player) == null) {
            return;
        }
        this.capturesMap.put(sceneId, newCapture);
        Iterator<PreviewShotItemSpec> it = this.currentShots.iterator();
        int i = 0;
        while (true) {
            iNextIndex = -1;
            if (!it.hasNext()) {
                i = -1;
                break;
            } else if (Intrinsics.areEqual(it.next().getSceneId(), sceneId)) {
                break;
            } else {
                i++;
            }
        }
        List<PreviewShotItemSpec> list = this.currentShots;
        ListIterator<PreviewShotItemSpec> listIterator = list.listIterator(list.size());
        while (true) {
            if (listIterator.hasPrevious()) {
                if (Intrinsics.areEqual(listIterator.previous().getSceneId(), sceneId)) {
                    iNextIndex = listIterator.nextIndex();
                    break;
                }
            } else {
                break;
            }
        }
        List<PreviewShotItemSpec> listBuildShotSpecs = PreviewTimelineMapper.INSTANCE.buildShotSpecs(renderPlan, this.capturesMap);
        List<PreviewShotItemSpec> list2 = listBuildShotSpecs;
        ArrayList arrayList = new ArrayList();
        for (Object obj : list2) {
            if (Intrinsics.areEqual(((PreviewShotItemSpec) obj).getSceneId(), sceneId)) {
                arrayList.add(obj);
            }
        }
        ArrayList arrayList2 = arrayList;
        ArrayList arrayList3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(arrayList2, 10));
        Iterator it2 = arrayList2.iterator();
        while (it2.hasNext()) {
            arrayList3.add(PreviewTimelineMapper.INSTANCE.toMediaItem((PreviewShotItemSpec) it2.next()));
        }
        ArrayList arrayList4 = arrayList3;
        this.currentShots = listBuildShotSpecs;
        if (i >= 0 && iNextIndex >= i) {
            exoPlayer.replaceMediaItems(i, iNextIndex + 1, arrayList4);
        } else {
            ArrayList arrayList5 = new ArrayList(CollectionsKt.collectionSizeOrDefault(list2, 10));
            Iterator<T> it3 = list2.iterator();
            while (it3.hasNext()) {
                arrayList5.add(PreviewTimelineMapper.INSTANCE.toMediaItem((PreviewShotItemSpec) it3.next()));
            }
            exoPlayer.setMediaItems(arrayList5);
        }
        this.sceneReplacements++;
    }

    public final void seekToFrame(int frameIndex) {
        ExoPlayer exoPlayer;
        if (this.currentPlan == null || (exoPlayer = this.player) == null) {
            return;
        }
        int i = 0;
        long jCoerceIn = (RangesKt.coerceIn(frameIndex, 0, r0.getTotalFrames()) * 1000) / r0.getFps();
        int size = this.currentShots.size();
        long j = 0;
        while (i < size) {
            long expectedOutDurationUs = (this.currentShots.get(i).getExpectedOutDurationUs() / 1000) + j;
            if (jCoerceIn < expectedOutDurationUs || i == CollectionsKt.getLastIndex(this.currentShots)) {
                exoPlayer.seekTo(i, RangesKt.coerceAtLeast(jCoerceIn - j, 0L));
                return;
            } else {
                i++;
                j = expectedOutDurationUs;
            }
        }
    }

    public final void play() {
        ExoPlayer exoPlayer = this.player;
        if (exoPlayer != null) {
            exoPlayer.play();
        }
    }

    public final void pause() {
        ExoPlayer exoPlayer = this.player;
        if (exoPlayer != null) {
            exoPlayer.pause();
        }
    }

    public final LocalPreviewMetrics metrics() {
        RenderPlan renderPlan = this.currentPlan;
        if (renderPlan == null) {
            return null;
        }
        return new LocalPreviewMetrics(renderPlan.getTemplateId(), renderPlan.getVersion(), renderPlan.getTotalFrames(), this.currentShots.size(), this.textUpdates, this.sceneReplacements, 0, 0, PsExtractor.AUDIO_STREAM, null);
    }

    public final void release() {
        ExoPlayer exoPlayer = this.player;
        if (exoPlayer != null) {
            exoPlayer.release();
        }
        this.player = null;
        this.currentOverlay = null;
        this.currentPlan = null;
        this.currentShots = CollectionsKt.emptyList();
    }
}
