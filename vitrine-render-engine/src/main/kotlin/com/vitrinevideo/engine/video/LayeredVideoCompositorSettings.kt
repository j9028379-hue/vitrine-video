package com.vitrinevideo.engine.video

import androidx.media3.common.util.Size
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.OverlaySettings
import androidx.media3.effect.VideoCompositorSettings
import com.vitrinevideo.engine.timeline.LayeredTimelineSchedule
import kotlin.math.floor

/**
 * Generic sequence compositor policy. Each schedule lane is a Media3 input sequence;
 * active source frames are full-canvas transparent/masked textures and gap-fill footage
 * is explicitly alpha-zero, never allowed to leak into the output.
 */
@UnstableApi
class LayeredVideoCompositorSettings(
    private val schedule: LayeredTimelineSchedule
) : VideoCompositorSettings {
    override fun getOutputSize(inputSizes: List<Size>): Size = Size(schedule.width, schedule.height)

    override fun getOverlaySettings(inputId: Int, presentationTimeUs: Long): OverlaySettings {
        val lane = schedule.lanes.getOrNull(inputId)
            ?: throw IllegalArgumentException("Compositeur Media3 a demandé une voie inconnue: $inputId")
        val frame = floor(presentationTimeUs * schedule.fps / 1_000_000.0 + 1e-7).toInt()
        val active = lane.any { frame in it.outputStartFrame until it.outputEndFrameExclusive }
        if (inputId == 0 && !active) {
            throw IllegalStateException("La voie vidéo de base n'a pas de couverture à l'image $frame")
        }
        return OverlaySettings.Builder().setAlphaScale(if (active) 1f else 0f).build()
    }
}
