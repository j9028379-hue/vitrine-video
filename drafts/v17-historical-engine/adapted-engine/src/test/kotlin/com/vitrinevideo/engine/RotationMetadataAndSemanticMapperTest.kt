package com.vitrinevideo.engine

import com.vitrinevideo.engine.form.TemplateFormQuestion
import com.vitrinevideo.engine.form.TemplateFormSpec
import com.vitrinevideo.engine.interpreter.RenderRotationMetadata
import com.vitrinevideo.engine.rotation.SemanticAnswerMapper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RotationMetadataAndSemanticMapperTest {
    @Test
    fun mapperUsesOnlyTargetFormKeysAndNeverInventsMissingValues() {
        val form = TemplateFormSpec(
            title = "target",
            questions = listOf(
                TemplateFormQuestion("salon", "Nom du salon", "", true, "texte"),
                TemplateFormQuestion("ville", "Ville", "", true, "texte"),
                TemplateFormQuestion("contact", "WhatsApp", "", true, "texte")
            )
        )
        val mapped = SemanticAnswerMapper.map(
            targetTemplateId = "BEAUTE-COIFFEUSE-T2",
            form = form,
            responses = mapOf("salon" to "Atelier Kandi", "ville" to "Kandi", "contact" to "")
        )

        assertEquals("Atelier Kandi", mapped.value("merchant_name"))
        assertEquals("Kandi", mapped.value("location"))
        assertEquals("contact", mapped.key("whatsapp"))
        assertTrue(mapped.value("whatsapp") == null)
        assertFalse(mapped.valuesByRole.values.any { it == "null" })
    }

    @Test
    fun auditMetadataKeepsBusinessStyleMusicAndTakeIdentitiesSeparate() {
        val metadata = RenderRotationMetadata(
            targetTemplateId = "COMMERCE-T3",
            sourceStyleTemplateId = "RESTAURATION-T5",
            montageProfileId = "montage_hash",
            adapterId = "adapter_semantic_v1",
            rotationSlot = 2,
            rotationCatalogueVersion = "montage-v1",
            rotationReservationId = "rotation-creation",
            creationId = "creation-1",
            requestId = "request-1",
            fourValidatedTakeIds = listOf("take-1", "take-2", "take-3", "take-4"),
            musicTrackId = "pixabay:300338",
            musicAssetSha256 = "a".repeat(64),
            musicLicenceId = "Pixabay Content License",
            musicCatalogueVersion = "global-v1",
            musicRotationSlot = 3,
            musicRotationReservationId = "music-reservation",
            audioProfileId = "audio-profile",
            voiceDuckingProfileId = "audio-profile"
        )
        val json = metadata.toJson()
        assertEquals("COMMERCE-T3", json.getString("targetTemplateId"))
        assertEquals("RESTAURATION-T5", json.getString("sourceStyleTemplateId"))
        assertEquals("request-1", json.getString("requestId"))
        assertEquals(4, json.getJSONArray("fourValidatedTakeIds").length())
        assertEquals("pixabay:300338", json.getString("musicTrackId"))
    }
}
