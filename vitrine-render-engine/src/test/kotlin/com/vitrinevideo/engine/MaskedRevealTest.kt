package com.vitrinevideo.engine

import com.vitrinevideo.engine.graphics.MaskedReveal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Ordre fondateur §5 : construction progressive masquée des prix et
 * téléphones. Invariants testés : groupes entiers uniquement (le séparateur
 * précède son groupe, la devise reste soudée au dernier groupe), suffixe
 * masqué à tout progrès < 1, valeur finale exacte à progrès = 1.
 */
class MaskedRevealTest {

    @Test
    fun tokenizeKeepsSeparatorsWithFollowingGroupAndCurrencyAttached() {
        assertEquals(listOf("1", " 500", " 000 FCFA"), MaskedReveal.tokenize("1 500 000 FCFA"))
        assertEquals(listOf("15", " 000 F CFA"), MaskedReveal.tokenize("15 000 F CFA"))
        assertEquals(listOf("+229", " 97", " 12", " 34", " 56"), MaskedReveal.tokenize("+229 97 12 34 56"))
        assertEquals(listOf("1500"), MaskedReveal.tokenize("1500"))
        assertEquals(listOf("FCFA"), MaskedReveal.tokenize("FCFA"))
        assertEquals(emptyList<String>(), MaskedReveal.tokenize(""))
    }

    @Test
    fun visiblePrefixAdvancesByWholeGroupsOnly() {
        val value = "1 500 000 FCFA" // jetons : "1" / " 500" / " 000 FCFA" (cumuls 1, 5, 14)
        assertEquals(14, value.length)
        assertEquals(0, MaskedReveal.visibleCharCount(value, 0f))
        assertEquals(1, MaskedReveal.visibleCharCount(value, 0.34f))
        assertEquals(1, MaskedReveal.visibleCharCount(value, 0.66f))
        assertEquals(5, MaskedReveal.visibleCharCount(value, 0.67f))
        // Le dernier groupe (avec la devise) reste masqué jusqu'à la fin.
        assertEquals(5, MaskedReveal.visibleCharCount(value, 0.99f))
        assertEquals(14, MaskedReveal.visibleCharCount(value, 1f))
    }

    @Test
    fun visiblePrefixNeverSplitsATokenAtAnyProgress() {
        val values = listOf("1 500 000 FCFA", "+229 97 12 34 56", "15 000 F CFA", "750")
        values.forEach { value ->
            val tokens = MaskedReveal.tokenize(value)
            val boundaries = tokens.runningFold(0) { acc, token -> acc + token.length }.toSet()
            for (step in 0..1000) {
                val visible = MaskedReveal.visibleCharCount(value, step / 1000f)
                assertTrue("progress=$step visible=$visible value=$value", visible in boundaries)
            }
        }
    }

    @Test
    fun singleGroupValueRevealsAsOneBlock() {
        assertEquals(0, MaskedReveal.visibleCharCount("1500", 0.99f))
        assertEquals(4, MaskedReveal.visibleCharCount("1500", 1f))
        assertEquals(7, MaskedReveal.visibleCharCount("+229 97 12 34 56", 0.4f))
        assertEquals(16, MaskedReveal.visibleCharCount("+229 97 12 34 56", 1f))
    }

    @Test
    fun revealClockHasMinimumSpanAndReachesExactlyOne() {
        assertEquals(0f, MaskedReveal.revealProgress(0, null), 0.0001f)
        assertEquals(1f, MaskedReveal.revealProgress(18, null), 0.0001f)
        // Palier minimal de 18 frames même si l'entrée contrat est instantanée.
        assertEquals(MaskedReveal.revealProgress(9, null), MaskedReveal.revealProgress(9, 1), 0.0001f)
        assertEquals(0.875f, MaskedReveal.revealProgress(9, null), 0.001f)
        // Entrée contrat longue : le progrès suit sa durée.
        assertEquals(1f, MaskedReveal.revealProgress(60, 60), 0.0001f)
        assertEquals(0.1426f, MaskedReveal.revealProgress(3, 60), 0.001f)
        var previous = -1f
        for (elapsed in 0..40) {
            val current = MaskedReveal.revealProgress(elapsed, null)
            assertTrue("non monotone à $elapsed", current >= previous)
            previous = current
        }
    }
}
