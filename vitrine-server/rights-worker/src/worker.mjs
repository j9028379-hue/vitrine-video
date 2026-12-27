// Rights server of VITRINE VIDÉO. NOT DEPLOYED: no app calls it yet.
// It never receives a video, a scene or a merchant answer.
import { eventProblem, patterns } from "./catalogue.mjs";
import * as checkout from "./checkout.mjs";
import { check, CONTRACT, isObject, readText, Refusal, reply } from "./http.mjs";
import { inheritPartner } from "./partners.mjs";
import { followUpPayments, readPayment, verifyPayment } from "./payments.mjs";
import { providers as installedProviders } from "./providers.mjs";
import { readSupport } from "./support.mjs";
import { hasEndedPass, reserve, rightsOf, settlement, START_WINDOW_MS } from "./rights.mjs";

const MAX_EVENTS = 100;
const MARK = /^[0-9a-f]{64}$/;

async function sha256(text) {
  const digest = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(text));
  return [...new Uint8Array(digest)].map((byte) => byte.toString(16).padStart(2, "0")).join("");
}

/** Same content, same text, whatever the order of the keys. */
function canonical(value) {
  if (Array.isArray(value)) return `[${value.map(canonical).join(",")}]`;
  if (isObject(value)) return `{${Object.keys(value).sort().map((key) => `${JSON.stringify(key)}:${canonical(value[key])}`).join(",")}}`;
  return JSON.stringify(value);
}

async function readBody(request) {
  const text = await readText(request);
  let body = null;
  try { body = JSON.parse(text); } catch { /* refused below */ }
  check(isObject(body));
  check(body.contract === CONTRACT, "unsupported_contract");
  check(patterns.uuid.test(body.installation_id) && patterns.uuid.test(body.local_user_id));
  return body;
}

async function tokenHash(request) {
  const token = /^Bearer (.+)$/.exec(request.headers.get("authorization") ?? "")?.[1] ?? "";
  check(patterns.token.test(token), "unauthorized", 401);
  return sha256(token);
}

/** The secret proves the installation; installation_id alone proves nothing. */
async function authenticate(request, env, body = null) {
  const installation = await env.DB.prepare("SELECT * FROM installations WHERE token_hash = ?1").bind(await tokenHash(request)).first();
  check(installation, "unauthorized", 401);
  if (body) check(body.installation_id === installation.installation_id && body.local_user_id === installation.local_user_id, "unauthorized", 401);
  check(installation.status === "active", "installation_blocked", 403);
  return installation;
}

/**
 * The phone creates its secret and sends it here. Repeating the call after a lost reply returns the same user.
 * A new installation is always a new user: credits and Passes of an old one never come back, by founder decision.
 * The phone mark only stops the three free videos and the partner discount from being given again.
 */
