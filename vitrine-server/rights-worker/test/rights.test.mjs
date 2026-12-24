import test from "node:test";
import assert from "node:assert/strict";
import fs from "node:fs";
import { DatabaseSync } from "node:sqlite";

import { handle } from "../src/worker.mjs";
import { eventAttributes } from "../src/catalogue.mjs";
import { activatePaidPass, RESERVATION_MS, START_WINDOW_MS } from "../src/rights.mjs";

const read = (path) => fs.readFileSync(new URL(path, import.meta.url), "utf8");
const migration = read("../migrations/0001_rights.sql");
const contract = JSON.parse(read("../../../docs/engineering/server-contract-1.1.0.json"));
const DAY = 24 * 60 * 60 * 1000;

/** Real SQLite behind the D1 calls used by the worker. batch() is one transaction, as on D1. */
function fakeD1() {
  const sqlite = new DatabaseSync(":memory:");
  sqlite.exec("PRAGMA foreign_keys = ON;" + migration);
  const pause = () => new Promise((resolve) => setImmediate(resolve));
  const prepare = (sql) => {
    const make = (values) => ({
      sql, values,
      bind: (...next) => make(next),
      first: async () => { await pause(); return sqlite.prepare(sql).get(...values) ?? null; },
      run: async () => { await pause(); return sqlite.prepare(sql).run(...values); },
    });
    return make([]);
  };
  return {
    sqlite, prepare,
    async batch(statements) {
      await pause();
      sqlite.exec("BEGIN");
      try {
        const results = statements.map((statement) => sqlite.prepare(statement.sql).run(...statement.values));
        sqlite.exec("COMMIT");
        return results;
      } catch (failure) { sqlite.exec("ROLLBACK"); throw failure; }
    },
  };
}

function server({ credits = 3 } = {}) {
  const env = { DB: fakeD1(), WELCOME_CREDITS: String(credits) };
  const clock = { now: 1_800_000_000_000 };
  const call = async (method, path, token, body) => {
    const response = await handle(new Request(`https://rights.invalid${path}`, {
      method, headers: token ? { authorization: `Bearer ${token}` } : {}, body: body && JSON.stringify(body),
    }), env, clock.now);
    return { status: response.status, body: await response.json() };
  };
  return { env, clock, call };
}

async function phone(host) {
  const token = "k".repeat(11) + crypto.randomUUID().replaceAll("-", "");
  const base = { contract: "1.1", installation_id: crypto.randomUUID(), local_user_id: crypto.randomUUID() };
  const register = (secret = token) => host.call("POST", "/v2/installations", secret, { ...base, app_version: "1.0.0" });
  const registered = await register();
  assert.equal(registered.status, 200);
  let sequence = 0;
  const event = (type, operationId = null, attributes = {}, source = "server") => ({
    event_id: crypto.randomUUID(), event_type: type, category: "remote_attempt", sequence: ++sequence, occurred_at_ms: host.clock.now,
    installation_id: base.installation_id, local_user_id: base.local_user_id, app_version: "1.0.0", rights_source: source,
    operation_id: operationId, attributes,
  });
  const send = async (...events) => (await host.call("POST", "/v2/events/batch", token, { ...base, batch_id: crypto.randomUUID(), events })).body.receipts;
  const ask = async (videoId, output = "save", operationId = crypto.randomUUID()) =>
    (await host.call("POST", "/v2/outputs/authorize", token, { ...base, operation_id: operationId, video_id: videoId, output })).body;
  const outcome = (decision, success = true) => event(success ? "output.completed" : "output.not_completed", decision.operation_id,
    { output: decision.output, video_id: decision.video_id, transaction_id: decision.transaction_id });
  const rights = async () => (await host.call("GET", "/v2/rights", token)).body.rights;
  return { token, base, userId: registered.body.user_id, register, event, send, ask, outcome, rights };
}

const chargesOf = (host, user) => host.env.DB.sqlite.prepare("SELECT COUNT(*) n FROM charges WHERE user_id = ?").get(user.userId).n;

test("reserve, then success: the credit is consumed once, resends included", async () => {
  const host = server();
  const user = await phone(host);
  const decision = await user.ask(crypto.randomUUID());
  assert.equal(decision.action, "proceed");
  assert.deepEqual([decision.rights.credits_remaining, decision.rights.credits_reserved], [3, 1]);
  const done = user.outcome(decision);
  const [first] = await user.send(done);
  const [second] = await user.send(done);
  assert.equal(first.status, "processed");
  assert.equal(second.status, "duplicate");
  assert.equal(second.receipt_id, first.receipt_id);
  // Another event for the same transaction changes nothing either.
  await user.send(user.outcome(decision), user.outcome(decision, false));
  assert.deepEqual([(await user.rights()).credits_remaining, (await user.rights()).credits_reserved, chargesOf(host, user)], [2, 0, 1]);
});

