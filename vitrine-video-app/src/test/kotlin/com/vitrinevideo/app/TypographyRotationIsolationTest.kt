package com.vitrinevideo.app

import com.vitrinevideo.app.flow.RotationProfiles
import com.vitrinevideo.engine.graphics.TypographyLegibilityPolicy
import com.vitrinevideo.engine.interpreter.TextStyleSpec
import com.vitrinevideo.engine.interpreter.TextWindowSpec
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * Corrective typographie V1 x rotation dynamique : la politique de lisibilité
 * s'applique en copie au moment du rendu (natif comme profils temporaires)
 * sans jamais contaminer le plan maître ni cumuler d'agrandissement entre
 * deux constructions, même quand le profil temporaire partage l'instance du
 * spec maître (profil natif).
 */
class TypographyRotationIsolationTest {

    @get:Rule val tmp = TemporaryFolder()

    @Test
    fun legibilityPolicyNeverContaminatesMasterThroughProfileCopies() {
        val dir = File(tmp.root, "COMMERCE-T2").apply { mkdirs() }
        val smallOverride = TextStyleSpec(
            fontSizePx = 35.0, maxWidthPx = 624.0, lineSpacingPx = 40.25,
            twoLineBaseY = 600.0, singleLineBaseY = 650.0, emRefPx = 35.0
        )
        val windows = RotationTestFixtures.defaultWindows().map { w ->
            if (w.fieldKey == "produit") w.copy(overrideStyle = smallOverride) else w
        }
        val target = RotationTestFixtures.pkg(dir, "COMMERCE-T2", windows = windows)
        val master = target.renderPlan
        val masterHash = RotationProfiles.planStructuralHash(master)

        // Profil natif : effectivePlan est le maître lui-même (instance partagée).
        val built = RotationProfiles.build(
            target, "COMMERCE-T2", "COMMERCE-T2",
            RotationProfiles.CellCode.D, RotationTestFixtures.filledResponses()
        )
        val sourceSpec = built.effectivePlan.textOverlay!!

        // Deux constructions d'overlay successives repartent de la même source brute.
        val first = TypographyLegibilityPolicy.applyToSpec(sourceSpec)
        val second = TypographyLegibilityPolicy.applyToSpec(sourceSpec)

        // La copie est agrandie selon la politique (35px -> 40.25px, défaut fixture 32px -> 36.8px).
        assertEquals(35.0 * 1.15, first.windows.first { it.fieldKey == "produit" }.overrideStyle!!.fontSizePx, 0.001)
        assertEquals(32.0 * 1.15, first.defaultStyle.fontSizePx, 0.001)
        // Pas de cumul entre constructions.
        assertEquals(first, second)

        // Le plan maître reste strictement intact, tailles déclarées comprises.
        assertEquals(masterHash, RotationProfiles.planStructuralHash(master))
        assertEquals(35.0, master.textOverlay!!.windows.first { it.fieldKey == "produit" }.overrideStyle!!.fontSizePx, 0.001)
        assertEquals(32.0, master.textOverlay!!.defaultStyle.fontSizePx, 0.001)
    }

    @Test
    fun legibilityPolicyAppliesIdenticallyToTemporaryRotationProfiles() {
        val dir = File(tmp.root, "RESTAURATION-T1").apply { mkdirs() }
        val smallOverride = TextStyleSpec(
            fontSizePx = 21.0, maxWidthPx = 624.0, lineSpacingPx = 24.15,
            twoLineBaseY = 600.0, singleLineBaseY = 650.0, emRefPx = 21.0
        )
        val windows: List<TextWindowSpec> = RotationTestFixtures.defaultWindows().map { w ->
            if (w.fieldKey == "prix") w.copy(overrideStyle = smallOverride) else w
        }
        val target = RotationTestFixtures.pkg(dir, "RESTAURATION-T1", windows = windows)
        val master = target.renderPlan
        val masterHash = RotationProfiles.planStructuralHash(master)

        // Profil temporaire croisé (T) : build construit une copie du plan.
        val built = RotationProfiles.build(
            target, "COMMERCE-T1", "COMMERCE-T1",
            RotationProfiles.CellCode.T, RotationTestFixtures.filledResponses()
        )
        val profileSpec = built.effectivePlan.textOverlay!!
        val adjusted = TypographyLegibilityPolicy.applyToSpec(profileSpec)

        // La copie temporaire reçoit le relèvement V2 du rôle prix (21px -> plancher 44px,
        // au-delà du seuil générique V1 de 28px)...
        assertEquals(44.0, adjusted.windows.first { it.fieldKey == "prix" }.overrideStyle!!.fontSizePx, 0.001)
        // ...sans altérer ni la copie de profil source ni le maître.
        assertEquals(21.0, profileSpec.windows.first { it.fieldKey == "prix" }.overrideStyle!!.fontSizePx, 0.001)
        assertEquals(masterHash, RotationProfiles.planStructuralHash(master))
        assertEquals(21.0, master.textOverlay!!.windows.first { it.fieldKey == "prix" }.overrideStyle!!.fontSizePx, 0.001)
    }
}
