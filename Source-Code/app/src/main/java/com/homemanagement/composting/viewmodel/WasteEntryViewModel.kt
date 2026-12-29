package com.homemanagement.composting.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.homemanagement.composting.data.AppContainer
import com.homemanagement.composting.domain.repository.UserSettingsRepository
import com.homemanagement.composting.model.CompostingMethod
import com.homemanagement.composting.model.WasteEntry
import com.homemanagement.composting.model.WasteEntryStatus
import com.homemanagement.composting.model.WasteType
import com.homemanagement.composting.usecase.AddWasteEntryUseCase
import com.homemanagement.composting.usecase.DeleteWasteEntryUseCase
import com.homemanagement.composting.usecase.GetWasteEntriesUseCase
import com.homemanagement.composting.utils.DateUtils
import com.homemanagement.composting.utils.InputUtils
import com.homemanagement.composting.utils.toFriendlyMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

private data class WasteEntryForm(
    val wasteType: WasteType = WasteType.VEGETABLE_SCRAPS,
    val weightInput: String = "",
    val notesInput: String = "",
    val weightError: String? = null,
    val selectedDateMillis: Long = DateUtils.startOfDayMillis(),
    val dateError: String? = null,
    val compostingMethod: CompostingMethod = CompostingMethod.COMPOST_BIN,
    val successfullyComposted: Boolean = false
)

class WasteEntryViewModel(
    getWasteEntries: GetWasteEntriesUseCase,
    private val addWasteEntry: AddWasteEntryUseCase,
    private val deleteWasteEntry: DeleteWasteEntryUseCase,
    private val userSettingsRepository: UserSettingsRepository? = null
) : ViewModel() {

    private val form = MutableStateFlow(WasteEntryForm())
    private val message = MutableStateFlow<String?>(null)
    private val isSaving = MutableStateFlow(false)
    private val deletingIds = MutableStateFlow<Set<Long>>(emptySet())
    private var hasUserPickedMethod = false

    init {
        userSettingsRepository?.let { repo ->
            viewModelScope.launch {
                try {
                    repo.userSettings.collect { settings ->
                        if (!hasUserPickedMethod) {
                            form.update { it.copy(compostingMethod = settings.defaultCompostingMethod) }
                        }
                    }
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (_: Throwable) {
                    // Keep current form method if reading default preference fails.
                }
            }
        }
    }

    val uiState: StateFlow<WasteEntryUiState> = combine(
        getWasteEntries(),
        form,
        message,
        isSaving
    ) { entries, formState, currentMessage, saving ->
        WasteEntryUiState(
            isLoading = false,
            entries = entries,
            selectedWasteType = formState.wasteType,
            weightInput = formState.weightInput,
            notesInput = formState.notesInput,
            weightError = formState.weightError,
            selectedDateMillis = formState.selectedDateMillis,
            dateError = formState.dateError,
            selectedCompostingMethod = formState.compostingMethod,
            successfullyComposted = formState.successfullyComposted,
            isSaving = saving,
            message = currentMessage
        )
    }
        .catch { throwable ->
            emit(
                WasteEntryUiState(
                    isLoading = false,
                    message = throwable.toFriendlyMessage("Unable to load waste entries.")
                )
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = WasteEntryUiState()
        )

    fun onWasteTypeSelected(wasteType: WasteType) {
        form.update { it.copy(wasteType = wasteType) }
    }

    fun onWeightChange(input: String) {
        val trimmed = input.trimStart()
        if (trimmed.startsWith("-")) {
            form.update {
                it.copy(
                    weightInput = "",
                    weightError = "Quantity cannot be negative."
                )
            }
            return
        }
        val sanitized = InputUtils.sanitizeDecimalInput(trimmed, maxLength = 6)
        form.update { it.copy(weightInput = sanitized, weightError = null) }
    }

    fun onNotesChange(input: String) {
        form.update { it.copy(notesInput = input.take(AddWasteEntryUseCase.MAX_NOTES_LENGTH)) }
    }

    fun onDateSelected(dateMillis: Long) {
        form.update { it.copy(selectedDateMillis = dateMillis, dateError = null) }
    }

    fun onCompostingMethodSelected(method: CompostingMethod) {
        hasUserPickedMethod = true
        form.update { it.copy(compostingMethod = method) }
    }

    fun onSuccessfullyCompostedChange(composted: Boolean) {
        form.update { it.copy(successfullyComposted = composted) }
    }

    fun saveEntry() {
        val currentForm = form.value
        val weight = currentForm.weightInput.toDoubleOrNull()
        val weightError = when {
            currentForm.weightInput.isBlank() -> "Quantity is required."
            weight == null || !weight.isFinite() -> "Enter a valid quantity in kilograms."
            weight <= 0.0 -> "Quantity must be greater than zero."
            weight < MIN_QUANTITY_KG -> "Quantity must be at least 0.01 kg."
            weight > MAX_QUANTITY_KG -> "Quantity cannot exceed 100 kg."
            else -> null
        }
        val todayStartMillis = DateUtils.startOfDayMillis(LocalDate.now())
        val dateError = when {
            currentForm.selectedDateMillis <= 0L -> "Select a valid waste date."
            currentForm.selectedDateMillis > todayStartMillis -> "Waste date cannot be in the future."
            else -> null
        }
        if (weightError != null || dateError != null) {
            form.update { it.copy(weightError = weightError, dateError = dateError) }
            return
        }
        if (isSaving.value) return

        viewModelScope.launch {
            isSaving.value = true
            val now = System.currentTimeMillis()
            val composted = currentForm.successfullyComposted
            val result = addWasteEntry(
                WasteEntry(
                    wasteType = currentForm.wasteType,
                    weightKg = weight!!,
                    dateMillis = currentForm.selectedDateMillis,
                    notes = currentForm.notesInput.trim(),
                    createdAtMillis = now,
                    compostingMethod = currentForm.compostingMethod,
                    status = if (composted) {
                        WasteEntryStatus.COMPOSTED
                    } else {
                        WasteEntryStatus.LOGGED
                    },
                    updatedAtMillis = now
                )
            )
            isSaving.value = false
            result
                .onSuccess {
                    form.update {
                        it.copy(
                            weightInput = "",
                            notesInput = "",
                            weightError = null,
                            selectedDateMillis = DateUtils.startOfDayMillis(),
                            dateError = null,
                            successfullyComposted = false
                        )
                    }
                    message.value = if (composted) {
                        "Waste entry saved as successfully composted."
                    } else {
                        "Waste entry saved."
                    }
                }
                .onFailure { throwable ->
                    message.value = throwable.toFriendlyMessage("Could not save waste entry.")
                }
        }
    }

    fun deleteEntry(entryId: Long) {
        if (entryId <= 0L || entryId in deletingIds.value) return
        deletingIds.update { it + entryId }
        viewModelScope.launch {
            try {
                deleteWasteEntry(entryId)
                    .onSuccess { message.value = "Waste entry deleted." }
                    .onFailure { throwable ->
                        message.value = throwable.toFriendlyMessage("Could not delete waste entry.")
                    }
            } finally {
                deletingIds.update { it - entryId }
            }
        }
    }

    fun consumeMessage() {
        message.value = null
    }

    companion object {
        const val MIN_QUANTITY_KG = 0.01
        const val MAX_QUANTITY_KG = 100.0

        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                WasteEntryViewModel(
                    getWasteEntries = container.getWasteEntriesUseCase,
                    addWasteEntry = container.addWasteEntryUseCase,
                    deleteWasteEntry = container.deleteWasteEntryUseCase,
                    userSettingsRepository = container.userSettingsRepository
                )
            }
        }
    }
}
