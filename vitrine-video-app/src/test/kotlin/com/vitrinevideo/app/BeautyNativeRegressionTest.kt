package com.vitrinevideo.app

import com.vitrinevideo.app.flow.BeautyTemplatePackageBinding
import com.vitrinevideo.app.flow.RotationCoordinator
import com.vitrinevideo.app.flow.TemplateCatalogue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * Non-régression Beauty (§14) : les neuf identités de session, les trois
 * packages sources et `isExactBinding` restent inchangés ; la rotation
 * Beauty utilise trois compteurs JSON et musique propres par identité.
 */
class BeautyNativeRegressionTest {

    @get:Rule val tmp = TemporaryFolder()

    @Test
    fun nineBeautyIdentitiesMapToThreeCanonicalSourcesUnchanged() {
        val expected = mapOf(
            "BEAUTE-COIFFEUR-T1" to "RESTAURATION-T2",
            "BEAUTE-COIFFEUSE-T1" to "RESTAURATION-T2",
            "BEAUTE-ESTHETICIENNE-T1" to "RESTAURATION-T2",
            "BEAUTE-COIFFEUR-T2" to "COMMERCE-T1",
            "BEAUTE-COIFFEUSE-T2" to "COMMERCE-T1",
            "BEAUTE-ESTHETICIENNE-T2" to "COMMERCE-T1",
            "BEAUTE-COIFFEUR-T4" to "RESTAURATION-T5",
            "BEAUTE-COIFFEUSE-T4" to "RESTAURATION-T5",
            "BEAUTE-ESTHETICIENNE-T4" to "RESTAURATION-T5"
        )
        assertEquals(9, TemplateCatalogue.BEAUTY_IDS.size)
        assertEquals(expected.keys, TemplateCatalogue.BEAUTY_IDS)
        for ((beautyId, source) in expected) {
            assertEquals(beautyId, source, BeautyTemplatePackageBinding.canonicalPackageId(beautyId))
            assertTrue(BeautyTemplatePackageBinding.isBeautySession(beautyId))
            assertTrue(BeautyTemplatePackageBinding.isAllowedBinding(beautyId, source))
            assertFalse(BeautyTemplatePackageBinding.isAllowedBinding(beautyId, "COMMERCE-T3"))
        }
    }

    @Test
    fun exactBindingRequiresIdentityAndExactSourceVersion() {
        val packages = RotationTestFixtures.cyclePackages(tmp.root)
        // COMMERCE-T1 source Beauty T2 : version 2.0.0 exigée.
        val c1 = packages.getValue("COMMERCE-T1")
        assertTrue(BeautyTemplatePackageBinding.isExactBinding("BEAUTE-COIFFEUR-T2", c1))
        val wrongVersion = c1.copy(
            catalogueEntry = c1.catalogueEntry.copy(version = "1.0.0")
        )
        assertFalse(BeautyTemplatePackageBinding.isExactBinding("BEAUTE-COIFFEUR-T2", wrongVersion))
        // RESTAURATION-T2 source Beauty T1 : 1.0.0 exigée.
        val r2 = packages.getValue("RESTAURATION-T2")
        assertTrue(BeautyTemplatePackageBinding.isExactBinding("BEAUTE-ESTHETICIENNE-T1", r2))
        // Une autre source ne peut jamais passer pour une session Beauty donnée.
        assertFalse(BeautyTemplatePackageBinding.isExactBinding("BEAUTE-ESTHETICIENNE-T1", c1))
    }

    @Test
    fun beautyRotationCountersAreIndependentPerIdentity() {
        val ledger = RotationTestFixtures.FakeLedger()
        val catalogue = RotationTestFixtures.FakeCatalogue()
        val coordinator = RotationTestFixtures.coordinator(ledger, catalogue, RotationCoordinator.Mode.FOUNDER_QA)
        val loader = RotationTestFixtures.FixtureLoader(RotationTestFixtures.cyclePackages(tmp.root))
        val raw = RotationTestFixtures.filledResponses()

        // Identité T1 (source RESTAURATION-T2) : RESTAURATION-T2 natif, validé…
        val a1 = coordinator.prepare("BEAUTE-COIFFEUR-T1", "beauty-a1", raw, loader) { }!!
        assertEquals("RESTAURATION-T2", a1.targetId)
        assertTrue(coordinator.validateAfterVerifiedMp4(a1))
        // …puis suivante du cycle Beauty : COMMERCE-T1 (cellule T pour T1).
        val a2 = coordinator.prepare("BEAUTE-COIFFEUR-T1", "beauty-a2", raw, loader) { }!!
        assertEquals("COMMERCE-T1", a2.targetId)

        // Identité T2 (source COMMERCE-T1) : compteur propre, tête de cycle RESTAURATION-T2 (T).
        val b1 = coordinator.prepare("BEAUTE-COIFFEUR-T2", "beauty-b1", raw, loader) { }!!
        assertEquals("RESTAURATION-T2", b1.targetId)

        assertEquals(
            0,
            ledger.lastValidatedPosition("BEAUTY", "BEAUTE-COIFFEUR-T1", "JSON")
        )
        assertEquals(null, ledger.lastValidatedPosition("BEAUTY", "BEAUTE-COIFFEUR-T2", "JSON"))
    }

    @Test
    fun beautyCanonicalPackagesExistInFixtureCycle() {
        val packages = RotationTestFixtures.cyclePackages(File(tmp.root, "plain").apply { mkdirs() })
        for (source in listOf("RESTAURATION-T2", "COMMERCE-T1", "RESTAURATION-T5")) {
            assertTrue(packages.containsKey(source))
        }
        // Aucun package RESTAURATION-T4 n'est fabriqué nulle part.
        assertFalse(packages.containsKey("RESTAURATION-T4"))
        assertFalse(TemplateCatalogue.isSupported("RESTAURATION-T4"))
    }
}
