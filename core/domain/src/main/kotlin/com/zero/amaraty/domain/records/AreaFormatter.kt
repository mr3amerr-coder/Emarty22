package com.zero.amaraty.domain.records

import com.zero.amaraty.domain.money.DigitNormalizer

/** Formats an area stored as integer hundredths of a square metre, e.g. 8750 -> "87.5". */
object AreaFormatter {
    fun format(hundredths: Long, useArabicDigits: Boolean = false): String {
        require(hundredths >= 0L) { "Area must not be negative" }
        val whole = hundredths / 100
        val fraction = (hundredths % 100).toInt()
        val text = when {
            fraction == 0 -> whole.toString()
            fraction % 10 == 0 -> "$whole.${fraction / 10}"
            else -> "$whole.${fraction.toString().padStart(2, '0')}"
        }
        return if (useArabicDigits) DigitNormalizer.toArabicIndic(text) else text
    }
}
