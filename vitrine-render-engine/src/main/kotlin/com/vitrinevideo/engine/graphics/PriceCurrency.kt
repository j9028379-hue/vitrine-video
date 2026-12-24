package com.vitrinevideo.engine.graphics

/**
 * Currency the merchant chose next to the price. It is part of the answer ("2 500 NGN"), so every
 * montage shows it; a template's own currency is only a fallback for an amount written alone.
 */
object PriceCurrency {
    val CODES = listOf("XOF", "XAF", "NGN", "GHS", "GNF", "KES", "RWF", "UGX", "TZS", "ZAR", "ZMW")
    private const val AMOUNT_END = "([0-9])([ \\u00A0]*)"
    private val word = "(" + CODES.joinToString("|") + "|F ?CFA|CFA|F)"
    private val written = Regex(AMOUNT_END + word + "(?![\\p{L}])", RegexOption.IGNORE_CASE)
    private val closing = Regex(AMOUNT_END + word + "$", RegexOption.IGNORE_CASE)

    fun isWritten(price: String): Boolean = written.containsMatchIn(price)

    /** The currency that ends this text, exactly as written, or null. */
    fun atEnd(price: String): String? = closing.find(price)?.groupValues?.get(3)
}
