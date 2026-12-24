package com.vitrinevideo.engine.rotation

import com.vitrinevideo.engine.capabilities.EngineCapabilities
import com.vitrinevideo.engine.form.TemplateFormSpec
import com.vitrinevideo.engine.interpreter.RenderPlan
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage
import com.vitrinevideo.engine.timeline.PreFlightValidator
import java.io.File
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import kotlin.math.floor
import kotlin.math.roundToInt

/** A normalized, hashed montage recipe extracted from one real package. */
data class MontageProfile(
    val montageProfileId: String,
    val sourceStyleTemplateId: String,
    val sourcePackageVersion: String,
    val sourceManifestHash: String,
    val sourcePlanHash: String,
    val sourcePlan: RenderPlan,
    val sourceForm: TemplateFormSpec,
    val sourcePackageDir: File,
    val requiredCapabilities: Set<String>,
    val referencedFieldKeys: Set<String>,
    val fingerprint: String,
    /** Engine-only recipe position; null for a verified package-native profile. */
    val recipePosition: Int? = null
)

data class CompatibilityReport(
    val targetTemplateId: String,
    val sourceStyleTemplateId: String,
    val montageProfileId: String,
    val adapterId: String,
    val compatible: Boolean,
    val reasons: List<String>,
    val omittedOptionalBlocks: List<String> = emptyList(),
    /** Exact semantic answer mapping used by the adapted plan; donor values are never copied. */
    val mappedFields: Map<String, String> = emptyMap(),
    /** Wire capabilities declared by the donor plan and checked against the engine registry. */
    val sourceCapabilities: List<String> = emptyList(),
    /** Target output contract retained after timeline normalization. */
    val targetContract: Map<String, Any> = emptyMap(),
    /** Fingerprint of the effective IR consumed by Media3, when adaptation completed. */
    val effectivePlanFingerprint: String? = null,
    /** Creative-only fingerprint; excludes shot/scene technical IDs and metadata names. */
    val creativeFingerprint: String? = null,
    /** Engine-only authored position; null for package-native and donor rows. */
    val recipePosition: Int? = null
) {
    val status: String get() = if (compatible) "COMPATIBLE" else "INCOMPATIBLE"
}

/**
 * A founder-approved internal recipe is source-controlled and versioned, but is not a visible
 * merchant format. It deliberately starts from a real target RenderPlan and applies authored
 * crop, motion and viewport trajectory changes while retaining target-owned structural timing,
 * transitions, effects and overlays. That makes it a real IR recipe rather than a package alias,
 * metadata-only duplicate, or list-order trick.
 */
data class InternalMontageRecipe(
    val recipeId: String,
    val version: String,
    val manifestPath: String,
    val creativeDirection: String,
    /** One of the authored engine-only positions; package-native slot 1 stays separate. */
    val position: Int
) {
    companion object {
        const val ID = "INTERNAL-V17-CREATIVE"
        const val VERSION = "1.0.0"
        const val MANIFEST_PATH = "rotation/internal-v17-creative-1.0.0.json"
        /** SHA-256 of the checked-in source-controlled manifest at [MANIFEST_PATH]. */
        const val MANIFEST_SHA256 = "a020f15d11dfa37275a654c59cb5c41c1966d7a0dac5749a9724d5f7a601f027"
        const val TOTAL_POSITION_COUNT = 12
        /** Slot 1 is the verified target-native RenderPlan; these are slots 2..12. */
        const val INTERNAL_POSITION_COUNT = TOTAL_POSITION_COUNT - 1
        const val INTERNAL_FIRST_POSITION = 2
        const val INTERNAL_LAST_POSITION = TOTAL_POSITION_COUNT
        const val CREATIVE_DIRECTION = "four-scene diagonal rhythm with authored crop trajectories and target-owned cuts"

        fun fromTarget(target: LoadedTemplatePackage): MontageProfileDraft =
            fromTargetVariants(target).first()

        /**
         * Builds the eleven engine-only positions needed beside the target-native slot. Every
         * position starts from the same verified target RenderPlan and changes only authored
         * shot viewport/motion parameters; scene bounds, source ranges, transitions, effects,
         * overlays, captures and merchant answers remain target-owned.
         */
        fun fromTargetVariants(target: LoadedTemplatePackage): List<MontageProfileDraft> {
            require(target.renderPlan.scenes.size == 4) {
                "La recette interne exige exactement quatre scènes CameraX"
            }
            require(target.renderPlan.scenes.all { it.shots.isNotEmpty() }) {
                "La recette interne refuse une scène cible sans shot exécutable"
            }
            return (INTERNAL_FIRST_POSITION..INTERNAL_LAST_POSITION).map { position ->
                val plan = buildPlan(target.renderPlan, position)
                val canonical = "${ID}|${VERSION}|$position|${plan.templateId}|${plan.fps}|${plan.width}|${plan.height}|" +
                    "${plan.totalFrames}|${plan.scenes}|${plan.transitions}|${plan.textOverlay}|${plan.visualEffects}"
                MontageProfileDraft(
                    recipe = InternalMontageRecipe(ID, VERSION, MANIFEST_PATH, CREATIVE_DIRECTION, position),
                    plan = plan,
                    planHash = sha256(canonical.toByteArray()),
                    manifestHash = MANIFEST_SHA256,
                    sourceForm = target.formSpec,
                    sourcePackageDir = target.packageDir
                )
            }
        }

        private fun buildPlan(native: RenderPlan, position: Int): RenderPlan {
            require(position in INTERNAL_FIRST_POSITION..INTERNAL_LAST_POSITION)
            val variantIndex = position - INTERNAL_FIRST_POSITION
            val phaseOffset = variantIndex % 4
            val trajectoryFamily = variantIndex / 4
            val xDrift = listOf(-0.025, 0.0, 0.025)[trajectoryFamily]
            val yDrift = listOf(0.02, -0.015, 0.0)[trajectoryFamily]
            val centreXs = listOf(0.42, 0.58, 0.47, 0.55)
            val centreYs = listOf(0.44, 0.36, 0.62, 0.50)
            val zooms = listOf(1.04, 1.12, 1.08, 1.16)
            val scenes = native.scenes.mapIndexed { sceneIndex, scene ->
                val alteredShots = scene.shots.mapIndexed { shotIndex, shot ->
                    val phase = (sceneIndex + shotIndex + phaseOffset) % 4
                    val cx = (centreXs[phase] + xDrift * (if (shotIndex % 2 == 0) 1 else -1)).coerceIn(0.18, 0.82)
                    val cy = (centreYs[phase] + yDrift * (if (sceneIndex % 2 == 0) 1 else -1)).coerceIn(0.18, 0.82)
                    val zoom = (zooms[phase] + trajectoryFamily * 0.01).coerceAtMost(1.20)
                    val motion = when (phase) {
                        0 -> com.vitrinevideo.engine.interpreter.MotionSpec("zoom_in", 1.0, zoom, 0.0, 0.015, 0.0, -0.01)
                        1 -> com.vitrinevideo.engine.interpreter.MotionSpec("pan_h", zoom, zoom, -0.03, 0.03, 0.0, 0.0)
                        2 -> com.vitrinevideo.engine.interpreter.MotionSpec("diagonale", 1.02, zoom, -0.02, 0.025, 0.02, -0.02)
                        else -> com.vitrinevideo.engine.interpreter.MotionSpec("punch", 1.0, zoom, 0.0, 0.0, 0.0, 0.0)
                    }
                    shot.copy(
                        shotId = "${shot.shotId}__${ID.lowercase()}_v${position}_s${sceneIndex + 1}_p${shotIndex + 1}",
                        viewport = com.vitrinevideo.engine.interpreter.ViewportSpec(cx, cy, zoom),
                        motion = motion,
                        viewportKeyframes = listOf(
                            com.vitrinevideo.engine.interpreter.ViewportKeyframe(0.0, cx, cy),
                            com.vitrinevideo.engine.interpreter.ViewportKeyframe(
                                0.5 + trajectoryFamily * 0.04,
                                (cx + if (phase % 2 == 0) 0.03 else -0.03).coerceIn(0.0, 1.0),
                                (cy + if (phase % 2 == 0) -0.02 else 0.02).coerceIn(0.0, 1.0)
                            ),
                            com.vitrinevideo.engine.interpreter.ViewportKeyframe(1.0, cx, cy)
                        ),
                        maxZoom = zoom
                    )
                }
                // Do not invent a shot, move a target boundary, or create a transition. The
                // target RenderPlan owns all structural timing and the recipe only authors crop.
                scene.copy(shots = alteredShots)
            }
            return native.copy(
                templateId = ID,
                version = VERSION,
                statusLabel = "source_controlled_internal_recipe_position_$position",
                scenes = scenes,
                transitions = native.transitions,
                requiredCapabilities = native.requiredCapabilities + setOf(
                    com.vitrinevideo.engine.capabilities.CapabilityId.VIDEO_MOTION_CURVE,
                    com.vitrinevideo.engine.capabilities.CapabilityId.VIDEO_VIEWPORT_TRAJECTORY
                ),
                sourcePlanJson = "{\"recipe_id\":\"$ID\",\"version\":\"$VERSION\",\"position\":$position,\"manifest\":\"$MANIFEST_PATH\"}"
            )
        }

        private fun sha256(bytes: ByteArray): String =
            MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
    }
}

