package com.example.yearmonthwheel.ui.wheel

import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 滚轮视图的视觉与交互配置。
 */
@Immutable
data class WheelPickerConfig(
    val visibleItemCount: Int = 5,
    val itemHeight: Dp = 48.dp,
    val selectedTextSize: TextUnit = 21.sp,
    val minScale: Float = 0.72f,
    val minAlpha: Float = 0.28f,
    val maxRotationX: Float = 16f,
    val horizontalAlignment: Alignment = Alignment.Center,
    val isCyclic: Boolean = false,
    val enableHapticFeedback: Boolean = true,
) {
    init {
        require(visibleItemCount >= 3 && visibleItemCount % 2 == 1) {
            "visibleItemCount must be an odd number >= 3, actual=$visibleItemCount"
        }
    }

    val halfVisibleCount: Int
        get() = visibleItemCount / 2

    val viewportHeight: Dp
        get() = itemHeight * visibleItemCount
}
