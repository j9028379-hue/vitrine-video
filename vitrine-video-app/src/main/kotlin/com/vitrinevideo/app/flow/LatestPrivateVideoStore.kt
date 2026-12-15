package com.vitrinevideo.app.flow

import java.io.File
import java.util.Properties

/** Indexes the last result without deleting earlier renders from either app-private location. */
class LatestPrivateVideoStore(
    private val filesDir: File,
    private val legacyExternalRoot: File? = null
) {
    data class Result(val file: File, val sessionId: String, val templateId: String, val createdAtMs: Long)

    private val root = File(filesDir, "vitrine_exports")
    private val index = File(root, "latest_result.properties")

    @Synchronized
    fun record(file: File, sessionId: String, templateId: String, createdAtMs: Long = System.currentTimeMillis()) {
        require(file.isFile && file.length() > 0L)
        require(sessionId.matches(Regex("[A-Za-z0-9-]{8,80}")))
        require(templateId.matches(Regex("[A-Za-z0-9_-]{3,80}")))
        val canonicalRoot = root.canonicalFile.toPath()
        val canonicalFile = file.canonicalFile.toPath()
        require(canonicalFile.startsWith(canonicalRoot)) { "New results must remain under private internal exports storage" }
        writeIndex(
            canonicalFile.toFile(),
            sessionId,
            templateId,
            createdAtMs,
            scope = "internal"
        )
    }

    /**
     * Reads the latest internal result first. If this is an upgrade from the previous
     * getExternalFilesDir("vitrine_exports") layout and no new index exists, it surfaces
     * the newest legacy Film.mp4 in place. No old file is moved or deleted.
     */
    @Synchronized
    fun latest(): Result? {
        if (index.isFile) readIndexedResult()?.let { return it }
        val externalRoot = legacyExternalRoot?.takeIf { it.isDirectory } ?: return null
        val canonicalRoot = runCatching { externalRoot.canonicalFile.toPath() }.getOrNull() ?: return null
        val file = externalRoot.walkTopDown()
            .filter { it.isFile && it.name == "Film.mp4" }
            .filter { candidate -> runCatching { candidate.canonicalFile.toPath().startsWith(canonicalRoot) }.getOrDefault(false) }
            .maxByOrNull(File::lastModified)
            ?.canonicalFile
            ?.takeIf { it.length() > 0L }
            ?: return null
        val sessionId = file.parentFile?.name?.takeIf { it.matches(Regex("[A-Za-z0-9-]{8,80}")) } ?: "legacy-session"
        val created = file.lastModified().takeIf { it > 0L } ?: System.currentTimeMillis()
        writeIndex(file, sessionId, "LEGACY-UNKNOWN", created, scope = "external")
        return Result(file, sessionId, "LEGACY-UNKNOWN", created)
    }

    private fun readIndexedResult(): Result? {
        val props = Properties()
        runCatching { index.inputStream().use { input -> props.load(input) } }.getOrElse { return null }
        val scope = props.getProperty("scope", "internal")
        val allowedRoot = when (scope) {
            "internal" -> root
            "external" -> legacyExternalRoot ?: return null
            else -> return null
        }
        val relative = props.getProperty("relative_path")?.takeIf { it.isNotBlank() } ?: return null
        val file = File(allowedRoot, relative).canonicalFile
        if (!file.toPath().startsWith(allowedRoot.canonicalFile.toPath()) || !file.isFile || file.length() <= 0L) return null
        val sessionId = props.getProperty("session_id")?.takeIf { it.matches(Regex("[A-Za-z0-9-]{8,80}")) } ?: return null
        val templateId = props.getProperty("template_id")?.takeIf { it.matches(Regex("[A-Za-z0-9_-]{3,80}")) } ?: return null
        val created = props.getProperty("created_at_ms")?.toLongOrNull() ?: return null
        return Result(file, sessionId, templateId, created)
    }

    private fun writeIndex(file: File, sessionId: String, templateId: String, createdAtMs: Long, scope: String) {
        val allowedRoot = if (scope == "internal") root else legacyExternalRoot ?: error("Legacy root unavailable")
        val canonicalRoot = allowedRoot.canonicalFile.toPath()
        val canonicalFile = file.canonicalFile.toPath()
        require(canonicalFile.startsWith(canonicalRoot))
        root.mkdirs()
        val props = Properties().apply {
            setProperty("scope", scope)
            setProperty("relative_path", canonicalRoot.relativize(canonicalFile).toString())
            setProperty("session_id", sessionId)
            setProperty("template_id", templateId)
            setProperty("created_at_ms", createdAtMs.toString())
        }
        val temp = File(root, "latest_result.properties.tmp")
        temp.outputStream().use { props.store(it, "App-private latest video pointer") }
        if (!temp.renameTo(index)) {
            temp.copyTo(index, overwrite = true)
            temp.delete()
        }
        index.setReadable(false, false)
        index.setWritable(false, false)
        index.setReadable(true, true)
        index.setWritable(true, true)
    }
}
