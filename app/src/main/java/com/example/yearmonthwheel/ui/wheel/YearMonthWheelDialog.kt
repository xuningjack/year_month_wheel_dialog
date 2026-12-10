package com.example.yearmonthwheel.ui.wheel

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.yearmonthwheel.R
import com.example.yearmonthwheel.model.YearMonthValue

/**
 * 底部双滚轮年月选择弹窗（Year + Month Dual-Wheel ModalBottomSheet）。
 *
 * 延续原项目“左轮年份右对齐 + 右轮月份左对齐 + 居中双横线高亮 + 近大远小”的经典设计，
 * 并基于 Material 3 ModalBottomSheet 自动兼容全面屏手势条 insets、深浅色模式、动态配色与预测性返回手势。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YearMonthWheelDialog(
    title: String,
    initialValue: YearMonthValue,
    minYear: Int = YearMonthValue.DEFAULT_MIN_YEAR,
    maxYear: Int = YearMonthValue.current().year,
    isMonthCyclic: Boolean = false,
    enableHapticFeedback: Boolean = true,
    onDismiss: () -> Unit,
    onConfirm: (YearMonthValue) -> Unit,
) {
    val safeMaxYear = maxOf(minYear, maxYear)
    val years = remember(minYear, safeMaxYear) { (minYear..safeMaxYear).toList() }
    val months = remember { (YearMonthValue.MIN_MONTH..YearMonthValue.MAX_MONTH).toList() }
    val clampedInitial = remember(initialValue, minYear, safeMaxYear) {
        initialValue.coerceYearIn(minYear, safeMaxYear)
    }

    var selectedYear by remember(clampedInitial) { mutableIntStateOf(clampedInitial.year) }
    var selectedMonth by remember(clampedInitial) { mutableIntStateOf(clampedInitial.month) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val wheelItemHeight = 48.dp
    val surfaceColor = MaterialTheme.colorScheme.surface
    val indicatorFillColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.24f)
    val dividerColor = MaterialTheme.colorScheme.outlineVariant

    val yearLabelFormat = stringResource(R.string.year_format)
    val monthLabelFormat = stringResource(R.string.month_format)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = surfaceColor,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 16.dp),
        ) {
            // 顶部操作栏：取消 | 标题与实时预览 | 确定
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onDismiss) {
                    Text(
                        text = stringResource(R.string.action_cancel),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.year_month_format, selectedYear, selectedMonth),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                TextButton(
                    onClick = {
                        onConfirm(YearMonthValue(year = selectedYear, month = selectedMonth))
                    },
                ) {
                    Text(
                        text = stringResource(R.string.action_confirm),
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            HorizontalDivider(color = dividerColor.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(8.dp))

            // 双滚轮核心区域：底层居中高亮带 + 前景双滚轮 + 顶底边缘柔和淡出
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                // 居中选中指示带（还原经典上下分割线并融入 Material 3 圆角微亮底色）
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(wheelItemHeight)
                        .background(
                            color = indicatorFillColor,
                            shape = RoundedCornerShape(12.dp),
                        ),
                ) {
                    HorizontalDivider(
                        modifier = Modifier.align(Alignment.TopCenter),
                        thickness = 1.dp,
                        color = dividerColor,
                    )
                    HorizontalDivider(
                        modifier = Modifier.align(Alignment.BottomCenter),
                        thickness = 1.dp,
                        color = dividerColor,
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawWithContent {
                            drawContent()
                            val fadeFraction = 0.26f
                            drawRect(
                                brush = Brush.verticalGradient(
                                    0f to surfaceColor.copy(alpha = 0.92f),
                                    fadeFraction to Color.Transparent,
                                    1f - fadeFraction to Color.Transparent,
                                    1f to surfaceColor.copy(alpha = 0.92f),
                                ),
                            )
                        },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // 左轮：年份（右对齐，贴近中轴）
                    WheelPicker(
                        items = years,
                        selectedIndex = (selectedYear - minYear).coerceIn(0, years.lastIndex),
                        itemLabel = { year -> String.format(yearLabelFormat, year) },
                        onItemSelected = { _, year -> selectedYear = year },
                        modifier = Modifier.weight(1f),
                        contentPaddingHorizontal = 14.dp,
                        config = WheelPickerConfig(
                            visibleItemCount = 5,
                            itemHeight = wheelItemHeight,
                            horizontalAlignment = Alignment.CenterEnd,
                            isCyclic = false,
                            enableHapticFeedback = enableHapticFeedback,
                        ),
                        wheelContentDescription = stringResource(R.string.cd_year_wheel),
                    )

                    // 右轮：月份（左对齐，贴近中轴）
                    key(isMonthCyclic) {
                        WheelPicker(
                            items = months,
                            selectedIndex = (selectedMonth - YearMonthValue.MIN_MONTH)
                                .coerceIn(0, months.lastIndex),
                            itemLabel = { month -> String.format(monthLabelFormat, month) },
                            onItemSelected = { _, month -> selectedMonth = month },
                            modifier = Modifier.weight(1f),
                            contentPaddingHorizontal = 14.dp,
                            config = WheelPickerConfig(
                                visibleItemCount = 5,
                                itemHeight = wheelItemHeight,
                                horizontalAlignment = Alignment.CenterStart,
                                isCyclic = isMonthCyclic,
                                enableHapticFeedback = enableHapticFeedback,
                            ),
                            wheelContentDescription = stringResource(R.string.cd_month_wheel),
                        )
                    }
                }
            }
        }
    }
}
