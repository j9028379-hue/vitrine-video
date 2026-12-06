package com.vitrinevideo.engine.audio

import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import com.vitrinevideo.engine.interpreter.AudioMixConfig
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.min

/**
 * Streaming Media3 AudioProcessor mixing capture audio with a pre-decoded stereo 16-bit PCM music file.
 * Automatically adapts to Media3's pipeline sample rate (e.g., 44100 Hz or 48000 Hz) and channel count
 * with constant O(1) memory chunks and real-time ducking.
 */
data class AudioMixTelemetry(
    val sampleRateHz: Int,
    val channels: Int,
    val totalDuckingHops: Long,
    val activeDuckingHops: Long,
    val musicOpenGainDbMeasured: Double,
    val musicUnderVoiceGainDbMeasured: Double,
    val duckDepthMeasuredDb: Double,
    val voiceGainDb: Double,
    val maxOutputPeakDbfs: Double,
    val minSpeechToMusicDbMeasured: Double?
) {
    fun toJson(): org.json.JSONObject = org.json.JSONObject().apply {
        put("sample_rate_hz", sampleRateHz)
        put("channels", channels)
        put("total_ducking_hops", totalDuckingHops)
        put("active_ducking_hops", activeDuckingHops)
        put("music_open_gain_db_measured", musicOpenGainDbMeasured)
        put("music_under_voice_gain_db_measured", musicUnderVoiceGainDbMeasured)
        put("duck_depth_measured_db", duckDepthMeasuredDb)
        put("voice_gain_db", voiceGainDb)
        put("max_output_peak_dbfs", maxOutputPeakDbfs)
        put("min_speech_to_music_db_measured", minSpeechToMusicDbMeasured ?: org.json.JSONObject.NULL)
    }
}

