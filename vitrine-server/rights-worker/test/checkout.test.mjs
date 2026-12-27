import test from "node:test";
import assert from "node:assert/strict";

import { STEPS } from "../src/checkout.mjs";
import { correctPartner } from "../src/partners.mjs";
import { followUpPayments, PAYMENT_WAIT_MS } from "../src/payments.mjs";
import { providers as installed } from "../src/providers.mjs";
import { contract, DAY, newMark, phone, server } from "./support.mjs";

/** Scripted provider, for these tests only. "book" is what the provider really knows. */
function scriptedProvider() {
  const book = new Map();
  const provider = {
    book, created: [], asked: 0, sendMode: "ok", fetchDown: false, methodsDown: false,
    listMethods: async ({ country }) => {
      if (provider.methodsDown) throw new Error("down");
      return country === "BJ" ? [{ code: "mobile", label: "Mobile Money", fields: ["phone"] }, { code: "otp_wallet", label: "Portefeuille", fields: ["phone", "otp"] }] : [];
    },
    createPayment: async (request) => {
      if (provider.sendMode === "refused") return { state: "failed", reason: "insufficient_funds" };
      provider.created.push(request);
      book.set(request.paymentId, { state: "pending", paymentId: request.paymentId, providerReference: `ref-${book.size + 1}`, amount: request.amount, currency: request.currency });
      if (provider.sendMode === "lost") throw new Error("timeout");
      return { state: "pending", providerReference: book.get(request.paymentId).providerReference };
    },
    fetchPayment: async ({ paymentId }) => {
      provider.asked++;
      if (provider.fetchDown) throw new Error("down");
      return book.get(paymentId) ?? { state: "not_found" };
    },
    readWebhook: async ({ headers, body }) => (headers.get("x-signature") === "good" ? JSON.parse(body) : null),
  };
  return provider;
}

function shop() {
  const provider = scriptedProvider();
  const host = server({ credits: 0, providers: { alpha: provider } });
  host.env.DB.sqlite.exec(`
    INSERT INTO partners VALUES ('partner_one', 'One', 1), ('partner_two', 'Two', 1);
    INSERT INTO partner_codes VALUES ('AWA2026', 'partner_one', 20, 1, NULL), ('KOFFI50', 'partner_two', 50, 1, NULL),
      ('OLDCODE', 'partner_one', 20, 1, 5), ('STOPPED', 'partner_one', 20, 0, NULL);
    INSERT INTO pass_prices VALUES ('BJ', 'express', 'XOF', 'FCFA', 500), ('BJ', 'pro', 'XOF', 'FCFA', 3000), ('NG', 'pro', 'NGN', 'Naira', 6800);
    INSERT INTO payment_routes VALUES ('BJ', 'alpha', 1, 1), ('BJ', 'not_installed', 2, 1), ('NG', 'alpha', 1, 1);`);
  const count = (sql, ...values) => host.env.DB.sqlite.prepare(sql).get(...values).n;
  const context = () => ({ db: host.env.DB, env: host.env, providers: host.providers, now: host.clock.now });
  const webhook = async (body, signature = "good", name = "alpha") => (await import("../src/worker.mjs")).handle(
    new Request(`https://rights.invalid/v2/payments/webhook/${name}`, { method: "POST", headers: { "x-signature": signature }, body: JSON.stringify(body) }),
    host.env, host.clock.now, host.providers);
  return { host, provider, count, context, webhook };
}

/** A merchant going through the purchase, as the app will. */
async function buyer(host, mark) {
  const user = await phone(host, mark);
  let checkoutId;
  const step = async (path, body = {}) => (await user.buy(path, { checkout_id: checkoutId, ...body })).body;
  return {
    ...user, step,
    start: (pass = "pro", country = "BJ") => { checkoutId = crypto.randomUUID(); return step("start", { country, pass }); },
    code: (code) => step("partner-code", { code }),
    pay: (amount, attemptId = crypto.randomUUID(), body = {}) => step("pay", { attempt_id: attemptId, method_id: "alpha.mobile", expected_amount: amount, fields: { phone: "+22997000000" }, ...body }),
    confirm(shopping) { shopping.host.clock.now += 5000; for (const row of shopping.provider.book.values()) if (row.state === "pending") row.state = "confirmed"; return step("status"); },
  };
}