data class MontageProfileDraft(
    val recipe: InternalMontageRecipe,
    val plan: RenderPlan,
    val planHash: String,
    val manifestHash: String,
    val sourceForm: TemplateFormSpec,
    val sourcePackageDir: File
)

data class AdaptedMontageProfile(
    val targetTemplateId: String,
    val sourceStyleTemplateId: String,
    val montageProfileId: String,
    val adapterId: String,
    val adaptedPlan: RenderPlan,
    val compatibilityReport: CompatibilityReport,
    /** Hash of the effective target plan, not merely the donor package identity. */
    val effectivePlanFingerprint: String = EffectivePlanFingerprint.sha256(adaptedPlan, targetTemplateId),
    /** Semantic creative hash independent of technical shot/scene IDs. */
    val creativeFingerprint: String = CreativePlanFingerprint.sha256(adaptedPlan),
    /** Non-null only for an engine-only authored recipe position. */
    val recipePosition: Int? = null
)

/** Deterministic fingerprint of the effective IR consumed by Media3. */
internal object EffectivePlanFingerprint {
    fun sha256(plan: RenderPlan, targetTemplateId: String): String {
        val canonical = buildString {
            append(targetTemplateId).append('|').append(plan.version).append('|')
            append(plan.fps).append('|').append(plan.width).append('|').append(plan.height).append('|').append(plan.totalFrames)
            append("|color:").append(plan.colorMode).append(':').append(plan.colorGrading)
            append("|cut:").append(plan.cutMode)
            plan.frameStyleCuts.forEach { cut -> append("|frameStyle:").append(cut) }
            plan.scenes.forEach { scene ->
                append("|scene:").append(scene.id).append(':').append(scene.startFrame).append(':').append(scene.endFrameExcluded)
                    .append(':').append(scene.role).append(':').append(scene.raccordMode).append(':').append(scene.minCaptureDurationUs)
                scene.shots.forEach { shot -> append("|shot:").append(shot) }
            }
            plan.transitions.forEach { transition -> append("|transition:").append(transition) }
            plan.visualEffects.forEach { effect -> append("|effect:").append(effect) }
            plan.textOverlay?.let { overlay ->
                append("|overlay:").append(overlay.fontFamily).append(':').append(overlay.fontWeight)
                    .append(':').append(overlay.fontRelativePath).append(':').append(overlay.fontSha256)
                    .append(':').append(overlay.colorHex).append(':').append(overlay.alignment)
                    .append(':').append(overlay.absentPriceRule).append(':').append(overlay.defaultStyle)
                    .append(':').append(overlay.endSectionStyle).append(':').append(overlay.endSectionStartFrame)
                    .append(':').append(overlay.exportBand).append(':').append(overlay.relief).append(':').append(overlay.wave)
                overlay.extraFontPaths.toSortedMap().forEach { (key, value) -> append("|font:").append(key).append('=').append(value) }
                overlay.extraFontSha256s.toSortedMap().forEach { (key, value) -> append("|fontSha:").append(key).append('=').append(value) }
                overlay.fieldBindings.toSortedMap().forEach { (key, values) -> append('|').append(key).append('=').append(values) }
                overlay.maxLinesByField.toSortedMap().forEach { (key, value) -> append("|maxLines:").append(key).append('=').append(value) }
                overlay.windows.forEach { window -> append("|window:").append(window) }
                append("|fade:").append(overlay.fadeFrames).append(':').append(overlay.outlineColorHex).append(':').append(overlay.outlineWidthPx)
                    .append(':').append(overlay.shadowOffsetYPx).append(':').append(overlay.defaultTextY).append(':').append(overlay.accentColorHex)
                    .append(':').append(overlay.caseMode).append(':').append(overlay.strikethroughWidthPx).append(':').append(overlay.conditionOnlyIfNonEmpty)
                overlay.motionGroups.forEach { group -> append("|motion:").append(group) }
                overlay.decorations.forEach { decoration -> append("|decoration:").append(decoration) }
            }
            append("|audio:").append(plan.audioProfileId).append('|').append(plan.includeCaptureAudio)
            append("|capabilities:").append(plan.requiredCapabilities.map { it.wireName }.sorted())
            append("|unknownCapabilities:").append(plan.unknownCapabilities.sorted())
        }
        return MessageDigest.getInstance("SHA-256").digest(canonical.toByteArray()).joinToString("") { "%02x".format(it) }
    }
}

/**
 * Semantic creative fingerprint used for rotation distinctness. It deliberately excludes
 * targetTemplateId, template version, scene IDs, shot IDs, motif IDs and source metadata names;
 * it only hashes effective creative controls such as framing, motion, keyframes and transition
 * geometry. Renaming or reordering technical objects therefore cannot manufacture a new style.
 */
