package com.vitrinevideo.engine.timeline

import com.vitrinevideo.engine.interpreter.LayerImpactSpec
import com.vitrinevideo.engine.interpreter.LayerPanSpec
import com.vitrinevideo.engine.interpreter.LayerRectKeyframeSpec
import com.vitrinevideo.engine.interpreter.LayeredMontageSpec
import kotlin.math.floor

/** One source clip and all source-authored transform/mask parameters scheduled on a compositor lane. */
data class ScheduledVideoLayer(
    val layerId: String,
    val segmentId: String,
    val lane: Int,
    val outputStartFrame: Int,
    val outputEndFrameExclusive: Int,
    val sourceSceneId: String,
    val sourceStartFrame: Int,
    val sourceEndFrameExclusive: Int,
    val sourceRate: Double,
    val anchorX: Double,
    val anchorY: Double,
    val zoomStart: Double,
    val zoomEnd: Double,
    val rectKeyframes: List<LayerRectKeyframeSpec>,
    val pan: LayerPanSpec?,
    val conditional: Boolean,
    val selectedReuse: Boolean
)

data class LayeredTimelineSchedule(
    val width: Int,
    val height: Int,
    val fps: Int,
    val totalFrames: Int,
    val lanes: List<List<ScheduledVideoLayer>>,
    val impacts: List<LayerImpactSpec>,
    val selectedS3FromS2: Boolean
) {
    val layerCount: Int get() = lanes.sumOf { it.size }
    val maximumConcurrentLayers: Int get() = lanes.size
}

/**
 * Source-preserving interval scheduler for generic multi-source montages.
 * It assigns simultaneous clips to separate compositor lanes; it never turns a
 * simultaneous layer into a sequential cut. Layer masks, zoom and pan remain attached
 * to the scheduled source clip for the video compositor to execute.
 */
object LayeredTimelineScheduler {
    fun schedule(spec: LayeredMontageSpec, reuseS3FromS2: Boolean = false): LayeredTimelineSchedule {
        val lanes = mutableListOf<MutableList<ScheduledVideoLayer>>()
        val laneEnd = mutableListOf<Int>()
        var seenLayers = 0

        for (segment in spec.segments) {
            segment.layers.forEachIndexed { layerIndex, layer ->
                val relativeStart = layer.activeStartFrame ?: 0
                val relativeEnd = layer.activeEndFrameExclusive ?: (segment.outputEndFrameExclusive - segment.outputStartFrame)
                val outputStart = segment.outputStartFrame + relativeStart
                val outputEnd = segment.outputStartFrame + relativeEnd
                val duration = outputEnd - outputStart
                require(duration > 0) { "Fenêtre vide dans ${segment.id}/${layer.id}" }
                val useReuse = reuseS3FromS2 && layer.sourceSceneId == "S3"
                val variant = if (useReuse) layer.reuseVariant
                    ?: throw IllegalArgumentException("Réutilisation S3→S2 absente pour ${segment.id}/${layer.id}")
                else null
                val sourceScene = variant?.sourceSceneId ?: layer.sourceSceneId
                val sourceStart = variant?.sourceStartFrame ?: layer.sourceStartFrame
                val rate = variant?.sourceRate ?: layer.sourceRate
                val sourceEnd = sourceStart + floor((duration - 1) * rate + 1e-8).toInt() + 1
                val sourceSceneFrames = spec.sourceSceneFrames[sourceScene]
                    ?: throw IllegalArgumentException("Scène source $sourceScene absente")
                require(sourceStart >= 0 && sourceEnd <= sourceSceneFrames) {
                    "La fenêtre $sourceScene:$sourceStart..$sourceEnd dépasse le rush source dans ${segment.id}/${layer.id}"
                }

                // Layer zero in each shot is the continuous opaque/base lane. All other
                // layers are interval-coloured independently, preserving their overlap.
                val lane = if (layerIndex == 0) 0 else {
                    var available = (1 until laneEnd.size).firstOrNull { laneEnd[it] <= outputStart }
                    if (available == null) {
                        available = laneEnd.size
                        laneEnd.add(0)
                        lanes.add(mutableListOf())
                    }
                    available
                }
                while (lanes.size <= lane) {
                    lanes.add(mutableListOf())
                    laneEnd.add(0)
                }
                require(laneEnd[lane] <= outputStart) {
                    "Deux couches simultanées ont été placées sur le même compositeur $lane"
                }
                val scheduled = ScheduledVideoLayer(
                    layerId = layer.id,
                    segmentId = segment.id,
                    lane = lane,
                    outputStartFrame = outputStart,
                    outputEndFrameExclusive = outputEnd,
                    sourceSceneId = sourceScene,
                    sourceStartFrame = sourceStart,
                    sourceEndFrameExclusive = sourceEnd,
                    sourceRate = rate,
                    anchorX = variant?.anchorX ?: layer.anchorX,
                    anchorY = variant?.anchorY ?: layer.anchorY,
                    zoomStart = variant?.zoomStart ?: layer.zoomStart,
                    zoomEnd = variant?.zoomEnd ?: layer.zoomEnd,
                    rectKeyframes = layer.rectKeyframes,
                    pan = variant?.pan,
                    conditional = layer.activeStartFrame != null,
                    selectedReuse = useReuse
                )
                lanes[lane] += scheduled
                laneEnd[lane] = outputEnd
                seenLayers++
            }
        }
        require(seenLayers == spec.layerCount) { "Le scheduler n'a pas conservé toutes les couches du plan" }
        require(lanes.isNotEmpty() && lanes.first().size == spec.segments.size) {
            "Le plan doit fournir une couche de base couvrant chaque segment" 
        }
        lanes.forEachIndexed { index, lane ->
            require(lane.zipWithNext().all { (a, b) -> a.outputEndFrameExclusive <= b.outputStartFrame }) {
                "Chevauchement non séquencé dans la voie vidéo $index"
            }
        }
        return LayeredTimelineSchedule(
            width = spec.width, height = spec.height, fps = spec.fps, totalFrames = spec.totalFrames,
            lanes = lanes.map { it.toList() }, impacts = spec.impacts, selectedS3FromS2 = reuseS3FromS2
        )
    }
}
