package com.example.yearmonthwheel.model

import androidx.compose.runtime.Immutable
import java.util.Calendar

/**
 * 纯 Kotlin 不可变年月值对象，避免低版本 Android (API 24-25) 对 java.time.YearMonth 的依赖限制。
 */
@Immutable
data class YearMonthValue(
    val year: Int,
    val month: Int,
) : Comparable<YearMonthValue> {

    init {
        require(month in MIN_MONTH..MAX_MONTH) {
            "Month must be between $MIN_MONTH and $MAX_MONTH, actual=$month"
        }
    }

    fun toTotalMonths(): Int = year * MONTHS_PER_YEAR + (month - 1)

    /**
     * 计算与目标年月之间的包含式总月数（至少为 1）。
     */
    fun monthsUntilInclusive(other: YearMonthValue): Int {
        val diff = other.toTotalMonths() - toTotalMonths()
        return (diff + 1).coerceAtLeast(1)
    }

    fun coerceYearIn(minYear: Int, maxYear: Int): YearMonthValue {
        require(minYear <= maxYear) { "minYear ($minYear) must be <= maxYear ($maxYear)" }
        val clampedYear = year.coerceIn(minYear, maxYear)
        return if (clampedYear == year) this else copy(year = clampedYear)
    }

    override fun compareTo(other: YearMonthValue): Int {
        val yearComparison = year.compareTo(other.year)
        return if (yearComparison != 0) yearComparison else month.compareTo(other.month)
    }

    companion object {
        const val DEFAULT_MIN_YEAR = 1990
        const val MIN_MONTH = 1
        const val MAX_MONTH = 12
        const val MONTHS_PER_YEAR = 12

        fun current(calendar: Calendar = Calendar.getInstance()): YearMonthValue {
            return YearMonthValue(
                year = calendar.get(Calendar.YEAR),
                month = calendar.get(Calendar.MONTH) + 1,
            )
        }
    }
}
