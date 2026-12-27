/**
 * Payment providers. EMPTY ON PURPOSE: none is chosen, so no payment can be made.
 *
 * One provider = one entry { name: adapter }. Its keys come from Worker secrets, never from the app or from git.
 *
 * adapter.listMethods({ country, currency }, env)
 *   -> [{ code, label, fields }]           fields: what the merchant types in the app, "phone" and/or "otp"
 * adapter.createPayment({ paymentId, methodCode, country, currency, amount, fields }, env)
 *   -> { state: "pending", providerReference } or { state: "failed", reason }
 *   paymentId is the idempotency key. When the answer is unknown it must throw, never return "failed".
 * adapter.fetchPayment({ paymentId, providerReference }, env)
 *   -> { state: "pending" | "failed" | "not_found" | "confirmed", paymentId, providerReference, amount, currency, reason }
 *   the official answer, asked by our server to the provider.
 * adapter.readWebhook({ headers, body }, env)
 *   -> { paymentId } when the signature is valid, otherwise null.
 */
export const providers = Object.freeze({});
