package com.vitrinevideo.engine.graphics

import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.os.Build
import java.io.ByteArrayOutputStream
import java.io.File
import com.vitrinevideo.engine.interpreter.MontageLook
import com.vitrinevideo.engine.interpreter.RenderPlan
import com.vitrinevideo.engine.video.GradeMeasure
import com.vitrinevideo.engine.video.IncomingPicture
import com.vitrinevideo.engine.video.MontageFrames
import com.vitrinevideo.engine.video.SceneGrade
import kotlin.math.max
import kotlin.math.roundToInt

/** Reads exact pictures of a take before the render starts, so one decoder is enough during it. */
internal object CaptureFrameReader {
    /**
     * Calls [use] with each requested picture; the bitmap is recycled right after. Some codecs stop
     * answering after a series of random reads: the file is reopened once before giving up.
     */
    fun read(file: File, frames: Collection<Int>, fps: Int, maxWidth: Int, maxHeight: Int, use: (Int, Bitmap) -> Unit) {
        var retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(file.absolutePath)
            for (frame in frames) {
                val timeUs = frame * 1_000_000L / fps
                var decoded = runCatching { grab(retriever, timeUs, maxWidth, maxHeight) }.getOrNull()
                if (decoded == null) {
                    runCatching { retriever.release() }
                    retriever = MediaMetadataRetriever().also { it.setDataSource(file.absolutePath) }
                    decoded = grab(retriever, timeUs, maxWidth, maxHeight)
                }
                val bitmap = decoded ?: error("Image $frame illisible dans ${file.name}")
                try {
                    use(frame, bitmap)
                } finally {
                    if (!bitmap.isRecycled) bitmap.recycle()
                }
            }
        } finally {
            retriever.release()
        }
    }

    private fun grab(retriever: MediaMetadataRetriever, timeUs: Long, maxWidth: Int, maxHeight: Int): Bitmap? =
        if (Build.VERSION.SDK_INT >= 27 && maxWidth > 0) {
            retriever.getScaledFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST, maxWidth, maxHeight)
        } else retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST)
}

/** Take of one scene, as validated before the render. */
data class CaptureSource(val file: File, val durationUs: Long)

/** Pictures and measurements a montage needs from the takes before the first frame is drawn. */
class MontageStills private constructor(
    private val pictures: Map<String, ByteArray>,
    val grades: Map<String, SceneGrade>
) {
    /** Compressed in memory: a dozen full pictures would not fit in a small phone otherwise. */
    fun jpeg(picture: IncomingPicture): ByteArray = pictures[picture.key]
        ?: error("Image d'arrivée absente: ${picture.key}")

    companion object {
        fun load(plan: RenderPlan, captures: Map<String, CaptureSource>): MontageStills {
            fun source(sceneId: String) = captures[sceneId] ?: error("Prise absente: $sceneId")
            fun lastFrame(source: CaptureSource) = max(0, (source.durationUs * plan.fps / 1_000_000L).toInt() - 1)

            val pictures = mutableMapOf<String, ByteArray>()
            MontageFrames.requiredPictures(plan).groupBy { it.sceneId }.forEach { (sceneId, wanted) ->
                val source = source(sceneId)
                val last = lastFrame(source)
                val byFrame = wanted.groupBy { it.sourceFrame.coerceIn(0, last) }.toSortedMap()
                CaptureFrameReader.read(source.file, byFrame.keys, plan.fps, 0, 0) { frame, bitmap ->
                    val scale = (plan.height.toDouble() / bitmap.height).coerceAtMost(1.0)
                    val fitted = if (scale < 1.0) Bitmap.createScaledBitmap(
                        bitmap, max(1, (bitmap.width * scale).roundToInt()), plan.height, true
                    ) else bitmap
                    val bytes = ByteArrayOutputStream().also { fitted.compress(Bitmap.CompressFormat.JPEG, 96, it) }.toByteArray()
                    if (fitted !== bitmap) fitted.recycle()
                    byFrame.getValue(frame).forEach { pictures[it.key] = bytes }
                }
            }

            val grades = if (plan.look != MontageLook.RESTAURATION_T1) emptyMap() else plan.scenes.associate { scene ->
                val source = source(scene.id)
                val last = lastFrame(source)
                val frames = (scene.startFrame until scene.endFrameExcluded step GradeMeasure.STRIDE).map { output ->
                    scene.shots.first { output in it.outStartFrame until it.outEndFrameExcluded }
                        .sourceFrameAtOutputFrame(output).coerceIn(0, last)
                }.distinct()
                val samples = mutableListOf<GradeMeasure.Sample>()
                CaptureFrameReader.read(source.file, frames, plan.fps, GradeMeasure.PROXY_HEIGHT, GradeMeasure.PROXY_HEIGHT) { _, bitmap ->
                    val proxy = Bitmap.createScaledBitmap(bitmap, GradeMeasure.PROXY_WIDTH, GradeMeasure.PROXY_HEIGHT, true)
                    val pixels = IntArray(proxy.width * proxy.height)
                    proxy.getPixels(pixels, 0, proxy.width, 0, 0, proxy.width, proxy.height)
                    if (proxy !== bitmap) proxy.recycle()
                    samples += GradeMeasure.sample(pixels)
                }
                scene.id to GradeMeasure.grade(samples)
            }
            return MontageStills(pictures, grades)
        }
    }
}
