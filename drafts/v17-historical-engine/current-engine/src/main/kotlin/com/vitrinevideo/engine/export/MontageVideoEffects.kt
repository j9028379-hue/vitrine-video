package com.vitrinevideo.engine.export

import androidx.annotation.OptIn
import androidx.media3.common.Effect
import androidx.media3.common.util.UnstableApi
import com.vitrinevideo.engine.graphics.MontageStills
import com.vitrinevideo.engine.graphics.VitrineBitmapTextOverlay
import com.vitrinevideo.engine.graphics.VitrineDeclarativeFinalOverlay
import com.vitrinevideo.engine.interpreter.MontageLook
import com.vitrinevideo.engine.interpreter.RenderPlan
import com.vitrinevideo.engine.video.MontageFrames
import com.vitrinevideo.engine.video.VitrineMontageLookGlEffect
import com.vitrinevideo.engine.video.VitrineMontagePrepareGlEffect
import com.vitrinevideo.engine.video.VitrineSceneGlEffect
import com.vitrinevideo.engine.video.VitrineWhipGlEffect
import java.io.File

/** Picture chain of a montage, in its fixed order; [texts] receive the answers edited in the preview. */
@OptIn(UnstableApi::class)
class MontageVideoEffects private constructor(val effects: List<Effect>, val texts: List<VitrineBitmapTextOverlay>) {
    companion object {
        fun build(
            plan: RenderPlan,
            stills: MontageStills,
            responses: Map<String, String>,
            resourcesDir: File,
            temporalLayers: Effect?
        ): MontageVideoEffects {
            val texts = mutableListOf<VitrineBitmapTextOverlay>()
            fun text() = plan.textOverlay?.let { VitrineBitmapTextOverlay.createDynamicOverlay(plan, it, responses, resourcesDir) }
                ?.also { texts += it.first }
            val effects = buildList {
                if (plan.look == MontageLook.RESTAURATION_T3) add(VitrineMontagePrepareGlEffect(plan))
                add(VitrineSceneGlEffect(plan, stills))
                temporalLayers?.let { add(it) }
                if (MontageFrames.needsFinishedPicturePass(plan)) add(VitrineMontageLookGlEffect(plan, stills))
                text()?.let { add(it.second) }
                VitrineDeclarativeFinalOverlay.createEffect(plan)?.let { add(it) }
                // Reads its own copy of the texts: the arriving picture is drawn before its time.
                if (MontageFrames.whips(plan).isNotEmpty()) add(VitrineWhipGlEffect(plan, stills, text()?.first))
            }
            return MontageVideoEffects(effects, texts)
        }
    }
}