test("phone switched off: the credit stays reserved, then is released by itself", async () => {
  const host = server({ credits: 1 });
  const user = await phone(host);
  await user.ask(crypto.randomUUID());
  host.clock.now += RESERVATION_MS - 1;
  assert.equal((await user.ask(crypto.randomUUID())).action, "show_screen");
  host.clock.now += 1;
  assert.deepEqual([(await user.rights()).credits_remaining, (await user.rights()).credits_reserved], [1, 0]);
  assert.equal((await user.ask(crypto.randomUUID())).action, "proceed");
});

test("the same video can be tried again during the reservation, without a second credit", async () => {
  const host = server({ credits: 1 });
  const user = await phone(host);
  const video = crypto.randomUUID();
  const first = await user.ask(video);
  const retry = await user.ask(video);
  assert.equal(retry.action, "proceed");
  assert.notEqual(retry.transaction_id, first.transaction_id);
  assert.equal(retry.rights.credits_reserved, 1);
  await user.send(user.outcome(retry), user.outcome(first));
  assert.equal(chargesOf(host, user), 1);
  assert.equal((await user.ask(video, "share")).action, "proceed");
  assert.equal((await user.ask(crypto.randomUUID())).screen, "subscription");
});

test("late success is charged once when the credit is still free", async () => {
  const host = server({ credits: 1 });
  const user = await phone(host);
  const decision = await user.ask(crypto.randomUUID());
  host.clock.now += 3 * DAY;
  await user.send(user.outcome(decision));
  assert.equal(chargesOf(host, user), 1);
  assert.equal((await user.rights()).credits_remaining, 0);
});

test("late success never takes a credit reserved or used by another video", async () => {
  for (const finishOther of [false, true]) {
    const host = server({ credits: 1 });
    const user = await phone(host);
    const late = await user.ask(crypto.randomUUID());
    host.clock.now += RESERVATION_MS;
    const other = await user.ask(crypto.randomUUID());
    assert.equal(other.action, "proceed");
    if (finishOther) await user.send(user.outcome(other));
    assert.equal((await user.send(user.outcome(late)))[0].status, "processed");
    if (!finishOther) await user.send(user.outcome(other));
    const rows = host.env.DB.sqlite.prepare("SELECT transaction_id FROM charges").all();
    assert.deepEqual(rows.map((row) => row.transaction_id), [other.transaction_id]);
    assert.equal((await user.rights()).credits_remaining, 0);
    assert.equal(host.env.DB.sqlite.prepare("SELECT charge_result r FROM operations WHERE transaction_id = ?").get(late.transaction_id).r, "late_not_charged");
  }
});

test("failure releases the credit immediately, and the first outcome wins", async () => {
  const host = server({ credits: 1 });
  const user = await phone(host);
  const decision = await user.ask(crypto.randomUUID());
  await user.send(user.outcome(decision, false));
  await user.send(user.outcome(decision, true));
  assert.deepEqual([(await user.rights()).credits_remaining, (await user.rights()).credits_reserved, chargesOf(host, user)], [1, 0, 0]);
  assert.equal((await user.ask(decision.video_id, "save", decision.operation_id)).reason, "operation_finished");
});

test("lost reply: the same operation keeps the same transaction, even after expiry", async () => {
  const host = server({ credits: 1 });
  const user = await phone(host);
  const first = await user.ask(crypto.randomUUID());
  const again = await user.ask(first.video_id, "save", first.operation_id);
  host.clock.now += RESERVATION_MS;
  const later = await user.ask(first.video_id, "save", first.operation_id);
  assert.deepEqual([again.transaction_id, later.transaction_id], [first.transaction_id, first.transaction_id]);
  assert.equal(later.rights.credits_reserved, 1);
  const stolen = await host.call("POST", "/v2/outputs/authorize", user.token, { ...user.base, operation_id: first.operation_id, video_id: crypto.randomUUID(), output: "save" });
  assert.equal(stolen.status, 409);
});

