package com.vitrinevideo.engine.rotation

import com.vitrinevideo.engine.interpreter.RenderPlan
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage
import java.security.MessageDigest

/** The two independent reservations attached to one render preparation. */
data class RotationAssignment(
    val targetTemplateId: String,
    val creationId: String,
    val requestId: String,
    val rotationReservationId: String,
    val montage: AdaptedMontageProfile,
    val music: MusicTrackSelection,
    val montageReservation: StoredRotationReservation,
    val musicReservation: StoredRotationReservation,
    val montageCatalogueVersion: String,
    val musicCatalogueVersion: String,
    val montageProfileIds: List<String>,
    val musicTrackKeys: List<String>,
    val musicPool: List<MusicTrackSelection> = listOf(music)
) {
    val effectivePlan: RenderPlan get() = montage.adaptedPlan

    fun toMetadata(
        fourValidatedTakeIds: List<String>,
        voiceDuckingProfileId: String?
    ): com.vitrinevideo.engine.interpreter.RenderRotationMetadata =
        com.vitrinevideo.engine.interpreter.RenderRotationMetadata(
            targetTemplateId = targetTemplateId,
            sourceStyleTemplateId = montage.sourceStyleTemplateId,
            montageProfileId = montage.montageProfileId,
            adapterId = montage.adapterId,
            rotationSlot = montageReservation.rotationSlot,
            rotationCatalogueVersion = montageCatalogueVersion,
            rotationReservationId = rotationReservationId,
            creationId = creationId,
            requestId = requestId,
            fourValidatedTakeIds = fourValidatedTakeIds,
            musicTrackId = music.musicTrackId,
            musicAssetSha256 = music.assetSha256,
            musicLicenceId = music.licenceId,
            musicCatalogueVersion = musicCatalogueVersion,
            musicRotationSlot = musicReservation.rotationSlot,
            musicRotationReservationId = musicReservation.reservationId,
            audioProfileId = voiceDuckingProfileId,
            voiceDuckingProfileId = voiceDuckingProfileId
        )
}

/**
 * Universal assignment policy. It has no random branch: both candidate lists are stable and
 * both pointers are persisted by targetTemplateId in [RotationStateStore].
 */
