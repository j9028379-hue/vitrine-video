package com.vitrinevideo.app.foundation.support

import com.vitrinevideo.app.foundation.cloud.CloudContract
import com.vitrinevideo.app.foundation.connectivity.ConnectivityProbe
import com.vitrinevideo.app.foundation.storage.AtomicPrivateFile
import org.json.JSONObject
import java.io.File
import java.net.URI

enum class SupportKind(val wire: String, private val shape: Regex) {
    WHATSAPP("whatsapp", Regex("https://wa\\.me/[1-9][0-9]{7,14}(\\?text=[A-Za-z0-9%._~!*'()-]+)?")),
    LINK("link", Regex("https://[^\\s@\\\\]+")),
    PHONE("phone", Regex("tel:\\+[1-9][0-9]{7,14}")),
    EMAIL("email", Regex("mailto:[A-Za-z0-9._+-]+@[A-Za-z0-9.-]+"));

    fun accepts(url: String): Boolean = url.length <= MAX_URL && shape.matches(url) && (this != LINK || runCatching {
        val uri = URI(url)
        uri.port == -1 && uri.host?.contains('.') == true
    }.getOrDefault(false))

    private companion object { const val MAX_URL = 3000 }
}

/** [promise] replaces the sentence of the app, by language ("fr", "en"). Empty: the app keeps its own. */
data class SupportLink(val revision: Long, val kind: SupportKind, val url: String, val promise: Map<String, String> = emptyMap())

/** Reads GET /v2/support. No connection exists yet: null means no answer. Must give up after a few seconds. */
fun interface SupportSource {
    fun fetch(): String?
}

sealed class SupportResult {
    /** To be opened by Android, outside the WebView. */
    data class Open(val link: SupportLink) : SupportResult()
    /** Small support message, never the connection screen of Save and Share. */
    object Offline : SupportResult()
    object Unavailable : SupportResult()
}

/**
 * Support link decided by Cloudflare, with the last valid one kept on the phone. Called by MainActivity.
 * The server is not online yet: its source answers nothing, so the merchant reads "temporarily unavailable".
 * No number or link is written in the app. Call it outside the main thread.
 */
class SupportDesk(filesDir: File, private val connectivity: ConnectivityProbe, private val source: SupportSource) {
    private val file = AtomicPrivateFile(File(filesDir, "support/support-link.json"))

    /** At launch and each time the Internet comes back. A failure keeps the last valid link. */
    @Synchronized
    fun refresh() {
        if (!connectivity.isOnline()) return
        val raw = runCatching { source.fetch() }.getOrNull() ?: return
        // Only a readable answer is saved: a link, or "closed on purpose".
        if (parse(raw) != null) runCatching { file.write(raw) }
    }

    /** "Contact us" tapped: newest link if Cloudflare answers, otherwise the last valid one. */
    fun contact(): SupportResult {
        if (!connectivity.isOnline()) return SupportResult.Offline
        refresh()
        return saved()?.let { SupportResult.Open(it) } ?: SupportResult.Unavailable
    }

    /** Checked again when read: a damaged file is the same as no link. */
    fun saved(): SupportLink? = runCatching { file.read() }.getOrNull()?.let(::parse)?.link

    private class Answer(val link: SupportLink?)

    private fun parse(raw: String): Answer? = runCatching {
        val json = JSONObject(raw)
        require(json.getString("contract") == CloudContract.VERSION && json.has("support"))
        if (json.isNull("support")) return@runCatching Answer(null)
        val row = json.getJSONObject("support")
        val name = row.getString("kind")
        val kind = SupportKind.values().first { it.wire == name }
        val url = row.getString("url")
        require(kind.accepts(url))
        val promise = row.optJSONObject("promise")?.let { texts -> listOf("fr", "en").associateWith { texts.getString(it) } }.orEmpty()
        require(promise.values.all { it.isNotBlank() && it.length <= 160 })
        Answer(SupportLink(row.getLong("revision"), kind, url, promise))
    }.getOrNull()
}
