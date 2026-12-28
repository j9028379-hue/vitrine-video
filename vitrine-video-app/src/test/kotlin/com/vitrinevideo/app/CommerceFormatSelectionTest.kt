package com.vitrinevideo.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** T3 must follow the exact same click-driven orange state as T1, T2 and T4. */
class CommerceFormatSelectionTest {

    private fun assetsRoot(): File {
        val candidates = listOf(File("src/main/assets"), File("vitrine-video-app/src/main/assets"))
        return candidates.firstOrNull { it.isDirectory }
            ?: error("assets root not found from ${File(".").absolutePath}")
    }

    @Test
    fun allFourCommerceCardsShareOneNeutralRestStateAndClickSelection() {
        val root = File(assetsRoot(), "mockup/v17")
        val html = File(root, "formats/index.html").readText()
        val js = File(root, "formats/formats.js").readText()
        val css = File(root, "formats/formats.css").readText()
        assertTrue(html.contains("id=\"cards\""))
        assertTrue(js.contains("prefix:'t'"))
        assertTrue(js.contains("for(let i=0;i<4;i++)"))
        assertTrue(js.contains("const format=data.prefix+(i+1)"))
        assertTrue(js.contains("btn.dataset.format=format"))
        assertTrue(js.contains("emit('select',format)"))
        assertTrue(js.contains("Commerce général"))
        assertTrue(js.contains("Présente tes produits"))
        assertTrue(css.contains(".vv-card"))
        assertFalse(js.contains("format-card--featured"))
        assertFalse(js.contains("is-selected"))
    }
}
