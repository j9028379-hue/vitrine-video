package com.vitrinevideo.engine.interpreter

import org.json.JSONArray
import org.json.JSONObject

/**
 * Audit identity for one render assignment. These fields are deliberately not collapsed:
 * the selected business template, donor style, adapter, music, creation and request each
 * have a different lifecycle and retry key.
 */
data class RenderRotationMetadata(
    val targetTemplateId: String,
    val sourceStyleTemplateId: String,
    val montageProfileId: String,
    val adapterId: String,
    val rotationSlot: Int,
    val rotationCatalogueVersion: String,
    val rotationReservationId: String,
    val creationId: String,
    val requestId: String,
    val fourValidatedTakeIds: List<String>,
    val musicTrackId: String,
    val musicAssetSha256: String,
    val musicLicenceId: String,
    val musicCatalogueVersion: String,
    val musicRotationSlot: Int,
    val musicRotationReservationId: String,
    val audioProfileId: String? = null,
    val voiceDuckingProfileId: String? = null
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("targetTemplateId", targetTemplateId)
        put("sourceStyleTemplateId", sourceStyleTemplateId)
        put("montageProfileId", montageProfileId)
        put("adapterId", adapterId)
        put("rotationSlot", rotationSlot)
        put("rotationCatalogueVersion", rotationCatalogueVersion)
        put("rotationReservationId", rotationReservationId)
        put("creationId", creationId)
        put("requestId", requestId)
        put("fourValidatedTakeIds", JSONArray(fourValidatedTakeIds))
        put("musicTrackId", musicTrackId)
        put("musicAssetSha256", musicAssetSha256)
        put("musicLicenceId", musicLicenceId)
        put("musicCatalogueVersion", musicCatalogueVersion)
        put("musicRotationSlot", musicRotationSlot)
        put("musicRotationReservationId", musicRotationReservationId)
        if (!audioProfileId.isNullOrBlank()) put("audioProfileId", audioProfileId)
        if (!voiceDuckingProfileId.isNullOrBlank()) put("voiceDuckingProfileId", voiceDuckingProfileId)
    }
}
