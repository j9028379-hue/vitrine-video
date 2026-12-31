package com.vitrinevideo.app

import com.vitrinevideo.app.flow.RotationCoordinator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/**
 * Provenance (§9) : cinq identités distinctes — départ réel de tournage,
 * session (creationId), package cible, profil temporaire, production.
 * Le registre conserve le départ réel séparément de la cible ; le package
 * effectif porte l'identité cible (sémantique existante des descripteurs),
 * sans jamais écraser l'identité de session.
 */
class ProductionProvenanceTest {

    @get:Rule val tmp = TemporaryFolder()

    private fun harness(mode: RotationCoordinator.Mode): Triple<
        RotationTestFixtures.FakeLedger,
        RotationCoordinator,
        RotationTestFixtures.FixtureLoader
        > {
        val ledger = RotationTestFixtures.FakeLedger()
        val catalogue = RotationTestFixtures.FakeCatalogue()
        val coordinator = RotationTestFixtures.coordinator(ledger, catalogue, mode)
        val loader = RotationTestFixtures.FixtureLoader(RotationTestFixtures.cyclePackages(tmp.root))
        return Triple(ledger, coordinator, loader)
    }

    @Test
    fun crossProductionRegistryKeepsRealDepartSeparateFromTarget() {
        val (ledger, coordinator, loader) = harness(RotationCoordinator.Mode.FOUNDER_QA)
        val prepared = coordinator.prepare(
            "COMMERCE-T2", "creation-prov-1", RotationTestFixtures.filledResponses(), loader
        ) { }

        assertEquals("COMMERCE-T1", prepared!!.targetId)
        val row = ledger.productions.getValue(prepared.productionId)
        // Départ réel du tournage ≠ cible de montage ; version et hashes présents.
        assertEquals("COMMERCE-T2", row.departId)
        assertEquals("COMMERCE-T2", row.departProfil)
        assertEquals("COMMERCE-T1", row.cibleId)
        assertEquals("2.0.0", row.cibleVersion)
        assertEquals("creation-prov-1", row.creationId)
        assertEquals("creation-prov-1", row.sessionId)
        assertEquals("rotation-rules-v1", row.rulesetVersion)
        assertTrue(row.profileHash.matches(Regex("^[0-9a-f]{64}$")))
        assertTrue(row.planHash.matches(Regex("^[0-9a-f]{64}$")))

        // Le package effectif est la copie cible (identité de montage), le
        // registre conserve l'identité de tournage : aucune confusion.
        assertEquals("COMMERCE-T1", prepared.effectivePkg.templateId)
        assertEquals("COMMERCE-T2", prepared.departId)
    }

    @Test
    fun captureHashesAreAttachedToTheProductionRow() {
        val (ledger, coordinator, loader) = harness(RotationCoordinator.Mode.COMMERCIAL)
        val prepared = coordinator.prepare(
            "COMMERCE-T1", "creation-prov-2", RotationTestFixtures.filledResponses(), loader, applyResponses = { }
        )!!
        val hashes = listOf("a".repeat(64), "b".repeat(64), "c".repeat(64), "d".repeat(64))
        coordinator.attachCaptureHashes(prepared, hashes)
        assertEquals(hashes.joinToString(","), ledger.productions.getValue(prepared.productionId).captureSha256s)
    }

    @Test
    fun beautyProductionKeepsSessionIdentityAndCanonicalProfileSeparate() {
        val (ledger, coordinator, loader) = harness(RotationCoordinator.Mode.FOUNDER_QA)
        val prepared = coordinator.prepare(
            "BEAUTE-COIFFEUR-T1", "creation-prov-3", RotationTestFixtures.filledResponses(), loader, applyResponses = { }
        )!!

        val row = ledger.productions.getValue(prepared.productionId)
        assertEquals("BEAUTY", row.groupe)
        // Identité de session Beauty conservée ; profil de référence = source canonique.
        assertEquals("BEAUTE-COIFFEUR-T1", row.departId)
        assertEquals("RESTAURATION-T2", row.departProfil)
        // Premier candidat du cycle Beauty = RESTAURATION-T2 (natif T1, cellule D).
        assertEquals("RESTAURATION-T2", row.cibleId)
        assertEquals("D", row.profilCode)
        assertEquals("RESTAURATION-T2", prepared.effectivePkg.templateId)
    }

    @Test
    fun openProductionLookupIsScopedByCreationNotByTarget() {
        val (ledger, coordinator, loader) = harness(RotationCoordinator.Mode.FOUNDER_QA)
        val first = coordinator.prepare(
            "COMMERCE-T3", "creation-prov-4", RotationTestFixtures.filledResponses(), loader, applyResponses = { }
        )!!
        // Même création : reprise du même choix gelé.
        val resumed = coordinator.prepare(
            "COMMERCE-T3", "creation-prov-4", RotationTestFixtures.filledResponses(), loader, applyResponses = { }
        )!!
        assertEquals(first.productionId, resumed.productionId)
        // Autre création : nouvelle production, indépendante.
        val other = coordinator.prepare(
            "COMMERCE-T3", "creation-prov-5", RotationTestFixtures.filledResponses(), loader, applyResponses = { }
        )!!
        assertTrue(other.productionId != first.productionId)
        assertEquals(2, ledger.productions.size)
    }
}
