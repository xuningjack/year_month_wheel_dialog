package com.example.yearmonthwheel.model

import androidx.compose.runtime.Immutable

enum class PickerTarget {
    START,
    END,
}

@Immutable
data class DateRangeUiState(
    val minYear: Int,
    val maxYear: Int,
    val startDate: YearMonthValue,
    val endDate: YearMonthValue,
    val activePickerTarget: PickerTarget? = null,
    val isMonthCyclic: Boolean = false,
    val isHapticFeedbackEnabled: Boolean = true,
    val rangeAdjustedNotice: Boolean = false,
) {
    val years: List<Int> = (minYear..maxYear).toList()

    val months: List<Int> = (YearMonthValue.MIN_MONTH..YearMonthValue.MAX_MONTH).toList()

    val totalMonthsInclusive: Int
        get() = startDate.monthsUntilInclusive(endDate)

    val durationYears: Int
        get() = totalMonthsInclusive / YearMonthValue.MONTHS_PER_YEAR

    val durationRemainingMonths: Int
        get() = totalMonthsInclusive % YearMonthValue.MONTHS_PER_YEAR

    val activeInitialValue: YearMonthValue
        get() = when (activePickerTarget) {
            PickerTarget.START -> startDate
            PickerTarget.END -> endDate
            null -> startDate
        }
}
