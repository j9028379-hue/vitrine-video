package com.vitrinevideo.app.bridge;

import androidx.media3.extractor.text.ttml.TtmlNode;
import java.io.InputStream;
import java.util.Map;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: AssetWebRequestHandler.kt */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010$\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0014\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0080\b\u0018\u00002\u00020\u0001BE\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005\u0012\b\u0010\u0007\u001a\u0004\u0018\u00010\u0005\u0012\u0012\u0010\b\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00050\t\u0012\u0006\u0010\n\u001a\u00020\u000b¢\u0006\u0004\b\f\u0010\rJ\t\u0010\u0018\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0019\u001a\u00020\u0005HÆ\u0003J\t\u0010\u001a\u001a\u00020\u0005HÆ\u0003J\u000b\u0010\u001b\u001a\u0004\u0018\u00010\u0005HÆ\u0003J\u0015\u0010\u001c\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00050\tHÆ\u0003J\t\u0010\u001d\u001a\u00020\u000bHÆ\u0003JS\u0010\u001e\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00052\n\b\u0002\u0010\u0007\u001a\u0004\u0018\u00010\u00052\u0014\b\u0002\u0010\b\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00050\t2\b\b\u0002\u0010\n\u001a\u00020\u000bHÆ\u0001J\u0013\u0010\u001f\u001a\u00020 2\b\u0010!\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\"\u001a\u00020\u0003HÖ\u0001J\t\u0010#\u001a\u00020\u0005HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000fR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u0011R\u0011\u0010\u0006\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0011R\u0013\u0010\u0007\u001a\u0004\u0018\u00010\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0011R\u001d\u0010\b\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00050\t¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0015R\u0011\u0010\n\u001a\u00020\u000b¢\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0017¨\u0006$"}, d2 = {"Lcom/vitrinevideo/app/bridge/AssetHttpPayload;", "", "statusCode", "", "reasonPhrase", "", "mimeType", "encoding", "headers", "", TtmlNode.TAG_BODY, "Ljava/io/InputStream;", "<init>", "(ILjava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/Map;Ljava/io/InputStream;)V", "getStatusCode", "()I", "getReasonPhrase", "()Ljava/lang/String;", "getMimeType", "getEncoding", "getHeaders", "()Ljava/util/Map;", "getBody", "()Ljava/io/InputStream;", "component1", "component2", "component3", "component4", "component5", "component6", "copy", "equals", "", "other", "hashCode", "toString", "vitrine-video-app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class AssetHttpPayload {
    private final InputStream body;
    private final String encoding;
    private final Map<String, String> headers;
    private final String mimeType;
    private final String reasonPhrase;
    private final int statusCode;

    public static /* synthetic */ AssetHttpPayload copy$default(AssetHttpPayload assetHttpPayload, int i, String str, String str2, String str3, Map map, InputStream inputStream, int i2, Object obj) {
        if ((i2 & 1) != 0) {
            i = assetHttpPayload.statusCode;
        }
        if ((i2 & 2) != 0) {
            str = assetHttpPayload.reasonPhrase;
        }
        String str4 = str;
        if ((i2 & 4) != 0) {
            str2 = assetHttpPayload.mimeType;
        }
        String str5 = str2;
        if ((i2 & 8) != 0) {
            str3 = assetHttpPayload.encoding;
        }
        String str6 = str3;
        if ((i2 & 16) != 0) {
            map = assetHttpPayload.headers;
        }
        Map map2 = map;
        if ((i2 & 32) != 0) {
            inputStream = assetHttpPayload.body;
        }
        return assetHttpPayload.copy(i, str4, str5, str6, map2, inputStream);
    }

    /* renamed from: component1, reason: from getter */
    public final int getStatusCode() {
        return this.statusCode;
    }

    /* renamed from: component2, reason: from getter */
    public final String getReasonPhrase() {
        return this.reasonPhrase;
    }

    /* renamed from: component3, reason: from getter */
    public final String getMimeType() {
        return this.mimeType;
    }

    /* renamed from: component4, reason: from getter */
    public final String getEncoding() {
        return this.encoding;
    }

    public final Map<String, String> component5() {
        return this.headers;
    }

    /* renamed from: component6, reason: from getter */
    public final InputStream getBody() {
        return this.body;
    }

    public final AssetHttpPayload copy(int statusCode, String reasonPhrase, String mimeType, String encoding, Map<String, String> headers, InputStream body) {
        Intrinsics.checkNotNullParameter(reasonPhrase, "reasonPhrase");
        Intrinsics.checkNotNullParameter(mimeType, "mimeType");
        Intrinsics.checkNotNullParameter(headers, "headers");
        Intrinsics.checkNotNullParameter(body, "body");
        return new AssetHttpPayload(statusCode, reasonPhrase, mimeType, encoding, headers, body);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof AssetHttpPayload)) {
            return false;
        }
        AssetHttpPayload assetHttpPayload = (AssetHttpPayload) other;
        return this.statusCode == assetHttpPayload.statusCode && Intrinsics.areEqual(this.reasonPhrase, assetHttpPayload.reasonPhrase) && Intrinsics.areEqual(this.mimeType, assetHttpPayload.mimeType) && Intrinsics.areEqual(this.encoding, assetHttpPayload.encoding) && Intrinsics.areEqual(this.headers, assetHttpPayload.headers) && Intrinsics.areEqual(this.body, assetHttpPayload.body);
    }

    public int hashCode() {
        int iHashCode = ((((this.statusCode * 31) + this.reasonPhrase.hashCode()) * 31) + this.mimeType.hashCode()) * 31;
        String str = this.encoding;
        return ((((iHashCode + (str == null ? 0 : str.hashCode())) * 31) + this.headers.hashCode()) * 31) + this.body.hashCode();
    }

    public String toString() {
        return "AssetHttpPayload(statusCode=" + this.statusCode + ", reasonPhrase=" + this.reasonPhrase + ", mimeType=" + this.mimeType + ", encoding=" + this.encoding + ", headers=" + this.headers + ", body=" + this.body + ")";
    }

    public AssetHttpPayload(int i, String reasonPhrase, String mimeType, String str, Map<String, String> headers, InputStream body) {
        Intrinsics.checkNotNullParameter(reasonPhrase, "reasonPhrase");
        Intrinsics.checkNotNullParameter(mimeType, "mimeType");
        Intrinsics.checkNotNullParameter(headers, "headers");
        Intrinsics.checkNotNullParameter(body, "body");
        this.statusCode = i;
        this.reasonPhrase = reasonPhrase;
        this.mimeType = mimeType;
        this.encoding = str;
        this.headers = headers;
        this.body = body;
    }

    public final int getStatusCode() {
        return this.statusCode;
    }

    public final String getReasonPhrase() {
        return this.reasonPhrase;
    }

    public final String getMimeType() {
        return this.mimeType;
    }

    public final String getEncoding() {
        return this.encoding;
    }

    public final Map<String, String> getHeaders() {
        return this.headers;
    }

    public final InputStream getBody() {
        return this.body;
    }
}
