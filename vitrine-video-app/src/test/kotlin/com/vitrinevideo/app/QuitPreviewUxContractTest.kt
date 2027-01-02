package com.vitrinevideo.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * UX V2 — libellés propres + bouton QUITTER des prévisualisations intermédiaires.
 *
 * Contrats verrouillés :
 * - le glyphe texte « → » (U+2192), mal rendu sur l'appareil (« ’n »), ne
 *   subsiste dans aucun libellé de bouton : la flèche de SCÈNE SUIVANTE /
 *   PASSER AU MONTAGE est une icône vectorielle (ic_suivant) ;
 * - l'en-tête natif de revue (buildReviewOverlay) contient un bouton
 *   QUITTER rouge avant le titre, branché sur la confirmation ;
 *   la prévisualisation finale (buildFinalOverlay) n'en contient aucun ;
 * - le dialogue affiche le titre et le message d'avertissement exacts,
 *   ANNULER neutre, OUI, QUITTER ;
 * - la confirmation réutilise le circuit de nettoyage existant et vérifié
 *   (abandonActiveCreationSession → abandonActiveCreation) puis arme le
 *   garde de transition (UX V3) : la revue reste affichée pendant le
 *   chargement des modèles du secteur et ne bascule qu'à la confirmation
 *   de l'écran réel — jamais de flash « Parle fort », jamais d'écran noir.
 *   Un échec de nettoyage laisse la session récupérable.
 */
class QuitPreviewUxContractTest {

    private fun sourceFile(relative: String): File {
        val candidates = listOf(
            File("src/main/$relative"),
            File("vitrine-video-app/src/main/$relative")
        )
        return candidates.firstOrNull { it.isFile }
            ?: error("Fichier introuvable: $relative depuis ${File(".").absolutePath}")
    }

    private fun text(relative: String): String = sourceFile(relative).readText()

    private fun mainActivityText(): String =
        text("kotlin/com/vitrinevideo/app/MainActivity.kt")

    private fun segment(source: String, start: String, end: String): String {
        val a = source.indexOf(start)
        val b = source.indexOf(end, a)
        assertTrue("repère introuvable: $start", a >= 0 && b > a)
        return source.substring(a, b)
    }

    @Test
    fun previewLabelsHaveNoBrokenArrowGlyph() {
        val main = mainActivityText()
        // Aucun libellé d'interface ne doit plus contenir le glyphe « → ».
        assertFalse(main.contains("\"SCÈNE SUIVANTE →\""))
        assertFalse(main.contains("\"NEXT SCENE →\""))
        assertFalse(main.contains("\"PASSER AU MONTAGE →\""))
        assertFalse(main.contains("\"GO TO EDITING →\""))
        // Les libellés restent les mêmes, seuls le suffixe cassé disparaît.
        assertTrue(main.contains("if (fr()) \"SCÈNE SUIVANTE\" else \"NEXT SCENE\""))
        assertTrue(main.contains("if (fr()) \"PASSER AU MONTAGE\" else \"GO TO EDITING\""))
        // La flèche est rendue par une icône vectorielle reliable.
        assertTrue(main.contains("R.drawable.ic_suivant"))
        assertTrue(main.contains("setCompoundDrawablesRelative(null, null, arrowIcon, null)"))
    }

    @Test
    fun quitButtonIsInReviewHeaderOnly() {
        val main = mainActivityText()
        val review = segment(main, "fun buildReviewOverlay()", "fun buildFinalOverlay()")
        val finale = segment(main, "fun buildFinalOverlay()", "fun setupWebView()")

        // Prévisualisation intermédiaire : Quitter en tête de l'en-tête, avant le titre.
        assertTrue(review.contains("revQuitBtn = makeQuitButton { showQuitShootConfirmation() }"))
        assertTrue(
            "Quitter rattaché avant le titre dans l'en-tête de revue",
            review.indexOf("revHeaderContainer.addView(revQuitBtn)") <
                review.indexOf("revHeaderContainer.addView(revHeaderTitle")
        )
        assertTrue(main.contains("private fun makeQuitButton(onClick: () -> Unit): LinearLayout"))
        assertTrue(main.contains("R.drawable.ic_quitter"))

        // Prévisualisation finale de la publicité : aucun bouton Quitter.
        assertFalse(finale.contains("makeQuitButton"))
        assertFalse(finale.contains("showQuitShootConfirmation"))
    }