test("full purchase: country, Pass, valid code, method, official confirmation, Pass", async () => {
  const shopping = shop();
  const user = await buyer(shopping.host);
  assert.equal((await user.start()).step, "partner_code_entry");
  const accepted = await user.code(" awa-2026 ");
  assert.deepEqual([accepted.step, accepted.partner, accepted.quote.amount_due],
    ["partner_code_accepted", { code: "AWA2026", discount_percent: 20, discount_available: true }, 2400]);
  const offer = await user.step("continue");
  assert.equal(offer.step, "payment_methods");
  assert.deepEqual(offer.quote, { currency: "XOF", currency_label: "FCFA", amount: 3000, discount: 600, amount_due: 2400 });
  assert.deepEqual(offer.methods.map((method) => method.method_id), ["alpha.mobile", "alpha.otp_wallet"]);
  assert.equal((await user.pay(2400)).step, "payment_pending");
  assert.equal((await user.rights()).pass, null);
  assert.equal((await user.confirm(shopping)).step, "payment_succeeded");
  assert.equal((await user.rights()).pass, "pro");
  assert.equal(shopping.count("SELECT COUNT(*) n FROM payments WHERE partner_id = 'partner_one' AND amount_due = 2400 AND state = 'confirmed'"), 1);
  assert.equal((await user.ask(crypto.randomUUID())).action, "proceed");
});

test("next subscriptions: no code screen, no discount, partner kept", async () => {
  const shopping = shop();
  const user = await buyer(shopping.host);
  await user.start(); await user.code("AWA2026"); await user.pay(2400); await user.confirm(shopping);
  shopping.host.clock.now += 31 * DAY;
  const again = await user.start();
  assert.deepEqual([again.step, again.quote.discount, again.quote.amount_due, again.partner.discount_available], ["payment_methods", 0, 3000, false]);
  await user.pay(3000); await user.confirm(shopping);
  assert.equal(shopping.count("SELECT COUNT(*) n FROM payments WHERE partner_id = 'partner_one' AND state = 'confirmed'"), 2);
});

test("wrong code: correct it, or continue without; the question comes back next time", async () => {
  const shopping = shop();
  const user = await buyer(shopping.host);
  await user.start();
  for (const code of ["NOTHING", "OLDCODE", "STOPPED", "", "'; DROP TABLE partners"]) {
    const refused = await user.code(code);
    assert.deepEqual([refused.step, refused.reason, refused.partner], ["partner_code_rejected", "unknown_code", null]);
  }
  assert.equal((await user.step("status")).step, "partner_code_entry");
  const free = await user.code(null);
  assert.deepEqual([free.step, free.quote.amount_due], ["payment_methods", 3000]);
  assert.equal((await user.start()).step, "partner_code_entry");
  for (let index = 0; index < 5; index++) await user.code(`WRONG${index}`);
  assert.equal((await user.code("AWA2026")).reason, "too_many_attempts");
  shopping.host.clock.now += 2 * 60 * 60 * 1000;
  assert.equal((await user.code("AWA2026")).step, "partner_code_accepted");
});

test("the partner link cannot be replaced or erased, only corrected with a trace", async () => {
  const shopping = shop();
  const user = await buyer(shopping.host);
  await user.start(); await user.code("AWA2026");
  const other = await user.code("KOFFI50");
  assert.deepEqual([other.step, other.partner.code], ["payment_methods", "AWA2026"]);
  const { sqlite } = shopping.host.env.DB;
  assert.throws(() => sqlite.exec("UPDATE merchant_partners SET code = 'KOFFI50', partner_id = 'partner_two'"), /permanent/);
  assert.throws(() => sqlite.exec("DELETE FROM merchant_partners"), /permanent/);
  sqlite.exec("UPDATE partner_codes SET discount_percent = 90, active = 0 WHERE code = 'AWA2026'");
  assert.equal((await user.step("status")).quote.amount_due, 2400);
  await correctPartner(shopping.host.env.DB, { userId: user.userId, newCode: "KOFFI50", reason: "wrong partner", operator: "founder", now: shopping.host.clock.now + 1 });
  assert.equal((await user.step("status")).partner.code, "KOFFI50");
  assert.equal(shopping.count("SELECT COUNT(*) n FROM partner_corrections WHERE old_code = 'AWA2026' AND new_code = 'KOFFI50'"), 1);
});

test("reinstalling: the partner is kept, the first month discount is not given twice", async () => {
  const shopping = shop();
  const mark = newMark();
  const first = await buyer(shopping.host, mark);
  await first.start(); await first.code("AWA2026");
  // Code recorded but nothing paid yet: the discount is still there after reinstalling.
  const second = await buyer(shopping.host, mark);
  const offer = await second.start();
  assert.deepEqual([offer.step, offer.partner.code, offer.quote.amount_due], ["payment_methods", "AWA2026", 2400]);
  await second.pay(2400); await second.confirm(shopping);
  const third = await buyer(shopping.host, mark);
  assert.deepEqual([(await third.start()).quote.amount_due, (await third.rights()).pass], [3000, null]);
  assert.equal((await (await buyer(shopping.host)).start()).step, "partner_code_entry");
});

