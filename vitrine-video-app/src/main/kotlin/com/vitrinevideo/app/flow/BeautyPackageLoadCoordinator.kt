package com.vitrinevideo.app.flow

import com.vitrinevideo.engine.pkg.LoadedTemplatePackage
import java.util.concurrent.atomic.AtomicLong

/**
 * V21.1 — coordinatrice pure de préchargement des packages Beauty.
 *
 * Gère la génération de chargement pour éliminer la race condition des
 * chargements asynchrones : un résultat terminé pour une génération dépassée
 * ne peut jamais être accepté, même si la session est identique.
 *
 * Branche A — session Beauty active : la génération doit être courante, la
 * session inchangée, et le package exact (identité + version + plan de rendu
 * canonique). Aucun fallback historique n'est autorisé : la compatibilité
 * T1_BEAUTE historique ne peut jamais supplanter la règle COPY-CALL active
 * (BEAUTE-...-T1 → RESTAURATION-T2 1.0.0).
 *
 * Branche B — autres secteurs : génération courante + session inchangée.
 * L'identité du package reste du ressort de l'appelant (compatibilités
 * historiques préservées, sans toucher au parcours Beauty actif).
 */
class BeautyPackageLoadCoordinator {

    private val generation = AtomicLong(0)

    /** Démarre une demande de préchargement et retourne sa génération. */
    fun begin(templateId: String): Long = generation.incrementAndGet()

    /**
     * Décision d'acceptation pour un résultat de chargement complété.
     * Expérimentée de manière déterministe par les tests de concurrence.
     */
    fun decide(
        requestedGeneration: Long,
        requestedTemplateId: String,
        currentTemplateId: String,
        pkg: LoadedTemplatePackage
    ): PackageLoadDecision {
        if (requestedGeneration != generation.get()) {
            return PackageLoadDecision.REJECT_STALE_GENERATION
        }
        if (currentTemplateId != requestedTemplateId) {
            return PackageLoadDecision.REJECT_SESSION_CHANGED
        }
        if (BeautyTemplatePackageBinding.isBeautySession(requestedTemplateId)) {
            val canonical = BeautyTemplatePackageBinding.canonicalPackageId(requestedTemplateId)
            return if (BeautyTemplatePackageBinding.isExactBinding(requestedTemplateId, pkg) &&
                pkg.renderPlan.templateId == canonical
            ) {
                PackageLoadDecision.ACCEPT
            } else {
                PackageLoadDecision.REJECT_BEAUTY_NOT_EXACT
            }
        }
        return PackageLoadDecision.ACCEPT
    }
}

enum class PackageLoadDecision {
    ACCEPT,
    REJECT_STALE_GENERATION,
    REJECT_SESSION_CHANGED,
    REJECT_BEAUTY_NOT_EXACT
}
