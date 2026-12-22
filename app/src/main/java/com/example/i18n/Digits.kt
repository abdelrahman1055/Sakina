package com.example.i18n

import java.util.Locale

/**
 * One rule for every number the app prints: Latin digits in both languages, because that is what
 * the published scales use and what people here read. Quoted source text may carry its own
 * numerals; anything the app generates goes through here, so the rule lives in one place.
 */
object Digits {

    fun number(value: Int): String = value.toString()

    /** Fills a single %d in a template with a Latin-digit number. */
    fun text(template: String, value: Int): String = template.replace("%d", number(value))

    fun decimal(value: Double, decimals: Int = 1): String =
        String.format(Locale.US, "%." + decimals + "f", value)
}
