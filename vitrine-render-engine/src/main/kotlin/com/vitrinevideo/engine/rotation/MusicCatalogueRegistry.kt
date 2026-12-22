package com.vitrinevideo.engine.rotation

import com.vitrinevideo.engine.audio.GlobalMusicCatalog
import com.vitrinevideo.engine.interpreter.AudioProfileSpec
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage
import java.security.MessageDigest

/** One exact global-catalog version selected by a target package's approved audio profile. */
data class MusicTrackSelection(
    val musicTrackId: String,
    val catalogueNumber: Int,
    val title: String,
    val credit: String,
    val licenceId: String,
    val assetSha256: String,
    val sourceTemplateId: String,
    val track: GlobalMusicCatalog.Track,
    val version: GlobalMusicCatalog.Version,
    val approvedTrackNumber: Int,
    val key: String
)

data class MusicEligibilityReport(
    val targetTemplateId: String,
    val catalogueVersion: String,
    val eligible: List<MusicTrackSelection>,
    val excludedReasons: Map<String, String>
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
            for (version in track.versions) {
                val approved = approvedByHash[version.sha256.lowercase()]
                if (approved == null) continue
                val key = "${track.stableId}:${version.sha256.lowercase()}"
                when {
                    track.license.isBlank() -> excluded[key] = "licence absente"
                    version.playableDurationSec + 0.001 < requiredDurationSec -> excluded[key] = "durée jouable insuffisante"
                    approved.number !in profile.approvedNumbers -> excluded[key] = "piste absente de la sélection approuvée"
                    else -> candidates += MusicTrackSelection(
                        musicTrackId = track.stableId,
                        catalogueNumber = track.number,
                        title = track.title,
                        credit = track.credit,
                        licenceId = track.license,
                        assetSha256 = version.sha256,
                        sourceTemplateId = version.sourceTemplate,
                        track = track,
                        version = version,
                        approvedTrackNumber = approved.number,
                        key = key
                    )
                }
            }
        }
        val deduplicated = candidates
            .distinctBy { it.key }
            .sortedWith(compareBy<MusicTrackSelection> { it.catalogueNumber }.thenBy { it.assetSha256 })
        if (deduplicated.isEmpty() && excluded.isEmpty()) {
            excluded["intersection"] = "aucune piste approuvée ne possède une version du catalogue global"
        }
        return MusicEligibilityReport(targetTemplateId, catalogueVersion, deduplicated, excluded)
    }

    fun fingerprint(pool: List<MusicTrackSelection>): String = sha256(
        pool.joinToString("\u001f") { "${it.key}|${it.musicTrackId}|${it.assetSha256}|${it.licenceId}" }.toByteArray()
    )

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
}
