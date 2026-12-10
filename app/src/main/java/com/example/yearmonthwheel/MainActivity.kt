package com.example.yearmonthwheel

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.yearmonthwheel.ui.screen.DateRangeScreen
import com.example.yearmonthwheel.ui.theme.YearMonthWheelTheme
import com.example.yearmonthwheel.viewmodel.DateRangeViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: DateRangeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            YearMonthWheelTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                DateRangeScreen(
                    uiState = uiState,
                    onOpenPicker = viewModel::openPicker,
                    onDismissPicker = viewModel::dismissPicker,
                    onConfirmDate = viewModel::onDateConfirmed,
                    onToggleMonthCyclic = viewModel::onToggleMonthCyclic,
                    onToggleHapticFeedback = viewModel::onToggleHapticFeedback,
                    onReset = viewModel::resetToDefault,
                )
            }
        }
    }
}
