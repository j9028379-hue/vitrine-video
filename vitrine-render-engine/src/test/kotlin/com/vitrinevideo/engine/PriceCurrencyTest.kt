package com.vitrinevideo.engine

import com.vitrinevideo.engine.graphics.PriceCurrency
import com.vitrinevideo.engine.graphics.TextFieldResolver
import com.vitrinevideo.engine.rotation.AnswerSlotMaps
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** The currency chosen in the form is shown once, after the amount, in all 12 montages of every template. */
class PriceCurrencyTest {
    private fun plain(text: String) = text.replace('\u00A0', ' ').replace('\n', ' ')

    @Test
    fun chosenCurrencyIsShownOnceEverywhere() {
        val work = File.createTempFile("currency", "").apply { delete(); mkdirs() }
        try {
            val packages = loadShippedPackages(work)
            val maps = AnswerSlotMaps.parse(
                File(TestAssetLocator.projectFile("vitrine-render-engine/src/main/assets/rotation"), "answer-slot-maps-1.0.0.json").readText()
            )
            var shown = 0
            for (target in packages) for (montage in packages) {
                val own = target.renderPlan.textOverlay!!
                val overlay = if (target === montage) own
                else (maps.find(target.templateId, montage.templateId) ?: continue).apply(montage.renderPlan.textOverlay!!, own)
                val keys = target.formSpec.questions.map { it.key }.filter { it in setOf("prix", "habituel", "promo") }
                for (code in PriceCurrency.CODES) for (key in keys) {
                    val answers = target.formSpec.questions.associate { it.key to "x" } + (key to "2 500 $code")
                    val texts = overlay.windows.map { plain(TextFieldResolver.resolveFieldText(it, overlay, answers)) }.filter { "2 500" in it }
                    val label = "${target.templateId} / ${montage.templateId} $key $code $texts"
                    assertTrue(label, texts.isNotEmpty())
                    texts.forEach {
                        assertTrue(label, it.contains("2 500 $code"))
                        assertEquals(label, 1, PriceCurrency.CODES.sumOf { c -> it.split(c).size - 1 })
                        assertTrue(label, "FCFA" !in it)
                    }
                    shown += texts.size
                }
            }
            assertTrue(shown > 1000)
        } finally { work.deleteRecursively() }
    }

    @Test
    fun templateCurrencyStaysTheFallback() {
        val work = File.createTempFile("currency", "").apply { delete(); mkdirs() }
        try {
            val overlay = loadShippedPackages(work).single { it.templateId == "RESTAURATION-T1" }.renderPlan.textOverlay!!
            val window = overlay.windows.first { it.fieldKey == "prix" }
            fun price(raw: String) = plain(TextFieldResolver.resolveFieldText(window, overlay, mapOf("prix" to raw)))
            assertEquals("2 500 FCFA", price("2500"))
            assertEquals("2 500 NGN", price("2500 NGN"))
            assertEquals("15 000 ZMW", price("15000ZMW"))
            assertEquals("2 500 FCFA", price("2500 FCFA"))
            assertEquals("2 500 F", price("2500 F"))
            assertEquals("5 000 NGN les 2", price("5 000 NGN les 2"))
            assertEquals("NGN", PriceCurrency.atEnd("2 500 NGN"))
        } finally { work.deleteRecursively() }
    }
}
