package com.vitrinevideo.app.bridge

import android.content.Context
import android.content.res.AssetManager
import android.net.Uri
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import java.io.ByteArrayInputStream
import java.io.FileNotFoundException
import java.io.FilterInputStream
import java.io.InputStream
import java.util.Locale

internal interface AssetDataSource {
    fun openStream(assetPath: String): InputStream
    fun getUncompressedLength(assetPath: String): Long?
}

internal class AndroidAssetDataSource(
    private val assets: AssetManager
) : AssetDataSource {
    override fun openStream(assetPath: String): InputStream = assets.open(assetPath)

    override fun getUncompressedLength(assetPath: String): Long? {
        return try {
            assets.openFd(assetPath).use { afd ->
                afd.length.takeIf { it >= 0L }
            }
        } catch (_: FileNotFoundException) {
            // Compressed inside APK: fallback to reading exact size when needed
            null
        } catch (_: Throwable) {
            null
        }
    }
}

internal data class ParsedByteRange(
    val start: Long,
    val end: Long,
    val valid: Boolean
)

internal data class AssetHttpPayload(
    val statusCode: Int,
    val reasonPhrase: String,
    val mimeType: String,
    val encoding: String?,
    val headers: Map<String, String>,
    val body: InputStream
)

internal class AssetResponseBuilder(
    private val dataSource: AssetDataSource
) {
    fun build(
        assetPath: String,
        method: String = "GET",
        rangeHeader: String? = null
    ): AssetHttpPayload {
        val mime = guessMimeType(assetPath)
        val encoding = textEncodingForMime(mime)
        val isHead = method.equals("HEAD", ignoreCase = true)
        val isAudio = assetPath.endsWith(".mp3", ignoreCase = true)

        // Voix integrees : reponse audio servie depuis une tranche memoire
        // exacte du fichier (voir buildAudioPayload) - aucun flux AssetManager
        // vivant n'est expose au pipeline media Chromium/WebView.
        if (isAudio) {
            return buildAudioPayload(assetPath, mime, encoding, isHead, rangeHeader)
        }

        val knownLength = dataSource.getUncompressedLength(assetPath)
        val headers = LinkedHashMap<String, String>()
        if (knownLength != null && knownLength >= 0L) {
            headers["Content-Length"] = knownLength.toString()
        }
        // Correctif cache P0 « Voir grand » : aucun Cache-Control n'etait
        // emis pour ces ressources — le cache heuristique WebView pouvait
        // resservir l'ancien HTML/CSS/JS apres une mise a jour d'APK.
        // no-store garantit que les fichiers de la version installee sont
        // toujours ceux qui s'executent (branche audio inchangee :
        // no-transform via buildAudioPayload ci-dessus).
        headers["Cache-Control"] = "no-store"

        val stream = if (isHead) {
            ByteArrayInputStream(ByteArray(0))
        } else {
            dataSource.openStream(assetPath)
        }

        return AssetHttpPayload(
            statusCode = 200,
            reasonPhrase = "OK",
            mimeType = mime,
            encoding = encoding,
            headers = headers,
            body = stream
        )
    }

    /**
     * Reponses audio (voix integrees, quelques centaines de Ko) servies depuis
     * des tranches memoire exactes du fichier complet.
     *
     * Audit P0 correctif : les fichiers sont intacts, les longueurs exactes et
     * la logique de plage RFC 206 correcte, mais alimenter le pipeline media
     * Chromium/WebView avec un flux AssetManager vivant (semantique read/skip/
     * available du flux, annulations en cours de lecture) produit des echecs
     * de demarrage (accueil) et des lectures interrompues avant la fin
     * (presentation Commerce) selon les versions de WebView. Un
     * ByteArrayInputStream sur la tranche demandee a une semantique exacte et
     * stable (read/skip/available sans surprise), identique a celle d'un
     * serveur de fichiers local. En-tetes inchanges (200/206/416, HEAD).
     */
    private fun buildAudioPayload(
        assetPath: String,
        mime: String,
        encoding: String?,
        isHead: Boolean,
        rangeHeader: String?
    ): AssetHttpPayload {
        val bytes = dataSource.openStream(assetPath).use { it.readBytes() }
        val total = bytes.size.toLong()

        if (!rangeHeader.isNullOrBlank()) {
            val parsed = parseByteRange(rangeHeader, total)
            if (!parsed.valid) {
                return AssetHttpPayload(
                    statusCode = 416,
                    reasonPhrase = "Range Not Satisfiable",
                    mimeType = "text/plain",
                    encoding = "UTF-8",
                    headers = mapOf(
                        "Accept-Ranges" to "bytes",
                        "Content-Range" to "bytes */$total"
                    ),
                    body = ByteArrayInputStream(ByteArray(0))
                )
            }
            val length = (parsed.end - parsed.start + 1L).coerceAtLeast(0L)
            val headers = linkedMapOf(
                "Accept-Ranges" to "bytes",
                "Content-Range" to "bytes ${parsed.start}-${parsed.end}/$total",
                "Content-Length" to length.toString()
            )
            val slice = ByteArrayInputStream(bytes, parsed.start.toInt(), length.toInt())
            val body: InputStream = if (isHead || length == 0L) {
                ByteArrayInputStream(ByteArray(0))
            } else if (parsed.start > 0L && shouldApplyRangePrefix(rangeHeader)) {
                // Absorbe le skip(rangeStart) reapplique par WebView (voir RangePrefixInputStream).
                RangePrefixInputStream(parsed.start, slice)
            } else {
                slice
            }
            return AssetHttpPayload(206, "Partial Content", mime, encoding, headers, body)
        }

        val headers = linkedMapOf(
            "Accept-Ranges" to "bytes",
            "Cache-Control" to "no-transform",
            "Content-Length" to total.toString()
        )
        val body = if (isHead) ByteArrayInputStream(ByteArray(0)) else ByteArrayInputStream(bytes)
        return AssetHttpPayload(200, "OK", mime, encoding, headers, body)
    }

    companion object {
        fun parseByteRange(rangeHeader: String, totalLength: Long): ParsedByteRange {
            if (totalLength <= 0L) return ParsedByteRange(0L, -1L, false)
            val trimmed = rangeHeader.trim()
            if (!trimmed.startsWith("bytes=", ignoreCase = true)) {
                return ParsedByteRange(0L, -1L, false)
            }
            val firstSpec = trimmed.substring(6).split(',').firstOrNull()?.trim().orEmpty()
            val match = Regex("^(\\d*)-(\\d*)$").find(firstSpec)
                ?: return ParsedByteRange(0L, -1L, false)
            val startRaw = match.groupValues[1]
            val endRaw = match.groupValues[2]

            if (startRaw.isEmpty() && endRaw.isEmpty()) {
                return ParsedByteRange(0L, -1L, false)
            }

            if (startRaw.isEmpty()) {
                // Suffix range: bytes=-N (last N bytes)
                val suffix = endRaw.toLongOrNull() ?: return ParsedByteRange(0L, -1L, false)
                if (suffix <= 0L) return ParsedByteRange(0L, -1L, false)
                val start = (totalLength - suffix).coerceAtLeast(0L)
                return ParsedByteRange(start, totalLength - 1L, true)
            }

            val start = startRaw.toLongOrNull() ?: return ParsedByteRange(0L, -1L, false)
            if (start < 0L || start >= totalLength) {
                return ParsedByteRange(0L, -1L, false)
            }

            val end = if (endRaw.isEmpty()) {
                totalLength - 1L
            } else {
                val reqEnd = endRaw.toLongOrNull() ?: return ParsedByteRange(0L, -1L, false)
                if (reqEnd < start) return ParsedByteRange(0L, -1L, false)
                reqEnd.coerceAtMost(totalLength - 1L)
            }

            return ParsedByteRange(start, end, true)
        }

        internal fun skipFully(stream: InputStream, bytesToSkip: Long) {
            var remaining = bytesToSkip
            val discard = ByteArray(8192)
            while (remaining > 0L) {
                val skipped = stream.skip(remaining)
                if (skipped > 0L) {
                    remaining -= skipped
                    continue
                }
                val toRead = remaining.coerceAtMost(discard.size.toLong()).toInt()
                val read = stream.read(discard, 0, toRead)
                if (read < 0) break
                remaining -= read
            }
        }

        fun guessMimeType(path: String): String {
            val lower = path.lowercase(Locale.US)
            return when {
                lower.endsWith(".html") -> "text/html"
                lower.endsWith(".css") -> "text/css"
                lower.endsWith(".js") -> "application/javascript"
                lower.endsWith(".webp") -> "image/webp"
                lower.endsWith(".png") -> "image/png"
                lower.endsWith(".jpg") || lower.endsWith(".jpeg") -> "image/jpeg"
                lower.endsWith(".svg") -> "image/svg+xml"
                lower.endsWith(".mp3") -> "audio/mpeg"
                lower.endsWith(".json") -> "application/json"
                else -> "application/octet-stream"
            }
        }

        fun textEncodingForMime(mime: String): String? {
            return when (mime) {
                "text/html",
                "text/css",
                "text/plain",
                "application/javascript",
                "application/json",
                "image/svg+xml" -> "UTF-8"
                else -> null
            }
        }
    }
}

