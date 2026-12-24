package com.vitrinevideo.app.foundation

import com.vitrinevideo.app.foundation.cloud.CloudContract
import com.vitrinevideo.app.foundation.support.SupportDesk
import com.vitrinevideo.app.foundation.support.SupportKind
import com.vitrinevideo.app.foundation.support.SupportResult
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.io.IOException
import java.nio.file.Files

class SupportDeskTest {
    private val folder = Files.createTempDirectory("foundation-support").toFile().apply { deleteOnExit() }
    private var online = true
    private var calls = 0
    private var server: () -> String? = { null }
    private fun desk() = SupportDesk(folder, { online }, { calls++; server() })
    private fun answer(number: String) = """{"contract":"1.2","support":{"revision":1,"kind":"whatsapp","url":"https://wa.me/$number"}}"""
    private fun url(result: SupportResult) = (result as SupportResult.Open).link.url

    private fun repoFile(path: String): File =
        generateSequence(File("").absoluteFile) { it.parentFile }.map { File(it, path) }.first { it.exists() }

    @Test
    fun theLinkFollowsCloudflareAndSurvivesAServerFailureAndARestart() {
        server = { answer("22900000001") }
        assertEquals("https://wa.me/22900000001", url(desk().contact()))
        server = { answer("22900000002") }
        assertEquals("https://wa.me/22900000002", url(desk().contact()))
        listOf<() -> String?>({ null }, { throw IOException("down") }, { "<html>" }, { """{"contract":"1.2","error":"server_error"}""" }).forEach {
            server = it
            assertEquals("https://wa.me/22900000002", url(desk().contact()))
        }
    }

    @Test
    fun offlineAsksNothingKeepsTheLinkAndUpdatesWhenTheInternetIsBack() {
        server = { answer("22900000001") }
        val desk = desk()
        desk.refresh()
        online = false
        server = { answer("22900000002") }
        assertEquals(SupportResult.Offline, desk.contact())
        assertEquals(1, calls)
        assertEquals("https://wa.me/22900000001", desk.saved()?.url)
        online = true
        desk.refresh()
        assertEquals("https://wa.me/22900000002", desk.saved()?.url)
    }

    @Test
    fun noLinkEverReceivedOrSupportClosedIsSaidClearly() {
        assertEquals(SupportResult.Unavailable, desk().contact())
        server = { answer("22900000001") }
        desk().refresh()
        server = { """{"contract":"1.2","support":null}""" }
        assertEquals(SupportResult.Unavailable, desk().contact())
        assertNull(desk().saved())
    }

    @Test
    fun thePhraseFollowsCloudflareAndStaysOptional() {
        server = { answer("22900000001") }
        desk().refresh()
        assertEquals(emptyMap<String, String>(), desk().saved()?.promise)
        server = { """{"contract":"1.2","support":{"revision":2,"kind":"whatsapp","url":"https://wa.me/22900000001","promise":{"fr":"Bonjour","en":"Hello"}}}""" }
        desk().refresh()
        assertEquals("Bonjour", desk().saved()?.promise?.get("fr"))
    }

    @Test
    fun onlyExpectedLinksAreAccepted() {
        assertTrue(SupportKind.WHATSAPP.accepts("https://wa.me/22900000001?text=Bonjour%2C%20j'ai"))
        assertTrue(SupportKind.LINK.accepts("https://m.me/vitrine.example"))
        assertTrue(SupportKind.PHONE.accepts("tel:+22900000001"))
        assertTrue(SupportKind.EMAIL.accepts("mailto:aide@example.com"))
        listOf("http://wa.me/22900000001", "https://wa.me.evil.com/22900000001", "https://wa.me/", "intent://x").forEach { assertFalse(it, SupportKind.WHATSAPP.accepts(it)) }
        listOf("javascript:alert(1)", "file:///data", "https://a@b.com", "https://b.com:8443/", "https://localhost/", "https://b.com\\@c.com").forEach { assertFalse(it, SupportKind.LINK.accepts(it)) }
        server = { """{"contract":"1.2","support":{"revision":1,"kind":"app","url":"https://example.com"}}""" }
        assertEquals(SupportResult.Unavailable, desk().contact())
    }

    @Test
    fun aDamagedFileIsIgnoredAndTheDocumentIsReadable() {
        File(folder, "support").mkdirs()
        File(folder, "support/support-link.json").writeText("{broken")
        assertNull(desk().saved())
        val document = JSONObject(repoFile("docs/engineering/server-contract-1.2.0.json").readText()).getJSONObject("support")
        assertEquals(CloudContract.SUPPORT_PATH, document.getString("path"))
        server = { document.getJSONObject("response").toString() }
        assertEquals("https://wa.me/22900000000", url(desk().contact()))
    }
}
