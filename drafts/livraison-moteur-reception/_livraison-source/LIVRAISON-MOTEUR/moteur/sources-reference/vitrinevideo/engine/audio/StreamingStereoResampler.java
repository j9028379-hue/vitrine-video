package com.vitrinevideo.engine.audio;

import androidx.camera.video.AudioStats;
import androidx.media3.exoplayer.upstream.CmcdData;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;

/* compiled from: StreamingStereoResampler.kt */
@Metadata(d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0010\u0006\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\t\n\u0002\b\u0004\n\u0002\u0010\u0017\n\u0002\b\u0003\n\u0002\u0010\n\n\u0002\b\u0003\n\u0002\u0010\u0007\n\u0000\u0018\u00002\u00020\u0001B\u0017\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003¢\u0006\u0004\b\u0005\u0010\u0006J\u0016\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u00142\u0006\u0010\u0016\u001a\u00020\u0003J \u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u00032\u0006\u0010\u001a\u001a\u00020\u00032\u0006\u0010\u001b\u001a\u00020\u001cH\u0002R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0003X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\u0003X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u0011\u0010\u0010\u001a\u00020\u000f8F¢\u0006\u0006\u001a\u0004\b\u0011\u0010\u0012¨\u0006\u001d"}, d2 = {"Lcom/vitrinevideo/engine/audio/StreamingStereoResampler;", "", "sourceRateHz", "", "targetRateHz", "<init>", "(II)V", "step", "", "phase", "carryLeft", "carryRight", "hasCarry", "", "producedFrames", "", "outputFrameCount", "getOutputFrameCount", "()J", "resampleStereo", "", "source", "sourceChannels", "lerp16", "", CmcdData.Factory.OBJECT_TYPE_AUDIO_ONLY, "b", "f", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class StreamingStereoResampler {
    private int carryLeft;
    private int carryRight;
    private boolean hasCarry;
    private double phase;
    private long producedFrames;
    private final int sourceRateHz;
    private final double step;
    private final int targetRateHz;

    public StreamingStereoResampler(int i, int i2) {
        this.sourceRateHz = i;
        this.targetRateHz = i2;
        this.step = i / i2;
        if (i <= 0 || i2 <= 0) {
            throw new IllegalArgumentException("Taux PCM source et cible doivent être positifs".toString());
        }
    }

    /* renamed from: getOutputFrameCount, reason: from getter */
    public final long getProducedFrames() {
        return this.producedFrames;
    }

    /* JADX WARN: Multi-variable type inference failed */
    public final short[] resampleStereo(short[] source, int sourceChannels) {
        double d;
        double d2;
        short s;
        short s2;
        Intrinsics.checkNotNullParameter(source, "source");
        if (sourceChannels <= 0 || source.length % sourceChannels != 0) {
            throw new IllegalArgumentException(("Flux PCM incomplet: " + source.length + " échantillons pour " + sourceChannels + " canaux").toString());
        }
        int length = source.length / sourceChannels;
        if (length == 0) {
            return new short[0];
        }
        if (this.sourceRateHz == this.targetRateHz) {
            short[] sArr = new short[length * 2];
            for (int i = 0; i < length; i++) {
                int i2 = i * sourceChannels;
                short s3 = source[i2];
                short s4 = sourceChannels > 1 ? source[i2 + 1] : s3;
                int i3 = i * 2;
                sArr[i3] = s3;
                sArr[i3 + 1] = s4;
            }
            this.producedFrames += length;
            return sArr;
        }
        int i4 = 0;
        while (true) {
            d = i4;
            d2 = length;
            if (this.phase + (this.step * d) >= d2) {
                break;
            }
            i4++;
        }
        short[] sArr2 = new short[i4 * 2];
        int i5 = 0;
        while (i5 < i4) {
            int i6 = i4;
            double d3 = d;
            double d4 = this.phase + (i5 * this.step);
            int iFloor = (int) Math.floor(d4);
            float f = (float) (d4 - iFloor);
            boolean z = iFloor == 0 && this.hasCarry && this.phase > AudioStats.AUDIO_AMPLITUDE_NONE;
            short s5 = z ? this.carryLeft : source[iFloor * sourceChannels];
            if (z) {
                s = this.carryRight;
            } else {
                s = sourceChannels > 1 ? source[(iFloor * sourceChannels) + 1] : s5;
            }
            int i7 = iFloor + 1;
            short s6 = i7 < length ? source[i7 * sourceChannels] : s5;
            if (i7 < length) {
                s2 = sourceChannels > 1 ? source[(i7 * sourceChannels) + 1] : s6;
            } else {
                s2 = s;
            }
            int i8 = i5 * 2;
            sArr2[i8] = lerp16(s5, s6, f);
            sArr2[i8 + 1] = lerp16(s, s2, f);
            i5++;
            i4 = i6;
            d = d3;
        }
        this.producedFrames += i4;
        this.phase += d * this.step;
        while (true) {
            double d5 = this.phase;
            if (d5 < d2) {
                break;
            }
            this.phase = d5 - d2;
        }
        int i9 = (length - 1) * sourceChannels;
        short s7 = source[i9];
        this.carryLeft = s7;
        if (sourceChannels > 1) {
            s7 = source[i9 + 1];
        }
        this.carryRight = s7;
        this.hasCarry = true;
        return sArr2;
    }

    private final short lerp16(int a, int b, float f) {
        return (short) RangesKt.coerceIn((int) (a + ((b - a) * f)), -32768, 32767);
    }
}
