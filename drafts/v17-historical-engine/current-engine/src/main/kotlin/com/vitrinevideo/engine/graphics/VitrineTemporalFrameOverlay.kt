package com.vitrinevideo.engine.graphics

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.Rect
import android.graphics.RectF
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.BitmapOverlay
import androidx.media3.effect.OverlayEffect
import com.vitrinevideo.engine.interpreter.MontageLook
import com.vitrinevideo.engine.interpreter.RenderPlan
import com.vitrinevideo.engine.interpreter.SourceCurve
import com.vitrinevideo.engine.interpreter.TransitionSpec
import com.vitrinevideo.engine.timeline.TimelineEngine
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Reusable, bounded-memory source-frame sampler for universal transitions that declare
 * temporal offsets. Frames are read from the owning scene capture before Transformer starts,
 * then composed as a time-varying overlay over the ordinary Media3 video stream.
 */
@OptIn(UnstableApi::class)
class VitrineTemporalFrameOverlay private constructor(
    private val plan: RenderPlan,
    private val sources: List<TemporalSource>
) : BitmapOverlay() {

    private val timeline = TimelineEngine(plan)
    private val emptyBitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
    private val frameBitmap = Bitmap.createBitmap(plan.width, plan.height, Bitmap.Config.ARGB_8888)
    private val canvas = Canvas(frameBitmap)
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

    override fun getBitmap(presentationTimeUs: Long): Bitmap {
        val frame = timeline.usToFrame(presentationTimeUs)
        val source = sources.firstOrNull { frame in it.transition.startFrame until it.endFrameExcluded }
        if (source == null) return emptyBitmap
        canvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
        val localFrame = frame - source.transition.startFrame
        when (source.transition.sourceFamily) {
            TILE_GRID -> drawTileGrid(source, localFrame)
            MULTI_PANEL -> drawMultiPanel(source, localFrame)
        }
        return frameBitmap
    }

    private fun drawTileGrid(source: TemporalSource, localFrame: Int) {
        val p = source.parameters
        val grid = p.getJSONObject("grid")
        val entry = p.getJSONObject("entry")
        val columns = grid.getInt("columns")
        val rows = grid.getInt("rows")
        val gap = grid.getInt("gap_px")
        require(columns == 3 && rows == 4 && grid.getString("tile_crop") == "cover") {
            "Profil $TILE_GRID non pris en charge par la géométrie déclarée"
        }
        require(grid.getString("duplicate_audio") == "muted")
        val stagger = entry.getInt("tile_stagger_frames")
        val easing = entry.getString("easing")
        val gridScale = entry.getJSONArray("grid_scale")
        val opacityCurve = entry.getJSONArray("tile_opacity")
        val lumaCurve = entry.getJSONArray("luma_multiplier")
        val cellW = (plan.width - gap * (columns - 1)) / columns
        val cellH = (plan.height - gap * (rows - 1)) / rows
        // The original engine lays the tiles on black: the live picture never shows between them.
        canvas.drawColor(Color.BLACK)
        for (index in 0 until columns * rows) {
            val tileLocal = localFrame - index * stagger
            if (tileLocal < 0) continue
            val sourceFrame = source.framesByOutputLocal[localFrame][index]
            val bitmap = source.frames[sourceFrame]
                ?: error("Frame T3 décalée absente: capture=${source.sceneId}, frame=$sourceFrame")
            val scale = SourceCurve.valueAt(gridScale, tileLocal, easing).toFloat()
            val alpha = SourceCurve.valueAt(opacityCurve, tileLocal, easing).coerceIn(0.0, 1.0)
            val luma = SourceCurve.valueAt(lumaCurve, tileLocal, easing).coerceAtLeast(0.0).toFloat()
            val col = index % columns
            val row = index / columns
            val left = col * (cellW + gap).toFloat()
            val top = row * (cellH + gap).toFloat()
            val dest = centeredRect(left, top, cellW.toFloat(), cellH.toFloat(), scale)
            paint.color = Color.WHITE
            paint.alpha = (alpha * 255.0).roundToInt().coerceIn(0, 255)
            paint.colorFilter = lumaFilter(luma)
            canvas.drawBitmap(bitmap, null, dest, paint)
        }
        paint.alpha = 255
        paint.colorFilter = null
    }

    private fun drawMultiPanel(source: TemporalSource, localFrame: Int) {
        val p = source.parameters
        require(p.getInt("panel_count") == 5)
        require(p.getString("layout") == "one_center_plus_four_corner_tiles")
        require(p.getString("duplicate_audio") == "muted")
        val gap = p.getInt("gap_px")
        val border = p.getInt("border_px")
        val borderColor = Color.parseColor(p.getString("border_color"))
        val stagger = p.getInt("panel_stagger_frames")
        val easing = p.getString("easing")
        val opacityCurve = p.getJSONArray("panel_opacity")
        val scaleCurve = p.getJSONArray("panel_scale")
        val mergeCurve = p.getJSONArray("merge_progress")
        val merge = SourceCurve.valueAt(mergeCurve, localFrame, easing).toFloat().coerceIn(0f, 1f)
        val cellW = (plan.width - gap) / 2f
        val cellH = (plan.height - gap) / 2f
        val cells = listOf(
            RectF(0f, 0f, cellW, cellH),
            RectF(cellW + gap, 0f, plan.width.toFloat(), cellH),
            RectF(0f, cellH + gap, cellW, plan.height.toFloat()),
            RectF(cellW + gap, cellH + gap, plan.width.toFloat(), plan.height.toFloat())
        )
        val center = RectF(
            (plan.width - cellW) * 0.5f,
            (plan.height - cellH) * 0.5f,
            (plan.width + cellW) * 0.5f,
            (plan.height + cellH) * 0.5f
        )
        val panelRects = listOf(cells[0], cells[1], center, cells[2], cells[3])
        val panelFrames = source.framesByOutputLocal[localFrame]

        drawPanelBackground(source.frames[panelFrames[2]]
            ?: error("Frame centrale absente: capture=${source.sceneId}, frame=${panelFrames[2]}"))

        // Corner panels converge toward the declared center panel during the merge;
        // the zero-offset center sample expands to the live full-frame scene.
        for (index in listOf(0, 1, 3, 4)) {
            val tileLocal = localFrame - index * stagger
            if (tileLocal < 0) continue
            val bitmap = source.frames[panelFrames[index]]
                ?: error("Frame décalée absente: capture=${source.sceneId}, frame=${panelFrames[index]}")
            val panelOpacity = SourceCurve.valueAt(opacityCurve, tileLocal, easing).coerceIn(0.0, 1.0).toFloat()
            val panelScale = SourceCurve.valueAt(scaleCurve, tileLocal, easing).toFloat()
            val base = panelRects[index]
            val cx = base.centerX() + (center.centerX() - base.centerX()) * merge
            val cy = base.centerY() + (center.centerY() - base.centerY()) * merge
            val w = base.width() * panelScale * (1f - merge)
            val h = base.height() * panelScale * (1f - merge)
            val dest = RectF(cx - w * 0.5f, cy - h * 0.5f, cx + w * 0.5f, cy + h * 0.5f)
            val panelAlpha = (panelOpacity * (1f - merge) * 255f).roundToInt().coerceIn(0, 255)
            if (panelAlpha == 0 || w <= 0f || h <= 0f) continue
            paint.color = Color.WHITE
            paint.alpha = panelAlpha
            paint.colorFilter = null
            canvas.drawBitmap(bitmap, null, dest, paint)
            drawBorder(dest, border, borderColor, panelAlpha)
        }

        val centerBitmap = source.frames[panelFrames[2]]
            ?: error("Frame centrale décalée absente: capture=${source.sceneId}, frame=${panelFrames[2]}")
        val centerLocal = localFrame - 2 * stagger
        val centerOpacity = if (centerLocal < 0) 0f else
            SourceCurve.valueAt(opacityCurve, centerLocal, easing).coerceIn(0.0, 1.0).toFloat()
        val centerScale = if (centerLocal < 0) 0f else SourceCurve.valueAt(scaleCurve, centerLocal, easing).toFloat()
        val start = centeredRect(center.left, center.top, center.width(), center.height(), centerScale)
        val dest = RectF(
            start.left + (0f - start.left) * merge,
            start.top + (0f - start.top) * merge,
            start.right + (plan.width.toFloat() - start.right) * merge,
            start.bottom + (plan.height.toFloat() - start.bottom) * merge
        )
        val centerAlpha = ((centerOpacity * (1f - merge) + merge) * 255f).roundToInt().coerceIn(0, 255)
        paint.color = Color.WHITE
        paint.alpha = centerAlpha
        paint.colorFilter = null
        canvas.drawBitmap(centerBitmap, null, dest, paint)
        if (merge < 1f) drawBorder(dest, border, borderColor, centerAlpha)
        paint.alpha = 255
    }

    /** Original panel background: the live picture blurred (sigma 18 px), 62 % towards RGB 7, 8, 10. */
    private fun drawPanelBackground(live: Bitmap) {
        // Averaged down to 20 columns, then enlarged with interpolation: sigma 18 px at 720 px wide.
        var small = live
        while (small.width / 2 >= BACKGROUND_COLUMNS) {
            small = Bitmap.createScaledBitmap(small, small.width / 2, max(1, small.height / 2), true)
        }
        small = Bitmap.createScaledBitmap(
            small, BACKGROUND_COLUMNS, (BACKGROUND_COLUMNS * plan.height / plan.width.toDouble()).roundToInt(), true
        )
        paint.color = Color.WHITE
        paint.colorFilter = null
        canvas.drawBitmap(small, null, RectF(0f, 0f, plan.width.toFloat(), plan.height.toFloat()), paint)
        canvas.drawColor(Color.argb((0.62 * 255).roundToInt(), 7, 8, 10))
    }

    private fun drawBorder(rect: RectF, width: Int, color: Int, alpha: Int) {
        if (width <= 0 || alpha <= 0) return
        paint.colorFilter = null
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = width.toFloat()
        paint.color = color
        paint.alpha = alpha
        canvas.drawRect(rect, paint)
        paint.style = Paint.Style.FILL
    }

    private fun centeredRect(left: Float, top: Float, width: Float, height: Float, scale: Float): RectF {
        val cx = left + width * 0.5f
        val cy = top + height * 0.5f
        val w = width * scale
        val h = height * scale
        return RectF(cx - w * 0.5f, cy - h * 0.5f, cx + w * 0.5f, cy + h * 0.5f)
    }

    private fun lumaFilter(multiplier: Float): ColorFilter = ColorMatrixColorFilter(
        ColorMatrix(floatArrayOf(
            multiplier, 0f, 0f, 0f, 0f,
            0f, multiplier, 0f, 0f, 0f,
            0f, 0f, multiplier, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        ))
    )

    override fun release() {
        // Media3 may still have a GL upload queued for the most recently returned overlay
        // bitmap when release is called. Let the bitmaps become GC-eligible with this effect
        // rather than recycling backing pixels while the consumer may still reference them.
        super.release()
    }

    companion object {
        private const val TILE_GRID = "R4_TILED_GRID_INTRO"
        private const val MULTI_PANEL = "R2_MULTI_PANEL_SPLIT"
        private const val BACKGROUND_COLUMNS = 20
        private const val MAX_CACHE_BYTES = 64L * 1024L * 1024L

        fun createEffect(plan: RenderPlan, captures: Map<String, CaptureSource>): OverlayEffect? {
            val transitions = plan.transitions.filter { it.sourceFamily in setOf(TILE_GRID, MULTI_PANEL) }
            if (transitions.isEmpty()) return null
            val sources = mutableListOf<TemporalSource>()
            try {
                transitions.forEach { transition -> sources += prepareSource(plan, captures, transition) }
                return OverlayEffect(listOf(VitrineTemporalFrameOverlay(plan, sources)))
            } catch (failure: Throwable) {
                sources.forEach { it.recycle() }
                throw failure
            }
        }

        private fun prepareSource(
            plan: RenderPlan,
            captures: Map<String, CaptureSource>,
            transition: TransitionSpec
        ): TemporalSource {
            val params = JSONObject(transition.sourceParametersJson)
            val offsets = when (transition.sourceFamily) {
                TILE_GRID -> {
                    val grid = params.getJSONObject("grid")
                    require(grid.getString("tile_crop") == "cover" && grid.getString("duplicate_audio") == "muted")
                    grid.getJSONArray("tile_time_offsets_frames").toIntList()
                }
                MULTI_PANEL -> {
                    require(params.getInt("panel_count") == 5 && params.getString("duplicate_audio") == "muted")
                    params.getJSONArray("panel_time_offsets_frames").toIntList()
                }
                else -> error("Transition temporelle inconnue: ${transition.sourceFamily}")
            }
            val expectedCount = if (transition.sourceFamily == TILE_GRID) {
                params.getJSONObject("grid").getInt("columns") * params.getJSONObject("grid").getInt("rows")
            } else params.getInt("panel_count")
            require(offsets.size == expectedCount && transition.durationFrames > 0)

            val scene = plan.scenes.firstOrNull { it.id == transition.sourceScene }
                ?: error("Scène source absente pour ${transition.sourceFamily}: ${transition.sourceScene}")
            val capture = captures[scene.id]
                ?: error("Capture source absente pour ${transition.sourceFamily}: ${scene.id}")
            val sourceDurationFrames = (capture.durationUs * plan.fps / 1_000_000L).toInt()
            val frameMap = Array(transition.durationFrames) { local ->
                val outputFrame = transition.startFrame + local
                val shot = scene.shots.firstOrNull {
                    outputFrame in it.outStartFrame until it.outEndFrameExcluded
                } ?: error("Aucun segment source pour ${scene.id} à la frame $outputFrame")
                val currentSourceFrame = shot.sourceFrameAtOutputFrame(outputFrame)
                // Borrowed on another template's rhythm, a delayed panel may look past the end of
                // the take: it then holds the first or last real image instead of failing.
                IntArray(offsets.size) { index ->
                    (currentSourceFrame + offsets[index]).coerceIn(0, max(0, sourceDurationFrames - 1))
                }
            }

            val wantedFrames = frameMap.flatMap { it.toList() }.toSortedSet()
            val cellWidth: Int
            val cellHeight: Int
            if (transition.sourceFamily == TILE_GRID) {
                val grid = params.getJSONObject("grid")
                cellWidth = (plan.width - grid.getInt("gap_px") * (grid.getInt("columns") - 1)) / grid.getInt("columns")
                cellHeight = (plan.height - grid.getInt("gap_px") * (grid.getInt("rows") - 1)) / grid.getInt("rows")
            } else {
                cellWidth = plan.width / 2
                cellHeight = plan.height / 2
            }
            val estimatedBytes = wantedFrames.size.toLong() * cellWidth * cellHeight * 4L
            require(estimatedBytes <= MAX_CACHE_BYTES) {
                "Cache frames décalées trop volumineux: ${estimatedBytes / (1024 * 1024)} MiB"
            }
            wantedFrames.forEach { sourceFrame ->
                require(sourceFrame >= 0 && sourceFrame < sourceDurationFrames) {
                    "Frame décalée hors capture ${scene.id}: $sourceFrame / $sourceDurationFrames"
                }
            }

            val frames = decodeFrames(capture.file, wantedFrames, plan.fps, cellWidth, cellHeight, plan.look)
            return TemporalSource(
                transition = transition,
                endFrameExcluded = transition.startFrame + transition.durationFrames,
                parameters = params,
                sceneId = scene.id,
                framesByOutputLocal = frameMap,
                frames = frames
            )
        }

        private fun decodeFrames(
            file: File,
            frameIndices: Set<Int>,
            fps: Int,
            width: Int,
            height: Int,
            look: MontageLook
        ): Map<Int, Bitmap> {
            val result = linkedMapOf<Int, Bitmap>()
            try {
                CaptureFrameReader.read(file, frameIndices, fps, 0, 0) { frame, bitmap ->
                    result[frame] = centerCrop(bitmap, width, height, look)
                }
            } catch (failure: Throwable) {
                result.values.forEach { if (!it.isRecycled) it.recycle() }
                throw failure
            }
            return result
        }

        private fun centerCrop(source: Bitmap, width: Int, height: Int, look: MontageLook): Bitmap {
            val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val sourceAspect = source.width.toDouble() / max(1, source.height)
            val targetAspect = width.toDouble() / max(1, height)
            val src: Rect = if (sourceAspect > targetAspect) {
                val cropWidth = (source.height * targetAspect).roundToInt().coerceIn(1, source.width)
                val left = (source.width - cropWidth) / 2
                Rect(left, 0, left + cropWidth, source.height)
            } else {
                val cropHeight = (source.width / targetAspect).roundToInt().coerceIn(1, source.height)
                val top = (source.height - cropHeight) / 2
                Rect(0, top, source.width, top + cropHeight)
            }
            Canvas(output).drawBitmap(
                source,
                src,
                Rect(0, 0, width, height),
                Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                    // Same colours as the live picture around the tiles.
                    if (look == MontageLook.RESTAURATION_T3) colorFilter = ColorMatrixColorFilter(PREPARED_T3)
                }
            )
            return output
        }

        /** `eq=contrast=1.045:saturation=1.09:brightness=0.008`, as in the T3 prepare shader. */
        private val PREPARED_T3: ColorMatrix = run {
            val luma = floatArrayOf(0.2126f, 0.7152f, 0.0722f)
            val rows = FloatArray(20)
            for (row in 0 until 3) {
                for (col in 0 until 3) rows[row * 5 + col] = (1.045f - 1.09f) * luma[col] + if (row == col) 1.09f else 0f
                rows[row * 5 + 4] = -0.0136f * 255f
            }
            rows[18] = 1f
            ColorMatrix(rows)
        }

        private fun JSONArray.toIntList(): List<Int> = (0 until length()).map { getInt(it) }
    }
}

private data class TemporalSource(
    val transition: TransitionSpec,
    val endFrameExcluded: Int,
    val parameters: JSONObject,
    val sceneId: String,
    val framesByOutputLocal: Array<IntArray>,
    val frames: Map<Int, Bitmap>
) {
    fun recycle() = frames.values.forEach { if (!it.isRecycled) it.recycle() }
}
