package com.vitrinevideo.engine.export;

import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import androidx.camera.video.AudioStats;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MimeTypes;
import androidx.media3.effect.OverlayEffect;
import androidx.media3.effect.SpeedChangeEffect;
import androidx.media3.transformer.Composition;
import androidx.media3.transformer.EditedMediaItem;
import androidx.media3.transformer.EditedMediaItemSequence;
import androidx.media3.transformer.Effects;
import androidx.media3.transformer.ExportException;
import androidx.media3.transformer.ExportResult;
import androidx.media3.transformer.ProgressHolder;
import androidx.media3.transformer.TransformationException;
import androidx.media3.transformer.TransformationRequest;
import androidx.media3.transformer.TransformationResult;
import androidx.media3.transformer.Transformer;
import com.vitrinevideo.engine.api.EngineConfig;
import com.vitrinevideo.engine.audio.VitrineAudioProcessor;
import com.vitrinevideo.engine.graphics.VitrineBitmapTextOverlay;
import com.vitrinevideo.engine.graphics.VitrineDeclarativeFinalOverlay;
import com.vitrinevideo.engine.graphics.VitrineTemporalFrameOverlay;
import com.vitrinevideo.engine.interpreter.AudioMixConfig;
import com.vitrinevideo.engine.interpreter.CutSegmentSpec;
import com.vitrinevideo.engine.interpreter.RenderPlan;
import com.vitrinevideo.engine.interpreter.SceneSpec;
import com.vitrinevideo.engine.interpreter.TextOverlaySpec;
import com.vitrinevideo.engine.timeline.PreFlightReport;
import com.vitrinevideo.engine.timeline.TimelineEngine;
import com.vitrinevideo.engine.timeline.ValidatedCapture;
import com.vitrinevideo.engine.video.LowRamEncoderFactory;
import com.vitrinevideo.engine.video.VitrineSceneGlEffect;
import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;

