package com.example.yearmonthwheel.viewmodel

import androidx.lifecycle.ViewModel
import com.example.yearmonthwheel.model.DateRangeUiState
import com.example.yearmonthwheel.model.PickerTarget
import com.example.yearmonthwheel.model.YearMonthValue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * 负责管理起止年月区间状态、弹窗开关以及起止范围合法性约束。
 * 通过 ViewModel 生命周期天然支持横竖屏旋转、深浅色切换与折叠屏配置变更。
 */
class DateRangeViewModel(
    private val nowProvider: () -> YearMonthValue = { YearMonthValue.current() },
) : ViewModel() {

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<DateRangeUiState> = _uiState.asStateFlow()

    fun openPicker(target: PickerTarget) {
        _uiState.update { state ->
            state.copy(
                activePickerTarget = target,
                rangeAdjustedNotice = false,
            )
        }
    }

    fun dismissPicker() {
        _uiState.update { it.copy(activePickerTarget = null) }
    }

    fun onDateConfirmed(selected: YearMonthValue) {
        _uiState.update { state ->
            val clamped = selected.coerceYearIn(state.minYear, state.maxYear)
            when (state.activePickerTarget) {
                PickerTarget.START -> {
                    val adjustedEnd = if (clamped > state.endDate) clamped else state.endDate
                    state.copy(
                        startDate = clamped,
                        endDate = adjustedEnd,
                        activePickerTarget = null,
                        rangeAdjustedNotice = clamped > state.endDate,
                    )
                }

                PickerTarget.END -> {
                    val adjustedStart = if (clamped < state.startDate) clamped else state.startDate
                    state.copy(
                        startDate = adjustedStart,
                        endDate = clamped,
                        activePickerTarget = null,
                        rangeAdjustedNotice = clamped < state.startDate,
                    )
                }

                null -> state
            }
        }
    }

    fun onToggleMonthCyclic(enabled: Boolean) {
        _uiState.update { it.copy(isMonthCyclic = enabled) }
    }

    fun onToggleHapticFeedback(enabled: Boolean) {
        _uiState.update { it.copy(isHapticFeedbackEnabled = enabled) }
    }

    fun resetToDefault() {
        _uiState.update { current ->
            createInitialState().copy(
                isMonthCyclic = current.isMonthCyclic,
                isHapticFeedbackEnabled = current.isHapticFeedbackEnabled,
            )
        }
    }

    fun dismissAdjustedNotice() {
        _uiState.update { it.copy(rangeAdjustedNotice = false) }
    }

    private fun createInitialState(): DateRangeUiState {
        val now = nowProvider()
        val maxYear = maxOf(now.year, YearMonthValue.DEFAULT_MIN_YEAR)
        val clampedNow = now.coerceYearIn(YearMonthValue.DEFAULT_MIN_YEAR, maxYear)
        val defaultStart = YearMonthValue(year = clampedNow.year, month = YearMonthValue.MIN_MONTH)
        return DateRangeUiState(
            minYear = YearMonthValue.DEFAULT_MIN_YEAR,
            maxYear = maxYear,
            startDate = defaultStart,
            endDate = clampedNow,
        )
    }
}
