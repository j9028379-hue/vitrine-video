package com.vitrinevideo.engine.api;

import androidx.camera.video.AudioStats;
import androidx.media3.extractor.DtsUtil;
import androidx.media3.extractor.OpusUtil;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* compiled from: EngineConfig.kt */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0007\n\u0002\u0010\u0006\n\u0002\b$\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001B\u007f\u0012\b\b\u0002\u0010\u0002\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0004\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u0007\u001a\u00020\b\u0012\b\b\u0002\u0010\t\u001a\u00020\b\u0012\b\b\u0002\u0010\n\u001a\u00020\b\u0012\b\b\u0002\u0010\u000b\u001a\u00020\u0005\u0012\b\b\u0002\u0010\f\u001a\u00020\u0005\u0012\b\b\u0002\u0010\r\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u000e\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u000f\u001a\u00020\u0010\u0012\b\b\u0002\u0010\u0011\u001a\u00020\b¢\u0006\u0004\b\u0012\u0010\u0013J\t\u0010$\u001a\u00020\u0003HÆ\u0003J\t\u0010%\u001a\u00020\u0005HÆ\u0003J\t\u0010&\u001a\u00020\u0005HÆ\u0003J\t\u0010'\u001a\u00020\bHÆ\u0003J\t\u0010(\u001a\u00020\bHÆ\u0003J\t\u0010)\u001a\u00020\bHÆ\u0003J\t\u0010*\u001a\u00020\u0005HÆ\u0003J\t\u0010+\u001a\u00020\u0005HÆ\u0003J\t\u0010,\u001a\u00020\u0005HÆ\u0003J\t\u0010-\u001a\u00020\u0005HÆ\u0003J\t\u0010.\u001a\u00020\u0010HÆ\u0003J\t\u0010/\u001a\u00020\bHÆ\u0003J\u0081\u0001\u00100\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00052\b\b\u0002\u0010\u0007\u001a\u00020\b2\b\b\u0002\u0010\t\u001a\u00020\b2\b\b\u0002\u0010\n\u001a\u00020\b2\b\b\u0002\u0010\u000b\u001a\u00020\u00052\b\b\u0002\u0010\f\u001a\u00020\u00052\b\b\u0002\u0010\r\u001a\u00020\u00052\b\b\u0002\u0010\u000e\u001a\u00020\u00052\b\b\u0002\u0010\u000f\u001a\u00020\u00102\b\b\u0002\u0010\u0011\u001a\u00020\bHÆ\u0001J\u0013\u00101\u001a\u00020\b2\b\u00102\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u00103\u001a\u00020\u0005HÖ\u0001J\t\u00104\u001a\u000205HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0015R\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0017R\u0011\u0010\u0006\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0017R\u0011\u0010\u0007\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\u0019\u0010\u001aR\u0011\u0010\t\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u001aR\u0011\u0010\n\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\u001c\u0010\u001aR\u0011\u0010\u000b\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u001d\u0010\u0017R\u0011\u0010\f\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u001e\u0010\u0017R\u0011\u0010\r\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u001f\u0010\u0017R\u0011\u0010\u000e\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b \u0010\u0017R\u0011\u0010\u000f\u001a\u00020\u0010¢\u0006\b\n\u0000\u001a\u0004\b!\u0010\"R\u0011\u0010\u0011\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b#\u0010\u001a¨\u00066"}, d2 = {"Lcom/vitrinevideo/engine/api/EngineConfig;", "", "minFreeStorageBytes", "", "lowRamThresholdMb", "", "maxSimultaneousDecoders", "preferHardwareEncoder", "", "preferBaselineH264Profile", "allowSoftwareFallback", "audioSampleRateHz", "audioChannels", "audioBitrateBps", "videoBitrateBps", "durationToleranceSec", "", "cleanTempOnStart", "<init>", "(JIIZZZIIIIDZ)V", "getMinFreeStorageBytes", "()J", "getLowRamThresholdMb", "()I", "getMaxSimultaneousDecoders", "getPreferHardwareEncoder", "()Z", "getPreferBaselineH264Profile", "getAllowSoftwareFallback", "getAudioSampleRateHz", "getAudioChannels", "getAudioBitrateBps", "getVideoBitrateBps", "getDurationToleranceSec", "()D", "getCleanTempOnStart", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "component10", "component11", "component12", "copy", "equals", "other", "hashCode", "toString", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class EngineConfig {
    private final boolean allowSoftwareFallback;
    private final int audioBitrateBps;
    private final int audioChannels;
    private final int audioSampleRateHz;
    private final boolean cleanTempOnStart;
    private final double durationToleranceSec;
    private final int lowRamThresholdMb;
    private final int maxSimultaneousDecoders;
    private final long minFreeStorageBytes;
    private final boolean preferBaselineH264Profile;
    private final boolean preferHardwareEncoder;
    private final int videoBitrateBps;

    public EngineConfig() {
        this(0L, 0, 0, false, false, false, 0, 0, 0, 0, AudioStats.AUDIO_AMPLITUDE_NONE, false, 4095, null);
    }

    /* renamed from: component1, reason: from getter */
    public final long getMinFreeStorageBytes() {
        return this.minFreeStorageBytes;
    }

    /* renamed from: component10, reason: from getter */
    public final int getVideoBitrateBps() {
        return this.videoBitrateBps;
    }

    /* renamed from: component11, reason: from getter */
    public final double getDurationToleranceSec() {
        return this.durationToleranceSec;
    }

    /* renamed from: component12, reason: from getter */
    public final boolean getCleanTempOnStart() {
        return this.cleanTempOnStart;
    }

    /* renamed from: component2, reason: from getter */
    public final int getLowRamThresholdMb() {
        return this.lowRamThresholdMb;
    }

    /* renamed from: component3, reason: from getter */
    public final int getMaxSimultaneousDecoders() {
        return this.maxSimultaneousDecoders;
    }

    /* renamed from: component4, reason: from getter */
    public final boolean getPreferHardwareEncoder() {
        return this.preferHardwareEncoder;
    }

    /* renamed from: component5, reason: from getter */
    public final boolean getPreferBaselineH264Profile() {
        return this.preferBaselineH264Profile;
    }

    /* renamed from: component6, reason: from getter */
    public final boolean getAllowSoftwareFallback() {
        return this.allowSoftwareFallback;
    }

    /* renamed from: component7, reason: from getter */
    public final int getAudioSampleRateHz() {
        return this.audioSampleRateHz;
    }

    /* renamed from: component8, reason: from getter */
    public final int getAudioChannels() {
        return this.audioChannels;
    }

    /* renamed from: component9, reason: from getter */
    public final int getAudioBitrateBps() {
        return this.audioBitrateBps;
    }

    public final EngineConfig copy(long minFreeStorageBytes, int lowRamThresholdMb, int maxSimultaneousDecoders, boolean preferHardwareEncoder, boolean preferBaselineH264Profile, boolean allowSoftwareFallback, int audioSampleRateHz, int audioChannels, int audioBitrateBps, int videoBitrateBps, double durationToleranceSec, boolean cleanTempOnStart) {
        return new EngineConfig(minFreeStorageBytes, lowRamThresholdMb, maxSimultaneousDecoders, preferHardwareEncoder, preferBaselineH264Profile, allowSoftwareFallback, audioSampleRateHz, audioChannels, audioBitrateBps, videoBitrateBps, durationToleranceSec, cleanTempOnStart);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof EngineConfig)) {
            return false;
        }
        EngineConfig engineConfig = (EngineConfig) other;
        return this.minFreeStorageBytes == engineConfig.minFreeStorageBytes && this.lowRamThresholdMb == engineConfig.lowRamThresholdMb && this.maxSimultaneousDecoders == engineConfig.maxSimultaneousDecoders && this.preferHardwareEncoder == engineConfig.preferHardwareEncoder && this.preferBaselineH264Profile == engineConfig.preferBaselineH264Profile && this.allowSoftwareFallback == engineConfig.allowSoftwareFallback && this.audioSampleRateHz == engineConfig.audioSampleRateHz && this.audioChannels == engineConfig.audioChannels && this.audioBitrateBps == engineConfig.audioBitrateBps && this.videoBitrateBps == engineConfig.videoBitrateBps && Double.compare(this.durationToleranceSec, engineConfig.durationToleranceSec) == 0 && this.cleanTempOnStart == engineConfig.cleanTempOnStart;
    }

    public int hashCode() {
        return (((((((((((((((((((((EngineConfig$$ExternalSyntheticBackport0.m(this.minFreeStorageBytes) * 31) + this.lowRamThresholdMb) * 31) + this.maxSimultaneousDecoders) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.preferHardwareEncoder)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.preferBaselineH264Profile)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.allowSoftwareFallback)) * 31) + this.audioSampleRateHz) * 31) + this.audioChannels) * 31) + this.audioBitrateBps) * 31) + this.videoBitrateBps) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.durationToleranceSec)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.cleanTempOnStart);
    }

    public String toString() {
        return "EngineConfig(minFreeStorageBytes=" + this.minFreeStorageBytes + ", lowRamThresholdMb=" + this.lowRamThresholdMb + ", maxSimultaneousDecoders=" + this.maxSimultaneousDecoders + ", preferHardwareEncoder=" + this.preferHardwareEncoder + ", preferBaselineH264Profile=" + this.preferBaselineH264Profile + ", allowSoftwareFallback=" + this.allowSoftwareFallback + ", audioSampleRateHz=" + this.audioSampleRateHz + ", audioChannels=" + this.audioChannels + ", audioBitrateBps=" + this.audioBitrateBps + ", videoBitrateBps=" + this.videoBitrateBps + ", durationToleranceSec=" + this.durationToleranceSec + ", cleanTempOnStart=" + this.cleanTempOnStart + ")";
    }

    public EngineConfig(long j, int i, int i2, boolean z, boolean z2, boolean z3, int i3, int i4, int i5, int i6, double d, boolean z4) {
        this.minFreeStorageBytes = j;
        this.lowRamThresholdMb = i;
        this.maxSimultaneousDecoders = i2;
        this.preferHardwareEncoder = z;
        this.preferBaselineH264Profile = z2;
        this.allowSoftwareFallback = z3;
        this.audioSampleRateHz = i3;
        this.audioChannels = i4;
        this.audioBitrateBps = i5;
        this.videoBitrateBps = i6;
        this.durationToleranceSec = d;
        this.cleanTempOnStart = z4;
    }

    public /* synthetic */ EngineConfig(long j, int i, int i2, boolean z, boolean z2, boolean z3, int i3, int i4, int i5, int i6, double d, boolean z4, int i7, DefaultConstructorMarker defaultConstructorMarker) {
        this((i7 & 1) != 0 ? 157286400L : j, (i7 & 2) != 0 ? 2048 : i, (i7 & 4) != 0 ? 2 : i2, (i7 & 8) != 0 ? true : z, (i7 & 16) != 0 ? true : z2, (i7 & 32) != 0 ? true : z3, (i7 & 64) != 0 ? OpusUtil.SAMPLE_RATE : i3, (i7 & 128) == 0 ? i4 : 2, (i7 & 256) != 0 ? DtsUtil.DTS_MAX_RATE_BYTES_PER_SECOND : i5, (i7 & 512) != 0 ? 4000000 : i6, (i7 & 1024) != 0 ? 0.25d : d, (i7 & 2048) == 0 ? z4 : true);
    }

    public final long getMinFreeStorageBytes() {
        return this.minFreeStorageBytes;
    }

    public final int getLowRamThresholdMb() {
        return this.lowRamThresholdMb;
    }

    public final int getMaxSimultaneousDecoders() {
        return this.maxSimultaneousDecoders;
    }

    public final boolean getPreferHardwareEncoder() {
        return this.preferHardwareEncoder;
    }

    public final boolean getPreferBaselineH264Profile() {
        return this.preferBaselineH264Profile;
    }

    public final boolean getAllowSoftwareFallback() {
        return this.allowSoftwareFallback;
    }

    public final int getAudioSampleRateHz() {
        return this.audioSampleRateHz;
    }

    public final int getAudioChannels() {
        return this.audioChannels;
    }

    public final int getAudioBitrateBps() {
        return this.audioBitrateBps;
    }

    public final int getVideoBitrateBps() {
        return this.videoBitrateBps;
    }

    public final double getDurationToleranceSec() {
        return this.durationToleranceSec;
    }

    public final boolean getCleanTempOnStart() {
        return this.cleanTempOnStart;
    }
}