test("twenty simultaneous requests cannot share the last credits", async () => {
  const host = server();
  const user = await phone(host);
  const decisions = await Promise.all(Array.from({ length: 20 }, () => user.ask(crypto.randomUUID())));
  const accepted = decisions.filter((decision) => decision.action === "proceed");
  assert.equal(accepted.length, 3);
  const done = user.outcome(accepted[0]);
  const receipts = (await Promise.all(Array.from({ length: 10 }, () => user.send(done)))).flat();
  assert.equal(receipts.filter((receipt) => receipt.status === "processed").length, 1);
  assert.equal(new Set(receipts.map((receipt) => receipt.receipt_id)).size, 1);
  assert.equal(chargesOf(host, user), 1);
});

test("a new installation starts from zero and cannot reach the old rights", async () => {
  const host = server({ credits: 0 });
  const old = await phone(host);
  await activatePaidPass(host.env.DB, { userId: old.userId, kind: "pro", paymentReference: "payment-1", now: host.clock.now });
  const fresh = await phone(host);
  assert.notEqual(fresh.userId, old.userId);
  assert.deepEqual([(await old.rights()).pass, (await fresh.rights()).pass], ["pro", null]);
  assert.equal((await old.register()).body.user_id, old.userId);
  assert.equal((await old.register("x".repeat(43))).status, 409);
  const decision = await old.ask(crypto.randomUUID());
  const theft = fresh.event("output.completed", decision.operation_id, { output: "save", video_id: decision.video_id, transaction_id: decision.transaction_id });
  assert.equal((await fresh.send(theft))[0].reason, "unknown_transaction");
  const wrongOwner = await host.call("POST", "/v2/outputs/authorize", fresh.token, { ...old.base, operation_id: crypto.randomUUID(), video_id: crypto.randomUUID(), output: "save" });
  assert.equal(wrongOwner.status, 401);
});

test("registering again never grants the welcome credits twice", async () => {
  const host = server();
  const user = await phone(host);
  await Promise.all([user.register(), user.register()]);
  host.clock.now += DAY;
  await user.register();
  assert.equal((await user.rights()).credits_remaining, 3);
});

test("Pass Express covers six videos, Pro has no limit, and credits come after", async () => {
  const host = server({ credits: 1 });
  const user = await phone(host);
  const buy = (kind, reference) => activatePaidPass(host.env.DB, { userId: user.userId, kind, paymentReference: reference, now: host.clock.now });
  assert.equal(await buy("express", "payment-1"), await buy("express", "payment-1"));
  for (let index = 0; index < 7; index++) await user.send(user.outcome(await user.ask(crypto.randomUUID())));
  assert.deepEqual([(await user.rights()).pass_videos_remaining, (await user.rights()).credits_remaining], [0, 0]);
  assert.equal((await user.ask(crypto.randomUUID())).screen, "subscription");
  host.clock.now += DAY;
  assert.equal((await user.ask(crypto.randomUUID())).screen, "pass_ended");
  await buy("pro", "payment-2");
  const inTime = await user.ask(crypto.randomUUID());
  for (let index = 0; index < 10; index++) await user.send(user.outcome(await user.ask(crypto.randomUUID())));
  // Authorised during the Pass, confirmed after its end: still covered.
  host.clock.now += 30 * DAY;
  await user.send(user.outcome(inTime));
  assert.equal(chargesOf(host, user), 18);
});

test("fictitious credits, unknown events and private details never get in", async () => {
  const host = server();
  const user = await phone(host);
  const decision = await user.ask(crypto.randomUUID());
  const simulated = { ...user.outcome(decision), rights_source: "local_test" };
  const changed = { ...simulated, sequence: 999 };
  const receipts = await user.send(simulated, changed, user.event("test.pass_activated"), user.event("app.opened", null, { phone: "0197000000" }),
    { ...user.event("app.opened"), shop: "Awa Mode" }, user.event("constructor"));
  assert.deepEqual(receipts.map((receipt) => receipt.reason ?? receipt.status),
    ["processed", "event_conflict", "unknown_event", "invalid_attribute", "unknown_field", "unknown_event"]);
  assert.equal(chargesOf(host, user), 0);
});

test("event and effect are written together or not at all", async () => {
  const host = server();
  const user = await phone(host);
  const done = user.outcome(await user.ask(crypto.randomUUID()));
  host.env.DB.sqlite.exec("CREATE TRIGGER broken BEFORE INSERT ON charges BEGIN SELECT RAISE(ABORT, 'broken'); END");
  assert.equal((await user.send(done))[0].status, "received");
  assert.equal(host.env.DB.sqlite.prepare("SELECT COUNT(*) n FROM events").get().n, 0);
  host.env.DB.sqlite.exec("DROP TRIGGER broken");
  assert.equal((await user.send(done))[0].status, "processed");
  assert.equal(chargesOf(host, user), 1);
});

