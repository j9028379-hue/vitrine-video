// Rights server of VITRINE VIDÉO. NOT DEPLOYED: no app calls it yet.
// It never receives a video, a scene or a merchant answer.
import { eventProblem, patterns } from "./catalogue.mjs";
import { hasEndedPass, reserve, rightsOf, settlement, START_WINDOW_MS } from "./rights.mjs";

const CONTRACT = "1.1";
const MAX_BODY_BYTES = 256 * 1024;
const MAX_EVENTS = 100;

class Refusal extends Error {
  constructor(status, code) { super(code); this.status = status; this.code = code; }
}
const reply = (body, status = 200) => new Response(JSON.stringify({ contract: CONTRACT, ...body }), {
  status, headers: { "content-type": "application/json; charset=utf-8", "cache-control": "no-store" },
});
const check = (condition, code = "invalid_request", status = 400) => { if (!condition) throw new Refusal(status, code); };
const isObject = (value) => value !== null && typeof value === "object" && !Array.isArray(value);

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
  check(Number(request.headers.get("content-length") ?? 0) <= MAX_BODY_BYTES, "too_large", 413);
  const text = await request.text();
  check(new TextEncoder().encode(text).length <= MAX_BODY_BYTES, "too_large", 413);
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
 * The phone creates its secret and sends it here once. Repeating the call after a lost reply returns the
 * same user. A new installation is always a new user: nothing links it to an old one, by founder decision.
 */
async function register(request, env, now) {
  const body = await readBody(request);
  check(patterns.version.test(body.app_version));
  const hash = await tokenHash(request);
  const welcome = Number(env.WELCOME_CREDITS);
  check(Number.isInteger(welcome) && welcome >= 0 && welcome <= 100, "server_not_configured", 500);
  const statements = [env.DB.prepare(`INSERT INTO installations
      (installation_id, user_id, local_user_id, token_hash, app_version, created_at_ms)
      VALUES (?1, ?2, ?3, ?4, ?5, ?6) ON CONFLICT DO NOTHING`)
    .bind(body.installation_id, crypto.randomUUID(), body.local_user_id, hash, body.app_version, now)];
  if (welcome > 0) {
    // Only for an installation created at this instant by this secret, and once per installation.
    statements.push(env.DB.prepare(`INSERT INTO credit_grants (grant_id, user_id, credits, reason, reference, created_at_ms)
        SELECT ?1, user_id, ?2, 'welcome', installation_id, ?3 FROM installations
        WHERE installation_id = ?4 AND token_hash = ?5 AND created_at_ms = ?3 ON CONFLICT DO NOTHING`)
      .bind(crypto.randomUUID(), welcome, now, body.installation_id, hash));
  }
  await env.DB.batch(statements);
  const installation = await env.DB.prepare("SELECT * FROM installations WHERE installation_id = ?1").bind(body.installation_id).first();
  check(installation?.token_hash === hash && installation.local_user_id === body.local_user_id, "already_registered", 409);
  check(installation.status === "active", "installation_blocked", 403);
  return reply({ installation_id: installation.installation_id, user_id: installation.user_id });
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

export async function handle(request, env, now = Date.now()) {
  try {
    switch (`${request.method} ${new URL(request.url).pathname}`) {
      case "POST /v2/installations": return await register(request, env, now);
      case "POST /v2/outputs/authorize": return await authorize(request, env, now);
      case "POST /v2/events/batch": return await receiveEvents(request, env, now);
      case "GET /v2/rights": return reply({ rights: await rightsOf(env.DB, (await authenticate(request, env)).user_id, now) });
      default: return reply({ error: "not_found" }, 404);
    }
  } catch (failure) {
    if (failure instanceof Refusal) return reply({ error: failure.code }, failure.status);
    console.error("rights_worker_failure", failure?.message);
    return reply({ error: "server_error" }, 500);
  }
}

export default { fetch: (request, env) => handle(request, env) };
