package com.vitrinevideo.app.foundation.cloud

import com.vitrinevideo.app.foundation.events.EventJson
import com.vitrinevideo.app.foundation.identity.LocalIdentity
import com.vitrinevideo.app.foundation.output.AuthorizationResult
import com.vitrinevideo.app.foundation.output.OutputRequest
import com.vitrinevideo.app.foundation.rights.OutputKind
import com.vitrinevideo.app.foundation.rights.RemoteAction
import com.vitrinevideo.app.foundation.rights.RemoteDecision
import com.vitrinevideo.app.foundation.rights.RemoteScreen
import com.vitrinevideo.app.foundation.rights.ServerRights
import com.vitrinevideo.app.foundation.sync.EventReceipt
import com.vitrinevideo.app.foundation.sync.ReceiptStatus
import com.vitrinevideo.app.foundation.sync.SyncBatch
import com.vitrinevideo.app.foundation.sync.TransportResult
import org.json.JSONArray
import org.json.JSONObject

/**
 * Messages agreed with the future Cloudflare server (docs/engineering/server-contract-1.2.0.json).
 * These paths do not exist yet and nothing here opens a connection.
 */
object CloudContract {
    const val VERSION = "1.2"
    const val REGISTER_PATH = "/v2/installations"
    const val EVENTS_PATH = "/v2/events/batch"
    const val RIGHTS_PATH = "/v2/rights"
    const val SUPPORT_PATH = "/v2/support"
    const val AUTHORIZE_PATH = "/v2/outputs/authorize"
    const val MAX_DECISION_MS = 5L * 60L * 1000L

    enum class FreeOffer(val wire: String) { GRANTED("granted"), ALREADY_USED("already_used"), UNAVAILABLE("unavailable") }
    data class Registration(val userId: String, val freeOffer: FreeOffer)

    private val ID = Regex("[A-Za-z0-9_-]{8,80}")
    private val CODE = Regex("[a-z][a-z_]{1,39}")

    fun registrationRequest(identity: LocalIdentity, appVersion: String, deviceMark: String?): JSONObject = envelope(identity)
        .put("app_version", appVersion)
        .put("device_mark", deviceMark ?: JSONObject.NULL)

    /**
     * Official user_id. The reply holds no secret: the phone creates its own (32 random bytes), keeps it in the
     * Android Keystore and sends it as "Authorization: Bearer", so a lost reply can simply be asked again.
     */
    fun parseRegistration(raw: String, identity: LocalIdentity): Registration? = runCatching {
        val json = answer(raw)
        require(json.getString("installation_id") == identity.installationId)
        val offer = json.getString("free_offer")
        Registration(id(json, "user_id"), FreeOffer.values().first { it.wire == offer })
    }.getOrNull()

    fun eventsRequest(identity: LocalIdentity, batch: SyncBatch): JSONObject = envelope(identity)
        .put("batch_id", batch.batchId)
        .put("events", JSONArray().apply {
            batch.events.forEach { event ->
                require(event.syncable) { "A local-only event cannot be sent" }
                put(EventJson.encode(event).apply { remove("syncable") })
            }
        })

    fun parseEventsAnswer(raw: String): TransportResult = runCatching {
        val json = answer(raw)
        val rows = json.getJSONArray("receipts")
        TransportResult.Answer(id(json, "batch_id"), (0 until rows.length()).map { index ->
            val row = rows.getJSONObject(index)
            val status = row.getString("status")
            EventReceipt(
                id(row, "event_id"), ReceiptStatus.values().first { it.wire == status },
                (row.opt("receipt_id") as? String)?.takeIf(ID::matches), (row.opt("reason") as? String)?.takeIf(CODE::matches)
            )
        })
    }.getOrElse { TransportResult.Failure("unreadable_answer") }

    fun authorizationRequest(identity: LocalIdentity, request: OutputRequest): JSONObject = envelope(identity)
        .put("operation_id", request.operationId)
        .put("video_id", request.videoId)
        .put("output", request.output.wire)

    /** Unknown action, unknown screen, missing or wrong field: no permission. */
    fun parseDecision(raw: String): AuthorizationResult = runCatching {
        val json = answer(raw)
        val output = json.getString("output")
        val actionName = json.getString("action")
        val action = RemoteAction.values().first { it.wire == actionName }
        val screenName = json.opt("screen").takeUnless { it == JSONObject.NULL }
        val screen = screenName?.let { name -> RemoteScreen.values().first { it.wire == name } }
        require((action == RemoteAction.SHOW_SCREEN) == (screen != null))
        val validForMs = json.getLong("valid_for_ms")
        require(validForMs in 1..MAX_DECISION_MS)
        val transaction = json.opt("transaction_id").takeUnless { it == JSONObject.NULL }
        require((action == RemoteAction.PROCEED) == (transaction != null))
        AuthorizationResult.Decided(RemoteDecision(
            id(json, "operation_id"), id(json, "video_id"),
            OutputKind.values().first { it.wire == output }, action,
            transaction?.let { id(json, "transaction_id") }, screen,
            (json.opt("reason") as? String)?.takeIf(CODE::matches), validForMs, json.optJSONObject("rights")?.let(::rights)
        ))
    }.getOrElse { AuthorizationResult.NoAnswer("unreadable_answer") }

    fun parseRights(raw: String): ServerRights? = runCatching { rights(answer(raw).getJSONObject("rights")) }.getOrNull()

    private fun rights(value: JSONObject): ServerRights = ServerRights(
        value.getInt("credits_remaining").also { require(it >= 0) },
        value.getInt("credits_reserved").also { require(it >= 0) },
        (value.opt("pass") as? String)?.also { require(it == "express" || it == "pro") },
        (value.opt("pass_expires_at_ms") as? Number)?.toLong(),
        (value.opt("pass_videos_remaining") as? Number)?.toInt()
    )

    private fun envelope(identity: LocalIdentity): JSONObject = JSONObject()
        .put("contract", VERSION)
        .put("installation_id", identity.installationId)
        .put("local_user_id", identity.localUserId)

    private fun answer(raw: String): JSONObject = JSONObject(raw).also { require(it.getString("contract") == VERSION) }
    private fun id(json: JSONObject, name: String): String = json.getString(name).also { require(ID.matches(it)) }
}
