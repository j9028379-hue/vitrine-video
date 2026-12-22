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
    val compatibilityReport: CompatibilityReport
)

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
        val sourceRequired = source.sourceForm.requiredKeys()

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
        if (sourceSceneIds != targetSceneIds) {
            reasons += "source scene roles $sourceSceneIds cannot be mapped exactly to target scenes $targetSceneIds"
        }
        val sourceSceneRoles = source.sourcePlan.scenes.map { it.id to it.role }
        val targetSceneRoles = targetPackage.renderPlan.scenes.map { it.id to it.role }
        if (sourceSceneRoles != targetSceneRoles) {
            reasons += "source scene role contract $sourceSceneRoles differs from target $targetSceneRoles"
        }
        if (source.sourcePlan.scenes.size != 4 || targetSceneIds.size != 4) {
            reasons += "the current CameraX contract requires exactly four scenes"
        }
        reasons += declaredAssetCompatibilityReasons(source, targetPackage)

        val mappedFieldKeys = mutableMapOf<String, String>()
        for (question in source.sourceForm.questions) {
            val targetKey = when {
                question.key in targetForm.keys() -> question.key
                else -> targetSemantic.key(SemanticAnswerMapper.roleFor(question.key, question.prompt).orEmpty())
            }
            if (targetKey != null) {
                mappedFieldKeys[question.key] = targetKey
            } else if (question.key in sourceRequired) {
                reasons += "required donor answer '${question.key}' is absent from target form"
            }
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
                val mapped = referenced.mapNotNull { key -> mappedFieldKeys[key] ?: key.takeIf { it !in source.sourceForm.keys() } }
                val missing = referenced.filter { key ->
                    key in source.sourceForm.keys() && key !in mappedFieldKeys
                }
                if (missing.isNotEmpty()) {
                    val required = missing.any { it in sourceRequired }
                    if (required) reasons += "required overlay fields missing: ${missing.joinToString(",")}" else omitted += window.fieldKey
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
            overlay.copy(
                windows = windows,
                fieldBindings = overlay.fieldBindings.mapKeys { (key, _) -> mappedFieldKeys[key] ?: key }
                    .mapValues { (_, values) -> values.map { mappedFieldKeys[it] ?: it } }
            )
        }

        val adaptedPlan = source.sourcePlan.copy(
            templateId = targetPackage.templateId,
            version = targetPackage.version,
            textOverlay = adaptedOverlay,
            sourcePlanJson = source.sourcePlan.sourcePlanJson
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

    private fun declaredAssetCompatibilityReasons(
        source: MontageProfile,
        targetPackage: LoadedTemplatePackage
    ): List<String> {
        val overlay = source.sourcePlan.textOverlay ?: return emptyList()
        val paths = linkedSetOf<String>()
        overlay.fontRelativePath.takeIf { it.isNotBlank() }?.let(paths::add)
        overlay.extraFontPaths.values.filter { it.isNotBlank() }.forEach(paths::add)
        overlay.windows.forEach { window ->
            listOf(
                window.fontRelativePath,
                window.fallbackFontRelativePath,
                window.priceCurrencyFontRelativePath
            ).filterNotNull().filter { it.isNotBlank() }.forEach(paths::add)
        }
        return paths.flatMap { path ->
            if (File(path).isAbsolute || path.split('/').any { it == ".." }) {
                listOf("declared font asset path is unsafe: $path")
            } else {
                val sourceFile = safeResolve(source.sourcePackageDir, path)
                val targetFile = runCatching { targetPackage.resolvePackageRelative(path) }.getOrNull()
                when {
                    sourceFile == null || !sourceFile.isFile -> listOf("donor font asset is missing: $path")
                    targetFile == null || !targetFile.isFile -> listOf("target package lacks donor font asset: $path")
                    PreFlightValidator.sha256File(sourceFile) != PreFlightValidator.sha256File(targetFile) ->
                        listOf("donor and target font assets differ: $path")
                    else -> emptyList()
                }
            }
        }
    }

    private fun safeResolve(root: File, relative: String): File? = runCatching {
        val rootCanonical = root.canonicalFile
        val resolved = File(rootCanonical, relative).canonicalFile
        val prefix = rootCanonical.path.trimEnd(File.separatorChar) + File.separatorChar
        require(resolved.path == rootCanonical.path || resolved.path.startsWith(prefix))
        resolved
    }.getOrNull()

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
        val distinctValid = valid.distinctBy { it.montageProfileId }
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
