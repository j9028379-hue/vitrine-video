package com.vitrinevideo.engine.timeline

import com.vitrinevideo.engine.interpreter.CutSegmentSpec
import kotlin.math.ceil
import kotlin.math.min

/**
 * Source-time clipping parameters for one plan shot.
 *
 * Media3's EditedMediaItem duration is the full source duration when an absolute clip window is
 * configured. The clip start/end are absolute timestamps in that source; speed effects then map
 * the clipped interval onto the plan's output duration.
 */
data class Media3SourceClipWindow(
    val sourceDurationUs: Long,
    val clipStartMs: Long,
    val clipEndMs: Long,
    val plannedOutputDurationUs: Long
) {
    val clippedSourceDurationUs: Long get() = (clipEndMs - clipStartMs) * 1_000L
}

object Media3SourceClipWindowCalculator {
    fun forShot(shot: CutSegmentSpec, timeline: TimelineEngine, sourceDurationUs: Long): Media3SourceClipWindow {
        require(sourceDurationUs > 0L) { "Durée source Media3 absente pour ${shot.shotId}" }
        require(shot.playbackSpeed.isFinite() && shot.playbackSpeed > 0.0) {
            "Vitesse de lecture invalide pour ${shot.shotId}: ${shot.playbackSpeed}"
        }
        if (shot.playbackSpeed != 1.0) {
            val requiredSourceEnd = shot.requiredSourceOutFrameExclusive()
            require(requiredSourceEnd <= shot.sourceOutFrame) {
                "Plan ${shot.shotId} échantillonne au-delà de sa fenêtre source: " +
                    "$requiredSourceEnd > ${shot.sourceOutFrame}"
            }
        }

        val outputDurationUs = timeline.frameToUs(shot.outEndFrameExcluded) -
            timeline.frameToUs(shot.outStartFrame)
        val clipStartMs = (timeline.frameToUs(shot.sourceInFrame) / 1_000L).coerceAtLeast(0L)
        val rawClipEndMs = if (shot.playbackSpeed == 1.0) {
            timeline.frameToUs(shot.sourceOutFrame) / 1_000L
        } else {
            // SpeedChangeEffect changes timestamps: source duration = output duration × speed.
            // MediaItem clipping APIs are millisecond based, so round upward to retain the final sample.
            clipStartMs + ceil(outputDurationUs * shot.playbackSpeed / 1_000.0).toLong()
        }
        val maxSourceEndMs = sourceDurationUs / 1_000L
        require(clipStartMs < maxSourceEndMs) {
            "Début de fenêtre hors de la source pour ${shot.shotId}: $clipStartMs ms >= $maxSourceEndMs ms"
        }
        val clipEndMs = min(rawClipEndMs, maxSourceEndMs)
        require(clipEndMs > clipStartMs) {
            "Fenêtre source vide ou invalide pour ${shot.shotId}: $clipStartMs..$clipEndMs ms"
        }
        require(clipEndMs * 1_000L <= sourceDurationUs) {
            "Fin de fenêtre hors de la durée Media3 pour ${shot.shotId}"
        }

        return Media3SourceClipWindow(
            sourceDurationUs = sourceDurationUs,
            clipStartMs = clipStartMs,
            clipEndMs = clipEndMs,
            plannedOutputDurationUs = outputDurationUs
        )
    }
}
