package com.vitrinevideo.app.foundation.cloud

import org.json.JSONObject

/** Steps the server may ask for during a purchase. The screens are NOT built yet: the simulated Pass stays in place. */
enum class PurchaseStep(val wire: String) {
    PARTNER_CODE_ENTRY("partner_code_entry"),
    PARTNER_CODE_ACCEPTED("partner_code_accepted"),
    PARTNER_CODE_REJECTED("partner_code_rejected"),
    PAYMENT_METHODS("payment_methods"),
    PAYMENT_PENDING("payment_pending"),
    PAYMENT_SUCCEEDED("payment_succeeded"),
    PAYMENT_FAILED("payment_failed"),
    PAYMENT_UNDER_REVIEW("payment_under_review"),
    PAYMENT_UNAVAILABLE("payment_unavailable")
}

data class PurchaseQuote(val currencyLabel: String, val amount: Long, val discount: Long, val amountDue: Long)
data class PartnerLink(val code: String, val discountPercent: Int, val discountAvailable: Boolean)
/** [fields] is what the merchant types: "phone", "otp". */
data class PaymentMethod(val methodId: String, val label: String, val fields: List<String>)
data class PurchaseState(
    /** May differ from the one asked: a payment still running is shown first. */
    val checkoutId: String,
    val step: PurchaseStep,
    val reason: String?,
    val quote: PurchaseQuote?,
    val partner: PartnerLink?,
    val methods: List<PaymentMethod>
)

object PurchaseContract {
    val MERCHANT_FIELDS = setOf("phone", "otp")
    private val ID = Regex("[A-Za-z0-9_-]{8,80}")

    /** Null when anything is unknown or inconsistent: show "try again", never a success. */
    fun parse(raw: String): PurchaseState? = runCatching {
        val json = JSONObject(raw)
        require(json.getString("contract") == CloudContract.VERSION)
        val stepName = json.getString("step")
        val step = PurchaseStep.values().first { it.wire == stepName }
        val quote = json.optJSONObject("quote")?.let {
            PurchaseQuote(it.getString("currency_label"), it.getLong("amount"), it.getLong("discount"), it.getLong("amount_due"))
        }
        if (quote != null) require(quote.amountDue > 0 && quote.discount >= 0 && quote.amount - quote.discount == quote.amountDue)
        val rows = json.getJSONArray("methods")
        val methods = (0 until rows.length()).map { index ->
            val row = rows.getJSONObject(index)
            val fields = row.getJSONArray("fields")
            PaymentMethod(row.getString("method_id"), row.getString("label"), (0 until fields.length()).map { fields.getString(it) })
        }
        require(methods.all { MERCHANT_FIELDS.containsAll(it.fields) })
        if (step == PurchaseStep.PAYMENT_METHODS) require(quote != null && methods.isNotEmpty())
        val partner = json.optJSONObject("partner")?.let {
            PartnerLink(it.getString("code"), it.getInt("discount_percent"), it.getBoolean("discount_available"))
        }
        if (step == PurchaseStep.PARTNER_CODE_ACCEPTED) require(partner != null)
        if (step == PurchaseStep.PAYMENT_SUCCEEDED) require(json.getJSONObject("payment").getString("state") == "confirmed")
        PurchaseState(
            json.getString("checkout_id").also { require(ID.matches(it)) }, step,
            json.opt("reason") as? String, quote, partner, methods
        )
    }.getOrNull()
}