async function register(request, env, now) {
  const body = await readBody(request);
  check(patterns.version.test(body.app_version) && (body.device_mark === null || MARK.test(body.device_mark)));
  const hash = await tokenHash(request);
  const welcome = Number(env.WELCOME_CREDITS);
  check(Number.isInteger(welcome) && welcome >= 0 && welcome <= 100, "server_not_configured", 500);
  const statements = [
    env.DB.prepare(`INSERT INTO installations
        (installation_id, user_id, local_user_id, token_hash, app_version, created_at_ms, device_mark)
        VALUES (?1, ?2, ?3, ?4, ?5, ?6, ?7) ON CONFLICT DO NOTHING`)
      .bind(body.installation_id, crypto.randomUUID(), body.local_user_id, hash, body.app_version, now, body.device_mark),
    inheritPartner(env.DB, { installationId: body.installation_id, tokenHash: hash, now }),
  ];
  if (welcome > 0) {
    // Once per phone, and once per local profile if its files were copied elsewhere.
    statements.push(env.DB.prepare(`INSERT INTO credit_grants (grant_id, user_id, credits, reason, reference, created_at_ms)
        SELECT ?1, me.user_id, ?2, 'welcome', me.device_mark, ?3 FROM installations me
        WHERE me.installation_id = ?4 AND me.token_hash = ?5 AND me.device_mark IS NOT NULL AND NOT EXISTS (
          SELECT 1 FROM installations other JOIN credit_grants g ON g.user_id = other.user_id AND g.reason = 'welcome'
          WHERE other.local_user_id = me.local_user_id)
        ON CONFLICT DO NOTHING`).bind(crypto.randomUUID(), welcome, now, body.installation_id, hash));
  }
  await env.DB.batch(statements);
  const installation = await env.DB.prepare(`SELECT i.*, EXISTS (SELECT 1 FROM credit_grants g WHERE g.user_id = i.user_id AND g.reason = 'welcome') AS welcomed
      FROM installations i WHERE installation_id = ?1`).bind(body.installation_id).first();
  check(installation?.token_hash === hash && installation.local_user_id === body.local_user_id, "already_registered", 409);
  check(installation.status === "active", "installation_blocked", 403);
  const freeOffer = installation.welcomed ? "granted" : installation.device_mark && welcome > 0 ? "already_used" : "unavailable";
  return reply({ installation_id: installation.installation_id, user_id: installation.user_id, free_offer: freeOffer });
}

async function authorize(request, env, now) {
  const body = await readBody(request);
  const { user_id: userId } = await authenticate(request, env, body);
  check(patterns.id.test(body.operation_id) && patterns.uuid.test(body.video_id) && ["save", "share"].includes(body.output));
  const result = await reserve(env.DB, { userId, operationId: body.operation_id, videoId: body.video_id, output: body.output, now });
  check(result.status !== "operation_conflict", "operation_conflict", 409);
  const answer = {
    operation_id: body.operation_id, video_id: body.video_id, output: body.output, transaction_id: null,
    action: "retry_later", screen: null, reason: null, valid_for_ms: START_WINDOW_MS, rights: await rightsOf(env.DB, userId, now),
  };
  if (result.status === "reserved") Object.assign(answer, { action: "proceed", transaction_id: result.transactionId });
  else if (result.status === "operation_finished") answer.reason = "operation_finished";
  else {
    const ended = !answer.rights.pass && await hasEndedPass(env.DB, userId, now);
    Object.assign(answer, { action: "show_screen", screen: ended ? "pass_ended" : "subscription", reason: ended ? "pass_expired" : "no_credit" });
  }
  return reply(answer);
}

async function receiveEvent(env, installation, event, now) {
  const userId = installation.user_id;
  const eventId = event.event_id;
  const refused = (reason) => ({ event_id: eventId, status: "rejected", receipt_id: null, reason });
  const problem = eventProblem(event, installation);
  if (problem) return refused(problem);
  const text = canonical(event);
  const hash = await sha256(text);
  const alreadyReceived = async () => {
    const known = await env.DB.prepare("SELECT user_id, content_hash, receipt_id FROM events WHERE event_id = ?1").bind(eventId).first();
    if (!known) return null;
    if (known.user_id !== userId || known.content_hash !== hash) return refused("event_conflict");
    return { event_id: eventId, status: "duplicate", receipt_id: known.receipt_id };
  };
  const known = await alreadyReceived();
  if (known) return known;

  const receiptId = crypto.randomUUID();
  // The event and its effect are written together, or not at all.
  const statements = [env.DB.prepare(`INSERT INTO events
      (event_id, user_id, receipt_id, content_hash, event_type, occurred_at_ms, received_at_ms, content)
      VALUES (?1, ?2, ?3, ?4, ?5, ?6, ?7, ?8)`)
    .bind(eventId, userId, receiptId, hash, event.event_type, event.occurred_at_ms, now, text)];
  const isOutcome = ["output.completed", "output.not_completed"].includes(event.event_type);
  // Events decided by the fictitious credits of the prototype never touch real rights.
  if (isOutcome && event.rights_source === "server") {
    const { transaction_id: transactionId, video_id: videoId, output } = event.attributes;
    const operation = await env.DB.prepare(`SELECT 1 AS found FROM operations
        WHERE transaction_id = ?1 AND user_id = ?2 AND operation_id = ?3 AND video_id = ?4 AND output = ?5`)
      .bind(transactionId ?? null, userId, event.operation_id, videoId ?? null, output ?? null).first();
    if (!operation) return refused("unknown_transaction");
    statements.push(...settlement(env.DB, { userId, videoId, transactionId, success: event.event_type === "output.completed", now }));
  }
  try {
    await env.DB.batch(statements);
    return { event_id: eventId, status: "processed", receipt_id: receiptId };
  } catch (failure) {
    // Same event received twice at the same instant, or database trouble: the phone keeps it and asks again.
    return (await alreadyReceived()) ?? { event_id: eventId, status: "received", receipt_id: null };
  }
}