/**
 * Serveur média local pour la prévisualisation Sandbox : les prises CameraX
 * de la SESSION ACTIVE sont diffusées en flux HTTPS avec support RFC 206
 * (Range), de sorte que la vidéo réelle se lit dans vue.html (HTMLVideoElement)
 * sans passer par FileProvider ni content://. Aucune traversée de chemin
 * possible, aucune session étrangère lisible ; l'intégrité SHA-256 est
 * revérifiée par le résolveur avant chaque ouverture.
 */
internal data class ResolvedMediaTake(
    val absolutePath: String,
    val lengthBytes: Long
)

internal class MediaTakeResponseBuilder(
    private val resolver: (sceneIndex: Int, videoId: String) -> ResolvedMediaTake?
) {
    companion object {
        const val PATH_PREFIX = "vitrine-media/"
        private val PATH_REGEX = Regex("""^vitrine-media/([1-4])/([0-9a-fA-F]{64})\.mp4$""")
    }

    fun matches(rawPath: String): Boolean = PATH_REGEX.matches(rawPath)

    fun build(rawPath: String, method: String, rangeHeader: String?): AssetHttpPayload {
        val match = PATH_REGEX.matchEntire(rawPath.trimStart('/'))
        val scene = match?.groupValues?.get(1)?.toIntOrNull()
        val videoId = match?.groupValues?.get(2)?.lowercase()
        val resolved = if (scene != null && videoId != null) {
            runCatching { resolver(scene, videoId) }.getOrNull()
        } else null
        android.util.Log.i("VitrineTransfer", "MEDIA_REQUEST_RECEIVED path=$rawPath scene=$scene videoId=$videoId resolved=${resolved?.lengthBytes}")
        if (resolved == null) {
            android.util.Log.w("VitrineTransfer", "MEDIA_RESPONSE_SENT status=404 path=$rawPath")
            return AssetHttpPayload(
                statusCode = 404,
                reasonPhrase = "Not Found",
                mimeType = "text/plain",
                encoding = "UTF-8",
                headers = mapOf("Cache-Control" to "no-store"),
                body = ByteArrayInputStream("Media not available".toByteArray())
            )
        }
        val total = resolved.lengthBytes
        val isHead = method.equals("HEAD", ignoreCase = true)
        val baseHeaders = linkedMapOf(
            "Accept-Ranges" to "bytes",
            "Cache-Control" to "no-store",
            "Content-Length" to total.toString()
        )
        if (!rangeHeader.isNullOrBlank()) {
            val parsed = AssetResponseBuilder.parseByteRange(rangeHeader, total)
            if (!parsed.valid) {
                android.util.Log.w("VitrineTransfer", "MEDIA_RESPONSE_SENT status=416 path=$rawPath total=$total")
                return AssetHttpPayload(
                    statusCode = 416,
                    reasonPhrase = "Range Not Satisfiable",
                    mimeType = "text/plain",
                    encoding = "UTF-8",
                    headers = mapOf(
                        "Accept-Ranges" to "bytes",
                        "Cache-Control" to "no-store",
                        "Content-Range" to "bytes */$total"
                    ),
                    body = ByteArrayInputStream(ByteArray(0))
                )
            }
            val length = (parsed.end - parsed.start + 1L).coerceAtLeast(0L)
            val headers = linkedMapOf(
                "Accept-Ranges" to "bytes",
                "Cache-Control" to "no-store",
                "Content-Range" to "bytes ${parsed.start}-${parsed.end}/$total",
                "Content-Length" to length.toString()
            )
            val stream: InputStream = if (isHead || length == 0L) {
                ByteArrayInputStream(ByteArray(0))
            } else {
                val raw = java.io.FileInputStream(resolved.absolutePath)
                try {
                    AssetResponseBuilder.skipFully(raw, parsed.start)
                    val slice = BoundedInputStream(raw, length)
                    if (parsed.start > 0L && shouldApplyRangePrefix(rangeHeader)) {
                        RangePrefixInputStream(parsed.start, slice)
                    } else {
                        slice
                    }
                } catch (t: Throwable) {
                    raw.close()
                    throw t
                }
            }
            android.util.Log.i("VitrineTransfer", "MEDIA_RESPONSE_SENT status=206 scene=$scene videoId=$videoId total=$total range=$rangeHeader")
            return AssetHttpPayload(206, "Partial Content", "video/mp4", null, headers, stream)
        }
        val stream: InputStream = if (isHead) ByteArrayInputStream(ByteArray(0)) else java.io.FileInputStream(resolved.absolutePath)
        android.util.Log.i("VitrineTransfer", "MEDIA_RESPONSE_SENT status=200 scene=$scene videoId=$videoId total=$total")
        return AssetHttpPayload(200, "OK", "video/mp4", null, baseHeaders, stream)
    }
}


