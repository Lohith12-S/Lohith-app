package com.homemanagement.composting.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.homemanagement.composting.data.AppContainer
import com.homemanagement.composting.domain.CompostProgressCalculator
import com.homemanagement.composting.domain.repository.CompostActivityRepository
import com.homemanagement.composting.domain.repository.CompostRepository
import com.homemanagement.composting.model.CompostActivity
import com.homemanagement.composting.model.CompostActivityCategory
import com.homemanagement.composting.model.CompostActivityMethod
import com.homemanagement.composting.model.CompostActivityStatus
import com.homemanagement.composting.model.CompostBatch
import com.homemanagement.composting.model.CompostBatchStatus
import com.homemanagement.composting.model.CompostBinType
import com.homemanagement.composting.model.CompostCycleStage
import com.homemanagement.composting.usecase.AddCompostBatchUseCase
import com.homemanagement.composting.usecase.DeleteCompostBatchUseCase
import com.homemanagement.composting.usecase.GetCompostOverviewUseCase
import com.homemanagement.composting.utils.DateUtils
import com.homemanagement.composting.utils.safeSuspendRunCatching
import com.homemanagement.composting.utils.toFriendlyMessage
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

private data class ProgressDialogState(
    val isSaving: Boolean = false,
    val message: String? = null,
    val showStartCycleDialog: Boolean = false,
    val newCycleName: String = "",
    val newCycleBinType: CompostBinType = CompostBinType.OUTDOOR_BIN,
    val newCycleCapacity: String = "30",
    val newCycleStartDateMillis: Long = DateUtils.startOfDayMillis(),
    val newCycleNameError: String? = null,
    val newCycleCapacityError: String? = null,
    val newCycleDateError: String? = null,
    val showTurningDialog: Boolean = false,
    val turningDateMillis: Long = DateUtils.startOfDayMillis(),
    val turningNotes: String = "",
    val turningDateError: String? = null,
    val showReadyConfirmDialog: Boolean = false,
    val checkedReadinessSigns: Set<String> = emptySet(),
    val showResetConfirmDialog: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class CompostProgressViewModel(
    getCompostOverview: GetCompostOverviewUseCase,
    private val compostRepository: CompostRepository,
    private val activityRepository: CompostActivityRepository,
    private val addCompostBatch: AddCompostBatchUseCase,
    private val deleteCompostBatch: DeleteCompostBatchUseCase,
    private val todayProvider: () -> LocalDate = { LocalDate.now() },
    private val zoneId: ZoneId = ZoneId.systemDefault()
) : ViewModel() {

    private val dialogState = MutableStateFlow(ProgressDialogState())

    private val overviewFlow = getCompostOverview()
    private val activitiesFlow = overviewFlow.flatMapLatest { overview ->
        val activeId = overview.activeBatch?.id
        if (activeId == null) {
            flowOf(emptyList())
        } else {
            activityRepository.observeActivitiesForBatch(activeId)
        }
    }

    val uiState: StateFlow<CompostProgressUiState> = combine(
        overviewFlow,
        activitiesFlow,
        dialogState
    ) { overview, activities, dialog ->
        val lastTurnMillis = overview.activeBatch?.lastTurnedDateMillis
        val daysSinceTurn = lastTurnMillis?.let { millis ->
            CompostProgressCalculator.elapsedDaysSince(
                dateMillis = millis,
                today = todayProvider(),
                zoneId = zoneId
            )
        }
        CompostProgressUiState(
            isLoading = false,
            overview = overview,
            activities = activities,
            daysSinceLastTurn = daysSinceTurn,
            isSaving = dialog.isSaving,
            message = dialog.message,
            showStartCycleDialog = dialog.showStartCycleDialog,
            newCycleName = dialog.newCycleName,
            newCycleBinType = dialog.newCycleBinType,
            newCycleCapacity = dialog.newCycleCapacity,
            newCycleStartDateMillis = dialog.newCycleStartDateMillis,
            newCycleNameError = dialog.newCycleNameError,
            newCycleCapacityError = dialog.newCycleCapacityError,
            newCycleDateError = dialog.newCycleDateError,
            showTurningDialog = dialog.showTurningDialog,
            turningDateMillis = dialog.turningDateMillis,
            turningNotes = dialog.turningNotes,
            turningDateError = dialog.turningDateError,
            showReadyConfirmDialog = dialog.showReadyConfirmDialog,
            checkedReadinessSigns = dialog.checkedReadinessSigns,
            showResetConfirmDialog = dialog.showResetConfirmDialog
        )
    }
        .catch { throwable ->
            emit(
                CompostProgressUiState(
                    isLoading = false,
                    errorMessage = throwable.toFriendlyMessage("Unable to load compost progress.")
                )
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = CompostProgressUiState()
        )

    // --- Start Cycle ---

    fun openStartCycleDialog() {
        val todayMillis = DateUtils.startOfDayMillis(todayProvider(), zoneId)
        dialogState.update {
            it.copy(
                showStartCycleDialog = true,
                newCycleName = "",
                newCycleBinType = CompostBinType.OUTDOOR_BIN,
                newCycleCapacity = "30",
                newCycleStartDateMillis = todayMillis,
                newCycleNameError = null,
                newCycleCapacityError = null,
                newCycleDateError = null
            )
        }
    }

    fun dismissStartCycleDialog() {
        dialogState.update { it.copy(showStartCycleDialog = false) }
    }

    fun onNewCycleNameChange(input: String) {
        dialogState.update { it.copy(newCycleName = input.take(40), newCycleNameError = null) }
    }

    fun onNewCycleBinTypeSelected(binType: CompostBinType) {
        dialogState.update { it.copy(newCycleBinType = binType) }
    }

    fun onNewCycleCapacityChange(input: String) {
        dialogState.update {
            it.copy(newCycleCapacity = sanitizeDecimalInput(input), newCycleCapacityError = null)
        }
    }

    fun onNewCycleStartDateSelected(localStartOfDayMillis: Long) {
        dialogState.update {
            it.copy(newCycleStartDateMillis = localStartOfDayMillis, newCycleDateError = null)
        }
    }

    fun confirmStartCycle() {
        val current = dialogState.value
        val capacity = current.newCycleCapacity.toDoubleOrNull()
        val nameError = when {
            current.newCycleName.isBlank() -> "Cycle or bin name is required."
            current.newCycleName.trim().length > 40 -> "Name must be 40 characters or fewer."
            else -> null
        }
        val capacityError = if (capacity == null || !capacity.isFinite() || capacity !in 0.5..500.0) {
            "Enter a capacity between 0.5 and 500 kg."
        } else {
            null
        }
        val todayMillis = DateUtils.startOfDayMillis(todayProvider(), zoneId)
        val dateError = when {
            current.newCycleStartDateMillis <= 0L -> "Select a valid start date."
            current.newCycleStartDateMillis > todayMillis -> "Start date cannot be in the future."
            else -> null
        }
        if (nameError != null || capacityError != null || dateError != null) {
            dialogState.update {
                it.copy(
                    newCycleNameError = nameError,
                    newCycleCapacityError = capacityError,
                    newCycleDateError = dateError
                )
            }
            return
        }
        if (current.isSaving) return

        viewModelScope.launch {
            dialogState.update { it.copy(isSaving = true) }
            val batch = CompostBatch(
                binName = current.newCycleName.trim(),
                binType = current.newCycleBinType,
                startDateMillis = current.newCycleStartDateMillis,
                capacityKg = capacity!!,
                status = CompostBatchStatus.ACTIVE,
                currentStage = CompostCycleStage.PREPARATION,
                createdAtMillis = System.currentTimeMillis()
            )
            addCompostBatch(batch, today = todayProvider(), zoneId = zoneId)
                .onSuccess { batchId ->
                    activityRepository.addActivity(
                        CompostActivity(
                            batchId = batchId,
                            category = CompostActivityCategory.STARTED_BATCH,
                            dateMillis = current.newCycleStartDateMillis,
                            method = CompostActivityMethod.MANUAL,
                            notes = "Started cycle \"${batch.binName}\" in Preparation stage.",
                            status = CompostActivityStatus.COMPLETED
                        )
                    )
                    dialogState.update {
                        it.copy(
                            isSaving = false,
                            showStartCycleDialog = false,
                            message = "Composting cycle started."
                        )
                    }
                }
                .onFailure { throwable ->
                    dialogState.update {
                        it.copy(
                            isSaving = false,
                            message = throwable.message ?: "Could not start composting cycle."
                        )
                    }
                }
        }
    }

    // --- Stage Updates ---

    fun onStageSelected(stage: CompostCycleStage) {
        val activeBatch = uiState.value.overview.activeBatch ?: return
        if (activeBatch.currentStage == stage) return

        if (stage == CompostCycleStage.READY_FOR_USE) {
            // Require explicit physical-readiness sign confirmation before marking ready.
            dialogState.update {
                it.copy(
                    showReadyConfirmDialog = true,
                    checkedReadinessSigns = emptySet()
                )
            }
            return
        }
        persistStageChange(activeBatch, stage, note = "Updated stage to ${stage.displayName}.")
    }

    fun toggleReadinessSign(signId: String) {
        dialogState.update { current ->
            val updated = if (signId in current.checkedReadinessSigns) {
                current.checkedReadinessSigns - signId
            } else {
                current.checkedReadinessSigns + signId
            }
            current.copy(checkedReadinessSigns = updated)
        }
    }

    fun dismissReadyConfirmDialog() {
        dialogState.update {
            it.copy(showReadyConfirmDialog = false, checkedReadinessSigns = emptySet())
        }
    }

    fun confirmReadyForUse() {
        val activeBatch = uiState.value.overview.activeBatch ?: return
        if (!uiState.value.canConfirmReady) return
        dialogState.update {
            it.copy(showReadyConfirmDialog = false, checkedReadinessSigns = emptySet())
        }
        persistStageChange(
            activeBatch = activeBatch,
            stage = CompostCycleStage.READY_FOR_USE,
            note = "Confirmed Ready for Use after inspecting physical signs (dark, crumbly, earthy, cool)."
        )
    }

    private fun persistStageChange(
        activeBatch: CompostBatch,
        stage: CompostCycleStage,
        note: String
    ) {
        viewModelScope.launch {
            dialogState.update { it.copy(isSaving = true) }
            safeSuspendRunCatching {
                compostRepository.updateBatchStage(activeBatch.id, stage)
                activityRepository.addActivity(
                    CompostActivity(
                        batchId = activeBatch.id,
                        category = CompostActivityCategory.UPDATED_STAGE,
                        dateMillis = DateUtils.startOfDayMillis(todayProvider(), zoneId),
                        method = CompostActivityMethod.MANUAL,
                        notes = note,
                        status = CompostActivityStatus.COMPLETED
                    )
                )
            }.onSuccess {
                dialogState.update {
                    it.copy(isSaving = false, message = "Stage updated to ${stage.displayName}.")
                }
            }.onFailure { throwable ->
                dialogState.update {
                    it.copy(
                        isSaving = false,
                        message = throwable.toFriendlyMessage("Could not update composting stage.")
                    )
                }
            }
        }
    }

    // --- Turning Date Recording ---

    fun openTurningDialog() {
        if (uiState.value.overview.activeBatch == null) return
        dialogState.update {
            it.copy(
                showTurningDialog = true,
                turningDateMillis = DateUtils.startOfDayMillis(todayProvider(), zoneId),
                turningNotes = "",
                turningDateError = null
            )
        }
    }

    fun dismissTurningDialog() {
        dialogState.update { it.copy(showTurningDialog = false) }
    }

    fun onTurningDateSelected(localStartOfDayMillis: Long) {
        dialogState.update {
            it.copy(turningDateMillis = localStartOfDayMillis, turningDateError = null)
        }
    }

    fun onTurningNotesChange(input: String) {
        dialogState.update { it.copy(turningNotes = input.take(160)) }
    }

    fun confirmRecordTurning() {
        val activeBatch = uiState.value.overview.activeBatch ?: return
        val current = dialogState.value
        val todayMillis = DateUtils.startOfDayMillis(todayProvider(), zoneId)
        if (current.turningDateMillis <= 0L) {
            dialogState.update { it.copy(turningDateError = "Select a valid turning date.") }
            return
        }
        if (current.turningDateMillis > todayMillis) {
            dialogState.update { it.copy(turningDateError = "Turning date cannot be in the future.") }
            return
        }
        if (current.turningDateMillis < activeBatch.startDateMillis) {
            dialogState.update {
                it.copy(turningDateError = "Turning date cannot be before the cycle start date.")
            }
            return
        }
        if (current.isSaving) return

        viewModelScope.launch {
            dialogState.update { it.copy(isSaving = true) }
            safeSuspendRunCatching {
                val latestTurn = maxOf(
                    activeBatch.lastTurnedDateMillis ?: current.turningDateMillis,
                    current.turningDateMillis
                )
                compostRepository.updateLastTurnedDate(activeBatch.id, latestTurn)
                activityRepository.addActivity(
                    CompostActivity(
                        batchId = activeBatch.id,
                        category = CompostActivityCategory.TURNED_PILE,
                        dateMillis = current.turningDateMillis,
                        method = CompostActivityMethod.MANUAL,
                        notes = current.turningNotes.trim().ifBlank { "Turned and aerated the compost pile." },
                        status = CompostActivityStatus.COMPLETED
                    )
                )
            }.onSuccess {
                dialogState.update {
                    it.copy(
                        isSaving = false,
                        showTurningDialog = false,
                        message = "Turning date recorded."
                    )
                }
            }.onFailure { throwable ->
                dialogState.update {
                    it.copy(
                        isSaving = false,
                        message = throwable.message ?: "Could not record turning date."
                    )
                }
            }
        }
    }

    // --- Reset Cycle ---

    fun requestResetCycle() {
        if (uiState.value.overview.activeBatch == null) return
        dialogState.update { it.copy(showResetConfirmDialog = true) }
    }

    fun dismissResetCycle() {
        dialogState.update { it.copy(showResetConfirmDialog = false) }
    }

    fun confirmResetCycle() {
        val activeBatch = uiState.value.overview.activeBatch ?: return
        if (dialogState.value.isSaving) return
        dialogState.update { it.copy(showResetConfirmDialog = false, isSaving = true) }

        viewModelScope.launch {
            safeSuspendRunCatching {
                activityRepository.deleteActivitiesForBatch(activeBatch.id)
                deleteCompostBatch(activeBatch.id).getOrThrow()
            }.onSuccess {
                dialogState.update {
                    it.copy(isSaving = false, message = "Active composting cycle reset.")
                }
            }.onFailure { throwable ->
                dialogState.update {
                    it.copy(
                        isSaving = false,
                        message = throwable.toFriendlyMessage("Could not reset composting cycle.")
                    )
                }
            }
        }
    }

    fun consumeMessage() {
        dialogState.update { it.copy(message = null) }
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
                CompostProgressViewModel(
                    getCompostOverview = container.getCompostOverviewUseCase,
                    compostRepository = container.compostRepository,
                    activityRepository = container.compostActivityRepository,
                    addCompostBatch = container.addCompostBatchUseCase,
                    deleteCompostBatch = container.deleteCompostBatchUseCase
                )
            }
        }
    }
}
