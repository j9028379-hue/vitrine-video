package com.vitrinevideo.app.flow

import java.io.File
import java.util.Properties

/** UI-only checkpoint; session answers/captures remain owned by SessionLifecycleManager. */
class V10UiCheckpointStore(private val filesDir: File) {
    private val file = File(filesDir, "v10_ui_checkpoint.properties")

    @Synchronized
    fun record(creationId: String, screenId: String) {
        write(creationId, screenId, readStateJsonForSession(creationId))
    }

    /** Persist the user-visible V10 context and in-progress form text alongside the screen. */
    @Synchronized
    fun recordState(creationId: String, stateJson: String) {
        require(creationId.matches(UUID_PATTERN))
        val screenId = runCatching { org.json.JSONObject(stateJson).optString("screenId") }.getOrNull()
            ?.takeIf { it.matches(SCREEN_PATTERN) }
            ?: throw IllegalArgumentException("Invalid V10 checkpoint screen id")
        require(stateJson.length <= MAX_STATE_JSON_CHARS) { "V10 UI checkpoint is too large" }
        org.json.JSONObject(stateJson) // Reject malformed JSON before writing it.
        write(creationId, screenId, stateJson)
    }

    private fun write(creationId: String, screenId: String, stateJson: String?) {
        require(creationId.matches(UUID_PATTERN))
        require(screenId.matches(SCREEN_PATTERN))
        val props = Properties().apply {
            setProperty("creation_id", creationId)
            setProperty("screen_id", screenId)
            if (!stateJson.isNullOrBlank()) setProperty("state_json", stateJson)
        }
        val temp = File(filesDir, "v10_ui_checkpoint.properties.tmp")
        temp.outputStream().use { props.store(it, "V10 visual screen and form-state checkpoint") }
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
    fun screenForSession(creationId: String): String? = readForSession(creationId)?.let { props ->
        val screen = props.getProperty("screen_id") ?: return@let null
        require(screen.matches(SCREEN_PATTERN)) { "Invalid saved V10 screen id" }
        screen
    }

    @Synchronized
    fun stateJsonForSession(creationId: String): String? = readStateJsonForSession(creationId)

    /** Used only when a final private video exists but the completed session has rotated its ID. */
    @Synchronized
    fun latestStateJson(): String? = readProperties()?.getProperty("state_json")?.let(::validateStateJson)

    private fun readStateJsonForSession(creationId: String): String? =
        readForSession(creationId)?.getProperty("state_json")?.let(::validateStateJson)

    private fun validateStateJson(raw: String): String {
        require(raw.length <= MAX_STATE_JSON_CHARS) { "Saved V10 UI checkpoint is too large" }
        val state = org.json.JSONObject(raw)
        require(state.optString("screenId").matches(SCREEN_PATTERN)) { "Saved V10 UI screen id is missing or invalid" }
        return raw
    }

    private fun readForSession(creationId: String): Properties? {
        if (!creationId.matches(UUID_PATTERN)) return null
        val props = readProperties() ?: return null
        if (props.getProperty("creation_id") != creationId) return null
        return props
    }

    private fun readProperties(): Properties? {
        if (!file.isFile) return null
        val props = Properties()
        file.inputStream().use { input -> props.load(input) }
        return props
    }

    companion object {
        private const val MAX_STATE_JSON_CHARS = 32_768
        private val UUID_PATTERN = Regex("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}")
        private val SCREEN_PATTERN = Regex("s-[a-z0-9-]{1,56}")
    }
}
