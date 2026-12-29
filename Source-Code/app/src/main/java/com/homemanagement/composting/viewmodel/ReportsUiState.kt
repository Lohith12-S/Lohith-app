package com.homemanagement.composting.viewmodel

import com.homemanagement.composting.model.ReportPeriod
import com.homemanagement.composting.model.WasteReport

data class ReportsUiState(
    val isLoading: Boolean = true,
    val selectedPeriod: ReportPeriod = ReportPeriod.OVERALL,
    val customStartMillis: Long? = null,
    val customEndMillis: Long? = null,
    val activeRangeLabel: String = "",
    val report: WasteReport = WasteReport(),
    val errorMessage: String? = null
)
