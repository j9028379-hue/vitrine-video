package com.vitrinevideo.app.foundation.identity

import com.vitrinevideo.app.foundation.storage.AtomicPrivateFile
import org.json.JSONObject
import java.io.File
import java.util.UUID

/**
 * Identity created by the phone alone. It is not an account and proves nothing to a server:
 * the official `user_id` is a different value, given later by the server.
 */
data class LocalIdentity(
    val installationId: String,
    val localUserId: String,
    val createdAtMs: Long,
    /** SHA-256 mark of this phone (see DeviceMark); null on old files until the provider fills it. Never the raw identifier. */
    val deviceMark: String? = null
)

enum class IdentityOrigin { CREATED, RESTORED, RESTORED_FROM_BACKUP, MIGRATED_INSTALL_ID, RECREATED_AFTER_DAMAGE }

/** Creates the identity on first launch, then always returns the same one. No hardware identifier is read. */
class LocalIdentityStore(
    filesDir: File,
    private val wallClockMs: () -> Long = System::currentTimeMillis,
    private val newId: () -> String = { UUID.randomUUID().toString() },
    private val deviceMarkProvider: () -> String? = { null }
) {
    private val dir = File(filesDir, DIRECTORY)
    private val main = AtomicPrivateFile(File(dir, "identity.json"))
    private val backup = AtomicPrivateFile(File(dir, "identity.backup.json"))
    private val oldInstallId = File(dir, "install_id")

    var origin: IdentityOrigin? = null
        private set
    private var loaded: LocalIdentity? = null

    @Synchronized
    fun identity(): LocalIdentity = loaded ?: load().also { loaded = it }

    private fun load(): LocalIdentity {
        // A read error is not a first launch: it is thrown, so the same identity is found next time.
        val mainText = main.read()
        parse(mainText)?.let { parsed ->
            val found = withDeviceMark(parsed)
            if (found != parsed) main.write(encode(found))
            if (parse(backup.read()) != found) runCatching { backup.write(encode(found)) }
            origin = IdentityOrigin.RESTORED
            return found
        }
        val backupText = backup.read()
        parse(backupText)?.let { parsed ->
            val found = withDeviceMark(parsed)
            main.write(encode(found))
            origin = IdentityOrigin.RESTORED_FROM_BACKUP
            return found
        }
        val damaged = mainText != null || backupText != null
        if (damaged) keepDamagedCopies()
        // Earlier versions already stored an installation identifier: it is kept.
        val existing = if (oldInstallId.exists()) oldInstallId.readText().trim().takeIf(UUID_PATTERN::matches) else null
        val created = withDeviceMark(LocalIdentity(existing?.lowercase() ?: newId(), newId(), wallClockMs()))
        main.write(encode(created))
        runCatching { backup.write(encode(created)) }
        origin = when {
            damaged -> IdentityOrigin.RECREATED_AFTER_DAMAGE
            existing != null -> IdentityOrigin.MIGRATED_INSTALL_ID
            else -> IdentityOrigin.CREATED
        }
        return created
    }

    /** Fills the phone mark once, in memory and on disk; a stored mark always wins. */
    private fun withDeviceMark(value: LocalIdentity): LocalIdentity {
        if (value.deviceMark != null) return value
        val mark = runCatching { deviceMarkProvider()?.takeIf { DEVICE_MARK.matches(it) } }.getOrNull() ?: return value
        return value.copy(deviceMark = mark)
    }

    private fun keepDamagedCopies() = listOf(main.file, backup.file).filter { it.exists() }.forEach { file ->
        file.copyTo(File(dir, "${file.name}.damaged-${wallClockMs()}"), overwrite = true)
    }

    private fun encode(value: LocalIdentity): String = JSONObject()
        .put("schema", 1)
        .put("installation_id", value.installationId)
        .put("local_user_id", value.localUserId)
        .put("created_at_ms", value.createdAtMs)
        .put("device_mark", value.deviceMark ?: JSONObject.NULL)
        .toString()

    private fun parse(text: String?): LocalIdentity? = runCatching {
        val json = JSONObject(text ?: return null)
        LocalIdentity(
            json.getString("installation_id"), json.getString("local_user_id"), json.getLong("created_at_ms"),
            json.optString("device_mark", "").takeIf { DEVICE_MARK.matches(it) }
        )
    }.getOrNull()?.takeIf {
        UUID_PATTERN.matches(it.installationId) && UUID_PATTERN.matches(it.localUserId) && it.installationId != it.localUserId
    }

    companion object {
        const val DIRECTORY = "local_identity"
        private val UUID_PATTERN = Regex("[0-9a-fA-F]{8}(-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}")
        private val DEVICE_MARK = Regex("[0-9a-f]{64}")
    }
}
