package com.vitrinevideo.app

import com.vitrinevideo.app.flow.MockupResponseMapper
import com.vitrinevideo.app.flow.TemplateCatalogue
import com.vitrinevideo.engine.form.TemplateJobAssembler
import com.vitrinevideo.engine.pkg.TemplatePackageLoader
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** R1 is a complete Restauration T1 package on the existing guided-capture/render path. */
class RestaurationT1AppFlowTest {
    private fun assets() = listOf(File("src/main/assets"), File("vitrine-video-app/src/main/assets"))
        .firstOrNull { it.isDirectory } ?: error("assets root not found")
    private fun load() = TemplatePackageLoader.importZip(
        File(assets(),"packages/RESTAURATION-T1-1.0.0.zip"), kotlin.io.path.createTempDirectory("r1_pkg").toFile(), File(assets(),"music")
    )

    @Test
    fun r1HasIndependentRuntimeIdentityAndExistingCommerceT1IsPreserved() {
        // Identité indépendante RESTAURATION-T1.
        assertEquals("RESTAURATION-T1",TemplateCatalogue.RESTAURATION_T1)
        assertTrue(TemplateCatalogue.isSupported("RESTAURATION-T1"))
        assertEquals("Plat du jour",TemplateCatalogue.displayName("RESTAURATION-T1"))
        // Conservation du package COMMERCE-T1.
        assertTrue(TemplateCatalogue.isSupported("COMMERCE-T1"))
        assertEquals("Présentation de mon commerce",TemplateCatalogue.displayName("COMMERCE-T1"))
        assertFalse(TemplateCatalogue.isSupported("RESTAURATION-T4"))
        assertEquals("packages/RESTAURATION-T1-1.0.0.zip",
            com.vitrinevideo.app.flow.TemplatePackageRepository.packageAssetPath(TemplateCatalogue.RESTAURATION_T1))
        assertEquals("packages/COMMERCE-T1-2.0.0.zip",
            com.vitrinevideo.app.flow.TemplatePackageRepository.packageAssetPath("COMMERCE-T1"))

        // Les huit identités historiques Commerce/Restauration.
        val historic = listOf(
            "COMMERCE-T1" to "packages/COMMERCE-T1-2.0.0.zip",
            "COMMERCE-T2" to "packages/COMMERCE-T2-1.0.0.zip",
            "COMMERCE-T3" to "packages/COMMERCE-T3-1.0.0.zip",
            "COMMERCE-T4" to "packages/COMMERCE-T4-1.0.0.zip",
            "RESTAURATION-T1" to "packages/RESTAURATION-T1-1.0.0.zip",
            "RESTAURATION-T2" to "packages/RESTAURATION-T2-1.0.0.zip",
            "RESTAURATION-T3" to "packages/RESTAURATION-T3-1.0.0.zip",
            "RESTAURATION-T5" to "packages/RESTAURATION-T5-1.0.0.zip"
        )
        historic.forEach { (id, path) ->
            assertTrue("L'identité historique $id est toujours supportée",
                TemplateCatalogue.isSupported(id))
            assertEquals("L'asset de $id n'a pas été renommé ou écrasé",
                path, com.vitrinevideo.app.flow.TemplatePackageRepository.packageAssetPath(id))
            assertTrue("Le ZIP de $id existe réellement", File(assets(), path).isFile)
        }

        // Les neuf identités Beauty et leurs trois associations sources.
        val beautySources = mapOf(
            "BEAUTE-COIFFEUR-T1" to "packages/RESTAURATION-T2-1.0.0.zip",
            "BEAUTE-COIFFEUSE-T1" to "packages/RESTAURATION-T2-1.0.0.zip",
            "BEAUTE-ESTHETICIENNE-T1" to "packages/RESTAURATION-T2-1.0.0.zip",
            "BEAUTE-COIFFEUR-T2" to "packages/COMMERCE-T1-2.0.0.zip",
            "BEAUTE-COIFFEUSE-T2" to "packages/COMMERCE-T1-2.0.0.zip",
            "BEAUTE-ESTHETICIENNE-T2" to "packages/COMMERCE-T1-2.0.0.zip",
            "BEAUTE-COIFFEUR-T4" to "packages/RESTAURATION-T5-1.0.0.zip",
            "BEAUTE-COIFFEUSE-T4" to "packages/RESTAURATION-T5-1.0.0.zip",
            "BEAUTE-ESTHETICIENNE-T4" to "packages/RESTAURATION-T5-1.0.0.zip"
        )
        beautySources.forEach { (beautyId, path) ->
            assertTrue("L'identité Beauty $beautyId est supportée",
                TemplateCatalogue.isSupported(beautyId))
            assertEquals("L'association source de $beautyId respecte la matrice officielle",
                path, com.vitrinevideo.app.flow.TemplatePackageRepository.packageAssetPath(beautyId))
            assertTrue("Le ZIP de $beautyId existe réellement", File(assets(), path).isFile)
        }

        // Vérification explicite : 17 identités soutenues, toutes résolvant un asset.
        assertEquals("Le catalogue comporte 17 identités prises en charge",
            17, TemplateCatalogue.SUPPORTED_IDS.size)
        assertEquals("Toutes les identités résolvent un asset réel",
            true, TemplateCatalogue.SUPPORTED_IDS.all { id ->
                val path = com.vitrinevideo.app.flow.TemplatePackageRepository.packageAssetPath(id)
                path != null && File(assets(), path).isFile
            })
    }

    @Test
    fun maquetteR1MapsExactMerchantKeysToThePackageAndUniversalJobAssembler() {
        val answers=linkedMapOf("nom" to "Chez Afi","produit" to "Plat du jour","prix" to "2500",
            "whatsapp" to "+229 01 97 00 00 00","quartier" to "Kandi","accroche" to "")
        val mapped=MockupResponseMapper.parseFromWebJson(JSONObject(answers).toString(),TemplateCatalogue.RESTAURATION_T1)
        assertEquals(answers,mapped)
        val pkg=load()
        assertEquals(answers,TemplateJobAssembler.validateResponses(pkg,mapped))
        assertEquals(setOf("nom","produit","prix","whatsapp","quartier"),pkg.formSpec.requiredKeys())
        val bridge=File(assets(),"mockup/android-bridge.js").readText()
        assertTrue(bridge.contains("fmt === \"r1\" ? \"RESTAURATION-T1\""))
        assertTrue(bridge.contains("activeTemplateFormat === \"r1\""))
        assertTrue(bridge.contains("\"t1\", \"t2\", \"t3\", \"t4\", \"r1\", \"r2\", \"r3\", \"r4\", \"b1\", \"b2\", \"b4\"].includes(fmt)"))
    }
}
