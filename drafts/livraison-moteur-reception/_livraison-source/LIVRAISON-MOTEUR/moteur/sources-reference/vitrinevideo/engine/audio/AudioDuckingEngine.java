package com.vitrinevideo.engine.audio;

import androidx.camera.video.AudioStats;
import androidx.media3.extractor.OpusUtil;
import com.vitrinevideo.engine.interpreter.AudioMixConfig;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;

/* compiled from: AudioDuckingEngine.kt */
@Metadata(d1 = {"\u0000F\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\u0006\n\u0002\b\u0005\n\u0002\u0010\u000b\n\u0002\b\u0005\n\u0002\u0010\t\n\u0002\b\u001a\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u0017\n\u0002\b\u0007\u0018\u0000 ;2\u00020\u0001:\u0001;B#\u0012\b\b\u0002\u0010\u0002\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006¢\u0006\u0004\b\u0007\u0010\bJ&\u00102\u001a\u0002032\u0006\u00104\u001a\u0002052\u0006\u00106\u001a\u0002052\u0006\u00107\u001a\u00020\u00032\u0006\u00108\u001a\u000205J\u0010\u00109\u001a\u00020\n2\u0006\u0010:\u001a\u00020\nH\u0002R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010\u000b\u001a\u00020\f¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000eR\u000e\u0010\u000f\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0017\u001a\u00020\u0018X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0019\u001a\u00020\u0018X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001a\u001a\u00020\u0018X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001b\u001a\u00020\u0018X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001c\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001d\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001e\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001f\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010 \u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010!\u001a\u00020\u0003X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\"\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u001e\u0010$\u001a\u00020\n2\u0006\u0010#\u001a\u00020\n@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b%\u0010&R\u001e\u0010'\u001a\u00020\u00182\u0006\u0010#\u001a\u00020\u0018@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b(\u0010)R\u001e\u0010*\u001a\u00020\u00182\u0006\u0010#\u001a\u00020\u0018@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b+\u0010)R\u001e\u0010,\u001a\u00020\n2\u0006\u0010#\u001a\u00020\n@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b-\u0010&R\u001e\u0010.\u001a\u00020\n2\u0006\u0010#\u001a\u00020\n@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b/\u0010&R\u001e\u00100\u001a\u00020\f2\u0006\u0010#\u001a\u00020\f@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b1\u0010\u000e¨\u0006<"}, d2 = {"Lcom/vitrinevideo/engine/audio/AudioDuckingEngine;", "", "sampleRateHz", "", "channels", "config", "Lcom/vitrinevideo/engine/interpreter/AudioMixConfig;", "<init>", "(IILcom/vitrinevideo/engine/interpreter/AudioMixConfig;)V", "bgLinear", "", "effectiveDuckGainDb", "", "getEffectiveDuckGainDb", "()D", "duckLinear", "voiceLinear", "useLinearDbEnvelope", "", "peakLimitLinear", "limiterKneeLinear", "musicBaseScale", "voiceVadThreshold", "musicFadeInFrames", "", "musicFadeOutFrames", "musicDurationFrames", "processedFrames", "hopSamples", "attackCoeff", "releaseCoeff", "voiceHoldHops", "duckEnvelope", "lastVoiceHoldHops", "lastDetectedVoiceRms", "value", "maxPeakLinear", "getMaxPeakLinear", "()F", "totalDuckingHops", "getTotalDuckingHops", "()J", "activeDuckingHops", "getActiveDuckingHops", "maxAppliedMusicGain", "getMaxAppliedMusicGain", "minAppliedMusicGain", "getMinAppliedMusicGain", "minMeasuredSpeechToMusicDb", "getMinMeasuredSpeechToMusicDb", "processInterleavedPcm16", "", "capturePcm", "", "musicPcm", "sampleCountFrames", "outPcm", "softLimit", "sample", "Companion", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class AudioDuckingEngine {

    /* renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private long activeDuckingHops;
    private final double attackCoeff;
    private final float bgLinear;
    private final int channels;
    private final AudioMixConfig config;
    private double duckEnvelope;
    private final float duckLinear;
    private final double effectiveDuckGainDb;
    private final int hopSamples;
    private double lastDetectedVoiceRms;
    private int lastVoiceHoldHops;
    private final float limiterKneeLinear;
    private float maxAppliedMusicGain;
    private float maxPeakLinear;
    private float minAppliedMusicGain;
    private double minMeasuredSpeechToMusicDb;
    private final float musicBaseScale;
    private final long musicDurationFrames;
    private final long musicFadeInFrames;
    private final long musicFadeOutFrames;
    private final float peakLimitLinear;
    private long processedFrames;
    private final double releaseCoeff;
    private final int sampleRateHz;
    private long totalDuckingHops;
    private final boolean useLinearDbEnvelope;
    private final int voiceHoldHops;
    private final float voiceLinear;
    private final double voiceVadThreshold;

    /* JADX WARN: Removed duplicated region for block: B:26:0x00e9  */
    /* JADX WARN: Removed duplicated region for block: B:38:0x012e  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public AudioDuckingEngine(int r18, int r19, com.vitrinevideo.engine.interpreter.AudioMixConfig r20) {
        /*
            Method dump skipped, instructions count: 458
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vitrinevideo.engine.audio.AudioDuckingEngine.<init>(int, int, com.vitrinevideo.engine.interpreter.AudioMixConfig):void");
    }

    public /* synthetic */ AudioDuckingEngine(int i, int i2, AudioMixConfig audioMixConfig, int i3, DefaultConstructorMarker defaultConstructorMarker) {
        this((i3 & 1) != 0 ? OpusUtil.SAMPLE_RATE : i, (i3 & 2) != 0 ? 2 : i2, audioMixConfig);
    }

    public final double getEffectiveDuckGainDb() {
        return this.effectiveDuckGainDb;
    }

    public final float getMaxPeakLinear() {
        return this.maxPeakLinear;
    }

    public final long getTotalDuckingHops() {
        return this.totalDuckingHops;
    }

    public final long getActiveDuckingHops() {
        return this.activeDuckingHops;
    }

    public final float getMaxAppliedMusicGain() {
        return this.maxAppliedMusicGain;
    }

    public final float getMinAppliedMusicGain() {
        return this.minAppliedMusicGain;
    }

    public final double getMinMeasuredSpeechToMusicDb() {
        return this.minMeasuredSpeechToMusicDb;
    }

    public final void processInterleavedPcm16(short[] capturePcm, short[] musicPcm, int sampleCountFrames, short[] outPcm) {
        double d;
        float fDbToLinear;
        int i;
        int i2;
        long j;
        double dCoerceIn;
        short[] capturePcm2 = capturePcm;
        short[] musicPcm2 = musicPcm;
        int i3 = sampleCountFrames;
        Intrinsics.checkNotNullParameter(capturePcm2, "capturePcm");
        Intrinsics.checkNotNullParameter(musicPcm2, "musicPcm");
        Intrinsics.checkNotNullParameter(outPcm, "outPcm");
        int i4 = 0;
        while (i4 < i3) {
            int iMin = Math.min(this.hopSamples, i3 - i4);
            int i5 = 0;
            double d2 = AudioStats.AUDIO_AMPLITUDE_NONE;
            double d3 = AudioStats.AUDIO_AMPLITUDE_NONE;
            while (i5 < iMin) {
                int i6 = this.channels;
                int i7 = (i4 + i5) * i6;
                int i8 = 0;
                while (i8 < i6) {
                    int i9 = i7 + i8;
                    double d4 = capturePcm2[i9] / 32768.0d;
                    double d5 = musicPcm2[i9] / 32768.0d;
                    d2 += d4 * d4;
                    d3 += d5 * d5;
                    i8++;
                    capturePcm2 = capturePcm;
                    musicPcm2 = musicPcm;
                }
                i5++;
                capturePcm2 = capturePcm;
                musicPcm2 = musicPcm;
            }
            double d6 = iMin * this.channels;
            double dSqrt = Math.sqrt(d2 / d6);
            double dSqrt2 = Math.sqrt(d3 / d6);
            boolean z = true;
            boolean z2 = this.config.getIncludeCaptureVoice() && dSqrt >= this.voiceVadThreshold;
            if (z2) {
                this.lastVoiceHoldHops = this.voiceHoldHops;
                this.lastDetectedVoiceRms = dSqrt;
            } else {
                int i10 = this.lastVoiceHoldHops;
                if (i10 > 0) {
                    this.lastVoiceHoldHops = i10 - 1;
                }
            }
            if (!z2 && this.lastVoiceHoldHops <= 0) {
                z = false;
            }
            double d7 = z ? 1.0d : AudioStats.AUDIO_AMPLITUDE_NONE;
            if (this.useLinearDbEnvelope) {
                double dCoerceIn2 = RangesKt.coerceIn(10.0d / Math.max(1.0d, d7 > this.duckEnvelope ? this.config.getAttackMs() : this.config.getReleaseMs()), AudioStats.AUDIO_AMPLITUDE_NONE, 1.0d);
                double d8 = this.duckEnvelope;
                d = d8 + ((d7 - d8) * dCoerceIn2);
            } else {
                double d9 = this.duckEnvelope;
                d = d7 + ((d7 > d9 ? this.attackCoeff : this.releaseCoeff) * (d9 - d7));
            }
            this.duckEnvelope = d;
            long j2 = 1;
            this.totalDuckingHops++;
            if (d > 0.25d) {
                this.activeDuckingHops++;
            }
            if (this.useLinearDbEnvelope) {
                fDbToLinear = (float) INSTANCE.dbToLinear(this.config.getBgGainDb() + ((this.effectiveDuckGainDb - this.config.getBgGainDb()) * this.duckEnvelope));
            } else {
                float f = this.bgLinear;
                fDbToLinear = f + ((this.duckLinear - f) * ((float) d));
            }
            float f2 = fDbToLinear * this.musicBaseScale;
            if (f2 > this.maxAppliedMusicGain) {
                this.maxAppliedMusicGain = f2;
            }
            if (f2 < this.minAppliedMusicGain) {
                this.minAppliedMusicGain = f2;
            }
            if (z && dSqrt2 > 1.0E-9d) {
                this.minMeasuredSpeechToMusicDb = Math.min(this.minMeasuredSpeechToMusicDb, INSTANCE.linearToDb((this.lastDetectedVoiceRms * this.voiceLinear) / Math.max(dSqrt2 * f2, 1.0E-9d)));
            }
            for (int i11 = 0; i11 < iMin; i11++) {
                int i12 = this.channels;
                int i13 = (i4 + i11) * i12;
                int i14 = 0;
                while (i14 < i12) {
                    int i15 = i13 + i14;
                    float f3 = this.config.getIncludeCaptureVoice() ? (capturePcm[i15] / 32768.0f) * this.voiceLinear : 0.0f;
                    long j3 = this.processedFrames + i11;
                    long j4 = this.musicFadeInFrames;
                    if (j4 > 0) {
                        i = i4;
                        i2 = iMin;
                        j = 1;
                        dCoerceIn = RangesKt.coerceIn((j3 + 1) / j4, AudioStats.AUDIO_AMPLITUDE_NONE, 1.0d);
                    } else {
                        i = i4;
                        i2 = iMin;
                        j = 1;
                        dCoerceIn = 1.0d;
                    }
                    long j5 = this.musicFadeOutFrames;
                    if (j5 > 0) {
                        long j6 = this.musicDurationFrames;
                        if (j6 > 0) {
                            long j7 = j6 - j3;
                            if (j7 < j5) {
                                dCoerceIn *= RangesKt.coerceIn(j7 / j5, AudioStats.AUDIO_AMPLITUDE_NONE, 1.0d);
                            }
                        }
                    }
                    float fSoftLimit = softLimit(f3 + ((musicPcm[i15] / 32768.0f) * f2 * ((float) dCoerceIn)));
                    if (Math.abs(fSoftLimit) > this.maxPeakLinear) {
                        this.maxPeakLinear = Math.abs(fSoftLimit);
                    }
                    outPcm[i15] = (short) RangesKt.coerceIn(MathKt.roundToInt(fSoftLimit * 32767.0f), -32768, 32767);
                    i14++;
                    i4 = i;
                    j2 = j;
                    iMin = i2;
                }
            }
            int i16 = iMin;
            i4 += i16;
            this.processedFrames += i16;
            capturePcm2 = capturePcm;
            musicPcm2 = musicPcm;
            i3 = sampleCountFrames;
        }
    }

    private final float softLimit(float sample) {
        float fAbs = Math.abs(sample);
        float f = this.limiterKneeLinear;
        if (fAbs <= f) {
            return sample;
        }
        float fCoerceAtLeast = RangesKt.coerceAtLeast(this.peakLimitLinear - f, 1.0E-6f);
        return Math.signum(sample) * Math.min(this.limiterKneeLinear + (fCoerceAtLeast * ((float) Math.tanh((fAbs - r2) / fCoerceAtLeast))), this.peakLimitLinear);
    }

    /* compiled from: AudioDuckingEngine.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\u0006\n\u0002\b\u0004\b\u0086\u0003\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u000e\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0005J\u000e\u0010\u0007\u001a\u00020\u00052\u0006\u0010\b\u001a\u00020\u0005¨\u0006\t"}, d2 = {"Lcom/vitrinevideo/engine/audio/AudioDuckingEngine$Companion;", "", "<init>", "()V", "dbToLinear", "", "db", "linearToDb", "linear", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final double dbToLinear(double db) {
            return Math.pow(10.0d, db / 20.0d);
        }

        public final double linearToDb(double linear) {
            return Math.log10(Math.max(1.0E-9d, linear)) * 20.0d;
        }
    }
}
