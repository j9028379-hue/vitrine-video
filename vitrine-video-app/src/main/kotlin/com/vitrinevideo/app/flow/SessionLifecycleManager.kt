package com.vitrinevideo.app.flow

import com.vitrinevideo.engine.capture.CaptureSessionState
import com.vitrinevideo.engine.capture.SceneCaptureDescriptor
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage
import com.vitrinevideo.engine.timeline.PreFlightValidator
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

enum class CreationSessionStatus {
    DRAFT,
    RECORDING,
    READY_FOR_RENDER,
    RENDERING,
    FAILED_PRESERVED,
    COMPLETED_CLEANED
}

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
 * 2. Confirmed Media3 render + verified final MP4 + permanent save closes the session, deletes all 4 temporary
 *    scene videos (S1..S4), clears temporary responses/checkpoint, resets S1..S4 state, and prepares a fresh blank session.
 * 3. Permanent published MP4s (`vitrine_exports/<creation_id>/Film.mp4` and `Movies/VitrineVideo/<file>.mp4`) are NEVER deleted.
 * 4. Failed renders preserve the current `creation_id`, S1..S4 clips, and merchant responses for immediate or post-restart retry.
 * 5. Closed session IDs and consumed capture SHA-256 hashes are tracked so old captures can never leak into a new creation.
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
    val uiCheckpointFile = File(checkpointsDir, "ui_checkpoint.json")

    private companion object {
        const val UI_CHECKPOINT_VERSION = 1
        const val MAX_UI_CHECKPOINT_CHARS = 128 * 1024
    }

    var creationId: String = UUID.randomUUID().toString()
        private set
    var templateId: String = "COMMERCE-T3"
        private set
    var status: CreationSessionStatus = CreationSessionStatus.DRAFT
        private set

    /**
     * Vrai uniquement si initialize() a restauré une création inachevée
     * (checkpoint de session ou identité UI) : c'est la marque explicite
     * d'une reprise après mort du processus, par opposition à un démarrage
     * normal. La restauration UI poussée au pont ne doit se produire que
     * dans ce cas — jamais pendant une navigation ordinaire.
     */
    var restoredAtInitialize: Boolean = false
        private set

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

        val restored = tryRestoreUnfinishedCheckpoint() || tryRestoreUiCheckpointIdentity()
        restoredAtInitialize = restored
        sweepOrphanedTempSessions(keepSessionId = if (restored) creationId else null)
        if (!restored) {
            startNewBlankSession(templateId)
        }
        return restored
    }

    fun getClosedSessionIds(): Set<String> = closedSessionIds.toSet()

    fun getConsumedCaptureHashes(): Set<String> = consumedCaptureHashes.toSet()

    /**
     * Starts a blank session when the merchant explicitly selects a different template.
     * Beauty format cards always start fresh, even when the same specialty/format was used
     * before; a previous beauty session must never repopulate the new form or capture flow.
     */
    fun selectTemplate(newTemplateId: String) {
        require(TemplateCatalogue.isSupported(newTemplateId)) { "Gabarit non pris en charge: $newTemplateId" }
        if (templateId != newTemplateId || newTemplateId in TemplateCatalogue.BEAUTY_IDS) {
            startNewBlankSession(newTemplateId)
        }
    }

    /**
     * Installs engine-derived capture requirements before the merchant can accept a scene.
     * Previously accepted takes are re-checked; any non-conforming take is demoted so the
     * "4 scenes ready" button can never appear on an unrenderable session.
     */
    fun configureForPackage(pkg: LoadedTemplatePackage) {
        // §6-V18.9 — les sessions Beauty acceptent leur package source canonique
        // via la table de liaison explicite (logique de session inchangée).
        if (pkg.templateId != templateId &&
            !com.vitrinevideo.engine.interpreter.BeautyT1ContractParser.isCompatiblePackageIdentity(pkg.templateId, templateId) &&
            !BeautyTemplatePackageBinding.isAllowedBinding(templateId, pkg.templateId)) return
        progression.configureRequirements(pkg)
        val invalid = progression.invalidReadySceneIndexes()
        if (invalid.isNotEmpty()) {
            invalid.forEach { progression.retakeScene(it) }
            status = CreationSessionStatus.RECORDING
            persistActiveCheckpoint()
        }
    }

    fun currentSessionCaptureDir(): File =
        File(File(sessionsRootDir, creationId), "captures").apply { mkdirs() }

    fun allocateSceneCaptureFile(sceneId: String): File =
        File(currentSessionCaptureDir(), "${sceneId}_${System.currentTimeMillis()}.mp4")

    fun updateResponses(newResponses: Map<String, String>) {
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
            val sessionDirCanonical = runCatching { File(sessionsRootDir, creationId).canonicalPath }.getOrNull()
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
     * Vérifie, AVANT toute acceptation, que la prise en attente de cette scène
     * appartient à la session active : existence, confinement sous le dossier
     * de session, fichier lisible et empreinte SHA-256 recônfirmée. Aucun moteur
     * historique n'est modifié ; refus explicite sinon (null = prise vérifiée).
     */
    fun verifyTakeIntegrity(sceneIndex: Int): String? {
        val take = progression.getReviewableTake(sceneIndex) ?: return "NO_PENDING_TAKE"
        val file = File(take.filePath)
        val sessionDir = runCatching { File(sessionsRootDir, creationId).canonicalPath }.getOrNull()
            ?: return "SESSION_DIR_UNRESOLVABLE"
        val canonical = runCatching { file.canonicalPath }.getOrNull() ?: return "TAKE_PATH_UNRESOLVABLE"
        if (canonical != sessionDir && !canonical.startsWith(sessionDir + File.separator)) {
            return "TAKE_OUTSIDE_SESSION"
        }
        if (!file.isFile) return "TAKE_MISSING"
        val actual = runCatching { PreFlightValidator.sha256File(file) }.getOrNull() ?: return "TAKE_UNREADABLE"
        if (!actual.equals(take.sha256, ignoreCase = true)) return "TAKE_SHA_MISMATCH"
        return null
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
     * Closes `creationId`, deletes ONLY temporary S1..S4 clips & active checkpoint,
     * records consumed IDs/hashes, resets S1..S4 & answers, and prepares a fresh blank session.
     * NEVER touches `finalMp4File` or public MediaStore copies.
     */
    fun onRenderSucceededAndVerified(finalMp4File: File, publishedLocation: String): String {
        require(finalMp4File.exists() && finalMp4File.isFile && finalMp4File.length() > 0L) {
            "Le MP4 final vérifié doit exister avant la clôture de session: ${finalMp4File.path}"
        }
        // §2 CONFIDENTIALITÉ : le MP4 final est conservé dans l'espace PRIVÉ de
        // l'application. `publishedLocation` peut être vide : cela signifie qu'aucun
        // export public (galerie / partage) n'a été effectué. L'export public se
        // produit uniquement sur une action explicite (ENREGISTRER / PARTAGER) après
        // la clôture. On ne exige donc PAS un emplacement public ici.
        // La confidentialité est garantie par la conservation privée + le registre.
        //
        // INTÉGRITÉ : avant de supprimer les prises temporaires, on recalcule
        // l'empreinte SHA-256 du MP4 privé produit et on exige qu'elle soit
        // confirmée (non vide). Les prises temporaires ne sont supprimées QU'APRÈS
        // cette confirmation : si le fichier est corrompu ou illisible, on refuse
        // la clôture au lieu d'effacer les sources de la création.
        val confirmedFingerprint = runCatching {
            com.vitrinevideo.engine.timeline.PreFlightValidator.sha256File(finalMp4File)
        }.getOrNull()
        require(confirmedFingerprint != null && confirmedFingerprint.isNotBlank()) {
            "L'intégrité du MP4 final privé n'a pas pu être confirmée (SHA-256 incalculable) avant la clôture: ${finalMp4File.path}"
        }

        val completedId = creationId
        closedSessionIds += completedId
        for (take in progression.allValidatedTakes()) {
            if (take.sha256.isNotBlank()) {
                consumedCaptureHashes += take.sha256.lowercase()
            }
        }
        trimAndSaveClosedRegistry()

        // Delete ONLY temporary scene captures and work state for completedId
        File(sessionsRootDir, completedId).deleteRecursively()
        File(legacyCapturesRootDir, completedId).deleteRecursively()
        activeCheckpointFile.delete()
        legacyCheckpointFile.delete()

        // Reset state cleanly and prepare a brand-new blank session
        progression.clearAll()
        responses.clear()
        creationId = UUID.randomUUID().toString()
        status = CreationSessionStatus.DRAFT
        return completedId
    }

    /**
     * Abandonne la création courante depuis la prévisualisation Sandbox
     * (« Quitter ce modèle ? ») : les prises et le checkpoint sont supprimés,
     * l'identité de création est renouvelée. Les réponses du commerçant sont
     * conservées, conformément à la maquette (seules les scènes sont effacées).
     * Même contrat que startNewBlankSession, sans effacer les réponses.
     *
     * SÉCURITÉ : chaque suppression est vérifiée. Un échec de suppression est
     * JAMAIS ignoré : l'abandon ne se termine pas, l'identité et l'état de la
     * création restent récupérables, et l'appelant doit afficher une erreur
     * honnête dans la Sandbox au lieu de quitter « comme si » réussi.
     *
     * @return true uniquement si TOUS les artefacts de la création ont été
     *   effectivement supprimés et vérifiés ; false sinon (état conservé).
     */
    fun abandonActiveCreation(): Boolean {
        val previousId = creationId
        val failures = deleteCreationArtifacts(previousId)
        if (failures.isNotEmpty()) {
            // Échec honnête : on ne déclare PAS l'abandon terminé. La création
            // et ses prises restent intactes et récupérables.
            android.util.Log.e(
                "VitrineSession",
                "abandonActiveCreation failed, creation kept recoverable: ${failures.joinToString("; ")}"
            )
            return false
        }

        progression.clearAll()
        progression.clearRequirements()
        creationId = UUID.randomUUID().toString()
        status = CreationSessionStatus.DRAFT
        // Pas de réécriture de checkpoint ici : comme startNewBlankSession, on
        // laisse le checkpoint supprimé ; la prochaine persistance naturelle
        // (nouvelle prise, acceptation, rendu) recréera un état cohérent.
        return true
    }

    /**
     * Explicitly abandons the current draft (e.g., user cancels or starts over) and starts a blank session.
     *
     * Même principe de sécurité que abandonActiveCreation : une suppression qui
     * échoue n'est JAMAIS ignorée. En cas d'échec de suppression, l'état précédent
     * (progression, réponses, identifiant de création) reste **intact et récupérable** :
     * aucune donnée n'est effacée et l'identifiant n'est pas renouvelé. La fonction
     * retourne alors false et l'appelant doit traiter l'erreur explicitement
     * (afficher un message honnête) au lieu de continuer « comme si » réussi.
     *
     * @return true uniquement si TOUS les artefacts de la création ont été
     *   effectivement supprimés et vérifiés, et qu'une nouvelle session vierge
     *   a été initialisée ; false sinon (état conservé, aucune modification).
     */
    fun startNewBlankSession(newTemplateId: String = templateId): Boolean {
        val previousId = creationId
        val failures = deleteCreationArtifacts(previousId)
        if (failures.isNotEmpty()) {
            // Échec honnête : on ne déclare PAS la suppression réussie. La
            // progression, les réponses et l'identifiant de création restent
            // intacts et récupérables. L'appelant doit traiter cette erreur.
            android.util.Log.e(
                "VitrineSession",
                "startNewBlankSession cleanup failed, previous state kept recoverable: ${failures.joinToString("; ")}"
            )
            return false
        }

        progression.clearAll()
        progression.clearRequirements()
        responses.clear()
        templateId = newTemplateId
        creationId = UUID.randomUUID().toString()
        status = CreationSessionStatus.DRAFT
        // Une nouvelle création ne doit jamais hériter de l'écran, des champs
        // ou du scroll de la précédente : son checkpoint UI est effacé avec elle.
        clearUiCheckpoint()
        return true
    }

    /**
     * Supprime et VÉRIFIE chaque artefact de la création (dossiers de prises
     * temporaires et checkpoints). Retourne la liste des chemins qui n'ont pas
     * pu être supprimés/vérifiés ; liste vide = tout a été confirmé.
     */
    private fun deleteCreationArtifacts(previousId: String): List<String> {
        val targets = listOf(
            File(sessionsRootDir, previousId),
            File(legacyCapturesRootDir, previousId),
            activeCheckpointFile,
            legacyCheckpointFile
        )
        val failures = mutableListOf<String>()
        for (target in targets) {
            if (!target.exists()) continue
            if (!target.deleteRecursively()) failures.add(target.absolutePath)
            if (target.exists()) failures.add(target.absolutePath)
        }
        return failures
    }

    fun persistActiveCheckpoint() {
        if (status == CreationSessionStatus.COMPLETED_CLEANED) {
            activeCheckpointFile.delete()
            uiCheckpointFile.delete()
            return
        }
        runCatching {
            checkpointsDir.mkdirs()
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
                put("status", status.name)
                put("session_state", mappedState.name)
                put("responses", JSONObject().apply {
                    for ((k, v) in responses) put(k, v)
                })
                put("captures", JSONArray().apply {
                    for (t in progression.allValidatedTakes()) {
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
                            put("source", t.source.name)
                            put("validated_by_merchant", t.validatedByMerchant)
                            put("recorded_at_epoch_ms", t.recordedAtEpochMs)
                        })
                    }
                })
            }
            writeJsonAtomically(activeCheckpointFile, root.toString(2))
        }
    }

    /**
     * Écriture atomique tmp+rename (+fsync) : une mort en pleine écriture
     * laisse l'ancien fichier intact, jamais un JSON tronqué.
     */
    private fun writeJsonAtomically(target: File, content: String) {
        runCatching {
            target.parentFile?.mkdirs()
            val tmp = File(target.parentFile, target.name + ".tmp")
            tmp.outputStream().use { out ->
                out.write(content.toByteArray(Charsets.UTF_8))
                out.flush()
                runCatching { out.fd.sync() }
            }
            if (!tmp.renameTo(target)) {
                target.delete()
                tmp.renameTo(target)
            }
        }.onFailure {
            android.util.Log.w("VitrineSession", "writeJsonAtomically failed for ${target.name}: ${it.message}")
        }
    }

    /**
     * Checkpoint UI durable (C4) : écran exact, paramètres du tunnel, champs
     * en cours de saisie et scroll, tels que produits par le pont JS.
     * Enveloppe versionnée, taille bornée, aucune copie vidéo (les prises
     * validées restent décrites par le checkpoint de session). Un checkpoint
     * d'une autre création est refusé : jamais de mélange entre créations.
     */
    fun saveUiCheckpoint(uiStateJson: String) {
        if (uiStateJson.length > MAX_UI_CHECKPOINT_CHARS) {
            android.util.Log.w(
                "VitrineSession",
                "saveUiCheckpoint ignored: payload too large (${uiStateJson.length} chars)"
            )
            return
        }
        val parsed = runCatching { JSONObject(uiStateJson) }.getOrNull() ?: return
        val foreignCreationId = parsed.optString("creationId", "").trim()
        if (foreignCreationId.isNotBlank() && foreignCreationId != creationId) {
            android.util.Log.w("VitrineSession", "saveUiCheckpoint ignored: foreign creationId")
            return
        }
        val envelope = JSONObject().apply {
            put("version", UI_CHECKPOINT_VERSION)
            put("saved_at_epoch_ms", System.currentTimeMillis())
            put("creation_id", creationId)
            put("ui_state", parsed)
        }
        writeJsonAtomically(uiCheckpointFile, envelope.toString())
    }

    /**
     * Lit le checkpoint UI s'il est présent, versionné et sain ; sinon null.
     * Un fichier corrompu ou d'une autre version est supprimé pour ne pas
     * boucler dessus à chaque démarrage.
     */
    fun loadUiCheckpoint(): JSONObject? {
        if (!uiCheckpointFile.isFile) return null
        val envelope = runCatching { JSONObject(uiCheckpointFile.readText()) }.getOrNull()
        val uiState = if (envelope != null && envelope.optInt("version", -1) == UI_CHECKPOINT_VERSION) {
            envelope.optJSONObject("ui_state")
        } else {
            null
        }
        if (uiState == null) {
            runCatching { uiCheckpointFile.delete() }
        }
        return uiState
    }

    fun clearUiCheckpoint() {
        runCatching {
            uiCheckpointFile.delete()
            File(checkpointsDir, uiCheckpointFile.name + ".tmp").delete()
        }
    }

    /**
     * Reprise précoce (C4) : les écrans amont du tunnel (langue, secteur,
     * spécialité, modèle…) n'écrivent encore ni réponses ni prises, donc
     * aucun checkpoint de session. Si un checkpoint UI durable décrit une
     * création en cours, on en restaure l'identité (création + gabarit) pour
     * que le pont retrouve exactement la même création ; réponses, champs
     * et scroll sont ensuite restaurés par le pont depuis le même checkpoint.
     */
    private fun tryRestoreUiCheckpointIdentity(): Boolean {
        val ui = loadUiCheckpoint() ?: return false
        val savedId = ui.optString("creationId", "").trim()
        val savedTemplate = ui.optString("templateId", "").trim()
        val idOk = runCatching { UUID.fromString(savedId) }.isSuccess
        if (!idOk || savedId in closedSessionIds || !TemplateCatalogue.isSupported(savedTemplate)) {
            return false
        }
        creationId = savedId
        templateId = savedTemplate
        status = CreationSessionStatus.DRAFT
        return true
    }

    private fun tryRestoreUnfinishedCheckpoint(): Boolean {
        if (!activeCheckpointFile.exists()) return false
        return runCatching {
            val obj = JSONObject(activeCheckpointFile.readText())
            val savedId = obj.optString("creation_id", "").trim()
            val savedStatus = obj.optString("status", "")
            val legacyState = obj.optString("session_state", "")

            if (savedId.isBlank() ||
                savedId in closedSessionIds ||
                savedStatus == CreationSessionStatus.COMPLETED_CLEANED.name ||
                legacyState == CaptureSessionState.RENDERED.name
            ) {
                activeCheckpointFile.delete()
                return false
            }

            creationId = savedId
            templateId = obj.optString("template_id", "COMMERCE-T3")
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
            val expectedSessionDir = runCatching { currentSessionCaptureDir().canonicalPath }.getOrNull()
            val caps = obj.optJSONArray("captures")
            if (caps != null) {
                for (i in 0 until caps.length()) {
                    val c = caps.getJSONObject(i)
                    val path = c.optString("file_path", "")
                    val f = File(path)
                    val pathCanonical = runCatching { f.canonicalPath }.getOrNull()
                    val ownedBySession = expectedSessionDir != null && pathCanonical != null &&
                        pathCanonical.startsWith(expectedSessionDir)
                    val sourceName = c.optString("source", CaptureSource.CAMERAX_REAL.name)
                    val source = runCatching { CaptureSource.valueOf(sourceName) }.getOrNull()
                    if (ownedBySession &&
                        source == CaptureSource.CAMERAX_REAL &&
                        f.exists() &&
                        f.length() > 0L
                    ) {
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
                        if (take.sha256.lowercase() !in consumedCaptureHashes) {
                            progression.restoreValidatedTake(take)
                        }
                    }
                }
            }

            responses.isNotEmpty() || progression.allValidatedTakes().isNotEmpty()
        }.getOrElse {
            activeCheckpointFile.delete()
            false
        }
    }

    private fun sweepOrphanedTempSessions(keepSessionId: String?) {
        if (sessionsRootDir.exists()) {
            sessionsRootDir.listFiles()?.forEach { dir ->
                if (dir.isDirectory && dir.name != keepSessionId) {
                    dir.deleteRecursively()
                }
            }
        }
        // Clean legacy flat captures folder from pre-D47 builds
        if (legacyCapturesRootDir.exists()) {
            legacyCapturesRootDir.listFiles()?.forEach { dir ->
                if (dir.isDirectory && dir.name != keepSessionId) {
                    dir.deleteRecursively()
                }
            }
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
}
