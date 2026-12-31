package com.vitrinevideo.app

import com.vitrinevideo.app.flow.RotationProfiles
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** Règles de normalisation (§7) appliquées sur des copies défensives. */
class RotationProfilesTest {

    @get:Rule val tmp = TemporaryFolder()

    private fun genericPkg(id: String): LoadedTemplatePackage {
        val dir = File(tmp.root, id).apply { mkdirs() }
        return RotationTestFixtures.pkg(dir, id)
    }

    @Test
    fun fixedPromoTextWindowsAreNeutralisedOnlyInCrossProfiles() {
        val dir = File(tmp.root, "RESTAURATION-T1").apply { mkdirs() }
        val windows = RotationTestFixtures.defaultWindows() +
            RotationTestFixtures.window(20, 80, "plat", listOf("PLAT DU JOUR"))
        val target = RotationTestFixtures.pkg(dir, "RESTAURATION-T1", windows = windows)
        val raw = RotationTestFixtures.filledResponses()

        val built = RotationProfiles.build(target, "COMMERCE-T1", "COMMERCE-T1", RotationProfiles.CellCode.T, raw)

        assertTrue(built.neutralizedWindows.any { it.contains("TEXTE_FIXE") })
        assertEquals(windows.size - 1, built.effectivePlan.textOverlay!!.windows.size)
        // Le plan maître est inchangé.
        assertEquals(windows.size, target.renderPlan.textOverlay!!.windows.size)
        assertNull(built.blockedReason)
    }

    @Test
    fun demonstrationAbsentNeutralisesItsWindowAndOptionalisesTheField() {
        val dir = File(tmp.root, "COMMERCE-T3").apply { mkdirs() }
        val windows = RotationTestFixtures.defaultWindows() +
            RotationTestFixtures.window(200, 260, "demonstration", listOf("{demonstration}"))
        val target = RotationTestFixtures.pkg(
            dir, "COMMERCE-T3",
            requiredKeys = listOf("nom", "produit", "demonstration"),
            optionalKeys = listOf("prix", "whatsapp", "quartier"),
            windows = windows
        )
        val raw = RotationTestFixtures.filledResponses() - "demonstration"

        val built = RotationProfiles.build(target, "COMMERCE-T1", "COMMERCE-T1", RotationProfiles.CellCode.T, raw)

        assertTrue(built.neutralizedWindows.any { it.contains("demonstration") && it.contains("CHAMP_ABSENT") })
        assertFalse(built.adaptedResponses.containsKey("demonstration"))
        // Jamais de transformation accroche -> demonstration (§7.2).
        assertFalse(built.adaptedResponses.containsKey("demonstration"))
        val demoQuestion = built.effectiveFormSpec.questions.first { it.key == "demonstration" }
        assertFalse(demoQuestion.required)
        assertFalse(built.effectiveConstraints!!.requiredResponses.contains("demonstration"))
        // Le formulaire maître garde demonstration requis.
        assertTrue(target.formSpec.questions.first { it.key == "demonstration" }.required)
        assertNull(built.blockedReason)
    }

    @Test
    fun offreMapsToProduitOnlyForRestaurationT5DepartWithRealOfferName() {
        val target = genericPkg("RESTAURATION-T1")
        val raw = linkedMapOf(
            "nom" to "Maquis Chez Aya", "offre" to "Menu DG",
            "prix" to "3 500", "whatsapp" to "+229 01 00 00 00 00", "quartier" to "Dantokpa"
        )
        val built = RotationProfiles.build(target, "RESTAURATION-T5", "RESTAURATION-T5", RotationProfiles.CellCode.C, raw)
        assertEquals("Menu DG", built.adaptedResponses["produit"])
        assertNull(built.blockedReason)

        // Une valeur promotionnelle ne devient jamais un nom de produit (§7.5) :
        // produit reste absent, requis manquant => blocage explicite.
        val promoRaw = raw + ("offre" to "Promo -50% ce week-end")
        val blocked = RotationProfiles.build(target, "RESTAURATION-T5", "RESTAURATION-T5", RotationProfiles.CellCode.C, promoRaw)
        assertFalse(blocked.adaptedResponses.containsKey("produit"))
        assertTrue(blocked.blockedReason!!.contains("produit"))
    }

    @Test
    fun promoMapsToPrixWithCurrencyStrippedAndNoInventedOldPrice() {
        val target = genericPkg("RESTAURATION-T2")
        val raw = linkedMapOf(
            "commerce" to "Boutique Aya", "produit" to "Robe pagne",
            "habituel" to "10 000", "promo" to "8 000 FCFA",
            "localisation" to "Tokpa", "whatsapp" to "+229 01 97 00 00 00"
        )
        val built = RotationProfiles.build(target, "COMMERCE-T4", "COMMERCE-T4", RotationProfiles.CellCode.C, raw)
        assertEquals("8 000", built.adaptedResponses["prix"])
        // Ni l'ancien prix ni un doublon de devise ne sont fabriqués.
        assertFalse(built.adaptedResponses.values.any { it.contains("10 000") })
        assertFalse(built.adaptedResponses.containsKey("habituel"))
    }

