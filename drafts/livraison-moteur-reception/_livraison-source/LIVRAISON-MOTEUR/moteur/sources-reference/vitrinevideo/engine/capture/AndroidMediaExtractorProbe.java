package com.vitrinevideo.engine.capture;

import android.media.MediaExtractor;
import android.media.MediaFormat;
import java.io.File;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* compiled from: GuidedCaptureContract.kt */
@Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\bÆ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u0012\u0010\u0004\u001a\u0004\u0018\u00010\u00052\u0006\u0010\u0006\u001a\u00020\u0007H\u0016¨\u0006\b"}, d2 = {"Lcom/vitrinevideo/engine/capture/AndroidMediaExtractorProbe;", "Lcom/vitrinevideo/engine/capture/VideoMetadataProbe;", "<init>", "()V", "probe", "Lcom/vitrinevideo/engine/capture/ProbedMediaMetadata;", "file", "Ljava/io/File;", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class AndroidMediaExtractorProbe implements VideoMetadataProbe {
    public static final AndroidMediaExtractorProbe INSTANCE = new AndroidMediaExtractorProbe();

    private AndroidMediaExtractorProbe() {
    }

    @Override // com.vitrinevideo.engine.capture.VideoMetadataProbe
    public ProbedMediaMetadata probe(File file) {
        int i;
        Intrinsics.checkNotNullParameter(file, "file");
        MediaExtractor mediaExtractor = new MediaExtractor();
        try {
            mediaExtractor.setDataSource(file.getAbsolutePath());
            int trackCount = mediaExtractor.getTrackCount();
            int i2 = 0;
            int integer = 0;
            int integer2 = 0;
            int integer3 = 0;
            boolean z = false;
            boolean z2 = false;
            long j = 0;
            while (i2 < trackCount) {
                MediaFormat trackFormat = mediaExtractor.getTrackFormat(i2);
                Intrinsics.checkNotNullExpressionValue(trackFormat, "getTrackFormat(...)");
                String string = trackFormat.getString("mime");
                if (string == null) {
                    i = trackCount;
                } else {
                    i = trackCount;
                    if (StringsKt.startsWith$default(string, "video/", false, 2, (Object) null)) {
                        integer = trackFormat.getInteger("width");
                        integer2 = trackFormat.getInteger("height");
                        if (trackFormat.containsKey("rotation-degrees")) {
                            integer3 = trackFormat.getInteger("rotation-degrees");
                        }
                        j = trackFormat.containsKey("durationUs") ? trackFormat.getLong("durationUs") : 0L;
                        z = true;
                    } else if (StringsKt.startsWith$default(string, "audio/", false, 2, (Object) null)) {
                        z2 = true;
                    }
                }
                i2++;
                trackCount = i;
            }
            ProbedMediaMetadata probedMediaMetadata = new ProbedMediaMetadata(integer, integer2, integer3, j, z, z2);
            mediaExtractor.release();
            return probedMediaMetadata;
        } catch (Throwable unused) {
            mediaExtractor.release();
            return null;
        }
    }
}
