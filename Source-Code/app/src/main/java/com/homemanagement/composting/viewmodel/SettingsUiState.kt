package com.homemanagement.composting.viewmodel

import com.homemanagement.composting.model.AppSettings
import com.homemanagement.composting.model.CompostingMethod
import com.homemanagement.composting.model.MeasurementUnit

data class SettingsUiState(
    val isLoading: Boolean = true,
    val settings: AppSettings = AppSettings(),
    val selectedMethod: CompostingMethod = CompostingMethod.COMPOST_BIN,
    val measurementUnit: MeasurementUnit = MeasurementUnit.KILOGRAMS,
    val isResetting: Boolean = false,
    val message: String? = null
)
