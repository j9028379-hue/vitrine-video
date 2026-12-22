package com.vitrinevideo.engine.rotation

import com.vitrinevideo.engine.audio.GlobalMusicCatalog
import com.vitrinevideo.engine.interpreter.AudioProfileSpec
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage
import java.security.MessageDigest

/** One exact global-catalog version selected by a target package's approved audio profile. */
data class MusicTrackSelection(
    /** One stable song identity; audio versions are alternatives below, never extra slots. */
    val musicTrackId: String,
    val catalogueNumber: Int,
    val title: String,
    val credit: String,
    val licenceId: String,
    val assetSha256: String,
    val sourceTemplateId: String,
    val track: GlobalMusicCatalog.Track,
    /** Deterministically selected approved version for this stable song identity. */
    val version: GlobalMusicCatalog.Version,
    val approvedTrackNumber: Int,
    /** Every approved, playable version retained as an alternative of the same song. */
    val eligibleVersions: List<GlobalMusicCatalog.Version>,
    /** State-store key is stableTrackId, not stableTrackId:versionSha256. */
    val key: String
) {
    val stableTrackId: String get() = musicTrackId
}

data class MusicEligibilityReport(
    val targetTemplateId: String,
    val catalogueVersion: String,
    val eligible: List<MusicTrackSelection>,
    val excludedReasons: Map<String, String>,
    val eligibleStableTrackIds: Set<String> = eligible.map { it.stableTrackId }.toSet(),
    val eligibleVersionCount: Int = eligible.sumOf { it.eligibleVersions.size }
)

class MusicPoolBlockedException(val report: MusicEligibilityReport) : IllegalStateException(
    "MUSIC_ROTATION_POOL_BLOCKED: ${report.targetTemplateId} ne possède aucune piste globale explicitement éligible"
) {
    val code: String = "MUSIC_ROTATION_POOL_BLOCKED"
}

/**
 * Builds a target-specific pool by intersecting the real package approval profile with the
 * real global catalogue by content hash. A source-template label alone is never treated as
 * proof of compatibility; the package's approved track hash must match the catalog version.
 */
class MusicCatalogueRegistry(
    private val globalCatalog: GlobalMusicCatalog,
    val catalogueVersion: String = "global-${globalCatalog.catalogHash.take(20)}"
) {
    fun eligiblePool(
        targetTemplateId: String,
        targetPackage: LoadedTemplatePackage,
        requiredDurationSec: Double
    ): MusicEligibilityReport {
        val profile = targetPackage.audioProfile
        if (profile == null) {
            return MusicEligibilityReport(
                targetTemplateId, catalogueVersion, emptyList(),
                mapOf("audio_profile" to "target package has no parsed approved audio profile")
            )
        }
        return eligiblePool(targetTemplateId, targetPackage.templateId, profile, requiredDurationSec)
    }

    fun eligiblePool(
        targetTemplateId: String,
        sourcePackageTemplateId: String,
        profile: AudioProfileSpec,
        requiredDurationSec: Double
    ): MusicEligibilityReport {
        val approvedByHash = profile.tracks
            .filter { it.number in profile.approvedNumbers && it.sha256.isNotBlank() }
            .associateBy { it.sha256.lowercase() }
        val excluded = linkedMapOf<String, String>()
        val candidates = mutableListOf<MusicTrackSelection>()
        for (track in globalCatalog.tracks.sortedBy { it.number }) {
            val approvedVersions = track.versions.mapNotNull { version ->
                approvedByHash[version.sha256.lowercase()]?.let { approved -> version to approved }
            }
            if (approvedVersions.isEmpty()) continue
            if (track.license.isBlank()) {
                excluded[track.stableId] = "licence absente pour toutes les versions approuvées"
                continue
            }
            val playable = approvedVersions
                .filter { (version, _) -> version.playableDurationSec + 0.001 >= requiredDurationSec }
                .sortedBy { it.first.sha256 }
            if (playable.isEmpty()) {
                excluded[track.stableId] = "aucune version approuvée n'a la durée jouable requise"
                continue
            }
            // One rotation row per stableTrackId. The first hash is the deterministic
            // materialization choice; all other hashes remain explicit alternatives and are
            // included in the pool fingerprint without becoming extra song slots.
            val selected = playable.first()
            candidates += MusicTrackSelection(
                musicTrackId = track.stableId,
                catalogueNumber = track.number,
                title = track.title,
                credit = track.credit,
                licenceId = track.license,
                assetSha256 = selected.first.sha256,
                sourceTemplateId = selected.first.sourceTemplate,
                track = track,
                version = selected.first,
                approvedTrackNumber = selected.second.number,
                eligibleVersions = playable.map { it.first },
                key = track.stableId
            )
        }
        val stableIds = candidates.map { it.stableTrackId }
        require(stableIds.size == stableIds.distinct().size) {
            "Le pool musical contient plusieurs slots pour le même stableTrackId"
        }
        val ordered = candidates.sortedBy { it.catalogueNumber }
        if (ordered.isEmpty() && excluded.isEmpty()) {
            excluded["intersection"] = "aucune piste approuvée ne possède une version du catalogue global"
        }
        return MusicEligibilityReport(targetTemplateId, catalogueVersion, ordered, excluded)
    }

    fun fingerprint(pool: List<MusicTrackSelection>): String = sha256(
        pool.sortedBy { it.catalogueNumber }.joinToString("\u001f") {
            "${it.stableTrackId}|${it.licenceId}|" +
                it.eligibleVersions.map { version ->
                    "${version.sha256}:${version.sourceTemplate}:${version.playableDurationSec}"
                }.sorted().joinToString(",")
        }.toByteArray()
    )

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
}