    @Test
    fun quitConfirmationShowsExactWarningAndSafeActions() {
        val main = mainActivityText()
        val dialog = segment(main, "fun showQuitShootConfirmation()", "fun quitCurrentShootFromPreview()")

        assertTrue(dialog.contains("\"Abandonner ce tournage ?\""))
        // Message exact validé par le fondateur (Phase 1 → Phase 2).
        assertTrue(
            dialog.contains(
                "Attention, si vous quittez maintenant, vous perdez les vidéos que vous venez de faire. Voulez-vous vraiment sortir ?"
            )
        )
        assertTrue(dialog.contains("\"ANNULER\""))
        assertTrue(dialog.contains("\"OUI, QUITTER\""))
        // La confirmation positive délègue à la sortie sécurisée ; ANNULER = null (aucun effet).
        assertTrue(dialog.contains("quitCurrentShootFromPreview()"))
        assertTrue(dialog.contains(".setNegativeButton(if (fr()) \"ANNULER\" else \"CANCEL\", null)"))
    }

    @Test
    fun confirmedQuitReusesVerifiedCleanupAndReturnsToTemplates() {
        val main = mainActivityText()

        // La sortie confirmée nettoie via le circuit vérifié puis arme le
        // garde de transition : l'overlay n'est PAS masqué immédiatement
        // (la bascule atomique appartient à hidePendingTransitionCover).
        val quit = segment(main, "fun quitCurrentShootFromPreview()", "fun navigateAfterSceneAccepted")
        assertTrue(quit.contains("val abandoned = abandonActiveCreationSession()"))
        assertTrue(quit.contains("pendingTransitionGuard.armScreen(sectorModelsScreenId())"))
        assertTrue(quit.contains("armPendingTransition("))
        assertFalse(quit.contains("showOverlay(OverlayState.NONE)"))

        // Destination par secteur, identifiée par l'accusé onScreenChanged.
        val dest = segment(main, "fun sectorModelsScreenId()", "fun quitCurrentShootFromPreview()")
        assertTrue(dest.contains("\"s-formats-beaute\""))
        assertTrue(dest.contains("\"s-formats-resto\""))
        assertTrue(dest.contains("\"s-formats-commerce\""))

        // Le circuit réutilisé : suppression vérifiée puis retour templates.
        val abandon = segment(main, "fun abandonActiveCreationSession()", "fun closeActiveCreationAndExitToTemplates()")
        assertTrue(abandon.contains("sessionManager.abandonActiveCreation()"))
        val close = segment(main, "fun closeActiveCreationAndExitToTemplates()", "fun showQuitShootConfirmation()")
        assertTrue(close.contains("VitrineNativeCallback.exitToTemplates()"))
        assertTrue(close.contains("return false"))
        assertTrue(close.contains("return true"))
    }

    @Test
    fun quitAndArrowIconsAreVectorDrawables() {
        val quitter = text("res/drawable/ic_quitter.xml")
        assertTrue(quitter.contains("<?xml version=\"1.0\" encoding=\"utf-8\"?>"))
        assertTrue(quitter.contains("M16,17 L21,12 L16,7"))
        assertTrue(quitter.contains("#D92B2B"))

        val suivant = text("res/drawable/ic_suivant.xml")
        assertTrue(suivant.contains("M13,5 L20,12 L13,19"))
        assertTrue(suivant.contains("#FFFFFF"))
    }
}
