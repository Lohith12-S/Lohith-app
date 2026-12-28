package com.homemanagement.composting.viewmodel

import com.homemanagement.composting.model.WasteReport

data class ReportsUiState(
    val isLoading: Boolean = true,
    val report: WasteReport = WasteReport(),
    val errorMessage: String? = null
)
