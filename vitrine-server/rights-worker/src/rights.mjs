// Credits, Passes and reservations. Every decision that spends something is ONE SQL statement,
// so two simultaneous requests cannot both take the last credit.

export const RESERVATION_MS = 30 * 60 * 1000;
export const START_WINDOW_MS = 2 * 60 * 1000;
const PASSES = {
  express: { videosLimit: 6, durationMs: 24 * 60 * 60 * 1000 },
  pro: { videosLimit: null, durationMs: 30 * 24 * 60 * 60 * 1000 },
};

// ?1 user, ?2 video, ?3 now. "others" = different videos holding a right at this instant.
const AVAILABLE = `
  others AS (
    SELECT DISTINCT o.video_id, o.source, o.pass_id FROM operations o
    WHERE o.user_id = ?1 AND o.state = 'reserved' AND o.expires_at_ms > ?3 AND o.video_id <> ?2
      AND NOT EXISTS (SELECT 1 FROM charges c WHERE c.user_id = ?1 AND c.video_id = o.video_id)
  ),
  credit AS (
    SELECT (SELECT COALESCE(SUM(credits), 0) FROM credit_grants WHERE user_id = ?1)
         - (SELECT COUNT(*) FROM charges WHERE user_id = ?1 AND source = 'credit')
         - (SELECT COUNT(*) FROM others WHERE source = 'credit') AS free
  ),
  pass_room AS (
    SELECT p.*, p.videos_limit IS NULL OR p.videos_limit >
      (SELECT COUNT(*) FROM charges c WHERE c.pass_id = p.pass_id) +
      (SELECT COUNT(*) FROM others h WHERE h.pass_id = p.pass_id) AS has_room
    FROM passes p WHERE p.user_id = ?1
  )`;

const RESERVE = `
  WITH ${AVAILABLE},
  held AS (
    SELECT source, pass_id FROM operations
    WHERE user_id = ?1 AND video_id = ?2 AND state = 'reserved' AND expires_at_ms > ?3 LIMIT 1
  ),
  pass AS (
    SELECT kind, pass_id FROM pass_room
    WHERE starts_at_ms <= ?3 AND expires_at_ms > ?3 AND has_room
    ORDER BY kind = 'pro' DESC, expires_at_ms LIMIT 1
  ),
  choice AS (
    SELECT CASE
      WHEN EXISTS (SELECT 1 FROM charges WHERE user_id = ?1 AND video_id = ?2) THEN 'free'
      WHEN EXISTS (SELECT 1 FROM held) THEN (SELECT source FROM held)
      WHEN EXISTS (SELECT 1 FROM pass) THEN (SELECT kind FROM pass)
      WHEN (SELECT free FROM credit) > 0 THEN 'credit'
    END AS source
  )
  INSERT INTO operations
    (transaction_id, user_id, operation_id, video_id, output, source, pass_id, reserved_at_ms, expires_at_ms)
  SELECT ?4, ?1, ?5, ?2, ?6, source,
    CASE WHEN source IN ('express', 'pro') THEN COALESCE((SELECT pass_id FROM held), (SELECT pass_id FROM pass)) END,
    ?3, ?7
  FROM choice WHERE source IS NOT NULL
  ON CONFLICT (user_id, operation_id) DO UPDATE SET
    source = excluded.source, pass_id = excluded.pass_id,
    reserved_at_ms = excluded.reserved_at_ms, expires_at_ms = excluded.expires_at_ms
  WHERE operations.state = 'reserved' AND operations.video_id = excluded.video_id AND operations.output = excluded.output
  RETURNING transaction_id`;

// ?4 transaction. A valid reservation always finds its right here. After expiry, the right is taken
// only if it is still free: a late success is never charged twice and never takes someone else's reservation.
const CHARGE = `
  WITH ${AVAILABLE}
  INSERT INTO charges (user_id, video_id, transaction_id, source, pass_id, charged_at_ms)
  SELECT o.user_id, o.video_id, o.transaction_id, o.source, o.pass_id, ?3 FROM operations o
  WHERE o.transaction_id = ?4 AND o.user_id = ?1 AND o.video_id = ?2 AND o.state = 'reserved' AND (
    (o.source = 'credit' AND (SELECT free FROM credit) > 0) OR
    (o.source IN ('express', 'pro') AND EXISTS (SELECT 1 FROM pass_room p WHERE p.pass_id = o.pass_id AND p.has_room))
  )
  ON CONFLICT DO NOTHING`;

