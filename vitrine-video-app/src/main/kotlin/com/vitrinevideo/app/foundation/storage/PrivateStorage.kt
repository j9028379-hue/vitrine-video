package com.vitrinevideo.app.foundation.storage

import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.RandomAccessFile

/** Small private file replaced in one step: a crash leaves the old content or the new one, never half of it. */
class AtomicPrivateFile(val file: File) {
    /** Null when absent. An unreadable file throws: the caller must not take it for a first launch. */
    fun read(): String? = if (file.exists()) file.readText(Charsets.UTF_8) else null

    fun write(content: String) {
        file.parentFile?.mkdirs()
        val temp = File(file.parentFile, "${file.name}.tmp")
        FileOutputStream(temp).use { out ->
            out.write(content.toByteArray(Charsets.UTF_8))
            out.fd.sync()
        }
        temp.restrictToOwner()
        if (!temp.renameTo(file)) {
            temp.delete()
            throw IOException("Could not replace ${file.name}")
        }
    }
}

/** Append-only text journal. Nothing here rewrites or deletes a line. */
class AppendOnlyJournal(private val file: File) {
    fun readLines(): List<String> =
        if (!file.exists()) emptyList() else file.readLines(Charsets.UTF_8).filter { it.isNotBlank() }

    /** Returns only once the lines are on disk. */
    fun append(lines: List<String>) {
        if (lines.isEmpty()) return
        require(lines.none { '\n' in it || '\r' in it }) { "A journal entry must fit on one line" }
        file.parentFile?.mkdirs()
        val isNew = !file.exists()
        // A power cut can leave a half-written last line: it is closed, so the next entry stays readable.
        val prefix = if (endsInsideLine()) "\n" else ""
        FileOutputStream(file, true).use { out ->
            out.write((prefix + lines.joinToString("\n", postfix = "\n")).toByteArray(Charsets.UTF_8))
            out.fd.sync()
        }
        if (isNew) file.restrictToOwner()
    }

    private fun endsInsideLine(): Boolean {
        if (!file.exists() || file.length() == 0L) return false
        return RandomAccessFile(file, "r").use { it.seek(it.length() - 1); it.read() != '\n'.code }
    }
}

private fun File.restrictToOwner() {
    setReadable(false, false)
    setWritable(false, false)
    setReadable(true, true)
    setWritable(true, true)
}
