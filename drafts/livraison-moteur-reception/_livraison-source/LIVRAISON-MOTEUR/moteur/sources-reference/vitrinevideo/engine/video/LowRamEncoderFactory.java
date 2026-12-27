package com.vitrinevideo.engine.video;

import android.content.Context;
import android.media.MediaCodecInfo;
import android.media.MediaCodecList;
import androidx.media3.common.MimeTypes;
import androidx.media3.transformer.AudioEncoderSettings;
import androidx.media3.transformer.DefaultEncoderFactory;
import androidx.media3.transformer.EncoderSelector;
import androidx.media3.transformer.VideoEncoderSettings;
import com.vitrinevideo.engine.api.EngineConfig;
import java.util.ArrayList;
import java.util.Iterator;
import kotlin.Metadata;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.jvm.internal.ArrayIteratorKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* compiled from: LowRamEncoderFactory.kt */
@Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\bÇ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u0016\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\tJ\u0006\u0010\n\u001a\u00020\u000b¨\u0006\f"}, d2 = {"Lcom/vitrinevideo/engine/video/LowRamEncoderFactory;", "", "<init>", "()V", "create", "Landroidx/media3/transformer/DefaultEncoderFactory;", "context", "Landroid/content/Context;", "config", "Lcom/vitrinevideo/engine/api/EngineConfig;", "probeDeviceCodecs", "Lcom/vitrinevideo/engine/video/CodecProbeSummary;", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class LowRamEncoderFactory {
    public static final LowRamEncoderFactory INSTANCE = new LowRamEncoderFactory();

    private LowRamEncoderFactory() {
    }

    public final DefaultEncoderFactory create(Context context, EngineConfig config) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(config, "config");
        VideoEncoderSettings.Builder builder = new VideoEncoderSettings.Builder().setBitrate(config.getVideoBitrateBps()).setiFrameIntervalSeconds(1.0f);
        Intrinsics.checkNotNullExpressionValue(builder, "setiFrameIntervalSeconds(...)");
        if (config.getPreferBaselineH264Profile()) {
            builder.setEncodingProfileLevel(1, 512);
        }
        AudioEncoderSettings audioEncoderSettingsBuild = new AudioEncoderSettings.Builder().setBitrate(config.getAudioBitrateBps()).build();
        Intrinsics.checkNotNullExpressionValue(audioEncoderSettingsBuild, "build(...)");
        DefaultEncoderFactory defaultEncoderFactoryBuild = new DefaultEncoderFactory.Builder(context).setVideoEncoderSelector(EncoderSelector.DEFAULT).setRequestedVideoEncoderSettings(builder.build()).setRequestedAudioEncoderSettings(audioEncoderSettingsBuild).setEnableFallback(config.getAllowSoftwareFallback()).build();
        Intrinsics.checkNotNullExpressionValue(defaultEncoderFactoryBuild, "build(...)");
        return defaultEncoderFactoryBuild;
    }

    public final CodecProbeSummary probeDeviceCodecs() {
        ArrayList arrayList;
        String name;
        ArrayList arrayList2 = new ArrayList();
        ArrayList arrayList3 = new ArrayList();
        ArrayList arrayList4 = new ArrayList();
        try {
            Result.Companion companion = Result.INSTANCE;
            LowRamEncoderFactory lowRamEncoderFactory = this;
            Iterator it = ArrayIteratorKt.iterator(new MediaCodecList(0).getCodecInfos());
            while (it.hasNext()) {
                MediaCodecInfo mediaCodecInfo = (MediaCodecInfo) it.next();
                String[] supportedTypes = mediaCodecInfo.getSupportedTypes();
                Intrinsics.checkNotNullExpressionValue(supportedTypes, "getSupportedTypes(...)");
                String[] strArr = supportedTypes;
                int length = strArr.length;
                int i = 0;
                while (true) {
                    if (i < length) {
                        boolean z = true;
                        if (StringsKt.equals(strArr[i], MimeTypes.VIDEO_H264, true)) {
                            String name2 = mediaCodecInfo.getName();
                            Intrinsics.checkNotNullExpressionValue(name2, "getName(...)");
                            if (!StringsKt.startsWith(name2, "OMX.google.", true)) {
                                String name3 = mediaCodecInfo.getName();
                                Intrinsics.checkNotNullExpressionValue(name3, "getName(...)");
                                if (!StringsKt.startsWith(name3, "c2.android.", true)) {
                                    z = false;
                                }
                            }
                            if (mediaCodecInfo.isEncoder()) {
                                if (z) {
                                    arrayList = arrayList3;
                                    name = mediaCodecInfo.getName();
                                } else {
                                    arrayList = arrayList2;
                                    name = mediaCodecInfo.getName();
                                }
                                arrayList.add(name);
                            } else if (!z) {
                                arrayList4.add(mediaCodecInfo.getName());
                            }
                        } else {
                            i++;
                        }
                    }
                }
            }
            Result.m792constructorimpl(Unit.INSTANCE);
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            Result.m792constructorimpl(ResultKt.createFailure(th));
        }
        return new CodecProbeSummary(arrayList2, arrayList3, arrayList4);
    }
}
