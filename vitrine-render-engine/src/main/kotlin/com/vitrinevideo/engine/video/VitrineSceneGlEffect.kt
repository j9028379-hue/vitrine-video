package com.vitrinevideo.engine.video

import android.content.Context
import android.graphics.Color
import android.opengl.GLES20
import androidx.annotation.OptIn
import androidx.media3.common.C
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
import com.vitrinevideo.engine.interpreter.CutSegmentSpec
import com.vitrinevideo.engine.interpreter.EffectCurveEvaluator
import com.vitrinevideo.engine.interpreter.EffectKind
import com.vitrinevideo.engine.interpreter.EffectStage
import com.vitrinevideo.engine.interpreter.RenderPlan
import com.vitrinevideo.engine.interpreter.SourceCurve
import com.vitrinevideo.engine.interpreter.TransitionSpec
import com.vitrinevideo.engine.interpreter.TransitionType
import com.vitrinevideo.engine.interpreter.VisualEffectSpec
import com.vitrinevideo.engine.graphics.MontageStills
import com.vitrinevideo.engine.timeline.TimelineEngine
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min

/**
 * Single-pass GPU effect handling:
 * 1) Aspect-preserving normalized crop/zoom + continuous motion curve (MV01..MV10 / coupes)
 * 2) 2x2 grid rendering from a SINGLE video source with divider + frame-exact cell permutations
 * 3) Hold-last-frame geometric transitions (quatre_volets, case_vers_plein_cadre, balayage_diagonal, wipe, crossfade)
 *    using ONE cached GlTextureInfo (~3.5 MB VRAM) managed through Media3's GlObjectsProvider,
 *    requiring only ONE active hardware decoder.
 *
 * All GLSL uniforms strictly use scalar / vec2 / vec4 (no float[N] arrays) for 100% compatibility
 * with Media3 GlProgram$Uniform on Adreno, Mali and PowerVR OpenGL ES drivers.
 */
@OptIn(UnstableApi::class)
class VitrineSceneGlEffect(
    private val plan: RenderPlan,
    private val stills: MontageStills
) : GlEffect {

    override fun toGlShaderProgram(context: Context, useHdr: Boolean): GlShaderProgram {
        return VitrineSceneShaderProgram(plan, stills, useHdr)
    }

    override fun isNoOp(inputWidth: Int, inputHeight: Int): Boolean = false
}

