// The server decides the next step of a purchase. The app only shows a step it knows.
import { patterns } from "./catalogue.mjs";
import { check, isObject } from "./http.mjs";
import { enterCode, partnerOf } from "./partners.mjs";
import { openPayment, refreshPayment, sendPayment } from "./payments.mjs";

export const STEPS = [
  "partner_code_entry", "partner_code_accepted", "partner_code_rejected", "payment_methods", "payment_pending",
  "payment_succeeded", "payment_failed", "payment_under_review", "payment_unavailable",
];
const FIELDS = { phone: /^\+?[0-9]{8,15}$/, otp: /^[0-9]{4,8}$/ };

async function quoteOf(db, checkout, partner) {
  const price = await db.prepare("SELECT * FROM pass_prices WHERE country = ?1 AND kind = ?2").bind(checkout.country, checkout.kind).first();
  if (!price) return null;
  // "First month": only the monthly Pass, only once.
  const discount = checkout.kind === "pro" && partner?.firstMonth ? Math.floor(price.amount * partner.discountPercent / 100) : 0;
  return { currency: price.currency, currency_label: price.currency_label, amount: price.amount, discount, amount_due: price.amount - discount };
}

/** Methods of every provider open in this country. A provider that does not answer hides only its own methods. */
async function methodsOf({ db, env, providers }, country, currency) {
  const { results } = await db.prepare("SELECT provider FROM payment_routes WHERE country = ?1 AND active = 1 ORDER BY position, provider").bind(country).all();
  const lists = await Promise.all(results.filter(({ provider }) => Object.hasOwn(providers, provider)).map(async ({ provider }) => {
    try {
      const methods = await providers[provider].listMethods({ country, currency }, env);
      return methods.filter((method) => /^[a-z0-9_]{1,40}$/.test(method.code) && typeof method.label === "string" && method.label.length <= 60 &&
        method.fields.every((field) => Object.hasOwn(FIELDS, field)))
        .map((method) => ({ method_id: `${provider}.${method.code}`, label: method.label, fields: method.fields }));
    } catch (failure) {
      console.error("payment_methods_unavailable", provider);
      return [];
    }
  }));
  return lists.flat();
}

async function answer(context, checkout, step, { payment = null, reason = null, methods = [], partner, quote } = {}) {
  const link = partner === undefined ? await partnerOf(context.db, checkout.user_id) : partner;
  return {
    checkout_id: checkout.checkout_id, country: checkout.country, pass: checkout.kind, step, reason,
    quote: quote === undefined ? await quoteOf(context.db, checkout, link) : quote,
    partner: link && { code: link.code, discount_percent: link.discountPercent, discount_available: link.firstMonth },
    methods,
    payment: payment && { payment_id: payment.payment_id, state: payment.state, amount: payment.amount_due },
  };
}

async function beforePayment(context, checkout, reason = null) {
  const partner = await partnerOf(context.db, checkout.user_id);
  const quote = await quoteOf(context.db, checkout, partner);
  if (!quote) return answer(context, checkout, "payment_unavailable", { reason: "country_unavailable", partner, quote });
  // A merchant already linked to a partner never sees the code screen again.
  if (!partner && !checkout.code_skipped) return answer(context, checkout, "partner_code_entry", { reason, partner, quote });
  const methods = await methodsOf(context, checkout.country, quote.currency);
  if (!methods.length) return answer(context, checkout, "payment_unavailable", { reason: "no_payment_method", partner, quote });
  return answer(context, checkout, "payment_methods", { reason, methods, partner, quote });
}

async function afterPayment(context, payment) {
  const checkout = await readCheckout(context.db, payment.checkout_id);
  const step = { confirmed: "payment_succeeded", failed: "payment_failed", timed_out: "payment_failed", needs_review: "payment_under_review" }[payment.state]
    ?? "payment_pending";
  return answer(context, checkout, step, { payment, reason: payment.reason });
}

const readCheckout = (db, checkoutId) => db.prepare("SELECT * FROM checkouts WHERE checkout_id = ?1").bind(checkoutId).first();
const lastPayment = (db, checkoutId) => db.prepare("SELECT * FROM payments WHERE checkout_id = ?1 ORDER BY created_at_ms DESC, rowid DESC LIMIT 1").bind(checkoutId).first();
const runningPayment = (db, userId) => db.prepare("SELECT * FROM payments WHERE user_id = ?1 AND state IN ('created', 'pending')").bind(userId).first();

