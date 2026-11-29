package com.zero.amaraty.domain

import com.zero.amaraty.domain.money.DigitNormalizer
import com.zero.amaraty.domain.records.FieldIssue
import com.zero.amaraty.domain.records.FieldResult
import com.zero.amaraty.domain.records.RecordValidator
import org.junit.Assert.assertEquals
import org.junit.Test

class RecordValidatorTest {
    @Test
    fun normalizesArabicIndicAndPersianDigits() {
        assertEquals("0123456789", DigitNormalizer.toWestern("٠١٢٣٤٥٦٧٨٩"))
        assertEquals("0123456789", DigitNormalizer.toWestern("۰۱۲۳۴۵۶۷۸۹"))
        assertEquals("A-12 ج", DigitNormalizer.toWestern("A-١٢ ج"))
    }

    @Test
    fun requiredTextTrimsAndEnforcesLength() {
        assertEquals(FieldResult.Valid("عمارة النور"), RecordValidator.requiredText("  عمارة النور  ", 80))
        assertEquals(FieldResult.Invalid(FieldIssue.REQUIRED), RecordValidator.requiredText("   ", 80))
        assertEquals(FieldResult.Invalid(FieldIssue.TOO_LONG), RecordValidator.requiredText("abcdef", 5))
    }

    @Test
    fun optionalTextTurnsBlankIntoNull() {
        assertEquals(FieldResult.Valid(null), RecordValidator.optionalText("  ", 10))
        assertEquals(FieldResult.Valid("القاهرة"), RecordValidator.optionalText(" القاهرة ", 10))
        assertEquals(FieldResult.Invalid(FieldIssue.TOO_LONG), RecordValidator.optionalText("12345678901", 10))
    }

    @Test
    fun wholeNumberAcceptsArabicDigitsAndRange() {
        assertEquals(FieldResult.Valid(12L), RecordValidator.wholeNumber("١٢", 0L..200L))
        assertEquals(FieldResult.Valid(-2L), RecordValidator.wholeNumber("-2", -5L..200L))
        assertEquals(FieldResult.Invalid(FieldIssue.OUT_OF_RANGE), RecordValidator.wholeNumber("201", 0L..200L))
        assertEquals(FieldResult.Invalid(FieldIssue.OUT_OF_RANGE), RecordValidator.wholeNumber("-6", -5L..200L))
        assertEquals(FieldResult.Invalid(FieldIssue.NOT_A_WHOLE_NUMBER), RecordValidator.wholeNumber("1.5", 0L..200L))
        assertEquals(FieldResult.Invalid(FieldIssue.NOT_A_WHOLE_NUMBER), RecordValidator.wholeNumber("-", 0L..200L))
        assertEquals(FieldResult.Invalid(FieldIssue.NOT_A_WHOLE_NUMBER), RecordValidator.wholeNumber("12a", 0L..200L))
        assertEquals(FieldResult.Invalid(FieldIssue.REQUIRED), RecordValidator.wholeNumber("", 0L..200L))
    }

    @Test
    fun hugeWholeNumberIsRangeErrorNotACrash() {
        assertEquals(
            FieldResult.Invalid(FieldIssue.OUT_OF_RANGE),
            RecordValidator.wholeNumber("99999999999999999999999999", 0L..200L),
        )
    }

    @Test
    fun optionalWholeNumberAllowsBlank() {
        assertEquals(FieldResult.Valid(null), RecordValidator.optionalWholeNumber("", 1L..200L))
        assertEquals(FieldResult.Valid(5L), RecordValidator.optionalWholeNumber("٥", 1L..200L))
        assertEquals(FieldResult.Invalid(FieldIssue.OUT_OF_RANGE), RecordValidator.optionalWholeNumber("0", 1L..200L))
    }

    @Test
    fun areaIsStoredAsExactHundredths() {
        assertEquals(FieldResult.Valid(null), RecordValidator.optionalAreaHundredths(""))
        assertEquals(FieldResult.Valid(8_750L), RecordValidator.optionalAreaHundredths("87.5"))
        assertEquals(FieldResult.Valid(8_750L), RecordValidator.optionalAreaHundredths("٨٧٫٥٠"))
        assertEquals(FieldResult.Valid(12_034L), RecordValidator.optionalAreaHundredths("120.34"))
    }

    @Test
    fun areaRejectsZeroNegativeAmbiguousAndHugeValues() {
        assertEquals(FieldResult.Invalid(FieldIssue.INVALID_AREA), RecordValidator.optionalAreaHundredths("0"))
        assertEquals(FieldResult.Invalid(FieldIssue.INVALID_AREA), RecordValidator.optionalAreaHundredths("-5"))
        assertEquals(FieldResult.Invalid(FieldIssue.INVALID_AREA), RecordValidator.optionalAreaHundredths("1,234"))
        assertEquals(FieldResult.Invalid(FieldIssue.INVALID_AREA), RecordValidator.optionalAreaHundredths("90 م"))
        assertEquals(FieldResult.Invalid(FieldIssue.INVALID_AREA), RecordValidator.optionalAreaHundredths("1000000.01"))
        assertEquals(FieldResult.Valid(100_000_000L), RecordValidator.optionalAreaHundredths("1000000"))
    }
}

class AreaFormatterTest {
    @Test
    fun formatsHundredthsWithoutTrailingZeros() {
        assertEquals("87", com.zero.amaraty.domain.records.AreaFormatter.format(8_700L))
        assertEquals("87.5", com.zero.amaraty.domain.records.AreaFormatter.format(8_750L))
        assertEquals("120.34", com.zero.amaraty.domain.records.AreaFormatter.format(12_034L))
        assertEquals("0.05", com.zero.amaraty.domain.records.AreaFormatter.format(5L))
        assertEquals("٨٧٫٥", com.zero.amaraty.domain.records.AreaFormatter.format(8_750L, useArabicDigits = true))
    }
}
