package com.vitrinevideo.app.bridge

import androidx.activity.ComponentActivity

import android.content.Context
import android.content.res.AssetManager
import android.net.Uri
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebView
import android.webkit.WebViewClient
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileInputStream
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

private class FileAssetDataSource(private val file: File) : AssetDataSource {
    override fun openStream(assetPath: String): InputStream = FileInputStream(file)
    override fun getUncompressedLength(assetPath: String): Long? =
        file.length().takeIf { it >= 0L }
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
        val isVideo = assetPath.endsWith(".mp4", ignoreCase = true) ||
            assetPath.endsWith(".webm", ignoreCase = true)
        val isMedia = isAudio || isVideo
        // Bundled voices (.mp3, ~712 KB max shipped) are ALWAYS served as a complete
        // 200 response, even when Chromium asks for a byte range: Android WebView's
        // media pipeline rejects valid 206 responses for these clips before reading
        // the body (measured on device during the scene-one guide investigation,
        // commits 7fa7daf/92de205). The <audio> error event then shows the merchant
        // "La voix n'a pas pu être chargée." The complete clip is read locally from
        // the APK; playback and seeking remain to be verified on Android WebView.
        // Only video (.mp4/.webm) keeps RFC 206 byte ranges.
        val supportsByteRanges = isVideo

        if (!rangeHeader.isNullOrBlank() && supportsByteRanges) {
            return buildRangePayload(assetPath, mime, encoding, rangeHeader, isHead)
        }

        val knownLength = if (isMedia) resolveExactLength(assetPath) else dataSource.getUncompressedLength(assetPath)
        val headers = LinkedHashMap<String, String>()
        if (isMedia) {
            headers["Accept-Ranges"] = "bytes"
            headers["Cache-Control"] = "no-transform"
        }
        if (knownLength != null && knownLength >= 0L) {
            headers["Content-Length"] = knownLength.toString()
        }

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

    private fun buildRangePayload(
        assetPath: String,
        mime: String,
        encoding: String?,
        rangeHeader: String,
        isHead: Boolean
    ): AssetHttpPayload {
        val total = resolveExactLength(assetPath)
        if (total <= 0L) {
            return AssetHttpPayload(
                statusCode = 416,
                reasonPhrase = "Range Not Satisfiable",
                mimeType = "text/plain",
                encoding = "UTF-8",
                headers = mapOf("Content-Range" to "bytes */0"),
                body = ByteArrayInputStream(ByteArray(0))
            )
        }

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
            "Cache-Control" to "no-transform",
            "Content-Range" to "bytes ${parsed.start}-${parsed.end}/$total",
            "Content-Length" to length.toString()
        )

        val stream: InputStream = if (isHead || length == 0L) {
            ByteArrayInputStream(ByteArray(0))
        } else {
            val raw = dataSource.openStream(assetPath)
            try {
                skipFully(raw, parsed.start)
                BoundedInputStream(raw, length)
            } catch (t: Throwable) {
                raw.close()
                throw t
            }
        }

