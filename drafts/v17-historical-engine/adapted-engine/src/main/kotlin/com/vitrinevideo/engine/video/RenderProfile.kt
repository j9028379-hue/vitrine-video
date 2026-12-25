package com.vitrinevideo.engine.video

import android.app.ActivityManager
import android.content.Context
import android.media.MediaCodecList
import java.io.File
import java.util.Properties
import kotlin.math.roundToInt

/**
 * Size and weight of the exported file. The montage itself never changes: texts, effects, cuts and
 * sound are always computed on the approved 720x1280 plan, then the finished picture is resized.
 */
enum class RenderProfile(val scale: Double, val maxVideoBitrateBps: Int) {
    NORMAL(1.0, Int.MAX_VALUE),
    LIGHT(0.8, 2_600_000),
    ESSENTIAL(0.6, 1_600_000);

    val lighter: RenderProfile? get() = entries.getOrNull(ordinal + 1)

    /** 720x1280, 576x1024 or 432x768: multiples of 16, which every H.264 encoder accepts. */
    fun outputSize(planWidth: Int, planHeight: Int): Pair<Int, Int> =
        if (this == NORMAL) planWidth to planHeight else aligned(planWidth) to aligned(planHeight)

    private fun aligned(size: Int) = ((size * scale / 16).roundToInt() * 16).coerceAtLeast(16)
}

/** What the engine looks at. A null encoder answer means the phone did not say. */
data class DeviceFacts(
    val totalRamMb: Long,
    val memoryIsShort: Boolean,
    val processors: Int,
    val hardwareEncoderHandlesPlan: Boolean?
)

object RenderProfileSelector {
    private const val VERY_SMALL_RAM_MB = 1_200L

    fun select(facts: DeviceFacts, lowRamThresholdMb: Int): RenderProfile = when {
        facts.totalRamMb in 1..VERY_SMALL_RAM_MB -> RenderProfile.ESSENTIAL
        facts.totalRamMb in 1..lowRamThresholdMb.toLong() -> RenderProfile.LIGHT
        facts.memoryIsShort || facts.processors <= 4 -> RenderProfile.LIGHT
        facts.hardwareEncoderHandlesPlan == false -> RenderProfile.LIGHT
        else -> RenderProfile.NORMAL
    }

    fun readDevice(context: Context, width: Int, height: Int, fps: Int): DeviceFacts {
        val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memory = ActivityManager.MemoryInfo().also { manager?.getMemoryInfo(it) }
        return DeviceFacts(
            totalRamMb = memory.totalMem / (1024L * 1024L),
            memoryIsShort = memory.lowMemory || manager?.isLowRamDevice == true,
            processors = Runtime.getRuntime().availableProcessors(),
            hardwareEncoderHandlesPlan = hardwareEncoderHandles(width, height, fps)
        )
    }

    private fun hardwareEncoderHandles(width: Int, height: Int, fps: Int): Boolean? = runCatching {
        val hardware = LowRamEncoderFactory.probeDeviceCodecs().hardwareAvcEncoders
        MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos.filter { it.isEncoder && it.name in hardware }.any { info ->
            val video = info.getCapabilitiesForType("video/avc").videoCapabilities
            // Some encoders declare landscape sizes only and still accept portrait.
            video.areSizeAndRateSupported(width, height, fps.toDouble()) ||
                video.areSizeAndRateSupported(height, width, fps.toDouble())
        }
    }.getOrNull()
}

/** A technical failure is tried again one step lighter; anything else is reported as before. */
object RenderProfileRetry {
    fun <T> run(
        start: RenderProfile,
        canRetry: (Throwable) -> Boolean,
        onRetry: (RenderProfile) -> Unit,
        attempt: (RenderProfile) -> T
    ): T {
        var profile = start
        while (true) {
            try {
                return attempt(profile)
            } catch (failure: Throwable) {
                val next = profile.lighter
                if (next == null || !canRetry(failure)) throw failure
                profile = next
                onRetry(next)
            }
        }
    }
}

/**
 * Remembers a render that Android stopped without warning, when no retry was possible.
 * Once: the next render is lighter. Twice without a full-weight success in between: this phone
 * stays on the lighter profile.
 */
class RenderProfileMemory(private val file: File) {
    fun begin(chosen: RenderProfile): RenderProfile {
        val state = read()
        val stopped = profile(state.getProperty("running"))
        var limit = profile(state.getProperty("limit"))
        var start = chosen
        if (stopped != null) {
            val lighter = stopped.lighter ?: stopped
            val times = (state.getProperty("stopped")?.toIntOrNull() ?: 0) + 1
            state.setProperty("stopped", times.toString())
            if (times >= 2) {
                limit = lighter
                state.setProperty("limit", lighter.name)
            }
            start = maxOf(start, lighter)
        }
        limit?.let { start = maxOf(start, it) }
        state.setProperty("running", start.name)
        write(state)
        return start
    }

    fun retry(profile: RenderProfile) = write(read().apply { setProperty("running", profile.name) })

    /** A verified video at the weight this phone deserves clears an old accidental stop. */
    fun succeeded(chosen: RenderProfile) {
        val state = read()
        if (profile(state.getProperty("running")) == chosen) write(state.apply { remove("stopped") })
    }

    /** Success, clear failure or cancellation: the application is still alive. */
    fun end() = write(read().apply { remove("running") })

    private fun profile(name: String?) = RenderProfile.entries.firstOrNull { it.name == name }

    private fun read() = Properties().apply {
        runCatching { if (file.isFile) file.inputStream().use { load(it) } }
    }

    private fun write(state: Properties) {
        runCatching {
            file.parentFile?.mkdirs()
            file.outputStream().use { state.store(it, null) }
        }
    }
}
