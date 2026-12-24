// Link between a merchant and a partner. Commissions are calculated elsewhere (Part B), from
// merchant_partners and from payments.partner_id.

const CODE = /^[A-Z0-9]{4,24}$/;
const MAX_FAILURES_PER_HOUR = 10;

export const normaliseCode = (typed) => String(typed).toUpperCase().replace(/[\s-]/g, "");

/** The partner discount is for the first paid month: the first Pass Pro of this merchant or of this phone. */
export async function partnerOf(db, userId) {
  const row = await db.prepare(`SELECT m.partner_id, m.code, m.discount_percent, NOT EXISTS (
        SELECT 1 FROM payments p JOIN installations other ON other.user_id = p.user_id
        WHERE p.kind = 'pro' AND p.state = 'confirmed' AND (p.user_id = me.user_id OR other.device_mark = me.device_mark)
      ) AS first_month
      FROM merchant_partners m JOIN installations me ON me.user_id = m.user_id WHERE m.user_id = ?1`).bind(userId).first();
  return row && { partnerId: row.partner_id, code: row.code, discountPercent: row.discount_percent, firstMonth: row.first_month === 1 };
}

/** "recorded" | "already_linked" | "unknown_code" | "too_many_attempts". An existing link is never replaced. */
export async function enterCode(db, { userId, typed, now }) {
  const current = await partnerOf(db, userId);
  const code = normaliseCode(typed);
  if (current) return current.code === code ? "recorded" : "already_linked";
  const failures = await db.prepare("SELECT COUNT(*) AS n FROM partner_code_failures WHERE user_id = ?1 AND failed_at_ms > ?2")
    .bind(userId, now - 60 * 60 * 1000).first();
  if (failures.n >= MAX_FAILURES_PER_HOUR) return "too_many_attempts";
  if (CODE.test(code)) {
    await db.prepare(`INSERT INTO merchant_partners (user_id, partner_id, code, discount_percent, origin, recorded_at_ms)
        SELECT ?1, partner_id, code, discount_percent, 'entered', ?3 FROM partner_codes
        WHERE code = ?2 AND active = 1 AND (valid_until_ms IS NULL OR valid_until_ms > ?3)
        ON CONFLICT (user_id) DO NOTHING`).bind(userId, code, now).run();
    const linked = await partnerOf(db, userId);
    if (linked) return linked.code === code ? "recorded" : "already_linked";
  }
  await db.prepare("INSERT INTO partner_code_failures (user_id, failed_at_ms) VALUES (?1, ?2)").bind(userId, now).run();
  return "unknown_code";
}

/** Same phone, new installation: the partner keeps its merchant, and the code screen does not come back. */
export const inheritPartner = (db, { installationId, tokenHash, now }) => db.prepare(`
  INSERT INTO merchant_partners (user_id, partner_id, code, discount_percent, origin, recorded_at_ms)
  SELECT me.user_id, m.partner_id, m.code, m.discount_percent, 'same_phone', ?3
  FROM installations me
  JOIN installations other ON other.device_mark = me.device_mark AND other.user_id <> me.user_id
  JOIN merchant_partners m ON m.user_id = other.user_id
  WHERE me.installation_id = ?1 AND me.token_hash = ?2
  ORDER BY m.recorded_at_ms LIMIT 1
  ON CONFLICT (user_id) DO NOTHING`).bind(installationId, tokenHash, now);

/** Exceptional correction by the central system. No route calls it. The discount is not granted again. */
export async function correctPartner(db, { userId, newCode, reason, operator, now }) {
  const current = await partnerOf(db, userId);
  const target = await db.prepare("SELECT code FROM partner_codes WHERE code = ?1").bind(normaliseCode(newCode)).first();
  if (!current || !target || !reason || !operator) throw new Error("invalid_correction");
  await db.batch([
    db.prepare(`INSERT INTO partner_corrections (correction_id, user_id, old_code, new_code, reason, operator, corrected_at_ms)
        VALUES (?1, ?2, ?3, ?4, ?5, ?6, ?7)`).bind(crypto.randomUUID(), userId, current.code, target.code, reason, operator, now),
    db.prepare(`UPDATE merchant_partners SET code = ?2, recorded_at_ms = ?3,
        partner_id = (SELECT partner_id FROM partner_codes WHERE code = ?2),
        discount_percent = (SELECT discount_percent FROM partner_codes WHERE code = ?2) WHERE user_id = ?1`)
      .bind(userId, target.code, now),
  ]);
}
