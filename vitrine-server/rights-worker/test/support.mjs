import assert from "node:assert/strict";
import fs from "node:fs";
import { DatabaseSync } from "node:sqlite";

import { handle } from "../src/worker.mjs";

const read = (path) => fs.readFileSync(new URL(path, import.meta.url), "utf8");
const migrations = read("../migrations/0001_rights.sql") + read("../migrations/0002_commerce.sql") + read("../migrations/0003_support.sql");
export const contract = JSON.parse(read("../../../docs/engineering/server-contract-1.2.0.json"));
export const DAY = 24 * 60 * 60 * 1000;
export const newMark = () => (crypto.randomUUID() + crypto.randomUUID()).replaceAll("-", "");

/** Real SQLite behind the D1 calls used by the worker. batch() is one transaction, as on D1. */
function localD1() {
  const sqlite = new DatabaseSync(":memory:");
  sqlite.exec("PRAGMA foreign_keys = ON;" + migrations);
  const pause = () => new Promise((resolve) => setImmediate(resolve));
  const prepare = (sql) => {
    const make = (values) => ({
      sql, values,
      bind: (...next) => make(next),
      first: async () => { await pause(); return sqlite.prepare(sql).get(...values) ?? null; },
      all: async () => { await pause(); return { results: sqlite.prepare(sql).all(...values) }; },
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

export function server({ credits = 3, providers } = {}) {
  const env = { DB: localD1(), WELCOME_CREDITS: String(credits) };
  const clock = { now: 1_800_000_000_000 };
  const call = async (method, path, token, body) => {
    const response = await handle(new Request(`https://rights.invalid${path}`, {
      method, headers: token ? { authorization: `Bearer ${token}` } : {}, body: body && JSON.stringify(body),
    }), env, clock.now, providers);
    return { status: response.status, body: await response.json() };
  };
  return { env, clock, call, providers };
}

export async function phone(host, deviceMark = newMark()) {
  const token = "k".repeat(11) + crypto.randomUUID().replaceAll("-", "");
  const base = { contract: "1.2", installation_id: crypto.randomUUID(), local_user_id: crypto.randomUUID() };
  const register = (secret = token) => host.call("POST", "/v2/installations", secret, { ...base, app_version: "1.0.0", device_mark: deviceMark });
  const registered = await register();
  assert.equal(registered.status, 200);
  let sequence = 0;
  const buy = async (path, body) => host.call("POST", `/v2/checkouts/${path}`, token, { ...base, ...body });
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
  return { token, base, buy, deviceMark, userId: registered.body.user_id, freeOffer: registered.body.free_offer, register, event, send, ask, outcome, rights };
}

/** A paid Pass as the payment code writes it. The payment itself is tested in checkout.test.mjs. */
export function givePass(host, user, kind, reference) {
  const now = host.clock.now;
  host.env.DB.sqlite.prepare("INSERT INTO passes VALUES (?, ?, ?, ?, ?, ?, ?) ON CONFLICT DO NOTHING")
    .run(crypto.randomUUID(), user.userId, kind, kind === "express" ? 6 : null, now, now + (kind === "express" ? 1 : 30) * DAY, reference);
}
