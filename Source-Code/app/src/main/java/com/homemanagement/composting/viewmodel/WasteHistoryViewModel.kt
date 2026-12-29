package com.homemanagement.composting.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.homemanagement.composting.data.AppContainer
import com.homemanagement.composting.model.CompostingMethod
import com.homemanagement.composting.model.WasteEntry
import com.homemanagement.composting.model.WasteEntryStatus
import com.homemanagement.composting.model.WasteType
import com.homemanagement.composting.usecase.AddWasteEntryUseCase
import com.homemanagement.composting.usecase.DeleteWasteEntryUseCase
import com.homemanagement.composting.usecase.GetWasteEntriesUseCase
import com.homemanagement.composting.usecase.UpdateWasteEntryUseCase
import com.homemanagement.composting.utils.DateUtils
import com.homemanagement.composting.utils.toFriendlyMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

private const val MAX_SEARCH_QUERY_LENGTH = 60

private data class WasteHistoryControls(
    val searchQuery: String = "",
    val selectedCategory: WasteType? = null,
    val dateFilter: WasteHistoryDateFilter = WasteHistoryDateFilter.ALL,
    val customStartDateMillis: Long? = null,
    val customEndDateMillis: Long? = null,
    val customDateError: String? = null,
    val sortOrder: WasteHistorySortOrder = WasteHistorySortOrder.NEWEST_FIRST
)

/**
 * Drives the database-backed waste history list: category search, category
 * filter, date range filtering, date sorting, editing and confirmed deletion.
 *
 * Edits and deletes are written through Room repositories, so the dashboard
 * and reports (which observe the same tables through Flows) refresh automatically.
 */
