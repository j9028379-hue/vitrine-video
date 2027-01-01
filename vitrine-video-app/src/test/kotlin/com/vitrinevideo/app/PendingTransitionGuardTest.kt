package com.vitrinevideo.app

import com.vitrinevideo.app.flow.PendingTransitionGuard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Correctifs flash « AVANT DE FILMER — Dans ta vidéo, parle fort ! » puis
 * écran noir intermédiaire entre les scènes.
 *
 * Comportement réel de synchronisation des transitions protégées (garde pure
 * pilotée par MainActivity) : la protection ne se retire qu'après confirmation
 * de la destination attendue ; une confirmation périmée ou d'une autre scène
 * ne libère jamais la transition courante ; le timeout borné réémet une fois
 * puis libère de façon contrôlée. Pendant toute la transition armée, la
 * surface courante est conservée ([PendingTransitionGuard.surfaceRetained]) :
 * l'activité garde le dernier écran valide affiché tel quel — aucune surface
 * noire intermédiaire — jusqu'à la bascule atomique vers la destination prête.
 */
class PendingTransitionGuardTest {

    @Test
    fun guideConfirmationReleasesOnlyForTheExpectedScene() {
        val guard = PendingTransitionGuard()
        guard.armGuide(2)
        // Callback de la scène 1 (navigation précédente) : ignorée, protection maintenue.
        assertFalse(guard.confirmGuide(1))
        assertTrue(guard.isArmed)
        // Confirmation du guide de la scène 2 : libération, une seule fois.
        assertTrue(guard.confirmGuide(2))
        assertFalse(guard.isArmed)
        assertFalse(guard.confirmGuide(2))
    }

    @Test
    fun staleConfirmationCannotReleaseANewerTransition() {
        val guard = PendingTransitionGuard()
        val firstToken = guard.armGuide(2)
        val secondToken = guard.armGuide(3)
        // Timeout de la première navigation (remplacée) : ignoré.
        assertEquals(PendingTransitionGuard.TimeoutDecision.IGNORE, guard.onTimeout(firstToken))
        assertTrue(guard.isArmed)
        // Confirmation tardive de la scène 2 : ne libère pas la transition vers la 3.
        assertFalse(guard.confirmGuide(2))
        assertTrue(guard.isArmed)
        assertTrue(guard.confirmGuide(3))
        assertEquals(PendingTransitionGuard.TimeoutDecision.IGNORE, guard.onTimeout(secondToken))
    }

    @Test
    fun successiveTransitionsDoNotDoubleReleaseOrRetry() {
        val guard = PendingTransitionGuard()
        val tokenScene2 = guard.armGuide(2)
        assertEquals(PendingTransitionGuard.TimeoutDecision.RETRY, guard.onTimeout(tokenScene2))
        // La confirmation arrive après la réémission : libération normale.
        assertTrue(guard.confirmGuide(2))
        // Aucun second timeout ne peut relancer une navigation déjà terminée.
        assertEquals(PendingTransitionGuard.TimeoutDecision.IGNORE, guard.onTimeout(tokenScene2))
    }

    @Test
    fun timeoutRetriesOnceThenReleasesBoundedly() {
        val guard = PendingTransitionGuard()
        val token = guard.armGuide(4)
        assertEquals(PendingTransitionGuard.TimeoutDecision.RETRY, guard.onTimeout(token))
        assertTrue(guard.isArmed)
        assertEquals(PendingTransitionGuard.TimeoutDecision.RELEASE, guard.onTimeout(token))
        assertFalse(guard.isArmed)
        assertEquals(PendingTransitionGuard.TimeoutDecision.IGNORE, guard.onTimeout(token))
    }

    @Test
    fun rearmingSameSceneResetsRetryBudgetAndInvalidatesOldToken() {
        val guard = PendingTransitionGuard()
        val firstToken = guard.armGuide(2)
        assertEquals(PendingTransitionGuard.TimeoutDecision.RETRY, guard.onTimeout(firstToken))
        val secondToken = guard.armGuide(2)
        assertEquals(PendingTransitionGuard.TimeoutDecision.IGNORE, guard.onTimeout(firstToken))
        assertEquals(PendingTransitionGuard.TimeoutDecision.RETRY, guard.onTimeout(secondToken))
        assertTrue(guard.confirmGuide(2))
    }

    @Test
    fun screenConfirmationReleasesOnlyForTheExpectedScreen() {
        val guard = PendingTransitionGuard()
        guard.armScreen("s-sector")
        // Écrans intermédiaires ou périmés : ignorés.
        assertFalse(guard.confirmScreen("s-capture"))
        assertFalse(guard.confirmScreen("s-film-intro"))
        assertTrue(guard.isArmed)
        assertTrue(guard.confirmScreen("s-sector"))
        assertFalse(guard.isArmed)
    }

