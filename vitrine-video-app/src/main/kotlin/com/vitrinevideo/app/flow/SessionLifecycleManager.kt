package com.vitrinevideo.app.flow

import com.vitrinevideo.engine.capture.CaptureSessionState
import com.vitrinevideo.engine.capture.SceneCaptureDescriptor
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

class SessionCheckpointRestoreException(cause: Throwable) :
    IllegalStateException("The saved creation checkpoint could not be read; it was retained", cause)

private val SESSION_ID_PATTERN = Regex("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}")

enum class CreationSessionStatus {
    DRAFT,
    RECORDING,
    READY_FOR_RENDER,
    RENDERING,
    FAILED_PRESERVED,
    COMPLETED_CLEANED
}

/** Native surface that covered the web page when the state was last saved. */
enum class NativeSurface { NONE, CAMERA, REVIEW, RENDERING }

data class VerifiedSessionRenderInputs(
    val creationId: String,
    val responses: Map<String, String>,
    val descriptors: List<SceneCaptureDescriptor>,
    val rejectedPreviousSessionIds: Set<String>,
    val rejectedPreviousCaptureSha256s: Set<String>
)

/**
 * Manages complete isolation and lifecycle of each 4-scene creation session (`creation_id` UUID).
 *
 * Guarantees:
 * 1. Every new video creation gets an isolated UUID `creation_id` and private temp folder `sessions_tmp/<creation_id>/captures/`.
 * 2. A verified render closes the `creation_id` only. Answers and scenes stay after a save or a share,
 *    until the merchant starts over (`startNewBlankSession`).
 * 3. This class never deletes a final MP4, private or published.
 * 4. Failed renders preserve the current `creation_id`, S1..S4 clips, and merchant responses for immediate or post-restart retry.
 * 5. Closed session IDs and consumed capture SHA-256 hashes are tracked so old captures can never leak into a new creation.
 * 6. One creation at a time, in a linear flow. Nothing is stored per template.
 * 7. Every screen is recorded, so the application reopens on the same screen after a full process death.
 */
