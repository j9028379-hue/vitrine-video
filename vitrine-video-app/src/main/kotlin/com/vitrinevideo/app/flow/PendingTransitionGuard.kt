package com.vitrinevideo.app.flow

/**
 * Garde de synchronisation des transitions d'écran protégées — correctifs
 * fondateur successifs :
 *
 * 1. flash « AVANT DE FILMER / Dans ta vidéo, parle fort ! » : l'ancienne page
 *    WebView ne doit jamais redevenir visible pendant une navigation ;
 * 2. écran noir intermédiaire : aucun fond noir ne doit être présenté pendant
 *    le chargement de la destination — l'écran courant (dernier écran valide)
 *    reste affiché tel quel jusqu'à la confirmation de la destination prête,
 *    puis la bascule est atomique (nettoyage différé + masquage des overlays
 *    dans le même bloc synchrone côté activité).
 *
 * Décisions pures, sans Android : l'activité programme les timeouts et pilote
 * la vue, ce garde décide uniquement quand la protection peut être retirée —
 * et il expose si la surface courante doit être conservée ([surfaceRetained]) :
 * tant qu'une transition est armée, la surface n'est jamais libérée vers un
 * écran noir ; seuls l'accusé de la destination attendue ou la libération
 * bornée de fin de timeout la retirent, une transition plus récente ne pouvant
 * pas être libérée par les confirmations d'une navigation précédente.
 *
 * Règles :
 * - un armement nouveau (guide de scène ou écran nommé) remplace l'attente
 *   précédente, incrémente un token monotone et conserve la surface courante
 *   en continu (aucun passage par un état libéré entre deux armements) ;
 * - une confirmation ne libère la protection que si elle correspond à
 *   l'attente courante (même scène 1-based pour un guide, même écran sinon) :
 *   les confirmations périmées ou d'une autre scène sont ignorées et ne
 *   touchent pas à la surface conservée ;
 * - un timeout du token courant déclenche une seule réémission de la
 *   navigation (RETRY, surface toujours conservée), puis une libération
 *   bornée (RELEASE) ; un timeout de token périmé est ignoré (IGNORE) et ne
 *   libère jamais une transition plus récente.
 */
class PendingTransitionGuard {

    enum class TimeoutDecision { RETRY, RELEASE, IGNORE }

    private var tokenCounter = 0
    private var currentToken = 0
    private var guideSceneOneBased: Int? = null
    private var expectedScreenId: String? = null
    private var retried = false

    /**
     * Vrai tant qu'une transition armée doit conserver l'écran courant affiché
     * tel quel (mission écran noir) : l'activité ne présente alors aucune
     * surface noire et ne masque rien avant la libération atomique.
     */
    var surfaceRetained: Boolean = false
        private set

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
        // Surface conservée en continu : un réarmement pendant une transition
        // ne fait jamais repasser l'écran par un état libéré/noir.
        surfaceRetained = true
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
        surfaceRetained = false
    }
}