internal class FinalVideoResponseBuilder(
    private val resolver: (videoId: String, byteStart: Long, byteEnd: Long) -> ResolvedMediaTake?
) {
    companion object {
        const val PATH_PREFIX = "vitrine-final/"
        private val PATH_REGEX = Regex("""^vitrine-final/([0-9a-fA-F]{64})\.mp4$""")
    }

    fun matches(rawPath: String): Boolean = PATH_REGEX.matches(rawPath)

    fun build(rawPath: String, method: String, rangeHeader: String?): AssetHttpPayload {
        val match = PATH_REGEX.matchEntire(rawPath.trimStart('/'))
        val videoId = match?.groupValues?.get(1)?.lowercase()
        // Analyse syntaxique de la plage (sans connaissance de la taille totale) :
        // start >= 0, end >= 0  -> plage absolue [start, end]
        // start == -1, end >= 0 -> plage de fin (derniers `end` octets)
        // start >= 0, end == -1 -> de `start` jusqu'à la fin
        // start == -1, end == -1 -> fichier complet
        // Le resolver clampe et vérifie la plage effective contre l'empreinte.
        var byteStart = -1L
        var byteEnd = -1L
        val trimmedRange = rangeHeader?.trim().orEmpty()
        if (trimmedRange.isNotEmpty()) {
            val spec = trimmedRange.removePrefix("bytes=").substringBefore(',').trim()
            val rangeMatch = Regex("^(\\d*)-(\\d*)$").find(spec)
            if (rangeMatch != null) {
                val startRaw = rangeMatch.groupValues[1]
                val endRaw = rangeMatch.groupValues[2]
                if (startRaw.isNotEmpty() && endRaw.isNotEmpty()) {
                    byteStart = startRaw.toLongOrNull() ?: -1L
                    byteEnd = endRaw.toLongOrNull() ?: -1L
                } else if (startRaw.isEmpty() && endRaw.isNotEmpty()) {
                    byteStart = -1L
                    byteEnd = endRaw.toLongOrNull() ?: -1L
                } else if (startRaw.isNotEmpty()) {
                    byteStart = startRaw.toLongOrNull() ?: -1L
                    byteEnd = -1L
                }
            }
        }
        val resolved = if (videoId != null) runCatching { resolver(videoId, byteStart, byteEnd) }.getOrNull() else null
        if (resolved == null) {
            return AssetHttpPayload(
                statusCode = 404,
                reasonPhrase = "Not Found",
                mimeType = "text/plain",
                encoding = "UTF-8",
                headers = mapOf("Cache-Control" to "no-store"),
                body = ByteArrayInputStream("Final video not available".toByteArray())
            )
        }
        val total = resolved.lengthBytes
        if (total <= 0L) {
            return AssetHttpPayload(
                statusCode = 404,
                reasonPhrase = "Not Found",
                mimeType = "text/plain",
                encoding = "UTF-8",
                headers = mapOf("Cache-Control" to "no-store"),
                body = ByteArrayInputStream("Final video not available".toByteArray())
            )
        }
        val isHead = method.equals("HEAD", ignoreCase = true)
        val baseHeaders = linkedMapOf(
            "Accept-Ranges" to "bytes",
            "Cache-Control" to "no-store",
            "Content-Length" to total.toString()
        )
        if (!rangeHeader.isNullOrBlank()) {
            val parsed = AssetResponseBuilder.parseByteRange(rangeHeader, total)
            if (!parsed.valid) {
                return AssetHttpPayload(
                    statusCode = 416,
                    reasonPhrase = "Range Not Satisfiable",
                    mimeType = "text/plain",
                    encoding = "UTF-8",
                    headers = mapOf(
                        "Accept-Ranges" to "bytes",
                        "Cache-Control" to "no-store",
                        "Content-Range" to "bytes */$total"
                    ),
                    body = ByteArrayInputStream(ByteArray(0))
                )
            }
            val length = (parsed.end - parsed.start + 1L).coerceAtLeast(0L)
            val headers = linkedMapOf(
                "Accept-Ranges" to "bytes",
                "Cache-Control" to "no-store",
                "Content-Range" to "bytes ${parsed.start}-${parsed.end}/$total",
                "Content-Length" to length.toString()
            )
            val stream: InputStream = if (isHead || length == 0L) {
                ByteArrayInputStream(ByteArray(0))
            } else {
                val raw = java.io.FileInputStream(resolved.absolutePath)
                try {
                    AssetResponseBuilder.skipFully(raw, parsed.start)
                    val slice = BoundedInputStream(raw, length)
                    if (parsed.start > 0L && shouldApplyRangePrefix(rangeHeader)) {
                        RangePrefixInputStream(parsed.start, slice)
                    } else {
                        slice
                    }
                } catch (t: Throwable) {
                    raw.close()
                    throw t
                }
            }
            return AssetHttpPayload(206, "Partial Content", "video/mp4", null, headers, stream)
        }
        val stream: InputStream = if (isHead) ByteArrayInputStream(ByteArray(0)) else java.io.FileInputStream(resolved.absolutePath)
        return AssetHttpPayload(200, "OK", "video/mp4", null, baseHeaders, stream)
    }
}

