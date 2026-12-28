package com.homemanagement.composting.viewmodel

import com.homemanagement.composting.model.AppSettings

data class SettingsUiState(
    val isLoading: Boolean = true,
    val settings: AppSettings = AppSettings(),
    val message: String? = null
)
