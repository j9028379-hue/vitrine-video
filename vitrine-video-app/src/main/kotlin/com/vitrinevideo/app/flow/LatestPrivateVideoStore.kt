package com.vitrinevideo.app.flow

import java.io.File
import java.util.Properties

/** Indexes the last private result. A result is deleted only after an explicit start over. */
class LatestPrivateVideoStore(
    filesDir: File
) {
    data class Result(val file: File, val sessionId: String, val templateId: String, val createdAtMs: Long)

    private val root = File(filesDir, "vitrine_exports")
    private val index = File(root, "latest_result.properties")
    private val discardMarker = File(root, "discarded_until")

    @Synchronized
    fun record(file: File, sessionId: String, templateId: String, createdAtMs: Long = System.currentTimeMillis()) {
        require(file.isFile && file.length() > 0L)
        require(sessionId.matches(Regex("[A-Za-z0-9-]{8,80}")))
        require(templateId.matches(Regex("[A-Za-z0-9_-]{3,80}")))
        val canonicalRoot = root.canonicalFile.toPath()
        val canonicalFile = file.canonicalFile.toPath()
        require(canonicalFile.startsWith(canonicalRoot)) { "New results must remain under private internal exports storage" }
        writeIndex(canonicalFile.toFile(), sessionId, templateId, createdAtMs)
    }

    /**
     * Start over: the result can never come back, even through index recovery. [deleteNow] is false when another
     * app may still be reading the shared file; [purgeDiscarded] then removes it on the next cold start.
     */
    @Synchronized
    fun discardLatest(file: File?, deleteNow: Boolean) {
        root.mkdirs()
        discardMarker.writeText(maxOf(System.currentTimeMillis(), file?.lastModified() ?: 0L).toString())
        index.delete()
        // Older videos are never needed again: at most one shared file can wait for the next start.
        val kept = file?.canonicalFile
        root.walkTopDown().filter { it.isFile && it.name == "Film.mp4" }.toList()
            .filter { it.canonicalFile != kept }.forEach(::deleteResultFolder)
        if (deleteNow && file != null) deleteResultFolder(file)
    }

    @Synchronized
    fun purgeDiscarded() {
        val limit = discardedUntil()
        if (limit <= 0L) return
        val current = readIndexedResult()?.file
        root.walkTopDown().filter { it.isFile && it.name == "Film.mp4" && it.lastModified() <= limit }.toList()
            .filter { it.canonicalFile != current }.forEach(::deleteResultFolder)
    }

    private fun discardedUntil(): Long =
        runCatching { discardMarker.readText().trim().toLong() }.getOrDefault(0L)

    private fun deleteResultFolder(file: File) {
        val folder = file.canonicalFile.parentFile ?: return
        if (folder != root.canonicalFile && folder.toPath().startsWith(root.canonicalFile.toPath())) folder.deleteRecursively()
    }

    /** Removes the engine work files left beside a finished video; the video itself stays. */
    @Synchronized
    fun clearWorkFiles(file: File) {
        val folder = file.canonicalFile.parentFile ?: return
        if (folder == root.canonicalFile || !folder.toPath().startsWith(root.canonicalFile.toPath())) return
        folder.listFiles().orEmpty().filter { it.canonicalFile != file.canonicalFile }.forEach { it.deleteRecursively() }
    }

    /** Reads the indexed result, or recovers the newest private Film.mp4 that was not discarded by a start over. */
    @Synchronized
    fun latest(): Result? {
        if (index.isFile) readIndexedResult()?.let { return it }
        // Recover an MP4 if the app was closed between a verified render and writing
        // its index, or if an old index is unreadable.
        val file = newestFilmUnder(root) ?: return null
        val sessionId = file.parentFile?.name?.takeIf { it.matches(Regex("[A-Za-z0-9-]{8,80}")) } ?: "legacy-session"
        val created = file.lastModified().takeIf { it > 0L } ?: System.currentTimeMillis()
        writeIndex(file, sessionId, "LEGACY-UNKNOWN", created)
        return Result(file, sessionId, "LEGACY-UNKNOWN", created)
    }

    private fun newestFilmUnder(directory: File): File? {
        val canonicalRoot = runCatching { directory.canonicalFile.toPath() }.getOrNull() ?: return null
        return directory.walkTopDown()
            .filter { it.isFile && it.name == "Film.mp4" && it.length() > 0L && it.lastModified() > discardedUntil() }
            .filter { candidate -> runCatching { candidate.canonicalFile.toPath().startsWith(canonicalRoot) }.getOrDefault(false) }
            .maxByOrNull(File::lastModified)
            ?.canonicalFile
    }

    private fun readIndexedResult(): Result? {
        val props = Properties()
        runCatching { index.inputStream().use { input -> props.load(input) } }.getOrElse { return null }
        if (props.getProperty("scope", "internal") != "internal") return null
        val relative = props.getProperty("relative_path")?.takeIf { it.isNotBlank() } ?: return null
        val file = File(root, relative).canonicalFile
        if (!file.toPath().startsWith(root.canonicalFile.toPath()) || !file.isFile || file.length() <= 0L) return null
        val sessionId = props.getProperty("session_id")?.takeIf { it.matches(Regex("[A-Za-z0-9-]{8,80}")) } ?: return null
        val templateId = props.getProperty("template_id")?.takeIf { it.matches(Regex("[A-Za-z0-9_-]{3,80}")) } ?: return null
        val created = props.getProperty("created_at_ms")?.toLongOrNull() ?: return null
        return Result(file, sessionId, templateId, created)
    }

    private fun writeIndex(file: File, sessionId: String, templateId: String, createdAtMs: Long) {
        val canonicalRoot = root.canonicalFile.toPath()
        val canonicalFile = file.canonicalFile.toPath()
        require(canonicalFile.startsWith(canonicalRoot))
        root.mkdirs()
        val props = Properties().apply {
            setProperty("scope", "internal")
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
