package com.vitrinevideo.engine

import com.vitrinevideo.engine.pkg.TemplatePackageLoader
import com.vitrinevideo.engine.rotation.CreativePlanFingerprint
import com.vitrinevideo.engine.rotation.InternalMontageRecipe
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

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
        val sharedMusicRoot = stageMusicLibraries()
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

    /** Mirrors the app repository's private Beauty T4 manifest staging without changing source assets. */
    private fun stageMusicLibraries(): File {
        val sourceRoot = TestAssetLocator.projectFile("vitrine-video-app/src/main/assets/music")
        val stagedRoot = tmp.newFolder("creative-music-root")
        sourceRoot.listFiles()
            .orEmpty()
            .filter { it.isDirectory }
            .forEach { it.copyRecursively(File(stagedRoot, it.name), overwrite = true) }

        val sourceManifestFile = File(stagedRoot, "RESTAURATION-T1/1.0.0/library.json")
        val stagedManifest = JSONObject(sourceManifestFile.readText()).apply {
            put("template_id", "BEAUTE-T4-ADAPTE")
            put("version", "1.0.0")
            put("audio_profile", "beaute_t4_t1_music_cycle_v1")
            getJSONArray("tracks").let { tracks ->
                for (index in 0 until tracks.length()) {
                    tracks.getJSONObject(index).apply {
                        put("vault_template_id", "RESTAURATION-T1")
                        put("vault_version", "1.0.0")
                    }
                }
            }
        }
        File(stagedRoot, "BEAUTE-T4-ADAPTE/1.0.0/library.json").apply {
            parentFile!!.mkdirs()
            writeText(stagedManifest.toString(2))
        }
        return stagedRoot
    }
}
