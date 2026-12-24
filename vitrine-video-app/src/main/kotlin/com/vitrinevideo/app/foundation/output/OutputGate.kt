package com.vitrinevideo.app.foundation.output

import com.vitrinevideo.app.foundation.connectivity.ConnectivityProbe
import com.vitrinevideo.app.foundation.events.LocalEventLog
import com.vitrinevideo.app.foundation.events.RightsSource
import com.vitrinevideo.app.foundation.rights.OutputKind
import com.vitrinevideo.app.foundation.rights.RemoteAction
import com.vitrinevideo.app.foundation.rights.RemoteDecision
import com.vitrinevideo.app.foundation.rights.RemoteScreen
import java.util.UUID

data class OutputRequest(val operationId: String, val videoId: String, val output: OutputKind)

sealed interface AuthorizationResult {
    data class Decided(val decision: RemoteDecision) : AuthorizationResult
    /** No usable answer: cut network, server error or unreadable reply. Never a permission. */
    data class NoAnswer(val code: String) : AuthorizationResult
}

/** Future server call. No implementation exists yet. Blocking; called off the main thread. */
fun interface OutputAuthorizer {
    fun authorize(request: OutputRequest): AuthorizationResult
}

enum class OutputMessage(val fr: String, val en: String) {
    INTERNET_NEEDED(
        "Il faut Internet pour enregistrer ou partager ta vidéo. Ta vidéo est gardée et aucun crédit n’a été utilisé. Active ta connexion, puis appuie de nouveau.",
        "You need the Internet to save or share your video. Your video is kept and no credit was used. Turn on your connection, then tap again."
    ),
    // No "no credit used" here: the reply may have been lost after the server reserved the credit.
    TRY_AGAIN(
        "La vérification n’a pas abouti. Ta vidéo est gardée. Réessaie dans un instant.",
        "We could not finish checking. Your video is kept. Try again in a moment."
    )
}

sealed interface GateResult {
    /** The only result that lets a copy or the share sheet start, through [OutputGate.start]. */
    data class Authorized(val decision: RemoteDecision, internal val startBeforeMs: Long) : GateResult
    data class ShowScreen(val screen: RemoteScreen) : GateResult
    /** Nothing was started and nothing will start later by itself. */
    data class Stopped(val message: OutputMessage) : GateResult
    object AlreadyRunning : GateResult
    object NotConfigured : GateResult
}

/**
 * Production rule for Save and Share, NOT wired to the screens: the prototype keeps its local rule.
 * Every [GateResult.Authorized] must end with [start] returning false, or with [finish].
 * One tap gives one answer. A tap stopped by the network is recorded as a fact but never replayed.
 */
class OutputGate(
    private val connectivity: ConnectivityProbe,
    private val authorizer: OutputAuthorizer?,
    private val log: LocalEventLog,
    private val elapsedMs: () -> Long
) {
    private data class Key(val videoId: String, val output: OutputKind)
    /** Same operation after a lost reply, so the server recognises the retry. */
    private val unanswered = HashMap<Key, String>()
    private val busy = HashSet<Key>()
    private val started = HashSet<String>()

    fun request(videoId: String, output: OutputKind): GateResult {
        val server = authorizer ?: return GateResult.NotConfigured
        val key = Key(videoId, output)
        if (!synchronized(this) { busy.add(key) }) return GateResult.AlreadyRunning
        var authorized = false
        try {
            val details = mapOf("output" to output.wire, "video_id" to videoId)
            if (!connectivity.isOnline()) {
                log.record("output.blocked", attributes = details + ("reason" to "offline"), rightsSource = RightsSource.SERVER)
                return GateResult.Stopped(OutputMessage.INTERNET_NEEDED)
            }
            val operationId = synchronized(this) { unanswered.getOrPut(key) { UUID.randomUUID().toString() } }
            log.record("output.authorization_requested", operationId, details, RightsSource.SERVER)
            val askedAt = elapsedMs()
            val result = try {
                server.authorize(OutputRequest(operationId, videoId, output))
            } catch (failure: Exception) {
                AuthorizationResult.NoAnswer("transport_exception")
            }
            val decision = (result as? AuthorizationResult.Decided)?.decision
            if (decision == null || decision.operationId != operationId || decision.videoId != videoId ||
                decision.output != output ||
                (decision.action == RemoteAction.PROCEED && decision.transactionId == null) || elapsedMs() - askedAt >= decision.validForMs) {
                val code = if (decision != null) "decision_mismatch" else "no_answer"
                log.record("output.authorization_failed", operationId, details + ("reason" to code), RightsSource.SERVER, dedupeKey = null)
                return GateResult.Stopped(OutputMessage.TRY_AGAIN)
            }
            if (decision.action == RemoteAction.PROCEED) {
                log.record("output.authorized", operationId, details + ("transaction_id" to requireNotNull(decision.transactionId)), RightsSource.SERVER)
                authorized = true
                return GateResult.Authorized(decision, askedAt + decision.validForMs)
            }
            synchronized(this) { unanswered.remove(key) }
            log.record("output.refused", operationId, details + ("reason" to (decision.reason ?: "unspecified")), RightsSource.SERVER)
            return if (decision.action == RemoteAction.SHOW_SCREEN) GateResult.ShowScreen(requireNotNull(decision.screen))
            else GateResult.Stopped(OutputMessage.TRY_AGAIN)
        } finally {
            if (!authorized) synchronized(this) { busy.remove(key) }
        }
    }

    /** Call immediately before the real copy or share sheet. True once per decision, false when it is too old. */
    @Synchronized
    fun start(permission: GateResult.Authorized): Boolean {
        val decision = permission.decision
        val key = Key(decision.videoId, decision.output)
        if (key !in busy || unanswered[key] != decision.operationId || decision.operationId in started) return false
        if (elapsedMs() >= permission.startBeforeMs) {
            busy.remove(key)
            return false
        }
        started += decision.operationId
        return true
    }

    /**
     * Real outcome on the phone, then call EventSyncer at once. The server consumes or releases the reserved
     * credit from this event. If it never arrives, the reservation expires and the credit is released.
     */
    fun finish(permission: GateResult.Authorized, success: Boolean) {
        val decision = permission.decision
        val key = Key(decision.videoId, decision.output)
        val wasStarted = synchronized(this) { decision.operationId in started }
        require(wasStarted || !success) { "An output that never started cannot be completed" }
        // Recorded first: if the disk write fails, the caller can call finish again.
        log.record(
            if (success) "output.completed" else "output.not_completed", decision.operationId,
            mapOf("output" to decision.output.wire, "video_id" to decision.videoId, "transaction_id" to requireNotNull(decision.transactionId)),
            RightsSource.SERVER
        )
        synchronized(this) {
            if (unanswered[key] == decision.operationId) {
                unanswered.remove(key)
                busy.remove(key)
            }
            started.remove(decision.operationId)
        }
    }
}
