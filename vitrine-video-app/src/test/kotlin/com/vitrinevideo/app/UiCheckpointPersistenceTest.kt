package com.vitrinevideo.app

import com.vitrinevideo.app.flow.SessionLifecycleManager
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

/**
 * C4 — checkpoint UI durable : enveloppe versionnée, écriture atomique
 * (tmp+rename, jamais de JSON tronqué), borne de taille, refus d'un
 * checkpoint d'une autre création, corruption tolérée (repart propre),
 * reprise d'identité au démarrage et effacement quand la création change
 * ou se termine. Aucune copie vidéo n'est impliquée : uniquement le JSON
 * produit par le pont.
 */
class UiCheckpointPersistenceTest {

    private fun tempDir(): File = Files.createTempDirectory("vitrine-ui-checkpoint").toFile()

    private fun uiJson(creationId: String, templateId: String = "BEAUTE-COIFFEUR-T2"): String =
        JSONObject().apply {
            put("screenId", "s-questions")
            put("creationId", creationId)
            put("language", "fr")
            put("sector", "beaute")
            put("specialty", "coiffeur")
            put("format", "b2")
            put("templateId", templateId)
            put("country", "BJ")
            put("sceneIndex", 1)
            put("scrollY", 240)
            put("inputs", JSONObject().apply { put("q-nom", "Studio Vitrine") })
            put("answers", JSONObject().apply { put("nom", "Studio Vitrine") })
        }.toString()

    @Test
    fun saveThenLoadRoundTripsUiState() {
        val manager = SessionLifecycleManager(tempDir())
        manager.saveUiCheckpoint(uiJson(manager.creationId))

        val loaded = manager.loadUiCheckpoint()
        assertNotNull(loaded)
        assertEquals("s-questions", loaded!!.optString("screenId"))
        assertEquals("beaute", loaded.optString("sector"))
        assertEquals("b2", loaded.optString("format"))
        assertEquals(240, loaded.optInt("scrollY"))
        assertEquals(
            "Studio Vitrine",
            loaded.optJSONObject("inputs")!!.optString("q-nom")
        )
    }

    @Test
    fun saveIsAtomicWrappedAndLeavesNoTempFile() {
        val dir = tempDir()
        val manager = SessionLifecycleManager(dir)
        manager.saveUiCheckpoint(uiJson(manager.creationId))

        assertTrue(manager.uiCheckpointFile.isFile)
        assertFalse(
            "le fichier temporaire atomique ne doit pas subsister",
            File(dir, "checkpoints/ui_checkpoint.json.tmp").exists()
        )
        val envelope = JSONObject(manager.uiCheckpointFile.readText())
        assertEquals(1, envelope.optInt("version"))
        assertTrue(envelope.has("saved_at_epoch_ms"))
        assertEquals(manager.creationId, envelope.optString("creation_id"))
        assertEquals("s-questions", envelope.optJSONObject("ui_state")!!.optString("screenId"))
    }

    @Test
    fun foreignCreationCheckpointIsRejected() {
        val manager = SessionLifecycleManager(tempDir())
        manager.saveUiCheckpoint(uiJson("123e4567-e89b-12d3-a456-426614174000"))

        assertNull(manager.loadUiCheckpoint())
        assertFalse(manager.uiCheckpointFile.exists())
    }

    @Test
    fun oversizedPayloadIsIgnored() {
        val manager = SessionLifecycleManager(tempDir())
        val huge = uiJson(manager.creationId).let { base ->
            base.dropLast(1) + ",\"pad\":\"" + "x".repeat(200_000) + "\"}"
        }
        manager.saveUiCheckpoint(huge)

        assertNull(manager.loadUiCheckpoint())
        assertFalse(manager.uiCheckpointFile.exists())
    }

    @Test
    fun corruptCheckpointIsDroppedAndDeleted() {
        val manager = SessionLifecycleManager(tempDir())
        manager.checkpointsDir.mkdirs()
        manager.uiCheckpointFile.writeText("{ceci n'est pas du json")

        assertNull(manager.loadUiCheckpoint())
        assertFalse("un checkpoint corrompu ne doit pas boucler au démarrage", manager.uiCheckpointFile.exists())
    }

    @Test
    fun unknownVersionIsDroppedAndDeleted() {
        val manager = SessionLifecycleManager(tempDir())
        manager.checkpointsDir.mkdirs()
        manager.uiCheckpointFile.writeText(
            JSONObject().apply {
                put("version", 999)
                put("ui_state", JSONObject().apply { put("screenId", "s-sector") })
            }.toString()
        )

        assertNull(manager.loadUiCheckpoint())
        assertFalse(manager.uiCheckpointFile.exists())
    }

    @Test
    fun clearUiCheckpointRemovesFileAndTemp() {
        val manager = SessionLifecycleManager(tempDir())
        manager.saveUiCheckpoint(uiJson(manager.creationId))
        assertTrue(manager.uiCheckpointFile.isFile)

        manager.clearUiCheckpoint()

        assertFalse(manager.uiCheckpointFile.exists())
        assertNull(manager.loadUiCheckpoint())
    }

    @Test
    fun initializeRestoresIdentityFromUiCheckpointAlone() {
        // Les écrans amont du tunnel n'écrivent ni réponses ni prises : seul
        // le checkpoint UI permet de retrouver la même création.
        val dir = tempDir()
        val first = SessionLifecycleManager(dir)
        val originalId = first.creationId
        first.saveUiCheckpoint(uiJson(originalId, templateId = "BEAUTE-COIFFEUR-T2"))

        val restarted = SessionLifecycleManager(dir)
        assertTrue(restarted.initialize())
        assertEquals(originalId, restarted.creationId)
        assertEquals("BEAUTE-COIFFEUR-T2", restarted.templateId)
        // Le checkpoint reste lisible pour la reprise complète par le pont.
        assertNotNull(restarted.loadUiCheckpoint())
    }

    @Test
    fun initializeWithoutAnyCheckpointStartsBlank() {
        val manager = SessionLifecycleManager(tempDir())

        assertFalse(manager.initialize())
        assertNull(manager.loadUiCheckpoint())
    }

    @Test
    fun newBlankSessionClearsPreviousUiCheckpoint() {
        val manager = SessionLifecycleManager(tempDir())
        manager.initialize()
        manager.saveUiCheckpoint(uiJson(manager.creationId))
        assertTrue(manager.uiCheckpointFile.isFile)

        assertTrue(manager.startNewBlankSession("BEAUTE-COIFFEUR-T1"))

        assertNull(manager.loadUiCheckpoint())
        assertFalse(manager.uiCheckpointFile.exists())
    }

    @Test
    fun sessionCheckpointWriteIsAtomicAndComplete() {
        val manager = SessionLifecycleManager(tempDir())
        manager.initialize()
        manager.updateResponses(mapOf("nom" to "Studio Vitrine"))

        assertTrue(manager.activeCheckpointFile.isFile)
        assertFalse(
            File(manager.checkpointsDir, "active_session.json.tmp").exists()
        )
        val saved = JSONObject(manager.activeCheckpointFile.readText())
        assertEquals(manager.creationId, saved.optString("creation_id"))
        assertEquals(
            "Studio Vitrine",
            saved.optJSONObject("responses")!!.optString("nom")
        )
    }
}