test("Express has no first month discount and does not use it up", async () => {
  const shopping = shop();
  const user = await buyer(shopping.host);
  await user.start("express");
  assert.equal((await user.code("AWA2026")).quote.amount_due, 500);
  await user.pay(500); await user.confirm(shopping);
  assert.equal((await user.rights()).pass, "express");
  assert.equal((await user.start("pro")).quote.amount_due, 2400);
});

test("double taps, repeated messages and simultaneous checks give one payment and one Pass", async () => {
  const shopping = shop();
  const user = await buyer(shopping.host);
  await user.start(); await user.code(null);
  const attempt = crypto.randomUUID();
  const taps = await Promise.all([user.pay(3000, attempt), user.pay(3000, attempt), user.pay(3000), user.pay(3000)]);
  assert.ok(taps.every((answer) => answer.step === "payment_pending"));
  assert.equal(new Set(taps.map((answer) => answer.payment.payment_id)).size, 1);
  assert.equal(shopping.provider.created.length, 1);
  const paymentId = taps[0].payment.payment_id;
  shopping.provider.book.get(paymentId).state = "confirmed";
  shopping.host.clock.now += 5000;
  const messages = await Promise.all(Array.from({ length: 8 }, () => shopping.webhook({ paymentId })));
  assert.ok(messages.every((response) => response.status === 200));
  await Promise.all([user.step("status"), user.step("status"), user.pay(3000, attempt)]);
  assert.equal(shopping.count("SELECT COUNT(*) n FROM passes"), 1);
  assert.equal((await user.rights()).pass_expires_at_ms, shopping.host.clock.now + 30 * DAY);
  assert.equal((await user.pay(3000)).step, "payment_succeeded");
  assert.equal(shopping.provider.created.length, 1);
});

test("a webhook alone proves nothing", async () => {
  const shopping = shop();
  const user = await buyer(shopping.host);
  await user.start(); await user.code(null);
  const { payment } = await user.pay(3000);
  assert.equal((await shopping.webhook({ paymentId: payment.payment_id, state: "confirmed" }, "bad")).status, 401);
  assert.equal((await shopping.webhook({ paymentId: payment.payment_id, state: "confirmed" })).status, 200);
  assert.equal((await shopping.webhook({ paymentId: payment.payment_id }, "good", "constructor")).status, 404);
  assert.equal(shopping.count("SELECT COUNT(*) n FROM passes"), 0);
  shopping.provider.fetchDown = true;
  assert.equal((await shopping.webhook({ paymentId: payment.payment_id })).status, 500);
});

test("wrong amount, wrong currency or reused reference: no Pass, manual review", async () => {
  for (const change of [{ amount: 100 }, { currency: "NGN" }, { paymentId: "another" }, { providerReference: null }]) {
    const shopping = shop();
    const user = await buyer(shopping.host);
    await user.start(); await user.code(null);
    const { payment } = await user.pay(3000);
    Object.assign(shopping.provider.book.get(payment.payment_id), change);
    assert.equal((await user.confirm(shopping)).step, "payment_under_review");
    assert.equal((await user.step("continue")).step, "payment_under_review");
    assert.equal(shopping.count("SELECT COUNT(*) n FROM passes"), 0);
  }
  const shopping = shop();
  const first = await buyer(shopping.host);
  await first.start(); await first.code(null); await first.pay(3000); await first.confirm(shopping);
  const second = await buyer(shopping.host);
  await second.start(); await second.code(null);
  const { payment } = await second.pay(3000);
  shopping.provider.book.get(payment.payment_id).providerReference = "ref-1";
  assert.equal((await second.confirm(shopping)).step, "payment_under_review");
});

test("refused payment: the merchant tries again", async () => {
  const shopping = shop();
  const user = await buyer(shopping.host);
  await user.start(); await user.code(null);
  shopping.provider.sendMode = "refused";
  const refused = await user.pay(3000);
  assert.deepEqual([refused.step, refused.reason], ["payment_failed", "insufficient_funds"]);
  assert.equal((await user.step("continue")).step, "payment_methods");
  shopping.provider.sendMode = "ok";
  assert.equal((await user.pay(3000)).step, "payment_pending");
  assert.equal((await user.confirm(shopping)).step, "payment_succeeded");
});

test("lost reply from the provider: the payment is checked, never sent twice", async () => {
  const shopping = shop();
  const user = await buyer(shopping.host);
  await user.start(); await user.code(null);
  shopping.provider.sendMode = "lost";
  assert.equal((await user.pay(3000)).step, "payment_pending");
  assert.equal((await user.pay(3000)).step, "payment_pending");
  assert.equal(shopping.provider.created.length, 1);
  assert.equal((await user.confirm(shopping)).step, "payment_succeeded");
});

