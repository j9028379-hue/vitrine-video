package com.vitrinevideo.engine

import com.vitrinevideo.engine.pkg.TemplatePackageLoader
import com.vitrinevideo.engine.rotation.CreativePlanFingerprint
import com.vitrinevideo.engine.rotation.InternalMontageRecipe
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class UniversalMontageCreativeFingerprintTest {
    @get:Rule
    val tmp = TemporaryFolder()

    @Test
    fun everyPhysicalTargetHasNativeSlotPlusElevenSemanticCreativeFingerprints() {
        val packageNames = listOf(
            "BEAUTE-T1-ADAPTE-1.0.0.zip",
            "BEAUTE-T2-3.0.0.zip",
            "BEAUTE-T4-ADAPTE-1.0.0.zip",
            "COMMERCE-T1-2.0.0.zip",
            "COMMERCE-T2-1.0.0.zip",
            "COMMERCE-T3-1.0.0.zip",
            "COMMERCE-T4-1.0.0.zip",
            "RESTAURATION-T1-1.0.0.zip",
            "RESTAURATION-T2-1.0.0.zip",
            "RESTAURATION-T3-1.0.0.zip",
            "RESTAURATION-T5-1.0.0.zip"
        )
        val sharedMusicRoot = TestAssetLocator.projectFile("vitrine-video-app/src/main/assets/music")
        packageNames.forEachIndexed { index, name ->
            val pkg = TemplatePackageLoader.importZip(
                TestAssetLocator.packageZip(name),
                tmp.newFolder("creative-$index"),
                sharedMusicRoot
            )
            val variants = InternalMontageRecipe.fromTargetVariants(pkg)
            assertEquals(11, variants.size)
            assertEquals((2..12).toList(), variants.map { it.recipe.position })
            val fingerprints = listOf(CreativePlanFingerprint.sha256(pkg.renderPlan)) +
                variants.map { CreativePlanFingerprint.sha256(it.plan) }
            assertEquals("$name must have 12 semantic fingerprints", 12, fingerprints.distinct().size)

            // Technical renaming alone cannot manufacture a new creative fingerprint.
            val renamed = variants.first().plan.copy(
                scenes = variants.first().plan.scenes.map { scene ->
                    scene.copy(
                        id = "renamed-scene",
                        shots = scene.shots.map { shot -> shot.copy(shotId = "renamed-shot") }
                    )
                }
            )
            assertEquals(CreativePlanFingerprint.sha256(variants.first().plan), CreativePlanFingerprint.sha256(renamed))
            assertNotEquals(fingerprints.first(), fingerprints[1])
            assertTrue(variants.all { it.plan.scenes.map { scene -> scene.id } == pkg.renderPlan.scenes.map { scene -> scene.id } })
            assertTrue(variants.all { it.plan.transitions == pkg.renderPlan.transitions })
            assertTrue(variants.all { it.plan.visualEffects == pkg.renderPlan.visualEffects })
            assertTrue(variants.all { it.plan.textOverlay == pkg.renderPlan.textOverlay })
        }
    }
}