async function ownCheckout(db, userId, checkoutId) {
  check(patterns.uuid.test(checkoutId));
  const checkout = await readCheckout(db, checkoutId);
  check(checkout?.user_id === userId, "unknown_checkout", 404);
  return checkout;
}

/** Country and Pass chosen. A payment still running is shown first, even if it began in another purchase. */
export async function start(context, userId, body) {
  check(patterns.uuid.test(body.checkout_id) && /^[A-Z]{2}$/.test(body.country) && ["express", "pro"].includes(body.pass));
  await context.db.prepare(`INSERT INTO checkouts (checkout_id, user_id, country, kind, created_at_ms) VALUES (?1, ?2, ?3, ?4, ?5)
      ON CONFLICT DO NOTHING`).bind(body.checkout_id, userId, body.country, body.pass, context.now).run();
  const checkout = await ownCheckout(context.db, userId, body.checkout_id);
  check(checkout.country === body.country && checkout.kind === body.pass, "checkout_conflict", 409);
  return status(context, userId, body);
}

/** Where the purchase stands: after a lost reply, a restart, or while waiting for the provider. */
export async function status(context, userId, body) {
  const checkout = await ownCheckout(context.db, userId, body.checkout_id);
  const payment = await runningPayment(context.db, userId) ?? await lastPayment(context.db, checkout.checkout_id);
  return payment ? afterPayment(context, await refreshPayment(context, payment)) : beforePayment(context, checkout);
}

/** code: text, or null to continue without a code. */
export async function partnerCode(context, userId, body) {
  const checkout = await ownCheckout(context.db, userId, body.checkout_id);
  check(body.code === null || (typeof body.code === "string" && body.code.length <= 64));
  if (body.code === null) {
    await context.db.prepare("UPDATE checkouts SET code_skipped = 1 WHERE checkout_id = ?1").bind(checkout.checkout_id).run();
    return status(context, userId, body);
  }
  const result = await enterCode(context.db, { userId, typed: body.code, now: context.now });
  if (result === "already_linked") return status(context, userId, body);
  return answer(context, checkout, result === "recorded" ? "partner_code_accepted" : "partner_code_rejected", { reason: result === "recorded" ? null : result });
}

/** "Continue" after the accepted code, or "Try again" after a failed payment. */
export async function next(context, userId, body) {
  const current = await status(context, userId, body);
  if (current.step !== "payment_failed") return current;
  return beforePayment(context, await ownCheckout(context.db, userId, body.checkout_id));
}

export async function pay(context, userId, body) {
  const { db } = context;
  const checkout = await ownCheckout(db, userId, body.checkout_id);
  check(patterns.uuid.test(body.attempt_id) && typeof body.method_id === "string" && Number.isSafeInteger(body.expected_amount) && isObject(body.fields));
  const sameAttempt = await db.prepare("SELECT * FROM payments WHERE user_id = ?1 AND attempt_id = ?2").bind(userId, body.attempt_id).first();
  if (sameAttempt) {
    check(sameAttempt.checkout_id === checkout.checkout_id, "attempt_conflict", 409);
    return afterPayment(context, await refreshPayment(context, sameAttempt));
  }
  const previous = await runningPayment(db, userId) ?? await lastPayment(db, checkout.checkout_id);
  if (previous && !["failed", "timed_out"].includes(previous.state)) return afterPayment(context, await refreshPayment(context, previous));

  const offer = await beforePayment(context, checkout);
  if (offer.step !== "payment_methods") return offer;
  // The merchant pays exactly the amount he saw.
  if (offer.quote.amount_due !== body.expected_amount) return { ...offer, reason: "price_changed" };
  const method = offer.methods.find(({ method_id: id }) => id === body.method_id);
  if (!method) return { ...offer, reason: "method_unavailable" };
  const names = Object.keys(body.fields);
  check(names.length === method.fields.length && method.fields.every((name) => typeof body.fields[name] === "string" && FIELDS[name].test(body.fields[name])), "invalid_fields");

  const dot = method.method_id.indexOf(".");
  const partner = await partnerOf(db, userId);
  const payment = await openPayment(db, {
    userId, checkoutId: checkout.checkout_id, attemptId: body.attempt_id, provider: method.method_id.slice(0, dot), methodCode: method.method_id.slice(dot + 1),
    country: checkout.country, kind: checkout.kind, quote: offer.quote, partnerId: partner?.partnerId ?? null, now: context.now,
  });
  // Two taps at the same instant: the second one follows the payment opened by the first.
  if (!payment) return status(context, userId, body);
  return afterPayment(context, await sendPayment(context, payment, body.fields));
}
