package com.vitrinevideo.engine.video

import android.content.Context
import android.opengl.GLES20
import androidx.annotation.OptIn
import androidx.media3.common.GlObjectsProvider
import androidx.media3.common.GlTextureInfo
import androidx.media3.common.VideoFrameProcessingException
import androidx.media3.common.util.GlProgram
import androidx.media3.common.util.GlUtil
import androidx.media3.common.util.Size
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.BaseGlShaderProgram
import androidx.media3.effect.GlEffect
import androidx.media3.effect.GlShaderProgram
import com.vitrinevideo.engine.interpreter.LayerImpactSpec
import com.vitrinevideo.engine.interpreter.LayerRectKeyframeSpec
import com.vitrinevideo.engine.timeline.ScheduledVideoLayer
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.pow

/** Per-source Media3 effect implementing the T2 layer crop, keyframed viewport and impact trail. */
@OptIn(UnstableApi::class)
class LayeredClipGlEffect(
    private val layer: ScheduledVideoLayer,
    private val fps: Int,
    private val canvasWidth: Int,
    private val canvasHeight: Int,
    private val impacts: List<LayerImpactSpec>,
    private val applyImpact: Boolean
) : GlEffect {
    override fun toGlShaderProgram(context: Context, useHdr: Boolean): GlShaderProgram =
        LayeredClipShaderProgram(layer, fps, canvasWidth, canvasHeight, impacts, applyImpact, useHdr)

    override fun isNoOp(inputWidth: Int, inputHeight: Int): Boolean = false
}

/** Values exposed for deterministic JVM tests of the official keyframe/impact evaluation. */
data class LayeredFrameGeometry(
    val x: Double,
    val y: Double,
    val width: Double,
    val height: Double,
    val zoom: Double,
    val anchorX: Double,
    val anchorY: Double,
    val impactProgress: Double,
    val impactPower: Double,
    val impactPivotX: Double,
    val impactPivotY: Double
)

object LayeredFrameGeometryEvaluator {
    /** Media3 sequence timestamps are absolute on the composed timeline; source keyframes are shot-local. */
    fun localFrameAtPresentationTimeUs(layer: ScheduledVideoLayer, presentationTimeUs: Long, fps: Int): Int {
        require(fps > 0) { "Cadence vidéo invalide" }
        val timelineFrame = floor(presentationTimeUs * fps / 1_000_000.0 + 1e-4).toInt()
        return timelineFrame - layer.outputStartFrame
    }

    fun evaluate(
        layer: ScheduledVideoLayer,
        localFrame: Int,
        fps: Int,
        canvasWidth: Int,
        canvasHeight: Int,
        impacts: List<LayerImpactSpec> = emptyList(),
        applyImpact: Boolean = false
    ): LayeredFrameGeometry {
        val frame = localFrame.coerceIn(0, (layer.outputEndFrameExclusive - layer.outputStartFrame - 1).coerceAtLeast(0))
        val rect = interpolateRect(layer.rectKeyframes, frame, canvasWidth.toDouble(), canvasHeight.toDouble())
        val duration = (layer.outputEndFrameExclusive - layer.outputStartFrame).coerceAtLeast(1)
        val zoomT = smooth((frame.toDouble() / (duration - 1).coerceAtLeast(1)).coerceIn(0.0, 1.0))
        val zoom = layer.zoomStart + (layer.zoomEnd - layer.zoomStart) * zoomT
        val pan = layer.pan
        val panT = if (pan == null) 0.0 else smooth(((frame - pan.frame).toDouble() / (duration - 1 - pan.frame).coerceAtLeast(1)).coerceIn(0.0, 1.0))
        val anchorX = if (pan == null) layer.anchorX else layer.anchorX + (pan.anchorX - layer.anchorX) * panT
        val anchorY = if (pan == null) layer.anchorY else layer.anchorY + (pan.anchorY - layer.anchorY) * panT
        val globalFrame = layer.outputStartFrame + frame
        val impact = if (applyImpact) impacts.firstOrNull { globalFrame in (it.atFrame - it.beforeFrames) until (it.atFrame + it.afterFrames) } else null
        val progress = when {
            impact == null -> 0.0
            globalFrame < impact.atFrame -> 1.0 - (impact.atFrame - globalFrame).toDouble() / (impact.beforeFrames + 1).toDouble()
            else -> 1.0 - (globalFrame - impact.atFrame).toDouble() / impact.afterFrames.toDouble()
        }.coerceIn(0.0, 1.0)
        val power = impact?.power?.times(progress.pow(1.46)) ?: 0.0
        return LayeredFrameGeometry(
            x = rect[0], y = rect[1], width = rect[2], height = rect[3], zoom = zoom,
            anchorX = anchorX, anchorY = anchorY, impactProgress = progress, impactPower = power,
            impactPivotX = impact?.pivotX ?: 0.5, impactPivotY = impact?.pivotY ?: 0.5
        )
    }

