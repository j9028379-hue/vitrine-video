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
    val fingerprint: String
)

data class CompatibilityReport(
    val targetTemplateId: String,
    val sourceStyleTemplateId: String,
    val montageProfileId: String,
    val adapterId: String,
    val compatible: Boolean,
    val reasons: List<String>,
    val omittedOptionalBlocks: List<String> = emptyList()
) {
    val status: String get() = if (compatible) "COMPATIBLE" else "INCOMPATIBLE"
}

data class AdaptedMontageProfile(
    val targetTemplateId: String,
    val sourceStyleTemplateId: String,
    val montageProfileId: String,
    val adapterId: String,
    val adaptedPlan: RenderPlan,
    val compatibilityReport: CompatibilityReport,
    /** Hash of the effective target plan, not merely the donor package identity. */
    val effectivePlanFingerprint: String = EffectivePlanFingerprint.sha256(adaptedPlan, targetTemplateId)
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
        put("code", "MONTAGE_ROTATION_12_COVERAGE_BLOCKED")
        put("targetTemplateId", targetTemplateId)
        put("requiredDistinctProfiles", requiredDistinctProfiles)
        put("validProfileCount", validProfileCount)
        put("validProfiles", JSONArray().apply {
            validProfiles.forEach { profile ->
                put(JSONObject().apply {
                    put("montageProfileId", profile.montageProfileId)
                    put("sourceStyleTemplateId", profile.sourceStyleTemplateId)
                    put("adapterId", profile.adapterId)
                    put("effectivePlanFingerprint", profile.effectivePlanFingerprint)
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
            catalogueVersion: String = "mission-b-v17-montage-1"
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
                    val fieldKeys = linkedSetOf<String>().apply {
                        pkg.renderPlan.textOverlay?.windows?.forEach { window ->
                            add(window.fieldKey)
                            window.templateLines.orEmpty().flatMap(::placeholderKeys).forEach(::add)
                            window.whiteTextTemplate?.let { placeholderKeys(it).forEach(::add) }
                            window.accentTextTemplate?.let { placeholderKeys(it).forEach(::add) }
                        }
                        pkg.renderPlan.textOverlay?.fieldBindings?.values?.flatten()?.forEach(::add)
                    }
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
            require(result.map { it.montageProfileId }.distinct().size == result.size) {
                "MontageProfileRegistry contient des IDs dupliqués"
            }
            require(result.map { it.fingerprint }.distinct().size == result.size) {
                "MontageProfileRegistry contient des empreintes de recettes dupliquées"
            }
            return MontageProfileRegistry(catalogueVersion, result)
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
        if (source.sourcePlan.fps != targetPackage.renderPlan.fps ||
            source.sourcePlan.width != targetPackage.renderPlan.width ||
            source.sourcePlan.height != targetPackage.renderPlan.height ||
            source.sourcePlan.totalFrames != targetPackage.renderPlan.totalFrames
        ) {
            reasons += "source timeline dimensions/fps/frames do not match the target contract"
        }
        val sourceSceneIds = source.sourcePlan.scenes.map { it.id }
        val targetSceneIds = targetPackage.renderPlan.scenes.map { it.id }
        if (source.sourcePlan.scenes.size != 4 || targetSceneIds.size != 4) {
            reasons += "the current CameraX contract requires exactly four scenes"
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

        val targetOverlay = adaptedOverlay?.let { overlay ->
            remapOverlayFonts(overlay, targetPackage)
                ?: run {
                    omitted += "text_overlay_no_target_font"
                    null
                }
        }
        val adaptedPlan = rebindPlanToTarget(
            sourcePlan = source.sourcePlan,
            targetPlan = targetPackage.renderPlan,
            targetTemplateId = targetTemplateId,
            overlay = targetOverlay
        )
        val compatible = reasons.isEmpty()
        val report = CompatibilityReport(
            targetTemplateId = targetTemplateId,
            sourceStyleTemplateId = source.sourceStyleTemplateId,
            montageProfileId = source.montageProfileId,
            adapterId = adapterId,
            compatible = compatible,
            reasons = reasons.distinct(),
            omittedOptionalBlocks = omitted.distinct()
        )
        return AdaptedMontageProfile(
            targetTemplateId = targetTemplateId,
            sourceStyleTemplateId = source.sourceStyleTemplateId,
            montageProfileId = source.montageProfileId,
            adapterId = adapterId,
            adaptedPlan = adaptedPlan,
            compatibilityReport = report
        )
    }

    private fun rebindPlanToTarget(
        sourcePlan: RenderPlan,
        targetPlan: RenderPlan,
        targetTemplateId: String,
        overlay: com.vitrinevideo.engine.interpreter.TextOverlaySpec?
    ): RenderPlan {
        // Keep an incompatible candidate inspectable without throwing while constructing the
        // matrix. A donor with a different scene cardinality can never be scheduled, so its
        // fallback plan is deliberately the target-native IR and is never added to validProfiles.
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
        val scenes = sourcePlan.scenes.mapIndexed { index, sourceScene ->
            val targetScene = targetScenes[index]
            val sourceShots = sourceScene.shots.sortedBy { it.outStartFrame }
            val maxSource = sourceShots.maxOfOrNull { it.requiredSourceOutFrameExclusive() } ?: 1
            val targetCaptureFrames = targetScene.minCaptureDurationUs?.let {
                (it.toDouble() / 1_000_000.0 * targetPlan.fps).roundToInt()
            }?.takeIf { it > 0 } ?: maxSource
            val sourceScale = minOf(1.0, targetCaptureFrames.toDouble() / maxSource.toDouble())
            val sourceDuration = (sourceScene.endFrameExcluded - sourceScene.startFrame).coerceAtLeast(1)
            val targetDuration = (targetScene.endFrameExcluded - targetScene.startFrame).coerceAtLeast(1)
            val outputScale = targetDuration.toDouble() / sourceDuration.toDouble()
            val shots = sourceShots.map { shot ->
                val relativeStart = shot.outStartFrame - sourceScene.startFrame
                val relativeEnd = shot.outEndFrameExcluded - sourceScene.startFrame
                val outStart = targetScene.startFrame + (relativeStart * outputScale).roundToInt().coerceIn(0, targetDuration - 1)
                val outEnd = targetScene.startFrame + (relativeEnd * outputScale).roundToInt().coerceIn(outStart + 1, targetScene.endFrameExcluded)
                val sourceIn = floor(shot.sourceInFrame * sourceScale).toInt().coerceAtLeast(0)
                val sourceAvailableOut = maxOf(
                    floor(shot.sourceOutFrame * sourceScale).toInt(),
                    sourceIn + 1
                )
                val outputFrames = (outEnd - outStart).coerceAtLeast(1)
                val maxPlaybackSpeed = if (outputFrames <= 1) shot.playbackSpeed else {
                    (sourceAvailableOut - sourceIn - 1).toDouble() / (outputFrames - 1).toDouble()
                }.coerceAtLeast(0.000001)
                val playbackSpeed = minOf(shot.playbackSpeed, maxPlaybackSpeed)
                val sourceOut = (sourceIn + floor((outputFrames - 1) * playbackSpeed).toInt() + 1)
                    .coerceAtMost(sourceAvailableOut)
                    .coerceAtLeast(sourceIn + 1)
                shot.copy(
                    sceneId = targetScene.id,
                    sourceInFrame = sourceIn,
                    sourceOutFrame = sourceOut,
                    outStartFrame = outStart,
                    outEndFrameExcluded = outEnd,
                    playbackSpeed = playbackSpeed
                )
            }
            targetScene.copy(shots = shots)
        }
        return sourcePlan.copy(
            templateId = targetTemplateId,
            version = targetPlan.version,
            scenes = scenes,
            transitions = sourcePlan.transitions,
            textOverlay = overlay,
            sourcePlanJson = sourcePlan.sourcePlanJson,
            colorMode = targetPlan.colorMode,
            colorGrading = targetPlan.colorGrading,
            audioProfileId = targetPlan.audioProfileId,
            includeCaptureAudio = targetPlan.includeCaptureAudio
        )
    }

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
                targetTemplateId, nativeSource.sourceStyleTemplateId, nativeSource.montageProfileId,
                "native_${targetPackage.templateId}_${targetPackage.version}", true, emptyList()
            )
        )
        valid += native
        matrix += native.compatibilityReport
        for (source in profileRegistry.profiles) {
            if (source.montageProfileId == nativeSource.montageProfileId) continue
            val adapted = UniversalMontageAdapter.adapt(targetTemplateId, targetPackage, responses, source)
            matrix += adapted.compatibilityReport
            if (adapted.compatibilityReport.compatible && valid.none { it.montageProfileId == adapted.montageProfileId }) {
                valid += adapted
            }
        }
        val distinctValid = valid.distinctBy { it.effectivePlanFingerprint }
        return MontageCoverageReport(
            targetTemplateId = targetTemplateId,
            requiredDistinctProfiles = requiredDistinctProfiles,
            validProfiles = distinctValid,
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