test("no answer in 15 minutes: try again is possible, and a late payment still counts", async () => {
  const shopping = shop();
  const user = await buyer(shopping.host);
  await user.start(); await user.code(null);
  const late = (await user.pay(3000)).payment.payment_id;
  shopping.host.clock.now += PAYMENT_WAIT_MS;
  assert.deepEqual([(await user.step("status")).step, (await user.step("status")).reason], ["payment_failed", "no_answer"]);
  await user.pay(3000); await user.confirm(shopping);
  shopping.provider.book.get(late).state = "confirmed";
  await shopping.webhook({ paymentId: late });
  assert.equal(shopping.count("SELECT COUNT(*) n FROM passes"), 2);
  // Both were paid: the second month follows the first instead of being lost.
  assert.ok((await user.rights()).pass_expires_at_ms >= shopping.host.clock.now + 59 * DAY);
});

test("app closed and message lost: the scheduled check finds the payment", async () => {
  const shopping = shop();
  const user = await buyer(shopping.host);
  await user.start(); await user.code(null);
  const { payment } = await user.pay(3000);
  shopping.provider.book.get(payment.payment_id).state = "confirmed";
  shopping.host.clock.now += 5 * 60 * 1000;
  await followUpPayments(shopping.context());
  assert.equal((await user.rights()).pass, "pro");
});

test("price, methods and providers are read at the time of payment", async () => {
  const shopping = shop();
  const { sqlite } = shopping.host.env.DB;
  const user = await buyer(shopping.host);
  await user.start(); await user.code(null);
  sqlite.exec("UPDATE pass_prices SET amount = 3500 WHERE country = 'BJ' AND kind = 'pro'");
  const changed = await user.pay(3000);
  assert.deepEqual([changed.step, changed.reason, changed.quote.amount_due], ["payment_methods", "price_changed", 3500]);
  assert.equal((await user.pay(3500, undefined, { method_id: "alpha.unknown" })).reason, "method_unavailable");
  assert.equal((await user.pay(3500, undefined, { fields: { phone: "abc" } })).error, "invalid_fields");
  assert.equal((await user.pay(3500, undefined, { fields: { phone: "+22997000000", card: "4242" } })).error, "invalid_fields");
  shopping.provider.methodsDown = true;
  assert.equal((await user.step("status")).reason, "no_payment_method");
  assert.equal(shopping.provider.created.length, 0);
  assert.equal((await user.start("pro", "FR")).reason, "country_unavailable");
  await user.start("pro", "NG");
  assert.equal((await user.code(null)).step, "payment_unavailable");
});

test("nobody can follow or pay the purchase of someone else, and the phone number is not kept", async () => {
  const shopping = shop();
  const user = await buyer(shopping.host);
  const { checkout_id: checkoutId } = await user.start();
  await user.code(null); await user.pay(3000);
  const stranger = await phone(shopping.host);
  assert.equal((await stranger.buy("status", { checkout_id: checkoutId })).status, 404);
  assert.equal((await user.buy("start", { checkout_id: checkoutId, country: "BJ", pass: "express" })).status, 409);
  const { sqlite } = shopping.host.env.DB;
  for (const { name } of sqlite.prepare("SELECT name FROM sqlite_master WHERE type = 'table'").all()) {
    assert.ok(!JSON.stringify(sqlite.prepare(`SELECT * FROM ${name}`).all()).includes("97000000"), name);
  }
  assert.equal(shopping.provider.created[0].fields.phone, "+22997000000");
});

test("no provider is installed: today nothing can be paid", async () => {
  assert.deepEqual(Object.keys(installed), []);
  const host = server();
  host.env.DB.sqlite.exec("INSERT INTO pass_prices VALUES ('BJ', 'pro', 'XOF', 'FCFA', 3000); INSERT INTO payment_routes VALUES ('BJ', 'alpha', 1, 1)");
  const user = await buyer(host);
  await user.start();
  assert.equal((await user.code(null)).step, "payment_unavailable");
  assert.equal((await user.pay(3000)).step, "payment_unavailable");
});

test("purchase messages match the document", async () => {
  const shape = (value) => (value && typeof value === "object" && !Array.isArray(value)
    ? Object.fromEntries(Object.keys(value).sort().map((key) => [key, shape(value[key])])) : Array.isArray(value) ? value.map(shape) : typeof value);
  assert.deepEqual(contract.purchase.known_steps, STEPS);
  const shopping = shop();
  const token = "s".repeat(43);
  await shopping.host.call("POST", "/v2/installations", token, contract.endpoints.register_installation.request);
  for (const { method, path, request, response } of contract.purchase.examples) {
    const answer = await shopping.host.call(method, path, token, request);
    assert.equal(answer.status, 200, path);
    assert.equal(answer.body.step, response.step);
    assert.deepEqual(shape(answer.body), shape(response), path);
  }
});
