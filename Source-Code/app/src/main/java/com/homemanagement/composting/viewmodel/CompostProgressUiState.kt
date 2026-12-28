package com.homemanagement.composting.viewmodel

import com.homemanagement.composting.model.CompostOverview

data class CompostProgressUiState(
    val isLoading: Boolean = true,
    val overview: CompostOverview = CompostOverview(),
    val errorMessage: String? = null
)
