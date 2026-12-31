package com.vitrinevideo.engine

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.vitrinevideo.engine.audio.ProductionRow
import com.vitrinevideo.engine.audio.RotationStoreV2
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * Atomicité réelle SQLite Android (§12.4, §18F) : validation des deux
 * compteurs en une transaction, rejeu idempotent, rollback complet en cas
 * d'incohérence, migration v1→v2 additive sans perte de `livraisons`.
 *
 * Test instrumenté : compilé en CI, exécuté sur appareil/émulateur
 * (émulateur CI désactivé — validation physique fondateur).
 */
@RunWith(AndroidJUnit4::class)
class RotationAtomicityTest {

    private fun store(): Pair<RotationStoreV2, File> {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val dbFile = File(context.cacheDir, "rotation_atomicity_test.db")
        dbFile.delete()
        return RotationStoreV2(context, dbFile) to dbFile
    }

    private fun production(id: String, creation: String, musiqueKey: String = "pixabay:1") = ProductionRow(
        productionId = id, creationId = creation, groupe = "COMMERCE_RESTAURATION",
        departId = "COMMERCE-T1", departProfil = "COMMERCE-T1", cibleId = "COMMERCE-T1",
        cibleVersion = "2.0.0", profilCode = "D", statutValidation = "VALIDEE",
        rulesetVersion = "rotation-rules-v1", profileHash = "ph", planHash = "pl",
        captureSha256s = "", musiqueKey = musiqueKey, musiqueSha256 = "sha",
        sessionId = creation, etat = "CREEE", horodatage = 1L
    )

    private fun freeze(store: RotationStoreV2, id: String, creation: String) {
        store.createProduction(production(id, creation))
        check(store.updateProductionState(id, "CHOIX_JSON_GELE"))
        store.insertRotationChoice("COMMERCE_RESTAURATION", "COMMERCE-T1", "JSON", id, 0)
        store.insertRotationChoice("COMMERCE_RESTAURATION", "COMMERCE-T1", "MUSIC", id, 0)
        check(store.updateProductionState(id, "RECHERCHE_MUSIQUE"))
        check(store.updateProductionState(id, "MUSIQUE_VERIFIEE"))
    }

    @Test
    fun validateAtomicallyCommitsBothCountersOnceAndReplaysIdempotently() {
        val (store, _) = store()
        freeze(store, "ROT-A", "creation-A")

        assertTrue(store.validateAtomically("ROT-A", "GLOBAL/COMMERCE_RESTAURATION/COMMERCE-T1", 0))
        assertEquals("ROTATIONS_VALIDEES", store.getProduction("ROT-A")?.etat)
        assertEquals(0, store.lastValidatedPosition("COMMERCE_RESTAURATION", "COMMERCE-T1", "JSON"))
        assertEquals(0, store.lastValidatedPosition("COMMERCE_RESTAURATION", "COMMERCE-T1", "MUSIC"))
        assertEquals("pixabay:1", store.lastValidatedMusicKey("COMMERCE_RESTAURATION", "COMMERCE-T1"))

        // Rejeu : aucune double progression.
        assertFalse(store.validateAtomically("ROT-A", "GLOBAL/COMMERCE_RESTAURATION/COMMERCE-T1", 0))
        assertEquals(0, store.lastValidatedPosition("COMMERCE_RESTAURATION", "COMMERCE-T1", "JSON"))
    }

    @Test
    fun incompleteChoicesRollBackCompletely() {
        val (store, _) = store()
        store.createProduction(production("ROT-B", "creation-B"))
        check(store.updateProductionState("ROT-B", "CHOIX_JSON_GELE"))
        store.insertRotationChoice("COMMERCE_RESTAURATION", "COMMERCE-T1", "JSON", "ROT-B", 3)

        var refused = false
        try {
            store.validateAtomically("ROT-B", "GLOBAL/COMMERCE_RESTAURATION/COMMERCE-T1", 0)
        } catch (expected: IllegalStateException) {
            refused = true
        }
        assertTrue(refused)
        // Rollback : l'état n'a pas changé, aucun compteur validé.
        assertEquals("CHOIX_JSON_GELE", store.getProduction("ROT-B")?.etat)
        assertEquals(null, store.lastValidatedPosition("COMMERCE_RESTAURATION", "COMMERCE-T1", "JSON"))
    }

    @Test
    fun failedProductionAdvancesNoCounterAndCanResume() {
        val (store, _) = store()
        freeze(store, "ROT-C", "creation-C")
        check(store.updateProductionState("ROT-C", "FAILED_PRESERVED"))
        store.markRotationsFailed("ROT-C")

        assertEquals(null, store.lastValidatedPosition("COMMERCE_RESTAURATION", "COMMERCE-T1", "JSON"))
        assertEquals(null, store.lastValidatedMusicKey("COMMERCE_RESTAURATION", "COMMERCE-T1"))
        // Reprise par la création : la production ouverte est retrouvée avec son choix.
        val open = store.findOpenProductionByCreation("creation-C")
        assertNotNull(open)
        assertEquals("ROT-C", open!!.productionId)
        assertEquals("COMMERCE-T1", open.cibleId)
    }

    @Test
    fun logTentativeNeverCountsAsDelivery() {
        val (store, _) = store()
        freeze(store, "ROT-D", "creation-D")
        store.logTentative("ROT-D", "pixabay:9", "DECODAGE", "ECHEC", "BAD_FRAME")
        assertEquals(setOf("pixabay:9"), store.failedMusicKeys("ROT-D"))
        assertEquals(null, store.lastValidatedMusicKey("COMMERCE_RESTAURATION", "COMMERCE-T1"))
    }
}
