package com.example.yearmonthwheel.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class YearMonthValueTest {

    @Test(expected = IllegalArgumentException::class)
    fun `rejects month below 1`() {
        YearMonthValue(2026, 0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects month above 12`() {
        YearMonthValue(2026, 13)
    }

    @Test
    fun `compares year and month accurately`() {
        assertTrue(YearMonthValue(2025, 12) < YearMonthValue(2026, 1))
        assertTrue(YearMonthValue(2026, 4) > YearMonthValue(2026, 3))
        assertEquals(0, YearMonthValue(2026, 6).compareTo(YearMonthValue(2026, 6)))
    }

    @Test
    fun `calculates inclusive months span correctly`() {
        assertEquals(1, YearMonthValue(2026, 5).monthsUntilInclusive(YearMonthValue(2026, 5)))
        assertEquals(12, YearMonthValue(2026, 1).monthsUntilInclusive(YearMonthValue(2026, 12)))
        assertEquals(15, YearMonthValue(2025, 10).monthsUntilInclusive(YearMonthValue(2026, 12)))
        assertEquals(1, YearMonthValue(2026, 12).monthsUntilInclusive(YearMonthValue(2025, 1)))
    }

    @Test
    fun `clamps year into configured bounds`() {
        assertEquals(
            YearMonthValue(1990, 6),
            YearMonthValue(1980, 6).coerceYearIn(1990, 2026),
        )
        assertEquals(
            YearMonthValue(2026, 6),
            YearMonthValue(2035, 6).coerceYearIn(1990, 2026),
        )
    }
}
