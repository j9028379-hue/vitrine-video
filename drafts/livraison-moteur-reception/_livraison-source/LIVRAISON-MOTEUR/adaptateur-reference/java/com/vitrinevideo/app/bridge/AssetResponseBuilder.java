package com.vitrinevideo.app.bridge;

import androidx.media3.common.MimeTypes;
import com.google.common.net.HttpHeaders;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Locale;
import kotlin.Metadata;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.io.CloseableKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;

/* compiled from: AssetWebRequestHandler.kt */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0006\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\t\n\u0002\b\u0002\b\u0000\u0018\u0000 \u00132\u00020\u0001:\u0001\u0013B\u000f\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0004\b\u0004\u0010\u0005J$\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\t2\b\b\u0002\u0010\n\u001a\u00020\t2\n\b\u0002\u0010\u000b\u001a\u0004\u0018\u00010\tJ2\u0010\f\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\t2\u0006\u0010\r\u001a\u00020\t2\b\u0010\u000e\u001a\u0004\u0018\u00010\t2\u0006\u0010\u000b\u001a\u00020\t2\u0006\u0010\u000f\u001a\u00020\u0010H\u0002J\u0010\u0010\u0011\u001a\u00020\u00122\u0006\u0010\b\u001a\u00020\tH\u0002R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0014"}, d2 = {"Lcom/vitrinevideo/app/bridge/AssetResponseBuilder;", "", "dataSource", "Lcom/vitrinevideo/app/bridge/AssetDataSource;", "<init>", "(Lcom/vitrinevideo/app/bridge/AssetDataSource;)V", "build", "Lcom/vitrinevideo/app/bridge/AssetHttpPayload;", "assetPath", "", "method", "rangeHeader", "buildRangePayload", "mime", "encoding", "isHead", "", "resolveExactLength", "", "Companion", "vitrine-video-app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class AssetResponseBuilder {

    /* renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private final AssetDataSource dataSource;

    public AssetResponseBuilder(AssetDataSource dataSource) {
        Intrinsics.checkNotNullParameter(dataSource, "dataSource");
        this.dataSource = dataSource;
    }

    public static /* synthetic */ AssetHttpPayload build$default(AssetResponseBuilder assetResponseBuilder, String str, String str2, String str3, int i, Object obj) {
        if ((i & 2) != 0) {
            str2 = "GET";
        }
        if ((i & 4) != 0) {
            str3 = null;
        }
        return assetResponseBuilder.build(str, str2, str3);
    }

    public final AssetHttpPayload build(String assetPath, String method, String rangeHeader) {
        ByteArrayInputStream byteArrayInputStreamOpenStream;
        Intrinsics.checkNotNullParameter(assetPath, "assetPath");
        Intrinsics.checkNotNullParameter(method, "method");
        Companion companion = INSTANCE;
        String strGuessMimeType = companion.guessMimeType(assetPath);
        String strTextEncodingForMime = companion.textEncodingForMime(strGuessMimeType);
        boolean zEquals = StringsKt.equals(method, "HEAD", true);
        boolean zEndsWith = StringsKt.endsWith(assetPath, ".mp3", true);
        String str = rangeHeader;
        if (str != null && !StringsKt.isBlank(str) && zEndsWith) {
            return buildRangePayload(assetPath, strGuessMimeType, strTextEncodingForMime, rangeHeader, zEquals);
        }
        Long lValueOf = zEndsWith ? Long.valueOf(resolveExactLength(assetPath)) : this.dataSource.getUncompressedLength(assetPath);
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        if (zEndsWith) {
            LinkedHashMap linkedHashMap2 = linkedHashMap;
            linkedHashMap2.put(HttpHeaders.ACCEPT_RANGES, "bytes");
            linkedHashMap2.put(HttpHeaders.CACHE_CONTROL, "no-transform");
        }
        if (lValueOf != null && lValueOf.longValue() >= 0) {
            linkedHashMap.put(HttpHeaders.CONTENT_LENGTH, lValueOf.toString());
        }
        if (zEquals) {
            byteArrayInputStreamOpenStream = new ByteArrayInputStream(new byte[0]);
        } else {
            byteArrayInputStreamOpenStream = this.dataSource.openStream(assetPath);
        }
        return new AssetHttpPayload(200, "OK", strGuessMimeType, strTextEncodingForMime, linkedHashMap, byteArrayInputStreamOpenStream);
    }

    private final AssetHttpPayload buildRangePayload(String assetPath, String mime, String encoding, String rangeHeader, boolean isHead) throws IOException {
        ByteArrayInputStream byteArrayInputStream;
        long jResolveExactLength = resolveExactLength(assetPath);
        if (jResolveExactLength <= 0) {
            return new AssetHttpPayload(416, "Range Not Satisfiable", "text/plain", "UTF-8", MapsKt.mapOf(TuplesKt.to(HttpHeaders.CONTENT_RANGE, "bytes */0")), new ByteArrayInputStream(new byte[0]));
        }
        Companion companion = INSTANCE;
        ParsedByteRange byteRange = companion.parseByteRange(rangeHeader, jResolveExactLength);
        if (!byteRange.getValid()) {
            return new AssetHttpPayload(416, "Range Not Satisfiable", "text/plain", "UTF-8", MapsKt.mapOf(TuplesKt.to(HttpHeaders.ACCEPT_RANGES, "bytes"), TuplesKt.to(HttpHeaders.CONTENT_RANGE, "bytes */" + jResolveExactLength)), new ByteArrayInputStream(new byte[0]));
        }
        long jCoerceAtLeast = RangesKt.coerceAtLeast((byteRange.getEnd() - byteRange.getStart()) + 1, 0L);
        LinkedHashMap linkedHashMapLinkedMapOf = MapsKt.linkedMapOf(TuplesKt.to(HttpHeaders.ACCEPT_RANGES, "bytes"), TuplesKt.to(HttpHeaders.CACHE_CONTROL, "no-transform"), TuplesKt.to(HttpHeaders.CONTENT_RANGE, "bytes " + byteRange.getStart() + "-" + byteRange.getEnd() + "/" + jResolveExactLength), TuplesKt.to(HttpHeaders.CONTENT_LENGTH, String.valueOf(jCoerceAtLeast)));
        if (isHead || jCoerceAtLeast == 0) {
            byteArrayInputStream = new ByteArrayInputStream(new byte[0]);
        } else {
            InputStream inputStreamOpenStream = this.dataSource.openStream(assetPath);
            try {
                companion.skipFully(inputStreamOpenStream, byteRange.getStart());
                byteArrayInputStream = new BoundedInputStream(inputStreamOpenStream, jCoerceAtLeast);
            } catch (Throwable th) {
                inputStreamOpenStream.close();
                throw th;
            }
        }
        return new AssetHttpPayload(206, "Partial Content", mime, encoding, linkedHashMapLinkedMapOf, byteArrayInputStream);
    }

    private final long resolveExactLength(String assetPath) throws IOException {
        Long uncompressedLength = this.dataSource.getUncompressedLength(assetPath);
        if (uncompressedLength != null) {
            return uncompressedLength.longValue();
        }
        InputStream inputStreamOpenStream = this.dataSource.openStream(assetPath);
        try {
            InputStream inputStream = inputStreamOpenStream;
            byte[] bArr = new byte[16384];
            long j = 0;
            while (true) {
                int i = inputStream.read(bArr);
                if (i <= 0) {
                    CloseableKt.closeFinally(inputStreamOpenStream, null);
                    return j;
                }
                j += i;
            }
        } finally {
        }
    }

    /* compiled from: AssetWebRequestHandler.kt */
    @Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\b\u0086\u0003\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u0016\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\tJ\u0018\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\tH\u0002J\u000e\u0010\u000f\u001a\u00020\u00072\u0006\u0010\u0010\u001a\u00020\u0007J\u0010\u0010\u0011\u001a\u0004\u0018\u00010\u00072\u0006\u0010\u0012\u001a\u00020\u0007¨\u0006\u0013"}, d2 = {"Lcom/vitrinevideo/app/bridge/AssetResponseBuilder$Companion;", "", "<init>", "()V", "parseByteRange", "Lcom/vitrinevideo/app/bridge/ParsedByteRange;", "rangeHeader", "", "totalLength", "", "skipFully", "", "stream", "Ljava/io/InputStream;", "bytesToSkip", "guessMimeType", "path", "textEncodingForMime", "mime", "vitrine-video-app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final ParsedByteRange parseByteRange(String rangeHeader, long totalLength) {
            long jCoerceAtMost;
            Intrinsics.checkNotNullParameter(rangeHeader, "rangeHeader");
            if (totalLength <= 0) {
                return new ParsedByteRange(0L, -1L, false);
            }
            String string = StringsKt.trim((CharSequence) rangeHeader).toString();
            if (!StringsKt.startsWith(string, "bytes=", true)) {
                return new ParsedByteRange(0L, -1L, false);
            }
            String strSubstring = string.substring(6);
            Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
            String str = (String) CollectionsKt.firstOrNull(StringsKt.split$default((CharSequence) strSubstring, new char[]{','}, false, 0, 6, (Object) null));
            String string2 = str != null ? StringsKt.trim((CharSequence) str).toString() : null;
            if (string2 == null) {
                string2 = "";
            }
            MatchResult matchResultFind$default = Regex.find$default(new Regex("^(\\d*)-(\\d*)$"), string2, 0, 2, null);
            if (matchResultFind$default == null) {
                return new ParsedByteRange(0L, -1L, false);
            }
            String str2 = matchResultFind$default.getGroupValues().get(1);
            String str3 = matchResultFind$default.getGroupValues().get(2);
            String str4 = str2;
            if (str4.length() == 0 && str3.length() == 0) {
                return new ParsedByteRange(0L, -1L, false);
            }
            if (str4.length() == 0) {
                Long longOrNull = StringsKt.toLongOrNull(str3);
                if (longOrNull == null) {
                    return new ParsedByteRange(0L, -1L, false);
                }
                long jLongValue = longOrNull.longValue();
                if (jLongValue <= 0) {
                    return new ParsedByteRange(0L, -1L, false);
                }
                return new ParsedByteRange(RangesKt.coerceAtLeast(totalLength - jLongValue, 0L), totalLength - 1, true);
            }
            Long longOrNull2 = StringsKt.toLongOrNull(str2);
            if (longOrNull2 == null) {
                return new ParsedByteRange(0L, -1L, false);
            }
            long jLongValue2 = longOrNull2.longValue();
            if (jLongValue2 < 0 || jLongValue2 >= totalLength) {
                return new ParsedByteRange(0L, -1L, false);
            }
            if (str3.length() == 0) {
                jCoerceAtMost = totalLength - 1;
            } else {
                Long longOrNull3 = StringsKt.toLongOrNull(str3);
                if (longOrNull3 == null) {
                    return new ParsedByteRange(0L, -1L, false);
                }
                long jLongValue3 = longOrNull3.longValue();
                if (jLongValue3 < jLongValue2) {
                    return new ParsedByteRange(0L, -1L, false);
                }
                jCoerceAtMost = RangesKt.coerceAtMost(jLongValue3, totalLength - 1);
            }
            return new ParsedByteRange(jLongValue2, jCoerceAtMost, true);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public final void skipFully(InputStream stream, long bytesToSkip) throws IOException {
            byte[] bArr = new byte[8192];
            while (bytesToSkip > 0) {
                long jSkip = stream.skip(bytesToSkip);
                if (jSkip > 0) {
                    bytesToSkip -= jSkip;
                } else {
                    int i = stream.read(bArr, 0, (int) RangesKt.coerceAtMost(bytesToSkip, 8192));
                    if (i < 0) {
                        return;
                    } else {
                        bytesToSkip -= i;
                    }
                }
            }
        }

        public final String guessMimeType(String path) {
            Intrinsics.checkNotNullParameter(path, "path");
            Locale US = Locale.US;
            Intrinsics.checkNotNullExpressionValue(US, "US");
            String lowerCase = path.toLowerCase(US);
            Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
            if (StringsKt.endsWith$default(lowerCase, ".html", false, 2, (Object) null)) {
                return "text/html";
            }
            if (StringsKt.endsWith$default(lowerCase, ".css", false, 2, (Object) null)) {
                return "text/css";
            }
            if (StringsKt.endsWith$default(lowerCase, ".js", false, 2, (Object) null)) {
                return "application/javascript";
            }
            if (StringsKt.endsWith$default(lowerCase, ".webp", false, 2, (Object) null)) {
                return MimeTypes.IMAGE_WEBP;
            }
            if (StringsKt.endsWith$default(lowerCase, ".png", false, 2, (Object) null)) {
                return MimeTypes.IMAGE_PNG;
            }
            if (StringsKt.endsWith$default(lowerCase, ".jpg", false, 2, (Object) null) || StringsKt.endsWith$default(lowerCase, ".jpeg", false, 2, (Object) null)) {
                return MimeTypes.IMAGE_JPEG;
            }
            return StringsKt.endsWith$default(lowerCase, ".svg", false, 2, (Object) null) ? "image/svg+xml" : StringsKt.endsWith$default(lowerCase, ".mp3", false, 2, (Object) null) ? MimeTypes.AUDIO_MPEG : StringsKt.endsWith$default(lowerCase, ".json", false, 2, (Object) null) ? "application/json" : "application/octet-stream";
        }

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue
        java.lang.NullPointerException: Cannot invoke "java.util.List.iterator()" because the return value of "jadx.core.dex.visitors.regions.SwitchOverStringVisitor$SwitchData.getNewCases()" is null
        	at jadx.core.dex.visitors.regions.SwitchOverStringVisitor.restoreSwitchOverString(SwitchOverStringVisitor.java:109)
        	at jadx.core.dex.visitors.regions.SwitchOverStringVisitor.visitRegion(SwitchOverStringVisitor.java:66)
        	at jadx.core.dex.visitors.regions.DepthRegionTraversal.traverseIterativeStepInternal(DepthRegionTraversal.java:77)
        	at jadx.core.dex.visitors.regions.DepthRegionTraversal.traverseIterativeStepInternal(DepthRegionTraversal.java:82)
        	at jadx.core.dex.visitors.regions.DepthRegionTraversal.traverseIterative(DepthRegionTraversal.java:31)
        	at jadx.core.dex.visitors.regions.SwitchOverStringVisitor.visit(SwitchOverStringVisitor.java:60)
         */
        /* JADX WARN: Removed duplicated region for block: B:23:0x0043 A[RETURN, SYNTHETIC] */
        /* JADX WARN: Removed duplicated region for block: B:24:0x0046 A[ORIG_RETURN, RETURN] */
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct add '--show-bad-code' argument
        */
        public final java.lang.String textEncodingForMime(java.lang.String r2) {
            /*
                r1 = this;
                java.lang.String r0 = "mime"
                kotlin.jvm.internal.Intrinsics.checkNotNullParameter(r2, r0)
                int r0 = r2.hashCode()
                switch(r0) {
                    case -1082243251: goto L3a;
                    case -1004747231: goto L31;
                    case -227171396: goto L28;
                    case -43840953: goto L1f;
                    case 817335912: goto L16;
                    case 1440428940: goto Ld;
                    default: goto Lc;
                }
            Lc:
                goto L46
            Ld:
                java.lang.String r0 = "application/javascript"
                boolean r2 = r2.equals(r0)
                if (r2 != 0) goto L43
                goto L46
            L16:
                java.lang.String r0 = "text/plain"
                boolean r2 = r2.equals(r0)
                if (r2 == 0) goto L46
                goto L43
            L1f:
                java.lang.String r0 = "application/json"
                boolean r2 = r2.equals(r0)
                if (r2 != 0) goto L43
                goto L46
            L28:
                java.lang.String r0 = "image/svg+xml"
                boolean r2 = r2.equals(r0)
                if (r2 != 0) goto L43
                goto L46
            L31:
                java.lang.String r0 = "text/css"
                boolean r2 = r2.equals(r0)
                if (r2 != 0) goto L43
                goto L46
            L3a:
                java.lang.String r0 = "text/html"
                boolean r2 = r2.equals(r0)
                if (r2 != 0) goto L43
                goto L46
            L43:
                java.lang.String r2 = "UTF-8"
                goto L47
            L46:
                r2 = 0
            L47:
                return r2
            */
            throw new UnsupportedOperationException("Method not decompiled: com.vitrinevideo.app.bridge.AssetResponseBuilder.Companion.textEncodingForMime(java.lang.String):java.lang.String");
        }
    }
}
