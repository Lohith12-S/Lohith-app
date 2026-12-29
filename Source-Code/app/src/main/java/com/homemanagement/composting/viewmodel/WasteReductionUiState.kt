package com.homemanagement.composting.viewmodel

import com.homemanagement.composting.domain.ReductionDateFilter
import com.homemanagement.composting.domain.WasteReductionSummary

/**
 * UI state for the Room-backed Waste Reduction Calculator screen.
 */
data class WasteReductionUiState(
    val isLoading: Boolean = true,
    val selectedFilter: ReductionDateFilter = ReductionDateFilter.ALL_TIME,
    val customStartMillis: Long? = null,
    val customEndMillis: Long? = null,
    val summary: WasteReductionSummary = WasteReductionSummary(),
    val errorMessage: String? = null
)