class WasteHistoryViewModel(
    getWasteEntries: GetWasteEntriesUseCase,
    private val updateWasteEntry: UpdateWasteEntryUseCase,
    private val deleteWasteEntry: DeleteWasteEntryUseCase,
    private val todayProvider: () -> LocalDate = { LocalDate.now() }
) : ViewModel() {

    private val controls = MutableStateFlow(WasteHistoryControls())
    private val editForm = MutableStateFlow<WasteEntryEditForm?>(null)
    private val pendingDelete = MutableStateFlow<WasteEntry?>(null)
    private val isDeleting = MutableStateFlow(false)
    private val message = MutableStateFlow<String?>(null)

    val uiState: StateFlow<WasteHistoryUiState> = combine(
        getWasteEntries(),
        controls,
        editForm,
        pendingDelete,
        message
    ) { entries, currentControls, currentEdit, deleteTarget, currentMessage ->
        WasteHistoryUiState(
            isLoading = false,
            entries = filterAndSort(entries, currentControls, todayProvider()),
            totalEntryCount = entries.size,
            searchQuery = currentControls.searchQuery,
            selectedCategory = currentControls.selectedCategory,
            dateFilter = currentControls.dateFilter,
            customStartDateMillis = currentControls.customStartDateMillis,
            customEndDateMillis = currentControls.customEndDateMillis,
            customDateError = currentControls.customDateError,
            sortOrder = currentControls.sortOrder,
            editForm = currentEdit,
            pendingDelete = deleteTarget,
            message = currentMessage
        )
    }
        .catch { throwable ->
            emit(
                WasteHistoryUiState(
                    isLoading = false,
                    errorMessage = throwable.toFriendlyMessage("Unable to load waste history.")
                )
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = WasteHistoryUiState()
        )

    fun onSearchQueryChange(query: String) {
        controls.update { it.copy(searchQuery = query.take(MAX_SEARCH_QUERY_LENGTH)) }
    }

    fun onCategorySelected(category: WasteType?) {
        controls.update { it.copy(selectedCategory = category) }
    }

    fun onDateFilterSelected(filter: WasteHistoryDateFilter) {
        controls.update { it.copy(dateFilter = filter) }
    }

    fun onCustomStartDateSelected(dateMillis: Long) {
        val normalized = normalizeToLocalDay(dateMillis)
        controls.update { current ->
            current.copy(
                dateFilter = WasteHistoryDateFilter.CUSTOM,
                customStartDateMillis = normalized,
                customDateError = customRangeError(normalized, current.customEndDateMillis)
            )
        }
    }

    fun onCustomEndDateSelected(dateMillis: Long) {
        val normalized = normalizeToLocalDay(dateMillis)
        controls.update { current ->
            current.copy(
                dateFilter = WasteHistoryDateFilter.CUSTOM,
                customEndDateMillis = normalized,
                customDateError = customRangeError(current.customStartDateMillis, normalized)
            )
        }
    }

    fun toggleSortOrder() {
        controls.update { current ->
            current.copy(
                sortOrder = if (current.sortOrder == WasteHistorySortOrder.NEWEST_FIRST) {
                    WasteHistorySortOrder.OLDEST_FIRST
                } else {
                    WasteHistorySortOrder.NEWEST_FIRST
                }
            )
        }
    }

    fun clearFilters() {
        controls.update { current ->
            current.copy(
                searchQuery = "",
                selectedCategory = null,
                dateFilter = WasteHistoryDateFilter.ALL,
                customStartDateMillis = null,
                customEndDateMillis = null,
                customDateError = null
            )
        }
    }

    fun onEditEntry(entry: WasteEntry) {
        editForm.value = WasteEntryEditForm(
            entryId = entry.id,
            originalCreatedAtMillis = entry.createdAtMillis,
            wasteType = entry.wasteType,
            quantityInput = formatQuantity(entry.weightKg),
            dateMillis = normalizeToLocalDay(entry.dateMillis),
            compostingMethod = entry.compostingMethod,
            status = entry.status,
            notesInput = entry.notes
        )
    }

    fun onEditDismiss() {
        if (editForm.value?.isSaving == true) return
        editForm.value = null
    }

    fun onEditWasteTypeSelected(wasteType: WasteType) {
        editForm.update { it?.copy(wasteType = wasteType) }
    }

    fun onEditQuantityChange(input: String) {
        val trimmed = input.trimStart()
        if (trimmed.startsWith("-")) {
            editForm.update {
                it?.copy(quantityInput = "", quantityError = "Quantity cannot be negative.")
            }
            return
        }
        val sanitized = sanitizeDecimalInput(trimmed).take(6)
        editForm.update { it?.copy(quantityInput = sanitized, quantityError = null) }
    }

    fun onEditDateSelected(dateMillis: Long) {
        editForm.update {
            it?.copy(dateMillis = normalizeToLocalDay(dateMillis), dateError = null)
        }
    }

    fun onEditCompostingMethodSelected(method: CompostingMethod) {
        editForm.update { it?.copy(compostingMethod = method) }
    }

    fun onEditStatusSelected(status: WasteEntryStatus) {
        editForm.update { it?.copy(status = status) }
    }

    fun onEditNotesChange(input: String) {
        editForm.update {
            it?.copy(notesInput = input.take(AddWasteEntryUseCase.MAX_NOTES_LENGTH))
        }
    }

    fun saveEdit() {
        val current = editForm.value ?: return
        if (current.isSaving) return
        val weight = current.quantityInput.toDoubleOrNull()
        val quantityError = validateQuantity(current.quantityInput, weight)
        val todayStartMillis = DateUtils.startOfDayMillis(todayProvider())
        val dateError = when {
            current.dateMillis <= 0L -> "Select a valid waste date."
            current.dateMillis > todayStartMillis -> "Waste date cannot be in the future."
            else -> null
        }
        if (quantityError != null || dateError != null) {
            editForm.update {
                it?.copy(
                    quantityError = quantityError,
                    dateError = dateError,
                    saveError = null
                )
            }
            return
        }

        viewModelScope.launch {
            editForm.update {
                it?.copy(
                    isSaving = true,
                    quantityError = null,
                    dateError = null,
                    saveError = null
                )
            }
            val result = updateWasteEntry(
                WasteEntry(
                    id = current.entryId,
                    wasteType = current.wasteType,
                    weightKg = weight!!,
                    dateMillis = current.dateMillis,
                    notes = current.notesInput,
                    createdAtMillis = current.originalCreatedAtMillis,
                    compostingMethod = current.compostingMethod,
                    status = current.status,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
            result
                .onSuccess {
                    editForm.value = null
                    message.value = "Waste entry updated."
                }
                .onFailure { throwable ->
                    editForm.update {
                        it?.copy(
                            isSaving = false,
                            saveError = throwable.toFriendlyMessage("Could not update waste entry.")
                        )
                    }
                }
        }
    }

    fun requestDelete(entry: WasteEntry) {
        if (isDeleting.value) return
        pendingDelete.value = entry
    }

    fun dismissDelete() {
        pendingDelete.value = null
    }

    fun confirmDelete() {
        val target = pendingDelete.value ?: return
        if (isDeleting.value) return
        pendingDelete.value = null
        isDeleting.value = true
        viewModelScope.launch {
            try {
                deleteWasteEntry(target.id)
                    .onSuccess {
                        if (editForm.value?.entryId == target.id) {
                            editForm.value = null
                        }
                        message.value = "Waste entry deleted."
                    }
                    .onFailure { throwable ->
                        message.value = throwable.toFriendlyMessage("Could not delete waste entry.")
                    }
            } finally {
                isDeleting.value = false
            }
        }
    }

    fun consumeMessage() {
        message.value = null
    }

    private fun filterAndSort(
        entries: List<WasteEntry>,
        currentControls: WasteHistoryControls,
        today: LocalDate
    ): List<WasteEntry> {
        val query = currentControls.searchQuery.trim()
        val range = resolveDateRange(currentControls, today)
        val filtered = entries.filter { entry ->
            val matchesSearch = query.isEmpty() ||
                entry.wasteType.displayName.contains(query, ignoreCase = true)
            val matchesCategory = currentControls.selectedCategory == null ||
                entry.wasteType == currentControls.selectedCategory
            val matchesDate = when {
                currentControls.dateFilter == WasteHistoryDateFilter.ALL -> true
                currentControls.dateFilter == WasteHistoryDateFilter.CUSTOM &&
                    currentControls.customDateError != null -> false
                range == null -> true
                else -> entry.dateMillis >= range.first && entry.dateMillis < range.second
            }
            matchesSearch && matchesCategory && matchesDate
        }
        return when (currentControls.sortOrder) {
            WasteHistorySortOrder.NEWEST_FIRST ->
                filtered.sortedWith(
                    compareByDescending<WasteEntry> { it.dateMillis }.thenByDescending { it.id }
                )
            WasteHistorySortOrder.OLDEST_FIRST ->
                filtered.sortedWith(
                    compareBy<WasteEntry> { it.dateMillis }.thenBy { it.id }
                )
        }
    }

    private fun resolveDateRange(
        currentControls: WasteHistoryControls,
        today: LocalDate
    ): Pair<Long, Long>? = when (currentControls.dateFilter) {
        WasteHistoryDateFilter.ALL -> null
        WasteHistoryDateFilter.TODAY ->
            DateUtils.startOfDayMillis(today) to DateUtils.startOfDayMillis(today.plusDays(1))
        WasteHistoryDateFilter.LAST_7_DAYS ->
            DateUtils.startOfDayMillis(today.minusDays(6)) to
                DateUtils.startOfDayMillis(today.plusDays(1))
        WasteHistoryDateFilter.LAST_30_DAYS ->
            DateUtils.startOfDayMillis(today.minusDays(29)) to
                DateUtils.startOfDayMillis(today.plusDays(1))
        WasteHistoryDateFilter.CUSTOM -> {
            val start = currentControls.customStartDateMillis ?: Long.MIN_VALUE
            val end = currentControls.customEndDateMillis?.let { endMillis ->
                val endDate = Instant.ofEpochMilli(endMillis)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()
                DateUtils.startOfDayMillis(endDate.plusDays(1))
            } ?: Long.MAX_VALUE
            start to end
        }
    }

    private fun normalizeToLocalDay(millis: Long): Long {
        if (millis <= 0L) return millis
        val date = Instant.ofEpochMilli(millis)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
        return DateUtils.startOfDayMillis(date)
    }

    private fun customRangeError(start: Long?, end: Long?): String? =
        if (start != null && end != null && start > end) {
            "From date must be on or before To date."
        } else {
            null
        }

    private fun validateQuantity(input: String, weight: Double?): String? = when {
        input.isBlank() -> "Quantity is required."
        weight == null || !weight.isFinite() -> "Enter a valid quantity in kilograms."
        weight <= 0.0 -> "Quantity must be greater than zero."
        weight < WasteEntryViewModel.MIN_QUANTITY_KG -> "Quantity must be at least 0.01 kg."
        weight > WasteEntryViewModel.MAX_QUANTITY_KG -> "Quantity cannot exceed 100 kg."
        else -> null
    }

    private fun formatQuantity(weightKg: Double): String =
        if (weightKg.isFinite() && weightKg % 1.0 == 0.0) {
            weightKg.toLong().toString()
        } else {
            weightKg.toString()
        }

    private fun sanitizeDecimalInput(input: String): String =
        input.filter { it in '0'..'9' || it == '.' }.let { value ->
            val firstDot = value.indexOf('.')
            if (firstDot == -1) {
                value
            } else {
                value.substring(0, firstDot + 1) +
                    value.substring(firstDot + 1).filter { it != '.' }
            }
        }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                WasteHistoryViewModel(
                    getWasteEntries = container.getWasteEntriesUseCase,
                    updateWasteEntry = container.updateWasteEntryUseCase,
                    deleteWasteEntry = container.deleteWasteEntryUseCase
                )
            }
        }
    }
}
