package com.vitrinevideo.app

import com.vitrinevideo.app.flow.BeautyCameraPromptCustomizer
import com.vitrinevideo.app.flow.BeautyTemplatePackageBinding
import com.vitrinevideo.app.flow.TemplateCatalogue
import com.vitrinevideo.engine.capture.SceneCaptureGuideSpec
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage
import com.vitrinevideo.engine.pkg.TemplatePackageLoader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.FileInputStream

/**
 * V21.2 — contrôle des consignes caméra Beauty (9 identités × 4 scènes × 2 langues).
 * Vérifie que seul onScreenPrompt est remplacé, que les packages canoniques et
 * les parcours Commerce/Restauration restent strictement inchangés.
 */
class BeautyCameraPromptCustomizerTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val expectedFr = listOf(
        "Présente la prestation ou le soin que tu vas réaliser. Montre clairement la personne ou la zone concernée, avec son accord.",
        "Filme le geste principal de la prestation. Garde tes mains et ton travail bien visibles.",
        "Approche doucement le téléphone pour montrer un détail important de la prestation. Garde une image nette et stable.",
        "Montre le résultat final de la prestation sur la même personne ou la même zone. Présente-le clairement jusqu'à la fin."
    )

    private val expectedEn = listOf(
        "Present the service or treatment you are going to perform. Clearly show the person or area involved, with their consent.",
        "Film the main action during the service. Keep your hands and your work clearly visible.",
        "Move the phone closer to show an important detail of the service. Keep the image clear and steady.",
        "Show the final result of the service on the same person or area. Present it clearly until the end."
    )

    private val forbiddenPromptTerms = listOf(
        "produit", "article", "plat", "promotion", "prix", "vente",
        "product", "item", "dish", "price", "discount", "for sale"
    )

    private val officialCanonicalMatrix = mapOf(
        TemplateCatalogue.BEAUTY_COIFFEUR_T1 to "RESTAURATION-T2",
        TemplateCatalogue.BEAUTY_COIFFEUSE_T1 to "RESTAURATION-T2",
        TemplateCatalogue.BEAUTY_ESTHETICIENNE_T1 to "RESTAURATION-T2",
        TemplateCatalogue.BEAUTY_COIFFEUR_T2 to "COMMERCE-T1",
        TemplateCatalogue.BEAUTY_COIFFEUSE_T2 to "COMMERCE-T1",
        TemplateCatalogue.BEAUTY_ESTHETICIENNE_T2 to "COMMERCE-T1",
        TemplateCatalogue.BEAUTY_COIFFEUR_T4 to "RESTAURATION-T5",
        TemplateCatalogue.BEAUTY_COIFFEUSE_T4 to "RESTAURATION-T5",
        TemplateCatalogue.BEAUTY_ESTHETICIENNE_T4 to "RESTAURATION-T5"
    )

    private fun assetsRoot(): File {
        val candidates = listOf(File("src/main/assets"), File("vitrine-video-app/src/main/assets"))
        return candidates.firstOrNull { it.isDirectory }
            ?: error("assets root not found from ${File(".").absolutePath}")
    }

    private fun loadPackage(zipName: String, folderName: String): LoadedTemplatePackage {
        val zip = File(assetsRoot(), "packages/$zipName")
        assertTrue("Missing package archive: $zip", zip.isFile)
        val musicLibraryRoot = File(assetsRoot(), "music")
        return FileInputStream(zip).use { input ->
            TemplatePackageLoader.importZipStream(input, tempFolder.newFolder(folderName), musicLibraryRoot)
        }
    }

    private fun canonicalPackages(): Map<String, LoadedTemplatePackage> = mapOf(
        "RESTAURATION-T2" to loadPackage("RESTAURATION-T2-1.0.0.zip", "beauty_prompts_r2"),
        "COMMERCE-T1" to loadPackage("COMMERCE-T1-2.0.0.zip", "beauty_prompts_c1"),
        "RESTAURATION-T5" to loadPackage("RESTAURATION-T5-1.0.0.zip", "beauty_prompts_r5")
    )

    @Test
    fun nineBeautyIdentitiesFourScenesBothLanguagesOnlyPromptIsReplaced() {
        val packages = canonicalPackages()
        assertEquals(9, TemplateCatalogue.BEAUTY_IDS.size)

        for (beautyId in TemplateCatalogue.BEAUTY_IDS.sorted()) {
            val canonicalId = officialCanonicalMatrix.getValue(beautyId)
            assertEquals(canonicalId, BeautyTemplatePackageBinding.canonicalPackageId(beautyId))
            val pkg = packages.getValue(canonicalId)
            assertTrue(BeautyTemplatePackageBinding.isExactBinding(beautyId, pkg))
            assertEquals(4, pkg.captureGuides.size)

            for (sceneIndex in 0 until 4) {
                val source: SceneCaptureGuideSpec = pkg.captureGuides[sceneIndex]
                for (french in listOf(true, false)) {
                    val expectedPrompt = if (french) expectedFr[sceneIndex] else expectedEn[sceneIndex]
                    val custom = BeautyCameraPromptCustomizer.customize(beautyId, pkg, sceneIndex, french)
                    assertNotNull(custom)
                    // Égalité sur la data class entière : toutes les propriétés hors
                    // onScreenPrompt sont conservées à l'identique.
                    assertEquals(source.copy(onScreenPrompt = expectedPrompt), custom)
                    assertEquals(expectedPrompt, custom!!.onScreenPrompt)
                    assertEquals(source.sceneNumber, custom.sceneNumber)
                    assertEquals(source.sceneId, custom.sceneId)
                    assertEquals(source.durationSec, custom.durationSec)
                    assertEquals(expectedPrompt, BeautyCameraPromptCustomizer.promptFor(beautyId, sceneIndex, french))
                    val lower = custom.onScreenPrompt.lowercase()
                    forbiddenPromptTerms.forEach { term ->
                        assertFalse("Generic term '$term' in Beauty prompt: ${custom.onScreenPrompt}", lower.contains(term))
                    }
                }
            }
        }
    }

    @Test
    fun nonBeautySessionsAndPackagesAreUntouched() {
        val packages = canonicalPackages()
        for (entry in packages) {
            val pkg = entry.value
            assertNull(BeautyCameraPromptCustomizer.customize(pkg.templateId, pkg, 0, true))
            assertNull(BeautyCameraPromptCustomizer.customize("COMMERCE-T3", pkg, 0, false))
            for (sceneIndex in pkg.captureGuides.indices) {
                assertTrue(pkg.captureGuides[sceneIndex].onScreenPrompt.isNotBlank())
            }
        }
    }

    @Test
    fun exactBindingRemainsMandatoryForBeauty() {
        val packages = canonicalPackages()
        val beautyId = TemplateCatalogue.BEAUTY_COIFFEUR_T1 // RESTAURATION-T2 1.0.0
        val wrongPackage = packages.getValue("COMMERCE-T1")
        assertFalse(BeautyTemplatePackageBinding.isAllowedBinding(beautyId, wrongPackage.templateId))
        try {
            BeautyCameraPromptCustomizer.customize(beautyId, wrongPackage, 0, true)
            org.junit.Assert.fail("Wrong canonical package must be rejected")
        } catch (_: IllegalArgumentException) {
            // Attendu : aucun fallback permissif.
        }
        try {
            BeautyCameraPromptCustomizer.promptFor("COMMERCE-T1", 0, true)
            org.junit.Assert.fail("Non-Beauty identity must be rejected")
        } catch (_: IllegalArgumentException) {
            // Attendu.
        }
    }
}
