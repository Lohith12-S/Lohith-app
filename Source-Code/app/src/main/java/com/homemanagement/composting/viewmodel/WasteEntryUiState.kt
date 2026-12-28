package com.homemanagement.composting.viewmodel

import com.homemanagement.composting.model.WasteEntry
import com.homemanagement.composting.model.WasteType

/**
 * UI state for the Waste Entry screen, including the form and saved entries.
 */
data class WasteEntryUiState(
    val isLoading: Boolean = true,
    val entries: List<WasteEntry> = emptyList(),
    val selectedWasteType: WasteType = WasteType.VEGETABLE_SCRAPS,
    val weightInput: String = "",
    val notesInput: String = "",
    val weightError: String? = null,
    val isSaving: Boolean = false,
    val message: String? = null
)
