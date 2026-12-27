package com.vitrinevideo.app.bridge;

import android.content.res.AssetFileDescriptor;
import android.content.res.AssetManager;
import java.io.IOException;
import java.io.InputStream;
import kotlin.Metadata;
import kotlin.io.CloseableKt;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: AssetWebRequestHandler.kt */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\t\n\u0002\b\u0002\b\u0000\u0018\u00002\u00020\u0001B\u000f\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0004\b\u0004\u0010\u0005J\u0010\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\tH\u0016J\u0017\u0010\n\u001a\u0004\u0018\u00010\u000b2\u0006\u0010\b\u001a\u00020\tH\u0016¢\u0006\u0002\u0010\fR\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lcom/vitrinevideo/app/bridge/AndroidAssetDataSource;", "Lcom/vitrinevideo/app/bridge/AssetDataSource;", "assets", "Landroid/content/res/AssetManager;", "<init>", "(Landroid/content/res/AssetManager;)V", "openStream", "Ljava/io/InputStream;", "assetPath", "", "getUncompressedLength", "", "(Ljava/lang/String;)Ljava/lang/Long;", "vitrine-video-app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class AndroidAssetDataSource implements AssetDataSource {
    private final AssetManager assets;

    public AndroidAssetDataSource(AssetManager assets) {
        Intrinsics.checkNotNullParameter(assets, "assets");
        this.assets = assets;
    }

    @Override // com.vitrinevideo.app.bridge.AssetDataSource
    public InputStream openStream(String assetPath) throws IOException {
        Intrinsics.checkNotNullParameter(assetPath, "assetPath");
        InputStream inputStreamOpen = this.assets.open(assetPath);
        Intrinsics.checkNotNullExpressionValue(inputStreamOpen, "open(...)");
        return inputStreamOpen;
    }

    @Override // com.vitrinevideo.app.bridge.AssetDataSource
    public Long getUncompressedLength(String assetPath) throws IOException {
        Intrinsics.checkNotNullParameter(assetPath, "assetPath");
        try {
            AssetFileDescriptor assetFileDescriptorOpenFd = this.assets.openFd(assetPath);
            try {
                Long lValueOf = Long.valueOf(assetFileDescriptorOpenFd.getLength());
                if (lValueOf.longValue() < 0) {
                    lValueOf = null;
                }
                CloseableKt.closeFinally(assetFileDescriptorOpenFd, null);
                return lValueOf;
            } catch (Throwable th) {
                try {
                    throw th;
                } catch (Throwable th2) {
                    CloseableKt.closeFinally(assetFileDescriptorOpenFd, th);
                    throw th2;
                }
            }
        } catch (Throwable unused) {
            return null;
        }
    }
}
