package com.vitrinevideo.engine

import com.vitrinevideo.engine.motion.DevicePerfClassifier
import com.vitrinevideo.engine.motion.PerformanceClass
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Ordre §8 : stratégies P0/P1/P2 choisies selon capacités réellement
 * détectées (mémoire + version GL ES), jamais par nom de fabricant ;
 * P2 exige la capacité détectée ET l'opt-in fondateur (config) ;
 * un appareil modeste ne dépasse jamais sa capacité.
 */
class DevicePerfClassifierTest {

    private val GB = 1_000_000_000L

    @Test
    fun strongDeviceUnlocksP2OnlyWithFounderOptIn() {
        assertEquals(
            PerformanceClass.P1,
            DevicePerfClassifier.effectiveCeiling(PerformanceClass.P1, 8 * GB, 3.2)
        )
        assertEquals(
            PerformanceClass.P2,
            DevicePerfClassifier.effectiveCeiling(PerformanceClass.P2, 8 * GB, 3.2)
        )
        assertEquals(
            PerformanceClass.P2,
            DevicePerfClassifier.effectiveCeiling(PerformanceClass.P2, 6 * GB, 3.1)
        )
    }

    @Test
    fun modestDeviceIsCappedAtP0RegardlessOfConfig() {
        assertEquals(
            PerformanceClass.P0,
            DevicePerfClassifier.effectiveCeiling(PerformanceClass.P2, 2 * GB, 3.1)
        )
        assertEquals(
            PerformanceClass.P0,
            DevicePerfClassifier.effectiveCeiling(PerformanceClass.P1, 2 * GB, 3.2)
        )
    }

    @Test
    fun midDeviceStaysP1() {
        assertEquals(
            PerformanceClass.P1,
            DevicePerfClassifier.effectiveCeiling(PerformanceClass.P2, 4 * GB, 3.2)
        )
        // GL ES 2.x : jamais P2, même avec beaucoup de mémoire.
        assertEquals(
            PerformanceClass.P1,
            DevicePerfClassifier.effectiveCeiling(PerformanceClass.P2, 8 * GB, 2.0)
        )
        assertEquals(
            PerformanceClass.P1,
            DevicePerfClassifier.effectiveCeiling(PerformanceClass.P1, 4 * GB, 3.0)
        )
    }

    @Test
    fun unknownSignalsFallBackToConservativeP1() {
        assertEquals(
            PerformanceClass.P1,
            DevicePerfClassifier.detectedCeiling(null, null)
        )
        assertEquals(
            PerformanceClass.P1,
            DevicePerfClassifier.effectiveCeiling(PerformanceClass.P2, null, null)
        )
        assertEquals(
            PerformanceClass.P1,
            DevicePerfClassifier.effectiveCeiling(PerformanceClass.P2, 8 * GB, null)
        )
    }

    @Test
    fun founderConfiguredFloorIsRespected() {
        assertEquals(
            PerformanceClass.P0,
            DevicePerfClassifier.effectiveCeiling(PerformanceClass.P0, 8 * GB, 3.2)
        )
    }
}
