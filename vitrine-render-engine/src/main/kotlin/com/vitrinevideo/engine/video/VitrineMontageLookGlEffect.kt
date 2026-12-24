package com.vitrinevideo.engine.video

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.opengl.GLES20
import androidx.annotation.OptIn
import androidx.media3.common.util.GlProgram
import androidx.media3.common.util.GlUtil
import androidx.media3.common.util.Size
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.BaseGlShaderProgram
import androidx.media3.effect.GlEffect
import androidx.media3.effect.GlShaderProgram
import com.vitrinevideo.engine.graphics.MontageStills
import com.vitrinevideo.engine.graphics.VitrineBitmapTextOverlay
import com.vitrinevideo.engine.interpreter.ActiveScrims
import com.vitrinevideo.engine.interpreter.CutImpactSpec
import com.vitrinevideo.engine.interpreter.MontageLook
import com.vitrinevideo.engine.interpreter.NamedTransitionShape
import com.vitrinevideo.engine.interpreter.RenderPlan
import com.vitrinevideo.engine.interpreter.SourceCurve
import com.vitrinevideo.engine.interpreter.TransitionSpec
import com.vitrinevideo.engine.timeline.TimelineEngine
import org.json.JSONObject
import java.util.Random
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.round
import kotlin.math.roundToInt

/** Preparation of the takes before any effect (R-T3 only). */
@OptIn(UnstableApi::class)
class VitrineMontagePrepareGlEffect(private val plan: RenderPlan) : GlEffect {
    override fun toGlShaderProgram(context: Context, useHdr: Boolean): GlShaderProgram =
        object : BaseGlShaderProgram(useHdr, 1) {
            private val gl = GlPasses()
            private var pixel = floatArrayOf(0f, 0f)

            override fun configure(inputWidth: Int, inputHeight: Int): Size {
                pixel = preparePixel(plan, inputWidth, inputHeight)
                return Size(inputWidth, inputHeight)
            }

            override fun drawFrame(inputTexId: Int, presentationTimeUs: Long) {
                gl.draw(MontageLookShaders.PREPARE_T3, inputTexId, null) { setFloatsUniform("uPixel", pixel) }
            }

            override fun release() {
                super.release()
                gl.release()
            }
        }
}

/** One pixel of the 720x1280 picture, in texture units of a take of this size. */
private fun preparePixel(plan: RenderPlan, width: Int, height: Int): FloatArray {
    val (x, y) = ShotCamera.aspect(width, height, plan.width, plan.height)
    return floatArrayOf(x / plan.width, y / plan.height)
}

/**
 * Everything a montage engine applies to the finished picture, in its original order: grading, named
 * transitions, still ending, cut accents, closing fade, vignette, gradient and darkening under texts.
 */
@OptIn(UnstableApi::class)
class VitrineMontageLookGlEffect(private val plan: RenderPlan, private val stills: MontageStills) : GlEffect {
    override fun toGlShaderProgram(context: Context, useHdr: Boolean): GlShaderProgram =
        object : BaseGlShaderProgram(useHdr, 2) {
            private val gl = GlPasses()
            private val painter = MontagePainter(plan, stills, gl)
            private val timeline = TimelineEngine(plan)

            override fun configure(inputWidth: Int, inputHeight: Int): Size = Size(plan.width, plan.height)

            override fun drawFrame(inputTexId: Int, presentationTimeUs: Long) =
                painter.paint(inputTexId, timeline.usToFrame(presentationTimeUs), null)

            override fun release() {
                super.release()
                gl.release()
            }
        }
}

