package com.vitrinevideo.app

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * C1 — les cartes Beauté promettent « Présente ton salon » (b2) et
 * « Visite guidée du salon » (b4) : le champ métier q-produit affiche donc
 * la question d'unicité / de découverte requise, sans changer de clé, sans
 * toucher b1 ni les autres champs. Le texte lu ici est celui que suite.js
 * rend dans l'écran questions (label fr/en, placeholder pfr/pen).
 */
class BeautyQuestionsV10ContractTest {

    private fun assetsRoot(): File {
        val candidates = listOf(
            File("src/main/assets"),
            File("vitrine-video-app/src/main/assets")
        )
        return candidates.firstOrNull { it.isDirectory }
            ?: error("Impossible de localiser src/main/assets depuis ${File(".").absolutePath}")
    }

    private fun questions(): JSONObject {
        val f = File(assetsRoot(), "mockup/v17/suite/questions-v10.js")
        assertTrue("Asset absent: questions-v10.js", f.isFile)
        val text = f.readText()
        val jsonText = text.substring(text.indexOf('{'), text.lastIndexOf('}') + 1)
        return JSONObject(jsonText)
    }

    private fun field(format: String, id: String): JSONObject {
        val fields = questions().getJSONArray(format)
        for (i in 0 until fields.length()) {
            val item = fields.getJSONObject(i)
            if (item.optString("id") == id) return item
        }
        error("Champ $id introuvable dans le format $format")
    }

    private fun fieldIds(format: String): List<String> {
        val fields = questions().getJSONArray(format)
        return (0 until fields.length()).map { fields.getJSONObject(it).optString("id") }
    }

    @Test
    fun b2AsksWhatMakesTheSalonUnique() {
        val produit = field("b2", "q-produit")
        assertEquals("Qu’est-ce qui rend ton salon unique ?", produit.optString("fr"))
        assertEquals("What makes your salon unique?", produit.optString("en"))
        assertEquals("Salon propre, accueil chaleureux et travail soigné", produit.optString("pfr"))
        assertEquals("Clean salon, warm welcome and careful work", produit.optString("pen"))
        assertTrue(produit.optBoolean("required"))
    }

    @Test
    fun b4AsksWhatToShowDuringTheTour() {
        val produit = field("b4", "q-produit")
        assertEquals("Que veux-tu faire découvrir pendant la visite ?", produit.optString("fr"))
        assertEquals("What do you want to show off during the tour?", produit.optString("en"))
        assertEquals("Salon propre, espace climatisé et coins coiffure", produit.optString("pfr"))
        assertEquals("Clean salon, air-conditioned space and styling stations", produit.optString("pen"))
        assertTrue(produit.optBoolean("required"))
    }

    @Test
    fun b1KeepsItsServiceQuestionUnchanged() {
        val produit = field("b1", "q-produit")
        assertEquals("Quelle prestation veux-tu présenter dans ta vidéo ?", produit.optString("fr"))
        assertEquals("Which service do you want to feature in your video?", produit.optString("en"))
        assertEquals("Ex. Coupe homme", produit.optString("pfr"))
    }

    @Test
    fun beautyFieldOrderAndBusinessKeysArePreserved() {
        val expected = listOf("q-nom", "q-produit", "q-quartier", "q-whatsapp", "q-prix")
        assertEquals(expected, fieldIds("b2"))
        assertEquals(expected, fieldIds("b4"))
    }

    @Test
    fun otherBeautyQuestionsAreUntouched() {
        // Seul q-produit change en b2/b4 ; le nom du salon garde sa question.
        assertEquals("Comment s’appelle ton activité ?", field("b2", "q-nom").optString("fr"))
        assertEquals("Comment s’appelle ton activité ?", field("b4", "q-nom").optString("fr"))
        assertEquals("À partir de combien coûtent vos services ?", field("b2", "q-prix").optString("fr"))
        assertEquals("À partir de combien coûtent vos services ?", field("b4", "q-prix").optString("fr"))
    }
}
