package com.vitrinevideo.engine.export;

import android.media.MediaExtractor;
import android.media.MediaFormat;
import androidx.media3.common.MimeTypes;
import androidx.media3.exoplayer.upstream.CmcdData;
import com.vitrinevideo.engine.api.EngineConfig;
import com.vitrinevideo.engine.api.RenderReport;
import com.vitrinevideo.engine.api.SceneReport;
import com.vitrinevideo.engine.interpreter.RenderPlan;
import com.vitrinevideo.engine.interpreter.SceneSpec;
import com.vitrinevideo.engine.timeline.PreFlightReport;
import com.vitrinevideo.engine.timeline.PreFlightValidator;
import com.vitrinevideo.engine.timeline.ValidatedCapture;
import java.io.File;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* compiled from: PostRenderVerifier.kt */
@Metadata(d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\bÆ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J>\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u000f2\u0006\u0010\u0011\u001a\u00020\u0012¨\u0006\u0013"}, d2 = {"Lcom/vitrinevideo/engine/export/PostRenderVerifier;", "", "<init>", "()V", "verifyAndBuildReport", "Lcom/vitrinevideo/engine/api/RenderReport;", "mp4File", "Ljava/io/File;", "plan", "Lcom/vitrinevideo/engine/interpreter/RenderPlan;", "preFlight", "Lcom/vitrinevideo/engine/timeline/PreFlightReport;", "config", "Lcom/vitrinevideo/engine/api/EngineConfig;", "priceDisplayed", "", "usedHardwareEncoder", "renderDurationMs", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class PostRenderVerifier {
    public static final PostRenderVerifier INSTANCE = new PostRenderVerifier();

    private PostRenderVerifier() {
    }

    public final RenderReport verifyAndBuildReport(File mp4File, RenderPlan plan, PreFlightReport preFlight, EngineConfig config, boolean priceDisplayed, boolean usedHardwareEncoder, long renderDurationMs) throws NoSuchAlgorithmException, IOException {
        int i;
        long j;
        Intrinsics.checkNotNullParameter(mp4File, "mp4File");
        Intrinsics.checkNotNullParameter(plan, "plan");
        Intrinsics.checkNotNullParameter(preFlight, "preFlight");
        Intrinsics.checkNotNullParameter(config, "config");
        if (!mp4File.exists() || mp4File.length() < 1024) {
            throw new ExportVerificationException("EXPORT_EMPTY", "Fichier MP4 absent ou vide");
        }
        MediaExtractor mediaExtractor = new MediaExtractor();
        try {
            mediaExtractor.setDataSource(mp4File.getAbsolutePath());
            int trackCount = mediaExtractor.getTrackCount();
            String str = "";
            String str2 = "";
            long j2 = 0;
            int integer = 0;
            int integer2 = 0;
            int i2 = 0;
            int integer3 = 0;
            int integer4 = 0;
            boolean z = false;
            boolean z2 = false;
            while (i2 < trackCount) {
                MediaFormat trackFormat = mediaExtractor.getTrackFormat(i2);
                Intrinsics.checkNotNullExpressionValue(trackFormat, "getTrackFormat(...)");
                String string = trackFormat.getString("mime");
                if (string == null) {
                    j = j2;
                    i = trackCount;
                } else {
                    i = trackCount;
                    j = j2;
                    if (StringsKt.startsWith$default(string, "video/", false, 2, (Object) null)) {
                        integer4 = trackFormat.getInteger("width");
                        integer3 = trackFormat.getInteger("height");
                        j2 = trackFormat.containsKey("durationUs") ? trackFormat.getLong("durationUs") : 0L;
                        str2 = string;
                        z = true;
                    } else if (StringsKt.startsWith$default(string, "audio/", false, 2, (Object) null)) {
                        integer = trackFormat.containsKey("sample-rate") ? trackFormat.getInteger("sample-rate") : 0;
                        integer2 = trackFormat.containsKey("channel-count") ? trackFormat.getInteger("channel-count") : 0;
                        str = string;
                        j2 = j;
                        z2 = true;
                    }
                    i2++;
                    trackCount = i;
                }
                j2 = j;
                i2++;
                trackCount = i;
            }
            long j3 = j2;
            if (!z) {
                throw new ExportVerificationException("MISSING_VIDEO_TRACK", "Le MP4 exporté ne contient pas de piste vidéo");
            }
            if (!z2) {
                throw new ExportVerificationException("MISSING_AUDIO_TRACK", "Le MP4 exporté ne contient pas de piste audio");
            }
            if (!Intrinsics.areEqual(str, MimeTypes.AUDIO_AAC) || integer != config.getAudioSampleRateHz() || integer2 != config.getAudioChannels()) {
                throw new ExportVerificationException("AUDIO_FORMAT_MISMATCH", "Flux audio exporté " + str + " " + integer + "Hz/" + integer2 + "ch != AAC " + config.getAudioSampleRateHz() + "Hz/" + config.getAudioChannels() + "ch");
            }
            if (integer4 != plan.getWidth() || integer3 != plan.getHeight()) {
                throw new ExportVerificationException("DIMENSION_MISMATCH", "Dimensions exportées " + integer4 + "x" + integer3 + " != attendues " + plan.getWidth() + "x" + plan.getHeight());
            }
            double d = j3 / 1000000.0d;
            double durationSec = plan.getDurationSec();
            if (j3 > 0 && Math.abs(d - durationSec) > config.getDurationToleranceSec()) {
                String str3 = String.format("%.2f", Arrays.copyOf(new Object[]{Double.valueOf(d)}, 1));
                Intrinsics.checkNotNullExpressionValue(str3, "format(...)");
                String str4 = String.format("%.2f", Arrays.copyOf(new Object[]{Double.valueOf(durationSec)}, 1));
                Intrinsics.checkNotNullExpressionValue(str4, "format(...)");
                throw new ExportVerificationException("DURATION_MISMATCH", "Durée exportée " + str3 + "s != attendue " + str4 + CmcdData.Factory.STREAMING_FORMAT_SS);
            }
            String strSha256File = PreFlightValidator.INSTANCE.sha256File(mp4File);
            Runtime runtime = Runtime.getRuntime();
            long jFreeMemory = (runtime.totalMemory() - runtime.freeMemory()) / 1048576;
            List<SceneSpec> scenes = plan.getScenes();
            ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(scenes, 10));
            for (SceneSpec sceneSpec : scenes) {
                ValidatedCapture validatedCapture = (ValidatedCapture) MapsKt.getValue(preFlight.getValidatedCaptures(), sceneSpec.getId());
                arrayList.add(new SceneReport(sceneSpec.getId(), validatedCapture.getSha256(), sceneSpec.getStartFrame(), sceneSpec.getEndFrameExcluded(), validatedCapture.getHasAudio()));
            }
            ArrayList arrayList2 = arrayList;
            String templateId = plan.getTemplateId();
            String version = plan.getVersion();
            int fps = plan.getFps();
            int totalFrames = plan.getTotalFrames();
            double d2 = j3 > 0 ? d : durationSec;
            ArrayList arrayList3 = new ArrayList();
            for (Object obj : arrayList2) {
                if (((SceneReport) obj).getAudioActive()) {
                    arrayList3.add(obj);
                }
            }
            ArrayList arrayList4 = arrayList3;
            ArrayList arrayList5 = new ArrayList(CollectionsKt.collectionSizeOrDefault(arrayList4, 10));
            Iterator it = arrayList4.iterator();
            while (it.hasNext()) {
                arrayList5.add(((SceneReport) it.next()).getSceneId());
            }
            return new RenderReport(templateId, version, integer4, integer3, fps, totalFrames, d2, str2, strSha256File, arrayList2, arrayList5, priceDisplayed, usedHardwareEncoder, renderDurationMs, jFreeMemory, plan.getColorGrading().getMode(), plan.getColorGrading().getShouldRenderAddedTint(), plan.getColorGrading().getShouldRenderDecorativeBorder());
        } finally {
            mediaExtractor.release();
        }
    }
}