        return AssetHttpPayload(
            statusCode = 206,
            reasonPhrase = "Partial Content",
            mimeType = mime,
            encoding = encoding,
            headers = headers,
            body = stream
        )
    }

    private fun resolveExactLength(assetPath: String): Long {
        dataSource.getUncompressedLength(assetPath)?.let { return it }
        return dataSource.openStream(assetPath).use { input ->
            var count = 0L
            val buf = ByteArray(16 * 1024)
            while (true) {
                val read = input.read(buf)
                if (read <= 0) break
                count += read
            }
            count
        }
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

        private fun skipFully(stream: InputStream, bytesToSkip: Long) {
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
                lower.endsWith(".mp4") -> "video/mp4"
                lower.endsWith(".webm") -> "video/webm"
                lower.endsWith(".woff2") -> "font/woff2"
                lower.endsWith(".woff") -> "font/woff"
                lower.endsWith(".ttf") -> "font/ttf"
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

/** Narrow diagnostics for the one guide clip that has failed in WebView playback. */
private class GuideAudioDiagnosticInputStream(
    private val source: InputStream,
    private val assetPath: String,
    private val rangeHeader: String?,
    private val expectedBytes: Long?
) : FilterInputStream(source) {
    private var deliveredBytes = 0L
    private var closed = false

    override fun read(): Int {
        return try {
            source.read().also { if (it >= 0) deliveredBytes++ }
        } catch (failure: Throwable) {
            android.util.Log.e("VitrineAssetWeb", "Guide stream read failed asset=$assetPath range=${rangeHeader.orEmpty()} delivered=$deliveredBytes expected=$expectedBytes", failure)
            throw failure
        }
    }

    override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
        return try {
            source.read(buffer, offset, length).also { if (it > 0) deliveredBytes += it }
        } catch (failure: Throwable) {
            android.util.Log.e("VitrineAssetWeb", "Guide stream read failed asset=$assetPath range=${rangeHeader.orEmpty()} delivered=$deliveredBytes expected=$expectedBytes", failure)
            throw failure
        }
    }

    override fun close() {
        if (!closed) {
            closed = true
            android.util.Log.i("VitrineAssetWeb", "Guide stream closed asset=$assetPath range=${rangeHeader.orEmpty()} delivered=$deliveredBytes expected=$expectedBytes")
        }
        super.close()
    }
}

/**
 * Serves bundled mockup HTML/CSS/JS/WebP/MP3/MP4 assets securely over https://appassets.vitrinevideo.local/
 * with exact Content-Length on 200 OK, binary encoding=null for media, RFC-compliant
 * HTTP 206 Range support for video, and bundled .mp3 voices always served complete
 * (WebView's media pipeline rejects 206 for them — see AssetResponseBuilder).
 */
class AssetWebViewClient(
    private val context: Context,
    private val localMediaRoots: Map<String, File> = emptyMap(),
    private val onPageReady: () -> Unit
) : WebViewClient() {

    private val responseBuilder by lazy {
        AssetResponseBuilder(AndroidAssetDataSource(context.assets))
    }

    private fun isOfficialLot17Uri(uri: Uri): Boolean =
        uri.scheme == "https" && uri.host == HOST && isOfficialLot17Path(uri.path.orEmpty())

    private fun isOfficialLot17Path(path: String): Boolean =
        path == "/mockup/v17" || path.startsWith("/mockup/v17/")

    /**
     * User videos (rendered result in vitrine_exports, filmed scenes in captures)
     * are served under LOCAL_MEDIA_PREFIX (exports/… or captures/…) by this client.
     * Only .mp4 files physically inside one of the two roots are readable.
     */
    private fun resolveLocalMediaFile(path: String): File? {
        if (!path.startsWith(LOCAL_MEDIA_PREFIX) || localMediaRoots.isEmpty()) return null
        val segments = path.removePrefix(LOCAL_MEDIA_PREFIX).split('/').filter { it.isNotEmpty() }
        if (segments.size < 2) return null
        val root = localMediaRoots[segments.first()]?.canonicalFile ?: return null
        val candidate = File(root, segments.drop(1).joinToString(File.separator)).canonicalFile
        if (!candidate.path.startsWith(root.path + File.separator)) return null
        if (!candidate.isFile) return null
        if (!candidate.name.endsWith(".mp4", ignoreCase = true)) return null
        return candidate
    }

    companion object {
        const val HOST = "appassets.vitrinevideo.local"
        const val ENTRY_URL = "https://$HOST/mockup/v17/etapes/index.html?ecran=langue&lang=fr"
        const val BRIDGE_URL = "https://$HOST/mockup/v17/android-v17-bridge.js?v=4"
        const val LOCAL_MEDIA_PREFIX = "/mockup/v17/localmedia/"
    }

    override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
        val uri = request?.url ?: return true
        // Only the official Lot 17 tree is a valid in-app document. In particular,
        // Historical mockup routes must never become reachable through an old
        // link, Back navigation, or a malformed restored checkpoint.
        return !isOfficialLot17Uri(uri)
    }

    override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): WebResourceResponse? {
        val uri: Uri = request?.url ?: return null
        if (uri.scheme != "https" || uri.host != HOST) return null

        val rawPath = uri.path?.trimStart('/') ?: return null
        if (!isOfficialLot17Path(uri.path.orEmpty()) || rawPath.contains("..")) {
            return WebResourceResponse(
                "text/plain",
                "UTF-8",
                404,
                "Not Found",
                emptyMap(),
                ByteArrayInputStream("Lot 17 asset not found".toByteArray())
            )
        }
        val rangeHeader = request.requestHeaders?.entries
            ?.firstOrNull { it.key.equals("Range", ignoreCase = true) }
            ?.value
        val method = request.method ?: "GET"

        // User videos (final result and filmed-scene previews): served over the
        // same local HTTPS channel as the guide voices, with byte-range support.
        // A WebView <video> element does not read FileProvider content:// URIs.
        resolveLocalMediaFile(uri.path.orEmpty())?.let { mediaFile ->
            return try {
                val payload = AssetResponseBuilder(FileAssetDataSource(mediaFile))
                    .build(mediaFile.name, method, rangeHeader)
                WebResourceResponse(
                    payload.mimeType,
                    payload.encoding,
                    payload.statusCode,
                    payload.reasonPhrase,
                    payload.headers,
                    payload.body
                )
            } catch (failure: Throwable) {
                android.util.Log.e("VitrineAssetWeb", "Failed to serve local media $method ${mediaFile.name}", failure)
                WebResourceResponse(
                    "text/plain",
                    "UTF-8",
                    404,
                    "Not Found",
                    emptyMap(),
                    ByteArrayInputStream("Local media not found".toByteArray())
                )
            }
        }

        val assetPath = if (rawPath.isEmpty() || rawPath == "mockup/v17") {
            "mockup/v17/index.html"
        } else if (rawPath.endsWith('/')) {
            "$rawPath/index.html"
        } else {
            rawPath
        }

        return try {
            val isSceneOneGuide = assetPath.endsWith("/audio/scene1-guide.mp3") ||
                assetPath.endsWith("/audio/en/scene1-guide.mp3")
            // Bundled voices are served complete (200) by AssetResponseBuilder: WebView's
            // media pipeline rejects valid 206 responses for these clips (first measured
            // here on the scene-one guide). The Range header is passed through; the
            // builder ignores it for .mp3 and only ranges video.
            val payload = responseBuilder.build(assetPath, method, rangeHeader)
            if (isSceneOneGuide) {
                val contentLength = payload.headers["Content-Length"]
                val contentRange = payload.headers["Content-Range"]
                android.util.Log.i(
                    "VitrineAssetWeb",
                    "Guide response method=$method range=${rangeHeader.orEmpty()} status=${payload.statusCode} contentLength=$contentLength contentRange=$contentRange asset=$assetPath"
                )
            }
            val responseBody = if (isSceneOneGuide) {
                GuideAudioDiagnosticInputStream(
                    payload.body,
                    assetPath,
                    rangeHeader,
                    payload.headers["Content-Length"]?.toLongOrNull()
                )
            } else payload.body
            WebResourceResponse(
                payload.mimeType,
                payload.encoding,
                payload.statusCode,
                payload.reasonPhrase,
                payload.headers,
                responseBody
            )
        } catch (failure: Throwable) {
            android.util.Log.e("VitrineAssetWeb", "Failed to serve $method $assetPath range=${rangeHeader.orEmpty()}", failure)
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

    override fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: android.webkit.WebResourceError?) {
        val uri = request?.url
        if (uri?.host == HOST && uri.path?.endsWith(".mp3", ignoreCase = true) == true) {
            android.util.Log.e(
                "VitrineAssetWeb",
                "MP3 request failed code=${error?.errorCode} description=${error?.description} url=$uri"
            )
        }
        super.onReceivedError(view, request, error)
    }

    override fun onReceivedHttpError(view: WebView?, request: WebResourceRequest?, response: WebResourceResponse?) {
        val uri = request?.url
        if (uri?.host == HOST && uri.path?.endsWith(".mp3", ignoreCase = true) == true) {
            android.util.Log.e(
                "VitrineAssetWeb",
                "MP3 HTTP error status=${response?.statusCode} reason=${response?.reasonPhrase} url=$uri"
            )
        }
        super.onReceivedHttpError(view, request, response)
    }

    override fun onPageFinished(view: WebView?, url: String?) {
        super.onPageFinished(view, url)
        onPageReady()
    }

    /**
     * If the WebView renderer dies (low-memory kill, possible on constrained
     * emulators), Android requires the dead WebView to be detached and
     * destroyed; without this the app process is killed ("Process crashed").
     * We recreate it through the host callback and reload the entry screen.
     */
    override fun onRenderProcessGone(view: WebView?, detail: RenderProcessGoneDetail?): Boolean {
        android.util.Log.e(
            "VitrineAssetWeb",
            "Render process gone: rendererPriority=${detail?.rendererPriorityAtExit()} processDied=${detail?.didCrash()}"
        )
        (view?.context as? ComponentActivity)?.let { activity ->
            com.vitrinevideo.app.MainActivity.recreateWebView(activity)
        }
        return true
    }
}