/** Dish swipe / camera whip of R-T5: it carries the texts, so it comes after them. */
@OptIn(UnstableApi::class)
class VitrineWhipGlEffect(
    private val plan: RenderPlan,
    private val stills: MontageStills,
    private val text: VitrineBitmapTextOverlay?
) : GlEffect {
    override fun toGlShaderProgram(context: Context, useHdr: Boolean): GlShaderProgram =
        object : BaseGlShaderProgram(useHdr, 2) {
            private val gl = GlPasses()
            private val painter = MontagePainter(plan, stills, gl)
            private val timeline = TimelineEngine(plan)
            private val whips = MontageFrames.whips(plan)
            private var arrivalFor: TransitionSpec? = null

            override fun configure(inputWidth: Int, inputHeight: Int): Size = Size(plan.width, plan.height)

            override fun drawFrame(inputTexId: Int, presentationTimeUs: Long) {
                val frame = timeline.usToFrame(presentationTimeUs)
                // The departure is the first picture of the whip; the two before cover a dropped frame.
                val whip = whips.firstOrNull { frame in it.startFrame - 2 until it.startFrame + it.durationFrames }
                if (whip == null || frame <= whip.startFrame) {
                    if (whip != null) gl.draw(MontageLookShaders.COPY, inputTexId, gl.target(DEPARTURE, plan.width, plan.height)) {}
                    arrivalFor = null
                    gl.draw(MontageLookShaders.COPY, inputTexId, null) {}
                    return
                }
                val arrival = gl.target(ARRIVAL, plan.width, plan.height)
                if (arrivalFor !== whip) {
                    paintArrival(whip, arrival)
                    arrivalFor = whip
                }
                val step = frame - whip.startFrame
                val last = whip.durationFrames - 1
                if (step == last) {
                    gl.draw(MontageLookShaders.COPY, arrival.texture, null) {}
                    return
                }
                val p = step.toDouble() / last
                val travel = halfEven(plan.width * p * p * (3.0 - 2.0 * p))
                val blur = halfEven(whip.whipBlurPx * (1.0 - abs(2.0 * p - 1.0)))
                val strip = if (blur > 0) gl.target(STRIP, plan.width, plan.height) else null
                gl.draw(MontageLookShaders.WHIP, gl.target(DEPARTURE, plan.width, plan.height).texture, strip) {
                    setSamplerTexIdUniform("uNext", arrival.texture, 1)
                    setFloatsUniform("uSize", floatArrayOf(plan.width.toFloat(), plan.height.toFloat()))
                    setFloatsUniform("uSlide", floatArrayOf(travel.toFloat(), if (whip.direction.equals("left", true)) 1f else -1f))
                }
                if (strip != null) gl.blur(strip, null, blur.toDouble())
            }

            private fun paintArrival(whip: TransitionSpec, into: GlTarget) {
                val picture = MontageFrames.whipArrival(plan, whip)
                val bare = gl.target(BARE, plan.width, plan.height)
                painter.paint(painter.still(picture, prepared = true), picture.outputFrame, bare)
                val drawn = text?.textAt(picture.outputFrame)
                if (drawn == null) {
                    gl.draw(MontageLookShaders.COPY, bare.texture, into) {}
                    return
                }
                val (bitmap, top) = drawn
                val band = floatArrayOf(top.toFloat() / plan.height, bitmap.height.toFloat() / plan.height)
                val texture = gl.upload("text", bitmap)
                bitmap.recycle()
                gl.draw(MontageLookShaders.TEXT_OVER, bare.texture, into) {
                    setSamplerTexIdUniform("uText", texture, 1)
                    setFloatsUniform("uBand", band)
                }
            }

            override fun release() {
                super.release()
                gl.release()
            }
        }

    private companion object {
        const val DEPARTURE = "departure"
        const val ARRIVAL = "arrival"
        const val STRIP = "strip"
        const val BARE = "bare"
    }
}

/** Runs the treatment of one montage on one picture; [paint] writes in the current buffer when `into` is null. */
@OptIn(UnstableApi::class)
internal class MontagePainter(private val plan: RenderPlan, private val stills: MontageStills, private val gl: GlPasses) {
    private val width = plan.width
    private val height = plan.height
    private val size = floatArrayOf(width.toFloat(), height.toFloat())
    private val incoming = MontageFrames.incomingByFrame(plan)
    private var holding = false
    private var stillKey: String? = null
    private var subjectReady = false
    private var grainFrame = -1
    private val grainPixels = IntArray((width / 4) * (height / 4))
    private val grainBitmap by lazy { Bitmap.createBitmap(width / 4, height / 4, Bitmap.Config.ARGB_8888) }

