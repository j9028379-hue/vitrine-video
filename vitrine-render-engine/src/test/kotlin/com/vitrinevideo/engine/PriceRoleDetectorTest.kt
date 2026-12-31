package com.vitrinevideo.engine

import com.vitrinevideo.engine.graphics.PriceRoleDetector
import com.vitrinevideo.engine.interpreter.TextEntryAnim
import com.vitrinevideo.engine.interpreter.TextWindowSpec
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Ordre fondateur §4 : le badge prix orange se déclenche sur les rôles
 * commerciaux résolus (flags contrat prix, clés prix/montant, texte prix
 * autonome), jamais sur le seul fieldKey "prix" — et jamais sur une
 * mauvaise information (téléphone, phrase, valeur sans chiffre).
 */
class PriceRoleDetectorTest {

    private fun spec(
        fieldKey: String = "champ",
        groupNumericPrice: Boolean = false,
        appendCurrencyWhenAbsent: String? = null,
        pricePrefixWhenAbsent: String? = null,
        textKind: String? = null,
        skipAutoWhatsappPrefix: Boolean = false
    ) = TextWindowSpec(
        startFrame = 0,
        endFrameExcluded = 90,
        fieldKey = fieldKey,
        entryAnim = TextEntryAnim.COUPE,
        groupNumericPrice = groupNumericPrice,
        appendCurrencyWhenAbsent = appendCurrencyWhenAbsent,
        pricePrefixWhenAbsent = pricePrefixWhenAbsent,
        textKind = textKind,
        skipAutoWhatsappPrefix = skipAutoWhatsappPrefix
    )

    @Test
    fun priceKeysAreBadged() {
        assertTrue(PriceRoleDetector.isPriceWindow(spec(fieldKey = "prix"), "1 500 FCFA"))
        assertTrue(PriceRoleDetector.isPriceWindow(spec(fieldKey = "montant"), "2 500"))
        assertTrue(PriceRoleDetector.isPriceWindow(spec(fieldKey = "PRIX"), "750"))
        assertTrue(PriceRoleDetector.isPriceWindow(spec(fieldKey = "price"), "15 000"))
        assertTrue(PriceRoleDetector.isPriceWindow(spec(fieldKey = "tarif"), "3 000 FCFA"))
    }

    @Test
    fun contractPriceFlagsAreBadgedWhateverTheKey() {
        assertTrue(
            PriceRoleDetector.isPriceWindow(
                spec(fieldKey = "produit", groupNumericPrice = true), "12 000"
            )
        )
        assertTrue(
            PriceRoleDetector.isPriceWindow(
                spec(fieldKey = "offre", appendCurrencyWhenAbsent = "FCFA"), "500"
            )
        )
        assertTrue(
            PriceRoleDetector.isPriceWindow(
                spec(fieldKey = "offre", pricePrefixWhenAbsent = "À partir de"), "1 500 FCFA"
            )
        )
    }

    @Test
    fun t4PrixTextKindIsBadged() {
        assertTrue(
            PriceRoleDetector.isPriceWindow(spec(fieldKey = "bloc_t4", textKind = "prix"), "9 900 FCFA")
        )
    }

    @Test
    fun standalonePriceTextIsBadgedOnlyWhenShapedLikeAPrice() {
        assertTrue(PriceRoleDetector.isPriceWindow(spec(), "15 000 F CFA"))
        assertTrue(PriceRoleDetector.isPriceWindow(spec(), "1 500 €"))
        assertTrue(PriceRoleDetector.isPriceWindow(spec(), "500 FCFA"))
        // Une phrase mentionnant un montant n'est jamais badgée par le motif texte.
        assertFalse(PriceRoleDetector.isPriceWindow(spec(fieldKey = "accroche"), "Plat du jour à 1 500 FCFA"))
        assertFalse(PriceRoleDetector.isPriceWindow(spec(fieldKey = "accroche"), "Remise sur tout 5000 FCFA"))
    }

    @Test
    fun neverBadgesPhoneNumbersOrDigitFreeText() {
        // Un numéro de téléphone n'est jamais un prix, même sous une clé prix.
        assertFalse(PriceRoleDetector.isPriceWindow(spec(fieldKey = "prix"), "+229 97 12 34 56"))
        assertFalse(PriceRoleDetector.isPriceWindow(spec(fieldKey = "telephone"), "+22997123456"))
        // Sans chiffre, rien à badger (ex. "Gratuit").
        assertFalse(PriceRoleDetector.isPriceWindow(spec(fieldKey = "prix"), "Gratuit"))
        // Les clés ambiguës ne suffisent pas.
        assertFalse(PriceRoleDetector.isPriceWindow(spec(fieldKey = "total"), "Total articles : 3"))
    }

    @Test
    fun phoneWindowsAreDetectedOnlyForPhoneShapedLines() {
        assertTrue(PriceRoleDetector.isPhoneWindow(spec(fieldKey = "telephone"), "+229 97 12 34 56"))
        assertTrue(PriceRoleDetector.isPhoneWindow(spec(fieldKey = "whatsapp"), "+22997123456"))
        assertTrue(
            PriceRoleDetector.isPhoneWindow(
                spec(fieldKey = "contact", skipAutoWhatsappPrefix = true), "97 12 34 56"
            )
        )
        // Un contact-ou-ville retombant sur une ville n'est jamais masqué comme numéro.
        assertFalse(PriceRoleDetector.isPhoneWindow(spec(fieldKey = "contact"), "Cotonou"))
        assertFalse(PriceRoleDetector.isPhoneWindow(spec(fieldKey = "prix"), "1 500 FCFA"))
        assertFalse(PriceRoleDetector.isPhoneWindow(spec(fieldKey = "champ"), "+229 97 12 34 56"))
    }

    @Test
    fun phoneLikeShapeIsStrict() {
        assertTrue(PriceRoleDetector.isPhoneLike("+229 97 12 34 56"))
        assertTrue(PriceRoleDetector.isPhoneLike("97-12-34-56"))
        assertFalse(PriceRoleDetector.isPhoneLike("123 456")) // moins de 7 chiffres
        assertFalse(PriceRoleDetector.isPhoneLike("1 500 000 FCFA")) // devise : prix, pas téléphone
        assertFalse(PriceRoleDetector.isPhoneLike("Cotonou-centre"))
    }
}