class RenderRotationCoordinator(
    private val compatibilityRegistry: TemplateMontageCompatibilityRegistry,
    private val musicRegistry: MusicCatalogueRegistry,
    private val stateStore: RotationStateStore
) : AutoCloseable {
    fun reserve(
        targetTemplateId: String,
        targetPackage: LoadedTemplatePackage,
        creationId: String,
        requestId: String,
        responses: Map<String, String>,
        requiredDurationSec: Double
    ): RotationAssignment {
        require(targetTemplateId.isNotBlank() && creationId.isNotBlank() && requestId.isNotBlank())
        val coverage = compatibilityRegistry.requireCoverage(targetTemplateId, targetPackage, responses)
        // Coverage order is the durable recipe order: native slot 1 followed by the real
        // donor profiles in registry order. Do not sort by package name here; changing names
        // must not change rotation slots, and no synthetic recipe may fill the rotation.
        val profiles = coverage.validProfiles
            .distinctBy { it.creativeFingerprint }
            .let { ordered ->
                val native = ordered.filter { it.sourceStyleTemplateId == targetPackage.templateId }
                native + ordered.filterNot { it.sourceStyleTemplateId == targetPackage.templateId }
            }
        require(profiles.size >= 12) { "La rotation exige douze empreintes de plan effectif distinctes" }
        require(profiles.firstOrNull()?.sourceStyleTemplateId == targetPackage.templateId) {
            "Le slot 1 de montage doit être le RenderPlan natif de ${targetPackage.templateId}"
        }
        val montageIds = profiles.map { it.montageProfileId }
        val montageFingerprint = sha256(montageIds.joinToString("\u001f").toByteArray())
        val musicReport = musicRegistry.eligiblePool(targetTemplateId, targetPackage, requiredDurationSec)
        if (musicReport.eligible.isEmpty()) throw MusicPoolBlockedException(musicReport)
        val musicKeys = musicReport.eligible.map { it.key }
        val montageReservation = stateStore.reserveMontage(
            targetTemplateId = targetTemplateId,
            creationId = creationId,
            requestId = requestId,
            catalogueVersion = compatibilityRegistry.catalogueVersion,
            compatibilityFingerprint = montageFingerprint,
            profileIds = montageIds
        )
        val musicReservation = try {
            stateStore.reserveMusic(
                targetTemplateId = targetTemplateId,
                creationId = creationId,
                requestId = requestId,
                catalogueVersion = musicReport.catalogueVersion,
                eligibleFingerprint = musicRegistry.fingerprint(musicReport.eligible),
                trackKeys = musicKeys
            )
        } catch (failure: Throwable) {
            release(montageReservation, null)
            throw failure
        }
        return try {
            val reservationId = stableReservationId(targetTemplateId, creationId)
            val montage = profiles.firstOrNull { it.montageProfileId == montageReservation.selectedId }
                ?: throw IllegalStateException("Profil réservé absent du catalogue compatible")
            val music = musicReport.eligible.firstOrNull { it.key == musicReservation.selectedId }
                ?: throw IllegalStateException("Piste réservée absente du pool musical")
            RotationAssignment(
                targetTemplateId = targetTemplateId,
                creationId = creationId,
                requestId = requestId,
                rotationReservationId = reservationId,
                montage = montage,
                music = music,
                montageReservation = montageReservation,
                musicReservation = musicReservation,
                montageCatalogueVersion = compatibilityRegistry.catalogueVersion,
                musicCatalogueVersion = musicReport.catalogueVersion,
                montageProfileIds = montageIds,
                musicTrackKeys = musicKeys,
                musicPool = musicReport.eligible
            )
        } catch (failure: Throwable) {
            release(montageReservation, musicReservation)
            throw failure
        }
    }

    /** Records the song really used when the reserved one could not be read. */
    fun useMusic(assignment: RotationAssignment, song: MusicTrackSelection): RotationAssignment {
        if (song.key == assignment.music.key) return assignment
        val slot = assignment.musicTrackKeys.indexOf(song.key) + 1
        require(slot > 0) { "Piste de repli absente du pool musical" }
        return assignment.copy(
            music = song,
            musicReservation = stateStore.reassignMusic(
                assignment.musicReservation, song.key, slot,
                RotationCycle.passedOver(assignment.musicTrackKeys, assignment.music.key, song.key)
            )
        )
    }

    /** What this template has used so far, for the audit files written next to the video. */
    fun usage(assignment: RotationAssignment): RotationUsage? =
        stateStore.usage(assignment.targetTemplateId, assignment.montageProfileIds, assignment.musicTrackKeys)

    /** Releases pending rows only; committed deliveries are deliberately untouched. */
    fun release(assignment: RotationAssignment?) {
        if (assignment == null) return
        release(assignment.montageReservation, assignment.musicReservation)
    }

    private fun release(montage: StoredRotationReservation?, music: StoredRotationReservation?) {
        when (stateStore) {
            is AndroidRotationStateStore -> {
                montage?.let { stateStore.releaseMontage(it) }
                music?.let { stateStore.releaseMusic(it) }
            }
            else -> {
                montage?.let { stateStore.release(it) }
                music?.let { stateStore.release(it) }
            }
        }
    }

    override fun close() = stateStore.close()

    fun commitAfterVerifiedRender(
        assignment: RotationAssignment,
        resultSha256: String,
        fourValidatedTakeIds: List<String>
    ) {
        require(resultSha256.matches(Regex("[0-9a-fA-F]{64}"))) { "SHA-256 final absent avant commit de rotation" }
        require(fourValidatedTakeIds.size == 4 && fourValidatedTakeIds.distinct().size == 4)
        // A retry after a committed delivery receives the durable selection back from
        // reserve(). Its reservation rows were deleted by the original atomic commit, so
        // recording a second verifier proof would incorrectly fail with "reservation absent".
        // The stored delivery hash is the idempotency proof for this path.
        if (assignment.montageReservation.alreadyCommitted || assignment.musicReservation.alreadyCommitted) {
            require(assignment.montageReservation.alreadyCommitted && assignment.musicReservation.alreadyCommitted) {
                "Les réservations montage et musique doivent être committées ensemble"
            }
            require(assignment.montageReservation.verifiedResultSha256.equals(resultSha256, ignoreCase = true) &&
                assignment.musicReservation.verifiedResultSha256.equals(resultSha256, ignoreCase = true)) {
                "Le retry fournit un résultat différent de la livraison déjà committée"
            }
            return
        }
        stateStore.recordVerifiedResult(
            targetTemplateId = assignment.targetTemplateId,
            creationId = assignment.creationId,
            montageReservationId = assignment.montageReservation.reservationId,
            musicReservationId = assignment.musicReservation.reservationId,
            resultSha256 = resultSha256
        )
        stateStore.commit(
            targetTemplateId = assignment.targetTemplateId,
            creationId = assignment.creationId,
            rotationReservationId = assignment.rotationReservationId,
            montage = assignment.montageReservation,
            music = assignment.musicReservation,
            resultSha256 = resultSha256,
            profileIds = assignment.montageProfileIds,
            trackKeys = assignment.musicTrackKeys,
            fourValidatedTakeIds = fourValidatedTakeIds
        )
    }

    private fun stableReservationId(targetTemplateId: String, creationId: String): String =
        "rotation_" + sha256("$targetTemplateId\u001f$creationId".toByteArray()).take(32)

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
}
