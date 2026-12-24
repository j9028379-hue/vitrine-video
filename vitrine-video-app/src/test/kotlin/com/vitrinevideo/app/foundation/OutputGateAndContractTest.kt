package com.vitrinevideo.app.foundation

import com.vitrinevideo.app.foundation.cloud.CloudContract
import com.vitrinevideo.app.foundation.events.EventCatalogue
import com.vitrinevideo.app.foundation.events.LocalEventLog
import com.vitrinevideo.app.foundation.cloud.PurchaseContract
import com.vitrinevideo.app.foundation.cloud.PurchaseStep
import com.vitrinevideo.app.foundation.identity.DeviceMark
import com.vitrinevideo.app.foundation.identity.LocalIdentity
import com.vitrinevideo.app.foundation.output.AuthorizationResult
import com.vitrinevideo.app.foundation.output.GateResult
import com.vitrinevideo.app.foundation.output.OutputAuthorizer
import com.vitrinevideo.app.foundation.output.OutputGate
import com.vitrinevideo.app.foundation.output.OutputMessage
import com.vitrinevideo.app.foundation.output.OutputRequest
import com.vitrinevideo.app.foundation.rights.OutputKind
import com.vitrinevideo.app.foundation.rights.RemoteAction
import com.vitrinevideo.app.foundation.rights.RemoteDecision
import com.vitrinevideo.app.foundation.rights.RemoteScreen
import com.vitrinevideo.app.foundation.sync.ReceiptStatus
import com.vitrinevideo.app.foundation.sync.SyncBatch
import com.vitrinevideo.app.foundation.sync.TransportResult
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

/** Future server rule for Save and Share, checked without any server. */
class OutputGateAndContractTest {
    private val identity = LocalIdentity("11111111-1111-4111-8111-111111111111", "22222222-2222-4222-8222-222222222222", 1L)
    private val video = "66666666-6666-4666-8666-666666666666"
    private val log = LocalEventLog(Files.createTempDirectory("gate-").toFile(), { identity }, "1.0.0")
    private val contract = listOf(File("docs"), File("../docs")).first { it.isDirectory }
        .resolve("engineering/server-contract-1.2.0.json").let { JSONObject(it.readText()) }
    private val asked = mutableListOf<OutputRequest>()
    private var online = true
    private var elapsed = 0L

    private fun decision(request: OutputRequest, action: RemoteAction = RemoteAction.PROCEED, screen: RemoteScreen? = null) =
        AuthorizationResult.Decided(RemoteDecision(request.operationId, request.videoId, request.output, action,
            if (action == RemoteAction.PROCEED) "transaction-${asked.size}" else null, screen, null, 60_000L, null))
    private fun gate(answer: (OutputRequest) -> AuthorizationResult) =
        OutputGate({ online }, OutputAuthorizer { asked += it; answer(it) }, log) { elapsed }
    private fun types() = log.all().map { it.event.type }
    private fun JSONObject.fields(): Set<String> = keys().asSequence().toSet()
    private fun JSONArray.texts(): List<String> = (0 until length()).map { getString(it) }
    private fun example(name: String): JSONObject = contract.getJSONObject("endpoints").getJSONObject("authorize_output")
        .getJSONObject("responses").getJSONObject(name)

    @Test
    fun withoutInternetNothingIsAskedStartedOrQueued() {
        online = false
        val gate = gate { decision(it) }
        assertEquals(GateResult.Stopped(OutputMessage.INTERNET_NEEDED), gate.request(video, OutputKind.SAVE))
        assertTrue(asked.isEmpty())
        assertEquals(listOf("output.blocked"), types())
        // Internet comes back: nothing starts until the merchant taps again.
        online = true
        assertTrue(asked.isEmpty())
        assertTrue(gate.request(video, OutputKind.SAVE) is GateResult.Authorized)
    }

    @Test
    fun withoutServerThereIsNeverAPermission() {
        assertEquals(GateResult.NotConfigured, OutputGate({ true }, null, log) { elapsed }.request(video, OutputKind.SHARE))
        assertTrue(log.all().isEmpty())
    }

