package com.vitrinevideo.engine.security;

import androidx.camera.video.AudioStats;
import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import com.vitrinevideo.engine.interpreter.MusicCatalogueParser;
import java.io.File;
import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import kotlin.Metadata;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* compiled from: InternalMusicLibrary.kt */
@Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010$\n\u0002\u0010\b\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0012\n\u0002\b\u0014\bÆ\u0002\u0018\u00002\u00020\u0001:\u0002&'B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J \u0010\u0007\u001a\u0004\u0018\u00010\b2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\u00052\u0006\u0010\f\u001a\u00020\u0005J*\u0010\r\u001a\u000e\u0012\u0004\u0012\u00020\u000f\u0012\u0004\u0012\u00020\u00100\u000e2\u0006\u0010\u0011\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u0012\u001a\u00020\nJ.\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u00142\u0006\u0010\u000b\u001a\u00020\u00052\u0006\u0010\f\u001a\u00020\u00052\u0006\u0010\u0016\u001a\u00020\u000f2\u0006\u0010\u0017\u001a\u00020\u0014J0\u0010\u0018\u001a\u00020\u00142\u0006\u0010\u0019\u001a\u00020\u00142\u0006\u0010\u000b\u001a\u00020\u00052\u0006\u0010\f\u001a\u00020\u00052\u0006\u0010\u0016\u001a\u00020\u000f2\u0006\u0010\u0017\u001a\u00020\u0014H\u0002J \u0010\u001a\u001a\u00020\u00142\u0006\u0010\u001b\u001a\u00020\u00142\u0006\u0010\u001c\u001a\u00020\u00142\u0006\u0010\u0017\u001a\u00020\u0014H\u0002J*\u0010\u001d\u001a\u00020\u00142\u0006\u0010\u000b\u001a\u00020\u00052\u0006\u0010\f\u001a\u00020\u00052\u0006\u0010\u0016\u001a\u00020\u000f2\b\b\u0002\u0010\u001e\u001a\u00020\u0005H\u0002J\u0018\u0010\u001f\u001a\u00020\u00142\u0006\u0010\u001c\u001a\u00020\u00142\u0006\u0010 \u001a\u00020\u0014H\u0002J\u0010\u0010!\u001a\u00020\u00052\u0006\u0010\"\u001a\u00020\u0014H\u0002J\u0018\u0010#\u001a\u00020\n2\u0006\u0010$\u001a\u00020\n2\u0006\u0010%\u001a\u00020\u0005H\u0002R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0005X\u0082T¢\u0006\u0002\n\u0000¨\u0006("}, d2 = {"Lcom/vitrinevideo/engine/security/InternalMusicLibrary;", "", "<init>", "()V", "MAGIC", "", "KDF_LABEL", "read", "Lcom/vitrinevideo/engine/security/InternalMusicLibrary$Manifest;", "libraryRoot", "Ljava/io/File;", "templateId", "version", "materialize", "", "", "Lcom/vitrinevideo/engine/interpreter/MusicCatalogueParser$DeclaredResource;", "manifest", "resourcesDir", "encrypt", "", "plain", "number", "iv", "decrypt", "sealed", "xorStream", "input", "key", "keyFor", "suffix", "hmac", "data", "sha256Hex", "bytes", "safeResolve", "root", "relativePath", "Entry", "Manifest", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class InternalMusicLibrary {
    public static final InternalMusicLibrary INSTANCE = new InternalMusicLibrary();
    private static final String KDF_LABEL = "vitrine-internal-music-v1";
    private static final String MAGIC = "VMP1";

    private InternalMusicLibrary() {
    }

    /* compiled from: InternalMusicLibrary.kt */
    @Metadata(d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u0012\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u0006\n\u0002\b&\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0086\b\u0018\u00002\u00020\u0001Bo\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\t\u001a\u00020\u0005\u0012\u0006\u0010\n\u001a\u00020\u000b\u0012\u0006\u0010\f\u001a\u00020\r\u0012\n\b\u0002\u0010\u000e\u001a\u0004\u0018\u00010\u0005\u0012\n\b\u0002\u0010\u000f\u001a\u0004\u0018\u00010\r\u0012\n\b\u0002\u0010\u0010\u001a\u0004\u0018\u00010\r\u0012\n\b\u0002\u0010\u0011\u001a\u0004\u0018\u00010\r¢\u0006\u0004\b\u0012\u0010\u0013J\t\u0010&\u001a\u00020\u0003HÆ\u0003J\t\u0010'\u001a\u00020\u0005HÆ\u0003J\t\u0010(\u001a\u00020\u0005HÆ\u0003J\t\u0010)\u001a\u00020\bHÆ\u0003J\t\u0010*\u001a\u00020\u0005HÆ\u0003J\t\u0010+\u001a\u00020\u000bHÆ\u0003J\t\u0010,\u001a\u00020\rHÆ\u0003J\u000b\u0010-\u001a\u0004\u0018\u00010\u0005HÆ\u0003J\u0010\u0010.\u001a\u0004\u0018\u00010\rHÆ\u0003¢\u0006\u0002\u0010\"J\u0010\u0010/\u001a\u0004\u0018\u00010\rHÆ\u0003¢\u0006\u0002\u0010\"J\u0010\u00100\u001a\u0004\u0018\u00010\rHÆ\u0003¢\u0006\u0002\u0010\"J\u0084\u0001\u00101\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00052\b\b\u0002\u0010\u0007\u001a\u00020\b2\b\b\u0002\u0010\t\u001a\u00020\u00052\b\b\u0002\u0010\n\u001a\u00020\u000b2\b\b\u0002\u0010\f\u001a\u00020\r2\n\b\u0002\u0010\u000e\u001a\u0004\u0018\u00010\u00052\n\b\u0002\u0010\u000f\u001a\u0004\u0018\u00010\r2\n\b\u0002\u0010\u0010\u001a\u0004\u0018\u00010\r2\n\b\u0002\u0010\u0011\u001a\u0004\u0018\u00010\rHÆ\u0001¢\u0006\u0002\u00102J\u0013\u00103\u001a\u0002042\b\u00105\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u00106\u001a\u00020\u0003HÖ\u0001J\t\u00107\u001a\u00020\u0005HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0015R\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0017R\u0011\u0010\u0006\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0017R\u0011\u0010\u0007\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\u0019\u0010\u001aR\u0011\u0010\t\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u0017R\u0011\u0010\n\u001a\u00020\u000b¢\u0006\b\n\u0000\u001a\u0004\b\u001c\u0010\u001dR\u0011\u0010\f\u001a\u00020\r¢\u0006\b\n\u0000\u001a\u0004\b\u001e\u0010\u001fR\u0013\u0010\u000e\u001a\u0004\u0018\u00010\u0005¢\u0006\b\n\u0000\u001a\u0004\b \u0010\u0017R\u0015\u0010\u000f\u001a\u0004\u0018\u00010\r¢\u0006\n\n\u0002\u0010#\u001a\u0004\b!\u0010\"R\u0015\u0010\u0010\u001a\u0004\u0018\u00010\r¢\u0006\n\n\u0002\u0010#\u001a\u0004\b$\u0010\"R\u0015\u0010\u0011\u001a\u0004\u0018\u00010\r¢\u0006\n\n\u0002\u0010#\u001a\u0004\b%\u0010\"¨\u00068"}, d2 = {"Lcom/vitrinevideo/engine/security/InternalMusicLibrary$Entry;", "", "number", "", "resourceRelativePath", "", "vaultRelativePath", "iv", "", "sha256", "bytes", "", "startSec", "", "sourceSha256", "originalStartSec", "sourceLufs", "sourceTruePeakDbtp", "<init>", "(ILjava/lang/String;Ljava/lang/String;[BLjava/lang/String;JDLjava/lang/String;Ljava/lang/Double;Ljava/lang/Double;Ljava/lang/Double;)V", "getNumber", "()I", "getResourceRelativePath", "()Ljava/lang/String;", "getVaultRelativePath", "getIv", "()[B", "getSha256", "getBytes", "()J", "getStartSec", "()D", "getSourceSha256", "getOriginalStartSec", "()Ljava/lang/Double;", "Ljava/lang/Double;", "getSourceLufs", "getSourceTruePeakDbtp", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "component10", "component11", "copy", "(ILjava/lang/String;Ljava/lang/String;[BLjava/lang/String;JDLjava/lang/String;Ljava/lang/Double;Ljava/lang/Double;Ljava/lang/Double;)Lcom/vitrinevideo/engine/security/InternalMusicLibrary$Entry;", "equals", "", "other", "hashCode", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    public static final /* data */ class Entry {
        private final long bytes;
        private final byte[] iv;
        private final int number;
        private final Double originalStartSec;
        private final String resourceRelativePath;
        private final String sha256;
        private final Double sourceLufs;
        private final String sourceSha256;
        private final Double sourceTruePeakDbtp;
        private final double startSec;
        private final String vaultRelativePath;

        /* renamed from: component1, reason: from getter */
        public final int getNumber() {
            return this.number;
        }

        /* renamed from: component10, reason: from getter */
        public final Double getSourceLufs() {
            return this.sourceLufs;
        }

        /* renamed from: component11, reason: from getter */
        public final Double getSourceTruePeakDbtp() {
            return this.sourceTruePeakDbtp;
        }

        /* renamed from: component2, reason: from getter */
        public final String getResourceRelativePath() {
            return this.resourceRelativePath;
        }

        /* renamed from: component3, reason: from getter */
        public final String getVaultRelativePath() {
            return this.vaultRelativePath;
        }

        /* renamed from: component4, reason: from getter */
        public final byte[] getIv() {
            return this.iv;
        }

        /* renamed from: component5, reason: from getter */
        public final String getSha256() {
            return this.sha256;
        }

        /* renamed from: component6, reason: from getter */
        public final long getBytes() {
            return this.bytes;
        }

        /* renamed from: component7, reason: from getter */
        public final double getStartSec() {
            return this.startSec;
        }

        /* renamed from: component8, reason: from getter */
        public final String getSourceSha256() {
            return this.sourceSha256;
        }

        /* renamed from: component9, reason: from getter */
        public final Double getOriginalStartSec() {
            return this.originalStartSec;
        }

        public final Entry copy(int number, String resourceRelativePath, String vaultRelativePath, byte[] iv, String sha256, long bytes, double startSec, String sourceSha256, Double originalStartSec, Double sourceLufs, Double sourceTruePeakDbtp) {
            Intrinsics.checkNotNullParameter(resourceRelativePath, "resourceRelativePath");
            Intrinsics.checkNotNullParameter(vaultRelativePath, "vaultRelativePath");
            Intrinsics.checkNotNullParameter(iv, "iv");
            Intrinsics.checkNotNullParameter(sha256, "sha256");
            return new Entry(number, resourceRelativePath, vaultRelativePath, iv, sha256, bytes, startSec, sourceSha256, originalStartSec, sourceLufs, sourceTruePeakDbtp);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Entry)) {
                return false;
            }
            Entry entry = (Entry) other;
            return this.number == entry.number && Intrinsics.areEqual(this.resourceRelativePath, entry.resourceRelativePath) && Intrinsics.areEqual(this.vaultRelativePath, entry.vaultRelativePath) && Intrinsics.areEqual(this.iv, entry.iv) && Intrinsics.areEqual(this.sha256, entry.sha256) && this.bytes == entry.bytes && Double.compare(this.startSec, entry.startSec) == 0 && Intrinsics.areEqual(this.sourceSha256, entry.sourceSha256) && Intrinsics.areEqual((Object) this.originalStartSec, (Object) entry.originalStartSec) && Intrinsics.areEqual((Object) this.sourceLufs, (Object) entry.sourceLufs) && Intrinsics.areEqual((Object) this.sourceTruePeakDbtp, (Object) entry.sourceTruePeakDbtp);
        }

        public int hashCode() {
            int iHashCode = ((((((((((((this.number * 31) + this.resourceRelativePath.hashCode()) * 31) + this.vaultRelativePath.hashCode()) * 31) + Arrays.hashCode(this.iv)) * 31) + this.sha256.hashCode()) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.bytes)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.startSec)) * 31;
            String str = this.sourceSha256;
            int iHashCode2 = (iHashCode + (str == null ? 0 : str.hashCode())) * 31;
            Double d = this.originalStartSec;
            int iHashCode3 = (iHashCode2 + (d == null ? 0 : d.hashCode())) * 31;
            Double d2 = this.sourceLufs;
            int iHashCode4 = (iHashCode3 + (d2 == null ? 0 : d2.hashCode())) * 31;
            Double d3 = this.sourceTruePeakDbtp;
            return iHashCode4 + (d3 != null ? d3.hashCode() : 0);
        }

        public String toString() {
            return "Entry(number=" + this.number + ", resourceRelativePath=" + this.resourceRelativePath + ", vaultRelativePath=" + this.vaultRelativePath + ", iv=" + Arrays.toString(this.iv) + ", sha256=" + this.sha256 + ", bytes=" + this.bytes + ", startSec=" + this.startSec + ", sourceSha256=" + this.sourceSha256 + ", originalStartSec=" + this.originalStartSec + ", sourceLufs=" + this.sourceLufs + ", sourceTruePeakDbtp=" + this.sourceTruePeakDbtp + ")";
        }

        public Entry(int i, String resourceRelativePath, String vaultRelativePath, byte[] iv, String sha256, long j, double d, String str, Double d2, Double d3, Double d4) {
            Intrinsics.checkNotNullParameter(resourceRelativePath, "resourceRelativePath");
            Intrinsics.checkNotNullParameter(vaultRelativePath, "vaultRelativePath");
            Intrinsics.checkNotNullParameter(iv, "iv");
            Intrinsics.checkNotNullParameter(sha256, "sha256");
            this.number = i;
            this.resourceRelativePath = resourceRelativePath;
            this.vaultRelativePath = vaultRelativePath;
            this.iv = iv;
            this.sha256 = sha256;
            this.bytes = j;
            this.startSec = d;
            this.sourceSha256 = str;
            this.originalStartSec = d2;
            this.sourceLufs = d3;
            this.sourceTruePeakDbtp = d4;
        }

        public /* synthetic */ Entry(int i, String str, String str2, byte[] bArr, String str3, long j, double d, String str4, Double d2, Double d3, Double d4, int i2, DefaultConstructorMarker defaultConstructorMarker) {
            this(i, str, str2, bArr, str3, j, d, (i2 & 128) != 0 ? null : str4, (i2 & 256) != 0 ? null : d2, (i2 & 512) != 0 ? null : d3, (i2 & 1024) != 0 ? null : d4);
        }

        public final int getNumber() {
            return this.number;
        }

        public final String getResourceRelativePath() {
            return this.resourceRelativePath;
        }

        public final String getVaultRelativePath() {
            return this.vaultRelativePath;
        }

        public final byte[] getIv() {
            return this.iv;
        }

        public final String getSha256() {
            return this.sha256;
        }

        public final long getBytes() {
            return this.bytes;
        }

        public final double getStartSec() {
            return this.startSec;
        }

        public final String getSourceSha256() {
            return this.sourceSha256;
        }

        public final Double getOriginalStartSec() {
            return this.originalStartSec;
        }

        public final Double getSourceLufs() {
            return this.sourceLufs;
        }

        public final Double getSourceTruePeakDbtp() {
            return this.sourceTruePeakDbtp;
        }
    }

    /* compiled from: InternalMusicLibrary.kt */
    @Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0010\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B5\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0003\u0012\f\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\b¢\u0006\u0004\b\n\u0010\u000bJ\t\u0010\u0013\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0014\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0015\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0016\u001a\u00020\u0003HÆ\u0003J\u000f\u0010\u0017\u001a\b\u0012\u0004\u0012\u00020\t0\bHÆ\u0003JA\u0010\u0018\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u00032\u000e\b\u0002\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\bHÆ\u0001J\u0013\u0010\u0019\u001a\u00020\u001a2\b\u0010\u001b\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u001c\u001a\u00020\u001dHÖ\u0001J\t\u0010\u001e\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\rR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\rR\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\rR\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\rR\u0017\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\b¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0012¨\u0006\u001f"}, d2 = {"Lcom/vitrinevideo/engine/security/InternalMusicLibrary$Manifest;", "", "templateId", "", "version", "audioProfile", "cipher", "entries", "", "Lcom/vitrinevideo/engine/security/InternalMusicLibrary$Entry;", "<init>", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V", "getTemplateId", "()Ljava/lang/String;", "getVersion", "getAudioProfile", "getCipher", "getEntries", "()Ljava/util/List;", "component1", "component2", "component3", "component4", "component5", "copy", "equals", "", "other", "hashCode", "", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    public static final /* data */ class Manifest {
        private final String audioProfile;
        private final String cipher;
        private final List<Entry> entries;
        private final String templateId;
        private final String version;

        public static /* synthetic */ Manifest copy$default(Manifest manifest, String str, String str2, String str3, String str4, List list, int i, Object obj) {
            if ((i & 1) != 0) {
                str = manifest.templateId;
            }
            if ((i & 2) != 0) {
                str2 = manifest.version;
            }
            String str5 = str2;
            if ((i & 4) != 0) {
                str3 = manifest.audioProfile;
            }
            String str6 = str3;
            if ((i & 8) != 0) {
                str4 = manifest.cipher;
            }
            String str7 = str4;
            if ((i & 16) != 0) {
                list = manifest.entries;
            }
            return manifest.copy(str, str5, str6, str7, list);
        }

        /* renamed from: component1, reason: from getter */
        public final String getTemplateId() {
            return this.templateId;
        }

        /* renamed from: component2, reason: from getter */
        public final String getVersion() {
            return this.version;
        }

        /* renamed from: component3, reason: from getter */
        public final String getAudioProfile() {
            return this.audioProfile;
        }

        /* renamed from: component4, reason: from getter */
        public final String getCipher() {
            return this.cipher;
        }

        public final List<Entry> component5() {
            return this.entries;
        }

        public final Manifest copy(String templateId, String version, String audioProfile, String cipher, List<Entry> entries) {
            Intrinsics.checkNotNullParameter(templateId, "templateId");
            Intrinsics.checkNotNullParameter(version, "version");
            Intrinsics.checkNotNullParameter(audioProfile, "audioProfile");
            Intrinsics.checkNotNullParameter(cipher, "cipher");
            Intrinsics.checkNotNullParameter(entries, "entries");
            return new Manifest(templateId, version, audioProfile, cipher, entries);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Manifest)) {
                return false;
            }
            Manifest manifest = (Manifest) other;
            return Intrinsics.areEqual(this.templateId, manifest.templateId) && Intrinsics.areEqual(this.version, manifest.version) && Intrinsics.areEqual(this.audioProfile, manifest.audioProfile) && Intrinsics.areEqual(this.cipher, manifest.cipher) && Intrinsics.areEqual(this.entries, manifest.entries);
        }

        public int hashCode() {
            return (((((((this.templateId.hashCode() * 31) + this.version.hashCode()) * 31) + this.audioProfile.hashCode()) * 31) + this.cipher.hashCode()) * 31) + this.entries.hashCode();
        }

        public String toString() {
            return "Manifest(templateId=" + this.templateId + ", version=" + this.version + ", audioProfile=" + this.audioProfile + ", cipher=" + this.cipher + ", entries=" + this.entries + ")";
        }

        public Manifest(String templateId, String version, String audioProfile, String cipher, List<Entry> entries) {
            Intrinsics.checkNotNullParameter(templateId, "templateId");
            Intrinsics.checkNotNullParameter(version, "version");
            Intrinsics.checkNotNullParameter(audioProfile, "audioProfile");
            Intrinsics.checkNotNullParameter(cipher, "cipher");
            Intrinsics.checkNotNullParameter(entries, "entries");
            this.templateId = templateId;
            this.version = version;
            this.audioProfile = audioProfile;
            this.cipher = cipher;
            this.entries = entries;
        }

        public final String getTemplateId() {
            return this.templateId;
        }

        public final String getVersion() {
            return this.version;
        }

        public final String getAudioProfile() {
            return this.audioProfile;
        }

        public final String getCipher() {
            return this.cipher;
        }

        public final List<Entry> getEntries() {
            return this.entries;
        }
    }

    public final Manifest read(File libraryRoot, String templateId, String version) throws JSONException {
        Intrinsics.checkNotNullParameter(libraryRoot, "libraryRoot");
        Intrinsics.checkNotNullParameter(templateId, "templateId");
        Intrinsics.checkNotNullParameter(version, "version");
        File file = new File(libraryRoot, templateId + "/" + version + "/library.json");
        if (!file.isFile()) {
            return null;
        }
        JSONObject jSONObject = new JSONObject(FilesKt.readText$default(file, null, 1, null));
        JSONArray jSONArray = jSONObject.getJSONArray("tracks");
        IntRange intRangeUntil = RangesKt.until(0, jSONArray.length());
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRangeUntil, 10));
        Iterator<Integer> it = intRangeUntil.iterator();
        while (it.hasNext()) {
            JSONObject jSONObject2 = jSONArray.getJSONObject(((IntIterator) it).nextInt());
            int i = jSONObject2.getInt("numero");
            String string = jSONObject2.getString("resource");
            Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
            String string2 = jSONObject2.getString("vault");
            Intrinsics.checkNotNullExpressionValue(string2, "getString(...)");
            byte[] bArrDecode = Base64.getDecoder().decode(jSONObject2.getString("iv_b64"));
            Intrinsics.checkNotNullExpressionValue(bArrDecode, "decode(...)");
            String string3 = jSONObject2.getString("sha256");
            Intrinsics.checkNotNullExpressionValue(string3, "getString(...)");
            String lowerCase = string3.toLowerCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
            long j = jSONObject2.getLong("bytes");
            double dOptDouble = jSONObject2.optDouble("resource_debut_s", jSONObject2.optDouble("source_debut_s", AudioStats.AUDIO_AMPLITUDE_NONE));
            String strOptString = jSONObject2.optString("source_sha256", "");
            Intrinsics.checkNotNull(strOptString);
            arrayList.add(new Entry(i, string, string2, bArrDecode, lowerCase, j, dOptDouble, !StringsKt.isBlank(strOptString) ? strOptString : null, jSONObject2.has("source_debut_s") ? Double.valueOf(jSONObject2.getDouble("source_debut_s")) : null, jSONObject2.has("source_lufs_i") ? Double.valueOf(jSONObject2.getDouble("source_lufs_i")) : null, jSONObject2.has("source_true_peak_dbtp") ? Double.valueOf(jSONObject2.getDouble("source_true_peak_dbtp")) : null));
        }
        String string4 = jSONObject.getString("template_id");
        Intrinsics.checkNotNullExpressionValue(string4, "getString(...)");
        String string5 = jSONObject.getString("version");
        Intrinsics.checkNotNullExpressionValue(string5, "getString(...)");
        String string6 = jSONObject.getString("audio_profile");
        Intrinsics.checkNotNullExpressionValue(string6, "getString(...)");
        String string7 = jSONObject.getString("cipher");
        Intrinsics.checkNotNullExpressionValue(string7, "getString(...)");
        return new Manifest(string4, string5, string6, string7, arrayList);
    }

    public final Map<Integer, MusicCatalogueParser.DeclaredResource> materialize(Manifest manifest, File libraryRoot, File resourcesDir) throws IOException {
        Intrinsics.checkNotNullParameter(manifest, "manifest");
        Intrinsics.checkNotNullParameter(libraryRoot, "libraryRoot");
        Intrinsics.checkNotNullParameter(resourcesDir, "resourcesDir");
        if (!Intrinsics.areEqual(manifest.getCipher(), "HMAC_SHA256_CTR_V1")) {
            throw new IllegalArgumentException(("Coffre musical non pris en charge: " + manifest.getCipher()).toString());
        }
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        for (Entry entry : manifest.getEntries()) {
            File file = new File(libraryRoot, manifest.getTemplateId() + "/" + manifest.getVersion() + "/" + entry.getVaultRelativePath());
            if (!file.isFile()) {
                throw new IllegalArgumentException(("Fichier coffre absent: " + entry.getVaultRelativePath()).toString());
            }
            byte[] bArrDecrypt = decrypt(FilesKt.readBytes(file), manifest.getTemplateId(), manifest.getVersion(), entry.getNumber(), entry.getIv());
            String strSha256Hex = sha256Hex(bArrDecrypt);
            if (!StringsKt.equals(strSha256Hex, entry.getSha256(), true)) {
                throw new IllegalArgumentException(("SHA-256 du coffre invalide pour #" + entry.getNumber() + ": " + strSha256Hex).toString());
            }
            if (bArrDecrypt.length != entry.getBytes()) {
                throw new IllegalArgumentException(("Taille du coffre invalide pour #" + entry.getNumber()).toString());
            }
            File fileSafeResolve = safeResolve(resourcesDir, entry.getResourceRelativePath());
            File parentFile = fileSafeResolve.getParentFile();
            if (parentFile != null) {
                parentFile.mkdirs();
            }
            if (!fileSafeResolve.isFile() || fileSafeResolve.length() != bArrDecrypt.length || !Intrinsics.areEqual(sha256Hex(FilesKt.readBytes(fileSafeResolve)), strSha256Hex)) {
                File file2 = new File(fileSafeResolve.getParentFile(), fileSafeResolve.getName() + ".tmp");
                FilesKt.writeBytes(file2, bArrDecrypt);
                if (!file2.renameTo(fileSafeResolve)) {
                    FilesKt.copyTo$default(file2, fileSafeResolve, true, 0, 4, null);
                    file2.delete();
                }
            }
            linkedHashMap.put(Integer.valueOf(entry.getNumber()), new MusicCatalogueParser.DeclaredResource(entry.getResourceRelativePath(), strSha256Hex, bArrDecrypt.length, entry.getStartSec(), entry.getSourceLufs(), entry.getSourceTruePeakDbtp(), entry.getSourceSha256(), entry.getOriginalStartSec()));
        }
        return linkedHashMap;
    }

    public final byte[] encrypt(byte[] plain, String templateId, String version, int number, byte[] iv) throws IllegalStateException, NoSuchAlgorithmException, InvalidKeyException {
        Intrinsics.checkNotNullParameter(plain, "plain");
        Intrinsics.checkNotNullParameter(templateId, "templateId");
        Intrinsics.checkNotNullParameter(version, "version");
        Intrinsics.checkNotNullParameter(iv, "iv");
        byte[] bArrKeyFor$default = keyFor$default(this, templateId, version, number, null, 8, null);
        byte[] bArrKeyFor = keyFor(templateId, version, number, "hmac");
        byte[] bArrXorStream = xorStream(plain, bArrKeyFor$default, iv);
        byte[] bytes = MAGIC.getBytes(Charsets.US_ASCII);
        Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
        byte[] bArrPlus = ArraysKt.plus(bytes, iv);
        return ArraysKt.plus(ArraysKt.plus(bArrPlus, bArrXorStream), hmac(bArrKeyFor, ArraysKt.plus(bArrPlus, bArrXorStream)));
    }

    private final byte[] decrypt(byte[] sealed, String templateId, String version, int number, byte[] iv) {
        if (!Intrinsics.areEqual(new String(ArraysKt.copyOfRange(sealed, 0, 4), Charsets.US_ASCII), MAGIC)) {
            throw new IllegalArgumentException("Enveloppe coffre invalide".toString());
        }
        if (iv.length != 12) {
            throw new IllegalArgumentException("IV coffre invalide".toString());
        }
        if (!Arrays.equals(ArraysKt.copyOfRange(sealed, 4, 16), iv)) {
            throw new IllegalArgumentException("IV coffre non conforme au manifeste".toString());
        }
        if (!Arrays.equals(hmac(keyFor(templateId, version, number, "hmac"), ArraysKt.copyOfRange(sealed, 0, sealed.length - 32)), ArraysKt.copyOfRange(sealed, sealed.length - 32, sealed.length))) {
            throw new IllegalArgumentException(("Authentification coffre échouée pour #" + number).toString());
        }
        return xorStream(ArraysKt.copyOfRange(sealed, 16, sealed.length - 32), keyFor$default(this, templateId, version, number, null, 8, null), iv);
    }

    private final byte[] xorStream(byte[] input, byte[] key, byte[] iv) throws IllegalStateException, NoSuchAlgorithmException, InvalidKeyException {
        byte[] bArr = new byte[input.length];
        int i = 0;
        int i2 = 0;
        while (i < input.length) {
            byte[] bArrHmac = hmac(key, ArraysKt.plus(new byte[]{(byte) (i2 >>> 24), (byte) (i2 >>> 16), (byte) (i2 >>> 8), (byte) i2}, iv));
            for (int i3 = 0; i3 < bArrHmac.length && i < input.length; i3++) {
                bArr[i] = (byte) (input[i] ^ bArrHmac[i3]);
                i++;
            }
            i2++;
        }
        return bArr;
    }

    static /* synthetic */ byte[] keyFor$default(InternalMusicLibrary internalMusicLibrary, String str, String str2, int i, String str3, int i2, Object obj) {
        if ((i2 & 8) != 0) {
            str3 = "";
        }
        return internalMusicLibrary.keyFor(str, str2, i, str3);
    }

    private final byte[] keyFor(String templateId, String version, int number, String suffix) throws NoSuchAlgorithmException {
        MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
        byte[] bytes = ("vitrine-internal-music-v1|" + templateId + "|" + version + "|" + number + "|" + suffix).getBytes(Charsets.UTF_8);
        Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
        byte[] bArrDigest = messageDigest.digest(bytes);
        Intrinsics.checkNotNullExpressionValue(bArrDigest, "digest(...)");
        return bArrDigest;
    }

    private final byte[] hmac(byte[] key, byte[] data) throws IllegalStateException, NoSuchAlgorithmException, InvalidKeyException {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key, "HmacSHA256"));
        byte[] bArrDoFinal = mac.doFinal(data);
        Intrinsics.checkNotNullExpressionValue(bArrDoFinal, "doFinal(...)");
        return bArrDoFinal;
    }

    private final String sha256Hex(byte[] bytes) {
        byte[] bArrDigest = MessageDigest.getInstance("SHA-256").digest(bytes);
        Intrinsics.checkNotNullExpressionValue(bArrDigest, "digest(...)");
        return ArraysKt.joinToString$default(bArrDigest, (CharSequence) "", (CharSequence) null, (CharSequence) null, 0, (CharSequence) null, new Function1() { // from class: com.vitrinevideo.engine.security.InternalMusicLibrary$$ExternalSyntheticLambda2
            @Override // kotlin.jvm.functions.Function1
            public final Object invoke(Object obj) {
                return InternalMusicLibrary.sha256Hex$lambda$10(((Byte) obj).byteValue());
            }
        }, 30, (Object) null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final CharSequence sha256Hex$lambda$10(byte b) {
        String str = String.format("%02x", Arrays.copyOf(new Object[]{Byte.valueOf(b)}, 1));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        return str;
    }

    private final File safeResolve(File root, String relativePath) throws IOException {
        String str = relativePath;
        if (StringsKt.isBlank(str) || new File(relativePath).isAbsolute() || StringsKt.contains$default((CharSequence) str, (CharSequence) "..", false, 2, (Object) null)) {
            throw new IllegalArgumentException(("Chemin musical invalide: " + relativePath).toString());
        }
        File canonicalFile = root.getCanonicalFile();
        File canonicalFile2 = new File(canonicalFile, relativePath).getCanonicalFile();
        if (!Intrinsics.areEqual(canonicalFile2.getPath(), canonicalFile.getPath())) {
            String path = canonicalFile2.getPath();
            Intrinsics.checkNotNullExpressionValue(path, "getPath(...)");
            if (!StringsKt.startsWith$default(path, canonicalFile.getPath() + File.separator, false, 2, (Object) null)) {
                throw new IllegalArgumentException(("Évasion de répertoire interdite: " + relativePath).toString());
            }
        }
        Intrinsics.checkNotNull(canonicalFile2);
        return canonicalFile2;
    }
}
