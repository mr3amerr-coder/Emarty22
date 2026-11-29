package com.zero.amaraty.domain.money

/** Converts Arabic-Indic (٠-٩) and Persian (۰-۹) digits to ASCII digits. Everything else is untouched. */
object DigitNormalizer {
    fun toWestern(value: String): String = buildString(value.length) {
        value.forEach { char ->
            append(
                when (char) {
                    in '٠'..'٩' -> '0' + (char - '٠')
                    in '۰'..'۹' -> '0' + (char - '۰')
                    else -> char
                },
            )
        }
    }

    /** Renders ASCII digits as Arabic-Indic digits and `,` `.` as the Arabic grouping/decimal separators. */
    fun toArabicIndic(value: String): String = buildString(value.length) {
        value.forEach { char ->
            append(
                when (char) {
                    in '0'..'9' -> '٠' + (char - '0')
                    ',' -> '٬'
                    '.' -> '٫'
                    else -> char
                },
            )
        }
    }
}
