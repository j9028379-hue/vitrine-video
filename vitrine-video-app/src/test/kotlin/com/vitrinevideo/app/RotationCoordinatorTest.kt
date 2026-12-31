package com.vitrinevideo.app

import com.vitrinevideo.app.flow.RotationCoordinator
import com.vitrinevideo.app.flow.RotationMusicExhaustedException
import com.vitrinevideo.app.flow.RotationProfiles
import com.vitrinevideo.engine.api.RenderError
import com.vitrinevideo.engine.api.RenderOutcome
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * Orchestration (§5, §11, §12) sur registre et catalogue fictifs déterministes :
 * cycles indépendants, gel des choix, reprise, repli musical borné,
 * validation atomique des deux compteurs, épuisement propre.
 */
class RotationCoordinatorTest {

    @get:Rule val tmp = TemporaryFolder()

    private inner class Harness(mode: RotationCoordinator.Mode) {
        val ledger = RotationTestFixtures.FakeLedger()
        val catalogue = RotationTestFixtures.FakeCatalogue()
        val coordinator = RotationTestFixtures.coordinator(ledger, catalogue, mode)
        val loader = RotationTestFixtures.FixtureLoader(RotationTestFixtures.cyclePackages(tmp.root))
        var appliedResponses: Map<String, String>? = null

        fun prepare(depart: String, creation: String, raw: Map<String, String>) =
            coordinator.prepare(depart, creation, raw, loader) { appliedResponses = it }
    }

    @Test
    fun disabledModeFallsBackWithoutTouchingLedger() {
        val h = Harness(RotationCoordinator.Mode.DISABLED)
        val prepared = h.prepare("COMMERCE-T1", "creation-1", RotationTestFixtures.filledResponses())
        assertNull(prepared)
        assertTrue(h.ledger.productions.isEmpty())
        assertTrue(h.ledger.tentatives.isEmpty())
    }

    @Test
    fun commercialModeSkipsConditionalCellsAndCountersAreIndependentPerDepart() {
        val h = Harness(RotationCoordinator.Mode.COMMERCIAL)

        // Départ COMMERCE-T1 : C-T1 (D) validée, puis C-T2 (A), puis C-T3 (T).
        val first = h.prepare("COMMERCE-T1", "c1", RotationTestFixtures.filledResponses())!!
        assertEquals("COMMERCE-T1", first.targetId)
        assertTrue(h.coordinator.validateAfterVerifiedMp4(first))
        assertFalse(h.coordinator.validateAfterVerifiedMp4(first)) // rejeu idempotent
        val second = h.prepare("COMMERCE-T1", "c2", RotationTestFixtures.filledResponses())!!
        assertEquals("COMMERCE-T2", second.targetId)
        assertTrue(h.coordinator.validateAfterVerifiedMp4(second))
        val third = h.prepare("COMMERCE-T1", "c3", RotationTestFixtures.filledResponses())!!
        assertEquals("COMMERCE-T3", third.targetId)

        // Départ indépendant COMMERCE-T2 : son compteur repart de sa propre tête
        // (C-T1 est conditionnelle depuis C-T2, donc C-T2 natif en mode commercial).
        val other = h.prepare("COMMERCE-T2", "c4", RotationTestFixtures.filledResponses())!!
        assertEquals("COMMERCE-T2", other.targetId)

        // Le compteur musique de C-T1 a progressé indépendamment de celui de C-T2 :
        // la production c3 (3e de C-T1) ne doit pas avoir déplacé celui de C-T2.
        assertEquals(2, h.ledger.livraisons)
    }

    @Test
    fun founderQaModeAllowsConditionalCellsInCycleOrder() {
        val h = Harness(RotationCoordinator.Mode.FOUNDER_QA)
        // Départ RESTAURATION-T5 : tête de cycle COMMERCE-T1 (cellule C autorisée en FounderQA).
        val prepared = h.prepare("RESTAURATION-T5", "r5-1", RotationTestFixtures.filledResponses())!!
        assertEquals("COMMERCE-T1", prepared.targetId)
        assertEquals(RotationProfiles.CellCode.C, prepared.cell)
        assertEquals(RotationProfiles.ValidationStatus.EN_ATTENTE_VALIDATION_VISUELLE, prepared.validationStatus)
        // Choix gelé : les deux rotations existent en CHOISI, production verrouillée musique.
        val row = h.ledger.productions.getValue(prepared.productionId)
        assertEquals("MUSIQUE_VERIFIEE", row.etat)
        assertEquals(2, h.ledger.rotations.count { it.productionId == prepared.productionId && it.statut == "CHOISI" })
    }

