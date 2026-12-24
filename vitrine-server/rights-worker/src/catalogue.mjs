// Same closed list as EventCatalogue.kt. Both are compared with docs/engineering/server-contract-1.1.0.json.
const UUID = /^[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}$/i;
const ID = /^[A-Za-z0-9_-]{8,80}$/;

export const patterns = {
  uuid: UUID,
  id: ID,
  // 32 random bytes or more, written in base64url.
  token: /^[A-Za-z0-9_-]{43,128}$/,
  version: /^[A-Za-z0-9._+-]{1,40}$/,
};

const attributePatterns = {
  creation_id: UUID,
  video_id: UUID,
  transaction_id: ID,
  template_id: /^[A-Z][A-Z0-9._-]{1,47}$/,
  scene: /^[1-4]$/,
  output: /^(save|share)$/,
  reason: /^[a-z][a-z_]{1,39}$/,
};

const creation = ["creation_id", "template_id"];
const output = ["output", "video_id"];
export const eventAttributes = {
  "app.opened": [],
  "template.selected": creation,
  "scene.accepted": [...creation, "scene"],
  "creation.quit": creation,
  "creation.restarted": creation,
  "render.requested": creation,
  "video.rendered": creation,
  "render.failed": creation,
  "video.save_requested": [],
  "video.saved": [],
  "video.share_requested": [],
  "video.share_target_selected": [],
  "output.accepted": [],
  "output.operation_failed": [],
  "output.blocked": ["reason", ...output],
  "output.authorization_requested": output,
  "output.authorization_failed": ["reason", ...output],
  "output.authorized": [...output, "transaction_id"],
  "output.refused": ["reason", ...output],
  "output.completed": [...output, "transaction_id"],
  "output.not_completed": [...output, "transaction_id"],
};

const eventFields = [
  "event_id", "event_type", "category", "sequence", "occurred_at_ms", "installation_id", "local_user_id",
  "app_version", "rights_source", "operation_id", "attributes",
];

/** Reason of refusal, or null when the event is acceptable. */
export function eventProblem(event, installation) {
  if (Object.keys(event).some((name) => !eventFields.includes(name))) return "unknown_field";
  const allowed = Object.hasOwn(eventAttributes, event.event_type) ? eventAttributes[event.event_type] : null;
  if (!allowed) return "unknown_event";
  if (event.installation_id !== installation.installation_id) return "wrong_installation";
  if (event.local_user_id !== null && event.local_user_id !== installation.local_user_id) return "wrong_local_user";
  if (!Number.isSafeInteger(event.sequence) || !Number.isSafeInteger(event.occurred_at_ms)) return "invalid_event";
  if (!["local_test", "server"].includes(event.rights_source)) return "invalid_event";
  if (!patterns.version.test(event.app_version) || !/^[a-z_]{1,40}$/.test(event.category)) return "invalid_event";
  if (event.operation_id !== null && !patterns.id.test(event.operation_id)) return "invalid_event";
  const attributes = event.attributes;
  if (!attributes || typeof attributes !== "object" || Array.isArray(attributes)) return "invalid_event";
  const valid = Object.entries(attributes).every(([name, value]) =>
    allowed.includes(name) && typeof value === "string" && attributePatterns[name].test(value));
  return valid ? null : "invalid_attribute";
}
