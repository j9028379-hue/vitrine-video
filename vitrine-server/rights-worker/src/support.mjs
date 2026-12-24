// Where the merchant reaches us. Public: it holds no secret and needs no identity.
import { check } from "./http.mjs";

const NUMBER = /^[1-9][0-9]{7,14}$/;
const EMAIL = /^[A-Za-z0-9._+-]{1,64}@[A-Za-z0-9-]+(\.[A-Za-z0-9-]+)+$/;

function linkOf({ kind, target, first_message: message }) {
  switch (kind) {
    case "whatsapp": return NUMBER.test(target) ? `https://wa.me/${target}${message ? `?text=${encodeURIComponent(message)}` : ""}` : null;
    case "phone": return NUMBER.test(target) ? `tel:+${target}` : null;
    case "email": return EMAIL.test(target) ? `mailto:${target}` : null;
    case "link": {
      const url = URL.parse(target);
      return url?.protocol === "https:" && !url.username && !url.password && !url.port && url.hostname.includes(".") ? url.href : null;
    }
    default: return null;
  }
}

/** support: null means "closed on purpose". A wrong setting is an error, so phones keep their last valid link. */
export async function readSupport(db) {
  const setting = await db.prepare("SELECT * FROM support_settings ORDER BY revision DESC LIMIT 1").first();
  check(setting, "support_not_configured", 503);
  if (setting.kind === "off") return { support: null };
  const url = linkOf(setting);
  check(url, "support_misconfigured", 503);
  const promise = setting.promise_fr ? { fr: setting.promise_fr, en: setting.promise_en } : null;
  return { support: { revision: setting.revision, kind: setting.kind, url, promise } };
}
