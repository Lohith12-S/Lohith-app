package com.homemanagement.composting.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.homemanagement.composting.data.AppContainer
import com.homemanagement.composting.model.CompostBatch
import com.homemanagement.composting.model.CompostBatchStatus
import com.homemanagement.composting.model.CompostBinType
import com.homemanagement.composting.usecase.AddCompostBatchUseCase
import com.homemanagement.composting.usecase.CompleteCompostBatchUseCase
import com.homemanagement.composting.usecase.DeleteCompostBatchUseCase
import com.homemanagement.composting.usecase.GetCompostOverviewUseCase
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
import java.time.LocalDate

private data class CompostSetupForm(
    val binNameInput: String = "",
    val selectedBinType: CompostBinType = CompostBinType.OUTDOOR_BIN,
    val capacityInput: String = "30",
    val startDateMillis: Long = DateUtils.startOfDayMillis(),
    val binNameError: String? = null,
    val capacityError: String? = null,
    val startDateError: String? = null,
    val showCompleteDialog: Boolean = false,
    val compostedWeightInput: String = "",
    val compostedWeightError: String? = null
)

class CompostSetupViewModel(
    getCompostOverview: GetCompostOverviewUseCase,
    private val addCompostBatch: AddCompostBatchUseCase,
    private val completeCompostBatch: CompleteCompostBatchUseCase,
    private val deleteCompostBatch: DeleteCompostBatchUseCase
) : ViewModel() {

    private val form = MutableStateFlow(CompostSetupForm())
    private val isSaving = MutableStateFlow(false)
    private val deletingBatchIds = MutableStateFlow<Set<Long>>(emptySet())
    private val message = MutableStateFlow<String?>(null)

    val uiState: StateFlow<CompostSetupUiState> = combine(
        getCompostOverview(),
        form,
        isSaving,
        message
    ) { overview, formState, saving, currentMessage ->
        CompostSetupUiState(
            isLoading = false,
            activeBatch = overview.activeBatch,
            completedBatches = overview.completedBatches,
            binNameInput = formState.binNameInput,
            selectedBinType = formState.selectedBinType,
            capacityInput = formState.capacityInput,
            startDateMillis = formState.startDateMillis,
            binNameError = formState.binNameError,
            capacityError = formState.capacityError,
            startDateError = formState.startDateError,
            isSaving = saving,
            showCompleteDialog = formState.showCompleteDialog,
            compostedWeightInput = formState.compostedWeightInput,
            compostedWeightError = formState.compostedWeightError,
            message = currentMessage
        )
    }
        .catch { throwable ->
            emit(
                CompostSetupUiState(
                    isLoading = false,
                    message = throwable.toFriendlyMessage("Unable to load compost batches.")
                )
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = CompostSetupUiState()
        )

    fun onBinNameChange(input: String) {
        form.update { it.copy(binNameInput = input.take(40), binNameError = null) }
    }

    fun onBinTypeSelected(binType: CompostBinType) {
        form.update { it.copy(selectedBinType = binType) }
    }

    fun onCapacityChange(input: String) {
        form.update { it.copy(capacityInput = sanitizeDecimalInput(input), capacityError = null) }
    }

    fun onStartDateSelected(localStartOfDayMillis: Long) {
        form.update { it.copy(startDateMillis = localStartOfDayMillis, startDateError = null) }
    }

    fun startBatch() {
        val current = form.value
        val capacity = current.capacityInput.toDoubleOrNull()
        val nameError = when {
            current.binNameInput.isBlank() -> "Bin name is required."
            current.binNameInput.trim().length > 40 -> "Bin name must be 40 characters or fewer."
            else -> null
        }
        val capacityError = if (capacity == null || !capacity.isFinite() || capacity !in 0.5..500.0) {
            "Enter a capacity between 0.5 and 500 kg."
        } else {
            null
        }
        val todayStartMillis = DateUtils.startOfDayMillis(LocalDate.now())
        val startDateError = when {
            current.startDateMillis <= 0L -> "Select a valid start date."
            current.startDateMillis > todayStartMillis -> "Start date cannot be in the future."
            else -> null
        }
        if (nameError != null || capacityError != null || startDateError != null) {
            form.update {
                it.copy(
                    binNameError = nameError,
                    capacityError = capacityError,
                    startDateError = startDateError
                )
            }
            return
        }
        if (isSaving.value) return

        viewModelScope.launch {
            isSaving.value = true
            val result = addCompostBatch(
                CompostBatch(
                    binName = current.binNameInput.trim(),
                    binType = current.selectedBinType,
                    startDateMillis = current.startDateMillis,
                    capacityKg = capacity!!,
                    status = CompostBatchStatus.ACTIVE,
                    createdAtMillis = System.currentTimeMillis()
                ),
                today = LocalDate.now()
            )
            isSaving.value = false
            result
                .onSuccess {
                    form.update {
                        it.copy(
                            binNameInput = "",
                            selectedBinType = CompostBinType.OUTDOOR_BIN,
                            capacityInput = "30",
                            startDateMillis = DateUtils.startOfDayMillis(),
                            binNameError = null,
                            capacityError = null,
                            startDateError = null
                        )
                    }
                    message.value = "Compost batch started."
                }
                .onFailure { throwable ->
                    message.value = throwable.message ?: "Could not start compost batch."
                }
        }
    }

    fun requestCompleteActiveBatch() {
        if (uiState.value.activeBatch == null) return
        form.update {
            it.copy(
                showCompleteDialog = true,
                compostedWeightInput = "",
                compostedWeightError = null
            )
        }
    }

    fun dismissCompleteDialog() {
        form.update {
            it.copy(
                showCompleteDialog = false,
                compostedWeightInput = "",
                compostedWeightError = null
            )
        }
    }

    fun onCompostedWeightChange(input: String) {
        form.update {
            it.copy(
                compostedWeightInput = sanitizeDecimalInput(input),
                compostedWeightError = null
            )
        }
    }

    fun confirmCompleteActiveBatch() {
        val batch = uiState.value.activeBatch ?: return
        val weight = form.value.compostedWeightInput.toDoubleOrNull()
        if (weight == null || !weight.isFinite() || weight !in 0.01..500.0) {
            form.update {
                it.copy(compostedWeightError = "Enter a weight between 0.01 and 500 kg.")
            }
            return
        }
        if (isSaving.value) return

        viewModelScope.launch {
            isSaving.value = true
            val result = completeCompostBatch(batchId = batch.id, compostedWeightKg = weight)
            isSaving.value = false
            result
                .onSuccess {
                    form.update {
                        it.copy(
                            showCompleteDialog = false,
                            compostedWeightInput = "",
                            compostedWeightError = null
                        )
                    }
                    message.value = "Batch completed. Composted weight saved."
                }
                .onFailure { throwable ->
                    form.update {
                        it.copy(
                            compostedWeightError = throwable.message
                                ?: "Could not complete compost batch."
                        )
                    }
                }
        }
    }

    fun deleteBatch(batchId: Long) {
        if (batchId <= 0L || batchId in deletingBatchIds.value) return
        deletingBatchIds.update { it + batchId }
        viewModelScope.launch {
            try {
                deleteCompostBatch(batchId)
                    .onSuccess { message.value = "Compost batch deleted." }
                    .onFailure { throwable ->
                        message.value = throwable.toFriendlyMessage("Could not delete compost batch.")
                    }
            } finally {
                deletingBatchIds.update { it - batchId }
            }
        }
    }

    fun consumeMessage() {
        message.value = null
    }

    private fun sanitizeDecimalInput(input: String): String =
        input.filter { it.isDigit() || it == '.' }.let { value ->
            val firstDot = value.indexOf('.')
            if (firstDot == -1) {
                value
            } else {
                value.substring(0, firstDot + 1) +
                    value.substring(firstDot + 1).filter { it != '.' }
            }
        }.take(7)

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                CompostSetupViewModel(
                    getCompostOverview = container.getCompostOverviewUseCase,
                    addCompostBatch = container.addCompostBatchUseCase,
                    completeCompostBatch = container.completeCompostBatchUseCase,
                    deleteCompostBatch = container.deleteCompostBatchUseCase
                )
            }
        }
    }
}