object CreativePlanFingerprint {
    fun sha256(plan: RenderPlan): String {
        val canonical = buildString {
            plan.scenes.forEachIndexed { sceneIndex, scene ->
                append("scene#").append(sceneIndex).append('|')
                scene.shots.forEachIndexed { shotIndex, shot ->
                    append("shot#").append(shotIndex).append('|')
                    append("viewport:").append(shot.viewport.cx).append(':').append(shot.viewport.cy).append(':').append(shot.viewport.zoom)
                    append("|motion:").append(shot.motion.type).append(':').append(shot.motion.startScale).append(':').append(shot.motion.endScale)
                        .append(':').append(shot.motion.startPanX).append(':').append(shot.motion.endPanX)
                        .append(':').append(shot.motion.startPanY).append(':').append(shot.motion.endPanY)
                        .append(':').append(shot.motion.startAngleDeg).append(':').append(shot.motion.endAngleDeg)
                        .append(':').append(shot.motion.easing)
                    append("|keyframes:")
                    shot.viewportKeyframes.forEach { keyframe ->
                        append(keyframe.progress).append(':').append(keyframe.cx).append(':').append(keyframe.cy).append(';')
                    }
                    append("|maxZoom:").append(shot.maxZoom)
                    shot.gridLayout?.let { grid ->
                        append("|grid:").append(grid.dividerPx).append(':').append(grid.backgroundColorHex)
                        grid.viewports.forEach { viewport -> append(':').append(viewport.cx).append(':').append(viewport.cy).append(':').append(viewport.zoom) }
                        grid.cellCuts.forEach { cut -> append("|cellCut:").append(cut.atFrame).append(':').append(cut.order) }
                    }
                }
            }
            plan.frameStyleCuts.forEach { cut ->
                append("|frameStyle:").append(cut.atFrame).append(':').append(cut.style).append(':').append(cut.zoom)
                cut.viewports.forEach { viewport -> append(':').append(viewport.cx).append(':').append(viewport.cy).append(':').append(viewport.zoom) }
            }
            plan.transitions.forEach { transition ->
                append("|transition:").append(transition.type.wireName).append(':').append(transition.direction)
                    .append(':').append(transition.slideWhip).append(':').append(transition.whipBlurPx)
                    .append(':').append(transition.geometryParameters).append(':').append(transition.primaryColorHex)
                    .append(':').append(transition.secondaryColorHex).append(':').append(transition.accentColorHex)
            }
            plan.visualEffects.forEach { effect ->
                append("|effect:").append(effect.operation).append(':').append(effect.kind.wireName)
                    .append(':').append(effect.startFrame).append(':').append(effect.endFrameExcluded)
                    .append(':').append(effect.zoom).append(':').append(effect.colorHex).append(':').append(effect.opacityKeyframes)
                    .append(':').append(effect.alphaKeyframes).append(':').append(effect.centerStart).append(':').append(effect.centerEnd)
                    .append(':').append(effect.radiusXY).append(':').append(effect.zoomCopy).append(':').append(effect.sigmaMaxPx)
                    .append(':').append(effect.centerY).append(':').append(effect.spreadY).append(':').append(effect.strength)
                    .append(':').append(effect.visibilityRampFrames).append(':').append(effect.stage.wireName)
            }
        }
        return MessageDigest.getInstance("SHA-256").digest(canonical.toByteArray()).joinToString("") { "%02x".format(it) }
    }
}

data class MontageCoverageReport(
    val targetTemplateId: String,
    val requiredDistinctProfiles: Int,
    val validProfiles: List<AdaptedMontageProfile>,
    val matrix: List<CompatibilityReport>,
    val status: String
) {
    val validProfileCount: Int get() = validProfiles.size

    fun toJson(): JSONObject = JSONObject().apply {
        put("status", status)
        put("code", if (status == "READY") "MONTAGE_ROTATION_12_COVERAGE_READY" else "MONTAGE_ROTATION_12_COVERAGE_BLOCKED")
        put("targetTemplateId", targetTemplateId)
        put("requiredDistinctProfiles", requiredDistinctProfiles)
        put("validProfileCount", validProfileCount)
        put("validProfiles", JSONArray().apply {
            validProfiles.forEach { profile ->
                put(JSONObject().apply {
                    put("montageProfileId", profile.montageProfileId)
                    put("sourceStyleTemplateId", profile.sourceStyleTemplateId)
                    put("adapterId", profile.adapterId)
                    profile.recipePosition?.let {
                        put("engineOnlyRecipeId", InternalMontageRecipe.ID)
                        put("recipePosition", it)
                    }
                    put("effectivePlanFingerprint", profile.effectivePlanFingerprint)
                    put("creativeFingerprint", profile.creativeFingerprint)
                })
            }
        })
        put("matrix", JSONArray().apply {
            matrix.forEach { row ->
                put(JSONObject().apply {
                    put("targetTemplateId", row.targetTemplateId)
                    put("sourceStyleTemplateId", row.sourceStyleTemplateId)
                    put("montageProfileId", row.montageProfileId)
                    put("adapterId", row.adapterId)
                    put("status", row.status)
                    put("compatible", row.compatible)
                    put("reasons", JSONArray(row.reasons))
                    put("omittedOptionalBlocks", JSONArray(row.omittedOptionalBlocks))
                    put("mappedFields", JSONObject(row.mappedFields))
                    put("sourceCapabilities", JSONArray(row.sourceCapabilities))
                    put("targetContract", JSONObject(row.targetContract))
                    row.recipePosition?.let {
                        put("engineOnlyRecipeId", InternalMontageRecipe.ID)
                        put("recipePosition", it)
                    }
                    row.effectivePlanFingerprint?.let { put("effectivePlanFingerprint", it) }
                    row.creativeFingerprint?.let { put("creativeFingerprint", it) }
                })
            }
        })
        put("options", JSONArray(listOf(
            "Ajouter ou publier des recettes de montage réelles distinctes et versionnées.",
            "Compléter les adaptateurs uniquement avec des capacités, scènes, réponses et assets déjà supportés.",
            "Maintenir le blocage tant que douze profils compatibles ne sont pas démontrés."
        )))
    }
}

class MontageRotationCoverageException(
    val coverage: MontageCoverageReport
) : IllegalStateException(
    "MONTAGE_ROTATION_12_COVERAGE_BLOCKED: ${coverage.targetTemplateId} possède " +
        "${coverage.validProfileCount}/${coverage.requiredDistinctProfiles} profils distincts prouvés"
) {
    val code: String = "MONTAGE_ROTATION_12_COVERAGE_BLOCKED"
}

/**
 * Indexes only plans that were extracted from verified package directories. Identical plan
 * hashes are intentionally deduplicated; a second package name never creates a fake style.
 */
