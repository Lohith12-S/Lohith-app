package com.homemanagement.composting.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.homemanagement.composting.data.AppContainer
import com.homemanagement.composting.model.WasteEntry
import com.homemanagement.composting.model.WasteType
import com.homemanagement.composting.usecase.AddWasteEntryUseCase
import com.homemanagement.composting.usecase.DeleteWasteEntryUseCase
import com.homemanagement.composting.usecase.GetWasteEntriesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private data class WasteEntryForm(
    val wasteType: WasteType = WasteType.VEGETABLE_SCRAPS,
    val weightInput: String = "",
    val notesInput: String = "",
    val weightError: String? = null
)

class WasteEntryViewModel(
    getWasteEntries: GetWasteEntriesUseCase,
    private val addWasteEntry: AddWasteEntryUseCase,
    private val deleteWasteEntry: DeleteWasteEntryUseCase
) : ViewModel() {

    private val form = MutableStateFlow(WasteEntryForm())
    private val message = MutableStateFlow<String?>(null)
    private val isSaving = MutableStateFlow(false)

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
            isSaving = saving,
            message = currentMessage
        )
    }
        .catch { throwable ->
            emit(
                WasteEntryUiState(
                    isLoading = false,
                    message = throwable.message ?: "Unable to load waste entries."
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
        val filtered = input.filter { it.isDigit() || it == '.' }.let { value ->
            val firstDot = value.indexOf('.')
            if (firstDot == -1) {
                value
            } else {
                value.substring(0, firstDot + 1) +
                    value.substring(firstDot + 1).filter { it != '.' }
            }
        }.take(6)

        form.update { it.copy(weightInput = filtered, weightError = null) }
    }

    fun onNotesChange(input: String) {
        form.update { it.copy(notesInput = input.take(240)) }
    }

    fun saveEntry() {
        val currentForm = form.value
        val weight = currentForm.weightInput.toDoubleOrNull()
        if (weight == null || weight <= 0.0 || weight > 100.0) {
            form.update {
                it.copy(weightError = "Enter a weight between 0.01 and 100 kg.")
            }
            return
        }
        if (isSaving.value) return

        viewModelScope.launch {
            isSaving.value = true
            val result = addWasteEntry(
                WasteEntry(
                    wasteType = currentForm.wasteType,
                    weightKg = weight,
                    dateMillis = System.currentTimeMillis(),
                    notes = currentForm.notesInput.trim()
                )
            )
            isSaving.value = false
            result
                .onSuccess {
                    form.update {
                        it.copy(weightInput = "", notesInput = "", weightError = null)
                    }
                    message.value = "Waste entry saved."
                }
                .onFailure { throwable ->
                    message.value = throwable.message ?: "Could not save waste entry."
                }
        }
    }

    fun deleteEntry(entryId: Long) {
        viewModelScope.launch {
            deleteWasteEntry(entryId)
                .onSuccess { message.value = "Waste entry deleted." }
                .onFailure { throwable ->
                    message.value = throwable.message ?: "Could not delete waste entry."
                }
        }
    }

    fun consumeMessage() {
        message.value = null
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                WasteEntryViewModel(
                    getWasteEntries = container.getWasteEntriesUseCase,
                    addWasteEntry = container.addWasteEntryUseCase,
                    deleteWasteEntry = container.deleteWasteEntryUseCase
                )
            }
        }
    }
}
