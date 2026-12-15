package com.vitrinevideo.app.flow

import java.io.File
import java.util.Properties

/** UI-only checkpoint for v10 screen IDs; session captures/responses remain owned by SessionLifecycleManager. */
class V10UiCheckpointStore(private val filesDir: File) {
    private val file = File(filesDir, "v10_ui_checkpoint.properties")

    @Synchronized
    fun record(creationId: String, screenId: String) {
        require(creationId.matches(UUID_PATTERN))
        require(screenId.matches(SCREEN_PATTERN))
        val props = Properties().apply {
            setProperty("creation_id", creationId)
            setProperty("screen_id", screenId)
        }
        val temp = File(filesDir, "v10_ui_checkpoint.properties.tmp")
        temp.outputStream().use { props.store(it, "Official v10 visual screen checkpoint; session data remains elsewhere") }
        if (!temp.renameTo(file)) {
            temp.copyTo(file, overwrite = true)
            temp.delete()
        }
        file.setReadable(false, false)
        file.setWritable(false, false)
        file.setReadable(true, true)
        file.setWritable(true, true)
    }

    @Synchronized
    fun clear() {
        file.delete()
        File(filesDir, "v10_ui_checkpoint.properties.tmp").delete()
    }

    @Synchronized
    fun screenForSession(creationId: String): String? {
        if (!creationId.matches(UUID_PATTERN) || !file.isFile) return null
        val props = Properties()
        runCatching { file.inputStream().use { input -> props.load(input) } }.getOrElse { return null }
        if (props.getProperty("creation_id") != creationId) return null
        return props.getProperty("screen_id")?.takeIf { it.matches(SCREEN_PATTERN) }
    }

    companion object {
        private val UUID_PATTERN = Regex("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}")
        private val SCREEN_PATTERN = Regex("s-[a-z0-9-]{1,56}")
    }
}
