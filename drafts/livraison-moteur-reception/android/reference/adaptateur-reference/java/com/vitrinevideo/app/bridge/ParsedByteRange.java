package com.vitrinevideo.app.bridge;

import androidx.media3.extractor.text.ttml.TtmlNode;
import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import kotlin.Metadata;

/* compiled from: AssetWebRequestHandler.kt */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u000e\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0080\b\u0018\u00002\u00020\u0001B\u001f\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006¢\u0006\u0004\b\u0007\u0010\bJ\t\u0010\u000e\u001a\u00020\u0003HÆ\u0003J\t\u0010\u000f\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0010\u001a\u00020\u0006HÆ\u0003J'\u0010\u0011\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u0006HÆ\u0001J\u0013\u0010\u0012\u001a\u00020\u00062\b\u0010\u0013\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0014\u001a\u00020\u0015HÖ\u0001J\t\u0010\u0016\u001a\u00020\u0017HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\nR\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\r¨\u0006\u0018"}, d2 = {"Lcom/vitrinevideo/app/bridge/ParsedByteRange;", "", TtmlNode.START, "", TtmlNode.END, "valid", "", "<init>", "(JJZ)V", "getStart", "()J", "getEnd", "getValid", "()Z", "component1", "component2", "component3", "copy", "equals", "other", "hashCode", "", "toString", "", "vitrine-video-app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class ParsedByteRange {
    private final long end;
    private final long start;
    private final boolean valid;

    public static /* synthetic */ ParsedByteRange copy$default(ParsedByteRange parsedByteRange, long j, long j2, boolean z, int i, Object obj) {
        if ((i & 1) != 0) {
            j = parsedByteRange.start;
        }
        long j3 = j;
        if ((i & 2) != 0) {
            j2 = parsedByteRange.end;
        }
        long j4 = j2;
        if ((i & 4) != 0) {
            z = parsedByteRange.valid;
        }
        return parsedByteRange.copy(j3, j4, z);
    }

    /* renamed from: component1, reason: from getter */
    public final long getStart() {
        return this.start;
    }

    /* renamed from: component2, reason: from getter */
    public final long getEnd() {
        return this.end;
    }

    /* renamed from: component3, reason: from getter */
    public final boolean getValid() {
        return this.valid;
    }

    public final ParsedByteRange copy(long start, long end, boolean valid) {
        return new ParsedByteRange(start, end, valid);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ParsedByteRange)) {
            return false;
        }
        ParsedByteRange parsedByteRange = (ParsedByteRange) other;
        return this.start == parsedByteRange.start && this.end == parsedByteRange.end && this.valid == parsedByteRange.valid;
    }

    public int hashCode() {
        return (((EngineConfig$$ExternalSyntheticBackport0.m(this.start) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.end)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.valid);
    }

    public String toString() {
        return "ParsedByteRange(start=" + this.start + ", end=" + this.end + ", valid=" + this.valid + ")";
    }

    public ParsedByteRange(long j, long j2, boolean z) {
        this.start = j;
        this.end = j2;
        this.valid = z;
    }

    public final long getStart() {
        return this.start;
    }

    public final long getEnd() {
        return this.end;
    }

    public final boolean getValid() {
        return this.valid;
    }
}