class MontageProfileRegistry private constructor(
    val catalogueVersion: String,
    private val profilesBySource: List<MontageProfile>
) {
    val profiles: List<MontageProfile> get() = profilesBySource

    fun forSourceTemplate(templateId: String): List<MontageProfile> =
        profiles.filter { it.sourceStyleTemplateId == templateId }

    companion object {
        fun fromPackages(
            packages: Collection<LoadedTemplatePackage>,
            catalogueVersion: String = "mission-b-v17-montage-1",
            internalRecipe: MontageProfileDraft? = null,
            internalRecipes: Collection<MontageProfileDraft> = emptyList()
        ): MontageProfileRegistry {
            val seenPlanHashes = linkedSetOf<String>()
            val result = packages
                .sortedWith(compareBy<LoadedTemplatePackage> { it.templateId }.thenBy { it.version })
                .mapNotNull { pkg ->
                    val planFile = pkg.partitionFile
                    val planHash = if (planFile.isFile) PreFlightValidator.sha256File(planFile)
                    else sha256(pkg.renderPlan.sourcePlanJson.toByteArray())
                    if (!seenPlanHashes.add(planHash)) return@mapNotNull null
                    val manifestHash = if (pkg.manifestFile.isFile) PreFlightValidator.sha256File(pkg.manifestFile) else ""
                    val fieldKeys = referencedFieldKeys(pkg.renderPlan)
                    val fingerprint = sha256(
                        listOf(
                            pkg.templateId,
                            pkg.version,
                            manifestHash,
                            planHash,
                            pkg.renderPlan.requiredCapabilities.map { it.wireName }.sorted().joinToString(","),
                            fieldKeys.sorted().joinToString(",")
                        ).joinToString("\u001f").toByteArray()
                    )
                    MontageProfile(
                        montageProfileId = "montage_${pkg.templateId}_${planHash.take(20)}",
                        sourceStyleTemplateId = pkg.templateId,
                        sourcePackageVersion = pkg.version,
                        sourceManifestHash = manifestHash,
                        sourcePlanHash = planHash,
                        sourcePlan = pkg.renderPlan,
                        sourceForm = pkg.formSpec,
                        sourcePackageDir = pkg.packageDir,
                        requiredCapabilities = pkg.renderPlan.requiredCapabilities.map { it.wireName }.toSet() + pkg.renderPlan.unknownCapabilities,
                        referencedFieldKeys = fieldKeys,
                        fingerprint = fingerprint
                    )
                }
                .toMutableList()

            val internalDrafts = buildList {
                internalRecipe?.let(::add)
                addAll(internalRecipes)
            }
            internalDrafts.forEach { draft ->
                require(seenPlanHashes.add(draft.planHash)) {
                    "La recette interne est une copie exacte d'un plan source ou un doublon de position"
                }
                val fieldKeys = referencedFieldKeys(draft.plan)
                val fingerprint = sha256(
                    listOf(
                        draft.recipe.recipeId,
                        draft.recipe.version,
                        draft.recipe.position.toString(),
                        draft.manifestHash,
                        draft.planHash,
                        draft.plan.requiredCapabilities.map { it.wireName }.sorted().joinToString(","),
                        fieldKeys.sorted().joinToString(",")
                    ).joinToString("\u001f").toByteArray()
                )
                result += MontageProfile(
                    montageProfileId = "montage_${draft.recipe.recipeId.lowercase()}_v${draft.recipe.position}_${draft.planHash.take(20)}",
                    sourceStyleTemplateId = draft.recipe.recipeId,
                    sourcePackageVersion = draft.recipe.version,
                    sourceManifestHash = draft.manifestHash,
                    sourcePlanHash = draft.planHash,
                    sourcePlan = draft.plan,
                    sourceForm = draft.sourceForm,
                    sourcePackageDir = draft.sourcePackageDir,
                    requiredCapabilities = draft.plan.requiredCapabilities.map { it.wireName }.toSet() + draft.plan.unknownCapabilities,
                    referencedFieldKeys = fieldKeys,
                    fingerprint = fingerprint,
                    recipePosition = draft.recipe.position
                )
            }
            require(result.map { it.montageProfileId }.distinct().size == result.size) {
                "MontageProfileRegistry contient des IDs dupliqués"
            }
            require(result.map { it.fingerprint }.distinct().size == result.size) {
                "MontageProfileRegistry contient des empreintes de recettes dupliquées"
            }
            return MontageProfileRegistry(catalogueVersion, result)
        }

        private fun referencedFieldKeys(plan: RenderPlan): Set<String> = linkedSetOf<String>().apply {
            plan.textOverlay?.windows?.forEach { window ->
                add(window.fieldKey)
                window.templateLines.orEmpty().flatMap(::placeholderKeys).forEach(::add)
                window.whiteTextTemplate?.let { placeholderKeys(it).forEach(::add) }
                window.accentTextTemplate?.let { placeholderKeys(it).forEach(::add) }
            }
            plan.textOverlay?.fieldBindings?.values?.flatten()?.forEach(::add)
        }

        private fun placeholderKeys(text: String): List<String> =
            Regex("\\{([a-zA-Z0-9_]+)\\}").findAll(text).map { it.groupValues[1] }.toList()

        private fun sha256(bytes: ByteArray): String =
            MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
    }
}

/**
 * Adapts a real donor plan without importing donor answers or donor media. The conservative
 * policy deliberately rejects an unproven recipe instead of inventing a missing scene/effect.
 */
object UniversalMontageAdapter {
    const val ADAPTER_VERSION = "semantic-answer-v1"