    @Test
    fun exactRenamesCommerceAndLocalisationAndStrikethroughWindowsNeutralisedOnC4() {
        val dir = File(tmp.root, "COMMERCE-T4").apply { mkdirs() }
        val windows = listOf(
            RotationTestFixtures.window(480, 540, "habituel", listOf("{habituel}"), strikethrough = true),
            RotationTestFixtures.window(0, 66, "promo", listOf("EN PROMOTION !")),
            RotationTestFixtures.window(190, 240, "produit", listOf("{produit}")),
            RotationTestFixtures.window(700, 760, "whatsapp", listOf("{whatsapp}")),
            RotationTestFixtures.window(30, 80, "nom", listOf("{nom}"))
        )
        val target = RotationTestFixtures.pkg(
            dir, "COMMERCE-T4",
            requiredKeys = listOf("commerce", "produit", "localisation", "whatsapp"),
            optionalKeys = listOf("habituel", "promo"),
            windows = windows
        )
        val raw = RotationTestFixtures.filledResponses() - "commerce" - "localisation" - "habituel" - "promo"

        val built = RotationProfiles.build(target, "COMMERCE-T1", "COMMERCE-T1", RotationProfiles.CellCode.TA, raw)

        assertEquals("Boutique Aya", built.adaptedResponses["commerce"])
        assertEquals("Tokpa", built.adaptedResponses["localisation"])
        // Fenêtre prix barré neutralisée (habituel absent), texte promotionnel neutralisé.
        assertTrue(built.neutralizedWindows.any { it.contains("CHAMP_ABSENT(habituel)") })
        assertTrue(built.neutralizedWindows.any { it.contains("TEXTE_FIXE") })
        assertNull(built.blockedReason)
    }

    @Test
    fun commerceT1TargetRecadrageSetsSourceInFrameZeroOnlyOnTheCopy() {
        val scenes = RotationTestFixtures.defaultScenes(sourceIn = 7)
        val dir = File(tmp.root, "COMMERCE-T1").apply { mkdirs() }
        val target = RotationTestFixtures.pkg(dir, "COMMERCE-T1", version = "2.0.0", scenes = scenes)

        val built = RotationProfiles.build(
            target, "COMMERCE-T2", "COMMERCE-T2", RotationProfiles.CellCode.C,
            RotationTestFixtures.filledResponses()
        )

        assertTrue(built.recadrageC1)
        assertTrue(built.effectivePlan.scenes.flatMap { it.shots }.all { it.sourceInFrame == 0 })
        // Maître intact + listes neuves sur la branche modifiée.
        assertTrue(target.renderPlan.scenes.flatMap { it.shots }.all { it.sourceInFrame == 7 })
        assertNotSame(target.renderPlan.scenes, built.effectivePlan.scenes)
        assertNotSame(target.renderPlan.scenes[0].shots, built.effectivePlan.scenes[0].shots)
    }

    @Test
    fun nativeProfileReturnsMasterPlanIdentically() {
        val target = genericPkg("COMMERCE-T2")
        val raw = RotationTestFixtures.filledResponses()
        val built = RotationProfiles.build(target, "COMMERCE-T2", "COMMERCE-T2", RotationProfiles.CellCode.D, raw)
        assertSame(target.renderPlan, built.effectivePlan)
        assertSame(target.formSpec, built.effectiveFormSpec)
        assertEquals(raw, built.adaptedResponses)
        assertTrue(built.neutralizedWindows.isEmpty())
        assertNull(built.blockedReason)
    }

    @Test
    fun unknownOrCompatiblePropertiesArePreserved() {
        val target = genericPkg("RESTAURATION-T2")
        val built = RotationProfiles.build(
            target, "COMMERCE-T1", "COMMERCE-T1", RotationProfiles.CellCode.C,
            RotationTestFixtures.filledResponses()
        )
        // Toutes les fenêtres compatibles restent, mêmes instances de branches non touchées.
        assertEquals(
            target.renderPlan.textOverlay!!.windows.size,
            built.effectivePlan.textOverlay!!.windows.size
        )
        assertSame(target.renderPlan.transitions, built.effectivePlan.transitions)
        assertSame(target.renderPlan.visualEffects, built.effectivePlan.visualEffects)
        assertNull(built.blockedReason)
        assertEquals(RotationProfiles.CompositionVerdict.EXPLOITABLE, built.composition.verdict)
    }

    @Test
    fun compositionBlocksWhenNoProductOrShopWindowSurvives() {
        val dir = File(tmp.root, "RESTAURATION-T3").apply { mkdirs() }
        val windows = listOf(
            RotationTestFixtures.window(190, 240, "produit", listOf("{produit}")),
            RotationTestFixtures.window(20, 80, "plat", listOf("PLAT DU JOUR"))
        )
        val target = RotationTestFixtures.pkg(
            dir, "RESTAURATION-T3",
            requiredKeys = listOf("nom", "whatsapp"),
            optionalKeys = listOf("produit", "prix", "quartier"),
            windows = windows
        )
        val raw = linkedMapOf("nom" to "Maquis", "whatsapp" to "+229 01 00 00 00 00")
        val built = RotationProfiles.build(target, "COMMERCE-T4", "COMMERCE-T4", RotationProfiles.CellCode.C, raw)
        assertEquals(RotationProfiles.CompositionVerdict.BLOQUE, built.composition.verdict)
        assertEquals(0, built.composition.activeWindowCount)
        assertTrue(built.blockedReason != null)
    }

    @Test
    fun priceFormatNeverDoublesCurrencyWhenTargetPrintsItLiterally() {
        val dir = File(tmp.root, "RESTAURATION-T1b").apply { mkdirs() }
        val windows = listOf(
            RotationTestFixtures.window(190, 240, "produit", listOf("{produit}")),
            RotationTestFixtures.window(430, 480, "prix", listOf("{prix} FCFA"))
        )
        val target = RotationTestFixtures.pkg(dir, "RESTAURATION-T1", windows = windows)
        val raw = RotationTestFixtures.filledResponses("prix" to "8 000 FCFA")
        val built = RotationProfiles.build(target, "COMMERCE-T2", "COMMERCE-T2", RotationProfiles.CellCode.C, raw)
        assertEquals("8 000", built.adaptedResponses["prix"])
    }
}