    @Test
    fun permissionServesOnceAndTheOutcomeIsRecorded() {
        val gate = gate { decision(it) }
        val permission = gate.request(video, OutputKind.SAVE) as GateResult.Authorized
        assertEquals(GateResult.AlreadyRunning, gate.request(video, OutputKind.SAVE))
        assertTrue(runCatching { gate.finish(permission, success = true) }.isFailure)
        assertTrue(gate.start(permission))
        assertFalse(gate.start(permission))
        gate.finish(permission, success = true)
        gate.finish(permission, success = false)
        assertFalse(gate.start(permission))
        assertEquals(1, asked.size)
        assertEquals(1, types().count { it == "output.completed" })
        assertTrue(gate.request(video, OutputKind.SAVE) is GateResult.Authorized)
        assertNotEquals(asked[0].operationId, asked[1].operationId)
    }

    @Test
    fun lostReplyKeepsTheSameOperation() {
        var cut = true
        val gate = gate { if (cut) error("connection cut") else decision(it) }
        assertEquals(GateResult.Stopped(OutputMessage.TRY_AGAIN), gate.request(video, OutputKind.SHARE))
        cut = false
        assertTrue(gate.request(video, OutputKind.SHARE) is GateResult.Authorized)
        assertEquals(asked[0].operationId, asked[1].operationId)
    }

    @Test
    fun oldOrForeignDecisionStartsNothing() {
        val gate = gate { decision(it) }
        val permission = gate.request(video, OutputKind.SAVE) as GateResult.Authorized
        elapsed += 60_000L
        assertFalse(gate.start(permission))
        val foreign = gate { decision(it.copy(videoId = identity.installationId)) }
        assertEquals(GateResult.Stopped(OutputMessage.TRY_AGAIN), foreign.request(video, OutputKind.SAVE))
        assertFalse("output.completed" in types())
    }

    @Test
    fun refusalOpensAKnownScreen() {
        val gate = gate { decision(it, RemoteAction.SHOW_SCREEN, RemoteScreen.SUBSCRIPTION) }
        assertEquals(GateResult.ShowScreen(RemoteScreen.SUBSCRIPTION), gate.request(video, OutputKind.SAVE))
        assertTrue("output.refused" in types())
    }

    @Test
    fun documentedAnswersAreUnderstood() {
        val allowed = (CloudContract.parseDecision(example("allowed").toString()) as AuthorizationResult.Decided).decision
        assertEquals(RemoteAction.PROCEED, allowed.action)
        assertEquals(3, allowed.rights?.creditsRemaining)
        assertEquals(1, allowed.rights?.creditsReserved)
        assertNotNull(allowed.transactionId)
        assertEquals(RemoteScreen.SUBSCRIPTION,
            (CloudContract.parseDecision(example("no_rights").toString()) as AuthorizationResult.Decided).decision.screen)
        assertEquals(RemoteScreen.PASS_ENDED,
            (CloudContract.parseDecision(example("pass_ended").toString()) as AuthorizationResult.Decided).decision.screen)
        assertEquals(RemoteAction.RETRY_LATER,
            (CloudContract.parseDecision(example("later").toString()) as AuthorizationResult.Decided).decision.action)
        val endpoint = contract.getJSONObject("endpoints").getJSONObject("authorize_output")
        assertEquals(RemoteAction.values().map { it.wire }, endpoint.getJSONArray("known_actions").texts())
        assertEquals(RemoteScreen.values().map { it.wire }, endpoint.getJSONArray("known_screens").texts())
    }

    @Test
    fun unknownOrDangerousAnswerIsNeverAPermission() {
        fun refused(change: JSONObject.() -> Unit) = assertTrue(
            CloudContract.parseDecision(JSONObject(example("allowed").toString()).apply(change).toString()) is AuthorizationResult.NoAnswer)
        refused { put("action", "run_script") }
        refused { put("action", "show_screen").put("screen", "https://example.com") }
        refused { put("action", "show_screen") }
        refused { put("screen", "unknown") }
        refused { put("valid_for_ms", 0) }
        refused { put("valid_for_ms", CloudContract.MAX_DECISION_MS + 1) }
        refused { put("contract", "9.0") }
        refused { remove("transaction_id") }
        refused { put("action", "retry_later") }
        assertTrue(CloudContract.parseDecision("<html>error</html>") is AuthorizationResult.NoAnswer)
    }

