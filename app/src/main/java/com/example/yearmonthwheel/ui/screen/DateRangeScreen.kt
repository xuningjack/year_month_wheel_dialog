package com.example.yearmonthwheel.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.yearmonthwheel.R
import com.example.yearmonthwheel.model.DateRangeUiState
import com.example.yearmonthwheel.model.PickerTarget
import com.example.yearmonthwheel.model.YearMonthValue
import com.example.yearmonthwheel.ui.theme.YearMonthWheelTheme
import com.example.yearmonthwheel.ui.wheel.YearMonthWheelDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateRangeScreen(
    uiState: DateRangeUiState,
    onOpenPicker: (PickerTarget) -> Unit,
    onDismissPicker: () -> Unit,
    onConfirmDate: (YearMonthValue) -> Unit,
    onToggleMonthCyclic: (Boolean) -> Unit,
    onToggleHapticFeedback: (Boolean) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.screen_title),
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = stringResource(R.string.screen_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                // 已选区间概览卡
                RangeSummaryBanner(uiState = uiState)

                // 起始 / 结束双日期选择器入口
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    DateSelectorCard(
                        label = stringResource(R.string.label_start_date),
                        valueText = stringResource(
                            R.string.year_month_format,
                            uiState.startDate.year,
                            uiState.startDate.month,
                        ),
                        isActive = uiState.activePickerTarget == PickerTarget.START,
                        onClick = { onOpenPicker(PickerTarget.START) },
                        modifier = Modifier.weight(1f),
                    )

                    DateSelectorCard(
                        label = stringResource(R.string.label_end_date),
                        valueText = stringResource(
                            R.string.year_month_format,
                            uiState.endDate.year,
                            uiState.endDate.month,
                        ),
                        isActive = uiState.activePickerTarget == PickerTarget.END,
                        onClick = { onOpenPicker(PickerTarget.END) },
                        modifier = Modifier.weight(1f),
                    )
                }

                // 自动修正提示
                AnimatedVisibility(visible = uiState.rangeAdjustedNotice) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = stringResource(R.string.range_adjusted_notice),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        )
                    }
                }

                // 滚轮组件能力配置卡
                PickerOptionsCard(
                    isMonthCyclic = uiState.isMonthCyclic,
                    isHapticEnabled = uiState.isHapticFeedbackEnabled,
                    onToggleMonthCyclic = onToggleMonthCyclic,
                    onToggleHapticFeedback = onToggleHapticFeedback,
                )

                OutlinedButton(
                    onClick = onReset,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = stringResource(R.string.action_reset))
                }
            }
        }
    }

    val activeTarget = uiState.activePickerTarget
    if (activeTarget != null) {
        val dialogTitle = when (activeTarget) {
            PickerTarget.START -> stringResource(R.string.action_select_start)
            PickerTarget.END -> stringResource(R.string.action_select_end)
        }
        YearMonthWheelDialog(
            title = dialogTitle,
            initialValue = uiState.activeInitialValue,
            minYear = uiState.minYear,
            maxYear = uiState.maxYear,
            isMonthCyclic = uiState.isMonthCyclic,
            enableHapticFeedback = uiState.isHapticFeedbackEnabled,
            onDismiss = onDismissPicker,
            onConfirm = onConfirmDate,
        )
    }
}

@Composable
private fun RangeSummaryBanner(uiState: DateRangeUiState) {
    val startText = stringResource(
        R.string.year_month_format,
        uiState.startDate.year,
        uiState.startDate.month,
    )
    val endText = stringResource(
        R.string.year_month_format,
        uiState.endDate.year,
        uiState.endDate.month,
    )
    val durationText = if (uiState.durationYears > 0) {
        stringResource(
            R.string.duration_years_months,
            uiState.durationYears,
            uiState.durationRemainingMonths,
            uiState.totalMonthsInclusive,
        )
    } else {
        stringResource(R.string.duration_months_only, uiState.totalMonthsInclusive)
    }

    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = stringResource(R.string.label_selected_range),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
            )
            Text(
                text = "$startText  —  $endText",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                text = durationText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f),
            )
        }
    }
}

@Composable
private fun DateSelectorCard(
    label: String,
    valueText: String,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor = if (isActive) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(width = if (isActive) 1.5.dp else 1.dp, color = borderColor),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.DateRange,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun PickerOptionsCard(
    isMonthCyclic: Boolean,
    isHapticEnabled: Boolean,
    onToggleMonthCyclic: (Boolean) -> Unit,
    onToggleHapticFeedback: (Boolean) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text(
                text = stringResource(R.string.wheel_options_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(10.dp))

            OptionSwitchRow(
                title = stringResource(R.string.option_cyclic_month),
                subtitle = stringResource(R.string.option_cyclic_month_desc),
                checked = isMonthCyclic,
                onCheckedChange = onToggleMonthCyclic,
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
            )

            OptionSwitchRow(
                title = stringResource(R.string.option_haptic_feedback),
                subtitle = stringResource(R.string.option_haptic_feedback_desc),
                checked = isHapticEnabled,
                onCheckedChange = onToggleHapticFeedback,
            )
        }
    }
}

@Composable
private fun OptionSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DateRangeScreenPreview() {
    YearMonthWheelTheme(dynamicColor = false) {
        DateRangeScreen(
            uiState = DateRangeUiState(
                minYear = 1990,
                maxYear = 2026,
                startDate = YearMonthValue(2025, 4),
                endDate = YearMonthValue(2026, 12),
            ),
            onOpenPicker = {},
            onDismissPicker = {},
            onConfirmDate = {},
            onToggleMonthCyclic = {},
            onToggleHapticFeedback = {},
            onReset = {},
        )
    }
}