    @Test
    fun guideAndScreenArmsReplaceEachOther() {
        val guard = PendingTransitionGuard()
        guard.armGuide(2)
        val token = guard.armScreen("s-sector")
        // L'attente guide a été remplacée : sa confirmation ne libère plus rien.
        assertFalse(guard.confirmGuide(2))
        assertEquals(PendingTransitionGuard.TimeoutDecision.RETRY, guard.onTimeout(token))
        assertTrue(guard.confirmScreen("s-sector"))
    }

    @Test
    fun unarmedGuardIgnoresEveryConfirmationAndTimeout() {
        val guard = PendingTransitionGuard()
        assertFalse(guard.isArmed)
        assertFalse(guard.confirmGuide(1))
        assertFalse(guard.confirmScreen("s-capture"))
        assertEquals(PendingTransitionGuard.TimeoutDecision.IGNORE, guard.onTimeout(0))
        assertEquals(PendingTransitionGuard.TimeoutDecision.IGNORE, guard.onTimeout(42))
    }

    // — Mission écran noir : la surface courante n'est jamais libérée vers un
    // fond noir pendant une transition armée ; elle n'est retirée qu'à la
    // bascule atomique (confirmation de la destination prête) ou à la
    // libération bornée de fin de timeout.

    @Test
    fun armedGuideTransitionRetainsCurrentScreenSurface() {
        val guard = PendingTransitionGuard()
        assertFalse(guard.surfaceRetained)
        guard.armGuide(2)
        // Pendant le chargement du guide : l'écran de revue reste affiché tel quel.
        assertTrue(guard.isArmed)
        assertTrue(guard.surfaceRetained)
        // Une confirmation périmée (autre scène) ne libère ni la transition ni la surface.
        assertFalse(guard.confirmGuide(1))
        assertTrue(guard.surfaceRetained)
        // Destination prête : bascule atomique, la surface conservée est retirée.
        assertTrue(guard.confirmGuide(2))
        assertFalse(guard.surfaceRetained)
    }

    @Test
    fun armedScreenTransitionRetainsCurrentScreenSurface() {
        val guard = PendingTransitionGuard()
        guard.armScreen("s-sector")
        assertTrue(guard.surfaceRetained)
        assertFalse(guard.confirmScreen("s-capture"))
        assertTrue(guard.surfaceRetained)
        assertTrue(guard.confirmScreen("s-sector"))
        assertFalse(guard.surfaceRetained)
    }

    @Test
    fun timeoutRetryKeepsRetainedSurfaceUntilBoundedRelease() {
        val guard = PendingTransitionGuard()
        val token = guard.armGuide(3)
        assertEquals(PendingTransitionGuard.TimeoutDecision.RETRY, guard.onTimeout(token))
        // La réémission de la navigation ne touche pas à l'écran conservé.
        assertTrue(guard.isArmed)
        assertTrue(guard.surfaceRetained)
        // Seule la libération bornée finale retire la surface (pas d'attente infinie).
        assertEquals(PendingTransitionGuard.TimeoutDecision.RELEASE, guard.onTimeout(token))
        assertFalse(guard.isArmed)
        assertFalse(guard.surfaceRetained)
    }

    @Test
    fun successiveArmsKeepRetainedSurfaceWithoutGap() {
        val guard = PendingTransitionGuard()
        guard.armGuide(2)
        assertTrue(guard.surfaceRetained)
        // Nouvelle transition sans libération intermédiaire : la surface reste
        // conservée en continu — aucun clignotement noir entre les deux.
        guard.armGuide(3)
        assertTrue(guard.surfaceRetained)
        // L'accusé périmé de la scène 2 ne libère pas la surface de la scène 3.
        assertFalse(guard.confirmGuide(2))
        assertTrue(guard.surfaceRetained)
        assertTrue(guard.confirmGuide(3))
        assertFalse(guard.surfaceRetained)
    }

    @Test
    fun staleTimeoutDoesNotDropRetainedSurface() {
        val guard = PendingTransitionGuard()
        val firstToken = guard.armGuide(2)
        val secondToken = guard.armGuide(3)
        assertEquals(PendingTransitionGuard.TimeoutDecision.IGNORE, guard.onTimeout(firstToken))
        assertTrue(guard.surfaceRetained)
        assertEquals(PendingTransitionGuard.TimeoutDecision.RETRY, guard.onTimeout(secondToken))
        assertTrue(guard.surfaceRetained)
    }

    @Test
    fun unarmedGuardRetainsNoSurface() {
        val guard = PendingTransitionGuard()
        assertFalse(guard.isArmed)
        assertFalse(guard.surfaceRetained)
        // Aucune confirmation/timeout parasite ne peut créer une surface retenue.
        assertFalse(guard.confirmGuide(2))
        assertFalse(guard.confirmScreen("s-sector"))
        assertEquals(PendingTransitionGuard.TimeoutDecision.IGNORE, guard.onTimeout(1))
        assertFalse(guard.surfaceRetained)
    }
}
