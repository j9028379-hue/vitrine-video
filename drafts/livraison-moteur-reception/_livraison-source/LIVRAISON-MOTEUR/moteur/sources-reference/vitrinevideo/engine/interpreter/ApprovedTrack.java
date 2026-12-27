package com.vitrinevideo.engine.interpreter;

import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: RenderPlan.kt */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0006\n\u0002\u0010\u0006\n\u0002\b2\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0086\b\u0018\u00002\u00020\u0001B¡\u0001\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005\u0012\u0006\u0010\u0007\u001a\u00020\u0005\u0012\u0006\u0010\b\u001a\u00020\u0005\u0012\u0006\u0010\t\u001a\u00020\u0005\u0012\u0006\u0010\n\u001a\u00020\u0005\u0012\n\b\u0002\u0010\u000b\u001a\u0004\u0018\u00010\f\u0012\n\b\u0002\u0010\r\u001a\u0004\u0018\u00010\f\u0012\b\b\u0002\u0010\u000e\u001a\u00020\f\u0012\b\b\u0002\u0010\u000f\u001a\u00020\f\u0012\n\b\u0002\u0010\u0010\u001a\u0004\u0018\u00010\f\u0012\n\b\u0002\u0010\u0011\u001a\u0004\u0018\u00010\f\u0012\b\b\u0002\u0010\u0012\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0013\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0014\u001a\u00020\u0005¢\u0006\u0004\b\u0015\u0010\u0016J\t\u0010,\u001a\u00020\u0003HÆ\u0003J\t\u0010-\u001a\u00020\u0005HÆ\u0003J\t\u0010.\u001a\u00020\u0005HÆ\u0003J\t\u0010/\u001a\u00020\u0005HÆ\u0003J\t\u00100\u001a\u00020\u0005HÆ\u0003J\t\u00101\u001a\u00020\u0005HÆ\u0003J\t\u00102\u001a\u00020\u0005HÆ\u0003J\u0010\u00103\u001a\u0004\u0018\u00010\fHÆ\u0003¢\u0006\u0002\u0010!J\u0010\u00104\u001a\u0004\u0018\u00010\fHÆ\u0003¢\u0006\u0002\u0010!J\t\u00105\u001a\u00020\fHÆ\u0003J\t\u00106\u001a\u00020\fHÆ\u0003J\u0010\u00107\u001a\u0004\u0018\u00010\fHÆ\u0003¢\u0006\u0002\u0010!J\u0010\u00108\u001a\u0004\u0018\u00010\fHÆ\u0003¢\u0006\u0002\u0010!J\t\u00109\u001a\u00020\u0003HÆ\u0003J\t\u0010:\u001a\u00020\u0003HÆ\u0003J\t\u0010;\u001a\u00020\u0005HÆ\u0003J¶\u0001\u0010<\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00052\b\b\u0002\u0010\u0007\u001a\u00020\u00052\b\b\u0002\u0010\b\u001a\u00020\u00052\b\b\u0002\u0010\t\u001a\u00020\u00052\b\b\u0002\u0010\n\u001a\u00020\u00052\n\b\u0002\u0010\u000b\u001a\u0004\u0018\u00010\f2\n\b\u0002\u0010\r\u001a\u0004\u0018\u00010\f2\b\b\u0002\u0010\u000e\u001a\u00020\f2\b\b\u0002\u0010\u000f\u001a\u00020\f2\n\b\u0002\u0010\u0010\u001a\u0004\u0018\u00010\f2\n\b\u0002\u0010\u0011\u001a\u0004\u0018\u00010\f2\b\b\u0002\u0010\u0012\u001a\u00020\u00032\b\b\u0002\u0010\u0013\u001a\u00020\u00032\b\b\u0002\u0010\u0014\u001a\u00020\u0005HÆ\u0001¢\u0006\u0002\u0010=J\u0013\u0010>\u001a\u00020?2\b\u0010@\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010A\u001a\u00020\u0003HÖ\u0001J\t\u0010B\u001a\u00020\u0005HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u0018R\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0019\u0010\u001aR\u0011\u0010\u0006\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u001aR\u0011\u0010\u0007\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u001c\u0010\u001aR\u0011\u0010\b\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u001d\u0010\u001aR\u0011\u0010\t\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u001e\u0010\u001aR\u0011\u0010\n\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u001f\u0010\u001aR\u0015\u0010\u000b\u001a\u0004\u0018\u00010\f¢\u0006\n\n\u0002\u0010\"\u001a\u0004\b \u0010!R\u0015\u0010\r\u001a\u0004\u0018\u00010\f¢\u0006\n\n\u0002\u0010\"\u001a\u0004\b#\u0010!R\u0011\u0010\u000e\u001a\u00020\f¢\u0006\b\n\u0000\u001a\u0004\b$\u0010%R\u0011\u0010\u000f\u001a\u00020\f¢\u0006\b\n\u0000\u001a\u0004\b&\u0010%R\u0015\u0010\u0010\u001a\u0004\u0018\u00010\f¢\u0006\n\n\u0002\u0010\"\u001a\u0004\b'\u0010!R\u0015\u0010\u0011\u001a\u0004\u0018\u00010\f¢\u0006\n\n\u0002\u0010\"\u001a\u0004\b(\u0010!R\u0011\u0010\u0012\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b)\u0010\u0018R\u0011\u0010\u0013\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b*\u0010\u0018R\u0011\u0010\u0014\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b+\u0010\u001a¨\u0006C"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/ApprovedTrack;", "", "number", "", "title", "", "artist", "licence", "credit", "relativePath", "sha256", "preMeasuredLufs", "", "preMeasuredTruePeakDbtp", "sourceStartSec", "originalSourceStartSec", "targetLufs", "truePeakLimitDbtp", "fadeInMs", "fadeOutMs", "externalId", "<init>", "(ILjava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Double;Ljava/lang/Double;DDLjava/lang/Double;Ljava/lang/Double;IILjava/lang/String;)V", "getNumber", "()I", "getTitle", "()Ljava/lang/String;", "getArtist", "getLicence", "getCredit", "getRelativePath", "getSha256", "getPreMeasuredLufs", "()Ljava/lang/Double;", "Ljava/lang/Double;", "getPreMeasuredTruePeakDbtp", "getSourceStartSec", "()D", "getOriginalSourceStartSec", "getTargetLufs", "getTruePeakLimitDbtp", "getFadeInMs", "getFadeOutMs", "getExternalId", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "component10", "component11", "component12", "component13", "component14", "component15", "component16", "copy", "(ILjava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Double;Ljava/lang/Double;DDLjava/lang/Double;Ljava/lang/Double;IILjava/lang/String;)Lcom/vitrinevideo/engine/interpreter/ApprovedTrack;", "equals", "", "other", "hashCode", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class ApprovedTrack {
    private final String artist;
    private final String credit;
    private final String externalId;
    private final int fadeInMs;
    private final int fadeOutMs;
    private final String licence;
    private final int number;
    private final double originalSourceStartSec;
    private final Double preMeasuredLufs;
    private final Double preMeasuredTruePeakDbtp;
    private final String relativePath;
    private final String sha256;
    private final double sourceStartSec;
    private final Double targetLufs;
    private final String title;
    private final Double truePeakLimitDbtp;

    /* renamed from: component1, reason: from getter */
    public final int getNumber() {
        return this.number;
    }

    /* renamed from: component10, reason: from getter */
    public final double getSourceStartSec() {
        return this.sourceStartSec;
    }

    /* renamed from: component11, reason: from getter */
    public final double getOriginalSourceStartSec() {
        return this.originalSourceStartSec;
    }

    /* renamed from: component12, reason: from getter */
    public final Double getTargetLufs() {
        return this.targetLufs;
    }

    /* renamed from: component13, reason: from getter */
    public final Double getTruePeakLimitDbtp() {
        return this.truePeakLimitDbtp;
    }

    /* renamed from: component14, reason: from getter */
    public final int getFadeInMs() {
        return this.fadeInMs;
    }

    /* renamed from: component15, reason: from getter */
    public final int getFadeOutMs() {
        return this.fadeOutMs;
    }

    /* renamed from: component16, reason: from getter */
    public final String getExternalId() {
        return this.externalId;
    }

    /* renamed from: component2, reason: from getter */
    public final String getTitle() {
        return this.title;
    }

    /* renamed from: component3, reason: from getter */
    public final String getArtist() {
        return this.artist;
    }

    /* renamed from: component4, reason: from getter */
    public final String getLicence() {
        return this.licence;
    }

    /* renamed from: component5, reason: from getter */
    public final String getCredit() {
        return this.credit;
    }

    /* renamed from: component6, reason: from getter */
    public final String getRelativePath() {
        return this.relativePath;
    }

    /* renamed from: component7, reason: from getter */
    public final String getSha256() {
        return this.sha256;
    }

    /* renamed from: component8, reason: from getter */
    public final Double getPreMeasuredLufs() {
        return this.preMeasuredLufs;
    }

    /* renamed from: component9, reason: from getter */
    public final Double getPreMeasuredTruePeakDbtp() {
        return this.preMeasuredTruePeakDbtp;
    }

    public final ApprovedTrack copy(int number, String title, String artist, String licence, String credit, String relativePath, String sha256, Double preMeasuredLufs, Double preMeasuredTruePeakDbtp, double sourceStartSec, double originalSourceStartSec, Double targetLufs, Double truePeakLimitDbtp, int fadeInMs, int fadeOutMs, String externalId) {
        Intrinsics.checkNotNullParameter(title, "title");
        Intrinsics.checkNotNullParameter(artist, "artist");
        Intrinsics.checkNotNullParameter(licence, "licence");
        Intrinsics.checkNotNullParameter(credit, "credit");
        Intrinsics.checkNotNullParameter(relativePath, "relativePath");
        Intrinsics.checkNotNullParameter(sha256, "sha256");
        Intrinsics.checkNotNullParameter(externalId, "externalId");
        return new ApprovedTrack(number, title, artist, licence, credit, relativePath, sha256, preMeasuredLufs, preMeasuredTruePeakDbtp, sourceStartSec, originalSourceStartSec, targetLufs, truePeakLimitDbtp, fadeInMs, fadeOutMs, externalId);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ApprovedTrack)) {
            return false;
        }
        ApprovedTrack approvedTrack = (ApprovedTrack) other;
        return this.number == approvedTrack.number && Intrinsics.areEqual(this.title, approvedTrack.title) && Intrinsics.areEqual(this.artist, approvedTrack.artist) && Intrinsics.areEqual(this.licence, approvedTrack.licence) && Intrinsics.areEqual(this.credit, approvedTrack.credit) && Intrinsics.areEqual(this.relativePath, approvedTrack.relativePath) && Intrinsics.areEqual(this.sha256, approvedTrack.sha256) && Intrinsics.areEqual((Object) this.preMeasuredLufs, (Object) approvedTrack.preMeasuredLufs) && Intrinsics.areEqual((Object) this.preMeasuredTruePeakDbtp, (Object) approvedTrack.preMeasuredTruePeakDbtp) && Double.compare(this.sourceStartSec, approvedTrack.sourceStartSec) == 0 && Double.compare(this.originalSourceStartSec, approvedTrack.originalSourceStartSec) == 0 && Intrinsics.areEqual((Object) this.targetLufs, (Object) approvedTrack.targetLufs) && Intrinsics.areEqual((Object) this.truePeakLimitDbtp, (Object) approvedTrack.truePeakLimitDbtp) && this.fadeInMs == approvedTrack.fadeInMs && this.fadeOutMs == approvedTrack.fadeOutMs && Intrinsics.areEqual(this.externalId, approvedTrack.externalId);
    }

    public int hashCode() {
        int iHashCode = ((((((((((((this.number * 31) + this.title.hashCode()) * 31) + this.artist.hashCode()) * 31) + this.licence.hashCode()) * 31) + this.credit.hashCode()) * 31) + this.relativePath.hashCode()) * 31) + this.sha256.hashCode()) * 31;
        Double d = this.preMeasuredLufs;
        int iHashCode2 = (iHashCode + (d == null ? 0 : d.hashCode())) * 31;
        Double d2 = this.preMeasuredTruePeakDbtp;
        int iHashCode3 = (((((iHashCode2 + (d2 == null ? 0 : d2.hashCode())) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.sourceStartSec)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.originalSourceStartSec)) * 31;
        Double d3 = this.targetLufs;
        int iHashCode4 = (iHashCode3 + (d3 == null ? 0 : d3.hashCode())) * 31;
        Double d4 = this.truePeakLimitDbtp;
        return ((((((iHashCode4 + (d4 != null ? d4.hashCode() : 0)) * 31) + this.fadeInMs) * 31) + this.fadeOutMs) * 31) + this.externalId.hashCode();
    }

    public String toString() {
        return "ApprovedTrack(number=" + this.number + ", title=" + this.title + ", artist=" + this.artist + ", licence=" + this.licence + ", credit=" + this.credit + ", relativePath=" + this.relativePath + ", sha256=" + this.sha256 + ", preMeasuredLufs=" + this.preMeasuredLufs + ", preMeasuredTruePeakDbtp=" + this.preMeasuredTruePeakDbtp + ", sourceStartSec=" + this.sourceStartSec + ", originalSourceStartSec=" + this.originalSourceStartSec + ", targetLufs=" + this.targetLufs + ", truePeakLimitDbtp=" + this.truePeakLimitDbtp + ", fadeInMs=" + this.fadeInMs + ", fadeOutMs=" + this.fadeOutMs + ", externalId=" + this.externalId + ")";
    }

    public ApprovedTrack(int i, String title, String artist, String licence, String credit, String relativePath, String sha256, Double d, Double d2, double d3, double d4, Double d5, Double d6, int i2, int i3, String externalId) {
        Intrinsics.checkNotNullParameter(title, "title");
        Intrinsics.checkNotNullParameter(artist, "artist");
        Intrinsics.checkNotNullParameter(licence, "licence");
        Intrinsics.checkNotNullParameter(credit, "credit");
        Intrinsics.checkNotNullParameter(relativePath, "relativePath");
        Intrinsics.checkNotNullParameter(sha256, "sha256");
        Intrinsics.checkNotNullParameter(externalId, "externalId");
        this.number = i;
        this.title = title;
        this.artist = artist;
        this.licence = licence;
        this.credit = credit;
        this.relativePath = relativePath;
        this.sha256 = sha256;
        this.preMeasuredLufs = d;
        this.preMeasuredTruePeakDbtp = d2;
        this.sourceStartSec = d3;
        this.originalSourceStartSec = d4;
        this.targetLufs = d5;
        this.truePeakLimitDbtp = d6;
        this.fadeInMs = i2;
        this.fadeOutMs = i3;
        this.externalId = externalId;
    }

    public final int getNumber() {
        return this.number;
    }

    public final String getTitle() {
        return this.title;
    }

    public final String getArtist() {
        return this.artist;
    }

    public final String getLicence() {
        return this.licence;
    }

    public final String getCredit() {
        return this.credit;
    }

    public final String getRelativePath() {
        return this.relativePath;
    }

    public final String getSha256() {
        return this.sha256;
    }

    public final Double getPreMeasuredLufs() {
        return this.preMeasuredLufs;
    }

    public final Double getPreMeasuredTruePeakDbtp() {
        return this.preMeasuredTruePeakDbtp;
    }

    public final double getSourceStartSec() {
        return this.sourceStartSec;
    }

    public final double getOriginalSourceStartSec() {
        return this.originalSourceStartSec;
    }

    public final Double getTargetLufs() {
        return this.targetLufs;
    }

    public final Double getTruePeakLimitDbtp() {
        return this.truePeakLimitDbtp;
    }

    public final int getFadeInMs() {
        return this.fadeInMs;
    }

    public final int getFadeOutMs() {
        return this.fadeOutMs;
    }

    /* JADX WARN: Illegal instructions before constructor call */
    public /* synthetic */ ApprovedTrack(int i, String str, String str2, String str3, String str4, String str5, String str6, Double d, Double d2, double d3, double d4, Double d5, Double d6, int i2, int i3, String str7, int i4, DefaultConstructorMarker defaultConstructorMarker) {
        Double d7 = (i4 & 128) != 0 ? null : d;
        Double d8 = (i4 & 256) != 0 ? null : d2;
        double d9 = (i4 & 512) != 0 ? 0.0d : d3;
        this(i, str, str2, str3, str4, str5, str6, d7, d8, d9, (i4 & 1024) != 0 ? d9 : d4, (i4 & 2048) != 0 ? null : d5, (i4 & 4096) != 0 ? null : d6, (i4 & 8192) != 0 ? 0 : i2, (i4 & 16384) != 0 ? 0 : i3, (i4 & 32768) != 0 ? "" : str7);
    }

    public final String getExternalId() {
        return this.externalId;
    }
}
