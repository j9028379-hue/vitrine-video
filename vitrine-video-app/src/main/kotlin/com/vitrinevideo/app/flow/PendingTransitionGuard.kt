package com.vitrinevideo.app.flow

/**
 * Garde de synchronisation des transitions d'écran masquées par un overlay
 * opaque (correctif fondateur — flash « AVANT DE FILMER / Dans ta vidéo,
 * parle fort ! »).
 *
 * Décisions pures, sans Android : l'activité programme les timeouts et pilote
 * la vue, ce garde décide uniquement quand la protection peut être retirée.
 *
 * Règles :
 * - un armement nouveau (guide de scène ou écran nommé) remplace l'attente
 *   précédente et incrémente un token monotone ;
 * - une confirmation ne libère la protection que si elle correspond à
 *   l'attente courante (même scène 1-based pour un guide, même écran sinon) :
 *   les confirmations périmées ou d'une autre scène sont ignorées ;
 * - un timeout du token courant déclenche une seule réémission de la
 *   navigation (RETRY), puis une libération bornée (RELEASE) ; un timeout de
 *   token périmé est ignoré (IGNORE) et ne libère jamais une transition
 *   plus récente.
 */
class PendingTransitionGuard {

    enum class TimeoutDecision { RETRY, RELEASE, IGNORE }

    private var tokenCounter = 0
    private var currentToken = 0
    private var guideSceneOneBased: Int? = null
    private var expectedScreenId: String? = null
    private var retried = false

    val isArmed: Boolean
        get() = guideSceneOneBased != null || expectedScreenId != null

    /** Arme l'attente d'un guide de scène (1-based) et retourne le token. */
    fun armGuide(sceneOneBased: Int): Int {
        resetForArm()
        guideSceneOneBased = sceneOneBased
        return currentToken
    }

    /** Arme l'attente d'un écran nommé (confirmation via onScreenChanged). */
    fun armScreen(screenId: String): Int {
        resetForArm()
        expectedScreenId = screenId
        return currentToken
    }

    private fun resetForArm() {
        currentToken = ++tokenCounter
        guideSceneOneBased = null
        expectedScreenId = null
        retried = false
    }

    /** Vrai (une seule fois) si la confirmation correspond au guide attendu. */
    fun confirmGuide(sceneOneBased: Int): Boolean {
        if (guideSceneOneBased != sceneOneBased) return false
        clear()
        return true
    }

    /** Vrai (une seule fois) si la confirmation correspond à l'écran attendu. */
    fun confirmScreen(screenId: String): Boolean {
        if (expectedScreenId != screenId) return false
        clear()
        return true
    }

    /** Décision au timeout borné d'un token précédemment armé. */
    fun onTimeout(token: Int): TimeoutDecision {
        if (token != currentToken || !isArmed) return TimeoutDecision.IGNORE
        return if (!retried) {
            retried = true
            TimeoutDecision.RETRY
        } else {
            clear()
            TimeoutDecision.RELEASE
        }
    }

    fun clear() {
        guideSceneOneBased = null
        expectedScreenId = null
        retried = false
    }
}
