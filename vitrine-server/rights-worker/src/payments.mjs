// Official state of a payment. Only the provider's answer to OUR question confirms it:
// never the phone, never the content of a webhook.
import { PASSES } from "./rights.mjs";

/** After this wait the merchant may try again. A late confirmation is still honoured. */
export const PAYMENT_WAIT_MS = 15 * 60 * 1000;
const NOT_SENT_AFTER_MS = 5 * 60 * 1000;
const FOLLOW_UP_MS = 3 * 24 * 60 * 60 * 1000;
const safeReason = (reason) => (/^[a-z][a-z_]{1,39}$/.test(reason ?? "") ? reason : "unspecified");

export const readPayment = (db, paymentId) => db.prepare("SELECT * FROM payments WHERE payment_id = ?1").bind(paymentId).first();

/** The confirmation and the Pass are written together. Repeating it gives neither a second Pass nor more time. */
function confirmation(db, payment, providerReference, now) {
  const pass = PASSES[payment.kind];
  return [
    db.prepare(`UPDATE payments SET state = 'confirmed', reason = NULL, provider_reference = ?2, confirmed_at_ms = ?3
        WHERE payment_id = ?1 AND state <> 'confirmed'`).bind(payment.payment_id, providerReference, now),
    // A Pro bought early starts when the current one ends. An Express starts at once: its six videos matter most.
    db.prepare(`INSERT INTO passes (pass_id, user_id, kind, videos_limit, starts_at_ms, expires_at_ms, payment_reference)
        SELECT p.payment_id, p.user_id, p.kind, ?2, s.at, s.at + ?3, p.payment_id FROM payments p, (
          SELECT MAX(?4, COALESCE(MAX(expires_at_ms), 0)) AS at FROM passes WHERE user_id = ?5 AND kind = 'pro' AND ?6 = 'pro') s
        WHERE p.payment_id = ?1 AND p.state = 'confirmed' ON CONFLICT (payment_reference) DO NOTHING`)
      .bind(payment.payment_id, pass.videosLimit, pass.durationMs, now, payment.user_id, payment.kind),
  ];
}

const move = (db, paymentId, state, reason, from) => db.prepare(
  `UPDATE payments SET state = ?2, reason = ?3 WHERE payment_id = ?1 AND state IN (${from.map((name) => `'${name}'`).join(",")})`)
  .bind(paymentId, state, reason).run();

/** Asks the provider and applies its answer. Throws when the provider cannot be reached: nothing changes. */
export async function verifyPayment({ db, env, providers, now }, payment) {
  if (payment.state === "confirmed") return payment;
  const adapter = Object.hasOwn(providers, payment.provider) ? providers[payment.provider] : null;
  if (!adapter) throw new Error("provider_unavailable");
  const official = await adapter.fetchPayment({ paymentId: payment.payment_id, providerReference: payment.provider_reference }, env);
  const id = payment.payment_id;
  const age = now - payment.created_at_ms;
  if (official.state === "confirmed") {
    const reference = official.providerReference;
    const reused = reference && await db.prepare("SELECT 1 AS found FROM payments WHERE provider = ?1 AND provider_reference = ?2 AND payment_id <> ?3")
      .bind(payment.provider, reference, id).first();
    const exact = reference && !reused && official.paymentId === id && official.amount === payment.amount_due && official.currency === payment.currency;
    if (exact) await db.batch(confirmation(db, payment, reference, now));
    else await move(db, id, "needs_review", "payment_mismatch", ["created", "pending", "timed_out", "failed"]);
  } else if (official.state === "failed") await move(db, id, "failed", safeReason(official.reason), ["created", "pending", "timed_out"]);
  else if (official.state === "not_found") {
    if (age >= NOT_SENT_AFTER_MS) await move(db, id, "failed", "not_sent", ["created", "pending", "timed_out"]);
  } else if (official.state === "pending") {
    if (age >= PAYMENT_WAIT_MS) await move(db, id, "timed_out", "no_answer", ["created", "pending"]);
  } else throw new Error("unknown_provider_state");
  return readPayment(db, id);
}

/** For a phone waiting on the result: at most one question to the provider every three seconds. */
export async function refreshPayment(context, payment) {
  if (!["created", "pending", "timed_out"].includes(payment.state)) return payment;
  const turn = await context.db.prepare("UPDATE payments SET checked_at_ms = ?2 WHERE payment_id = ?1 AND checked_at_ms <= ?2 - 3000 RETURNING payment_id")
    .bind(payment.payment_id, context.now).first();
  if (!turn) return payment;
  try {
    return await verifyPayment(context, payment);
  } catch (failure) {
    console.error("payment_check_failed", payment.payment_id, failure?.message);
    return readPayment(context.db, payment.payment_id);
  }
}

/** Null when a payment is already running, or when this attempt already exists. */
export const openPayment = (db, value) => db.prepare(`INSERT INTO payments
    (payment_id, user_id, checkout_id, attempt_id, provider, method_code, country, kind, currency,
     full_amount, discount_amount, amount_due, partner_id, created_at_ms)
    VALUES (?1, ?2, ?3, ?4, ?5, ?6, ?7, ?8, ?9, ?10, ?11, ?12, ?13, ?14) ON CONFLICT DO NOTHING RETURNING *`)
  .bind(crypto.randomUUID(), value.userId, value.checkoutId, value.attemptId, value.provider, value.methodCode, value.country,
    value.kind, value.quote.currency, value.quote.amount, value.quote.discount, value.quote.amount_due, value.partnerId, value.now).first();

/** Sends the request to the provider. An unknown answer leaves the payment open: it will be checked, not repeated. */
export async function sendPayment({ db, env, providers }, payment, fields) {
  try {
    const sent = await providers[payment.provider].createPayment({
      paymentId: payment.payment_id, methodCode: payment.method_code, country: payment.country,
      currency: payment.currency, amount: payment.amount_due, fields,
    }, env);
    if (sent.state === "failed") await move(db, payment.payment_id, "failed", safeReason(sent.reason), ["created"]);
    else if (sent.state === "pending") {
      await db.prepare("UPDATE payments SET state = 'pending', provider_reference = ?2 WHERE payment_id = ?1 AND state = 'created'")
        .bind(payment.payment_id, sent.providerReference ?? null).run();
    }
  } catch (failure) {
    // Never log the fields: they hold the merchant's phone number.
    console.error("payment_send_unknown", payment.payment_id);
  }
  return readPayment(db, payment.payment_id);
}

/** Phone closed and webhook lost: a scheduled task asks the provider again. */
export async function followUpPayments(context) {
  const { results } = await context.db.prepare(`SELECT * FROM payments WHERE state IN ('created', 'pending', 'timed_out')
      AND checked_at_ms <= ?1 - 120000 AND created_at_ms > ?1 - ${FOLLOW_UP_MS} ORDER BY checked_at_ms LIMIT 30`).bind(context.now).all();
  for (const payment of results) await refreshPayment(context, payment);
}