    fun adapt(
        targetTemplateId: String,
        targetPackage: LoadedTemplatePackage,
        targetResponses: Map<String, String>,
        source: MontageProfile,
        nativeCapabilities: Set<com.vitrinevideo.engine.capabilities.CapabilityId> = EngineCapabilities.supported
    ): AdaptedMontageProfile {
        val adapterId = "adapter_${ADAPTER_VERSION}_${source.sourcePlanHash.take(12)}_${targetTemplateId.hashCode().toUInt().toString(16)}"
        val reasons = mutableListOf<String>()
        val omitted = mutableListOf<String>()
        val targetForm = targetPackage.formSpec
        val targetSemantic = SemanticAnswerMapper.map(targetTemplateId, targetForm, targetResponses)
        if (source.sourceStyleTemplateId == targetPackage.templateId) {
            reasons += "source package is the target package; native plan is reserved for slot 1"
        }
        val missingCapabilities = source.sourcePlan.requiredCapabilities - nativeCapabilities
        if (missingCapabilities.isNotEmpty() || source.sourcePlan.unknownCapabilities.isNotEmpty()) {
            reasons += "unsupported capabilities: " +
                (missingCapabilities.map { it.wireName } + source.sourcePlan.unknownCapabilities).sorted().joinToString(",")
        }
        // FPS, canvas dimensions, duration and scene bounds are normalized below. They are
        // differences to report, never automatic incompatibility reasons. Rejecting them here
        // would make every genuinely reusable donor unavailable to targets with another native
        // timeline, which is precisely what the universal adapter is designed to solve.
        val normalizationDiffers = source.sourcePlan.fps != targetPackage.renderPlan.fps ||
            source.sourcePlan.width != targetPackage.renderPlan.width ||
            source.sourcePlan.height != targetPackage.renderPlan.height ||
            source.sourcePlan.totalFrames != targetPackage.renderPlan.totalFrames
        val sourceSceneIds = source.sourcePlan.scenes.map { it.id }
        val targetSceneIds = targetPackage.renderPlan.scenes.map { it.id }
        if (source.sourcePlan.scenes.size != 4 || targetSceneIds.size != 4) {
            reasons += "the current CameraX contract requires exactly four scenes"
        }
        if (source.sourcePlan.scenes.any { it.shots.isEmpty() }) {
            reasons += "source scene has no executable shots"
        }
        if (targetPackage.renderPlan.scenes.any { it.shots.isEmpty() }) {
            reasons += "target scene has no executable shots"
        }
        // Scene identity belongs to the target capture session. A donor contributes its
        // timing/cut structure by ordinal, never its rushes or scene answers.
        if (sourceSceneIds.size == targetSceneIds.size) {
            val sourceRoles = source.sourcePlan.scenes.map { it.role }
            val targetRoles = targetPackage.renderPlan.scenes.map { it.role }
            if (sourceRoles != targetRoles) omitted += "donor_scene_labels"
        } else {
            reasons += "source scene count $sourceSceneIds cannot map to target scenes $targetSceneIds"
        }
        reasons += declaredAssetCompatibilityReasons(source)

        val mappedFieldKeys = mutableMapOf<String, String>()
        for (question in source.sourceForm.questions) {
            val targetKey = when {
                question.key in targetForm.keys() -> question.key
                else -> targetSemantic.key(SemanticAnswerMapper.roleFor(question.key, question.prompt).orEmpty())
            }
            if (targetKey != null) {
                mappedFieldKeys[question.key] = targetKey
            }
            // A donor-only field is deliberately left unmapped. Its dependent optional
            // overlay is removed below; the adapter never imports a donor answer or invents a
            // target value, even when that field was required by the donor form.
        }

        val adaptedOverlay = source.sourcePlan.textOverlay?.let { overlay ->
            val windows = overlay.windows.mapNotNull { window ->
                val referenced = linkedSetOf<String>().apply {
                    add(window.fieldKey)
                    window.templateLines.orEmpty().flatMap { line ->
                        Regex("\\{([a-zA-Z0-9_]+)\\}").findAll(line).map { it.groupValues[1] }.toList()
                    }.forEach(::add)
                    window.whiteTextTemplate?.let { text ->
                        Regex("\\{([a-zA-Z0-9_]+)\\}").findAll(text).map { it.groupValues[1] }.forEach(::add)
                    }
                    window.accentTextTemplate?.let { text ->
                        Regex("\\{([a-zA-Z0-9_]+)\\}").findAll(text).map { it.groupValues[1] }.forEach(::add)
                    }
                }
                val missing = referenced.filter { key ->
                    (key in source.sourceForm.keys() && key !in mappedFieldKeys) ||
                        (key !in source.sourceForm.keys() && key !in targetForm.keys())
                }
                if (missing.isNotEmpty()) {
                    omitted += "${window.fieldKey}:${missing.joinToString(",")}"
                    return@mapNotNull null
                }
                val newField = mappedFieldKeys[window.fieldKey] ?: window.fieldKey
                window.copy(
                    fieldKey = newField,
                    templateLines = window.templateLines?.map { replacePlaceholders(it, mappedFieldKeys) },
                    whiteTextTemplate = window.whiteTextTemplate?.let { replacePlaceholders(it, mappedFieldKeys) },
                    accentTextTemplate = window.accentTextTemplate?.let { replacePlaceholders(it, mappedFieldKeys) }
                )
            }
            val fieldBindings = overlay.fieldBindings.mapNotNull { (key, values) ->
                val mappedKey = mappedFieldKeys[key] ?: key.takeIf { it in targetForm.keys() } ?: return@mapNotNull null
                val mappedValues = values.mapNotNull { value ->
                    mappedFieldKeys[value] ?: value.takeIf { it in targetForm.keys() }
                }.distinct()
                if (mappedValues.isEmpty()) null else mappedKey to mappedValues
            }.toMap()
            overlay.copy(
                windows = windows,
                fieldBindings = fieldBindings
            )
        }

        // An internal position is the target's own plan with another framing. Its texts, fonts,
        // cuts, speeds and transitions are kept exactly: only a real donor needs translation.
        val ownRecipe = source.recipePosition != null
        if (ownRecipe) omitted.clear()
        val targetOverlay = if (ownRecipe) targetPackage.renderPlan.textOverlay else adaptedOverlay?.let { overlay ->
            remapOverlayFonts(overlay, targetPackage)
                ?: run {
                    // A donor overlay is optional only when its target package can supply a
                    // real font. No fallback font is synthesized by the adapter.
                    reasons += "text overlay has no verified target font asset"
                    omitted += "text_overlay_no_target_font"
                    null
                }
        }
        if (normalizationDiffers) omitted += "source_timeline_normalized_to_target_contract"
        val adaptedPlan = if (ownRecipe) source.sourcePlan.copy(
            // Same identity as the native slot, so template-specific voice handling still applies.
            templateId = targetPackage.renderPlan.templateId,
            version = targetPackage.renderPlan.version,
            textOverlay = targetOverlay
        ) else rebindPlanToTarget(
            sourcePlan = source.sourcePlan,
            targetPlan = targetPackage.renderPlan,
            targetTemplateId = targetTemplateId,
            overlay = targetOverlay
        )
        val compatible = reasons.isEmpty()
        val effectiveFingerprint = EffectivePlanFingerprint.sha256(adaptedPlan, targetTemplateId)
        val report = CompatibilityReport(
            targetTemplateId = targetTemplateId,
            sourceStyleTemplateId = source.sourceStyleTemplateId,
            montageProfileId = source.montageProfileId,
            adapterId = adapterId,
            compatible = compatible,
            reasons = reasons.distinct(),
            omittedOptionalBlocks = omitted.distinct(),
            mappedFields = mappedFieldKeys.toSortedMap(),
            sourceCapabilities = (source.sourcePlan.requiredCapabilities.map { it.wireName } + source.sourcePlan.unknownCapabilities).distinct().sorted(),
            targetContract = mapOf(
                "fps" to targetPackage.renderPlan.fps,
                "width" to targetPackage.renderPlan.width,
                "height" to targetPackage.renderPlan.height,
                "totalFrames" to targetPackage.renderPlan.totalFrames,
                "sceneIds" to targetSceneIds,
                "sceneCount" to targetSceneIds.size
            ),
            effectivePlanFingerprint = effectiveFingerprint,
            creativeFingerprint = CreativePlanFingerprint.sha256(adaptedPlan),
            recipePosition = source.recipePosition
        )
        return AdaptedMontageProfile(
            targetTemplateId = targetTemplateId,
            sourceStyleTemplateId = source.sourceStyleTemplateId,
            montageProfileId = source.montageProfileId,
            adapterId = adapterId,
            adaptedPlan = adaptedPlan,
            compatibilityReport = report,
            effectivePlanFingerprint = effectiveFingerprint,
            creativeFingerprint = CreativePlanFingerprint.sha256(adaptedPlan),
            recipePosition = source.recipePosition
        )
    }