const COMPLETE = `
  UPDATE operations SET state = 'completed', settled_at_ms = ?3, charge_result = CASE
    WHEN EXISTS (SELECT 1 FROM charges c WHERE c.transaction_id = ?4) THEN 'charged'
    WHEN EXISTS (SELECT 1 FROM charges c WHERE c.user_id = ?1 AND c.video_id = ?2) THEN 'already_paid'
    ELSE 'late_not_charged' END
  WHERE transaction_id = ?4 AND user_id = ?1 AND video_id = ?2 AND state = 'reserved'`;

const CANCEL = `
  UPDATE operations SET state = 'cancelled', settled_at_ms = ?3
  WHERE transaction_id = ?4 AND user_id = ?1 AND video_id = ?2 AND state = 'reserved'`;

/** { status: "reserved", transactionId } | "no_rights" | "operation_finished" | "operation_conflict" */
export async function reserve(db, { userId, operationId, videoId, output, now }) {
  const row = await db.prepare(RESERVE)
    .bind(userId, videoId, now, crypto.randomUUID(), operationId, output, now + RESERVATION_MS).first();
  if (row) return { status: "reserved", transactionId: row.transaction_id };
  const known = await db.prepare("SELECT video_id, output, state FROM operations WHERE user_id = ?1 AND operation_id = ?2")
    .bind(userId, operationId).first();
  if (known && (known.video_id !== videoId || known.output !== output)) return { status: "operation_conflict" };
  if (known && known.state !== "reserved") return { status: "operation_finished" };
  return { status: "no_rights" };
}

/** Statements to run in the same transaction as the event that reports the outcome. The first outcome wins. */
export function settlement(db, { userId, videoId, transactionId, success, now }) {
  return (success ? [CHARGE, COMPLETE] : [CANCEL]).map((sql) => db.prepare(sql).bind(userId, videoId, now, transactionId));
}

export async function rightsOf(db, userId, now) {
  // No video has the empty id: every reservation is counted.
  const credit = await db.prepare(`WITH ${AVAILABLE} SELECT free, (SELECT COUNT(*) FROM others WHERE source = 'credit') AS reserved FROM credit`)
    .bind(userId, "", now).first();
  const pass = await db.prepare(`WITH ${AVAILABLE}
      SELECT kind, expires_at_ms, videos_limit - (SELECT COUNT(*) FROM charges c WHERE c.pass_id = p.pass_id) AS videos_left
      FROM pass_room p WHERE ?2 = '' AND starts_at_ms <= ?3 AND expires_at_ms > ?3
      ORDER BY kind = 'pro' DESC, has_room DESC, expires_at_ms LIMIT 1`).bind(userId, "", now).first();
  return {
    credits_remaining: credit.free + credit.reserved,
    credits_reserved: credit.reserved,
    pass: pass?.kind ?? null,
    pass_expires_at_ms: pass?.expires_at_ms ?? null,
    pass_videos_remaining: pass?.videos_left ?? null,
  };
}

export async function hasEndedPass(db, userId, now) {
  const row = await db.prepare("SELECT MAX(expires_at_ms) AS last FROM passes WHERE user_id = ?1").bind(userId).first();
  return row?.last != null && row.last <= now;
}

/**
 * For the future verified payment webhook. No route calls it: nobody can obtain a Pass over the network today.
 * The same payment reference never gives two Passes.
 */
export async function activatePaidPass(db, { userId, kind, paymentReference, now }) {
  const rule = PASSES[kind];
  if (!rule || !paymentReference) throw new Error("invalid_pass");
  await db.prepare(`INSERT INTO passes (pass_id, user_id, kind, videos_limit, starts_at_ms, expires_at_ms, payment_reference)
    VALUES (?1, ?2, ?3, ?4, ?5, ?6, ?7) ON CONFLICT (payment_reference) DO NOTHING`)
    .bind(crypto.randomUUID(), userId, kind, rule.videosLimit, now, now + rule.durationMs, paymentReference).run();
  const pass = await db.prepare("SELECT pass_id, user_id, kind FROM passes WHERE payment_reference = ?1").bind(paymentReference).first();
  if (pass.user_id !== userId || pass.kind !== kind) throw new Error("payment_conflict");
  return pass.pass_id;
}
