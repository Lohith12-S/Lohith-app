package com.homemanagement.composting.viewmodel

import com.homemanagement.composting.model.AcceptableWasteComparisonRow
import com.homemanagement.composting.model.CompostingMethod
import com.homemanagement.composting.model.CompostingMethodComparisonRow
import com.homemanagement.composting.model.CompostingMethodGuide

/**
 * UI state for the Composting Methods screen.
 */
data class CompostingMethodsUiState(
    val guides: List<CompostingMethodGuide> = emptyList(),
    val comparisonRows: List<CompostingMethodComparisonRow> = emptyList(),
    val acceptableWasteRows: List<AcceptableWasteComparisonRow> = emptyList(),
    val savedMethod: CompostingMethod = CompostingMethod.COMPOST_BIN,
    val activeDetailMethod: CompostingMethod = CompostingMethod.COMPOST_BIN,
    val isSaving: Boolean = false,
    val message: String? = null
) {
    val activeGuide: CompostingMethodGuide?
        get() = guides.firstOrNull { it.method == activeDetailMethod } ?: guides.firstOrNull()

    val savedGuide: CompostingMethodGuide?
        get() = guides.firstOrNull { it.method == savedMethod }
}