    private fun rebindPlanToTarget(
        sourcePlan: RenderPlan,
        targetPlan: RenderPlan,
        targetTemplateId: String,
        overlay: com.vitrinevideo.engine.interpreter.TextOverlaySpec?
    ): RenderPlan {
        // A donor with another scene cardinality is inspectable in the pair matrix, but can
        // never be scheduled. Four ordinal CameraX scenes are a hard boundary of the target.
        if (sourcePlan.scenes.size != targetPlan.scenes.size) {
            return targetPlan.copy(
                templateId = targetTemplateId,
                textOverlay = overlay,
                sourcePlanJson = sourcePlan.sourcePlanJson,
                audioProfileId = targetPlan.audioProfileId,
                includeCaptureAudio = targetPlan.includeCaptureAudio
            )
        }

        val targetScenes = targetPlan.scenes
        val sourceTotal = sourcePlan.totalFrames.coerceAtLeast(1)
        val targetTotal = targetPlan.totalFrames.coerceAtLeast(1)
        fun absoluteFrame(frame: Int): Int =
            (frame.toDouble() * targetTotal.toDouble() / sourceTotal.toDouble())
                .roundToInt().coerceIn(0, targetTotal - 1)
        fun absoluteEnd(frame: Int): Int =
            (frame.toDouble() * targetTotal.toDouble() / sourceTotal.toDouble())
                .roundToInt().coerceIn(1, targetTotal)

        val scenes = sourcePlan.scenes.mapIndexed { index, sourceScene ->
            val targetScene = targetScenes[index]
            val sourceDuration = (sourceScene.endFrameExcluded - sourceScene.startFrame).coerceAtLeast(1)
            val targetDuration = (targetScene.endFrameExcluded - targetScene.startFrame).coerceAtLeast(1)
            val sourceCaptureLimit = sourceScene.shots
                .maxOfOrNull { it.requiredSourceOutFrameExclusive() }
                ?.coerceAtLeast(1) ?: sourceDuration
            val targetCaptureLimit = targetScene.shots
                .maxOfOrNull { it.requiredSourceOutFrameExclusive() }
                ?.coerceAtLeast(1) ?: targetDuration
            val shots = sourceScene.shots.sortedBy { it.outStartFrame }.mapIndexed { shotIndex, shot ->
                val sourceLocalStart = (shot.outStartFrame - sourceScene.startFrame)
                    .coerceIn(0, sourceDuration - 1)
                val sourceLocalEnd = (shot.outEndFrameExcluded - sourceScene.startFrame)
                    .coerceIn(sourceLocalStart + 1, sourceDuration)
                val outStart = targetScene.startFrame +
                    (sourceLocalStart.toDouble() * targetDuration / sourceDuration)
                        .roundToInt().coerceIn(0, targetDuration - 1)
                val outEnd = targetScene.startFrame +
                    (sourceLocalEnd.toDouble() * targetDuration / sourceDuration)
                        // Scene-local bounds: outStart is absolute and overflowed from scene 2 on.
                        .roundToInt().coerceIn(outStart - targetScene.startFrame + 1, targetDuration)
                val sourceIn = (shot.sourceInFrame.toDouble() * targetCaptureLimit / sourceCaptureLimit)
                    .floorToInt().coerceAtLeast(0)
                val sourceOut = (shot.sourceOutFrame.toDouble() * targetCaptureLimit / sourceCaptureLimit)
                    .let { kotlin.math.ceil(it).toInt() }
                    .coerceIn(sourceIn + 1, targetCaptureLimit)
                val outputFrames = (outEnd - outStart).coerceAtLeast(1)
                val availableFrames = (sourceOut - sourceIn).coerceAtLeast(1)
                val maxPlaybackSpeed = if (outputFrames <= 1) shot.playbackSpeed else
                    ((availableFrames - 1).toDouble() / (outputFrames - 1).toDouble()).coerceAtLeast(0.000001)
                val playbackSpeed = shot.playbackSpeed.coerceAtMost(maxPlaybackSpeed).coerceAtLeast(0.000001)
                val requiredOut = sourceIn +
                    kotlin.math.floor((outputFrames - 1) * playbackSpeed).toInt() + 1
                val safeOut = requiredOut.coerceIn(sourceIn + 1, targetCaptureLimit)
                val localGrid = shot.gridLayout?.let { grid ->
                    grid.copy(cellCuts = grid.cellCuts.map { cut ->
                        cut.copy(atFrame = absoluteFrame(cut.atFrame))
                    })
                }
                shot.copy(
                    shotId = "${shot.shotId}__normalized_${targetTemplateId.lowercase()}_s${index + 1}_p${shotIndex + 1}",
                    sceneId = targetScene.id,
                    sourceInFrame = sourceIn,
                    sourceOutFrame = safeOut,
                    outStartFrame = outStart,
                    outEndFrameExcluded = outEnd,
                    freezeTailFrames = (shot.freezeTailFrames.toDouble() * targetTotal / sourceTotal)
                        .roundToInt().coerceAtLeast(0),
                    playbackSpeed = playbackSpeed,
                    gridLayout = localGrid
                )
            }
            targetScene.copy(
                // The target owns scene identity, role, duration and capture minimum. The donor
                // supplies only the normalized rhythm and executable shot/effect structure.
                shots = shots
            )
        }

        val transitions = sourcePlan.transitions.mapNotNull { transition ->
            val start = absoluteFrame(transition.startFrame)
            val end = absoluteEnd(transition.startFrame + transition.durationFrames)
            val duration = (end - start).coerceIn(1, targetTotal - start)
            transition.copy(
                startFrame = start,
                durationFrames = duration,
                sourceDurationFrames = transition.sourceDurationFrames.takeIf { it > 0 }
                    ?.let { (it.toDouble() * targetTotal / sourceTotal).roundToInt().coerceAtLeast(1) }
                    ?: 0,
                sourceFramesInclusive = transition.sourceFramesInclusive.map(::absoluteFrame)
            )
        }
        val visualEffects = sourcePlan.visualEffects.mapNotNull { effect ->
            val start = absoluteFrame(effect.startFrame)
            val end = absoluteEnd(effect.endFrameExcluded).coerceAtLeast(start + 1)
            if (start >= targetTotal || start >= end) null else effect.copy(
                startFrame = start,
                endFrameExcluded = end.coerceAtMost(targetTotal),
                opacityKeyframes = effect.opacityKeyframes.map { it.copy(frame = absoluteFrame(it.frame)) },
                alphaKeyframes = effect.alphaKeyframes.map { it.copy(frame = absoluteFrame(it.frame)) }
            )
        }
        val frameStyleCuts = sourcePlan.frameStyleCuts.map { cut ->
            cut.copy(atFrame = absoluteFrame(cut.atFrame))
        }

        return sourcePlan.copy(
            templateId = targetTemplateId,
            version = targetPlan.version,
            fps = targetPlan.fps,
            width = targetPlan.width,
            height = targetPlan.height,
            totalFrames = targetPlan.totalFrames,
            scenes = scenes,
            transitions = transitions,
            textOverlay = normalizeOverlay(overlay, sourcePlan, targetPlan),
            colorMode = targetPlan.colorMode,
            colorGrading = targetPlan.colorGrading,
            audioProfileId = targetPlan.audioProfileId,
            requiredCapabilities = sourcePlan.requiredCapabilities,
            unknownCapabilities = sourcePlan.unknownCapabilities,
            frameStyleCuts = frameStyleCuts,
            visualEffects = visualEffects,
            includeCaptureAudio = targetPlan.includeCaptureAudio,
            sourcePlanJson = sourcePlan.sourcePlanJson
        )
    }

