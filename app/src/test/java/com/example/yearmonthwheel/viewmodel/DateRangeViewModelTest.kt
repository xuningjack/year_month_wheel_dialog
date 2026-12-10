package com.example.yearmonthwheel.viewmodel

import com.example.yearmonthwheel.model.PickerTarget
import com.example.yearmonthwheel.model.YearMonthValue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DateRangeViewModelTest {

    private fun createViewModel(now: YearMonthValue = YearMonthValue(2026, 12)): DateRangeViewModel {
        return DateRangeViewModel(nowProvider = { now })
    }

    @Test
    fun `initial state starts from January to current month`() {
        val vm = createViewModel(YearMonthValue(2026, 10))
        val state = vm.uiState.value

        assertEquals(1990, state.minYear)
        assertEquals(2026, state.maxYear)
        assertEquals(YearMonthValue(2026, 1), state.startDate)
        assertEquals(YearMonthValue(2026, 10), state.endDate)
        assertEquals(10, state.totalMonthsInclusive)
        assertNull(state.activePickerTarget)
    }

    @Test
    fun `selecting start after end adjusts end automatically`() {
        val vm = createViewModel(YearMonthValue(2026, 6))

        vm.openPicker(PickerTarget.START)
        vm.onDateConfirmed(YearMonthValue(2026, 9))

        val state = vm.uiState.value
        assertEquals(YearMonthValue(2026, 9), state.startDate)
        assertEquals(YearMonthValue(2026, 9), state.endDate)
        assertTrue(state.rangeAdjustedNotice)
        assertNull(state.activePickerTarget)
    }

    @Test
    fun `selecting end before start adjusts start automatically`() {
        val vm = createViewModel(YearMonthValue(2026, 8))

        vm.openPicker(PickerTarget.START)
        vm.onDateConfirmed(YearMonthValue(2025, 6))
        vm.openPicker(PickerTarget.END)
        vm.onDateConfirmed(YearMonthValue(2024, 3))

        val state = vm.uiState.value
        assertEquals(YearMonthValue(2024, 3), state.startDate)
        assertEquals(YearMonthValue(2024, 3), state.endDate)
        assertTrue(state.rangeAdjustedNotice)
    }

    @Test
    fun `confirming date clamps out of range year and dismisses dialog`() {
        val vm = createViewModel(YearMonthValue(2026, 12))

        vm.openPicker(PickerTarget.START)
        vm.onDateConfirmed(YearMonthValue(1975, 4))

        val state = vm.uiState.value
        assertEquals(YearMonthValue(1990, 4), state.startDate)
        assertFalse(state.rangeAdjustedNotice)
        assertNull(state.activePickerTarget)
    }

    @Test
    fun `reset preserves wheel toggles while restoring dates`() {
        val vm = createViewModel(YearMonthValue(2026, 12))
        vm.onToggleMonthCyclic(true)
        vm.onToggleHapticFeedback(false)
        vm.openPicker(PickerTarget.START)
        vm.onDateConfirmed(YearMonthValue(2020, 5))

        vm.resetToDefault()
        val state = vm.uiState.value

        assertEquals(YearMonthValue(2026, 1), state.startDate)
        assertEquals(YearMonthValue(2026, 12), state.endDate)
        assertTrue(state.isMonthCyclic)
        assertFalse(state.isHapticFeedbackEnabled)
    }
}
