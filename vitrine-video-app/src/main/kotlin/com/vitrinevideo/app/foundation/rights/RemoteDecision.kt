package com.vitrinevideo.app.foundation.rights

/** What the server may ask. Anything else is refused: the server never sends code, HTML or a link to run. */
enum class RemoteAction(val wire: String) { PROCEED("proceed"), SHOW_SCREEN("show_screen"), RETRY_LATER("retry_later") }

/** Screens that already exist in the app. [webStatus] is the status the V17 bridge already understands. */
enum class RemoteScreen(val wire: String, val webStatus: String) {
    SUBSCRIPTION("subscription", "no_credit"),
    PASS_ENDED("pass_ended", "paid_pass_expired")
}

enum class OutputKind(val wire: String) { SAVE("save"), SHARE("share") }

/** Rights as told by the server, for display only. The app never computes them in server mode. */
data class ServerRights(
    /** Not consumed yet, reserved ones included. */
    val creditsRemaining: Int,
    val creditsReserved: Int,
    val pass: String?,
    val passExpiresAtMs: Long?,
    /** Null when the Pass has no limit, or without a Pass. */
    val passVideosRemaining: Int?
)

data class RemoteDecision(
    val operationId: String,
    val videoId: String,
    val output: OutputKind,
    val action: RemoteAction,
    /** Reservation made by the server. Present only with [RemoteAction.PROCEED]. */
    val transactionId: String?,
    val screen: RemoteScreen?,
    val reason: String?,
    /** Counted on the phone from the moment of the request, so a wrong phone date changes nothing. */
    val validForMs: Long,
    val rights: ServerRights?
)