async function receiveEvents(request, env, now) {
  const body = await readBody(request);
  const installation = await authenticate(request, env, body);
  check(patterns.id.test(body.batch_id) && Array.isArray(body.events) && body.events.length >= 1 && body.events.length <= MAX_EVENTS);
  check(body.events.every((event) => isObject(event) && patterns.id.test(event.event_id)));
  const receipts = [];
  for (const event of body.events) receipts.push(await receiveEvent(env, installation, event, now));
  return reply({ batch_id: body.batch_id, receipts });
}

async function purchase(action, request, context) {
  const body = await readBody(request);
  const { user_id: userId } = await authenticate(request, context.env, body);
  return reply(await action(context, userId, body));
}

/** The message is only a signal: the provider is asked for the official state before anything changes. */
async function paymentWebhook(name, request, context) {
  const adapter = Object.hasOwn(context.providers, name) ? context.providers[name] : null;
  check(adapter, "not_found", 404);
  const signal = await adapter.readWebhook({ headers: request.headers, body: await readText(request) }, context.env);
  check(signal, "unauthorized", 401);
  const payment = await readPayment(context.db, signal.paymentId ?? "");
  // A failure here returns 500, so the provider sends its message again.
  if (payment?.provider === name) await verifyPayment(context, payment);
  return reply({ received: true });
}

export async function handle(request, env, now = Date.now(), providers = installedProviders) {
  const context = { db: env.DB, env, providers, now };
  try {
    const route = `${request.method} ${new URL(request.url).pathname}`;
    const webhook = /^POST \/v2\/payments\/webhook\/([a-z0-9_]{1,40})$/.exec(route);
    if (webhook) return await paymentWebhook(webhook[1], request, context);
    switch (route) {
      case "POST /v2/installations": return await register(request, env, now);
      case "POST /v2/outputs/authorize": return await authorize(request, env, now);
      case "POST /v2/events/batch": return await receiveEvents(request, env, now);
      case "GET /v2/support": return reply(await readSupport(env.DB));
      case "GET /v2/rights": return reply({ rights: await rightsOf(env.DB, (await authenticate(request, env)).user_id, now) });
      case "POST /v2/checkouts/start": return await purchase(checkout.start, request, context);
      case "POST /v2/checkouts/partner-code": return await purchase(checkout.partnerCode, request, context);
      case "POST /v2/checkouts/continue": return await purchase(checkout.next, request, context);
      case "POST /v2/checkouts/pay": return await purchase(checkout.pay, request, context);
      case "POST /v2/checkouts/status": return await purchase(checkout.status, request, context);
      default: return reply({ error: "not_found" }, 404);
    }
  } catch (failure) {
    if (failure instanceof Refusal) return reply({ error: failure.code }, failure.status);
    console.error("rights_worker_failure", failure?.message);
    return reply({ error: "server_error" }, 500);
  }
}

export default {
  fetch: (request, env) => handle(request, env),
  scheduled: (event, env) => followUpPayments({ db: env.DB, env, providers: installedProviders, now: Date.now() }),
};