    fun paint(input: Int, frame: Int, into: GlTarget?) {
        val scene = plan.scenes.first { frame.coerceIn(0, plan.totalFrames - 1) in it.startFrame until it.endFrameExcluded }
        var texture = grade(input, scene.id, frame, "graded")
        texture = namedTransition(texture, frame)
        texture = stillEnding(texture, frame)
        plan.cutImpacts.firstOrNull { frame in it.startFrame until it.endFrameExcluded }
            ?.let { texture = accent(texture, it, frame) }
        plan.transitions.firstOrNull {
            it.sourceFamily == MontageFrames.BACKGROUND_FADE && frame in it.startFrame until it.startFrame + it.durationFrames
        }?.let { texture = backgroundFade(texture, it, frame) }
        underText(texture, frame, into)
    }

    /** Picture of the next scene with its own framing; [prepared] adds the treatment made before the effects. */
    fun still(picture: IncomingPicture, prepared: Boolean): Int {
        val target = gl.target("still", width, height)
        val key = "${picture.key}/${picture.outputFrame}/$prepared"
        if (stillKey == key) return target.texture
        val bytes = stills.jpeg(picture)
        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: error("Image d'arrivée illisible: ${picture.key}")
        val aspect = ShotCamera.aspect(bitmap.width, bitmap.height, width, height)
        val texture = gl.upload("still-source", bitmap)
        bitmap.recycle()
        val shot = plan.scenes.first { it.id == picture.sceneId }.shots
            .first { picture.outputFrame in it.outStartFrame until it.outEndFrameExcluded }
        val camera = ShotCamera.at(plan, shot, picture.outputFrame, aspect.first.toDouble(), aspect.second.toDouble())
        val spanX = aspect.first / camera.zoom
        val spanY = aspect.second / camera.zoom
        fun centre(at: Float, span: Float) = at.coerceIn(min(0.5f, span / 2f), maxOf(0.5f, 1f - span / 2f))
        val crop = floatArrayOf(
            centre(shot.viewport.cx.toFloat() + camera.panX, spanX),
            centre(shot.viewport.cy.toFloat() + camera.panY, spanY), spanX, spanY
        )
        val prepare = prepared && plan.look == MontageLook.RESTAURATION_T3
        val first = if (prepare) gl.target("still-raw", width, height) else target
        gl.draw(MontageLookShaders.STILL, texture, first) { setFloatsUniform("uCrop", crop) }
        if (prepare) gl.draw(MontageLookShaders.PREPARE_T3, first.texture, target) {
            setFloatsUniform("uPixel", preparePixel(plan, width, height))
        }
        stillKey = key
        return target.texture
    }

    private fun grade(input: Int, sceneId: String, frame: Int, name: String): Int = when (plan.look) {
        MontageLook.RESTAURATION_T1 -> {
            val toned = gl.target("toned", width, height)
            val gain = stills.grades[sceneId] ?: error("Mesure de lumière absente: $sceneId")
            gl.draw(MontageLookShaders.GRADE_T1, input, toned) {
                setFloatsUniform("uGain", floatArrayOf(gain.red, gain.green, gain.blue, 1f))
            }
            val soft = gl.target("soft", width, height)
            gl.blur(toned, soft, 1.1)
            val grain = grain(frame)
            gl.target(name, width, height).also { target ->
                gl.draw(MontageLookShaders.FINISH_T1, toned.texture, target) {
                    setSamplerTexIdUniform("uSoft", soft.texture, 1)
                    setSamplerTexIdUniform("uGrain", grain, 2)
                    setFloatsUniform("uSize", size)
                }
            }.texture
        }
        MontageLook.RESTAURATION_T2 -> gl.target(name, width, height).also {
            gl.draw(MontageLookShaders.GRADE_T2, input, it) {}
        }.texture
        else -> input
    }

    /** Same law and seed rule as the original; the drawn values come from Java's generator, not numpy's. */
    private fun grain(frame: Int): Int {
        if (grainFrame != frame) {
            val scene = plan.scenes.indexOfFirst { frame in it.startFrame until it.endFrameExcluded }.coerceAtLeast(0)
            val random = Random(scene * 100_000L + frame - plan.scenes[scene].startFrame)
            for (i in grainPixels.indices) {
                val v = ((random.nextGaussian() / 8.0 + 0.5) * 255.0).roundToInt().coerceIn(0, 255)
                grainPixels[i] = Color.rgb(v, v, v)
            }
            grainBitmap.setPixels(grainPixels, 0, grainBitmap.width, 0, 0, grainBitmap.width, grainBitmap.height)
            grainFrame = frame
            return gl.upload("grain", grainBitmap)
        }
        return gl.uploaded("grain")
    }

