package com.homemanagement.composting.viewmodel

import com.homemanagement.composting.model.CompostBatch
import com.homemanagement.composting.model.CompostBinType
import com.homemanagement.composting.utils.DateUtils

/**
 * UI state for the Composting Setup screen: new batch form, active batch and history.
 */
data class CompostSetupUiState(
    val isLoading: Boolean = true,
    val activeBatch: CompostBatch? = null,
    val completedBatches: List<CompostBatch> = emptyList(),
    val binNameInput: String = "",
    val selectedBinType: CompostBinType = CompostBinType.OUTDOOR_BIN,
    val capacityInput: String = "30",
    val startDateMillis: Long = DateUtils.startOfDayMillis(),
    val binNameError: String? = null,
    val capacityError: String? = null,
    val startDateError: String? = null,
    val isSaving: Boolean = false,
    val showCompleteDialog: Boolean = false,
    val compostedWeightInput: String = "",
    val compostedWeightError: String? = null,
    val message: String? = null
)
