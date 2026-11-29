package com.zero.amaraty.ui

import com.zero.amaraty.domain.money.DigitNormalizer

/** Renders ASCII digits in [text] as Arabic-Indic digits when [arabic] is true; other characters are untouched. */
fun localizeDigits(text: String, arabic: Boolean): String =
    if (!arabic) text else text.map { if (it in '0'..'9') '٠' + (it - '0') else it }.joinToString("")

fun localizeNumber(value: Long, arabic: Boolean): String = localizeDigits(value.toString(), arabic)

/** Unit numbers are stored with Western digits so "١٠١" and "101" cannot both exist in one property. */
fun normalizeUnitNumber(raw: String): String = DigitNormalizer.toWestern(raw.trim())