    @Test
    fun requestsAndReceiptsMatchTheDocument() {
        val endpoints = contract.getJSONObject("endpoints")
        val events = endpoints.getJSONObject("send_events")
        val event = log.record("app.opened")
        val sent = CloudContract.eventsRequest(identity, SyncBatch("33333333-3333-4333-8333-333333333333", listOf(event)))
        val documented = events.getJSONObject("request")
        assertEquals(documented.fields(), sent.fields())
        assertEquals(documented.getJSONArray("events").getJSONObject(0).fields(), sent.getJSONArray("events").getJSONObject(0).fields())
        assertEquals(CloudContract.EVENTS_PATH, events.getString("path"))
        val answer = CloudContract.parseEventsAnswer(events.getJSONObject("response").toString()) as TransportResult.Answer
        assertEquals(ReceiptStatus.PROCESSED, answer.receipts.single().status)
        assertTrue(CloudContract.parseEventsAnswer("{}") is TransportResult.Failure)
        val authorize = endpoints.getJSONObject("authorize_output")
        assertEquals(authorize.getJSONObject("request").fields(),
            CloudContract.authorizationRequest(identity, OutputRequest("55555555-5555-4555-8555-555555555555", video, OutputKind.SAVE)).fields())
        assertEquals(CloudContract.AUTHORIZE_PATH, authorize.getString("path"))
        val register = endpoints.getJSONObject("register_installation")
        assertEquals(CloudContract.REGISTER_PATH, register.getString("path"))
        assertEquals(register.getJSONObject("request").fields(), CloudContract.registrationRequest(identity, "1.0.0", DeviceMark.of("a1b2c3d4e5f60718")).fields())
        assertNotNull(CloudContract.parseRegistration(register.getJSONObject("response").toString(), identity))
        assertNull(CloudContract.parseRegistration(register.getJSONObject("response").toString(), identity.copy(installationId = video)))
        val rights = endpoints.getJSONObject("read_rights")
        assertEquals(CloudContract.RIGHTS_PATH, rights.getString("path"))
        assertEquals(3, CloudContract.parseRights(rights.getJSONObject("response").toString())?.creditsRemaining)
        val catalogue = contract.getJSONObject("events")
        assertEquals(EventCatalogue.all.map { it.type }.toSet(), catalogue.fields())
        EventCatalogue.all.forEach { known ->
            val row = catalogue.getJSONObject(known.type)
            assertEquals(known.syncable, row.getBoolean("sent"))
            assertEquals(known.attributes, row.getJSONArray("attributes").texts().toSet())
        }
        val local = log.record("test.pass_expired")
        assertTrue(runCatching { CloudContract.eventsRequest(identity, SyncBatch("batch-0001", listOf(local))) }.isFailure)
    }

    @Test
    fun phoneMarkIsStableHashedAndAbsentOnFaultyPhones() {
        val mark = DeviceMark.of("a1b2c3d4e5f60718")
        assertEquals(mark, DeviceMark.of("A1B2C3D4E5F60718"))
        assertTrue(Regex("[0-9a-f]{64}").matches(requireNotNull(mark)))
        assertNotEquals(mark, DeviceMark.of("a1b2c3d4e5f60719"))
        listOf(null, "", "   ", "9774d56d682e549c").forEach { assertNull(DeviceMark.of(it)) }
    }

    @Test
    fun purchaseStepsMatchTheDocumentAndUnknownOnesAreRefused() {
        val purchase = contract.getJSONObject("purchase")
        assertEquals(PurchaseStep.values().map { it.wire }, purchase.getJSONArray("known_steps").texts())
        assertEquals(PurchaseContract.MERCHANT_FIELDS, purchase.getJSONArray("merchant_fields").texts().toSet())
        val examples = purchase.getJSONArray("examples")
        val replies = (0 until examples.length()).map { examples.getJSONObject(it).getJSONObject("response") }
        replies.forEach { assertEquals(it.getString("step"), PurchaseContract.parse(it.toString())?.step?.wire) }
        val offer = replies.first { it.getString("step") == "payment_methods" }
        assertEquals(2400L, PurchaseContract.parse(offer.toString())?.quote?.amountDue)
        fun refused(from: JSONObject, change: JSONObject.() -> Unit) =
            assertNull(PurchaseContract.parse(JSONObject(from.toString()).apply(change).toString()))
        refused(offer) { put("step", "open_link") }
        refused(offer) { put("methods", JSONArray()) }
        refused(offer) { getJSONObject("quote").put("amount_due", 1) }
        refused(offer) { getJSONArray("methods").getJSONObject(0).put("fields", JSONArray().put("card")) }
        // A success is never shown while the payment is still pending.
        refused(replies.last()) { put("step", "payment_succeeded") }
    }
}