@OptIn(UnstableApi::class)
private class VitrineSceneShaderProgram(
    private val plan: RenderPlan,
    stills: MontageStills,
    useHdr: Boolean
) : BaseGlShaderProgram(useHdr, /* texturePoolCapacity= */ 2) {

    private val timeline = TimelineEngine(plan)
    private val passes = GlPasses()
    private val painter = MontagePainter(plan, stills, passes)
    private val incoming = MontageFrames.incomingByFrame(plan)
    private var mainProgram: GlProgram? = null
    private var copyProgram: GlProgram? = null
    private var outWidth = plan.width
    private var outHeight = plan.height
    private var inWidth = plan.width
    private var inHeight = plan.height
    private var activeGlObjectsProvider: GlObjectsProvider? = null
    private var holdTextureInfo: GlTextureInfo? = null
    private var hasHoldFrame = false
    private var lastSceneId: String? = null

    private fun isPreTransitionCaptureFrame(frame: Int): Boolean =
        plan.transitions.any { tr ->
            // A radial iris straddles its source cut; hold the last outgoing frame
            // immediately before the centre cut, not before the iris animation begins.
            val captureBoundary = if (tr.type == TransitionType.RADIAL_IRIS || tr.type == TransitionType.SPLIT_SLIDE)
                tr.startFrame + tr.durationFrames / 2 else tr.startFrame
            captureBoundary > 0 && frame in max(0, captureBoundary - 3) until captureBoundary
        }

    override fun queueInputFrame(
        glObjectsProvider: GlObjectsProvider,
        inputTexture: GlTextureInfo,
        presentationTimeUs: Long
    ) {
        activeGlObjectsProvider = glObjectsProvider
        if (inputTexture.width > 0 && inputTexture.height > 0) {
            inWidth = inputTexture.width
            inHeight = inputTexture.height
        }
        super.queueInputFrame(glObjectsProvider, inputTexture, presentationTimeUs)
    }

    override fun configure(inputWidth: Int, inputHeight: Int): Size {
        if (inputWidth > 0 && inputHeight > 0) {
            inWidth = inputWidth
            inHeight = inputHeight
        }
        outWidth = plan.width
        outHeight = plan.height
        ensurePrograms()
        ensureHoldTexture()
        return Size(outWidth, outHeight)
    }

    private fun ensurePrograms() {
        if (mainProgram == null) {
            mainProgram = GlProgram(VERTEX_SHADER, FRAGMENT_SHADER).apply {
                setBufferAttribute(
                    "aFramePosition",
                    GlUtil.getNormalizedCoordinateBounds(),
                    GlUtil.HOMOGENEOUS_COORDINATE_VECTOR_SIZE
                )
            }
        }
        if (copyProgram == null) {
            copyProgram = GlProgram(VERTEX_SHADER, COPY_FRAGMENT_SHADER).apply {
                setBufferAttribute(
                    "aFramePosition",
                    GlUtil.getNormalizedCoordinateBounds(),
                    GlUtil.HOMOGENEOUS_COORDINATE_VECTOR_SIZE
                )
            }
        }
    }

    private fun ensureHoldTexture() {
        if (holdTextureInfo == null) {
            val texId = GlUtil.createTexture(outWidth, outHeight, /* useHighPrecisionColorComponents= */ false)
            val provider = activeGlObjectsProvider
            holdTextureInfo = provider?.createBuffersForTexture(texId, outWidth, outHeight)
                ?: GlTextureInfo(
                    texId,
                    GlUtil.createFboForTexture(texId),
                    C.INDEX_UNSET,
                    outWidth,
                    outHeight
                )
        }
    }

    override fun drawFrame(inputTexId: Int, presentationTimeUs: Long) {
        val frame = timeline.usToFrame(presentationTimeUs)
        val state = timeline.stateAtFrame(frame)
        val main = mainProgram ?: throw VideoFrameProcessingException("Shader non initialisé")
        // T01-T06, the T5 whip and the cut accents work on the graded picture, after this shader.
        val tr = state.activeTransition?.takeUnless(MontageFrames::isMontageTransition)
        val crossScene = tr != null && MontageFrames.isCrossScene(plan, tr)
        val next = if (crossScene) incoming[frame]?.let { painter.still(it, prepared = true) } else null
        val holdTexId = holdTextureInfo?.texId ?: C.INDEX_UNSET

        main.use()
        main.setSamplerTexIdUniform("uTexSampler", inputTexId, 0)
        main.setSamplerTexIdUniform(
            "uHoldSampler",
            if (hasHoldFrame && holdTexId != C.INDEX_UNSET) holdTexId else inputTexId,
            1
        )

        main.setSamplerTexIdUniform("uNextSampler", next ?: inputTexId, 2)
        main.setIntUniform("uCrossScene", if (next != null) 1 else 0)

        val (aspectScaleX, aspectScaleY) = ShotCamera.aspect(inWidth, inHeight, outWidth, outHeight)
        main.setFloatsUniform("uAspectScale", floatArrayOf(aspectScaleX, aspectScaleY))

        val shot = state.shot
        val sourceMode = sourceFamilyMode(tr)
        val transform = evaluateShotTransform(shot, frame, tr)
        val zoom = transform.zoom
        val panNormX = transform.panX
        val panNormY = transform.panY
        main.setFloatUniform("uMainAngleDeg", transform.angleDeg)
        main.setFloatUniform("uFrameRatio", outHeight.toFloat() / outWidth)

        val grid = shot.gridLayout
        if (grid != null && grid.viewports.size >= grid.rows * grid.columns) {
            val (cellSpanX, cellSpanY) = GridCellGeometry.samplingSpan(grid.rows, grid.columns)
            main.setFloatsUniform("uCellSpan", floatArrayOf(cellSpanX, cellSpanY))
            main.setIntUniform("uIsGrid", 1)
            main.setIntUniform("uGridRows", grid.rows)
            main.setIntUniform("uGridColumns", grid.columns)
            main.setFloatUniform("uHalfDivX", if (grid.columns > 1) (grid.dividerPx.toFloat() * 0.5f) / outWidth.toFloat() else 0f)
            main.setFloatUniform("uHalfDivY", if (grid.rows > 1) (grid.dividerPx.toFloat() * 0.5f) / outHeight.toFloat() else 0f)
            val order = state.gridOrder ?: (0 until (grid.rows * grid.columns)).toList()
            for (cell in 0 until 4) {
                val orderIndex = order.getOrElse(cell) { cell % grid.viewports.size }.coerceIn(0, grid.viewports.lastIndex)
                val vp = grid.viewports[orderIndex]
                main.setFloatsUniform(
                    "uGridCell$cell",
                    floatArrayOf(vp.cx.toFloat(), vp.cy.toFloat(), vp.zoom.toFloat(), 0f)
                )
            }
            main.setFloatsUniform("uMainCrop", floatArrayOf(0.5f, 0.5f, 1f, 0f))
            main.setFloatUniform("uMainPanY", 0f)
        } else {
            main.setFloatsUniform("uCellSpan", floatArrayOf(1f, 1f))
            main.setIntUniform("uIsGrid", 0)
            main.setFloatUniform("uHalfDivX", 0f)
            main.setFloatUniform("uHalfDivY", 0f)
            val zeroCell = floatArrayOf(0.5f, 0.5f, 1f, 0f)
            for (cell in 0 until 4) {
                main.setFloatsUniform("uGridCell$cell", zeroCell)
            }
            main.setFloatsUniform(
                "uMainCrop",
                floatArrayOf(shot.viewport.cx.toFloat(), shot.viewport.cy.toFloat(), zoom, panNormX)
            )
            main.setFloatUniform("uMainPanY", panNormY)
        }

        val mask = if (tr != null && sourceMode == 0) TransitionGeometry.evaluate(tr, frame) else null
        main.setIntUniform("uHasHoldFrame", if (hasHoldFrame) 1 else 0)
        val grading = plan.colorGrading
        main.setIntUniform("uApplyTint", if (grading.shouldRenderAddedTint) 1 else 0)
        main.setFloatsUniform("uTintColor", floatArrayOf(0f, 0f, 0f, grading.tintOpacity.toFloat().coerceIn(0f, 1f)))
        main.setIntUniform("uApplyBorder", if (grading.shouldRenderDecorativeBorder) 1 else 0)
        main.setFloatsUniform(
            "uBorderNorm",
            floatArrayOf(
                grading.borderWidthPx.toFloat() / max(1, outWidth).toFloat(),
                grading.borderWidthPx.toFloat() / max(1, outHeight).toFloat()
            )
        )
        val activeEffects = plan.visualEffects.filter {
            it.stage == EffectStage.COMPOSITE && frame in it.startFrame until it.endFrameExcluded &&
                !MontageFrames.isAccentCopy(plan, it)
        }
        main.setFloatUniform("uHoldZoom", activeEffects.firstOrNull { it.kind == EffectKind.FREEZE_CROSSFADE }
            ?.let { EffectCurveEvaluator.rampAt(it.zoomCopy, frame, it.startFrame, it.endFrameExcluded) }
            ?.toFloat() ?: 1f)

        val veil = activeEffects.firstOrNull { it.kind == EffectKind.VEIL }
        val veilOpacity = veil?.let {
            EffectCurveEvaluator.valueAt(it.opacityKeyframes, frame) *
                EffectCurveEvaluator.visibilityAt(frame, it.startFrame, it.endFrameExcluded, 1)
        } ?: 0.0
        main.setFloatsUniform("uVeilColor", veil?.colorHex?.let {
            floatArrayOf(rgbComponent(it, 0), rgbComponent(it, 1), rgbComponent(it, 2), veilOpacity.toFloat())
        } ?: floatArrayOf(0f, 0f, 0f, 0f))

        val glow = activeEffects.firstOrNull { it.kind == EffectKind.GLOW }
        val glowOpacity = glow?.let { EffectCurveEvaluator.valueAt(it.opacityKeyframes, frame) } ?: 0.0
        val glowCenter = glow?.let {
            EffectCurveEvaluator.pairAt(it.centerStart, it.centerEnd, frame, it.startFrame, it.endFrameExcluded)
        }
        main.setFloatsUniform("uGlowColor", glow?.colorHex?.let {
            floatArrayOf(rgbComponent(it, 0), rgbComponent(it, 1), rgbComponent(it, 2), glowOpacity.toFloat())
        } ?: floatArrayOf(0f, 0f, 0f, 0f))
        val glowRadius = glow?.radiusXY
        main.setFloatsUniform("uGlowGeometry", if (glowCenter != null && glowRadius != null) {
            floatArrayOf(
                glowCenter.first.toFloat(), glowCenter.second.toFloat(),
                glowRadius.first.toFloat(), glowRadius.second.toFloat()
            )
        } else floatArrayOf(0.5f, 0.5f, 1f, 1f))

        val blur = activeEffects.firstOrNull { it.kind == EffectKind.BLURRED_OVERLAY }
        val blurOpacity = blur?.let { EffectCurveEvaluator.valueAt(it.opacityKeyframes, frame) } ?: 0.0
        val blurZoom = blur?.let {
            EffectCurveEvaluator.rampAt(it.zoomCopy, frame, it.startFrame, it.endFrameExcluded)
        } ?: 1.0
        main.setFloatsUniform("uBlurOverlay", if (blur != null) {
            floatArrayOf(
                blurZoom.toFloat(),
                (blur.sigmaMaxPx / max(1, outWidth)).toFloat(),
                (blur.sigmaMaxPx / max(1, outHeight)).toFloat(),
                blurOpacity.toFloat()
            )
        } else floatArrayOf(1f, 0f, 0f, 0f))

        val scrim = activeEffects.firstOrNull { it.kind == EffectKind.SCRIM }
        val scrimVisibility = scrim?.let {
            EffectCurveEvaluator.visibilityAt(frame, it.startFrame, it.endFrameExcluded, it.visibilityRampFrames)
        } ?: 0.0
        main.setFloatsUniform("uScrim", if (scrim != null) {
            floatArrayOf(
                scrim.centerY.toFloat(), scrim.spreadY.toFloat(),
                scrim.strength.toFloat(), scrimVisibility.toFloat()
            )
        } else floatArrayOf(0.5f, 0.15f, 0f, 0f))
        setSourceFamilyUniforms(main, tr, frame, sourceMode)
        val zeroRect = floatArrayOf(0f, 0f, 0f, 0f)
        val geometry = tr?.geometryParameters.orEmpty()
        main.setFloatsUniform("uTransGeometry", if (geometry.size >= 3) {
            floatArrayOf(geometry[0].toFloat(), geometry[1].toFloat(), geometry[2].toFloat(), 0f)
        } else floatArrayOf(0.5f, 0.5f, 0.5625f, 0f))
        fun colorUniform(hex: String): FloatArray = floatArrayOf(
            rgbComponent(hex, 0), rgbComponent(hex, 1), rgbComponent(hex, 2), 1f
        )
        main.setFloatsUniform("uTransColor0", tr?.primaryColorHex?.takeIf { it.isNotBlank() }?.let(::colorUniform) ?: floatArrayOf(0f, 0f, 0f, 1f))
        main.setFloatsUniform("uTransColor1", tr?.secondaryColorHex?.takeIf { it.isNotBlank() }?.let(::colorUniform) ?: floatArrayOf(0f, 0f, 0f, 1f))
        main.setFloatsUniform("uTransColor2", tr?.accentColorHex?.takeIf { it.isNotBlank() }?.let(::colorUniform) ?: floatArrayOf(0f, 0f, 0f, 1f))
        if (mask == null) {
            main.setIntUniform("uTransMode", 0)
            main.setFloatUniform("uTransParam", 0f)
            main.setFloatsUniform("uTransDiag", floatArrayOf(0f, 0f))
            for (i in 0 until 4) {
                main.setFloatsUniform("uTransRect$i", zeroRect)
            }
        } else {
            when {
                mask.type == TransitionType.RADIAL_IRIS -> {
                    main.setIntUniform("uTransMode", 13)
                    main.setFloatUniform("uTransParam", mask.progressQ)
                    main.setFloatsUniform("uTransDiag", floatArrayOf(0f, 0f))
                    for (i in 0 until 4) main.setFloatsUniform("uTransRect$i", zeroRect)
                }
                mask.type == TransitionType.DIAGONAL_PUSH -> {
                    main.setIntUniform("uTransMode", 14)
                    main.setFloatUniform("uTransParam", mask.progressQ)
                    main.setFloatsUniform("uTransDiag", floatArrayOf(0f, 0f))
                    for (i in 0 until 4) main.setFloatsUniform("uTransRect$i", zeroRect)
                }
                mask.type == TransitionType.SPLIT_SLIDE -> {
                    main.setIntUniform("uTransMode", 15)
                    main.setFloatUniform("uTransParam", mask.progressQ)
                    main.setFloatsUniform("uTransDiag", floatArrayOf(0f, 0f))
                    for (i in 0 until 4) main.setFloatsUniform("uTransRect$i", zeroRect)
                }
                mask.type == TransitionType.CROSSFADE -> {
                    main.setIntUniform("uTransMode", 2)
                    main.setFloatUniform("uTransParam", mask.alphaIncoming)
                    main.setFloatsUniform("uTransDiag", floatArrayOf(0f, 0f))
                    for (i in 0 until 4) main.setFloatsUniform("uTransRect$i", zeroRect)
                }
                mask.type == TransitionType.BALAYAGE_DIAGONAL -> {
                    main.setIntUniform("uTransMode", 3)
                    main.setFloatUniform("uTransParam", 0f)
                    main.setFloatsUniform("uTransDiag", floatArrayOf(mask.diagonalTopX, mask.diagonalBottomX))
                    for (i in 0 until 4) main.setFloatsUniform("uTransRect$i", zeroRect)
                }
                mask.type in setOf(
                    TransitionType.LAMELLES_OUVERTURE,
                    TransitionType.ECLAT_COLORE,
                    TransitionType.PAPIER_OBLIQUE,
                    TransitionType.POUSSEE_VOILE,
                    TransitionType.FENTE_HORIZONTALE,
                    TransitionType.TRANCHE_PIP,
                    TransitionType.BANDE_OBLIQUE_RECUL,
                    TransitionType.LAMELLES_FERMETURE
                ) -> {
                    val mode = when (mask.type) {
                        TransitionType.LAMELLES_OUVERTURE -> 4
                        TransitionType.ECLAT_COLORE -> 5
                        TransitionType.PAPIER_OBLIQUE -> 6
                        TransitionType.POUSSEE_VOILE -> 7
                        TransitionType.FENTE_HORIZONTALE -> 8
                        TransitionType.TRANCHE_PIP -> 9
                        TransitionType.BANDE_OBLIQUE_RECUL -> 10
                        else -> 11
                    }
                    main.setIntUniform("uTransMode", mode)
                    main.setFloatUniform("uTransParam", mask.progressQ)
                    main.setFloatsUniform("uTransDiag", floatArrayOf(0f, 0f))
                    for (i in 0 until 4) main.setFloatsUniform("uTransRect$i", zeroRect)
                }
                else -> {
                    main.setIntUniform("uTransMode", 1)
                    main.setFloatUniform("uTransParam", mask.rects.size.toFloat())
                    main.setFloatsUniform("uTransDiag", floatArrayOf(0f, 0f))
                    for (i in 0 until 4) {
                        val rArr = if (i < mask.rects.size) {
                            val r = mask.rects[i]
                            floatArrayOf(r.x, r.y, r.w, r.h)
                        } else {
                            zeroRect
                        }
                        main.setFloatsUniform("uTransRect$i", rArr)
                    }
                }
            }
        }

        main.bindAttributesAndUniforms()
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
        GlUtil.checkGlError()

        if (isPreTransitionCaptureFrame(frame) || (lastSceneId != null && lastSceneId != state.scene.id && tr == null)) {
            captureHoldFrame(inputTexId, shot, evaluateShotTransform(shot, frame, null), state.gridOrder, aspectScaleX, aspectScaleY)
        }
        lastSceneId = state.scene.id
    }

    private fun captureHoldFrame(
        inputTexId: Int,
        shot: CutSegmentSpec,
        transform: ShotTransform,
        gridOrder: List<Int>?,
        aspectScaleX: Float,
        aspectScaleY: Float
    ) {
        val copy = copyProgram ?: return
        val hold = holdTextureInfo ?: return
        if (hold.fboId == C.INDEX_UNSET) return

        val prevFbo = IntArray(1)
        GLES20.glGetIntegerv(GLES20.GL_FRAMEBUFFER_BINDING, prevFbo, 0)

        GlUtil.focusFramebufferUsingCurrentContext(hold.fboId, outWidth, outHeight)
        copy.use()
        copy.setSamplerTexIdUniform("uTexSampler", inputTexId, 0)
        copy.setFloatsUniform("uAspectScale", floatArrayOf(aspectScaleX, aspectScaleY))
        // Exactly the picture on screen: same zoom, travel and angle, so the freeze never jumps.
        copy.setFloatUniform("uMainAngleDeg", transform.angleDeg)
        copy.setFloatUniform("uFrameRatio", outHeight.toFloat() / outWidth)

        val grid = shot.gridLayout
        if (grid != null && grid.viewports.size >= grid.rows * grid.columns) {
            val (cellSpanX, cellSpanY) = GridCellGeometry.samplingSpan(grid.rows, grid.columns)
            copy.setFloatsUniform("uCellSpan", floatArrayOf(cellSpanX, cellSpanY))
            copy.setIntUniform("uIsGrid", 1)
            copy.setIntUniform("uGridRows", grid.rows)
            copy.setIntUniform("uGridColumns", grid.columns)
            copy.setFloatUniform("uHalfDivX", if (grid.columns > 1) (grid.dividerPx * 0.5f) / outWidth else 0f)
            copy.setFloatUniform("uHalfDivY", if (grid.rows > 1) (grid.dividerPx * 0.5f) / outHeight else 0f)
            val order = gridOrder ?: (0 until (grid.rows * grid.columns)).toList()
            for (c in 0 until 4) {
                val orderIndex = order.getOrElse(c) { c % grid.viewports.size }.coerceIn(0, grid.viewports.lastIndex)
                val vp = grid.viewports[orderIndex]
                copy.setFloatsUniform("uGridCell$c", floatArrayOf(vp.cx.toFloat(), vp.cy.toFloat(), vp.zoom.toFloat(), 0f))
            }
            copy.setFloatsUniform("uMainCrop", floatArrayOf(0.5f, 0.5f, 1f, 0f))
            copy.setFloatUniform("uMainPanY", 0f)
        } else {
            copy.setFloatsUniform("uCellSpan", floatArrayOf(1f, 1f))
            copy.setIntUniform("uIsGrid", 0)
            copy.setFloatUniform("uHalfDivX", 0f)
            copy.setFloatUniform("uHalfDivY", 0f)
            val zeroCell = floatArrayOf(0.5f, 0.5f, 1f, 0f)
            for (c in 0 until 4) copy.setFloatsUniform("uGridCell$c", zeroCell)
            copy.setFloatsUniform(
                "uMainCrop",
                floatArrayOf(shot.viewport.cx.toFloat(), shot.viewport.cy.toFloat(), transform.zoom, transform.panX)
            )
            copy.setFloatUniform("uMainPanY", transform.panY)
        }
        copy.bindAttributesAndUniforms()
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
        GlUtil.checkGlError()

        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, prevFbo[0])
        GLES20.glViewport(0, 0, outWidth, outHeight)
        hasHoldFrame = true
    }

    private fun rgbComponent(hex: String, index: Int): Float =
        runCatching { Color.parseColor(hex) }.getOrNull()?.let { color ->
            when (index) {
                0 -> Color.red(color) / 255f
                1 -> Color.green(color) / 255f
                else -> Color.blue(color) / 255f
            }
        } ?: 0f

    private fun sourceFamilyMode(transition: com.vitrinevideo.engine.interpreter.TransitionSpec?): Int {
        val family = transition?.sourceFamily ?: return 0
        return when (family) {
            "R2_GEOMETRIC_ARROW_MASK" -> 2
            "R2_RADIAL_ZOOM" -> 3
            "R2_HARD_ACTION_MATCH_CUT" -> 5
            "R4_ORANGE_FLASH" -> 4
            "R2_DIAGONAL_ROTATING_WIPE" -> 16
            "R4_KALEIDOSCOPE_MOSAIC" -> 10
            "R4_ROTATING_MASK" -> 12
            "R4_RADIAL_BLUR" -> 13
            "R4_WHIP_ZOOM" -> 14
            "R2_FLASH_TRANSITION" -> 7
            "R4_SOFT_OVERLAY_BLEND" -> 8
            "R4_MULTI_PANEL_MATCH_CUT" -> 15
            "R2_SELECTIVE_COLOR_REVEAL" -> 17
            "R4_TILED_GRID_INTRO" -> 18
            "R2_MULTI_PANEL_SPLIT" -> 19
            // Drawn by VitrineMontageLookGlEffect, under the texts.
            "R4_BACKGROUND_FADE_TO_BLACK" -> 20
            else -> if (family.startsWith("R2_") || family.startsWith("R4_")) {
                throw IllegalArgumentException("Unsupported source transition family: $family")
            } else 0
        }
    }

    private fun setSourceFamilyUniforms(
        program: GlProgram,
        transition: com.vitrinevideo.engine.interpreter.TransitionSpec?,
        frame: Int,
        mode: Int
    ) {
        program.setIntUniform("uSourceMode", mode)
        program.setFloatsUniform("uSourcePanel", floatArrayOf(0f, 1f, 1f, 0f))
        program.setFloatsUniform("uSourcePanelPhase", floatArrayOf(0f, 1f, 0f, 0f))
        program.setFloatsUniform("uSourcePanelRows", floatArrayOf(0f, 0f, 0f, 3f))
        program.setFloatsUniform("uSourcePanelColumns", floatArrayOf(0f, 0f, 0f, 3f))
        program.setFloatsUniform("uSourceFlash", floatArrayOf(0f, 0f, 0f, 0f))
        program.setFloatsUniform("uSourceFlashColor", floatArrayOf(0f, 0f, 0f, 0f))
        program.setFloatsUniform("uSourceFlashGeometry", floatArrayOf(0f, 0f, 4f, 0f))
        program.setFloatsUniform("uSourceFlashColor0", floatArrayOf(1f, 0f, 0f, 0f))
        program.setFloatsUniform("uSourceFlashColor1", floatArrayOf(0f, 0f, 1f, 0f))
        program.setFloatsUniform("uSourceFlashColor2", floatArrayOf(1f, 0.5f, 0f, 0f))
        program.setFloatsUniform("uSourceSoft", floatArrayOf(1f, 0f, 1f, 0f))
        program.setFloatsUniform("uSourceSoftBlur", floatArrayOf(0f, 0f, 0f, 0f))
        program.setFloatsUniform("uSourceWarm", floatArrayOf(0f, 0f, 1f, 0f))
        program.setFloatsUniform("uSourceWarmGeometry", floatArrayOf(0f, 0f, 0f, 0f))
        program.setFloatsUniform("uSourceWarmColor", floatArrayOf(0f, 0f, 0f, 0f))
        program.setFloatsUniform("uSourceWarmBloomColor", floatArrayOf(1f, 1f, 1f, 0f))
        program.setFloatsUniform("uSourceRadial", floatArrayOf(1f, 1f, 0.5f, 0f))
        program.setFloatsUniform("uSourceRadialGeometry", floatArrayOf(0.5f, 0f, 0f, 24f))
        program.setFloatsUniform("uSourceWhip", floatArrayOf(1f, 1f, 0f, 0f))
        program.setFloatsUniform("uSourceWhipGeometry", floatArrayOf(0f, 0f, 4f, 8f))
        program.setFloatsUniform("uSourceRotate", floatArrayOf(1f, 1f, 0f, 0f))
        program.setFloatsUniform("uSourceRotateGeometry", floatArrayOf(0f, 0f, 0.5f, 0.5f))
        program.setFloatsUniform("uSourceSpin", floatArrayOf(1f, 1f, 0f, 0f))
        program.setFloatsUniform("uSourceSpinGeometry", floatArrayOf(0f, 0f, 5f, 24f))
        program.setFloatsUniform("uSourceMosaic", floatArrayOf(0f, 0f, 1.08f, 0.22f))
        program.setFloatsUniform("uSourceMosaicWidths", floatArrayOf(0.16f, 0.18f, 0.32f, 0.18f))
        program.setFloatsUniform("uSourceMosaicRotations", floatArrayOf(-6f, -3f, 0f, 3f))
        program.setFloatsUniform("uSourceMosaicLast", floatArrayOf(0.16f, 6f, 0f, 0f))
        program.setFloatsUniform("uSourceCut", floatArrayOf(0f, 1f, 1f, 1f))
        program.setFloatsUniform("uSourceArrow", floatArrayOf(0f, 1f, 0f, 0.34f))
        program.setFloatsUniform("uSourceArrowGeometry", floatArrayOf(-28f, 0.18f, 0.002f, 0.14f))
        program.setFloatsUniform("uSourceArrowColor", floatArrayOf(0.95f, 0.84f, 0.48f, 0.92f))
        program.setFloatsUniform("uSourceArrowGrid", floatArrayOf(3f, 5f, 1.06f, 0.34f))
        program.setFloatsUniform("uSourceWipe", floatArrayOf(0f, 6f, -24f, 0.24f))
        program.setFloatsUniform("uSourceWipeGeometry", floatArrayOf(0.001f, 1f, 0f, 0f))
        program.setFloatsUniform("uSourceWipeColor", floatArrayOf(11f / 255f, 8f / 255f, 7f / 255f, 1f))
        program.setFloatsUniform("uSourceWipeClosure0", floatArrayOf(0f, 0f, 0f, 0f))
        program.setFloatsUniform("uSourceWipeClosure1", floatArrayOf(0f, 0f, 0f, 0f))
        program.setFloatsUniform("uSourceWipeReveal0", floatArrayOf(0f, 0f, 0f, 0f))
        program.setFloatsUniform("uSourceWipeReveal1", floatArrayOf(0f, 0f, 0f, 0f))
        program.setFloatsUniform("uSourceSelective", floatArrayOf(0f, 1f, 0f, 1f))
        program.setFloatsUniform("uSourceSelectiveGeometry", floatArrayOf(0f, 0f, 0f, 0f))
        program.setFloatsUniform("uSourceSelectiveColor", floatArrayOf(0f, 0f, 0f, 0f))
        if ((mode != 15 && mode != 7 && mode != 8 && mode != 4 && mode != 3 && mode != 14 && mode != 12 && mode != 13 && mode != 10 && mode != 5 && mode != 2 && mode != 16 && mode != 17) || transition == null) return

        val params = JSONObject(transition.sourceParametersJson)
        if (mode == 17) {
            val localFrame = frame - transition.startFrame
            val panel = params.getJSONObject("color_panel")
            require(params.optDouble("base_saturation", -1.0) == 0.0)
            require(params.optDouble("final_saturation", -1.0) == 1.0)
            require(params.optBoolean("preserve_skin_tones"))
            val easing = panel.optString("easing", "linear")
            val progress = SourceCurve.valueAt(panel.getJSONArray("progress"), localFrame, easing)
            val incomingScale = SourceCurve.valueAt(params.getJSONArray("incoming_scale"), localFrame, easing)
            val tint = panel.getString("tint")
            program.setFloatsUniform("uSourceSelective", floatArrayOf(
                progress.toFloat(), incomingScale.toFloat(),
                params.getDouble("base_saturation").toFloat(), params.getDouble("final_saturation").toFloat()
            ))
            val featherPx = panel.getDouble("feather_px").toFloat()
            program.setFloatsUniform("uSourceSelectiveGeometry", floatArrayOf(
                panel.getDouble("angle_degrees").toFloat(),
                featherPx / max(1, outWidth).toFloat(),
                featherPx / max(1, outHeight).toFloat(), panel.getDouble("tint_opacity").toFloat()
            ))
            program.setFloatsUniform("uSourceSelectiveColor", floatArrayOf(
                rgbComponent(tint, 0), rgbComponent(tint, 1), rgbComponent(tint, 2), 1f
            ))
            return
        }
        if (mode == 16) {
            require(params.optInt("strip_count") == 6)
            require(params.optString("destination") == "S4_hero_frame_not_black")
            val localFrame = frame - transition.startFrame
            val count = params.getInt("strip_count")
            val stagger = params.optInt("strip_stagger_frames", 0)
            val easing = params.optString("easing", "linear")
            val rotation = SourceCurve.valueAt(params.getJSONArray("rotation_degrees"), localFrame, easing)
            val closure = params.getJSONArray("closure_progress")
            val reveal = params.getJSONArray("reveal_progress")
            // Each strip starts after the previous one and all of them land on the declared last key.
            fun staggered(curve: JSONArray, index: Int): Float {
                val from = curve.getJSONObject(0)
                val to = curve.getJSONObject(curve.length() - 1)
                val start = from.getInt("frame") + index * stagger
                val t = ((localFrame - start).toDouble() / max(1, to.getInt("frame") - start)).coerceIn(0.0, 1.0)
                return SourceCurve.eased(easing, from.getDouble("value"), to.getDouble("value"), t).toFloat()
            }
            val closeValues = FloatArray(count) { staggered(closure, it) }
            val revealValues = FloatArray(count) { staggered(reveal, it) }
            program.setFloatsUniform("uSourceWipe", floatArrayOf(
                localFrame.toFloat(), count.toFloat(),
                params.optDouble("strip_angle_degrees", 0.0).toFloat() + rotation.toFloat(),
                params.optDouble("strip_width_normalized", 0.0).toFloat()
            ))
            program.setFloatsUniform("uSourceWipeGeometry", floatArrayOf(
                params.optDouble("strip_feather_px", 0.0).toFloat() / outWidth,
                stagger.toFloat(), 0f, 0f
            ))
            program.setFloatsUniform("uSourceWipeClosure0", floatArrayOf(closeValues[0], closeValues[1], closeValues[2], closeValues[3]))
            program.setFloatsUniform("uSourceWipeClosure1", floatArrayOf(closeValues[4], closeValues[5], 0f, 0f))
            program.setFloatsUniform("uSourceWipeReveal0", floatArrayOf(revealValues[0], revealValues[1], revealValues[2], revealValues[3]))
            program.setFloatsUniform("uSourceWipeReveal1", floatArrayOf(revealValues[4], revealValues[5], 0f, 0f))
            val background = params.getString("background_color")
            program.setFloatsUniform("uSourceWipeColor", floatArrayOf(
                rgbComponent(background, 0), rgbComponent(background, 1), rgbComponent(background, 2), 1f
            ))
            return
        }
        if (mode == 2) {
            require(params.optString("coordinate_space") == "normalized_0_1")
            val grid = params.getJSONObject("background_x_grid")
            val mask = params.getJSONObject("mask")
            val incoming = params.getJSONObject("incoming_transform")
            val ribbon = params.getJSONObject("ribbon")
            val localFrame = frame - transition.startFrame
            val easing = mask.optString("easing", "linear")
            val progress = SourceCurve.valueAt(mask.getJSONArray("progress"), localFrame, easing)
            val scale = SourceCurve.valueAt(incoming.getJSONArray("scale"), localFrame, easing)
            val rotation = SourceCurve.valueAt(incoming.getJSONArray("rotation_degrees"), localFrame, easing)
            program.setFloatsUniform("uSourceArrow", floatArrayOf(
                progress.toFloat(), scale.toFloat(), rotation.toFloat(), grid.optDouble("opacity", 0.0).toFloat()
            ))
            program.setFloatsUniform("uSourceArrowGeometry", floatArrayOf(
                mask.optDouble("angle_degrees", 0.0).toFloat(),
                mask.optDouble("arrow_tip_ratio", 0.0).toFloat(),
                mask.optDouble("feather_px", 0.0).toFloat() / max(outWidth, outHeight).toFloat(),
                ribbon.optDouble("width_normalized", 0.0).toFloat()
            ))
            val color = ribbon.getString("color")
            program.setFloatsUniform("uSourceArrowColor", floatArrayOf(
                rgbComponent(color, 0), rgbComponent(color, 1), rgbComponent(color, 2),
                ribbon.optDouble("opacity", 1.0).toFloat()
            ))
            program.setFloatsUniform("uSourceArrowGrid", floatArrayOf(
                grid.optInt("columns").toFloat(), grid.optInt("rows").toFloat(),
                grid.optDouble("scale", 1.0).toFloat(), grid.optDouble("opacity", 0.0).toFloat()
            ))
            return
        }
        if (mode == 5) {
            require(params.optInt("crossfade_frames", -1) == 0)
            require(params.optInt("cut_on_local_frame", -1) == 1)
            require(params.optInt("outgoing_hold_frames", -1) == 1)
            require(params.optInt("incoming_hold_frames", -1) == 1)
            program.setFloatsUniform("uSourceCut", floatArrayOf(
                (frame - transition.startFrame).toFloat(),
                params.getInt("cut_on_local_frame").toFloat(),
                params.getInt("outgoing_hold_frames").toFloat(),
                params.getInt("incoming_hold_frames").toFloat()
            ))
            return
        }
        if (mode == 10) {
            require(params.optInt("strip_count") == 5)
            require(params.optString("orientation") == "vertical")
            require(params.optBoolean("alternate_horizontal_mirror"))
            require(params.optDouble("gap_px", -1.0) == 0.0)
            val widths = params.getJSONArray("strip_widths_normalized")
            val rotations = params.getJSONArray("strip_rotation_degrees")
            require(widths.length() == 5 && rotations.length() == 5)
            val localFrame = frame - transition.startFrame
            val easing = params.optString("easing", "linear")
            program.setFloatsUniform("uSourceMosaic", floatArrayOf(
                SourceCurve.valueAt(params.getJSONArray("entry_progress"), localFrame, easing).toFloat(),
                SourceCurve.valueAt(params.getJSONArray("merge_to_incoming"), localFrame, easing).toFloat(),
                params.optDouble("source_scale", 1.0).toFloat(),
                params.optDouble("fold_shading_opacity", 0.0).toFloat()
            ))
            program.setFloatsUniform("uSourceMosaicWidths", FloatArray(4) { widths.getDouble(it).toFloat() })
            program.setFloatsUniform("uSourceMosaicRotations", FloatArray(4) { rotations.getDouble(it).toFloat() })
            program.setFloatsUniform("uSourceMosaicLast", floatArrayOf(widths.getDouble(4).toFloat(), rotations.getDouble(4).toFloat(), 0f, 0f))
            return
        }
        if (mode == 12) {
            require(params.optString("mask_shape") == "circle_plate")
            require(params.optString("anchor") == "detected_plate_center_or_frame_center")
            val localFrame = frame - transition.startFrame
            val easing = params.optString("easing", "linear")
            val incomingScale = SourceCurve.valueAt(params.getJSONArray("incoming_scale"), localFrame, easing)
            val outgoingScale = SourceCurve.valueAt(params.getJSONArray("outgoing_scale"), localFrame, easing)
            val radius = SourceCurve.valueAt(params.getJSONArray("radius_normalized"), localFrame, easing)
            val rotation = SourceCurve.valueAt(params.getJSONArray("rotation_degrees"), localFrame, easing)
            // The masked plate has turned by the declared angle when it lands: it ends upright.
            val rotationCurve = params.getJSONArray("rotation_degrees")
            val lastRotation = rotationCurve.getJSONObject(rotationCurve.length() - 1).getDouble("value")
            val feather = params.optDouble("feather_px", 0.0).toFloat()
            program.setFloatsUniform("uSourceRotate", floatArrayOf(
                incomingScale.toFloat(), outgoingScale.toFloat(), radius.toFloat(), (lastRotation - rotation).toFloat()
            ))
            program.setFloatsUniform("uSourceRotateGeometry", floatArrayOf(
                feather / max(1, outWidth).toFloat(), feather / max(1, outHeight).toFloat(), 0.5f, 0.5f
            ))
            return
        }
        if (mode == 13) {
            require(params.optString("anchor") == "detected_plate_center_or_frame_center")
            val localFrame = frame - transition.startFrame
            val easing = params.optString("easing", "linear")
            val outgoingScale = SourceCurve.valueAt(params.getJSONArray("outgoing_scale"), localFrame, easing)
            val incomingScale = SourceCurve.valueAt(params.getJSONArray("incoming_scale"), localFrame, easing)
            val spin = SourceCurve.valueAt(params.getJSONArray("spin_degrees"), localFrame, easing)
            val blur = SourceCurve.valueAt(params.getJSONArray("radial_amount_normalized"), localFrame, easing)
            program.setFloatsUniform("uSourceSpin", floatArrayOf(
                outgoingScale.toFloat(), incomingScale.toFloat(), spin.toFloat(), localFrame.toFloat()
            ))
            program.setFloatsUniform("uSourceSpinGeometry", floatArrayOf(
                blur.toFloat(), blur.toFloat(), params.optInt("incoming_visible_from_local_frame", 0).toFloat(),
                params.optInt("radial_samples", 24).toFloat()
            ))
            return
        }
        if (mode == 14) {
            require(params.optString("anchor") == "detected_plate_center_or_frame_center")
            val localFrame = frame - transition.startFrame
            val easing = params.optString("easing", "linear")
            val outgoingScale = SourceCurve.valueAt(params.getJSONArray("outgoing_scale"), localFrame, easing)
            val incomingScale = SourceCurve.valueAt(params.getJSONArray("incoming_scale"), localFrame, easing)
            val spin = SourceCurve.valueAt(params.getJSONArray("spin_degrees"), localFrame, easing)
            val sharpStart = (transition.durationFrames - params.optInt("sharp_landing_frames", 0)).coerceAtLeast(0)
            val profileBlur = SourceCurve.valueAt(params.getJSONArray("directional_blur_px"), localFrame, easing)
            val blurPx = if (localFrame >= sharpStart) 0.0 else profileBlur
            program.setFloatsUniform("uSourceWhip", floatArrayOf(
                outgoingScale.toFloat(), incomingScale.toFloat(), spin.toFloat(), localFrame.toFloat()
            ))
            program.setFloatsUniform("uSourceWhipGeometry", floatArrayOf(
                blurPx.toFloat() / max(1, outWidth).toFloat(),
                blurPx.toFloat() / max(1, outHeight).toFloat(),
                params.optInt("incoming_visible_from_local_frame", 0).toFloat(), sharpStart.toFloat()
            ))
            return
        }
        if (mode == 3) {
            require(params.optString("anchor") == "detected_product_center_or_frame_center")
            val localFrame = frame - transition.startFrame
            val easing = params.optString("easing", "linear")
            val scale = SourceCurve.valueAt(params.getJSONArray("scale"), localFrame, easing)
            val blurPx = SourceCurve.valueAt(params.getJSONArray("radial_blur_px"), localFrame, easing)
            val exposure = SourceCurve.valueAt(params.getJSONArray("exposure_ev"), localFrame, easing)
            program.setFloatsUniform("uSourceRadial", floatArrayOf(
                scale.toFloat(), Math.pow(2.0, exposure).toFloat(), 0.5f,
                blurPx.toFloat() / max(outWidth, outHeight).toFloat()
            ))
            program.setFloatsUniform("uSourceRadialGeometry", floatArrayOf(
                0.5f, blurPx.toFloat() / max(1, outWidth).toFloat(),
                blurPx.toFloat() / max(1, outHeight).toFloat(), 24f
            ))
            return
        }
        if (mode == 4) {
            require(params.optString("blend_mode") == "screen")
            val localFrame = frame - transition.startFrame
            val easing = params.optString("easing", "linear")
            val orange = params.getJSONObject("orange_overlay")
            val bloom = params.getJSONObject("white_bloom")
            val exposure = SourceCurve.valueAt(params.getJSONArray("exposure_ev"), localFrame, easing)
            program.setFloatsUniform("uSourceWarm", floatArrayOf(
                SourceCurve.valueAt(orange.getJSONArray("opacity"), localFrame, easing).toFloat(),
                SourceCurve.valueAt(bloom.getJSONArray("opacity"), localFrame, easing).toFloat(),
                Math.pow(2.0, exposure).toFloat(), localFrame.toFloat()
            ))
            val orangeColor = orange.getString("color")
            val bloomColor = bloom.getString("color")
            program.setFloatsUniform("uSourceWarmColor", floatArrayOf(
                rgbComponent(orangeColor, 0), rgbComponent(orangeColor, 1), rgbComponent(orangeColor, 2), 0f
            ))
            program.setFloatsUniform("uSourceWarmBloomColor", floatArrayOf(
                rgbComponent(bloomColor, 0), rgbComponent(bloomColor, 1), rgbComponent(bloomColor, 2), 0f
            ))
            val blurPx = bloom.optDouble("blur_px", 0.0)
            program.setFloatsUniform("uSourceWarmGeometry", floatArrayOf(
                params.optInt("incoming_layer_visible_from_local_frame", 0).toFloat(),
                blurPx.toFloat() / max(1, outWidth).toFloat(),
                blurPx.toFloat() / max(1, outHeight).toFloat(), 0f
            ))
            return
        }
        if (mode == 8) {
            require(params.optInt("layers") == 2)
            require(params.optString("base_blend_mode") == "normal")
            require(params.optString("overlay_blend_mode") == "screen")
            val localFrame = frame - transition.startFrame
            val easing = params.optString("easing", "linear")
            val outgoing = SourceCurve.valueAt(params.getJSONArray("outgoing_opacity"), localFrame, easing)
            val incoming = SourceCurve.valueAt(params.getJSONArray("incoming_opacity"), localFrame, easing)
            val blurPx = SourceCurve.valueAt(params.getJSONArray("gaussian_blur_px"), localFrame, easing)
            val scale = SourceCurve.valueAt(params.getJSONArray("scale"), localFrame, easing)
            program.setFloatsUniform("uSourceSoft", floatArrayOf(outgoing.toFloat(), incoming.toFloat(), scale.toFloat(), 0f))
            program.setFloatsUniform("uSourceSoftBlur", floatArrayOf(
                blurPx.toFloat() / max(1, outWidth).toFloat(),
                blurPx.toFloat() / max(1, outHeight).toFloat(), 0f, 0f
            ))
            return
        }
        if (mode == 7) {
            val profiles = params.getJSONObject("variant_profiles")
            val localFrame = frame - transition.startFrame
            val variant = transition.sourceVariant
            when (variant) {
                "electric_light_streak+white_flash" -> {
                    val profile = profiles.getJSONObject("electric_white")
                    val streakOpacity = SourceCurve.valueAt(profile.getJSONArray("streak_opacity"), localFrame, "linear")
                    val flashOpacity = SourceCurve.valueAt(profile.getJSONArray("white_flash_opacity"), localFrame, "linear")
                    val streakColor = profile.getString("streak_color")
                    program.setFloatsUniform("uSourceFlash", floatArrayOf(streakOpacity.toFloat(), flashOpacity.toFloat(), localFrame.toFloat(), 1f))
                    program.setFloatsUniform("uSourceFlashColor", floatArrayOf(
                        rgbComponent(streakColor, 0), rgbComponent(streakColor, 1), rgbComponent(streakColor, 2),
                        profile.getDouble("streak_glow_px").toFloat() / max(outWidth, outHeight).toFloat()
                    ))
                    program.setFloatsUniform("uSourceFlashGeometry", floatArrayOf(
                        profile.getDouble("streak_angle_degrees").toFloat(),
                        profile.getInt("light_streak_count").toFloat(),
                        params.optInt("incoming_layer_visible_from_local_frame", 0).toFloat(), 0f
                    ))
                }
                "red_blue_strobe_film_burn" -> {
                    val profile = profiles.getJSONObject("red_blue_strobe_film_burn")
                    val colors = profile.getJSONArray("colors")
                    program.setFloatsUniform("uSourceFlash", floatArrayOf(
                        SourceCurve.valueAt(profile.getJSONArray("opacity"), localFrame, "linear").toFloat(),
                        profile.getInt("pulse_count").toFloat(), localFrame.toFloat(), 2f
                    ))
                    val opacityCurve = profile.getJSONArray("opacity")
                    val pulsePeaks = (1 until opacityCurve.length() - 1).filter { index ->
                        val previous = opacityCurve.getJSONObject(index - 1).getDouble("value")
                        val current = opacityCurve.getJSONObject(index).getDouble("value")
                        val next = opacityCurve.getJSONObject(index + 1).getDouble("value")
                        current > previous && current > next
                    }
                    require(pulsePeaks.size == profile.getInt("pulse_count") - 1)
                    program.setFloatsUniform("uSourceFlashGeometry", floatArrayOf(
                        opacityCurve.getJSONObject(pulsePeaks[0]).getInt("frame").toFloat(),
                        opacityCurve.getJSONObject(pulsePeaks[1]).getInt("frame").toFloat(), 0f,
                        profile.getDouble("edge_burn_blur_px").toFloat() / max(outWidth, outHeight).toFloat()
                    ))
                    for (index in 0 until 3) {
                        val color = colors.getString(index)
                        program.setFloatsUniform("uSourceFlashColor$index", floatArrayOf(
                            rgbComponent(color, 0), rgbComponent(color, 1), rgbComponent(color, 2), 0f
                        ))
                    }
                }
                else -> throw IllegalArgumentException("Unsupported R2 flash variant: $variant")
            }
            return
        }
        require(params.optString("match_anchor") == "plate_or_glass_center")
        require(params.optString("duplicate_audio") == "muted")
        require(params.optDouble("gap_px", -1.0) == 0.0)
        require(params.optDouble("border_px", -1.0) == 0.0)
        require(!params.optBoolean("separator_lines", true))
        require(params.isNull("separator_color"))
        require(params.optString("separator_policy") == "forbidden_by_owner")

        val localFrame = frame - transition.startFrame
        val phases = params.getJSONArray("subphases")
        require(phases.length() == 2)
        val firstFrames = phases.getJSONObject(0).getJSONArray("local_frames")
        val phaseIndex = if (localFrame <= firstFrames.getInt(1)) 0 else 1
        val phase = phases.getJSONObject(phaseIndex)
        val phaseFrames = phase.getJSONArray("local_frames")
        val phaseStart = phaseFrames.getInt(0)
        val phaseEnd = phaseFrames.getInt(1)
        val rowOffsets = phase.optJSONArray("row_x_offsets_normalized") ?: JSONArray()
        val columnOffsets = phase.optJSONArray("column_y_offsets_normalized") ?: JSONArray()
        fun offsets(values: JSONArray): FloatArray = floatArrayOf(
            values.optDouble(0, 0.0).toFloat(),
            values.optDouble(1, 0.0).toFloat(),
            values.optDouble(2, 0.0).toFloat(),
            values.length().toFloat()
        )
        val easing = params.optString("easing", "linear")
        val scale = SourceCurve.valueAt(params.getJSONArray("panel_scale"), localFrame, easing)
        val opacity = SourceCurve.valueAt(params.getJSONArray("panel_opacity"), localFrame, easing)
        program.setFloatsUniform("uSourcePanel", floatArrayOf(localFrame.toFloat(), scale.toFloat(), opacity.toFloat(), phaseIndex.toFloat()))
        program.setFloatsUniform(
            "uSourcePanelPhase",
            floatArrayOf(phaseStart.toFloat(), phaseEnd.toFloat(), phase.optInt("entry_stagger_frames", 0).toFloat(), phaseIndex.toFloat())
        )
        program.setFloatsUniform("uSourcePanelRows", offsets(rowOffsets))
        program.setFloatsUniform("uSourcePanelColumns", offsets(columnOffsets))
    }

    private fun evaluateShotTransform(shot: CutSegmentSpec, frame: Int, transition: com.vitrinevideo.engine.interpreter.TransitionSpec?): ShotTransform {
        val (aspectX, aspectY) = ShotCamera.aspect(inWidth, inHeight, outWidth, outHeight)
        val base = ShotCamera.at(plan, shot, frame, aspectX.toDouble(), aspectY.toDouble())
        var scale = base.zoom
        var panX = base.panX
        var panY = base.panY
        var angle = base.angleDeg
        // A source family carries its own scale, travel and angle; the generic moves would add to them.
        if (transition != null && transition.sourceFamily.isBlank() && transition.durationFrames > 1 && frame in transition.startFrame until transition.startFrame + transition.durationFrames) {
            val q = TransitionGeometry.smoothstep((frame - transition.startFrame).toFloat() / (transition.durationFrames - 1).toFloat())
            when (transition.type) {
                TransitionType.ECLAT_COLORE -> { scale *= 1.21f + 0.01f * q; angle += 5f * (1f - q) }
                TransitionType.POUSSEE_VOILE -> {
                    scale *= 1f + 0.42f * (1f - q)
                    panX += 0.055f * (1f - 2f * q)
                    panY += 0.035f * (1f - 2f * q)
                }
                TransitionType.BANDE_OBLIQUE_RECUL -> { scale *= 1f + 0.62f * (1f - q); angle -= 14f * (1f - q) }
                else -> Unit
            }
        }
        return ShotTransform(scale, if (shot.viewportKeyframes.isNotEmpty()) base.panX else panX, panY, angle)
    }

    override fun release() {
        super.release()
        passes.release()
        mainProgram?.delete()
        copyProgram?.delete()
        mainProgram = null
        copyProgram = null
        holdTextureInfo?.let { info ->
            runCatching { info.release() }
        }
        holdTextureInfo = null
        activeGlObjectsProvider = null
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

        private const val SCENE_SAMPLER_FUNCTIONS = """
            #ifdef GL_FRAGMENT_PRECISION_HIGH
            precision highp float;
            #else
            precision mediump float;
            #endif
            uniform sampler2D uTexSampler;
            uniform float uFrameRatio;
            uniform vec2 uAspectScale;
            uniform float uMainAngleDeg;
            uniform int uIsGrid;
            uniform int uGridRows;
            uniform int uGridColumns;
            uniform float uHalfDivX;
            uniform float uHalfDivY;
            uniform vec4 uGridCell0;
            uniform vec4 uGridCell1;
            uniform vec4 uGridCell2;
            uniform vec4 uGridCell3;
            uniform vec4 uMainCrop;
            uniform float uMainPanY;
            uniform vec2 uCellSpan;

            // Rotation in pixels: the frame is taller than wide, so it is not a rotation in 0..1 units.
            vec2 turn(vec2 d, float degrees) {
                float a = degrees * 0.01745329252;
                d.y *= uFrameRatio;
                d = vec2(d.x * cos(a) - d.y * sin(a), d.x * sin(a) + d.y * cos(a));
                return vec2(d.x, d.y / uFrameRatio);
            }

            vec4 sampleCropped(vec2 localUv, float cx, float cy, float zoom, float panX, float panY, vec2 targetAspectScale) {
                localUv = turn(localUv - vec2(0.5), uMainAngleDeg) + vec2(0.5);
                vec2 span = targetAspectScale / max(zoom, 0.01);
                vec2 halfSpan = 0.5 * span;
                vec2 center = clamp(vec2(cx + panX, cy + panY), halfSpan, max(halfSpan, vec2(1.0) - halfSpan));
                vec2 uv = center + (localUv - vec2(0.5)) * span;
                uv = clamp(uv, vec2(0.0), vec2(1.0));
                return texture2D(uTexSampler, vec2(uv.x, 1.0 - uv.y));
            }

            vec4 sampleScenePixel(vec2 topDownUv) {
                if (uIsGrid == 0) {
                    return sampleCropped(topDownUv, uMainCrop.x, uMainCrop.y, uMainCrop.z, uMainCrop.w, uMainPanY, uAspectScale);
                }
                if ((uGridColumns > 1 && abs(topDownUv.x - 0.5) < uHalfDivX) ||
                    (uGridRows > 1 && abs(topDownUv.y - 0.5) < uHalfDivY)) {
                    return vec4(0.067, 0.067, 0.067, 1.0); // #111111
                }
                int col = uGridColumns > 1 && topDownUv.x >= 0.5 ? 1 : 0;
                int row = uGridRows > 1 && topDownUv.y >= 0.5 ? 1 : 0;
                int cell = row * uGridColumns + col;
                vec2 cellOrigin = vec2(float(col) / float(uGridColumns), float(row) / float(uGridRows));
                vec2 cellUv = (topDownUv - cellOrigin) * vec2(float(uGridColumns), float(uGridRows));
                vec4 cfg = uGridCell0;
                if (cell == 1) { cfg = uGridCell1; }
                else if (cell == 2) { cfg = uGridCell2; }
                else if (cell == 3) { cfg = uGridCell3; }
                return sampleCropped(cellUv, cfg.x, cfg.y, cfg.z, 0.0, 0.0, uAspectScale * uCellSpan);
            }
        """

        private const val COPY_FRAGMENT_SHADER = SCENE_SAMPLER_FUNCTIONS + """
            varying vec2 vTexSamplingCoord;
            void main() {
                vec2 topDownUv = vec2(vTexSamplingCoord.x, 1.0 - vTexSamplingCoord.y);
                gl_FragColor = sampleScenePixel(topDownUv);
            }
        """

        private const val FRAGMENT_SHADER = SCENE_SAMPLER_FUNCTIONS + """
            uniform sampler2D uHoldSampler;
            uniform sampler2D uNextSampler;
            uniform int uCrossScene;
            uniform float uHoldZoom;
            uniform vec4 uVeilColor;
            uniform vec4 uGlowColor;
            uniform vec4 uGlowGeometry;
            uniform vec4 uBlurOverlay;
            uniform vec4 uScrim;
            uniform int uTransMode;
            uniform vec4 uTransGeometry;
            uniform vec4 uTransColor0;
            uniform vec4 uTransColor1;
            uniform vec4 uTransColor2;
            uniform int uHasHoldFrame;
            uniform int uSourceMode;
            uniform vec4 uSourceFlash;
            uniform vec4 uSourceFlashColor;
            uniform vec4 uSourceFlashGeometry;
            uniform vec4 uSourceFlashColor0;
            uniform vec4 uSourceFlashColor1;
            uniform vec4 uSourceFlashColor2;
            uniform vec4 uSourceSoft;
            uniform vec4 uSourceSoftBlur;
            uniform vec4 uSourceWarm;
            uniform vec4 uSourceWarmGeometry;
            uniform vec4 uSourceWarmColor;
            uniform vec4 uSourceWarmBloomColor;
            uniform vec4 uSourceRadial;
            uniform vec4 uSourceRadialGeometry;
            uniform vec4 uSourceWhip;
            uniform vec4 uSourceWhipGeometry;
            uniform vec4 uSourceRotate;
            uniform vec4 uSourceRotateGeometry;
            uniform vec4 uSourceSpin;
            uniform vec4 uSourceSpinGeometry;
            uniform vec4 uSourceMosaic;
            uniform vec4 uSourceMosaicWidths;
            uniform vec4 uSourceMosaicRotations;
            uniform vec4 uSourceMosaicLast;
            uniform vec4 uSourceCut;
            uniform vec4 uSourceArrow;
            uniform vec4 uSourceArrowGeometry;
            uniform vec4 uSourceArrowColor;
            uniform vec4 uSourceArrowGrid;
            uniform vec4 uSourceWipe;
            uniform vec4 uSourceWipeGeometry;
            uniform vec4 uSourceWipeColor;
            uniform vec4 uSourceWipeClosure0;
            uniform vec4 uSourceWipeClosure1;
            uniform vec4 uSourceWipeReveal0;
            uniform vec4 uSourceWipeReveal1;
            uniform vec4 uSourceSelective;
            uniform vec4 uSourceSelectiveGeometry;
            uniform vec4 uSourceSelectiveColor;
            uniform vec4 uSourcePanel;
            uniform vec4 uSourcePanelPhase;
            uniform vec4 uSourcePanelRows;
            uniform vec4 uSourcePanelColumns;
            uniform float uTransParam;
            uniform vec2 uTransDiag;
            uniform vec4 uTransRect0;
            uniform vec4 uTransRect1;
            uniform vec4 uTransRect2;
            uniform vec4 uTransRect3;
            uniform int uApplyTint;
            uniform vec4 uTintColor;
            uniform int uApplyBorder;
            uniform vec2 uBorderNorm;
            varying vec2 vTexSamplingCoord;

            bool pointInRect(vec2 p, vec4 r) {
                return p.x >= r.x && p.x <= (r.x + r.z) && p.y >= r.y && p.y <= (r.y + r.w);
            }

            vec4 sampleWhipSource(vec2 topDownUv, bool incomingLayer) {
                vec2 p = clamp(topDownUv, vec2(0.0), vec2(1.0));
                // Event ending on a cut: the live take is the departing scene, the next one was read ahead.
                if (uCrossScene == 1) return incomingLayer ? texture2D(uNextSampler, vec2(p.x, 1.0 - p.y)) : sampleScenePixel(p);
                if (incomingLayer) return sampleScenePixel(p);
                return texture2D(uHoldSampler, vec2(p.x, 1.0 - p.y));
            }

            vec2 mirrored(vec2 uv) { return vec2(1.0) - abs(vec2(1.0) - abs(uv)); }

            vec4 finalizeColorGrading(vec4 baseColor, vec2 topDownUv) {
                vec4 outCol = baseColor;
                if (uApplyTint == 1) {
                    outCol.rgb = mix(outCol.rgb, uTintColor.rgb, clamp(uTintColor.a, 0.0, 1.0));
                }
                if (uApplyBorder == 1) {
                    if (topDownUv.x < uBorderNorm.x || topDownUv.x > (1.0 - uBorderNorm.x) ||
                        topDownUv.y < uBorderNorm.y || topDownUv.y > (1.0 - uBorderNorm.y)) {
                        outCol = vec4(1.0, 1.0, 1.0, 1.0);
                    }
                }
                return outCol;
            }

            void main() {
                vec2 topDownUv = vec2(vTexSamplingCoord.x, 1.0 - vTexSamplingCoord.y);
                vec4 incoming = sampleScenePixel(topDownUv);
                vec4 composed = incoming;
                if (uSourceMode == 16) {
                    // Six touching strips of the declared width close on the background, then open on the hero.
                    float strips = uSourceWipe.y;
                    vec2 d = topDownUv - vec2(0.5);
                    float a = uSourceWipe.z * 0.01745329252;
                    float along = (d.x * cos(a) - d.y * uFrameRatio * sin(a)) / uSourceWipe.w + strips * 0.5;
                    float strip = clamp(floor(along), 0.0, strips - 1.0);
                    float phase = clamp(along - strip, 0.0, 1.0);
                    float closed = strip < 0.5 ? uSourceWipeClosure0.x : (strip < 1.5 ? uSourceWipeClosure0.y : (strip < 2.5 ? uSourceWipeClosure0.z :
                        (strip < 3.5 ? uSourceWipeClosure0.w : (strip < 4.5 ? uSourceWipeClosure1.x : uSourceWipeClosure1.y))));
                    float opened = strip < 0.5 ? uSourceWipeReveal0.x : (strip < 1.5 ? uSourceWipeReveal0.y : (strip < 2.5 ? uSourceWipeReveal0.z :
                        (strip < 3.5 ? uSourceWipeReveal0.w : (strip < 4.5 ? uSourceWipeReveal1.x : uSourceWipeReveal1.y))));
                    float feather = uSourceWipeGeometry.x / uSourceWipe.w;
                    float cover = closed <= 0.0 ? 0.0 : (closed >= 1.0 ? 1.0 : 1.0 - smoothstep(closed - feather, closed + feather, phase));
                    float open = opened <= 0.0 ? 0.0 : (opened >= 1.0 ? 1.0 : 1.0 - smoothstep(opened - feather, opened + feather, phase));
                    composed.rgb = mix(incoming.rgb, uSourceWipeColor.rgb, cover * (1.0 - open));
                } else if (uSourceMode == 2) {
                    // x_grid_background: mirrored small pictures, darkened, crossed by light lines.
                    vec2 grid = topDownUv * uSourceArrowGrid.xy;
                    vec2 cell = floor(grid);
                    vec2 local = grid - cell;
                    if (mod(cell.x + cell.y, 2.0) > 0.5) local.x = 1.0 - local.x;
                    vec3 back = sampleScenePixel((local - vec2(0.5)) / max(uSourceArrowGrid.z, 0.01) + vec2(0.5)).rgb;
                    back = mix(back, vec3(6.0, 7.0, 8.0) / 255.0, 0.55);
                    vec2 cellPx = vec2(720.0, 720.0 * uFrameRatio) / uSourceArrowGrid.xy;
                    vec2 at = (grid - cell) * cellPx;
                    float diagonal = length(cellPx);
                    float cross1 = abs(at.x * cellPx.y - at.y * cellPx.x) / diagonal;
                    float cross2 = abs((cellPx.x - at.x) * cellPx.y - at.y * cellPx.x) / diagonal;
                    float line = 1.0 - smoothstep(2.0, 3.0, min(cross1, cross2));
                    back = mix(back, vec3(150.0, 105.0, 74.0) / 255.0, line * uSourceArrowGrid.w);
                    // The slanted edge crosses the whole frame between progress 0 and the declared overshoot.
                    float a = uSourceArrowGeometry.x * 0.01745329252;
                    vec2 d = topDownUv - vec2(0.5);
                    float along = d.x * cos(a) - d.y * uFrameRatio * sin(a);
                    float reach = 0.5 * (cos(a) + uFrameRatio * abs(sin(a)));
                    float tip = uSourceArrowGeometry.y;
                    float halfRibbon = uSourceArrowGeometry.w * 0.5;
                    float edge = -reach - tip - halfRibbon + uSourceArrow.x * 2.0 * reach;
                    float arrow = tip * max(0.0, 1.0 - abs(d.y) / 0.19);
                    float feather = max(uSourceArrowGeometry.z, 0.0005);
                    float reveal = 1.0 - smoothstep(edge + arrow - feather, edge + arrow + feather, along);
                    vec2 arrivingUv = vec2(0.5) + turn(d, uSourceArrow.z) / max(uSourceArrow.y, 0.01);
                    composed.rgb = mix(back, sampleWhipSource(arrivingUv, true).rgb, reveal);
                    float ribbon = 1.0 - smoothstep(halfRibbon, halfRibbon + feather, abs(along - edge));
                    composed.rgb = mix(composed.rgb, uSourceArrowColor.rgb, ribbon * uSourceArrowColor.a);
                } else if (uSourceMode == 5) {
                    // Pre-action crop, then post-action crop of the same gesture, inside the declared tolerances.
                    bool after = uSourceCut.x >= uSourceCut.y;
                    vec2 d = topDownUv - vec2(0.5);
                    if (!after) {
                        composed = sampleScenePixel(mirrored(vec2(0.5) + turn(d + vec2(10.0 / 720.0, 0.0), -1.5) / 1.08));
                    } else {
                        vec2 cutUv = vec2(0.5) + turn(d - vec2(8.0 / 720.0, 0.0), 0.8);
                        vec3 sharp = sampleScenePixel(mirrored(cutUv)).rgb;
                        vec2 px = vec2(2.45, 2.45 / uFrameRatio) / 720.0;
                        vec3 soft = sharp * 4.0;
                        soft += (sampleScenePixel(mirrored(cutUv + vec2(px.x, 0.0))).rgb + sampleScenePixel(mirrored(cutUv - vec2(px.x, 0.0))).rgb +
                            sampleScenePixel(mirrored(cutUv + vec2(0.0, px.y))).rgb + sampleScenePixel(mirrored(cutUv - vec2(0.0, px.y))).rgb) * 2.0;
                        soft += sampleScenePixel(mirrored(cutUv + px)).rgb + sampleScenePixel(mirrored(cutUv - px)).rgb +
                            sampleScenePixel(mirrored(cutUv + vec2(px.x, -px.y))).rgb + sampleScenePixel(mirrored(cutUv + vec2(-px.x, px.y))).rgb;
                        composed.rgb = clamp(sharp * 1.25 - soft / 16.0 * 0.25, 0.0, 1.0);
                    }
                } else if (uSourceMode == 10) {
                    float stripStart = 0.0;
                    float stripWidth = uSourceMosaicWidths.x;
                    float stripRotation = uSourceMosaicRotations.x;
                    float stripIndex = 0.0;
                    if (topDownUv.x >= uSourceMosaicWidths.x) {
                        stripStart = uSourceMosaicWidths.x;
                        stripWidth = uSourceMosaicWidths.y;
                        stripRotation = uSourceMosaicRotations.y;
                        stripIndex = 1.0;
                    }
                    if (topDownUv.x >= uSourceMosaicWidths.x + uSourceMosaicWidths.y) {
                        stripStart = uSourceMosaicWidths.x + uSourceMosaicWidths.y;
                        stripWidth = uSourceMosaicWidths.z;
                        stripRotation = uSourceMosaicRotations.z;
                        stripIndex = 2.0;
                    }
                    if (topDownUv.x >= uSourceMosaicWidths.x + uSourceMosaicWidths.y + uSourceMosaicWidths.z) {
                        stripStart = uSourceMosaicWidths.x + uSourceMosaicWidths.y + uSourceMosaicWidths.z;
                        stripWidth = uSourceMosaicWidths.w;
                        stripRotation = uSourceMosaicRotations.w;
                        stripIndex = 3.0;
                    }
                    if (topDownUv.x >= uSourceMosaicWidths.x + uSourceMosaicWidths.y + uSourceMosaicWidths.z + uSourceMosaicWidths.w) {
                        stripStart = uSourceMosaicWidths.x + uSourceMosaicWidths.y + uSourceMosaicWidths.z + uSourceMosaicWidths.w;
                        stripWidth = uSourceMosaicLast.x;
                        stripRotation = uSourceMosaicLast.y;
                        stripIndex = 4.0;
                    }
                    float localX = clamp((topDownUv.x - stripStart) / max(stripWidth, 0.001), 0.0, 1.0);
                    if (mod(stripIndex, 2.0) > 0.5) localX = 1.0 - localX;
                    vec2 stripCenter = vec2(stripStart + stripWidth * 0.5, 0.5);
                    vec2 sourceUv = vec2(stripStart + localX * stripWidth, topDownUv.y);
                    sourceUv = stripCenter + (sourceUv - stripCenter) / max(uSourceMosaic.z, 0.01);
                    sourceUv = stripCenter + turn(sourceUv - stripCenter, stripRotation);
                    vec3 mosaic = sampleScenePixel(clamp(sourceUv, vec2(0.0), vec2(1.0))).rgb;
                    float edgeDistance = min(localX, 1.0 - localX);
                    float fold = 1.0 - smoothstep(0.0, 0.035, edgeDistance);
                    mosaic *= 1.0 - clamp(uSourceMosaic.w, 0.0, 1.0) * fold;
                    float visibility = clamp(uSourceMosaic.x, 0.0, 1.0) * (1.0 - clamp(uSourceMosaic.y, 0.0, 1.0));
                    // Before the merge the mosaic grows over the live scene; it then opens on the arriving one.
                    vec3 under = uSourceMosaic.y > 0.0 ? sampleWhipSource(topDownUv, true).rgb : incoming.rgb;
                    composed.rgb = mix(under, mosaic, visibility);
                } else if (uSourceMode == 17) {
                    vec2 center = vec2(0.5, 0.5);
                    float angle = uSourceSelectiveGeometry.x * 0.01745329252;
                    vec2 delta = topDownUv - center;
                    float along = delta.x * cos(angle) - delta.y * uFrameRatio * sin(angle);
                    // Progress 0 leaves the frame grey, the declared overshoot leaves no grey corner.
                    float reach = 0.5 * (cos(angle) + uFrameRatio * abs(sin(angle)));
                    float halfPanel = 32.0 * cos(angle) / 720.0;
                    float edge = -reach - halfPanel + uSourceSelective.x * 2.0 * reach;
                    float feather = max(uSourceSelectiveGeometry.y, 0.00001);
                    float reveal = 1.0 - smoothstep(edge - feather, edge + feather, along);
                    vec2 sourceUv = center + (topDownUv - center) / max(uSourceSelective.y, 0.01);
                    vec3 source = sampleScenePixel(clamp(sourceUv, vec2(0.0), vec2(1.0))).rgb;
                    float luminance = dot(source, vec3(0.2126, 0.7152, 0.0722));
                    float cb = 0.5 - 0.168736 * source.r - 0.331264 * source.g + 0.5 * source.b;
                    float cr = 0.5 + 0.5 * source.r - 0.418688 * source.g - 0.081312 * source.b;
                    bool skinTone = source.r > source.g && source.g > source.b &&
                        cb >= 0.32 && cb <= 0.52 && cr >= 0.35 && cr <= 0.62;
                    float saturation = mix(uSourceSelective.z, uSourceSelective.w, reveal);
                    if (skinTone) saturation = uSourceSelective.w;
                    vec3 selective = mix(vec3(luminance), source, clamp(saturation, 0.0, 1.0));
                    float panel = 1.0 - smoothstep(halfPanel, halfPanel + feather, abs(along - edge));
                    composed.rgb = mix(selective, uSourceSelectiveColor.rgb, clamp(panel * uSourceSelectiveGeometry.w, 0.0, 1.0));
                } else if (uSourceMode == 12) {
                    vec2 center = uSourceRotateGeometry.zw;
                    vec2 delta = topDownUv - center;
                    vec2 incomingUv = mirrored(center + turn(delta, uSourceRotate.w) / max(uSourceRotate.x, 0.01));
                    vec2 outgoingUv = center + delta / max(uSourceRotate.y, 0.01);
                    vec3 incomingFrame = sampleWhipSource(incomingUv, true).rgb;
                    vec3 outgoingFrame = sampleWhipSource(outgoingUv, false).rgb;
                    // A plate is round: the radius is a share of the width.
                    float distanceFromAnchor = length(delta * vec2(1.0, uFrameRatio));
                    float feather = uSourceRotateGeometry.x;
                    float reveal = 1.0 - smoothstep(uSourceRotate.z - feather, uSourceRotate.z + feather, distanceFromAnchor);
                    composed.rgb = mix(outgoingFrame, incomingFrame, clamp(reveal, 0.0, 1.0));
                } else if (uSourceMode == 13) {
                    bool incomingLayer = uSourceSpin.w >= uSourceSpinGeometry.z;
                    float scale = incomingLayer ? uSourceSpin.y : uSourceSpin.x;
                    vec2 center = vec2(0.5, 0.5);
                    vec2 ray = turn(topDownUv - center, uSourceSpin.z) / max(scale, 0.01);
                    vec3 radialAccum = vec3(0.0);
                    for (int sampleIndex = 0; sampleIndex < 24; sampleIndex++) {
                        float zoom = 1.0 + uSourceSpinGeometry.x * float(sampleIndex) / 23.0;
                        radialAccum += sampleWhipSource(mirrored(center + ray / zoom), incomingLayer).rgb;
                    }
                    composed.rgb = radialAccum / 24.0;
                } else if (uSourceMode == 14) {
                    bool incomingLayer = uSourceWhip.w >= uSourceWhipGeometry.z;
                    float scale = incomingLayer ? uSourceWhip.y : uSourceWhip.x;
                    vec2 center = vec2(0.5, 0.5);
                    vec2 sourceUv = center + turn(topDownUv - center, uSourceWhip.z) / max(scale, 0.01);
                    vec2 blurVector = turn(vec2(uSourceWhipGeometry.x, 0.0), uSourceWhip.z);
                    vec4 whip = vec4(0.0);
                    for (int sampleIndex = 0; sampleIndex < 16; sampleIndex++) {
                        whip += sampleWhipSource(mirrored(sourceUv + blurVector * ((float(sampleIndex) + 0.5) / 16.0 - 0.5)), incomingLayer);
                    }
                    composed = whip / 16.0;
                } else if (uSourceMode == 3) {
                    vec2 center = vec2(uSourceRadial.z, uSourceRadialGeometry.x);
                    vec2 radialUv = center + (topDownUv - center) / max(uSourceRadial.x, 0.01);
                    vec2 ray = radialUv - center;
                    vec2 direction = ray / max(length(ray * vec2(1.0, uFrameRatio)), 0.0001);
                    vec3 radialAccum = vec3(0.0);
                    for (int sampleIndex = 0; sampleIndex < 24; sampleIndex++) {
                        float t = (float(sampleIndex) / 23.0 - 0.5) * 2.0;
                        vec2 sampleUv = clamp(radialUv + direction * uSourceRadialGeometry.y * t, vec2(0.0), vec2(1.0));
                        radialAccum += sampleScenePixel(sampleUv).rgb;
                    }
                    composed.rgb = min((radialAccum / 24.0) * uSourceRadial.y, vec3(1.0));
                } else if (uSourceMode == 4) {
                    vec2 holdUv = clamp((vTexSamplingCoord - 0.5) / max(uHoldZoom, 0.01) + 0.5, 0.0, 1.0);
                    bool arrived = uSourceWarm.w >= uSourceWarmGeometry.x;
                    vec3 baseFrame = uCrossScene == 1 ? sampleWhipSource(topDownUv, arrived).rgb
                        : (arrived ? incoming.rgb : texture2D(uHoldSampler, holdUv).rgb);
                    bool lightLayer = uCrossScene == 0 || arrived;
                    composed.rgb = min(baseFrame * uSourceWarm.z, vec3(1.0));
                    vec3 orangeScreen = 1.0 - (1.0 - composed.rgb) * (1.0 - uSourceWarmColor.rgb);
                    composed.rgb = mix(composed.rgb, orangeScreen, clamp(uSourceWarm.x, 0.0, 1.0));
                    vec2 bloomRadius = uSourceWarmGeometry.yz;
                    vec3 bloom = sampleWhipSource(topDownUv, lightLayer).rgb * 4.0;
                    bloom += sampleWhipSource(clamp(topDownUv + vec2(bloomRadius.x, 0.0), vec2(0.0), vec2(1.0)), lightLayer).rgb * 2.0;
                    bloom += sampleWhipSource(clamp(topDownUv - vec2(bloomRadius.x, 0.0), vec2(0.0), vec2(1.0)), lightLayer).rgb * 2.0;
                    bloom += sampleWhipSource(clamp(topDownUv + vec2(0.0, bloomRadius.y), vec2(0.0), vec2(1.0)), lightLayer).rgb * 2.0;
                    bloom += sampleWhipSource(clamp(topDownUv - vec2(0.0, bloomRadius.y), vec2(0.0), vec2(1.0)), lightLayer).rgb * 2.0;
                    bloom += sampleWhipSource(clamp(topDownUv + bloomRadius, vec2(0.0), vec2(1.0)), lightLayer).rgb;
                    bloom += sampleWhipSource(clamp(topDownUv - bloomRadius, vec2(0.0), vec2(1.0)), lightLayer).rgb;
                    bloom += sampleWhipSource(clamp(topDownUv + vec2(bloomRadius.x, -bloomRadius.y), vec2(0.0), vec2(1.0)), lightLayer).rgb;
                    bloom += sampleWhipSource(clamp(topDownUv + vec2(-bloomRadius.x, bloomRadius.y), vec2(0.0), vec2(1.0)), lightLayer).rgb;
                    float bloomIntensity = clamp(dot(bloom / 16.0, vec3(0.2126, 0.7152, 0.0722)), 0.0, 1.0);
                    vec3 bloomScreen = 1.0 - (1.0 - composed.rgb) * (1.0 - uSourceWarmBloomColor.rgb * bloomIntensity);
                    composed.rgb = mix(composed.rgb, bloomScreen, clamp(uSourceWarm.y, 0.0, 1.0));
                } else if (uSourceMode == 15) {
                    // R4_MULTI_PANEL_MATCH_CUT uses the JSON's two ordered phases.
                    // The rows/columns have zero border and zero gap by contract.
                    vec2 panelUv = (topDownUv - vec2(0.5)) / max(uSourcePanel.y, 0.01) + vec2(0.5);
                    if (uSourcePanelPhase.w < 0.5) {
                        float count = max(uSourcePanelRows.w, 1.0);
                        float row = min(floor(panelUv.y * count), count - 1.0);
                        float rowDelay = row * uSourcePanelPhase.z;
                        float phaseDuration = max(uSourcePanelPhase.y - uSourcePanelPhase.x - uSourcePanelPhase.z * (count - 1.0), 1.0);
                        float t = clamp((uSourcePanel.x - uSourcePanelPhase.x - rowDelay) / phaseDuration, 0.0, 1.0);
                        float q = t < 0.5 ? 4.0 * t * t * t : 1.0 - pow(-2.0 * t + 2.0, 3.0) * 0.5;
                        float offset = row < 0.5 ? uSourcePanelRows.x : (row < 1.5 ? uSourcePanelRows.y : uSourcePanelRows.z);
                        panelUv.x = fract(panelUv.x + offset * (1.0 - q));
                    } else {
                        float count = max(uSourcePanelColumns.w, 1.0);
                        float column = min(floor(panelUv.x * count), count - 1.0);
                        float columnDelay = column * uSourcePanelPhase.z;
                        float phaseDuration = max(uSourcePanelPhase.y - uSourcePanelPhase.x - uSourcePanelPhase.z * (count - 1.0), 1.0);
                        float t = clamp((uSourcePanel.x - uSourcePanelPhase.x - columnDelay) / phaseDuration, 0.0, 1.0);
                        float q = t < 0.5 ? 4.0 * t * t * t : 1.0 - pow(-2.0 * t + 2.0, 3.0) * 0.5;
                        float offset = column < 0.5 ? uSourcePanelColumns.x : (column < 1.5 ? uSourcePanelColumns.y : uSourcePanelColumns.z);
                        panelUv.y = fract(panelUv.y + offset * (1.0 - q));
                    }
                    vec4 panelImage = sampleScenePixel(clamp(panelUv, vec2(0.0), vec2(1.0)));
                    composed.rgb = mix(incoming.rgb, panelImage.rgb, clamp(uSourcePanel.z, 0.0, 1.0));
                }
                if (uSourceMode == 8) {
                    // Two-layer source blend: outgoing normal base, incoming
                    // screen overlay, with the declared scale and Gaussian radius.
                    vec2 holdUv = clamp((vTexSamplingCoord - 0.5) / max(uSourceSoft.z, 0.01) + 0.5, 0.0, 1.0);
                    vec2 scaledUv = (topDownUv - vec2(0.5)) / max(uSourceSoft.z, 0.01) + vec2(0.5);
                    vec2 blurRadius = uSourceSoftBlur.xy;
                    vec3 blurred = sampleScenePixel(clamp(scaledUv, vec2(0.0), vec2(1.0))).rgb * 4.0;
                    blurred += sampleScenePixel(clamp(scaledUv + vec2(blurRadius.x, 0.0), vec2(0.0), vec2(1.0))).rgb * 2.0;
                    blurred += sampleScenePixel(clamp(scaledUv - vec2(blurRadius.x, 0.0), vec2(0.0), vec2(1.0))).rgb * 2.0;
                    blurred += sampleScenePixel(clamp(scaledUv + vec2(0.0, blurRadius.y), vec2(0.0), vec2(1.0))).rgb * 2.0;
                    blurred += sampleScenePixel(clamp(scaledUv - vec2(0.0, blurRadius.y), vec2(0.0), vec2(1.0))).rgb * 2.0;
                    blurred += sampleScenePixel(clamp(scaledUv + blurRadius, vec2(0.0), vec2(1.0))).rgb;
                    blurred += sampleScenePixel(clamp(scaledUv - blurRadius, vec2(0.0), vec2(1.0))).rgb;
                    blurred += sampleScenePixel(clamp(scaledUv + vec2(blurRadius.x, -blurRadius.y), vec2(0.0), vec2(1.0))).rgb;
                    blurred += sampleScenePixel(clamp(scaledUv + vec2(-blurRadius.x, blurRadius.y), vec2(0.0), vec2(1.0))).rgb;
                    blurred /= 16.0;
                    vec3 outgoing = texture2D(uHoldSampler, holdUv).rgb * clamp(uSourceSoft.x, 0.0, 1.0);
                    vec3 screened = 1.0 - (1.0 - outgoing) * (1.0 - blurred);
                    composed.rgb = mix(outgoing, screened, clamp(uSourceSoft.y, 0.0, 1.0));
                }
                if (uTransMode != 0) {
                    vec2 holdUv = clamp((vTexSamplingCoord - 0.5) / max(uHoldZoom, 0.01) + 0.5, 0.0, 1.0);
                    vec4 hold = texture2D(uHoldSampler, holdUv);
                    if (uTransMode == 13) {
                        // Source-defined Beauty T1 radial iris. The first half
                        // grows a green aperture over the outgoing take; the second
                        // half reveals the incoming take through the same declared centre.
                        float p = clamp(uTransParam, 0.0, 1.0);
                        vec2 center = uTransGeometry.xy;
                        float aspect = max(uTransGeometry.z, 0.001);
                        vec2 delta = (topDownUv - center) * vec2(aspect, 1.0);
                        float distanceToCenter = length(delta);
                        vec2 corner = max(center, 1.0 - center) * vec2(aspect, 1.0);
                        float farRadius = length(corner) + 0.002;
                        if (p < 0.52) {
                            float z = smoothstep(0.0, 0.52, p);
                            float radius = z * farRadius;
                            float darkRadius = radius + z * (21.0 / 1280.0);
                            composed = incoming;
                            if (distanceToCenter <= darkRadius) composed.rgb = uTransColor1.rgb;
                            if (distanceToCenter <= radius) composed.rgb = uTransColor0.rgb;
                            float innerRim = 1.0 - smoothstep(0.001, 0.004, abs(distanceToCenter - radius));
                            composed.rgb = mix(composed.rgb, uTransColor2.rgb, innerRim * step(0.001, radius));
                        } else {
                            float z = smoothstep(0.52, 1.0, p);
                            float radius = z * farRadius;
                            composed = distanceToCenter <= radius ? incoming : vec4(uTransColor0.rgb, incoming.a);
                            float rim = 1.0 - smoothstep(0.001, 0.003, abs(distanceToCenter - radius));
                            composed.rgb = mix(composed.rgb, uTransColor2.rgb, rim * step(0.001, radius));
                        }
                    } else if (uTransMode == 14) {
                        // Source-defined T1 UI push: full-frame diagonal push with
                        // the plan's 42 px slanted edge and 3 px accent rail.
                        float q = clamp(uTransParam, 0.0, 1.0);
                        float x = 1.0 + 44.0 / 720.0 - (1.0 + 88.0 / 720.0) * q;
                        float edge = x + uTransGeometry.x - 2.0 * uTransGeometry.x * topDownUv.y;
                        composed = topDownUv.x >= edge ? incoming : hold;
                        float rail = 1.0 - smoothstep(uTransGeometry.y, uTransGeometry.y + 0.002, abs(topDownUv.x - edge));
                        composed.rgb = mix(composed.rgb, uTransColor0.rgb, rail);
                    } else if (uTransMode == 15) {
                        // T1 split-slide: the upper and lower incoming panels travel
                        // from opposite horizontal edges and settle into one full frame.
                        float q = clamp(uTransParam, 0.0, 1.0);
                        float offset = 1.0 - q;
                        vec2 panelUv = topDownUv;
                        panelUv.x += topDownUv.y < 0.5 ? offset : -offset;
                        bool panelVisible = panelUv.x >= 0.0 && panelUv.x <= 1.0;
                        composed = panelVisible ? sampleScenePixel(panelUv) : hold;
                    } else if (uTransMode == 2) {
                        composed = mix(hold, incoming, clamp(uTransParam, 0.0, 1.0));
                    } else if (uTransMode == 3) {
                        float edgeX = uTransDiag.x + (uTransDiag.y - uTransDiag.x) * topDownUv.y;
                        composed = topDownUv.x <= edgeX ? incoming : hold;
                    } else if (uTransMode >= 4) {
                        float q = clamp(uTransParam, 0.0, 1.0);
                        vec2 p = topDownUv;
                        if (uTransMode == 4 || uTransMode == 11) {
                            float stripe = fract((p.x + p.y * 0.72) * 7.0);
                            float opening = q * 1.72;
                            bool reveal = stripe < opening;
                            vec4 slatBase = uHasHoldFrame == 1 ? hold : vec4(0.086, 0.102, 0.075, 1.0);
                            composed = reveal ? incoming : slatBase;
                            float radius = length(p - vec2(0.5, 0.5));
                            float ringRadius = uTransMode == 4 ? (0.10 + 0.10 * q) : (0.20 * (1.0 - q));
                            float theta = atan(p.y - 0.5, p.x - 0.5) + q * 6.2831853;
                            float tick = step(0.22, fract(theta * 2.2281692));
                            float ringBand = 1.0 - smoothstep(0.006, 0.018, abs(radius - ringRadius));
                            float ring = ringBand * tick;
                            composed.rgb = mix(composed.rgb, vec3(0.776, 0.969, 0.902), ring);
                            if (uTransMode == 4) {
                                float flash = smoothstep(0.86, 0.89, q) * (1.0 - smoothstep(0.96, 1.0, q));
                                composed.rgb = mix(composed.rgb, vec3(1.0), flash * 0.85);
                            } else {
                                float fade = smoothstep(0.84, 1.0, q);
                                composed.rgb = mix(composed.rgb, vec3(0.086, 0.102, 0.075), fade);
                            }
                        } else if (uTransMode == 5) {
                            composed = mix(hold, incoming, q);
                            float flash = 0.22 * (1.0 - abs(2.0 * q - 1.0));
                            composed.rgb = mix(composed.rgb, vec3(0.91, 0.44, 0.85), flash * 0.45);
                        } else if (uTransMode == 6) {
                            float edge = -0.18 + 1.36 * q + (0.5 - p.y) * 0.32;
                            float d = p.x - edge;
                            composed = d < 0.0 ? incoming : hold;
                            float rim = 1.0 - smoothstep(0.0, 0.012, abs(d));
                            composed.rgb = mix(composed.rgb, vec3(0.98, 0.92, 0.88), rim * 0.75);
                        } else if (uTransMode == 7) {
                            composed = mix(hold, incoming, q);
                            float veil = 0.28 * (1.0 - abs(2.0 * q - 1.0));
                            composed.rgb = mix(composed.rgb, vec3(1.0, 0.97, 0.93), veil);
                        } else if (uTransMode == 8) {
                            float distanceY = abs(p.y - 0.55);
                            float halfOpen = 0.56 * q;
                            composed = distanceY <= halfOpen ? incoming : hold;
                            float rim = 1.0 - smoothstep(0.0, 0.012, abs(distanceY - halfOpen));
                            composed.rgb = mix(composed.rgb, vec3(1.0), rim * 0.8);
                        } else if (uTransMode == 9) {
                            vec2 d = abs(p - vec2(0.5, 0.56));
                            float extent = 0.72 * q;
                            bool inside = d.x < extent && d.y < extent * 1.45;
                            composed = inside ? incoming : hold;
                        } else {
                            float edge = -0.35 + 1.7 * q + (0.5 - p.y) * 0.55;
                            composed = p.x < edge ? incoming : hold;
                            composed.rgb *= 1.0 - 0.32 * (1.0 - q);
                        }
                    } else {
                        int count = int(uTransParam + 0.5);
                        bool inside = false;
                        if (count >= 1 && pointInRect(topDownUv, uTransRect0)) inside = true;
                        if (count >= 2 && pointInRect(topDownUv, uTransRect1)) inside = true;
                        if (count >= 3 && pointInRect(topDownUv, uTransRect2)) inside = true;
                        if (count >= 4 && pointInRect(topDownUv, uTransRect3)) inside = true;
                        composed = inside ? incoming : hold;
                    }
                }
                if (uSourceMode == 7) {
                    if (uSourceFlash.w < 1.5) {
                        // Variant electric_light_streak+white_flash: three
                        // declared streaks and a separate white screen-flash curve.
                        float angle = uSourceFlashGeometry.x * 0.01745329252;
                        vec2 normal = vec2(-sin(angle), cos(angle));
                        float lineCoord = dot((topDownUv - vec2(0.5)) * vec2(1.0 / uFrameRatio, 1.0), normal);
                        float width = max(uSourceFlashColor.a, 0.001);
                        float streak = 0.0;
                        float count = uSourceFlashGeometry.y;
                        if (count > 0.5) streak += exp(-pow((lineCoord + 0.20) / width, 2.0));
                        if (count > 1.5) streak += exp(-pow(lineCoord / width, 2.0));
                        if (count > 2.5) streak += exp(-pow((lineCoord - 0.20) / width, 2.0));
                        float streakAlpha = clamp(uSourceFlash.x * streak, 0.0, 1.0);
                        vec3 streaked = 1.0 - (1.0 - composed.rgb) * (1.0 - uSourceFlashColor.rgb);
                        composed.rgb = mix(composed.rgb, streaked, streakAlpha);
                        composed.rgb = mix(composed.rgb, vec3(1.0), clamp(uSourceFlash.y, 0.0, 1.0));
                    } else {
                        // Variant red_blue_strobe_film_burn: pulse colors stay
                        // distinct and are selected at the profile's own peaks.
                        vec3 pulseColor = uSourceFlash.z <= uSourceFlashGeometry.x
                            ? uSourceFlashColor0.rgb
                            : (uSourceFlash.z <= uSourceFlashGeometry.y ? uSourceFlashColor1.rgb : uSourceFlashColor2.rgb);
                        float edgeDistance = min(min(topDownUv.x, 1.0 - topDownUv.x), min(topDownUv.y, 1.0 - topDownUv.y));
                        float blurRadius = max(uSourceFlashGeometry.w, 0.001);
                        float edgeBurn = 1.0 - smoothstep(blurRadius * 0.25, blurRadius, edgeDistance);
                        vec3 burned = 1.0 - (1.0 - composed.rgb) * (1.0 - pulseColor);
                        composed.rgb = mix(composed.rgb, burned, clamp(uSourceFlash.x, 0.0, 1.0));
                        burned = 1.0 - (1.0 - composed.rgb) * (1.0 - pulseColor);
                        composed.rgb = mix(composed.rgb, burned, clamp(uSourceFlash.x * edgeBurn, 0.0, 1.0));
                    }
                }
                if (uVeilColor.a > 0.0) {
                    composed.rgb = mix(composed.rgb, uVeilColor.rgb, clamp(uVeilColor.a, 0.0, 1.0));
                }
                if (uGlowColor.a > 0.0) {
                    float gx = (topDownUv.x - uGlowGeometry.x) / max(uGlowGeometry.z, 0.001);
                    float gy = (topDownUv.y - uGlowGeometry.y) / max(uGlowGeometry.w, 0.001);
                    float glow = clamp(uGlowColor.a * exp(-2.0 * (gx * gx + gy * gy)), 0.0, 1.0);
                    vec3 screened = 1.0 - (1.0 - composed.rgb) * (1.0 - uGlowColor.rgb);
                    composed.rgb = mix(composed.rgb, screened, glow);
                }
                if (uBlurOverlay.w > 0.0) {
                    vec4 duplicate = sampleCropped(
                        topDownUv, uMainCrop.x, uMainCrop.y,
                        uMainCrop.z * uBlurOverlay.x, uMainCrop.w, uMainPanY, uAspectScale
                    );
                    vec2 radius = uBlurOverlay.yz;
                    vec4 blurred = duplicate * 0.36;
                    blurred += sampleCropped(topDownUv + vec2(radius.x, 0.0), uMainCrop.x, uMainCrop.y,
                        uMainCrop.z * uBlurOverlay.x, uMainCrop.w, uMainPanY, uAspectScale) * 0.16;
                    blurred += sampleCropped(topDownUv - vec2(radius.x, 0.0), uMainCrop.x, uMainCrop.y,
                        uMainCrop.z * uBlurOverlay.x, uMainCrop.w, uMainPanY, uAspectScale) * 0.16;
                    blurred += sampleCropped(topDownUv + vec2(0.0, radius.y), uMainCrop.x, uMainCrop.y,
                        uMainCrop.z * uBlurOverlay.x, uMainCrop.w, uMainPanY, uAspectScale) * 0.16;
                    blurred += sampleCropped(topDownUv - vec2(0.0, radius.y), uMainCrop.x, uMainCrop.y,
                        uMainCrop.z * uBlurOverlay.x, uMainCrop.w, uMainPanY, uAspectScale) * 0.16;
                    composed.rgb = mix(composed.rgb, blurred.rgb, clamp(uBlurOverlay.w, 0.0, 1.0));
                }
                if (uScrim.w > 0.0) {
                    float sy = (topDownUv.y - uScrim.x) / max(uScrim.y, 0.001);
                    composed.rgb *= 1.0 - uScrim.z * uScrim.w * exp(-sy * sy);
                }
                gl_FragColor = finalizeColorGrading(composed, topDownUv);
            }
        """
    }
}