class SessionLifecycleManager(
    private val filesDir: File,
    private val executionMode: AppExecutionMode = AppExecutionMode.REAL_APPLICATION
) {
    val sessionsRootDir = File(filesDir, "sessions_tmp")
    val legacyCapturesRootDir = File(filesDir, "captures")
    val checkpointsDir = File(filesDir, "checkpoints")
    val activeCheckpointFile = File(checkpointsDir, "active_session.json")
    val legacyCheckpointFile = File(checkpointsDir, "active_t3_session.json")
    val closedSessionsFile = File(checkpointsDir, "closed_sessions.json")

    var creationId: String = UUID.randomUUID().toString()
        private set
    var templateId: String = "COMMERCE-T3"
        private set
    var status: CreationSessionStatus = CreationSessionStatus.DRAFT
        private set
    var lastUiScreenId: String = "s-intro"
        private set
    var lastSceneIndex: Int = 0
        private set
    var hasRestorableUiState: Boolean = false
        private set
    var lastNativeSurface: NativeSurface = NativeSurface.NONE
        private set
    private var uiRestorePending: Boolean = false

    /** Folder that owns the takes. It survives the `creation_id` rotation done after a completed render. */
    private var storageId: String = creationId

    val responses: MutableMap<String, String> = linkedMapOf()
    val progression: CaptureProgressionStateMachine =
        CaptureProgressionStateMachine(executionMode = executionMode)

    private val closedSessionIds = linkedSetOf<String>()
    private val consumedCaptureHashes = linkedSetOf<String>()

    /**
     * Initializes lifecycle state on app start:
     * - Loads closed-session registry
     * - Sweeps stale temp folders from already-closed sessions
     * - Restores an unfinished/failed session if one exists, otherwise starts clean.
     */
    fun initialize(): Boolean {
        sessionsRootDir.mkdirs()
        checkpointsDir.mkdirs()
        loadClosedRegistry()
        legacyCheckpointFile.delete()

        val restored = tryRestoreUnfinishedCheckpoint()
        uiRestorePending = restored && hasRestorableUiState
        if (!restored) resetInMemory(templateId)
        sweepOrphanedTempSessions()
        return restored
    }

    fun getClosedSessionIds(): Set<String> = closedSessionIds.toSet()

    fun getConsumedCaptureHashes(): Set<String> = consumedCaptureHashes.toSet()

    /** Persist the visible mockup screen without changing answers, captures, or session identity. */
    fun recordUiScreen(screenId: String) {
        if (uiRestorePending) return
        if (screenId !in RESTORABLE_UI_SCREENS) return
        lastUiScreenId = screenId
        hasRestorableUiState = true
        persistActiveCheckpoint()
    }

    /**
     * Records the native surface covering the page. The camera reopens ready to film (never recording),
     * the review reopens on the saved take, and an interrupted render starts again.
     */
    fun recordNativeSurface(surface: NativeSurface) {
        if (uiRestorePending || surface == lastNativeSurface) return
        lastNativeSurface = surface
        hasRestorableUiState = true
        persistActiveCheckpoint()
    }

    fun recordUiScene(sceneIndex: Int) {
        if (uiRestorePending) return
        lastSceneIndex = sceneIndex.coerceIn(0, 3)
        hasRestorableUiState = true
        persistActiveCheckpoint()
    }

    fun markUiRestoreComplete() {
        uiRestorePending = false
    }

    /** True from the verified render until its export is confirmed or the merchant starts over. */
    val hasFinishedVideo: Boolean get() = storageId in closedSessionIds

    /**
     * There is one journey at a time. Scenes are never carried to, or replaced by, another template: while the
     * journey holds any take this returns false and changes nothing. Before the first scene, only the answers
     * already written stay in the form.
     */
    fun selectTemplate(newTemplateId: String): Boolean {
        require(TemplateCatalogue.isSupported(newTemplateId)) { "Gabarit non pris en charge: $newTemplateId" }
        if (hasTakes()) return false
        if (templateId == newTemplateId) return true
        val keptResponses = responses.toMap()
        val emptyFolder = storageId
        resetInMemory(newTemplateId)
        responses.putAll(keptResponses)
        lastUiScreenId = "s-montre"
        hasRestorableUiState = true
        if (persistActiveCheckpoint()) File(sessionsRootDir, emptyFolder).deleteRecursively()
        return true
    }

    private fun hasTakes(): Boolean =
        progression.allValidatedTakes().isNotEmpty() || progression.allPendingTakes().isNotEmpty()

    /**
     * Installs engine-derived capture requirements before the merchant can accept a scene.
     * Previously accepted takes are re-checked; any non-conforming take is demoted so the
     * "4 scenes ready" button can never appear on an unrenderable session.
     */
    fun configureForPackage(pkg: LoadedTemplatePackage) {
        if (!pkg.acceptsSessionTemplateId(templateId)) return
        progression.configureRequirements(pkg)
        val invalid = progression.invalidReadySceneIndexes()
        if (invalid.isNotEmpty()) {
            invalid.forEach { progression.retakeScene(it) }
            status = CreationSessionStatus.RECORDING
            persistActiveCheckpoint()
        }
    }

    fun currentSessionCaptureDir(): File =
        File(File(sessionsRootDir, storageId), "captures").apply { mkdirs() }

    fun allocateSceneCaptureFile(sceneId: String): File =
        File(currentSessionCaptureDir(), "${sceneId}_${System.currentTimeMillis()}.mp4")

    fun updateResponses(newResponses: Map<String, String>) {
        // A page without its form reads only blanks: that never erases what the merchant wrote.
        if (newResponses.values.all { it.isBlank() } && responses.values.any { it.isNotBlank() }) return
        responses.clear()
        responses.putAll(newResponses)
        if (status == CreationSessionStatus.COMPLETED_CLEANED) {
            status = CreationSessionStatus.DRAFT
        }
        persistActiveCheckpoint()
    }

    fun onGuideVisited(sceneIndex: Int) {
        progression.markGuideVisited(sceneIndex)
    }

    fun onSceneRecordingCompleted(take: CapturedSceneTake) {
        if (take.sha256.lowercase() in consumedCaptureHashes) {
            throw RealSessionViolationException(
                "CONSUMED_CAPTURE_HASH_REUSED",
                "La capture ${take.sceneId} provient d'une création déjà clôturée."
            )
        }
        progression.onRecordingCompleted(take)
        status = CreationSessionStatus.RECORDING
        persistActiveCheckpoint()
    }

    fun acceptScene(sceneIndex: Int): CapturedSceneTake {
        val accepted = progression.acceptScene(sceneIndex)
        status = if (progression.isAllScenesValidated()) {
            CreationSessionStatus.READY_FOR_RENDER
        } else {
            CreationSessionStatus.RECORDING
        }
        persistActiveCheckpoint()
        return accepted
    }

    /**
     * Invalidates ONLY the target scene (`REFAIRE`) while preserving all other validated scenes,
     * `creation_id`, and merchant answers.
     */
    fun retakeScene(sceneIndex: Int) {
        val existingPath = progression.getReviewableTake(sceneIndex)?.filePath
        progression.retakeScene(sceneIndex)
        if (!existingPath.isNullOrBlank()) {
            val file = File(existingPath)
            val sessionDirCanonical = runCatching { File(sessionsRootDir, storageId).canonicalPath }.getOrNull()
            val fileCanonical = runCatching { file.canonicalPath }.getOrNull()
            if (sessionDirCanonical != null && fileCanonical != null && fileCanonical.startsWith(sessionDirCanonical)) {
                val stillReferenced = progression.allValidatedTakes().any { it.filePath == existingPath }
                if (!stillReferenced) {
                    file.delete()
                }
            }
        }
        status = CreationSessionStatus.RECORDING
        persistActiveCheckpoint()
    }

    /**
     * TEST_ONLY: puts the kept test lot in this creation as its four accepted scenes. The files are copied, so
     * every other rule of a real creation still applies. Returns false when this template refuses a scene.
     */
    fun installTestLot(lot: List<CapturedSceneTake>): Boolean {
        if (lot.size != 4 || progression.firstTooShort(lot) != null) return false
        val folder = currentSessionCaptureDir()
        val copies = lot.map { take ->
            val file = File(folder, "${take.sceneId}_lot_${UUID.randomUUID()}.mp4")
            File(take.filePath).copyTo(file)
            take.copy(filePath = file.path, validatedByMerchant = true)
        }
        consumedCaptureHashes -= lot.map { it.sha256.lowercase() }.toSet()
        trimAndSaveClosedRegistry()
        progression.clearAll()
        copies.forEach(progression::restoreValidatedTake)
        folder.listFiles().orEmpty().filter { file -> copies.none { it.filePath == file.path } }.forEach { it.delete() }
        val ready = progression.isAllScenesValidated()
        status = if (ready) CreationSessionStatus.READY_FOR_RENDER else CreationSessionStatus.RECORDING
        persistActiveCheckpoint()
        return ready
    }

    fun buildVerifiedRenderInputs(pkg: LoadedTemplatePackage): VerifiedSessionRenderInputs {
        if (creationId in closedSessionIds) {
            throw RealSessionViolationException(
                "SESSION_ALREADY_CLOSED",
                "La session $creationId est déjà clôturée ; démarrez une nouvelle création."
            )
        }
        val takes = progression.allValidatedTakes()
        val (validatedResponses, descriptors) = RealSessionGuard.verifyAndBuildDescriptors(
            mode = executionMode,
            pkg = pkg,
            sessionId = creationId,
            responses = responses,
            takes = takes
        )

        val expectedSessionDir = runCatching { currentSessionCaptureDir().canonicalPath }.getOrNull()
        for (take in takes) {
            val takeCanonical = runCatching { File(take.filePath).canonicalPath }.getOrNull()
            if (expectedSessionDir != null && takeCanonical != null && !takeCanonical.startsWith(expectedSessionDir)) {
                throw RealSessionViolationException(
                    "CROSS_SESSION_FILE_OWNERSHIP_VIOLATION",
                    "La scène ${take.sceneId} n'appartient pas au dossier de la session courante ($creationId)."
                )
            }
            if (take.sha256.lowercase() in consumedCaptureHashes) {
                throw RealSessionViolationException(
                    "OLD_SESSION_HASH_REUSED",
                    "La capture ${take.sceneId} provient d'une création déjà terminée."
                )
            }
        }

        status = CreationSessionStatus.RENDERING
        return VerifiedSessionRenderInputs(
            creationId = creationId,
            responses = validatedResponses,
            descriptors = descriptors,
            rejectedPreviousSessionIds = closedSessionIds.toSet(),
            rejectedPreviousCaptureSha256s = consumedCaptureHashes.toSet()
        )
    }

    /**
     * Preserves the current session (`creation_id`, S1..S4 clips, validated states, and merchant answers)
     * when a render fails so the user can retry immediately or after reopening the app.
     */
    fun onRenderFailed() {
        status = CreationSessionStatus.FAILED_PRESERVED
        persistActiveCheckpoint()
    }

    /**
     * Called ONLY after Media3 succeeds, PostRenderVerifier validates the final MP4,
     * and permanent export/publication succeeds.
     *
     * Closes `creationId` so it can never be rendered twice, then keeps the answers and the four scenes in the
     * creation under a new `creation_id`. The active checkpoint is replaced before the registry is
     * written: an interruption between both writes can never lose the merchant's work.
     */
    fun onRenderSucceededAndVerified(finalMp4File: File, publishedLocation: String): String {
        require(finalMp4File.exists() && finalMp4File.isFile && finalMp4File.length() > 0L) {
            "Le MP4 final vérifié doit exister avant la clôture de session: ${finalMp4File.path}"
        }
        require(publishedLocation.isNotBlank()) {
            "La sauvegarde permanente du MP4 final doit être confirmée avant la clôture de session."
        }

        val completedId = creationId
        creationId = UUID.randomUUID().toString()
        status = CreationSessionStatus.READY_FOR_RENDER
        lastUiScreenId = "s-result"
        lastSceneIndex = 0
        lastNativeSurface = NativeSurface.NONE
        hasRestorableUiState = true
        uiRestorePending = false
        persistActiveCheckpoint()

        closedSessionIds += completedId
        trimAndSaveClosedRegistry()
        return completedId
    }

    /**
     * Explicit start over from the final preview: erases everything: answers, takes and saved state. The
     * erased takes can never enter a later creation.
     */
    fun startNewBlankSession(newTemplateId: String = templateId) {
        if (storageId in closedSessionIds) {
            for (take in progression.allValidatedTakes()) {
                if (take.sha256.isNotBlank()) consumedCaptureHashes += take.sha256.lowercase()
            }
            trimAndSaveClosedRegistry()
        }
        val erasedFolder = storageId
        activeCheckpointFile.delete()
        legacyCheckpointFile.delete()
        File(sessionsRootDir, erasedFolder).deleteRecursively()
        File(legacyCapturesRootDir, erasedFolder).deleteRecursively()
        resetInMemory(newTemplateId)
    }

    /**
     * "Quitter" on a scene review, confirmed by the merchant: every take of this journey is deleted, whatever the
     * scene. The answers already written stay in the form and the template list of the sector is the next screen.
     * "Recommencer gratuitement" on the final preview also erases the answers: [keepResponses] is then false.
     */
    fun quitTemplate(keepResponses: Boolean = true) {
        val keptResponses = if (keepResponses) responses.toMap() else emptyMap()
        val currentTemplate = templateId
        startNewBlankSession(currentTemplate)
        responses.putAll(keptResponses)
        lastUiScreenId = when {
            currentTemplate.startsWith("RESTAURATION") -> "s-formats-resto"
            currentTemplate.startsWith("BEAUTE") -> "s-formats-beaute"
            else -> "s-formats-commerce"
        }
        hasRestorableUiState = true
        persistActiveCheckpoint()
    }

    private fun resetInMemory(newTemplateId: String) {
        progression.clearAll()
        progression.clearRequirements()
        responses.clear()
        templateId = newTemplateId
        creationId = UUID.randomUUID().toString()
        storageId = creationId
        status = CreationSessionStatus.DRAFT
        lastUiScreenId = "s-intro"
        lastSceneIndex = 0
        lastNativeSurface = NativeSurface.NONE
        hasRestorableUiState = false
        uiRestorePending = false
    }

    private fun hasWork(): Boolean = responses.values.any { it.isNotBlank() } ||
        hasTakes()

    /** Returns false when the disk refused the write; the previous state file is then still intact. */
    fun persistActiveCheckpoint(): Boolean {
        if (status == CreationSessionStatus.COMPLETED_CLEANED) {
            activeCheckpointFile.delete()
            return true
        }
        return runCatching {
            checkpointsDir.mkdirs()
            writeCheckpoint(activeCheckpointFile)
        }.isSuccess
    }

    /** Atomic replacement: a process death while saving keeps the previous readable state. */
    private fun writeCheckpoint(target: File) {
        val mappedState = when (status) {
            CreationSessionStatus.DRAFT -> CaptureSessionState.RECORDING
            CreationSessionStatus.RECORDING -> CaptureSessionState.RECORDING
            CreationSessionStatus.READY_FOR_RENDER,
            CreationSessionStatus.RENDERING -> CaptureSessionState.READY_FOR_RENDER
            CreationSessionStatus.FAILED_PRESERVED -> CaptureSessionState.FAILED
            CreationSessionStatus.COMPLETED_CLEANED -> CaptureSessionState.RENDERED
        }
        val root = JSONObject().apply {
            put("creation_id", creationId)
            put("template_id", templateId)
            put("storage_id", storageId)
            put("status", status.name)
            put("screen_id", lastUiScreenId)
            put("scene_index", lastSceneIndex)
            put("native_surface", lastNativeSurface.name)
            put("session_state", mappedState.name)
            put("responses", JSONObject().apply {
                for ((k, v) in responses) put(k, v)
            })
            put("captures", takesJson(progression.allValidatedTakes()))
            put("pending_captures", takesJson(progression.allPendingTakes()))
        }
        val temp = File(target.parentFile, "${target.name}.tmp")
        temp.writeText(root.toString(2))
        if (!temp.renameTo(target)) {
            temp.copyTo(target, overwrite = true)
            temp.delete()
        }
    }

    private fun takesJson(takes: List<CapturedSceneTake>): JSONArray = JSONArray().apply {
        for (t in takes) {
            put(JSONObject().apply {
                put("scene_index", t.sceneIndex)
                put("scene_id", t.sceneId)
                put("file_path", t.filePath)
                put("duration_us", t.durationUs)
                put("width", t.width)
                put("height", t.height)
                put("rotation", t.rotation)
                put("audio_present", t.audioPresent)
                put("sha256", t.sha256)
                put("video_id", "capture-${creationId}-${t.sceneId}-${t.sha256.take(16)}")
                put("source", t.source.name)
                put("validated_by_merchant", t.validatedByMerchant)
                put("recorded_at_epoch_ms", t.recordedAtEpochMs)
            })
        }
    }

    private fun tryRestoreUnfinishedCheckpoint(): Boolean {
        if (!activeCheckpointFile.exists()) return false
        return try {
            val restored = loadCheckpoint(activeCheckpointFile)
            if (!restored) activeCheckpointFile.delete()
            restored
        } catch (failure: Throwable) {
            // Never erase a checkpoint simply because its contents could not be restored.
            throw SessionCheckpointRestoreException(failure)
        }
    }

    /** Loads the saved creation. Returns false when it belongs to a closed creation or holds nothing to resume. */
    private fun loadCheckpoint(source: File): Boolean {
        val obj = JSONObject(source.readText())
        val savedId = obj.optString("creation_id", "").trim()
        val savedStorageId = obj.optString("storage_id", "").trim().ifEmpty { savedId }
        val savedStatus = obj.optString("status", "")
        val legacyState = obj.optString("session_state", "")
        require(savedId.matches(SESSION_ID_PATTERN)) { "Saved creation_id is missing or invalid" }
        require(savedStorageId.matches(SESSION_ID_PATTERN)) { "Saved storage_id is invalid" }

        if (
            savedId in closedSessionIds ||
            savedStatus == CreationSessionStatus.COMPLETED_CLEANED.name ||
            legacyState == CaptureSessionState.RENDERED.name
        ) {
            return false
        }

        val savedScreenId = obj.optString("screen_id", "")
        require(savedScreenId.isBlank() || savedScreenId in RESTORABLE_UI_SCREENS) { "Saved screen_id is invalid" }

        creationId = savedId
        storageId = savedStorageId
        templateId = obj.optString("template_id", "COMMERCE-T3")
        lastUiScreenId = savedScreenId.takeIf(String::isNotBlank) ?: "s-intro"
        lastSceneIndex = obj.optInt("scene_index", 0).coerceIn(0, 3)
        lastNativeSurface = runCatching { NativeSurface.valueOf(obj.optString("native_surface", "")) }
            .getOrDefault(NativeSurface.NONE)
        hasRestorableUiState = obj.has("screen_id")
        status = runCatching { CreationSessionStatus.valueOf(savedStatus) }
            .getOrDefault(CreationSessionStatus.DRAFT)

        responses.clear()
        val respObj = obj.optJSONObject("responses")
        if (respObj != null) {
            val keys = respObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                responses[k] = respObj.optString(k, "")
            }
        }

        progression.clearAll()
        readTakes(obj.optJSONArray("captures")).forEach(progression::restoreValidatedTake)
        readTakes(obj.optJSONArray("pending_captures")).forEach(progression::restorePendingTake)

        val hasProgress = hasWork()
        require(!hasProgress || savedScreenId.isNotBlank()) { "Saved creation has work but no restorable screen id" }
        return hasProgress || hasRestorableUiState
    }

    private fun readTakes(caps: JSONArray?): List<CapturedSceneTake> {
        if (caps == null) return emptyList()
        val expectedSessionDir = runCatching { currentSessionCaptureDir().canonicalPath }.getOrNull() ?: return emptyList()
        val takes = mutableListOf<CapturedSceneTake>()
        for (i in 0 until caps.length()) {
            val c = caps.getJSONObject(i)
            val path = c.optString("file_path", "")
            val f = File(path)
            val pathCanonical = runCatching { f.canonicalPath }.getOrNull()
            val source = runCatching {
                CaptureSource.valueOf(c.optString("source", CaptureSource.CAMERAX_REAL.name))
            }.getOrNull()
            if (pathCanonical == null || !pathCanonical.startsWith(expectedSessionDir) ||
                source != CaptureSource.CAMERAX_REAL || !f.exists() || f.length() <= 0L) continue
            val take = CapturedSceneTake(
                sceneIndex = c.getInt("scene_index"),
                sceneId = c.getString("scene_id"),
                filePath = path,
                durationUs = c.optLong("duration_us", 0L),
                width = c.optInt("width", 0),
                height = c.optInt("height", 0),
                rotation = c.optInt("rotation", 0),
                audioPresent = c.optBoolean("audio_present", false),
                sha256 = c.optString("sha256", ""),
                source = source,
                validatedByMerchant = c.optBoolean("validated_by_merchant", false),
                recordedAtEpochMs = c.optLong("recorded_at_epoch_ms", 0L)
            )
            if (take.sha256.lowercase() !in consumedCaptureHashes) takes += take
        }
        return takes
    }

    /** Deletes the scene folders that the single saved creation does not own. */
    private fun sweepOrphanedTempSessions() {
        for (root in listOf(sessionsRootDir, legacyCapturesRootDir)) {
            root.listFiles().orEmpty().filter { it.isDirectory && it.name != storageId }.forEach { it.deleteRecursively() }
        }
    }

    private fun loadClosedRegistry() {
        closedSessionIds.clear()
        consumedCaptureHashes.clear()
        if (!closedSessionsFile.exists()) return
        runCatching {
            val obj = JSONObject(closedSessionsFile.readText())
            val ids = obj.optJSONArray("closed_session_ids")
            if (ids != null) {
                for (i in 0 until ids.length()) {
                    val v = ids.optString(i, "")
                    if (v.isNotBlank()) closedSessionIds += v
                }
            }
            val hashes = obj.optJSONArray("consumed_capture_sha256s")
            if (hashes != null) {
                for (i in 0 until hashes.length()) {
                    val v = hashes.optString(i, "").lowercase()
                    if (v.isNotBlank()) consumedCaptureHashes += v
                }
            }
        }
    }

    private fun trimAndSaveClosedRegistry() {
        while (closedSessionIds.size > 100) {
            val first = closedSessionIds.firstOrNull() ?: break
            closedSessionIds.remove(first)
        }
        while (consumedCaptureHashes.size > 400) {
            val first = consumedCaptureHashes.firstOrNull() ?: break
            consumedCaptureHashes.remove(first)
        }
        runCatching {
            checkpointsDir.mkdirs()
            val obj = JSONObject().apply {
                put("closed_session_ids", JSONArray(closedSessionIds.toList()))
                put("consumed_capture_sha256s", JSONArray(consumedCaptureHashes.toList()))
            }
            closedSessionsFile.writeText(obj.toString(2))
        }
    }

    companion object {
        /** Every screen the merchant can leave: the application reopens on it with its data. */
        val RESTORABLE_UI_SCREENS: Set<String> = setOf(
            "s-splash", "s-lang", "s-intro", "s-sector", "s-specialty",
            "s-presentation-commerce", "s-formats-commerce", "s-presentation-resto", "s-formats-resto",
            "s-presentation-beaute", "s-formats-beaute", "s-montre",
            "s-questions", "s-guide-intro", "s-film-intro", "s-capture", "s-review", "s-loading",
            "s-result", "s-result-express", "s-result-pro", "s-abonnement", "s-pays", "s-abo-choix", "s-payer",
            "s-active-express", "s-active-pro", "s-renouvellement", "s-echec", "s-no-network"
        )
    }
}