    private fun interpolateRect(keys: List<LayerRectKeyframeSpec>, frame: Int, width: Double, height: Double): DoubleArray {
        if (keys.isEmpty()) return doubleArrayOf(0.0, 0.0, width, height)
        if (frame <= keys.first().frame) return doubleArrayOf(keys.first().x, keys.first().y, keys.first().width, keys.first().height)
        if (frame >= keys.last().frame) return doubleArrayOf(keys.last().x, keys.last().y, keys.last().width, keys.last().height)
        val right = keys.indexOfFirst { it.frame >= frame }
        val a = keys[right - 1]
        val b = keys[right]
        val t = smooth((frame - a.frame).toDouble() / (b.frame - a.frame).toDouble())
        return doubleArrayOf(
            a.x + (b.x - a.x) * t,
            a.y + (b.y - a.y) * t,
            a.width + (b.width - a.width) * t,
            a.height + (b.height - a.height) * t
        )
    }

    private fun smooth(value: Double): Double = value * value * (3.0 - 2.0 * value)
}

@OptIn(UnstableApi::class)
private class LayeredClipShaderProgram(
    private val layer: ScheduledVideoLayer,
    private val fps: Int,
    private val canvasWidth: Int,
    private val canvasHeight: Int,
    private val impacts: List<LayerImpactSpec>,
    private val applyImpact: Boolean,
    useHdr: Boolean
) : BaseGlShaderProgram(useHdr, /* texturePoolCapacity= */ 2) {
    private var program: GlProgram? = null
    private var inputWidth = canvasWidth
    private var inputHeight = canvasHeight

    override fun configure(inputWidth: Int, inputHeight: Int): Size {
        this.inputWidth = inputWidth.coerceAtLeast(1)
        this.inputHeight = inputHeight.coerceAtLeast(1)
        if (program == null) {
            program = GlProgram(VERTEX_SHADER, FRAGMENT_SHADER).apply {
                setBufferAttribute("aFramePosition", GlUtil.getNormalizedCoordinateBounds(), GlUtil.HOMOGENEOUS_COORDINATE_VECTOR_SIZE)
            }
        }
        return Size(canvasWidth, canvasHeight)
    }

    override fun drawFrame(inputTexId: Int, presentationTimeUs: Long) {
        val shader = program ?: throw VideoFrameProcessingException("Shader multicouche non initialisé")
        val localFrame = LayeredFrameGeometryEvaluator.localFrameAtPresentationTimeUs(layer, presentationTimeUs, fps)
        val state = LayeredFrameGeometryEvaluator.evaluate(
            layer, localFrame, fps, canvasWidth, canvasHeight, impacts, applyImpact
        )
        shader.use()
        shader.setSamplerTexIdUniform("uTexSampler", inputTexId, 0)
        shader.setFloatsUniform("uCanvas", floatArrayOf(canvasWidth.toFloat(), canvasHeight.toFloat()))
        shader.setFloatsUniform("uInput", floatArrayOf(inputWidth.toFloat(), inputHeight.toFloat()))
        shader.setFloatsUniform("uRect", floatArrayOf(state.x.toFloat(), state.y.toFloat(), state.width.toFloat(), state.height.toFloat()))
        shader.setFloatsUniform("uZoomAnchor", floatArrayOf(state.zoom.toFloat(), state.anchorX.toFloat(), state.anchorY.toFloat(), 0f))
        shader.setFloatsUniform("uImpact", floatArrayOf(state.impactPower.toFloat(), state.impactProgress.toFloat(), state.impactPivotX.toFloat(), state.impactPivotY.toFloat()))
        shader.bindAttributesAndUniforms()
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
        GlUtil.checkGlError()
    }

    override fun release() {
        super.release()
        program?.delete()
        program = null
    }

    companion object {
        private const val VERTEX_SHADER = """
            attribute vec4 aFramePosition;
            varying vec2 vTexSamplingCoord;
            void main() {
                gl_Position = aFramePosition;
                vTexSamplingCoord = vec2(aFramePosition.x * 0.5 + 0.5, aFramePosition.y * 0.5 + 0.5);
            }
        """
        private const val FRAGMENT_SHADER = """
            precision highp float;
            uniform sampler2D uTexSampler;
            uniform vec2 uCanvas;
            uniform vec2 uInput;
            uniform vec4 uRect;
            uniform vec4 uZoomAnchor;
            uniform vec4 uImpact;
            varying vec2 vTexSamplingCoord;

            float ease(float t) { return t * t * (3.0 - 2.0 * t); }
            float clampRange(float value, float low, float high) { return min(max(value, low), high); }
            vec4 sampleLayer(vec2 pixel, float grow, vec2 baseSize, vec2 baseOffset, vec2 pivot) {
                vec2 drawSize = baseSize * grow;
                vec2 offset = vec2(
                    clampRange(pivot.x + (baseOffset.x - pivot.x) * grow, uRect.z - drawSize.x, 0.0),
                    clampRange(pivot.y + (baseOffset.y - pivot.y) * grow, uRect.w - drawSize.y, 0.0)
                );
                vec2 local = pixel - uRect.xy - offset;
                vec2 uv = local / drawSize;
                if (uv.x < 0.0 || uv.x > 1.0 || uv.y < 0.0 || uv.y > 1.0) return vec4(0.0);
                return texture2D(uTexSampler, vec2(uv.x, 1.0 - uv.y));
            }
            void main() {
                vec2 pixel = vec2(vTexSamplingCoord.x * uCanvas.x, (1.0 - vTexSamplingCoord.y) * uCanvas.y);
                if (pixel.x < uRect.x || pixel.x >= uRect.x + uRect.z || pixel.y < uRect.y || pixel.y >= uRect.y + uRect.w) {
                    gl_FragColor = vec4(0.0);
                    return;
                }
                float scale = max(uRect.z / uInput.x, uRect.w / uInput.y) * uZoomAnchor.x;
                vec2 size = uInput * scale;
                vec2 offset = (uRect.zw - size) * uZoomAnchor.yz;
                vec2 pivot = uRect.zw * uImpact.zw;
                float power = uImpact.x;
                vec4 color = sampleLayer(pixel, 1.0 + power, size, offset, pivot);
                float p = uImpact.y;
                if (power > 0.02) {
                    vec4 ghost1 = sampleLayer(pixel, 1.0 + power * 1.32, size, offset, pivot);
                    vec4 ghost2 = sampleLayer(pixel, 1.0 + power * 1.64, size, offset, pivot);
                    float a1 = p * 0.23;
                    float a2 = p * 0.11;
                    color.rgb = mix(color.rgb, ghost1.rgb, a1);
                    color.rgb = mix(color.rgb, ghost2.rgb, a2);
                }
                gl_FragColor = color;
            }
        """
    }
}
