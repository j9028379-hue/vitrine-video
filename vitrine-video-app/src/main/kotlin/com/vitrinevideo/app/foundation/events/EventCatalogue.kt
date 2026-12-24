package com.vitrinevideo.app.foundation.events

enum class EventCategory(val wire: String) {
    JOURNEY("journey"), CREATION("creation"), OUTPUT("output"), RIGHTS("rights"), REMOTE_ATTEMPT("remote_attempt")
}

/** One known event. [syncable] false means it never leaves the phone. */
data class EventDefinition(
    val type: String,
    val category: EventCategory,
    val syncable: Boolean = true,
    val attributes: Set<String> = emptySet()
)

/**
 * The only events and details the app may keep. Merchant answers (name, price, phone number, address),
 * file paths and hardware identifiers have no field here, so they cannot be recorded.
 */
object EventCatalogue {
    val all: List<EventDefinition> = listOf(
        EventDefinition("app.opened", EventCategory.JOURNEY),
        EventDefinition("template.selected", EventCategory.JOURNEY, attributes = setOf("creation_id", "template_id")),
        EventDefinition("scene.accepted", EventCategory.JOURNEY, attributes = setOf("creation_id", "template_id", "scene")),
        EventDefinition("creation.quit", EventCategory.JOURNEY, attributes = setOf("creation_id", "template_id")),
        EventDefinition("creation.restarted", EventCategory.JOURNEY, attributes = setOf("creation_id", "template_id")),
        EventDefinition("render.requested", EventCategory.CREATION, attributes = setOf("creation_id", "template_id")),
        EventDefinition("video.rendered", EventCategory.CREATION, attributes = setOf("creation_id", "template_id")),
        EventDefinition("render.failed", EventCategory.CREATION, attributes = setOf("creation_id", "template_id")),
        EventDefinition("video.save_requested", EventCategory.OUTPUT),
        EventDefinition("video.saved", EventCategory.OUTPUT),
        EventDefinition("video.share_requested", EventCategory.OUTPUT),
        EventDefinition("video.share_target_selected", EventCategory.OUTPUT),
        EventDefinition("output.accepted", EventCategory.OUTPUT),
        EventDefinition("output.operation_failed", EventCategory.OUTPUT),
        EventDefinition("output.blocked", EventCategory.OUTPUT, attributes = setOf("reason", "output", "video_id")),
        // Future server mode only: written by OutputGate, which no screen calls yet.
        EventDefinition("output.authorization_requested", EventCategory.REMOTE_ATTEMPT, attributes = setOf("output", "video_id")),
        EventDefinition("output.authorization_failed", EventCategory.REMOTE_ATTEMPT, attributes = setOf("reason", "output", "video_id")),
        EventDefinition("output.authorized", EventCategory.REMOTE_ATTEMPT, attributes = setOf("output", "video_id", "decision_id")),
        EventDefinition("output.refused", EventCategory.REMOTE_ATTEMPT, attributes = setOf("reason", "output", "video_id", "decision_id")),
        EventDefinition("output.completed", EventCategory.REMOTE_ATTEMPT, attributes = setOf("output", "video_id", "decision_id")),
        EventDefinition("output.not_completed", EventCategory.REMOTE_ATTEMPT, attributes = setOf("output", "video_id", "decision_id")),
        // Simulated credits and Passes: fictitious, so they stay on the phone.
        EventDefinition("test.pass_activated", EventCategory.RIGHTS, syncable = false, attributes = setOf("pass")),
        EventDefinition("test.pass_expired", EventCategory.RIGHTS, syncable = false),
        EventDefinition("test.gift_credits_reset", EventCategory.RIGHTS, syncable = false)
    )
    private val byType = all.associateBy { it.type }

    private val uuid = Regex("[0-9a-fA-F]{8}(-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}")
    private val attributePatterns: Map<String, Regex> = mapOf(
        "creation_id" to uuid,
        "video_id" to uuid,
        "decision_id" to Regex("[A-Za-z0-9_-]{8,80}"),
        "template_id" to Regex("[A-Z][A-Z0-9._-]{1,47}"),
        "scene" to Regex("[1-4]"),
        "output" to Regex("save|share"),
        "pass" to Regex("express|pro"),
        "reason" to Regex("[a-z][a-z_]{1,39}")
    )

    fun definition(type: String): EventDefinition? = byType[type]

    fun check(type: String, attributes: Map<String, String>): EventDefinition {
        val definition = requireNotNull(byType[type]) { "Unknown event type: $type" }
        attributes.forEach { (name, value) ->
            require(name in definition.attributes) { "Attribute '$name' is not allowed on $type" }
            require(attributePatterns.getValue(name).matches(value)) { "Invalid value for attribute '$name'" }
        }
        return definition
    }
}