test("without a valid secret, or with a bad request, nothing is decided", async () => {
  const host = server();
  const user = await phone(host);
  const good = { ...user.base, operation_id: crypto.randomUUID(), video_id: crypto.randomUUID(), output: "save" };
  const status = async (token, body) => (await host.call("POST", "/v2/outputs/authorize", token, body)).status;
  assert.equal(await status(null, good), 401);
  assert.equal(await status("z".repeat(43), good), 401);
  assert.equal(await status(user.token, { ...good, contract: "9" }), 400);
  assert.equal(await status(user.token, { ...good, output: "delete" }), 400);
  assert.equal(await status(user.token, { ...good, padding: "x".repeat(300_000) }), 413);
  host.env.DB.sqlite.prepare("UPDATE installations SET status = 'blocked'").run();
  assert.equal(await status(user.token, good), 403);
  host.env.DB.sqlite.exec("PRAGMA foreign_keys = OFF; DROP TABLE installations");
  assert.equal(await status(user.token, good), 500);
});

test("random order of requests, outcomes, repeats and delays never overspends", async () => {
  let seed = 20261223;
  const random = (limit) => { seed = (seed * 1103515245 + 12345) % 2147483648; return Math.floor((seed / 2147483648) * limit); };
  for (let round = 0; round < 40; round++) {
    const host = server({ credits: 1 + random(4) });
    const granted = Number(host.env.WELCOME_CREDITS);
    const user = await phone(host);
    const videos = Array.from({ length: 6 }, () => crypto.randomUUID());
    const decisions = [];
    const events = [];
    for (let step = 0; step < 60; step++) {
      const action = random(5);
      if (action <= 1) {
        // Sometimes the reply was lost: the phone repeats an earlier operation.
        const earlier = decisions.length && random(3) === 0 ? decisions[random(decisions.length)] : null;
        const decision = earlier ? await user.ask(earlier.video_id, earlier.output, earlier.operation_id)
          : await user.ask(videos[random(videos.length)], random(2) ? "save" : "share");
        if (decision.action === "proceed") decisions.push(decision);
      } else if (action === 2 && decisions.length) {
        const event = user.outcome(decisions[random(decisions.length)], random(4) > 0);
        events.push(event);
        await user.send(event);
      } else if (action === 3 && events.length) await user.send(events[random(events.length)]);
      else host.clock.now += random(RESERVATION_MS);
      const rights = await user.rights();
      assert.ok(rights.credits_remaining >= rights.credits_reserved, "a reservation is always covered");
      assert.equal(granted - rights.credits_remaining, chargesOf(host, user));
      const uncovered = host.env.DB.sqlite.prepare(`SELECT COUNT(*) n FROM operations WHERE state = 'completed' AND charge_result = 'late_not_charged'
        AND settled_at_ms < expires_at_ms`).get().n;
      assert.equal(uncovered, 0, "a success confirmed in time is always charged or already paid");
    }
  }
});

test("server, phone and document speak the same language", async () => {
  const sent = Object.entries(contract.events).filter(([, row]) => row.sent);
  assert.deepEqual(Object.keys(eventAttributes).sort(), sent.map(([type]) => type).sort());
  for (const [type, row] of sent) assert.deepEqual([...eventAttributes[type]].sort(), [...row.attributes].sort(), type);
  const { register_installation: registration, send_events: events, authorize_output: authorization, read_rights: rights } = contract.endpoints;
  assert.equal(authorization.reservation_ms, RESERVATION_MS);
  const host = server();
  const token = "s".repeat(43);
  const keys = (value) => Object.keys(value).sort();
  const registered = await host.call("POST", registration.path, token, registration.request);
  assert.deepEqual(keys(registered.body), keys(registration.response));
  const received = await host.call("POST", events.path, token, events.request);
  assert.deepEqual(keys(received.body), keys(events.response));
  assert.deepEqual(keys(received.body.receipts[0]), keys(events.response.receipts[0]));
  const decided = await host.call("POST", authorization.path, token, authorization.request);
  assert.deepEqual(keys(decided.body), keys(authorization.responses.allowed));
  assert.deepEqual(decided.body.rights, authorization.responses.allowed.rights);
  assert.equal(decided.body.valid_for_ms, START_WINDOW_MS);
  assert.deepEqual(keys((await host.call(rights.method, rights.path, token)).body.rights), keys(rights.response.rights));
});