/**
 * Vrai pour une requete Range simple a debut explicite (bytes=N- ou bytes=N-M),
 * jamais pour un suffixe (bytes=-N) ni une plage multiple : AndroidStreamReaderURLLoader
 * ne saute (skip) que dans le premier cas ; pour un suffixe il calcule le debut
 * depuis available(), et pour une plage multiple il ne saute pas du tout.
 */
internal fun shouldApplyRangePrefix(rangeHeader: String?): Boolean {
    if (rangeHeader.isNullOrBlank()) return false
    val trimmed = rangeHeader.trim()
    if (trimmed.contains(',')) return false
    val spec = trimmed.substringAfter('=', "").trim()
    return spec.firstOrNull()?.isDigit() == true
}

/**
 * Corps d'une reponse 206 deja decoupee, pret a absorber le skip(rangeStart)
 * qu'Android WebView (AndroidStreamReaderURLLoader) applique lui-meme a tout
 * flux retourne par shouldInterceptRequest, sans tenir compte du statut 206 :
 * il suppose que le corps est la ressource complete et saute de rangeStart
 * octets avant de lire. Sans ce prefixe virtuel (= debut de Content-Range),
 * Chromium sauterait une seconde fois dans la tranche — octets errones, ou
 * ERR_FAILED si le saut depasse la tranche : lectures interrompues en cours
 * de route (presentations, prises de session, video finale) malgre des
 * reponses RFC 206 correctes. Prouve sur emulateur/appareils reels :
 * wry#1864/#1865, Pine#381, matrix-axon#1194.
 * skip() consomme d'abord le prefixe virtuel sans toucher au corps ; read()
 * ne lit que le corps ; available() rapporte prefixe restant + corps restant
 * (longueur totale de la ressource, telle que Chromium l'attend).
 */
