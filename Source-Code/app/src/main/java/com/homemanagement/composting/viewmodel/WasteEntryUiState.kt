package com.homemanagement.composting.viewmodel

import com.homemanagement.composting.model.CompostingMethod
import com.homemanagement.composting.model.WasteEntry
import com.homemanagement.composting.model.WasteType
import com.homemanagement.composting.utils.DateUtils

/**
 * UI state for the Daily Waste Entry screen: the form, validation errors and saved entries.
 */
data class WasteEntryUiState(
    val isLoading: Boolean = true,
    val entries: List<WasteEntry> = emptyList(),
    val selectedWasteType: WasteType = WasteType.VEGETABLE_SCRAPS,
    val weightInput: String = "",
    val notesInput: String = "",
    val weightError: String? = null,
    val selectedDateMillis: Long = DateUtils.startOfDayMillis(),
    val dateError: String? = null,
    val selectedCompostingMethod: CompostingMethod = CompostingMethod.COMPOST_BIN,
    val successfullyComposted: Boolean = false,
    val isSaving: Boolean = false,
    val message: String? = null
)