@OptIn(UnstableApi::class)
class VitrineAudioProcessor(
    private val musicPcmFile: File?,
    private val mixConfig: AudioMixConfig,
    private val musicPcmSampleRateHz: Int = 48_000,
    private val requireStereo48kPcm: Boolean = false
) : BaseAudioProcessor() {

    private var duckingEngine: AudioDuckingEngine? = null
    private var cachedTelemetry: AudioMixTelemetry? = null
    private var sourceAudioFormat: AudioProcessor.AudioFormat = AudioProcessor.AudioFormat.NOT_SET
    private var captureResampler: StreamingStereoResampler? = null
    private var musicRaf: RandomAccessFile? = null
    private var musicDataBytes: Long = 0L
    private var musicFrameCursor: Double = 0.0
    private var openedMusicPath: String? = null

    private var capShortBuf = ShortArray(4096)
    private var musShortBuf = ShortArray(4096)
    private var outShortBuf = ShortArray(4096)
    private var srcReadByteBuf = ByteArray(16384)
    private var srcReadShortBuf = ShortArray(8192)

    init {
        require(musicPcmFile != null || mixConfig.profileId == "default_silent_music") {
            "Piste musicale PCM requise pour le profil ${mixConfig.profileId}"
        }
    }

    override fun onConfigure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        if (inputAudioFormat.encoding != C.ENCODING_PCM_16BIT || inputAudioFormat.sampleRate <= 0 || inputAudioFormat.channelCount <= 0) {
            throw AudioProcessor.UnhandledAudioFormatException(inputAudioFormat)
        }
        if (requireStereo48kPcm) {
            require(inputAudioFormat.sampleRate == 48_000 && inputAudioFormat.channelCount == 2) {
                "Beauté T2 exige une piste PCM 16 bits 48 kHz stéréo, reçue: $inputAudioFormat"
            }
            require(musicPcmSampleRateHz == 48_000) {
                "Beauté T2 exige une sortie PCM du mixeur à 48 kHz, reçue: $musicPcmSampleRateHz"
            }
        }
        sourceAudioFormat = inputAudioFormat
        captureResampler = if (inputAudioFormat.sampleRate == musicPcmSampleRateHz && inputAudioFormat.channelCount == 2) {
            null
        } else {
            StreamingStereoResampler(inputAudioFormat.sampleRate, musicPcmSampleRateHz)
        }
        duckingEngine = AudioDuckingEngine(
            sampleRateHz = musicPcmSampleRateHz,
            channels = 2,
            config = mixConfig
        )
        openMusicStream()
        return AudioProcessor.AudioFormat(musicPcmSampleRateHz, 2, C.ENCODING_PCM_16BIT)
    }

    private fun openMusicStream() {
        val f = musicPcmFile ?: return // A null bed is valid only for profiles with no music.
        require(f.isFile && f.length() >= 8L && f.length() % 4L == 0L) {
            "Piste musicale PCM absente, vide ou tronquée: ${f.path}"
        }
        val path = f.canonicalPath
        val sameStream = path == openedMusicPath && musicDataBytes == f.length()
        closeMusicStream()
        musicRaf = RandomAccessFile(f, "r")
        musicDataBytes = f.length()
        if (!sameStream) musicFrameCursor = 0.0
        musicFrameCursor %= (musicDataBytes / 4L).toDouble()
        openedMusicPath = path
    }

    private fun closeMusicStream() {
        try {
            musicRaf?.close()
        } catch (_: Throwable) {
        }
        musicRaf = null
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val remaining = inputBuffer.remaining()
        if (remaining == 0) return

        val sourceChannels = sourceAudioFormat.channelCount
        val sourceBytesPerFrame = sourceChannels * 2
        val sourceFrames = remaining / sourceBytesPerFrame
        if (sourceFrames <= 0) return
        val sourceSamples = sourceFrames * sourceChannels
        if (srcReadShortBuf.size < sourceSamples) srcReadShortBuf = ShortArray(sourceSamples)
        val sourceBytes = sourceFrames * sourceBytesPerFrame
        inputBuffer.order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(srcReadShortBuf, 0, sourceSamples)
        inputBuffer.position(inputBuffer.position() + sourceBytes)

        val converted = captureResampler?.resampleStereo(srcReadShortBuf.copyOf(sourceSamples), sourceChannels)
            ?: srcReadShortBuf.copyOf(sourceSamples)
        val frames = converted.size / 2
        if (frames <= 0) return
        val sampleCount = frames * 2
        if (capShortBuf.size < sampleCount) {
            capShortBuf = ShortArray(sampleCount)
            musShortBuf = ShortArray(sampleCount)
            outShortBuf = ShortArray(sampleCount)
        }
        converted.copyInto(capShortBuf, endIndex = sampleCount)
        val neededBytes = sampleCount * 2

        readMusicFramesResampled(frames, musicPcmSampleRateHz, 2)
        duckingEngine?.processInterleavedPcm16(capShortBuf, musShortBuf, frames, outShortBuf)

        val out = replaceOutputBuffer(neededBytes).order(ByteOrder.LITTLE_ENDIAN)
        out.asShortBuffer().put(outShortBuf, 0, sampleCount)
        out.position(neededBytes)
        out.flip()
    }

    private fun readMusicFramesResampled(dstFrames: Int, dstRateHz: Int, dstChannels: Int) {
        val raf = musicRaf
        val totalSrcFrames = musicDataBytes / 4L // decoded PCM is always stereo 16-bit (4 bytes/frame)
        if (raf == null || totalSrcFrames <= 1L) {
            musShortBuf.fill(0, 0, dstFrames * dstChannels)
            return
        }

        val step = musicPcmSampleRateHz.toDouble() / dstRateHz.toDouble()
        val srcFramesNeeded = (dstFrames * step).toInt() + 4
        val neededSrcBytes = srcFramesNeeded * 4
        if (srcReadByteBuf.size < neededSrcBytes) {
            srcReadByteBuf = ByteArray(neededSrcBytes)
            srcReadShortBuf = ShortArray(srcFramesNeeded * 2)
        }

        val startFrameIdx = musicFrameCursor.toLong() % totalSrcFrames
        val fracStart = musicFrameCursor - kotlin.math.floor(musicFrameCursor)
        readLoopingStereoBytes(raf, totalSrcFrames * 4L, startFrameIdx * 4L, neededSrcBytes)

        ByteBuffer.wrap(srcReadByteBuf, 0, neededSrcBytes)
            .order(ByteOrder.LITTLE_ENDIAN)
            .asShortBuffer()
            .get(srcReadShortBuf, 0, srcFramesNeeded * 2)

        for (df in 0 until dstFrames) {
            val pos = fracStart + df * step
            val i0 = pos.toInt().coerceIn(0, srcFramesNeeded - 2)
            val i1 = i0 + 1
            val f = (pos - i0).toFloat()
            val l = (srcReadShortBuf[i0 * 2] + (srcReadShortBuf[i1 * 2] - srcReadShortBuf[i0 * 2]) * f)
                .toInt().coerceIn(-32768, 32767).toShort()
            val r = (srcReadShortBuf[i0 * 2 + 1] + (srcReadShortBuf[i1 * 2 + 1] - srcReadShortBuf[i0 * 2 + 1]) * f)
                .toInt().coerceIn(-32768, 32767).toShort()

            if (dstChannels == 1) {
                musShortBuf[df] = ((l + r) / 2).toShort()
            } else {
                musShortBuf[df * dstChannels] = l
                musShortBuf[df * dstChannels + 1] = r
                for (c in 2 until dstChannels) {
                    musShortBuf[df * dstChannels + c] = 0
                }
            }
        }
        musicFrameCursor = (musicFrameCursor + dstFrames * step) % totalSrcFrames.toDouble()
    }

    private fun readLoopingStereoBytes(raf: RandomAccessFile, totalBytes: Long, startByte: Long, count: Int) {
        var cursor = startByte % totalBytes
        var offset = 0
        while (offset < count) {
            raf.seek(cursor)
            val chunk = min((count - offset).toLong(), totalBytes - cursor).toInt()
            val read = raf.read(srcReadByteBuf, offset, chunk)
            if (read <= 0) {
                srcReadByteBuf.fill(0, offset, count)
                break
            }
            offset += read
            cursor = (cursor + read) % totalBytes
        }
    }

    override fun onFlush() {
        // Keep the music cursor: Media3 may flush between guided-capture scenes,
        // but the T4 bed must stay continuous instead of restarting at 0.
    }

    fun telemetrySnapshot(): AudioMixTelemetry? {
        val engine = duckingEngine ?: return cachedTelemetry
        if (engine.totalDuckingHops == 0L || engine.maxAppliedMusicGain <= 0f || engine.minAppliedMusicGain <= 0f) return cachedTelemetry
        val openDb = AudioDuckingEngine.linearToDb(engine.maxAppliedMusicGain.toDouble())
        val underVoiceDb = AudioDuckingEngine.linearToDb(engine.minAppliedMusicGain.toDouble())
        return AudioMixTelemetry(
            sampleRateHz = musicPcmSampleRateHz,
            channels = 2,
            totalDuckingHops = engine.totalDuckingHops,
            activeDuckingHops = engine.activeDuckingHops,
            musicOpenGainDbMeasured = openDb,
            musicUnderVoiceGainDbMeasured = underVoiceDb,
            duckDepthMeasuredDb = openDb - underVoiceDb,
            voiceGainDb = mixConfig.voiceGainDb,
            maxOutputPeakDbfs = AudioDuckingEngine.linearToDb(engine.maxPeakLinear.toDouble()),
            minSpeechToMusicDbMeasured = engine.minMeasuredSpeechToMusicDb.takeIf { it.isFinite() }
        ).also { cachedTelemetry = it }
    }

    override fun onReset() {
        cachedTelemetry = telemetrySnapshot() ?: cachedTelemetry
        closeMusicStream()
        musicDataBytes = 0L
        musicFrameCursor = 0.0
        openedMusicPath = null
        duckingEngine = null
    }
}
