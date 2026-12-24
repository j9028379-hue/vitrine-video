export const CONTRACT = "1.2";

/** A request refused on purpose, with a code the phone can log. */
export class Refusal extends Error {
  constructor(status, code) { super(code); this.status = status; this.code = code; }
}
export const check = (condition, code = "invalid_request", status = 400) => { if (!condition) throw new Refusal(status, code); };
export const isObject = (value) => value !== null && typeof value === "object" && !Array.isArray(value);
export const reply = (body, status = 200) => new Response(JSON.stringify({ contract: CONTRACT, ...body }), {
  status, headers: { "content-type": "application/json; charset=utf-8", "cache-control": "no-store" },
});

const MAX_BODY_BYTES = 256 * 1024;
export async function readText(request) {
  check(Number(request.headers.get("content-length") ?? 0) <= MAX_BODY_BYTES, "too_large", 413);
  const text = await request.text();
  check(new TextEncoder().encode(text).length <= MAX_BODY_BYTES, "too_large", 413);
  return text;
}
