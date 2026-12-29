package com.homemanagement.composting.viewmodel

import com.homemanagement.composting.model.CompostActivity
import com.homemanagement.composting.model.CompostActivityStatus
import com.homemanagement.composting.model.CompostBatch
import com.homemanagement.composting.model.MaintenanceCheckStatus
import com.homemanagement.composting.model.MaintenanceChecklistDefinition
import com.homemanagement.composting.model.MaintenanceItemType
import com.homemanagement.composting.utils.DateUtils

/**
 * UI state for the Room-persisted Maintenance Checklist screen.
 */
data class MaintenanceChecklistUiState(
    val isLoading: Boolean = true,
    val activeBatch: CompostBatch? = null,
    val elapsedDays: Int = 0,
    val items: List<MaintenanceCheckStatus> = emptyList(),
    val history: List<CompostActivity> = emptyList(),
    val selectedFilter: MaintenanceItemType? = null,
    val isSaving: Boolean = false,
    val message: String? = null,
    // Log / Edit dialog state
    val editingDefinition: MaintenanceChecklistDefinition? = null,
    val editingEntryId: Long? = null,
    val dialogStatus: CompostActivityStatus = CompostActivityStatus.COMPLETED,
    val dialogDateMillis: Long = DateUtils.startOfDayMillis(),
    val dialogNotes: String = "",
    val dialogDateError: String? = null,
    // Delete confirmation
    val pendingDeleteEntry: CompostActivity? = null
) {
    val totalCount: Int get() = items.size

    val completedCount: Int get() = items.count { it.isCompleted }

    val progressFraction: Float
        get() = if (totalCount == 0) 0f else completedCount.toFloat() / totalCount

    val filteredHistory: List<CompostActivity>
        get() = if (selectedFilter == null) {
            history
        } else {
            history.filter { it.category == selectedFilter.activityCategory }
        }
}
