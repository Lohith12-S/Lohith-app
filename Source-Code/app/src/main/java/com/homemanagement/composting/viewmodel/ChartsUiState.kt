package com.homemanagement.composting.viewmodel

import com.homemanagement.composting.domain.ChartBarPoint
import com.homemanagement.composting.domain.ChartGranularity
import com.homemanagement.composting.domain.WasteChartsData

/**
 * UI state for the live Compose Canvas Charts & Visualizations screen.
 */
data class ChartsUiState(
    val isLoading: Boolean = true,
    val selectedGranularity: ChartGranularity = ChartGranularity.DAILY,
    val data: WasteChartsData = WasteChartsData(),
    val errorMessage: String? = null
) {
    val activeBarPoints: List<ChartBarPoint>
        get() = when (selectedGranularity) {
            ChartGranularity.DAILY -> data.dailyBars
            ChartGranularity.WEEKLY -> data.weeklyBars
            ChartGranularity.MONTHLY -> data.monthlyBars
        }
}
