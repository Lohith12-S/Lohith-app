package com.homemanagement.composting.viewmodel

import com.homemanagement.composting.model.DashboardData
import com.homemanagement.composting.model.WasteSummary

/**
 * Immutable UI state exposed by [HomeViewModel] as a StateFlow.
 */
data class HomeUiState(
    val isLoading: Boolean = true,
    val summary: WasteSummary = WasteSummary(),
    val dashboard: DashboardData = DashboardData(),
    val errorMessage: String? = null
)
