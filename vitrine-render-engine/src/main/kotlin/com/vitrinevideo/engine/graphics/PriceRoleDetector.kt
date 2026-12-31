package com.vitrinevideo.engine.graphics

import com.vitrinevideo.engine.interpreter.TextWindowSpec

/**
 * Commercial role detection for the Motion price badge and masked reveals
 * (founder order §4–§5): a price is recognised by resolved commercial roles —
 * contract price flags, price field keys, the T4 `prix` text kind, or a
 * standalone price-shaped line — never by `fieldKey == "prix"` alone.
 *
 * Safety prime directive: never badge (or progressively reveal) the wrong
 * information. Every rule requires at least one digit, phone-shaped lines
 * are refused as prices, and free-text sentences containing an amount are
 * not badged by the text-pattern rule.
 */
object PriceRoleDetector {

    private val PRICE_KEYS = setOf("prix", "montant", "price", "tarif", "amount")
    private val PHONE_KEYS = setOf(
        "telephone", "tel", "phone", "contact", "whatsapp", "numero", "mobile"
    )
    private val CURRENCY_TOKENS = listOf("F CFA", "FCFA", "XOF", "USD", "EUR", "€", "$")

    /** True when this resolved line must carry the orange price badge. */
    fun isPriceWindow(spec: TextWindowSpec, line: String): Boolean {
        if (line.none { it.isDigit() }) return false
        if (isPhoneLike(line) && !hasCurrencyToken(line)) return false
        if (spec.groupNumericPrice) return true
        if (spec.appendCurrencyWhenAbsent != null) return true
        if (spec.pricePrefixWhenAbsent != null) return true
        if (spec.textKind == "prix") return true
        if (normaliseKey(spec.fieldKey) in PRICE_KEYS) return true
        return isStandalonePriceText(line)
    }

    /** True when this resolved line is a phone/WhatsApp number eligible for masked assembly. */
    fun isPhoneWindow(spec: TextWindowSpec, line: String): Boolean {
        if (!isPhoneLike(line)) return false
        return spec.skipAutoWhatsappPrefix || normaliseKey(spec.fieldKey) in PHONE_KEYS
    }

    /**
     * Phone-shaped text: at least seven digits and only phone characters.
     * A city or a name returned by a contact-or-city binding is never phone-like.
     */
    fun isPhoneLike(text: String): Boolean {
        val t = text.trim()
        if (t.count { it.isDigit() } < 7) return false
        if (hasCurrencyToken(t)) return false
        return t.all { ch ->
            ch.isDigit() || ch == ' ' || ch == '+' || ch == '-' || ch == '.' ||
                ch == '/' || ch == '(' || ch == ')'
        }
    }

    /**
     * Standalone price-shaped line (no commercial role signal): a currency
     * token plus digits, and at most three leftover letters once currency
     * tokens are removed — sentences mentioning an amount never qualify.
     */
    fun isStandalonePriceText(text: String): Boolean {
        val t = text.trim()
        if (t.none { it.isDigit() }) return false
        if (!hasCurrencyToken(t)) return false
        var rest = t.uppercase()
        for (token in CURRENCY_TOKENS) rest = rest.replace(token, " ")
        return rest.count { it.isLetter() } <= 3
    }

    fun hasCurrencyToken(text: String): Boolean {
        val upper = text.uppercase()
        return CURRENCY_TOKENS.any { upper.contains(it) }
    }

    /** Lowercase + accent-folded field key (identifiers stay intact). */
    fun normaliseKey(key: String): String = key.trim().lowercase().map { c ->
        when (c) {
            'é', 'è', 'ê', 'ë' -> 'e'
            'à', 'â', 'ä' -> 'a'
            'î', 'ï' -> 'i'
            'ô', 'ö' -> 'o'
            'ù', 'û', 'ü' -> 'u'
            'ç' -> 'c'
            else -> c
        }
    }.joinToString("")
}