    private fun normalizeOverlay(
        overlay: com.vitrinevideo.engine.interpreter.TextOverlaySpec?,
        sourcePlan: RenderPlan,
        targetPlan: RenderPlan
    ): com.vitrinevideo.engine.interpreter.TextOverlaySpec? {
        if (overlay == null) return null
        val sx = targetPlan.width.toDouble() / sourcePlan.width.coerceAtLeast(1).toDouble()
        val sy = targetPlan.height.toDouble() / sourcePlan.height.coerceAtLeast(1).toDouble()
        val st = targetPlan.totalFrames.toDouble() / sourcePlan.totalFrames.coerceAtLeast(1).toDouble()
        fun frame(value: Int): Int = (value * st).roundToInt().coerceIn(0, targetPlan.totalFrames)
        fun style(style: com.vitrinevideo.engine.interpreter.TextStyleSpec): com.vitrinevideo.engine.interpreter.TextStyleSpec =
            style.copy(
                fontSizePx = style.fontSizePx * sy,
                maxWidthPx = style.maxWidthPx * sx,
                lineSpacingPx = style.lineSpacingPx * sy,
                twoLineBaseY = style.twoLineBaseY * sy,
                singleLineBaseY = style.singleLineBaseY * sy,
                emRefPx = style.emRefPx * sy
            )
        fun window(window: com.vitrinevideo.engine.interpreter.TextWindowSpec): com.vitrinevideo.engine.interpreter.TextWindowSpec =
            window.copy(
                startFrame = frame(window.startFrame),
                endFrameExcluded = frame(window.endFrameExcluded).coerceAtLeast(frame(window.startFrame) + 1),
                customY = window.customY?.times(sy),
                centerX = window.centerX?.times(sx),
                maxHeightPx = window.maxHeightPx?.times(sy),
                leftXPx = window.leftXPx?.times(sx),
                overrideStyle = window.overrideStyle?.let(::style),
                beforePriceFontPx = window.beforePriceFontPx?.times(sy),
                afterPriceFontPx = window.afterPriceFontPx?.times(sy),
                variantStartFrames = window.variantStartFrames.mapValues { (_, value) -> frame(value) },
                variantEndFrames = window.variantEndFrames.mapValues { (_, value) -> frame(value) },
                conditionFontPx = window.conditionFontPx?.times(sy),
                priceCurrencySizePx = window.priceCurrencySizePx?.times(sy),
                priceCurrencyGapPx = window.priceCurrencyGapPx * sx
            )
        val wave = overlay.wave?.let { waveSpec ->
            waveSpec.copy(
                keyframes = waveSpec.keyframes.map { key ->
                    key.copy(ageRefFrames = key.ageRefFrames * st, dxPx = key.dxPx * sx, dyPx = key.dyPx * sy)
                },
                charIntervalRefFrames = waveSpec.charIntervalRefFrames * st,
                linePauseRefFrames = waveSpec.linePauseRefFrames * st
            )
        }
        val groups = overlay.motionGroups.map { group ->
            group.copy(
                startFrame = frame(group.startFrame),
                revealEndFrame = frame(group.revealEndFrame),
                endFrameExcluded = frame(group.endFrameExcluded).coerceAtLeast(frame(group.startFrame) + 1),
                holdThroughFrame = group.holdThroughFrame?.let(::frame),
                risePx = group.risePx * sy,
                priceRisePx = group.priceRisePx * sy,
                scrimTop = group.scrimTop * sy,
                scrimBottom = group.scrimBottom * sy
            )
        }
        val decorations = overlay.decorations.map { decoration ->
            decoration.copy(
                startFrame = frame(decoration.startFrame),
                endFrameExcluded = frame(decoration.endFrameExcluded).coerceAtLeast(frame(decoration.startFrame) + 1),
                xPx = decoration.xPx * sx,
                yPx = decoration.yPx * sy,
                widthPx = decoration.widthPx * sx,
                heightPx = decoration.heightPx * sy,
                cornerRadiusPx = decoration.cornerRadiusPx * sx,
                colorSwitchFrame = decoration.colorSwitchFrame?.let(::frame)
            )
        }
        return overlay.copy(
            defaultStyle = style(overlay.defaultStyle),
            endSectionStyle = overlay.endSectionStyle?.let(::style),
            endSectionStartFrame = overlay.endSectionStartFrame?.let(::frame),
            exportBand = overlay.exportBand.copy(
                topPx = (overlay.exportBand.topPx * sy).roundToInt(),
                heightPx = (overlay.exportBand.heightPx * sy).roundToInt()
            ),
            relief = overlay.relief.copy(
                shadowDxPx = overlay.relief.shadowDxPx * sx,
                shadowDyPx = overlay.relief.shadowDyPx * sy,
                shadowBlurPx = overlay.relief.shadowBlurPx * sy,
                strokeWidthPx = overlay.relief.strokeWidthPx * sx
            ),
            wave = wave,
            windows = overlay.windows.map(::window),
            motionGroups = groups,
            decorations = decorations
        )
    }

    private fun Double.floorToInt(): Int = kotlin.math.floor(this).toInt()