private class RangePrefixInputStream(
    prefixLength: Long,
    private val body: InputStream
) : InputStream() {
    private var prefixRemaining: Long = prefixLength

    override fun read(): Int = body.read()

    override fun read(b: ByteArray, off: Int, len: Int): Int = body.read(b, off, len)

    override fun available(): Int {
        val total = prefixRemaining + body.available()
        return if (total > Int.MAX_VALUE) Int.MAX_VALUE else total.toInt()
    }

    override fun skip(n: Long): Long {
        if (n <= 0L) return 0L
        if (prefixRemaining > 0L) {
            val skipped = minOf(n, prefixRemaining)
            prefixRemaining -= skipped
            return skipped
        }
        return body.skip(n)
    }

    override fun close() {
        body.close()
    }
}

private class BoundedInputStream(
    private val delegate: InputStream,
    private var remaining: Long
) : FilterInputStream(delegate) {
    override fun read(): Int {
        if (remaining <= 0L) return -1
        val b = delegate.read()
        if (b >= 0) remaining--
        return b
    }

    override fun read(b: ByteArray, off: Int, len: Int): Int {
        if (remaining <= 0L) return -1
        val maxRead = len.toLong().coerceAtMost(remaining).toInt()
        val count = delegate.read(b, off, maxRead)
        if (count > 0) remaining -= count
        return count
    }

    override fun available(): Int {
        return delegate.available().toLong().coerceAtMost(remaining).toInt()
    }
}

