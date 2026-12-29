package com.homemanagement.composting.viewmodel

import com.homemanagement.composting.model.CompostActivity
import com.homemanagement.composting.model.CompostBinType
import com.homemanagement.composting.model.CompostCycleStage
import com.homemanagement.composting.model.CompostOverview
import com.homemanagement.composting.utils.DateUtils

/**
 * UI state for the Room-persisted Composting Progress Tracker screen.
 */
data class CompostProgressUiState(
    val isLoading: Boolean = true,
    val overview: CompostOverview = CompostOverview(),
    val activities: List<CompostActivity> = emptyList(),
    val daysSinceLastTurn: Int? = null,
    val errorMessage: String? = null,
    val message: String? = null,
    val isSaving: Boolean = false,
    // Start cycle dialog / form state
    val showStartCycleDialog: Boolean = false,
    val newCycleName: String = "",
    val newCycleBinType: CompostBinType = CompostBinType.OUTDOOR_BIN,
    val newCycleCapacity: String = "30",
    val newCycleStartDateMillis: Long = DateUtils.startOfDayMillis(),
    val newCycleNameError: String? = null,
    val newCycleCapacityError: String? = null,
    val newCycleDateError: String? = null,
    // Record turning dialog state
    val showTurningDialog: Boolean = false,
    val turningDateMillis: Long = DateUtils.startOfDayMillis(),
    val turningNotes: String = "",
    val turningDateError: String? = null,
    // Physical readiness confirmation dialog before marking READY_FOR_USE
    val showReadyConfirmDialog: Boolean = false,
    val checkedReadinessSigns: Set<String> = emptySet(),
    // Reset cycle confirmation dialog
    val showResetConfirmDialog: Boolean = false
) {
    val activeCycleStage: CompostCycleStage
        get() = overview.activeBatch?.currentStage ?: CompostCycleStage.PREPARATION

    val stageProgress: Float
        get() = overview.activeBatch?.currentStage?.progressFraction ?: 0f

    val canConfirmReady: Boolean
        get() = REQUIRED_READINESS_SIGNS.all { it in checkedReadinessSigns }

    companion object {
        val REQUIRED_READINESS_SIGNS: List<String> = listOf(
            "dark_color",
            "crumbly_texture",
            "earthy_smell",
            "cool_and_broken_down"
        )
    }
}
