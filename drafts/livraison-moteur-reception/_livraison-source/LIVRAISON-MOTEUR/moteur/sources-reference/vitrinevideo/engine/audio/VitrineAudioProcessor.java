package com.vitrinevideo.engine.audio;

import androidx.camera.video.AudioStats;
import androidx.media3.common.audio.AudioProcessor;
import androidx.media3.common.audio.BaseAudioProcessor;
import androidx.media3.extractor.OpusUtil;
import com.vitrinevideo.engine.interpreter.AudioMixConfig;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import kotlin.Metadata;
import kotlin.collections.ArraysKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;

/* compiled from: VitrineAudioProcessor.kt */
@Metadata(d1 = {"\u0000h\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u0006\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0017\n\u0002\b\u0003\n\u0002\u0010\u0012\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\f\b\u0007\u0018\u00002\u00020\u0001B#\u0012\b\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0007¢\u0006\u0004\b\b\u0010\tJ\u0010\u0010\u001f\u001a\u00020\r2\u0006\u0010 \u001a\u00020\rH\u0014J\b\u0010!\u001a\u00020\"H\u0002J\b\u0010#\u001a\u00020\"H\u0002J\u0010\u0010$\u001a\u00020\"2\u0006\u0010%\u001a\u00020&H\u0016J \u0010'\u001a\u00020\"2\u0006\u0010(\u001a\u00020\u00072\u0006\u0010)\u001a\u00020\u00072\u0006\u0010*\u001a\u00020\u0007H\u0002J(\u0010+\u001a\u00020\"2\u0006\u0010,\u001a\u00020\u00112\u0006\u0010-\u001a\u00020\u00132\u0006\u0010.\u001a\u00020\u00132\u0006\u0010/\u001a\u00020\u0007H\u0002J\b\u00100\u001a\u00020\"H\u0014J\b\u00101\u001a\u00020\"H\u0014R\u0010\u0010\u0002\u001a\u0004\u0018\u00010\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000e\u001a\u0004\u0018\u00010\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0010\u001a\u0004\u0018\u00010\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0015X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0016\u001a\u0004\u0018\u00010\u0017X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\u0019X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001a\u001a\u00020\u0019X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001b\u001a\u00020\u0019X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001c\u001a\u00020\u001dX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001e\u001a\u00020\u0019X\u0082\u000e¢\u0006\u0002\n\u0000¨\u00062"}, d2 = {"Lcom/vitrinevideo/engine/audio/VitrineAudioProcessor;", "Landroidx/media3/common/audio/BaseAudioProcessor;", "musicPcmFile", "Ljava/io/File;", "mixConfig", "Lcom/vitrinevideo/engine/interpreter/AudioMixConfig;", "musicPcmSampleRateHz", "", "<init>", "(Ljava/io/File;Lcom/vitrinevideo/engine/interpreter/AudioMixConfig;I)V", "duckingEngine", "Lcom/vitrinevideo/engine/audio/AudioDuckingEngine;", "sourceAudioFormat", "Landroidx/media3/common/audio/AudioProcessor$AudioFormat;", "captureResampler", "Lcom/vitrinevideo/engine/audio/StreamingStereoResampler;", "musicRaf", "Ljava/io/RandomAccessFile;", "musicDataBytes", "", "musicFrameCursor", "", "openedMusicPath", "", "capShortBuf", "", "musShortBuf", "outShortBuf", "srcReadByteBuf", "", "srcReadShortBuf", "onConfigure", "inputAudioFormat", "openMusicStream", "", "closeMusicStream", "queueInput", "inputBuffer", "Ljava/nio/ByteBuffer;", "readMusicFramesResampled", "dstFrames", "dstRateHz", "dstChannels", "readLoopingStereoBytes", "raf", "totalBytes", "startByte", "count", "onFlush", "onReset", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class VitrineAudioProcessor extends BaseAudioProcessor {
    private short[] capShortBuf;
    private StreamingStereoResampler captureResampler;
    private AudioDuckingEngine duckingEngine;
    private final AudioMixConfig mixConfig;
    private short[] musShortBuf;
    private long musicDataBytes;
    private double musicFrameCursor;
    private final File musicPcmFile;
    private final int musicPcmSampleRateHz;
    private RandomAccessFile musicRaf;
    private String openedMusicPath;
    private short[] outShortBuf;
    private AudioProcessor.AudioFormat sourceAudioFormat;
    private byte[] srcReadByteBuf;
    private short[] srcReadShortBuf;

    @Override // androidx.media3.common.audio.BaseAudioProcessor
    protected void onFlush() {
    }

    public /* synthetic */ VitrineAudioProcessor(File file, AudioMixConfig audioMixConfig, int i, int i2, DefaultConstructorMarker defaultConstructorMarker) {
        this(file, audioMixConfig, (i2 & 4) != 0 ? OpusUtil.SAMPLE_RATE : i);
    }

    public VitrineAudioProcessor(File file, AudioMixConfig mixConfig, int i) {
        Intrinsics.checkNotNullParameter(mixConfig, "mixConfig");
        this.musicPcmFile = file;
        this.mixConfig = mixConfig;
        this.musicPcmSampleRateHz = i;
        AudioProcessor.AudioFormat NOT_SET = AudioProcessor.AudioFormat.NOT_SET;
        Intrinsics.checkNotNullExpressionValue(NOT_SET, "NOT_SET");
        this.sourceAudioFormat = NOT_SET;
        this.capShortBuf = new short[4096];
        this.musShortBuf = new short[4096];
        this.outShortBuf = new short[4096];
        this.srcReadByteBuf = new byte[16384];
        this.srcReadShortBuf = new short[8192];
        if (file != null || Intrinsics.areEqual(mixConfig.getProfileId(), "default_silent_music")) {
            return;
        }
        throw new IllegalArgumentException(("Piste musicale PCM requise pour le profil " + mixConfig.getProfileId()).toString());
    }

    @Override // androidx.media3.common.audio.BaseAudioProcessor
    protected AudioProcessor.AudioFormat onConfigure(AudioProcessor.AudioFormat inputAudioFormat) throws AudioProcessor.UnhandledAudioFormatException, IOException {
        Intrinsics.checkNotNullParameter(inputAudioFormat, "inputAudioFormat");
        if (inputAudioFormat.encoding != 2 || inputAudioFormat.sampleRate <= 0 || inputAudioFormat.channelCount <= 0) {
            throw new AudioProcessor.UnhandledAudioFormatException(inputAudioFormat);
        }
        this.sourceAudioFormat = inputAudioFormat;
        this.captureResampler = (inputAudioFormat.sampleRate == this.musicPcmSampleRateHz && inputAudioFormat.channelCount == 2) ? null : new StreamingStereoResampler(inputAudioFormat.sampleRate, this.musicPcmSampleRateHz);
        this.duckingEngine = new AudioDuckingEngine(this.musicPcmSampleRateHz, 2, this.mixConfig);
        openMusicStream();
        return new AudioProcessor.AudioFormat(this.musicPcmSampleRateHz, 2, 2);
    }

    private final void openMusicStream() throws IOException {
        File file = this.musicPcmFile;
        if (file == null) {
            return;
        }
        if (!file.isFile() || file.length() < 8 || file.length() % 4 != 0) {
            throw new IllegalArgumentException(("Piste musicale PCM absente, vide ou tronquée: " + file.getPath()).toString());
        }
        String canonicalPath = file.getCanonicalPath();
        boolean z = Intrinsics.areEqual(canonicalPath, this.openedMusicPath) && this.musicDataBytes == file.length();
        closeMusicStream();
        this.musicRaf = new RandomAccessFile(file, "r");
        this.musicDataBytes = file.length();
        if (!z) {
            this.musicFrameCursor = AudioStats.AUDIO_AMPLITUDE_NONE;
        }
        this.musicFrameCursor %= r5 / 4;
        this.openedMusicPath = canonicalPath;
    }

    private final void closeMusicStream() {
        try {
            RandomAccessFile randomAccessFile = this.musicRaf;
            if (randomAccessFile != null) {
                randomAccessFile.close();
            }
        } catch (Throwable unused) {
        }
        this.musicRaf = null;
    }

    /* JADX WARN: Removed duplicated region for block: B:15:0x004f  */
    @Override // androidx.media3.common.audio.AudioProcessor
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void queueInput(java.nio.ByteBuffer r14) throws java.io.IOException {
        /*
            r13 = this;
            java.lang.String r0 = "inputBuffer"
            kotlin.jvm.internal.Intrinsics.checkNotNullParameter(r14, r0)
            int r0 = r14.remaining()
            if (r0 != 0) goto Lc
            return
        Lc:
            androidx.media3.common.audio.AudioProcessor$AudioFormat r1 = r13.sourceAudioFormat
            int r1 = r1.channelCount
            int r2 = r1 * 2
            int r0 = r0 / r2
            if (r0 > 0) goto L16
            return
        L16:
            int r3 = r0 * r1
            short[] r4 = r13.srcReadShortBuf
            int r4 = r4.length
            if (r4 >= r3) goto L21
            short[] r4 = new short[r3]
            r13.srcReadShortBuf = r4
        L21:
            int r0 = r0 * r2
            java.nio.ByteOrder r2 = java.nio.ByteOrder.LITTLE_ENDIAN
            java.nio.ByteBuffer r2 = r14.order(r2)
            java.nio.ShortBuffer r2 = r2.asShortBuffer()
            short[] r4 = r13.srcReadShortBuf
            r5 = 0
            r2.get(r4, r5, r3)
            int r2 = r14.position()
            int r2 = r2 + r0
            r14.position(r2)
            com.vitrinevideo.engine.audio.StreamingStereoResampler r14 = r13.captureResampler
            java.lang.String r0 = "copyOf(...)"
            if (r14 == 0) goto L4f
            short[] r2 = r13.srcReadShortBuf
            short[] r2 = java.util.Arrays.copyOf(r2, r3)
            kotlin.jvm.internal.Intrinsics.checkNotNullExpressionValue(r2, r0)
            short[] r14 = r14.resampleStereo(r2, r1)
            if (r14 != 0) goto L58
        L4f:
            short[] r14 = r13.srcReadShortBuf
            short[] r14 = java.util.Arrays.copyOf(r14, r3)
            kotlin.jvm.internal.Intrinsics.checkNotNullExpressionValue(r14, r0)
        L58:
            r6 = r14
            int r14 = r6.length
            r0 = 2
            int r14 = r14 / r0
            if (r14 > 0) goto L5f
            return
        L5f:
            int r1 = r14 * 2
            short[] r2 = r13.capShortBuf
            int r2 = r2.length
            if (r2 >= r1) goto L72
            short[] r2 = new short[r1]
            r13.capShortBuf = r2
            short[] r2 = new short[r1]
            r13.musShortBuf = r2
            short[] r2 = new short[r1]
            r13.outShortBuf = r2
        L72:
            short[] r7 = r13.capShortBuf
            r11 = 6
            r12 = 0
            r8 = 0
            r9 = 0
            r10 = r1
            kotlin.collections.ArraysKt.copyInto$default(r6, r7, r8, r9, r10, r11, r12)
            int r2 = r14 * 4
            int r3 = r13.musicPcmSampleRateHz
            r13.readMusicFramesResampled(r14, r3, r0)
            com.vitrinevideo.engine.audio.AudioDuckingEngine r0 = r13.duckingEngine
            if (r0 == 0) goto L90
            short[] r3 = r13.capShortBuf
            short[] r4 = r13.musShortBuf
            short[] r6 = r13.outShortBuf
            r0.processInterleavedPcm16(r3, r4, r14, r6)
        L90:
            java.nio.ByteBuffer r14 = r13.replaceOutputBuffer(r2)
            java.nio.ByteOrder r0 = java.nio.ByteOrder.LITTLE_ENDIAN
            java.nio.ByteBuffer r14 = r14.order(r0)
            java.nio.ShortBuffer r0 = r14.asShortBuffer()
            short[] r3 = r13.outShortBuf
            r0.put(r3, r5, r1)
            r14.position(r2)
            r14.flip()
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vitrinevideo.engine.audio.VitrineAudioProcessor.queueInput(java.nio.ByteBuffer):void");
    }

    private final void readMusicFramesResampled(int dstFrames, int dstRateHz, int dstChannels) throws IOException {
        RandomAccessFile randomAccessFile = this.musicRaf;
        long j = this.musicDataBytes / 4;
        if (randomAccessFile == null || j <= 1) {
            ArraysKt.fill(this.musShortBuf, (short) 0, 0, dstFrames * dstChannels);
            return;
        }
        double d = this.musicPcmSampleRateHz / dstRateHz;
        double d2 = dstFrames * d;
        int i = (int) d2;
        int i2 = i + 4;
        int i3 = i2 * 4;
        if (this.srcReadByteBuf.length < i3) {
            this.srcReadByteBuf = new byte[i3];
            this.srcReadShortBuf = new short[i2 * 2];
        }
        double d3 = this.musicFrameCursor;
        long j2 = ((long) d3) % j;
        double dFloor = d3 - Math.floor(d3);
        readLoopingStereoBytes(randomAccessFile, j * 4, j2 * 4, i3);
        int i4 = 0;
        int i5 = 2;
        ByteBuffer.wrap(this.srcReadByteBuf, 0, i3).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(this.srcReadShortBuf, 0, i2 * 2);
        int i6 = 0;
        while (i6 < dstFrames) {
            double d4 = (i6 * d) + dFloor;
            int iCoerceIn = RangesKt.coerceIn((int) d4, i4, i + 2);
            int i7 = iCoerceIn + 1;
            double d5 = dFloor;
            float f = (float) (d4 - iCoerceIn);
            int i8 = iCoerceIn * i5;
            int i9 = i7 * i5;
            short sCoerceIn = (short) RangesKt.coerceIn((int) (this.srcReadShortBuf[i8] + ((r5[i9] - r6) * f)), -32768, 32767);
            short sCoerceIn2 = (short) RangesKt.coerceIn((int) (this.srcReadShortBuf[i8 + 1] + ((r13[i9 + 1] - r2) * f)), -32768, 32767);
            if (dstChannels == 1) {
                i5 = 2;
                this.musShortBuf[i6] = (short) ((sCoerceIn + sCoerceIn2) / 2);
            } else {
                i5 = 2;
                short[] sArr = this.musShortBuf;
                int i10 = i6 * dstChannels;
                sArr[i10] = sCoerceIn;
                sArr[i10 + 1] = sCoerceIn2;
                for (int i11 = 2; i11 < dstChannels; i11++) {
                    this.musShortBuf[i10 + i11] = 0;
                }
            }
            i6++;
            dFloor = d5;
            i4 = 0;
        }
        this.musicFrameCursor = (this.musicFrameCursor + d2) % j;
    }

    private final void readLoopingStereoBytes(RandomAccessFile raf, long totalBytes, long startByte, int count) throws IOException {
        long j = startByte % totalBytes;
        int i = 0;
        while (i < count) {
            raf.seek(j);
            int i2 = raf.read(this.srcReadByteBuf, i, (int) Math.min(count - i, totalBytes - j));
            if (i2 <= 0) {
                ArraysKt.fill(this.srcReadByteBuf, (byte) 0, i, count);
                return;
            } else {
                i += i2;
                j = (j + i2) % totalBytes;
            }
        }
    }

    @Override // androidx.media3.common.audio.BaseAudioProcessor
    protected void onReset() {
        closeMusicStream();
        this.musicDataBytes = 0L;
        this.musicFrameCursor = AudioStats.AUDIO_AMPLITUDE_NONE;
        this.openedMusicPath = null;
        this.duckingEngine = null;
    }
}
