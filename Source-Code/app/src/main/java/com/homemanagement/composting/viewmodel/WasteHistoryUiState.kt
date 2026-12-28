package com.homemanagement.composting.viewmodel

import com.homemanagement.composting.model.CompostingMethod
import com.homemanagement.composting.model.WasteEntry
import com.homemanagement.composting.model.WasteEntryStatus
import com.homemanagement.composting.model.WasteType
import com.homemanagement.composting.utils.DateUtils

/**
 * Date sort direction used by the waste history list.
 */
enum class WasteHistorySortOrder {
    NEWEST_FIRST,
    OLDEST_FIRST
}

/**
 * Quick date filters plus a custom from/to range for the waste history list.
 */
enum class WasteHistoryDateFilter {
    ALL,
    TODAY,
    LAST_7_DAYS,
    LAST_30_DAYS,
    CUSTOM
}

/**
 * In-progress edit of an existing waste entry. Field errors stay local to the
 * edit dialog so the history list remains usable while editing.
 */
data class WasteEntryEditForm(
    val entryId: Long,
    val originalCreatedAtMillis: Long = 0L,
    val wasteType: WasteType = WasteType.VEGETABLE_SCRAPS,
    val quantityInput: String = "",
    val dateMillis: Long = DateUtils.startOfDayMillis(),
    val compostingMethod: CompostingMethod = CompostingMethod.COMPOST_BIN,
    val status: WasteEntryStatus = WasteEntryStatus.LOGGED,
    val notesInput: String = "",
    val quantityError: String? = null,
    val dateError: String? = null,
    val saveError: String? = null,
    val isSaving: Boolean = false
)

/**
 * UI state for the Waste History screen: filtered entries, active filters,
 * sorting, edit form and pending delete confirmation.
 */
data class WasteHistoryUiState(
    val isLoading: Boolean = true,
    val entries: List<WasteEntry> = emptyList(),
    val totalEntryCount: Int = 0,
    val searchQuery: String = "",
    val selectedCategory: WasteType? = null,
    val dateFilter: WasteHistoryDateFilter = WasteHistoryDateFilter.ALL,
    val customStartDateMillis: Long? = null,
    val customEndDateMillis: Long? = null,
    val customDateError: String? = null,
    val sortOrder: WasteHistorySortOrder = WasteHistorySortOrder.NEWEST_FIRST,
    val editForm: WasteEntryEditForm? = null,
    val pendingDelete: WasteEntry? = null,
    val message: String? = null,
    val errorMessage: String? = null
) {
    val hasActiveFilters: Boolean
        get() = searchQuery.isNotBlank() ||
            selectedCategory != null ||
            dateFilter != WasteHistoryDateFilter.ALL
}