    private fun namedTransition(texture: Int, frame: Int): Int {
        val transition = plan.transitions.firstOrNull {
            frame in it.startFrame until it.startFrame + it.durationFrames && NamedTransitionShape.fromFamily(it.sourceFamily) != null
        } ?: return texture
        val shape = NamedTransitionShape.fromFamily(transition.sourceFamily) ?: return texture
        val cut = MontageFrames.cutOf(plan, transition)
        val hold = gl.target("departure-hold", width, height)
        var outgoing = texture
        var arriving = texture
        if (cut != null) {
            if (frame < cut) {
                // The departing scene plays until the cut, then stays on this last picture.
                gl.draw(MontageLookShaders.COPY, texture, hold) {}
                holding = true
                val picture = incoming.getValue(frame)
                arriving = grade(still(picture, prepared = false), picture.sceneId, picture.outputFrame, "graded-next")
            } else if (holding) outgoing = hold.texture
        }
        val u = MontageFrames.progress(transition, frame)
        var soft = outgoing
        if (shape == NamedTransitionShape.CENTER_WINDOW_EXPAND) {
            val target = gl.target("soft", width, height)
            gl.blur(outgoing, target, 4.0)
            soft = target.texture
        }
        return gl.target("shaped", width, height).also { target ->
            gl.draw(MontageLookShaders.SHAPES_T2, outgoing, target) {
                setSamplerTexIdUniform("uNext", arriving, 1)
                setSamplerTexIdUniform("uSoft", soft, 2)
                setFloatsUniform("uSize", size)
                setFloatsUniform("uMove", floatArrayOf(u.toFloat(), (u * u * (3.0 - 2.0 * u)).toFloat()))
                setIntUniform("uShape", shape.ordinal + 1)
            }
        }.texture
    }

    private fun stillEnding(texture: Int, frame: Int): Int {
        val start = plan.stableTailStartFrame ?: return texture
        if (frame < start - 3) return texture
        val hold = gl.target("ending", width, height)
        if (frame < start) gl.draw(MontageLookShaders.COPY, texture, hold) {}
        return hold.texture
    }

    private fun accent(input: Int, spec: CutImpactSpec, frame: Int): Int {
        val intensity = spec.intensityAt(frame)
        val phase = spec.phaseSignAt(frame) * spec.direction
        val lens = gl.target("accent", width, height)
        gl.draw(MontageLookShaders.ACCENT_TRAVEL, input, lens) {
            setFloatsUniform("uSize", size)
            setFloatsUniform("uTravel", floatArrayOf(
                (phase * spec.translationPx * intensity).toFloat(),
                (phase * halfEven(spec.directionalBlurPx * intensity)).toFloat()
            ))
        }
        val softness = spec.softnessPx * intensity
        val soft = gl.target("soft", width, height)
        if (softness > 0.05) gl.blur(lens, soft, softness.coerceAtLeast(0.1))
        val split = gl.target("split", width, height)
        gl.draw(MontageLookShaders.ACCENT_SPLIT, lens.texture, split) {
            setSamplerTexIdUniform("uSoft", if (softness > 0.05) soft.texture else lens.texture, 1)
            setFloatsUniform("uSplit", floatArrayOf(
                if (softness > 0.05) min(0.62, 0.42 + 0.20 * intensity).toFloat() else 0f,
                (spec.direction * halfEven(spec.chromaticShiftPx * intensity)).toFloat(), width.toFloat(), 0f
            ))
        }
        val bloom = spec.bloomAlpha * intensity
        if (bloom > 0.0) {
            gl.draw(MontageLookShaders.HIGHLIGHTS, split.texture, lens) {}
            gl.blur(lens, soft, 6.0)
        }
        val extent = if (spec.sweepOrientation in setOf("horizontal", "vertical")) 1.0 else 1.62
        val along = spec.windowProgressAt(frame).let {
            if (spec.sweepOrientation == "horizontal" && spec.direction < 0) 1.0 - it else it
        }
        val flash = if (spec.flashColorHex.isBlank()) Color.rgb(255, 174, 58) else Color.parseColor(spec.flashColorHex)
        val lit = gl.target("lit", width, height)
        gl.draw(MontageLookShaders.ACCENT_LIGHT, split.texture, lit) {
            setSamplerTexIdUniform("uSoft", soft.texture, 1)
            setFloatsUniform("uSize", size)
            setFloatsUniform("uLight", floatArrayOf(
                bloom.toFloat(), (spec.flashAlpha * intensity).toFloat(),
                (spec.sweepAlpha * (0.45 + 0.55 * intensity)).toFloat(), (-0.18 + (extent + 0.36) * along).toFloat()
            ))
            setFloatsUniform("uAxis", when (spec.sweepOrientation) {
                "horizontal" -> floatArrayOf(1f, 0f, 0f, 0f)
                "vertical" -> floatArrayOf(0f, 1f, 0f, 0f)
                "diagonal_reverse" -> floatArrayOf(-1f, 0.62f, 1f, 0f)
                else -> floatArrayOf(1f, 0.62f, 0f, 0f)
            })
            setFloatsUniform("uFlash", floatArrayOf(Color.red(flash) / 255f, Color.green(flash) / 255f, Color.blue(flash) / 255f, 1f))
        }
        return lit.texture
    }

