package com.vitrinevideo.engine.motion

/**
 * Choix déterministe du plafond de performance Motion selon les capacités
 * réellement détectées de l'appareil (ordre fondateur §8) — jamais selon un
 * nom de fabricant. Signaux utilisés : mémoire totale et version GL ES.
 *
 * Règles (conservatrices) :
 * - mémoire totale < 3 Go → P0 (appareil modeste : variantes légères partout) ;
 * - mémoire ≥ 6 Go **et** GL ES ≥ 3.1 → capacité P2 détectée ;
 * - sinon → capacité P1 ; signaux absents/illlisibles → capacité neutre P1.
 *
 * Le plafond configuré (`EngineConfig.motionPerformanceCeiling`, P1 par
 * défaut) reste un garde-fou : le plafond effectif est le minimum des deux —
 * P2 exige donc à la fois la capacité détectée **et** l'opt-in explicite du
 * fondateur, et aucun appareil modeste ne reçoit jamais de classe supérieure
 * à ce qu'il peut tenir. Même APK, trois stratégies P0/P1/P2.
 */
object DevicePerfClassifier {

    private const val MODEST_MEMORY_BYTES = 3_000_000_000L
    private const val STRONG_MEMORY_BYTES = 6_000_000_000L
    private const val STRONG_GL_ES = 3.1

    /** Capacité détectée à partir des seuls signaux appareil (null = inconnu). */
    fun detectedCeiling(totalMemBytes: Long?, glEsVersion: Double?): PerformanceClass {
        if (totalMemBytes == null || glEsVersion == null) return PerformanceClass.P1
        return when {
            totalMemBytes < MODEST_MEMORY_BYTES -> PerformanceClass.P0
            totalMemBytes >= STRONG_MEMORY_BYTES && glEsVersion >= STRONG_GL_ES -> PerformanceClass.P2
            else -> PerformanceClass.P1
        }
    }

    /** Plafond effectif au rendu : minimum (config fondateur, capacité détectée). */
    fun effectiveCeiling(
        configured: PerformanceClass,
        totalMemBytes: Long?,
        glEsVersion: Double?
    ): PerformanceClass {
        val detected = detectedCeiling(totalMemBytes, glEsVersion)
        return if (configured.rank <= detected.rank) configured else detected
    }
}
