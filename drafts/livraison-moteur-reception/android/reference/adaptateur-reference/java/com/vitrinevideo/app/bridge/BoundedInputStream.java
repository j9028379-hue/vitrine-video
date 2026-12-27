package com.vitrinevideo.app.bridge;

import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlinx.coroutines.DebugKt;

/* compiled from: AssetWebRequestHandler.kt */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0002\b\u0003\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0012\n\u0002\b\u0004\b\u0002\u0018\u00002\u00020\u0001B\u0017\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0004\b\u0006\u0010\u0007J\b\u0010\b\u001a\u00020\tH\u0016J \u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\t2\u0006\u0010\r\u001a\u00020\tH\u0016J\b\u0010\u000e\u001a\u00020\tH\u0016R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u000f"}, d2 = {"Lcom/vitrinevideo/app/bridge/BoundedInputStream;", "Ljava/io/FilterInputStream;", "delegate", "Ljava/io/InputStream;", "remaining", "", "<init>", "(Ljava/io/InputStream;J)V", "read", "", "b", "", DebugKt.DEBUG_PROPERTY_VALUE_OFF, "len", "available", "vitrine-video-app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
final class BoundedInputStream extends FilterInputStream {
    private final InputStream delegate;
    private long remaining;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public BoundedInputStream(InputStream delegate, long j) {
        super(delegate);
        Intrinsics.checkNotNullParameter(delegate, "delegate");
        this.delegate = delegate;
        this.remaining = j;
    }

    @Override // java.io.FilterInputStream, java.io.InputStream
    public int read() throws IOException {
        if (this.remaining <= 0) {
            return -1;
        }
        int i = this.delegate.read();
        if (i >= 0) {
            this.remaining--;
        }
        return i;
    }

    @Override // java.io.FilterInputStream, java.io.InputStream
    public int read(byte[] b, int off, int len) throws IOException {
        Intrinsics.checkNotNullParameter(b, "b");
        long j = this.remaining;
        if (j <= 0) {
            return -1;
        }
        int i = this.delegate.read(b, off, (int) RangesKt.coerceAtMost(len, j));
        if (i > 0) {
            this.remaining -= i;
        }
        return i;
    }

    @Override // java.io.FilterInputStream, java.io.InputStream
    public int available() {
        return (int) RangesKt.coerceAtMost(this.delegate.available(), this.remaining);
    }
}