    private fun backgroundFade(texture: Int, transition: TransitionSpec, frame: Int): Int {
        val parameters = JSONObject(transition.sourceParametersJson)
        val local = frame - transition.startFrame
        val easing = parameters.getString("easing")
        fun value(key: String) = SourceCurve.valueAt(parameters.getJSONArray(key), local, easing)
        val subject = gl.target("subject", width / 4, height / 4)
        if (!subjectReady) {
            val raw = gl.target("subject-raw", width / 4, height / 4)
            gl.draw(MontageLookShaders.SUBJECT, null, raw) {}
            gl.blur(raw, subject, 18.0 / 4.0)
            subjectReady = true
        }
        val blur = value("background_blur_px")
        val soft = gl.target("soft", width, height)
        if (blur > 0.05) gl.blur(texture, soft, blur)
        val p = (local.toDouble() / (transition.durationFrames - 1).coerceAtLeast(1)).coerceIn(0.0, 1.0)
        val q = p * p * (3.0 - 2.0 * p)
        return gl.target("faded", width, height).also { target ->
            gl.draw(MontageLookShaders.BACKGROUND_FADE, texture, target) {
                setSamplerTexIdUniform("uSoft", if (blur > 0.05) soft.texture else texture, 1)
                setSamplerTexIdUniform("uNext", subject.texture, 2)
                setFloatsUniform("uFade", floatArrayOf(
                    value("background_luma_multiplier").toFloat(), value("background_saturation_multiplier").toFloat(),
                    q.toFloat(), (parameters.getDouble("minimum_final_background_rgb") / 255.0 * q).toFloat()
                ))
            }
        }.texture
    }

    private fun underText(texture: Int, frame: Int, into: GlTarget?) {
        val closing = if (plan.look == MontageLook.RESTAURATION_T1) (frame - (plan.totalFrames - 8) + 1).coerceIn(0, 8) / 8.0 else 0.0
        val scrims = ActiveScrims.at(plan.textOverlay, frame)
        check(scrims.size <= 3) { "Trop de voiles simultanés à l'image $frame" }
        gl.draw(MontageLookShaders.UNDER_TEXT, texture, into) {
            setFloatsUniform("uSize", size)
            setFloatsUniform("uTone", floatArrayOf(
                (1.0 - 0.34 * closing).toFloat(), if (plan.look == MontageLook.RESTAURATION_T3) 1f else 0f,
                if (plan.look == MontageLook.RESTAURATION_T5) 1f else 0f, 0f
            ))
            for (i in 0 until 3) {
                val s = scrims.getOrNull(i)
                setFloatsUniform("uScrimA$i", when {
                    s == null -> floatArrayOf(0f, 0f, 0f, 1f)
                    s.strength > 0.0 -> floatArrayOf(2f, s.centerY.toFloat(), s.strength.toFloat(), s.sigmaY.toFloat())
                    else -> floatArrayOf(1f, s.top.toFloat(), s.bottom.toFloat(), s.topReach.toFloat())
                })
                setFloatsUniform("uScrimB$i", floatArrayOf(
                    (if (s == null || s.strength > 0.0) s?.sigmaX ?: 1.0 else s.bottomStart).toFloat(), 0f, 0f, 0f
                ))
            }
        }
    }
}

