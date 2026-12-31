package com.vitrinevideo.app

import com.vitrinevideo.app.flow.RotationCoordinator
import com.vitrinevideo.app.flow.RotationProfiles
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/**
 * Interrupteur de sécurité (§16) : désactivé, le comportement est strictement
 * celui de la référence — aucun traitement de rotation, plans natifs identiques.
 */
class NativeFallbackRegressionTest {

    @get:Rule val tmp = TemporaryFolder()

    @Test
    fun modeResolutionDefaultsAreSafe() {
        assertEquals(RotationCoordinator.Mode.FOUNDER_QA, RotationCoordinator.resolveMode(null, isCandidateTestBuild = true))
        assertEquals(RotationCoordinator.Mode.DISABLED, RotationCoordinator.resolveMode(null, isCandidateTestBuild = false))
        assertEquals(RotationCoordinator.Mode.DISABLED, RotationCoordinator.resolveMode("disabled", isCandidateTestBuild = true))
        assertEquals(RotationCoordinator.Mode.COMMERCIAL, RotationCoordinator.resolveMode("commercial", isCandidateTestBuild = false))
        assertEquals(RotationCoordinator.Mode.FOUNDER_QA, RotationCoordinator.resolveMode("founder_qa", isCandidateTestBuild = false))
        assertEquals(RotationCoordinator.Mode.DISABLED, RotationCoordinator.resolveMode("garbage", isCandidateTestBuild = false))
    }

    @Test
    fun nativeProfilesForAllEightCyclePackagesAreIdentical() {
        val packages = RotationTestFixtures.cyclePackages(tmp.root)
        for ((id, pkg) in packages) {
            val built = RotationProfiles.build(
                pkg, id, id, RotationProfiles.matrixCell(id, id),
                RotationTestFixtures.filledResponses()
            )
            assertSame("plan natif $id", pkg.renderPlan, built.effectivePlan)
            assertSame("formulaire natif $id", pkg.formSpec, built.effectiveFormSpec)
            assertTrue(built.neutralizedWindows.isEmpty())
            assertNull(built.blockedReason)
        }
    }

    @Test
    fun disabledCoordinatorPreparesNothingAndTouchesNoLedger() {
        val ledger = RotationTestFixtures.FakeLedger()
        val catalogue = RotationTestFixtures.FakeCatalogue()
        val coordinator = RotationTestFixtures.coordinator(ledger, catalogue, RotationCoordinator.Mode.DISABLED)
        val loader = RotationTestFixtures.FixtureLoader(RotationTestFixtures.cyclePackages(tmp.root))
        var applied = false
        val prepared = coordinator.prepare("COMMERCE-T1", "native-1", RotationTestFixtures.filledResponses(), loader) {
            applied = true
        }
        assertNull(prepared)
        assertFalse(applied)
        assertTrue(ledger.productions.isEmpty())
        assertTrue(ledger.rotations.isEmpty())
        assertTrue(ledger.tentatives.isEmpty())
        assertEquals(0, ledger.livraisons)
    }
}