/* compiled from: Media3RenderPipeline.kt */
@Metadata(d1 = {"\u0000d\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010$\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010\b\n\u0000\b\u0007\u0018\u00002\u00020\u0001B\u0017\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0004\b\u0006\u0010\u0007J\u0006\u0010\r\u001a\u00020\u000eJ`\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u00142\u0012\u0010\u0015\u001a\u000e\u0012\u0004\u0012\u00020\u0017\u0012\u0004\u0012\u00020\u00170\u00162\u0006\u0010\u0018\u001a\u00020\u00192\b\u0010\u001a\u001a\u0004\u0018\u00010\u00192\u0006\u0010\u001b\u001a\u00020\u001c2\u0006\u0010\u001d\u001a\u00020\u00192\u0012\u0010\u001e\u001a\u000e\u0012\u0004\u0012\u00020 \u0012\u0004\u0012\u00020\u000e0\u001fR\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\b\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\n0\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006!"}, d2 = {"Lcom/vitrinevideo/engine/export/Media3RenderPipeline;", "", "context", "Landroid/content/Context;", "config", "Lcom/vitrinevideo/engine/api/EngineConfig;", "<init>", "(Landroid/content/Context;Lcom/vitrinevideo/engine/api/EngineConfig;)V", "activeTransformer", "Ljava/util/concurrent/atomic/AtomicReference;", "Landroidx/media3/transformer/Transformer;", "cancelled", "Ljava/util/concurrent/atomic/AtomicBoolean;", "cancel", "", "execute", "", "plan", "Lcom/vitrinevideo/engine/interpreter/RenderPlan;", "preFlight", "Lcom/vitrinevideo/engine/timeline/PreFlightReport;", "responses", "", "", "resourcesDir", "Ljava/io/File;", "musicPcmFile", "mixConfig", "Lcom/vitrinevideo/engine/interpreter/AudioMixConfig;", "tempMp4Out", "onProgressPercent", "Lkotlin/Function1;", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class Media3RenderPipeline {
    private final AtomicReference<Transformer> activeTransformer;
    private final AtomicBoolean cancelled;
    private final EngineConfig config;
    private final Context context;

    public Media3RenderPipeline(Context context, EngineConfig config) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(config, "config");
        this.context = context;
        this.config = config;
        this.activeTransformer = new AtomicReference<>(null);
        this.cancelled = new AtomicBoolean(false);
    }

    public final void cancel() {
        this.cancelled.set(true);
        final Transformer transformer = this.activeTransformer.get();
        if (transformer != null) {
            new Handler(transformer.getApplicationLooper()).post(new Runnable() { // from class: com.vitrinevideo.engine.export.Media3RenderPipeline$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    transformer.cancel();
                }
            });
        }
    }

    /* JADX WARN: Type inference failed for: r16v0, types: [com.vitrinevideo.engine.export.Media3RenderPipeline$execute$progressTicker$1] */
    public final boolean execute(RenderPlan plan, PreFlightReport preFlight, Map<String, String> responses, File resourcesDir, File musicPcmFile, AudioMixConfig mixConfig, final File tempMp4Out, final Function1<? super Integer, Unit> onProgressPercent) {
        List<CutSegmentSpec> listListOf;
        Iterator it;
        long jCeil;
        Intrinsics.checkNotNullParameter(plan, "plan");
        Intrinsics.checkNotNullParameter(preFlight, "preFlight");
        Intrinsics.checkNotNullParameter(responses, "responses");
        Intrinsics.checkNotNullParameter(resourcesDir, "resourcesDir");
        Intrinsics.checkNotNullParameter(mixConfig, "mixConfig");
        Intrinsics.checkNotNullParameter(tempMp4Out, "tempMp4Out");
        Intrinsics.checkNotNullParameter(onProgressPercent, "onProgressPercent");
        this.cancelled.set(false);
        TimelineEngine timelineEngine = new TimelineEngine(plan);
        AudioMixConfig audioMixConfigCopy = mixConfig.copy((507643 & 1) != 0 ? mixConfig.profileId : null, (507643 & 2) != 0 ? mixConfig.includeCaptureVoice : mixConfig.getIncludeCaptureVoice() && plan.getIncludeCaptureAudio(), (507643 & 4) != 0 ? mixConfig.targetLufs : AudioStats.AUDIO_AMPLITUDE_NONE, (507643 & 8) != 0 ? mixConfig.bgGainDb : AudioStats.AUDIO_AMPLITUDE_NONE, (507643 & 16) != 0 ? mixConfig.underSpeechGainDb : AudioStats.AUDIO_AMPLITUDE_NONE, (507643 & 32) != 0 ? mixConfig.attackMs : 0, (507643 & 64) != 0 ? mixConfig.releaseMs : 0, (507643 & 128) != 0 ? mixConfig.speechMarginDb : AudioStats.AUDIO_AMPLITUDE_NONE, (507643 & 256) != 0 ? mixConfig.peakLimitDb : AudioStats.AUDIO_AMPLITUDE_NONE, (507643 & 512) != 0 ? mixConfig.minimumVoiceMusicGapDb : null, (507643 & 1024) != 0 ? mixConfig.duckDepthDb : null, (507643 & 2048) != 0 ? mixConfig.voiceGainDb : AudioStats.AUDIO_AMPLITUDE_NONE, (507643 & 4096) != 0 ? mixConfig.attackCurve : null, (507643 & 8192) != 0 ? mixConfig.releaseCurve : null, (507643 & 16384) != 0 ? mixConfig.truePeakMaxDbtp : null, (507643 & 32768) != 0 ? mixConfig.deliveryFormat : null, (507643 & 65536) != 0 ? mixConfig.minimumSpeechToMusicDb : null, (507643 & 131072) != 0 ? mixConfig.voiceVadThresholdDbfs : null, (507643 & 262144) != 0 ? mixConfig.voiceHoldMs : null, (507643 & 524288) != 0 ? mixConfig.musicFadeInMs : 0, (507643 & 1048576) != 0 ? mixConfig.musicFadeOutMs : 0, (507643 & 2097152) != 0 ? mixConfig.musicDurationMs : 0, (507643 & 4194304) != 0 ? mixConfig.sourceMusicLufs : null, (507643 & 8388608) != 0 ? mixConfig.sourceMusicTruePeakDbtp : null);
        List<SceneSpec> scenes = plan.getScenes();
        ArrayList arrayList = new ArrayList();
        Iterator it2 = scenes.iterator();
        while (it2.hasNext()) {
            SceneSpec sceneSpec = (SceneSpec) it2.next();
            ValidatedCapture validatedCapture = (ValidatedCapture) MapsKt.getValue(preFlight.getValidatedCaptures(), sceneSpec.getId());
            if (sceneSpec.getShots().isEmpty()) {
                listListOf = CollectionsKt.listOf(new CutSegmentSpec(sceneSpec.getId() + "_P1", sceneSpec.getId(), 0, sceneSpec.getEndFrameExcluded() - sceneSpec.getStartFrame(), sceneSpec.getStartFrame(), sceneSpec.getEndFrameExcluded(), 0, AudioStats.AUDIO_AMPLITUDE_NONE, null, null, null, null, AudioStats.AUDIO_AMPLITUDE_NONE, 8128, null));
            } else {
                listListOf = sceneSpec.getShots();
            }
            long durationUs = validatedCapture.getDurationUs() > 0 ? validatedCapture.getDurationUs() / 1000 : Long.MAX_VALUE;
            List<CutSegmentSpec> list = listListOf;
            ArrayList arrayList2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(list, 10));
            Iterator it3 = list.iterator();
            while (it3.hasNext()) {
                CutSegmentSpec cutSegmentSpec = (CutSegmentSpec) it3.next();
                long jFrameToUs = timelineEngine.frameToUs(cutSegmentSpec.getOutEndFrameExcluded()) - timelineEngine.frameToUs(cutSegmentSpec.getOutStartFrame());
                if (cutSegmentSpec.getPlaybackSpeed() == 1.0d) {
                    it = it3;
                } else {
                    int iRequiredSourceOutFrameExclusive = cutSegmentSpec.requiredSourceOutFrameExclusive();
                    it = it3;
                    if (iRequiredSourceOutFrameExclusive > cutSegmentSpec.getSourceOutFrame()) {
                        throw new IllegalArgumentException(("Plan " + cutSegmentSpec.getShotId() + " échantillonne au-delà de sa fenêtre source: " + iRequiredSourceOutFrameExclusive + " > " + cutSegmentSpec.getSourceOutFrame()).toString());
                    }
                }
                Iterator it4 = it2;
                ArrayList arrayList3 = arrayList;
                long jCoerceAtLeast = RangesKt.coerceAtLeast(timelineEngine.frameToUs(cutSegmentSpec.getSourceInFrame()) / 1000, 0L);
                if (cutSegmentSpec.getPlaybackSpeed() == 1.0d) {
                    jCeil = timelineEngine.frameToUs(cutSegmentSpec.getSourceOutFrame()) / 1000;
                } else {
                    jCeil = ((long) Math.ceil((jFrameToUs * cutSegmentSpec.getPlaybackSpeed()) / 1000.0d)) + jCoerceAtLeast;
                }
                long j = jCoerceAtLeast + 1;
                MediaItem.ClippingConfiguration clippingConfigurationBuild = new MediaItem.ClippingConfiguration.Builder().setStartPositionMs(jCoerceAtLeast).setEndPositionMs(RangesKt.coerceAtLeast(Math.min(RangesKt.coerceAtLeast(jCeil, j), durationUs), j)).build();
                Intrinsics.checkNotNullExpressionValue(clippingConfigurationBuild, "build(...)");
                MediaItem mediaItemBuild = new MediaItem.Builder().setUri(Uri.fromFile(validatedCapture.getFile())).setClippingConfiguration(clippingConfigurationBuild).build();
                Intrinsics.checkNotNullExpressionValue(mediaItemBuild, "build(...)");
                arrayList2.add(new EditedMediaItem.Builder(mediaItemBuild).setDurationUs(jFrameToUs).setFrameRate(plan.getFps()).setRemoveAudio(!audioMixConfigCopy.getIncludeCaptureVoice()).setEffects(new Effects(CollectionsKt.emptyList(), cutSegmentSpec.getPlaybackSpeed() == 1.0d ? CollectionsKt.emptyList() : CollectionsKt.listOf(new SpeedChangeEffect((float) cutSegmentSpec.getPlaybackSpeed())))).build());
                arrayList = arrayList3;
                it3 = it;
                it2 = it4;
            }
            CollectionsKt.addAll(arrayList, arrayList2);
        }
        EditedMediaItemSequence editedMediaItemSequenceBuild = new EditedMediaItemSequence.Builder(arrayList).build();
        Intrinsics.checkNotNullExpressionValue(editedMediaItemSequenceBuild, "build(...)");
        List listMutableListOf = CollectionsKt.mutableListOf(new VitrineSceneGlEffect(plan));
        OverlayEffect overlayEffectCreateEffect = VitrineTemporalFrameOverlay.INSTANCE.createEffect(plan, preFlight);
        if (overlayEffectCreateEffect != null) {
            listMutableListOf.add(overlayEffectCreateEffect);
        }
        TextOverlaySpec textOverlay = plan.getTextOverlay();
        if (textOverlay != null) {
            listMutableListOf.add(VitrineBitmapTextOverlay.INSTANCE.createEffect(plan, textOverlay, responses, resourcesDir));
        }
        OverlayEffect overlayEffectCreateEffect2 = VitrineDeclarativeFinalOverlay.INSTANCE.createEffect(plan);
        if (overlayEffectCreateEffect2 != null) {
            listMutableListOf.add(overlayEffectCreateEffect2);
        }
        final Composition compositionBuild = new Composition.Builder(editedMediaItemSequenceBuild, new EditedMediaItemSequence[0]).setEffects(new Effects(CollectionsKt.listOf(new VitrineAudioProcessor(musicPcmFile, audioMixConfigCopy, this.config.getAudioSampleRateHz())), listMutableListOf)).experimentalSetForceAudioTrack(true).build();
        Intrinsics.checkNotNullExpressionValue(compositionBuild, "build(...)");
        HandlerThread handlerThread = new HandlerThread("VitrineMedia3Render");
        handlerThread.start();
        Looper looper = handlerThread.getLooper();
        final CountDownLatch countDownLatch = new CountDownLatch(1);
        final AtomicReference atomicReference = new AtomicReference(null);
        final AtomicBoolean atomicBoolean = new AtomicBoolean(false);
        try {
            final Transformer transformerBuild = new Transformer.Builder(this.context).setLooper(looper).setVideoMimeType(MimeTypes.VIDEO_H264).setAudioMimeType(MimeTypes.AUDIO_AAC).setEncoderFactory(LowRamEncoderFactory.INSTANCE.create(this.context, this.config)).setPortraitEncodingEnabled(plan.getHeight() > plan.getWidth()).experimentalSetMaxFramesInEncoder(4).addListener(new Transformer.Listener() { // from class: com.vitrinevideo.engine.export.Media3RenderPipeline$execute$transformer$1
                @Override // androidx.media3.transformer.Transformer.Listener
                public /* synthetic */ void onFallbackApplied(MediaItem mediaItem, TransformationRequest transformationRequest, TransformationRequest transformationRequest2) {
                    Transformer.Listener.CC.$default$onFallbackApplied(this, mediaItem, transformationRequest, transformationRequest2);
                }

                @Override // androidx.media3.transformer.Transformer.Listener
                public /* synthetic */ void onTransformationCompleted(MediaItem mediaItem) {
                    Transformer.Listener.CC.$default$onTransformationCompleted(this, mediaItem);
                }

                @Override // androidx.media3.transformer.Transformer.Listener
                public /* synthetic */ void onTransformationCompleted(MediaItem mediaItem, TransformationResult transformationResult) {
                    onTransformationCompleted(mediaItem);
                }

                @Override // androidx.media3.transformer.Transformer.Listener
                public /* synthetic */ void onTransformationError(MediaItem mediaItem, TransformationException transformationException) {
                    onTransformationError(mediaItem, (Exception) transformationException);
                }

                @Override // androidx.media3.transformer.Transformer.Listener
                public /* synthetic */ void onTransformationError(MediaItem mediaItem, TransformationResult transformationResult, TransformationException transformationException) {
                    onTransformationError(mediaItem, transformationException);
                }

                @Override // androidx.media3.transformer.Transformer.Listener
                public /* synthetic */ void onTransformationError(MediaItem mediaItem, Exception exc) {
                    Transformer.Listener.CC.$default$onTransformationError(this, mediaItem, exc);
                }

                @Override // androidx.media3.transformer.Transformer.Listener
                public void onCompleted(Composition composition, ExportResult exportResult) {
                    Intrinsics.checkNotNullParameter(composition, "composition");
                    Intrinsics.checkNotNullParameter(exportResult, "exportResult");
                    countDownLatch.countDown();
                }

                @Override // androidx.media3.transformer.Transformer.Listener
                public void onError(Composition composition, ExportResult exportResult, ExportException exportException) {
                    Intrinsics.checkNotNullParameter(composition, "composition");
                    Intrinsics.checkNotNullParameter(exportResult, "exportResult");
                    Intrinsics.checkNotNullParameter(exportException, "exportException");
                    atomicReference.set(exportException);
                    countDownLatch.countDown();
                }

                @Override // androidx.media3.transformer.Transformer.Listener
                public void onFallbackApplied(Composition composition, TransformationRequest originalTransformationRequest, TransformationRequest resultingTransformationRequest) {
                    Intrinsics.checkNotNullParameter(composition, "composition");
                    Intrinsics.checkNotNullParameter(originalTransformationRequest, "originalTransformationRequest");
                    Intrinsics.checkNotNullParameter(resultingTransformationRequest, "resultingTransformationRequest");
                    atomicBoolean.set(true);
                }
            }).build();
            Intrinsics.checkNotNullExpressionValue(transformerBuild, "build(...)");
            this.activeTransformer.set(transformerBuild);
            final Handler handler = new Handler(looper);
            final ProgressHolder progressHolder = new ProgressHolder();
            final ?? r16 = new Runnable() { // from class: com.vitrinevideo.engine.export.Media3RenderPipeline$execute$progressTicker$1
                @Override // java.lang.Runnable
                public void run() {
                    if (countDownLatch.getCount() == 0 || this.cancelled.get()) {
                        return;
                    }
                    if (transformerBuild.getProgress(progressHolder) == 2) {
                        onProgressPercent.invoke(Integer.valueOf(RangesKt.coerceIn(progressHolder.progress, 0, 99)));
                    }
                    handler.postDelayed(this, 200L);
                }
            };
            handler.post(new Runnable() { // from class: com.vitrinevideo.engine.export.Media3RenderPipeline$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    Media3RenderPipeline.execute$lambda$8(this.f$0, transformerBuild, compositionBuild, tempMp4Out, handler, r16, countDownLatch);
                }
            });
            countDownLatch.await();
            if (this.cancelled.get()) {
                throw new InterruptedException("Rendu annulé par l'appelant");
            }
            Throwable th = (Throwable) atomicReference.get();
            if (th != null) {
                throw th;
            }
            return !atomicBoolean.get();
        } finally {
            this.activeTransformer.set(null);
            handlerThread.quitSafely();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void execute$lambda$8(Media3RenderPipeline media3RenderPipeline, Transformer transformer, Composition composition, File file, Handler handler, Media3RenderPipeline$execute$progressTicker$1 media3RenderPipeline$execute$progressTicker$1, CountDownLatch countDownLatch) {
        if (!media3RenderPipeline.cancelled.get()) {
            transformer.start(composition, file.getAbsolutePath());
            handler.postDelayed(media3RenderPipeline$execute$progressTicker$1, 200L);
        } else {
            countDownLatch.countDown();
        }
    }
}