/** The original engines round ties to the even pixel. */
private fun halfEven(value: Double): Int = round(value).toInt()

/** Off-screen picture owned by one shader program. */
internal class GlTarget(val texture: Int, val buffer: Int, val width: Int, val height: Int)

/** Full-frame passes with their programs, off-screen pictures and uploaded bitmaps. GL thread only. */
@OptIn(UnstableApi::class)
internal class GlPasses {
    private val programs = HashMap<String, GlProgram>()
    private val targets = HashMap<String, GlTarget>()
    private val uploads = HashMap<String, Int>()

    fun target(name: String, width: Int, height: Int): GlTarget = targets.getOrPut(name) {
        val texture = GlUtil.createTexture(width, height, /* useHighPrecisionColorComponents= */ false)
        val previous = currentBuffer()
        val buffer = GlUtil.createFboForTexture(texture)
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, previous)
        GlTarget(texture, buffer, width, height)
    }

    fun upload(name: String, bitmap: Bitmap): Int {
        val texture = uploads.getOrPut(name) { GlUtil.generateTexture() }
        GlUtil.setTexture(texture, bitmap)
        return texture
    }

    fun uploaded(name: String): Int = uploads.getValue(name)

    /** Draws [input] through [fragment] into [into], or into the buffer already bound when null. */
    fun draw(fragment: String, input: Int?, into: GlTarget?, uniforms: GlProgram.() -> Unit) {
        val previous = IntArray(4)
        val buffer = currentBuffer()
        GLES20.glGetIntegerv(GLES20.GL_VIEWPORT, previous, 0)
        val program = programs.getOrPut(fragment) {
            GlProgram(MontageLookShaders.VERTEX, fragment).apply {
                setBufferAttribute("aFramePosition", GlUtil.getNormalizedCoordinateBounds(), GlUtil.HOMOGENEOUS_COORDINATE_VECTOR_SIZE)
            }
        }
        if (into != null) {
            GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, into.buffer)
            GLES20.glViewport(0, 0, into.width, into.height)
        }
        program.use()
        if (input != null) program.setSamplerTexIdUniform("uTex", input, 0)
        program.uniforms()
        program.bindAttributesAndUniforms()
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
        GlUtil.checkGlError()
        if (into != null) {
            GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, buffer)
            GLES20.glViewport(previous[0], previous[1], previous[2], previous[3])
        }
    }

    fun blur(input: GlTarget, into: GlTarget?, sigma: Double) = blur(input.texture, into, sigma, input.width, input.height)

    fun blur(input: Int, into: GlTarget, sigma: Double) = blur(input, into, sigma, into.width, into.height)

    /** Two passes; the reach is three sigmas, as the original image library does. */
    private fun blur(input: Int, into: GlTarget?, sigma: Double, width: Int, height: Int) {
        val shader = MontageLookShaders.blur(TAPS.first { it >= min(sigma * 3.0, TAPS.last().toDouble()) })
        val half = target("half-${width}x$height", width, height)
        draw(shader, input, half) {
            setFloatsUniform("uStep", floatArrayOf(1f / width, 0f))
            setFloatUniform("uSigma", sigma.toFloat())
        }
        draw(shader, half.texture, into) {
            setFloatsUniform("uStep", floatArrayOf(0f, 1f / height))
            setFloatUniform("uSigma", sigma.toFloat())
        }
    }

    private fun currentBuffer(): Int = IntArray(1).also { GLES20.glGetIntegerv(GLES20.GL_FRAMEBUFFER_BINDING, it, 0) }[0]

    fun release() {
        programs.values.forEach { it.delete() }
        targets.values.forEach {
            GlUtil.deleteFbo(it.buffer)
            GlUtil.deleteTexture(it.texture)
        }
        uploads.values.forEach { GlUtil.deleteTexture(it) }
        programs.clear()
        targets.clear()
        uploads.clear()
    }

    private companion object {
        val TAPS = listOf(4, 8, 14, 21)
    }
}