    private fun remapOverlayFonts(
        overlay: com.vitrinevideo.engine.interpreter.TextOverlaySpec,
        targetPackage: LoadedTemplatePackage
    ): com.vitrinevideo.engine.interpreter.TextOverlaySpec? {
        val targetFontFiles = targetPackage.packageDir.walkTopDown()
            .filter { it.isFile && it.extension.lowercase() in setOf("ttf", "otf", "woff", "woff2") }
            .sortedBy { it.relativeTo(targetPackage.packageDir).invariantSeparatorsPath }
            .toList()
        if (targetFontFiles.isEmpty()) return null
        val preferredPaths = buildList {
            targetPackage.renderPlan.textOverlay?.fontRelativePath?.let(::add)
            targetPackage.renderPlan.textOverlay?.extraFontPaths?.values?.forEach(::add)
        }
        fun resolved(path: String): File? = runCatching {
            targetPackage.resolvePackageRelative(path).takeIf { it.isFile }
        }.getOrNull()
        val preferred = preferredPaths.asSequence().mapNotNull { resolved(it) }.firstOrNull()
            ?: targetFontFiles.first()
        fun findTarget(path: String): Pair<String, String>? {
            if (path.isBlank() || File(path).isAbsolute || path.split('/').any { it == ".." }) return null
            val exact = resolved(path)
            val sameName = targetFontFiles.firstOrNull { it.name == File(path).name }
            val file = exact ?: sameName ?: preferred
            val relative = file.relativeTo(targetPackage.packageDir).invariantSeparatorsPath
            return relative to PreFlightValidator.sha256File(file)
        }
        fun path(path: String?): Pair<String, String>? = path?.let(::findTarget)
        val main = findTarget(overlay.fontRelativePath) ?: return null
        val extra = overlay.extraFontPaths.mapNotNull { (role, value) ->
            findTarget(value)?.let { role to it }
        }.toMap()
        return overlay.copy(
            fontRelativePath = main.first,
            fontSha256 = main.second,
            extraFontPaths = extra.mapValues { it.value.first },
            extraFontSha256s = extra.mapValues { it.value.second },
            windows = overlay.windows.map { window ->
                val windowFont = path(window.fontRelativePath)
                val fallbackFont = path(window.fallbackFontRelativePath)
                val currencyFont = path(window.priceCurrencyFontRelativePath)
                window.copy(
                    fontRelativePath = windowFont?.first,
                    fontSha256 = windowFont?.second,
                    fallbackFontRelativePath = fallbackFont?.first,
                    priceCurrencyFontRelativePath = currencyFont?.first
                )
            }
        )
    }

    private fun declaredAssetCompatibilityReasons(
        source: MontageProfile
    ): List<String> {
        val overlay = source.sourcePlan.textOverlay ?: return emptyList()
        val paths = linkedSetOf<String>()
        overlay.fontRelativePath.takeIf { it.isNotBlank() }?.let(paths::add)
        overlay.extraFontPaths.values.filter { it.isNotBlank() }.forEach(paths::add)
        overlay.windows.forEach { window ->
            listOf(window.fontRelativePath, window.fallbackFontRelativePath, window.priceCurrencyFontRelativePath)
                .filterNotNull().filter { it.isNotBlank() }.forEach(paths::add)
        }
        return paths.filter { path ->
            File(path).isAbsolute || path.split('/').any { it == ".." }
        }.map { path -> "declared font asset path is unsafe: $path" }
    }

    private fun replacePlaceholders(text: String, mapped: Map<String, String>): String =
        Regex("\\{([a-zA-Z0-9_]+)\\}").replace(text) { match ->
            "{${mapped[match.groupValues[1]] ?: match.groupValues[1]}}"
        }
}

class TemplateMontageCompatibilityRegistry(
    private val profileRegistry: MontageProfileRegistry,
    private val requiredDistinctProfiles: Int = 12
) {
    val catalogueVersion: String get() = profileRegistry.catalogueVersion
    fun evaluate(
        targetTemplateId: String,
        targetPackage: LoadedTemplatePackage,
        responses: Map<String, String>
    ): MontageCoverageReport {
        val nativeSource = profileRegistry.forSourceTemplate(targetPackage.templateId).firstOrNull()
        val targetSceneIds = targetPackage.renderPlan.scenes.map { it.id }
        val matrix = mutableListOf<CompatibilityReport>()
        val valid = mutableListOf<AdaptedMontageProfile>()
        if (nativeSource == null) {
            return MontageCoverageReport(
                targetTemplateId, requiredDistinctProfiles, emptyList(), emptyList(),
                "MONTAGE_ROTATION_12_COVERAGE_BLOCKED"
            )
        }
        val native = AdaptedMontageProfile(
            targetTemplateId = targetTemplateId,
            sourceStyleTemplateId = nativeSource.sourceStyleTemplateId,
            montageProfileId = nativeSource.montageProfileId,
            adapterId = "native_${targetPackage.templateId}_${targetPackage.version}",
            adaptedPlan = targetPackage.renderPlan,
            compatibilityReport = CompatibilityReport(
                targetTemplateId = targetTemplateId,
                sourceStyleTemplateId = nativeSource.sourceStyleTemplateId,
                montageProfileId = nativeSource.montageProfileId,
                adapterId = "native_${targetPackage.templateId}_${targetPackage.version}",
                compatible = true,
                reasons = emptyList(),
                mappedFields = targetPackage.formSpec.questions.associate { it.key to it.key },
                sourceCapabilities = targetPackage.renderPlan.requiredCapabilities.map { it.wireName }.sorted(),
                targetContract = mapOf(
                    "fps" to targetPackage.renderPlan.fps,
                    "width" to targetPackage.renderPlan.width,
                    "height" to targetPackage.renderPlan.height,
                    "totalFrames" to targetPackage.renderPlan.totalFrames,
                    "sceneIds" to targetSceneIds,
                    "sceneCount" to targetSceneIds.size
                ),
                effectivePlanFingerprint = EffectivePlanFingerprint.sha256(targetPackage.renderPlan, targetTemplateId),
                creativeFingerprint = CreativePlanFingerprint.sha256(targetPackage.renderPlan)
            )
        )
        valid += native
        matrix += native.compatibilityReport
        // Reserve the eleven authored engine-only positions before optional donor proofs. This
        // keeps the scheduled twelve slots exactly native + INTERNAL-V17-CREATIVE positions;
        // donor rows remain inspectable in the matrix and can never displace the founder recipe.
        val candidateSources = profileRegistry.profiles.sortedWith(
            compareBy<MontageProfile> { it.recipePosition == null }
                .thenBy { it.recipePosition ?: Int.MAX_VALUE }
                .thenBy { it.montageProfileId }
        )
        for (source in candidateSources) {
            if (source.montageProfileId == nativeSource.montageProfileId) continue
            val adapted = UniversalMontageAdapter.adapt(targetTemplateId, targetPackage, responses, source)
            matrix += adapted.compatibilityReport
            if (adapted.compatibilityReport.compatible && valid.none { it.montageProfileId == adapted.montageProfileId }) {
                valid += adapted
            }
        }
        val distinctValid = valid.distinctBy { it.creativeFingerprint }
        // The durable rotation has exactly the founder-required number of positions. Extra
        // compatible donor proofs remain in the matrix for inspection but never create slots.
        val selected = distinctValid.take(requiredDistinctProfiles)
        return MontageCoverageReport(
            targetTemplateId = targetTemplateId,
            requiredDistinctProfiles = requiredDistinctProfiles,
            validProfiles = selected,
            matrix = matrix,
            status = if (distinctValid.size >= requiredDistinctProfiles) "READY" else "MONTAGE_ROTATION_12_COVERAGE_BLOCKED"
        )
    }

    fun requireCoverage(targetTemplateId: String, targetPackage: LoadedTemplatePackage, responses: Map<String, String>): MontageCoverageReport {
        val report = evaluate(targetTemplateId, targetPackage, responses)
        if (report.validProfileCount < requiredDistinctProfiles) throw MontageRotationCoverageException(report)
        return report
    }
}
