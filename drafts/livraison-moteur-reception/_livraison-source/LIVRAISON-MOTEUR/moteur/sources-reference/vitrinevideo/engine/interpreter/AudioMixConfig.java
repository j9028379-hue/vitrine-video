package com.vitrinevideo.engine.interpreter;

import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: RenderPlan.kt */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0006\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\bS\b\u0086\b\u0018\u00002\u00020\u0001B\u0083\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0007\u0012\b\b\u0002\u0010\b\u001a\u00020\u0007\u0012\b\b\u0002\u0010\t\u001a\u00020\u0007\u0012\b\b\u0002\u0010\n\u001a\u00020\u000b\u0012\b\b\u0002\u0010\f\u001a\u00020\u000b\u0012\b\b\u0002\u0010\r\u001a\u00020\u0007\u0012\b\b\u0002\u0010\u000e\u001a\u00020\u0007\u0012\n\b\u0002\u0010\u000f\u001a\u0004\u0018\u00010\u0007\u0012\n\b\u0002\u0010\u0010\u001a\u0004\u0018\u00010\u0007\u0012\b\b\u0002\u0010\u0011\u001a\u00020\u0007\u0012\b\b\u0002\u0010\u0012\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0013\u001a\u00020\u0003\u0012\n\b\u0002\u0010\u0014\u001a\u0004\u0018\u00010\u0007\u0012\b\b\u0002\u0010\u0015\u001a\u00020\u0003\u0012\n\b\u0002\u0010\u0016\u001a\u0004\u0018\u00010\u0007\u0012\n\b\u0002\u0010\u0017\u001a\u0004\u0018\u00010\u0007\u0012\n\b\u0002\u0010\u0018\u001a\u0004\u0018\u00010\u000b\u0012\b\b\u0002\u0010\u0019\u001a\u00020\u000b\u0012\b\b\u0002\u0010\u001a\u001a\u00020\u000b\u0012\b\b\u0002\u0010\u001b\u001a\u00020\u000b\u0012\n\b\u0002\u0010\u001c\u001a\u0004\u0018\u00010\u0007\u0012\n\b\u0002\u0010\u001d\u001a\u0004\u0018\u00010\u0007¢\u0006\u0004\b\u001e\u0010\u001fJ\t\u0010@\u001a\u00020\u0003HÆ\u0003J\t\u0010A\u001a\u00020\u0005HÆ\u0003J\t\u0010B\u001a\u00020\u0007HÆ\u0003J\t\u0010C\u001a\u00020\u0007HÆ\u0003J\t\u0010D\u001a\u00020\u0007HÆ\u0003J\t\u0010E\u001a\u00020\u000bHÆ\u0003J\t\u0010F\u001a\u00020\u000bHÆ\u0003J\t\u0010G\u001a\u00020\u0007HÆ\u0003J\t\u0010H\u001a\u00020\u0007HÆ\u0003J\u0010\u0010I\u001a\u0004\u0018\u00010\u0007HÆ\u0003¢\u0006\u0002\u0010.J\u0010\u0010J\u001a\u0004\u0018\u00010\u0007HÆ\u0003¢\u0006\u0002\u0010.J\t\u0010K\u001a\u00020\u0007HÆ\u0003J\t\u0010L\u001a\u00020\u0003HÆ\u0003J\t\u0010M\u001a\u00020\u0003HÆ\u0003J\u0010\u0010N\u001a\u0004\u0018\u00010\u0007HÆ\u0003¢\u0006\u0002\u0010.J\t\u0010O\u001a\u00020\u0003HÆ\u0003J\u0010\u0010P\u001a\u0004\u0018\u00010\u0007HÆ\u0003¢\u0006\u0002\u0010.J\u0010\u0010Q\u001a\u0004\u0018\u00010\u0007HÆ\u0003¢\u0006\u0002\u0010.J\u0010\u0010R\u001a\u0004\u0018\u00010\u000bHÆ\u0003¢\u0006\u0002\u00109J\t\u0010S\u001a\u00020\u000bHÆ\u0003J\t\u0010T\u001a\u00020\u000bHÆ\u0003J\t\u0010U\u001a\u00020\u000bHÆ\u0003J\u0010\u0010V\u001a\u0004\u0018\u00010\u0007HÆ\u0003¢\u0006\u0002\u0010.J\u0010\u0010W\u001a\u0004\u0018\u00010\u0007HÆ\u0003¢\u0006\u0002\u0010.J\u008e\u0002\u0010X\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00072\b\b\u0002\u0010\b\u001a\u00020\u00072\b\b\u0002\u0010\t\u001a\u00020\u00072\b\b\u0002\u0010\n\u001a\u00020\u000b2\b\b\u0002\u0010\f\u001a\u00020\u000b2\b\b\u0002\u0010\r\u001a\u00020\u00072\b\b\u0002\u0010\u000e\u001a\u00020\u00072\n\b\u0002\u0010\u000f\u001a\u0004\u0018\u00010\u00072\n\b\u0002\u0010\u0010\u001a\u0004\u0018\u00010\u00072\b\b\u0002\u0010\u0011\u001a\u00020\u00072\b\b\u0002\u0010\u0012\u001a\u00020\u00032\b\b\u0002\u0010\u0013\u001a\u00020\u00032\n\b\u0002\u0010\u0014\u001a\u0004\u0018\u00010\u00072\b\b\u0002\u0010\u0015\u001a\u00020\u00032\n\b\u0002\u0010\u0016\u001a\u0004\u0018\u00010\u00072\n\b\u0002\u0010\u0017\u001a\u0004\u0018\u00010\u00072\n\b\u0002\u0010\u0018\u001a\u0004\u0018\u00010\u000b2\b\b\u0002\u0010\u0019\u001a\u00020\u000b2\b\b\u0002\u0010\u001a\u001a\u00020\u000b2\b\b\u0002\u0010\u001b\u001a\u00020\u000b2\n\b\u0002\u0010\u001c\u001a\u0004\u0018\u00010\u00072\n\b\u0002\u0010\u001d\u001a\u0004\u0018\u00010\u0007HÆ\u0001¢\u0006\u0002\u0010YJ\u0013\u0010Z\u001a\u00020\u00052\b\u0010[\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\\\u001a\u00020\u000bHÖ\u0001J\t\u0010]\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b \u0010!R\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\"\u0010#R\u0011\u0010\u0006\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b$\u0010%R\u0011\u0010\b\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b&\u0010%R\u0011\u0010\t\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b'\u0010%R\u0011\u0010\n\u001a\u00020\u000b¢\u0006\b\n\u0000\u001a\u0004\b(\u0010)R\u0011\u0010\f\u001a\u00020\u000b¢\u0006\b\n\u0000\u001a\u0004\b*\u0010)R\u0011\u0010\r\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b+\u0010%R\u0011\u0010\u000e\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b,\u0010%R\u0015\u0010\u000f\u001a\u0004\u0018\u00010\u0007¢\u0006\n\n\u0002\u0010/\u001a\u0004\b-\u0010.R\u0015\u0010\u0010\u001a\u0004\u0018\u00010\u0007¢\u0006\n\n\u0002\u0010/\u001a\u0004\b0\u0010.R\u0011\u0010\u0011\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b1\u0010%R\u0011\u0010\u0012\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b2\u0010!R\u0011\u0010\u0013\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b3\u0010!R\u0015\u0010\u0014\u001a\u0004\u0018\u00010\u0007¢\u0006\n\n\u0002\u0010/\u001a\u0004\b4\u0010.R\u0011\u0010\u0015\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b5\u0010!R\u0015\u0010\u0016\u001a\u0004\u0018\u00010\u0007¢\u0006\n\n\u0002\u0010/\u001a\u0004\b6\u0010.R\u0015\u0010\u0017\u001a\u0004\u0018\u00010\u0007¢\u0006\n\n\u0002\u0010/\u001a\u0004\b7\u0010.R\u0015\u0010\u0018\u001a\u0004\u0018\u00010\u000b¢\u0006\n\n\u0002\u0010:\u001a\u0004\b8\u00109R\u0011\u0010\u0019\u001a\u00020\u000b¢\u0006\b\n\u0000\u001a\u0004\b;\u0010)R\u0011\u0010\u001a\u001a\u00020\u000b¢\u0006\b\n\u0000\u001a\u0004\b<\u0010)R\u0011\u0010\u001b\u001a\u00020\u000b¢\u0006\b\n\u0000\u001a\u0004\b=\u0010)R\u0015\u0010\u001c\u001a\u0004\u0018\u00010\u0007¢\u0006\n\n\u0002\u0010/\u001a\u0004\b>\u0010.R\u0015\u0010\u001d\u001a\u0004\u0018\u00010\u0007¢\u0006\n\n\u0002\u0010/\u001a\u0004\b?\u0010.¨\u0006^"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/AudioMixConfig;", "", "profileId", "", "includeCaptureVoice", "", "targetLufs", "", "bgGainDb", "underSpeechGainDb", "attackMs", "", "releaseMs", "speechMarginDb", "peakLimitDb", "minimumVoiceMusicGapDb", "duckDepthDb", "voiceGainDb", "attackCurve", "releaseCurve", "truePeakMaxDbtp", "deliveryFormat", "minimumSpeechToMusicDb", "voiceVadThresholdDbfs", "voiceHoldMs", "musicFadeInMs", "musicFadeOutMs", "musicDurationMs", "sourceMusicLufs", "sourceMusicTruePeakDbtp", "<init>", "(Ljava/lang/String;ZDDDIIDDLjava/lang/Double;Ljava/lang/Double;DLjava/lang/String;Ljava/lang/String;Ljava/lang/Double;Ljava/lang/String;Ljava/lang/Double;Ljava/lang/Double;Ljava/lang/Integer;IIILjava/lang/Double;Ljava/lang/Double;)V", "getProfileId", "()Ljava/lang/String;", "getIncludeCaptureVoice", "()Z", "getTargetLufs", "()D", "getBgGainDb", "getUnderSpeechGainDb", "getAttackMs", "()I", "getReleaseMs", "getSpeechMarginDb", "getPeakLimitDb", "getMinimumVoiceMusicGapDb", "()Ljava/lang/Double;", "Ljava/lang/Double;", "getDuckDepthDb", "getVoiceGainDb", "getAttackCurve", "getReleaseCurve", "getTruePeakMaxDbtp", "getDeliveryFormat", "getMinimumSpeechToMusicDb", "getVoiceVadThresholdDbfs", "getVoiceHoldMs", "()Ljava/lang/Integer;", "Ljava/lang/Integer;", "getMusicFadeInMs", "getMusicFadeOutMs", "getMusicDurationMs", "getSourceMusicLufs", "getSourceMusicTruePeakDbtp", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "component10", "component11", "component12", "component13", "component14", "component15", "component16", "component17", "component18", "component19", "component20", "component21", "component22", "component23", "component24", "copy", "(Ljava/lang/String;ZDDDIIDDLjava/lang/Double;Ljava/lang/Double;DLjava/lang/String;Ljava/lang/String;Ljava/lang/Double;Ljava/lang/String;Ljava/lang/Double;Ljava/lang/Double;Ljava/lang/Integer;IIILjava/lang/Double;Ljava/lang/Double;)Lcom/vitrinevideo/engine/interpreter/AudioMixConfig;", "equals", "other", "hashCode", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class AudioMixConfig {
    private final String attackCurve;
    private final int attackMs;
    private final double bgGainDb;
    private final String deliveryFormat;
    private final Double duckDepthDb;
    private final boolean includeCaptureVoice;
    private final Double minimumSpeechToMusicDb;
    private final Double minimumVoiceMusicGapDb;
    private final int musicDurationMs;
    private final int musicFadeInMs;
    private final int musicFadeOutMs;
    private final double peakLimitDb;
    private final String profileId;
    private final String releaseCurve;
    private final int releaseMs;
    private final Double sourceMusicLufs;
    private final Double sourceMusicTruePeakDbtp;
    private final double speechMarginDb;
    private final double targetLufs;
    private final Double truePeakMaxDbtp;
    private final double underSpeechGainDb;
    private final double voiceGainDb;
    private final Integer voiceHoldMs;
    private final Double voiceVadThresholdDbfs;

    /* renamed from: component1, reason: from getter */
    public final String getProfileId() {
        return this.profileId;
    }

    /* renamed from: component10, reason: from getter */
    public final Double getMinimumVoiceMusicGapDb() {
        return this.minimumVoiceMusicGapDb;
    }

    /* renamed from: component11, reason: from getter */
    public final Double getDuckDepthDb() {
        return this.duckDepthDb;
    }

    /* renamed from: component12, reason: from getter */
    public final double getVoiceGainDb() {
        return this.voiceGainDb;
    }

    /* renamed from: component13, reason: from getter */
    public final String getAttackCurve() {
        return this.attackCurve;
    }

    /* renamed from: component14, reason: from getter */
    public final String getReleaseCurve() {
        return this.releaseCurve;
    }

    /* renamed from: component15, reason: from getter */
    public final Double getTruePeakMaxDbtp() {
        return this.truePeakMaxDbtp;
    }

    /* renamed from: component16, reason: from getter */
    public final String getDeliveryFormat() {
        return this.deliveryFormat;
    }

    /* renamed from: component17, reason: from getter */
    public final Double getMinimumSpeechToMusicDb() {
        return this.minimumSpeechToMusicDb;
    }

    /* renamed from: component18, reason: from getter */
    public final Double getVoiceVadThresholdDbfs() {
        return this.voiceVadThresholdDbfs;
    }

    /* renamed from: component19, reason: from getter */
    public final Integer getVoiceHoldMs() {
        return this.voiceHoldMs;
    }

    /* renamed from: component2, reason: from getter */
    public final boolean getIncludeCaptureVoice() {
        return this.includeCaptureVoice;
    }

    /* renamed from: component20, reason: from getter */
    public final int getMusicFadeInMs() {
        return this.musicFadeInMs;
    }

    /* renamed from: component21, reason: from getter */
    public final int getMusicFadeOutMs() {
        return this.musicFadeOutMs;
    }

    /* renamed from: component22, reason: from getter */
    public final int getMusicDurationMs() {
        return this.musicDurationMs;
    }

    /* renamed from: component23, reason: from getter */
    public final Double getSourceMusicLufs() {
        return this.sourceMusicLufs;
    }

    /* renamed from: component24, reason: from getter */
    public final Double getSourceMusicTruePeakDbtp() {
        return this.sourceMusicTruePeakDbtp;
    }

    /* renamed from: component3, reason: from getter */
    public final double getTargetLufs() {
        return this.targetLufs;
    }

    /* renamed from: component4, reason: from getter */
    public final double getBgGainDb() {
        return this.bgGainDb;
    }

    /* renamed from: component5, reason: from getter */
    public final double getUnderSpeechGainDb() {
        return this.underSpeechGainDb;
    }

    /* renamed from: component6, reason: from getter */
    public final int getAttackMs() {
        return this.attackMs;
    }

    /* renamed from: component7, reason: from getter */
    public final int getReleaseMs() {
        return this.releaseMs;
    }

    /* renamed from: component8, reason: from getter */
    public final double getSpeechMarginDb() {
        return this.speechMarginDb;
    }

    /* renamed from: component9, reason: from getter */
    public final double getPeakLimitDb() {
        return this.peakLimitDb;
    }

    public final AudioMixConfig copy(String profileId, boolean includeCaptureVoice, double targetLufs, double bgGainDb, double underSpeechGainDb, int attackMs, int releaseMs, double speechMarginDb, double peakLimitDb, Double minimumVoiceMusicGapDb, Double duckDepthDb, double voiceGainDb, String attackCurve, String releaseCurve, Double truePeakMaxDbtp, String deliveryFormat, Double minimumSpeechToMusicDb, Double voiceVadThresholdDbfs, Integer voiceHoldMs, int musicFadeInMs, int musicFadeOutMs, int musicDurationMs, Double sourceMusicLufs, Double sourceMusicTruePeakDbtp) {
        Intrinsics.checkNotNullParameter(profileId, "profileId");
        Intrinsics.checkNotNullParameter(attackCurve, "attackCurve");
        Intrinsics.checkNotNullParameter(releaseCurve, "releaseCurve");
        Intrinsics.checkNotNullParameter(deliveryFormat, "deliveryFormat");
        return new AudioMixConfig(profileId, includeCaptureVoice, targetLufs, bgGainDb, underSpeechGainDb, attackMs, releaseMs, speechMarginDb, peakLimitDb, minimumVoiceMusicGapDb, duckDepthDb, voiceGainDb, attackCurve, releaseCurve, truePeakMaxDbtp, deliveryFormat, minimumSpeechToMusicDb, voiceVadThresholdDbfs, voiceHoldMs, musicFadeInMs, musicFadeOutMs, musicDurationMs, sourceMusicLufs, sourceMusicTruePeakDbtp);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof AudioMixConfig)) {
            return false;
        }
        AudioMixConfig audioMixConfig = (AudioMixConfig) other;
        return Intrinsics.areEqual(this.profileId, audioMixConfig.profileId) && this.includeCaptureVoice == audioMixConfig.includeCaptureVoice && Double.compare(this.targetLufs, audioMixConfig.targetLufs) == 0 && Double.compare(this.bgGainDb, audioMixConfig.bgGainDb) == 0 && Double.compare(this.underSpeechGainDb, audioMixConfig.underSpeechGainDb) == 0 && this.attackMs == audioMixConfig.attackMs && this.releaseMs == audioMixConfig.releaseMs && Double.compare(this.speechMarginDb, audioMixConfig.speechMarginDb) == 0 && Double.compare(this.peakLimitDb, audioMixConfig.peakLimitDb) == 0 && Intrinsics.areEqual((Object) this.minimumVoiceMusicGapDb, (Object) audioMixConfig.minimumVoiceMusicGapDb) && Intrinsics.areEqual((Object) this.duckDepthDb, (Object) audioMixConfig.duckDepthDb) && Double.compare(this.voiceGainDb, audioMixConfig.voiceGainDb) == 0 && Intrinsics.areEqual(this.attackCurve, audioMixConfig.attackCurve) && Intrinsics.areEqual(this.releaseCurve, audioMixConfig.releaseCurve) && Intrinsics.areEqual((Object) this.truePeakMaxDbtp, (Object) audioMixConfig.truePeakMaxDbtp) && Intrinsics.areEqual(this.deliveryFormat, audioMixConfig.deliveryFormat) && Intrinsics.areEqual((Object) this.minimumSpeechToMusicDb, (Object) audioMixConfig.minimumSpeechToMusicDb) && Intrinsics.areEqual((Object) this.voiceVadThresholdDbfs, (Object) audioMixConfig.voiceVadThresholdDbfs) && Intrinsics.areEqual(this.voiceHoldMs, audioMixConfig.voiceHoldMs) && this.musicFadeInMs == audioMixConfig.musicFadeInMs && this.musicFadeOutMs == audioMixConfig.musicFadeOutMs && this.musicDurationMs == audioMixConfig.musicDurationMs && Intrinsics.areEqual((Object) this.sourceMusicLufs, (Object) audioMixConfig.sourceMusicLufs) && Intrinsics.areEqual((Object) this.sourceMusicTruePeakDbtp, (Object) audioMixConfig.sourceMusicTruePeakDbtp);
    }

    public int hashCode() {
        int iHashCode = ((((((((((((((((this.profileId.hashCode() * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.includeCaptureVoice)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.targetLufs)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.bgGainDb)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.underSpeechGainDb)) * 31) + this.attackMs) * 31) + this.releaseMs) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.speechMarginDb)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.peakLimitDb)) * 31;
        Double d = this.minimumVoiceMusicGapDb;
        int iHashCode2 = (iHashCode + (d == null ? 0 : d.hashCode())) * 31;
        Double d2 = this.duckDepthDb;
        int iHashCode3 = (((((((iHashCode2 + (d2 == null ? 0 : d2.hashCode())) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.voiceGainDb)) * 31) + this.attackCurve.hashCode()) * 31) + this.releaseCurve.hashCode()) * 31;
        Double d3 = this.truePeakMaxDbtp;
        int iHashCode4 = (((iHashCode3 + (d3 == null ? 0 : d3.hashCode())) * 31) + this.deliveryFormat.hashCode()) * 31;
        Double d4 = this.minimumSpeechToMusicDb;
        int iHashCode5 = (iHashCode4 + (d4 == null ? 0 : d4.hashCode())) * 31;
        Double d5 = this.voiceVadThresholdDbfs;
        int iHashCode6 = (iHashCode5 + (d5 == null ? 0 : d5.hashCode())) * 31;
        Integer num = this.voiceHoldMs;
        int iHashCode7 = (((((((iHashCode6 + (num == null ? 0 : num.hashCode())) * 31) + this.musicFadeInMs) * 31) + this.musicFadeOutMs) * 31) + this.musicDurationMs) * 31;
        Double d6 = this.sourceMusicLufs;
        int iHashCode8 = (iHashCode7 + (d6 == null ? 0 : d6.hashCode())) * 31;
        Double d7 = this.sourceMusicTruePeakDbtp;
        return iHashCode8 + (d7 != null ? d7.hashCode() : 0);
    }

    public String toString() {
        return "AudioMixConfig(profileId=" + this.profileId + ", includeCaptureVoice=" + this.includeCaptureVoice + ", targetLufs=" + this.targetLufs + ", bgGainDb=" + this.bgGainDb + ", underSpeechGainDb=" + this.underSpeechGainDb + ", attackMs=" + this.attackMs + ", releaseMs=" + this.releaseMs + ", speechMarginDb=" + this.speechMarginDb + ", peakLimitDb=" + this.peakLimitDb + ", minimumVoiceMusicGapDb=" + this.minimumVoiceMusicGapDb + ", duckDepthDb=" + this.duckDepthDb + ", voiceGainDb=" + this.voiceGainDb + ", attackCurve=" + this.attackCurve + ", releaseCurve=" + this.releaseCurve + ", truePeakMaxDbtp=" + this.truePeakMaxDbtp + ", deliveryFormat=" + this.deliveryFormat + ", minimumSpeechToMusicDb=" + this.minimumSpeechToMusicDb + ", voiceVadThresholdDbfs=" + this.voiceVadThresholdDbfs + ", voiceHoldMs=" + this.voiceHoldMs + ", musicFadeInMs=" + this.musicFadeInMs + ", musicFadeOutMs=" + this.musicFadeOutMs + ", musicDurationMs=" + this.musicDurationMs + ", sourceMusicLufs=" + this.sourceMusicLufs + ", sourceMusicTruePeakDbtp=" + this.sourceMusicTruePeakDbtp + ")";
    }

    public AudioMixConfig(String profileId, boolean z, double d, double d2, double d3, int i, int i2, double d4, double d5, Double d6, Double d7, double d8, String attackCurve, String releaseCurve, Double d9, String deliveryFormat, Double d10, Double d11, Integer num, int i3, int i4, int i5, Double d12, Double d13) {
        Intrinsics.checkNotNullParameter(profileId, "profileId");
        Intrinsics.checkNotNullParameter(attackCurve, "attackCurve");
        Intrinsics.checkNotNullParameter(releaseCurve, "releaseCurve");
        Intrinsics.checkNotNullParameter(deliveryFormat, "deliveryFormat");
        this.profileId = profileId;
        this.includeCaptureVoice = z;
        this.targetLufs = d;
        this.bgGainDb = d2;
        this.underSpeechGainDb = d3;
        this.attackMs = i;
        this.releaseMs = i2;
        this.speechMarginDb = d4;
        this.peakLimitDb = d5;
        this.minimumVoiceMusicGapDb = d6;
        this.duckDepthDb = d7;
        this.voiceGainDb = d8;
        this.attackCurve = attackCurve;
        this.releaseCurve = releaseCurve;
        this.truePeakMaxDbtp = d9;
        this.deliveryFormat = deliveryFormat;
        this.minimumSpeechToMusicDb = d10;
        this.voiceVadThresholdDbfs = d11;
        this.voiceHoldMs = num;
        this.musicFadeInMs = i3;
        this.musicFadeOutMs = i4;
        this.musicDurationMs = i5;
        this.sourceMusicLufs = d12;
        this.sourceMusicTruePeakDbtp = d13;
    }

    public /* synthetic */ AudioMixConfig(String str, boolean z, double d, double d2, double d3, int i, int i2, double d4, double d5, Double d6, Double d7, double d8, String str2, String str3, Double d9, String str4, Double d10, Double d11, Integer num, int i3, int i4, int i5, Double d12, Double d13, int i6, DefaultConstructorMarker defaultConstructorMarker) {
        this(str, z, (i6 & 4) != 0 ? -16.0d : d, (i6 & 8) != 0 ? -3.0d : d2, (i6 & 16) != 0 ? -10.0d : d3, (i6 & 32) != 0 ? 120 : i, (i6 & 64) != 0 ? 450 : i2, (i6 & 128) != 0 ? -6.0d : d4, (i6 & 256) != 0 ? -2.6d : d5, (i6 & 512) != 0 ? null : d6, (i6 & 1024) != 0 ? null : d7, (i6 & 2048) != 0 ? 0.0d : d8, (i6 & 4096) != 0 ? "" : str2, (i6 & 8192) != 0 ? "" : str3, (i6 & 16384) != 0 ? null : d9, (32768 & i6) != 0 ? "" : str4, (65536 & i6) != 0 ? null : d10, (131072 & i6) != 0 ? null : d11, (262144 & i6) != 0 ? null : num, (524288 & i6) != 0 ? 0 : i3, (1048576 & i6) != 0 ? 0 : i4, (2097152 & i6) != 0 ? 0 : i5, (4194304 & i6) != 0 ? null : d12, (i6 & 8388608) != 0 ? null : d13);
    }

    public final String getProfileId() {
        return this.profileId;
    }

    public final boolean getIncludeCaptureVoice() {
        return this.includeCaptureVoice;
    }

    public final double getTargetLufs() {
        return this.targetLufs;
    }

    public final double getBgGainDb() {
        return this.bgGainDb;
    }

    public final double getUnderSpeechGainDb() {
        return this.underSpeechGainDb;
    }

    public final int getAttackMs() {
        return this.attackMs;
    }

    public final int getReleaseMs() {
        return this.releaseMs;
    }

    public final double getSpeechMarginDb() {
        return this.speechMarginDb;
    }

    public final double getPeakLimitDb() {
        return this.peakLimitDb;
    }

    public final Double getMinimumVoiceMusicGapDb() {
        return this.minimumVoiceMusicGapDb;
    }

    public final Double getDuckDepthDb() {
        return this.duckDepthDb;
    }

    public final double getVoiceGainDb() {
        return this.voiceGainDb;
    }

    public final String getAttackCurve() {
        return this.attackCurve;
    }

    public final String getReleaseCurve() {
        return this.releaseCurve;
    }

    public final Double getTruePeakMaxDbtp() {
        return this.truePeakMaxDbtp;
    }

    public final String getDeliveryFormat() {
        return this.deliveryFormat;
    }

    public final Double getMinimumSpeechToMusicDb() {
        return this.minimumSpeechToMusicDb;
    }

    public final Double getVoiceVadThresholdDbfs() {
        return this.voiceVadThresholdDbfs;
    }

    public final Integer getVoiceHoldMs() {
        return this.voiceHoldMs;
    }

    public final int getMusicFadeInMs() {
        return this.musicFadeInMs;
    }

    public final int getMusicFadeOutMs() {
        return this.musicFadeOutMs;
    }

    public final int getMusicDurationMs() {
        return this.musicDurationMs;
    }

    public final Double getSourceMusicLufs() {
        return this.sourceMusicLufs;
    }

    public final Double getSourceMusicTruePeakDbtp() {
        return this.sourceMusicTruePeakDbtp;
    }
}