/**
 * Serves bundled mockup HTML/CSS/JS/WebP/MP3 assets securely over https://appassets.vitrinevideo.local/
 * with exact Content-Length on 200 OK, binary encoding=null for media, and RFC-compliant HTTP 206 Range support.
 */
internal class AssetWebViewClient(
    private val context: Context,
    private val onPageReady: () -> Unit,
    mediaResolver: ((sceneIndex: Int, videoId: String) -> ResolvedMediaTake?)? = null,
    finalVideoResolver: ((videoId: String, byteStart: Long, byteEnd: Long) -> ResolvedMediaTake?)? = null
) : WebViewClient() {

    private val responseBuilder by lazy {
        AssetResponseBuilder(AndroidAssetDataSource(context.assets))
    }

    private val mediaBuilder = mediaResolver?.let { MediaTakeResponseBuilder(it) }
    private val finalVideoBuilder = finalVideoResolver?.let { FinalVideoResponseBuilder(it) }

    // Preuve runtime d'injection : l'application n'instancie ce client qu'une
    // seule fois, avec le resolver (cf. MainActivity#initWebView). Un client
    // sans resolver journalise l'échec — la prévisualisation vidéo renverra
    // 404 plutôt que de charger un fichier hors session.
    init {
        if (mediaBuilder == null) {
            android.util.Log.w("AssetWebViewClient", "NO mediaResolver injected — /vitrine-media/ will return 404; video preview cannot work")
        } else {
            android.util.Log.i("AssetWebViewClient", "mediaResolver injected — /vitrine-media/ session-bound route enabled")
        }
        if (finalVideoBuilder == null) {
            android.util.Log.w("AssetWebViewClient", "NO finalVideoResolver injected — /vitrine-final/ will return 404; final render cannot be replayed")
        } else {
            android.util.Log.i("AssetWebViewClient", "finalVideoResolver injected — /vitrine-final/ registered-video route enabled")
        }
    }

    companion object {
        const val HOST = "appassets.vitrinevideo.local"
        const val ENTRY_URL = "https://$HOST/mockup/v17/etapes/index.html?ecran=langue&lang=fr"
    }

    override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
        val uri = request?.url ?: return true
        // Block external navigation inside the app WebView
        return uri.host != HOST
    }

    override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): WebResourceResponse? {
        val uri: Uri = request?.url ?: return null
        if (uri.scheme != "https" || uri.host != HOST) return null

        val rawPath = uri.path?.trimStart('/') ?: return null
        if (rawPath.contains("..")) return null

        val rangeHeader = request.requestHeaders?.entries
            ?.firstOrNull { it.key.equals("Range", ignoreCase = true) }
            ?.value
        val method = request.method ?: "GET"

        // Vidéo finale enregistrée par le montage : flux HTTPS local, jamais un chemin Android brut.
        if (rawPath.startsWith(FinalVideoResponseBuilder.PATH_PREFIX)) {
            val payload = finalVideoBuilder?.build(rawPath, method, rangeHeader)
                ?: AssetHttpPayload(
                    statusCode = 404,
                    reasonPhrase = "Not Found",
                    mimeType = "text/plain",
                    encoding = "UTF-8",
                    headers = mapOf("Cache-Control" to "no-store"),
                    body = ByteArrayInputStream("Final video not available".toByteArray())
                )
            return WebResourceResponse(
                payload.mimeType,
                payload.encoding,
                payload.statusCode,
                payload.reasonPhrase,
                payload.headers,
                payload.body
            )
        }

        // Prises CameraX de la session active : flux HTTPS local, jamais les assets.
        if (rawPath.startsWith(MediaTakeResponseBuilder.PATH_PREFIX)) {
            val payload = mediaBuilder?.build(rawPath, method, rangeHeader)
                ?: AssetHttpPayload(
                    statusCode = 404,
                    reasonPhrase = "Not Found",
                    mimeType = "text/plain",
                    encoding = "UTF-8",
                    headers = mapOf("Cache-Control" to "no-store"),
                    body = ByteArrayInputStream("Media not available".toByteArray())
                )
            return WebResourceResponse(
                payload.mimeType,
                payload.encoding,
                payload.statusCode,
                payload.reasonPhrase,
                payload.headers,
                payload.body
            )
        }

        val assetPath = rawPath.ifEmpty { "mockup/v17/etapes/index.html" }

        val isAudioAsset = assetPath.endsWith(".mp3", ignoreCase = true)
        return try {
            val payload = responseBuilder.build(assetPath, method, rangeHeader)
            if (isAudioAsset) {
                // Diagnostic P0 correctif : chaque requete des voix integrees
                // (chemin, methode, Range recue, statut et longueur servis)
                // pour prouver sur appareil ce que le pipeline media demande
                // et ce qui lui est repondu. Aucune donnee commerciale.
                val serveLine = "path=$assetPath method=$method range=${rangeHeader ?: "-"} " +
                    "status=${payload.statusCode} len=${payload.headers["Content-Length"] ?: "-"}"
                android.util.Log.i("VitrineAudioServe", serveLine)
                AudioDiagFile.append(context, "SERVE $serveLine")
            }
            WebResourceResponse(
                payload.mimeType,
                payload.encoding,
                payload.statusCode,
                payload.reasonPhrase,
                payload.headers,
                payload.body
            )
        } catch (t: Throwable) {
            if (isAudioAsset) {
                val failLine = "path=$assetPath method=$method range=${rangeHeader ?: "-"} " +
                    "FAILED ${t.javaClass.simpleName}: ${t.message}"
                android.util.Log.w("VitrineAudioServe", failLine)
                AudioDiagFile.append(context, "SERVE $failLine")
            }
            WebResourceResponse(
                "text/plain",
                "UTF-8",
                404,
                "Not Found",
                emptyMap(),
                ByteArrayInputStream("Asset not found: $assetPath".toByteArray())
            )
        }
    }

    override fun onPageFinished(view: WebView?, url: String?) {
        super.onPageFinished(view, url)
        onPageReady()
    }
}
