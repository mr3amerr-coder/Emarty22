package com.zero.amaraty.domain.records

import com.zero.amaraty.domain.money.DigitNormalizer
import com.zero.amaraty.domain.money.MoneyParseResult
import com.zero.amaraty.domain.money.MoneyParser

/** Reasons a form field can be rejected. The UI maps each one to a localized message. */
enum class FieldIssue {
    REQUIRED,
    TOO_LONG,
    NOT_A_WHOLE_NUMBER,
    OUT_OF_RANGE,
    INVALID_AREA,
}

sealed interface FieldResult<out T> {
    data class Valid<T>(val value: T) : FieldResult<T>
    data class Invalid(val issue: FieldIssue) : FieldResult<Nothing>
}

fun FieldResult<*>.issueOrNull(): FieldIssue? = (this as? FieldResult.Invalid)?.issue

/** Pure form validation for property and unit records. No Android dependencies. */
object RecordValidator {
    const val MAX_NAME_LENGTH = 80
    const val MAX_PLACE_LENGTH = 60
    const val MAX_UNIT_NUMBER_LENGTH = 20
    const val MAX_FLOORS = 200
    const val MIN_FLOOR_NUMBER = -5
    const val MAX_ALLOCATION_WEIGHT = 1_000_000L

    /** Largest accepted area: 1,000,000 m², stored as hundredths. */
    const val MAX_AREA_HUNDREDTHS = 100_000_000L

    fun requiredText(raw: String, maxLength: Int): FieldResult<String> {
        val text = raw.trim()
        return when {
            text.isEmpty() -> FieldResult.Invalid(FieldIssue.REQUIRED)
            text.length > maxLength -> FieldResult.Invalid(FieldIssue.TOO_LONG)
            else -> FieldResult.Valid(text)
        }
    }

    fun optionalText(raw: String, maxLength: Int): FieldResult<String?> {
        val text = raw.trim()
        return when {
            text.isEmpty() -> FieldResult.Valid(null)
            text.length > maxLength -> FieldResult.Invalid(FieldIssue.TOO_LONG)
            else -> FieldResult.Valid(text)
        }
    }

    /** Whole number accepting Arabic or Western digits; no separators, signs only when [range] allows negatives. */
    fun wholeNumber(raw: String, range: LongRange): FieldResult<Long> {
        val text = DigitNormalizer.toWestern(raw.trim())
        if (text.isEmpty()) return FieldResult.Invalid(FieldIssue.REQUIRED)
        val negative = text.startsWith('-')
        val digits = if (negative) text.drop(1) else text
        if (digits.isEmpty() || !digits.all { it in '0'..'9' }) {
            return FieldResult.Invalid(FieldIssue.NOT_A_WHOLE_NUMBER)
        }
        if (digits.length > MAX_DIGITS) return FieldResult.Invalid(FieldIssue.OUT_OF_RANGE)
        val value = digits.toLong().let { if (negative) -it else it }
        return if (value in range) FieldResult.Valid(value) else FieldResult.Invalid(FieldIssue.OUT_OF_RANGE)
    }

    fun optionalWholeNumber(raw: String, range: LongRange): FieldResult<Long?> {
        if (raw.isBlank()) return FieldResult.Valid(null)
        return when (val result = wholeNumber(raw, range)) {
            is FieldResult.Valid -> FieldResult.Valid(result.value)
            is FieldResult.Invalid -> result
        }
    }

    /**
     * Optional area in square metres, returned as integer hundredths of a square metre.
     * Uses the exact money parser (two decimal places, no floating point), so the same
     * separator rules apply: ambiguous input such as "1,234" is rejected.
     */
    fun optionalAreaHundredths(raw: String): FieldResult<Long?> {
        if (raw.isBlank()) return FieldResult.Valid(null)
        return when (val parsed = MoneyParser.parse(raw)) {
            is MoneyParseResult.Failure -> FieldResult.Invalid(FieldIssue.INVALID_AREA)
            is MoneyParseResult.Success -> {
                val hundredths = parsed.money.piasters
                if (hundredths in 1..MAX_AREA_HUNDREDTHS) {
                    FieldResult.Valid(hundredths)
                } else {
                    FieldResult.Invalid(FieldIssue.INVALID_AREA)
                }
            }
        }
    }

    private const val MAX_DIGITS = 15
}
