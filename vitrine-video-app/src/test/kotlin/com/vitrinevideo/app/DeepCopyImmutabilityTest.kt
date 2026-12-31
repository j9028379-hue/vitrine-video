package com.vitrinevideo.app

import com.vitrinevideo.app.flow.RotationProfiles
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.security.MessageDigest

/**
 * Immuabilité profonde (§6.3, §18B) : construire un profil temporaire ne
 * mute jamais le plan maître, ses collections, ni les fichiers du package.
 * Les branches modifiées sont des listes neuves ; les branches intactes
 * peuvent être partagées (aucun code de production ne les mute).
 */
class DeepCopyImmutabilityTest {

    @get:Rule val tmp = TemporaryFolder()

    private fun sha256(file: File): String =
        MessageDigest.getInstance("SHA-256").digest(file.readBytes())
            .joinToString("") { "%02x".format(it) }

    @Test
    fun crossProfilesNeverMutateMasterPlanOrPackageFiles() {
        val dir = File(tmp.root, "COMMERCE-T3").apply { mkdirs() }
        val contract = File(dir, "partition.json").apply { writeText("""{"template":"maître"}""") }
        val windows = RotationTestFixtures.defaultWindows() +
            RotationTestFixtures.window(200, 260, "demonstration", listOf("{demonstration}")) +
            RotationTestFixtures.window(20, 80, "plat", listOf("PLAT DU JOUR"))
        val target = RotationTestFixtures.pkg(
            dir, "COMMERCE-T3",
            requiredKeys = listOf("nom", "produit", "demonstration"),
            optionalKeys = listOf("prix", "whatsapp", "quartier"),
            windows = windows
        )
        val masterPlan = target.renderPlan
        val masterWindows = masterPlan.textOverlay!!.windows
        val masterHash = RotationProfiles.planStructuralHash(masterPlan)
        val fileHashBefore = sha256(contract)

        val raw = RotationTestFixtures.filledResponses() - "demonstration"
        val built = RotationProfiles.build(target, "COMMERCE-T1", "COMMERCE-T1", RotationProfiles.CellCode.T, raw)

        // Deux neutralisations (demonstration + texte fixe) sur la copie uniquement.
        assertEquals(2, built.neutralizedWindows.size)
        assertNotSame(masterWindows, built.effectivePlan.textOverlay!!.windows)
        assertEquals(windows.size - 2, built.effectivePlan.textOverlay!!.windows.size)

        // Maître strictement inchangé : mêmes instances, même contenu, même empreinte.
        assertSame(masterWindows, masterPlan.textOverlay!!.windows)
        assertEquals(windows.size, masterWindows.size)
        assertEquals(masterHash, RotationProfiles.planStructuralHash(masterPlan))
        assertEquals(fileHashBefore, sha256(contract))
    }

    @Test
    fun successiveProfilesDoNotContaminateEachOther() {
        val dir = File(tmp.root, "RESTAURATION-T5x").apply { mkdirs() }
        val windows = RotationTestFixtures.defaultWindows() +
            RotationTestFixtures.window(200, 260, "offre", listOf("{offre}")) +
            RotationTestFixtures.window(300, 360, "contenu", listOf("{contenu}"))
        val target = RotationTestFixtures.pkg(
            dir, "RESTAURATION-T5",
            requiredKeys = listOf("nom", "prix", "whatsapp", "quartier"),
            optionalKeys = listOf("offre", "contenu"),
            windows = windows
        )
        // Production 1 : offre/contenu absents -> neutralisés sur cette copie
        // (la fenêtre produit l'est aussi : le formulaire R-T5 ne collecte pas `produit`).
        val first = RotationProfiles.build(
            target, "COMMERCE-T1", "COMMERCE-T1", RotationProfiles.CellCode.C,
            RotationTestFixtures.filledResponses() - "offre" - "contenu"
        )
        assertEquals(windows.size - 3, first.effectivePlan.textOverlay!!.windows.size)
        assertTrue(first.neutralizedWindows.any { it.contains("offre") })
        assertTrue(first.neutralizedWindows.any { it.contains("contenu") })
        // Production 2 (même maître) : offre/contenu présents -> fenêtres restaurées.
        val second = RotationProfiles.build(
            target, "RESTAURATION-T1", "RESTAURATION-T1", RotationProfiles.CellCode.C,
            RotationTestFixtures.filledResponses()
        )
        assertEquals(windows.size - 1, second.effectivePlan.textOverlay!!.windows.size)
        val secondKeys = second.effectivePlan.textOverlay!!.windows.map { it.fieldKey }
        assertTrue(secondKeys.contains("offre"))
        assertTrue(secondKeys.contains("contenu"))
        assertTrue(second.neutralizedWindows.none { it.contains("offre") || it.contains("contenu") })
        // Le maître n'a jamais changé entre les deux productions.
        assertEquals(windows.size, target.renderPlan.textOverlay!!.windows.size)
    }

    @Test
    fun adaptedPackageCopyDoesNotReplaceMasterInCacheSemantics() {
        val dir = File(tmp.root, "COMMERCE-T1").apply { mkdirs() }
        val scenes = RotationTestFixtures.defaultScenes(sourceIn = 7)
        val master = RotationTestFixtures.pkg(dir, "COMMERCE-T1", version = "2.0.0", scenes = scenes)
        val built = RotationProfiles.build(
            master, "COMMERCE-T2", "COMMERCE-T2", RotationProfiles.CellCode.C,
            RotationTestFixtures.filledResponses()
        )
        val effectivePkg = master.copy(
            renderPlan = built.effectivePlan,
            formSpec = built.effectiveFormSpec,
            jobSchemaConstraints = built.effectiveConstraints
        )
        // L'original reste l'original ; la copie porte le profil temporaire.
        assertEquals(7, master.renderPlan.scenes[0].shots[0].sourceInFrame)
        assertEquals(0, effectivePkg.renderPlan.scenes[0].shots[0].sourceInFrame)
        assertEquals("COMMERCE-T1", effectivePkg.templateId)
        assertEquals("2.0.0", effectivePkg.version)
    }
}