    @Test
    fun musicExhaustionPreservesCapturesAndAdvancesNoCounter() {
        val h = Harness(RotationCoordinator.Mode.COMMERCIAL)
        h.catalogue.selectQueue += null
        assertThrows(RotationMusicExhaustedException::class.java) {
            h.prepare("COMMERCE-T1", "boom-1", RotationTestFixtures.filledResponses())
        }
        assertEquals(0, h.ledger.livraisons)
        assertEquals(null, h.ledger.lastValidatedPosition("COMMERCE_RESTAURATION", "COMMERCE-T1", "JSON"))
        val row = h.ledger.productions.values.single()
        assertEquals("FAILED_PRESERVED", row.etat)
        assertTrue(h.ledger.rotations.all { it.statut == "ECHEC" })
    }

    @Test
    fun integrationFailureExcludesTrackAndLocksNextMusic() {
        val h = Harness(RotationCoordinator.Mode.COMMERCIAL)
        val prepared = h.prepare("COMMERCE-T1", "fx-1", RotationTestFixtures.filledResponses())!!
        val firstKey = prepared.music.logicalKey
        val next = h.coordinator.excludeAndNextMusic(prepared)

        assertNotNull(next)
        assertTrue(next!!.logicalKey != firstKey)
        assertEquals(next.logicalKey, prepared.music.logicalKey)
        assertEquals(next.logicalKey, h.ledger.productions.getValue(prepared.productionId).musiqueKey)
        assertEquals(
            listOf("INTEGRATION" to firstKey),
            h.ledger.tentatives.filter { it.resultat == "ECHEC" }.map { it.etape to it.pisteKey }
        )
        // Aucune livraison comptée pour l'échec.
        assertEquals(0, h.ledger.livraisons)
    }

    @Test
    fun resumeReusesFrozenJsonChoiceForSameCreation() {
        val h = Harness(RotationCoordinator.Mode.FOUNDER_QA)
        val first = h.prepare("COMMERCE-T2", "resume-1", RotationTestFixtures.filledResponses())!!
        val firstTarget = first.targetId
        // Reprise (réponses déjà adaptées appliquées par le premier passage).
        val resumed = h.prepare("COMMERCE-T2", "resume-1", h.appliedResponses!!)!!
        assertEquals(first.productionId, resumed.productionId)
        assertEquals(firstTarget, resumed.targetId)
        assertEquals(1, h.ledger.productions.size)
    }

    @Test
    fun musicAttributionDistinguishesAudioFromVideoFailures() {
        val h = Harness(RotationCoordinator.Mode.COMMERCIAL)
        fun failure(stage: String, causeChain: String? = null, message: String = "x") =
            RenderOutcome.Failure(RenderError(stage = stage, code = "E", message = message, causeChain = causeChain))

        assertTrue(h.coordinator.isMusicAttributable(failure("AUDIO_DECODE")))
        assertTrue(h.coordinator.isMusicAttributable(
            failure("ENGINE", causeChain = "IllegalStateException: Aucune piste audio dans 01.mp3 -> PcmTrackDecoder")
        ))
        assertFalse(h.coordinator.isMusicAttributable(failure("VIDEO_RENDER", causeChain = "ExportException")))
        assertFalse(h.coordinator.isMusicAttributable(failure("ENGINE", causeChain = "IllegalArgumentException: viewport")))
        assertFalse(h.coordinator.isMusicAttributable(failure("POST_VERIFY")))
    }

    @Test
    fun failedProductionMarksPreservedAndRotationsFailed() {
        val h = Harness(RotationCoordinator.Mode.COMMERCIAL)
        val prepared = h.prepare("COMMERCE-T1", "fail-1", RotationTestFixtures.filledResponses())!!
        h.coordinator.markProductionFailed(prepared, "VIDEO_ENCODE_ERROR")
        assertEquals("FAILED_PRESERVED", h.ledger.productions.getValue(prepared.productionId).etat)
        assertTrue(h.ledger.rotations.all { it.statut == "ECHEC" })
        assertEquals(null, h.ledger.lastValidatedPosition("COMMERCE_RESTAURATION", "COMMERCE-T1", "JSON"))
    }
}
