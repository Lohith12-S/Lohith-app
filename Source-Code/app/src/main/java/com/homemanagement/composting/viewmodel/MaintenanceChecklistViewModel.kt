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
import com.homemanagement.composting.model.CompostActivityMethod
import com.homemanagement.composting.model.CompostActivityStatus
import com.homemanagement.composting.model.MaintenanceCheckStatus
import com.homemanagement.composting.model.MaintenanceChecklistDefinition
import com.homemanagement.composting.model.MaintenanceItemType
import com.homemanagement.composting.usecase.GetMaintenanceChecklistUseCase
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
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

private data class MaintenanceUiOverlay(
    val selectedFilter: MaintenanceItemType? = null,
    val isSaving: Boolean = false,
    val message: String? = null,
    val editingDefinition: MaintenanceChecklistDefinition? = null,
    val editingEntryId: Long? = null,
    val dialogStatus: CompostActivityStatus = CompostActivityStatus.COMPLETED,
    val dialogDateMillis: Long = DateUtils.startOfDayMillis(),
    val dialogNotes: String = "",
    val dialogDateError: String? = null,
    val pendingDeleteEntry: CompostActivity? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class MaintenanceChecklistViewModel(
    getMaintenanceChecklist: GetMaintenanceChecklistUseCase,
    private val compostRepository: CompostRepository,
    private val activityRepository: CompostActivityRepository,
    private val todayProvider: () -> LocalDate = { LocalDate.now() },
    private val zoneId: ZoneId = ZoneId.systemDefault()
) : ViewModel() {

    private val definitions: List<MaintenanceChecklistDefinition> = getMaintenanceChecklist()
    private val overlay = MutableStateFlow(MaintenanceUiOverlay())

    private val activeBatchFlow = compostRepository.observeActiveBatch()
    private val maintenanceActivitiesFlow = activeBatchFlow.flatMapLatest { activeBatch ->
        if (activeBatch != null) {
            activityRepository.observeActivitiesForBatch(activeBatch.id)
        } else {
            activityRepository.observeActivities()
        }
    }

    val uiState: StateFlow<MaintenanceChecklistUiState> = combine(
        activeBatchFlow,
        maintenanceActivitiesFlow,
        overlay
    ) { activeBatch, allActivities, currentOverlay ->
        val maintenanceHistory = allActivities
            .filter { it.category in MaintenanceItemType.ALL_CATEGORIES }
            .sortedWith(compareByDescending<CompostActivity> { it.dateMillis }.thenByDescending { it.id })

        val statuses = definitions.map { def ->
            val matching = maintenanceHistory.filter { it.category == def.type.activityCategory }
            MaintenanceCheckStatus(
                definition = def,
                latestEntry = matching.firstOrNull(),
                totalEntries = matching.size
            )
        }

        val elapsedDays = activeBatch?.let {
            CompostProgressCalculator.elapsedDaysSince(
                dateMillis = it.startDateMillis,
                today = todayProvider(),
                zoneId = zoneId
            )
        } ?: 0

        MaintenanceChecklistUiState(
            isLoading = false,
            activeBatch = activeBatch,
            elapsedDays = elapsedDays,
            items = statuses,
            history = maintenanceHistory,
            selectedFilter = currentOverlay.selectedFilter,
            isSaving = currentOverlay.isSaving,
            message = currentOverlay.message,
            editingDefinition = currentOverlay.editingDefinition,
            editingEntryId = currentOverlay.editingEntryId,
            dialogStatus = currentOverlay.dialogStatus,
            dialogDateMillis = currentOverlay.dialogDateMillis,
            dialogNotes = currentOverlay.dialogNotes,
            dialogDateError = currentOverlay.dialogDateError,
            pendingDeleteEntry = currentOverlay.pendingDeleteEntry
        )
    }
        .catch { throwable ->
            emit(
                MaintenanceChecklistUiState(
                    isLoading = false,
                    items = definitions.map { MaintenanceCheckStatus(definition = it) },
                    message = throwable.toFriendlyMessage("Unable to load maintenance checklist.")
                )
            )
        }
        .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = MaintenanceChecklistUiState(
            items = definitions.map { MaintenanceCheckStatus(definition = it) }
        )
    )

    fun onFilterSelected(type: MaintenanceItemType?) {
        overlay.update { it.copy(selectedFilter = type) }
    }

    fun openLogDialog(definition: MaintenanceChecklistDefinition) {
        val todayMillis = DateUtils.startOfDayMillis(todayProvider(), zoneId)
        overlay.update {
            it.copy(
                editingDefinition = definition,
                editingEntryId = null,
                dialogStatus = CompostActivityStatus.COMPLETED,
                dialogDateMillis = todayMillis,
                dialogNotes = "",
                dialogDateError = null
            )
        }
    }

    fun openEditDialog(entry: CompostActivity) {
        val type = MaintenanceItemType.fromCategory(entry.category) ?: return
        val definition = definitions.firstOrNull { it.type == type } ?: return
        overlay.update {
            it.copy(
                editingDefinition = definition,
                editingEntryId = entry.id,
                dialogStatus = entry.status,
                dialogDateMillis = entry.dateMillis,
                dialogNotes = entry.notes,
                dialogDateError = null
            )
        }
    }

    fun dismissDialog() {
        overlay.update {
            it.copy(
                editingDefinition = null,
                editingEntryId = null,
                dialogDateError = null
            )
        }
    }

    fun onDialogStatusSelected(status: CompostActivityStatus) {
        overlay.update { it.copy(dialogStatus = status, dialogDateError = null) }
    }

    fun onDialogDateSelected(localStartOfDayMillis: Long) {
        overlay.update { it.copy(dialogDateMillis = localStartOfDayMillis, dialogDateError = null) }
    }

    fun onDialogNotesChange(input: String) {
        overlay.update { it.copy(dialogNotes = input.take(200)) }
    }

    fun saveDialogEntry() {
        val current = overlay.value
        val definition = current.editingDefinition ?: return
        val activeBatch = uiState.value.activeBatch
        val todayMillis = DateUtils.startOfDayMillis(todayProvider(), zoneId)

        if (current.dialogDateMillis <= 0L) {
            overlay.update { it.copy(dialogDateError = "Select a valid check date.") }
            return
        }
        if (current.dialogStatus == CompostActivityStatus.COMPLETED && current.dialogDateMillis > todayMillis) {
            overlay.update { it.copy(dialogDateError = "Completed date cannot be in the future.") }
            return
        }
        if (activeBatch != null && current.dialogDateMillis < activeBatch.startDateMillis) {
            overlay.update {
                it.copy(dialogDateError = "Date cannot be before the active cycle start date.")
            }
            return
        }
        if (current.isSaving) return

        viewModelScope.launch {
            overlay.update { it.copy(isSaving = true) }
            safeSuspendRunCatching {
                val now = System.currentTimeMillis()
                val note = current.dialogNotes.trim().ifBlank {
                    if (current.dialogStatus == CompostActivityStatus.COMPLETED) {
                        definition.defaultNote
                    } else {
                        "${definition.title} marked ${current.dialogStatus.displayName.lowercase()}."
                    }
                }
                val entryId = current.editingEntryId
                if (entryId == null) {
                    activityRepository.addActivity(
                        CompostActivity(
                            batchId = activeBatch?.id,
                            category = definition.type.activityCategory,
                            dateMillis = current.dialogDateMillis,
                            method = CompostActivityMethod.MANUAL,
                            notes = note,
                            status = current.dialogStatus,
                            createdAtMillis = now,
                            updatedAtMillis = now
                        )
                    )
                } else {
                    val existing = activityRepository.getActivity(entryId)
                    if (existing != null) {
                        activityRepository.updateActivity(
                            existing.copy(
                                dateMillis = current.dialogDateMillis,
                                notes = note,
                                status = current.dialogStatus,
                                updatedAtMillis = now
                            )
                        )
                    }
                }

                // Keep Progress Tracker's lastTurnedDateMillis synchronized when logging a completed turn.
                if (definition.type == MaintenanceItemType.TURNING &&
                    current.dialogStatus == CompostActivityStatus.COMPLETED &&
                    activeBatch != null
                ) {
                    val latestTurn = maxOf(
                        activeBatch.lastTurnedDateMillis ?: current.dialogDateMillis,
                        current.dialogDateMillis
                    )
                    compostRepository.updateLastTurnedDate(activeBatch.id, latestTurn)
                }
            }.onSuccess {
                overlay.update {
                    it.copy(
                        isSaving = false,
                        editingDefinition = null,
                        editingEntryId = null,
                        message = if (current.editingEntryId == null) {
                            "${definition.title} check saved."
                        } else {
                            "${definition.title} check updated."
                        }
                    )
                }
            }.onFailure { throwable ->
                overlay.update {
                    it.copy(
                        isSaving = false,
                        message = throwable.message ?: "Unable to save maintenance check."
                    )
                }
            }
        }
    }

    fun quickComplete(definition: MaintenanceChecklistDefinition) {
        val activeBatch = uiState.value.activeBatch
        val todayMillis = DateUtils.startOfDayMillis(todayProvider(), zoneId)
        if (overlay.value.isSaving) return

        viewModelScope.launch {
            overlay.update { it.copy(isSaving = true) }
            runCatching {
                val now = System.currentTimeMillis()
                activityRepository.addActivity(
                    CompostActivity(
                        batchId = activeBatch?.id,
                        category = definition.type.activityCategory,
                        dateMillis = todayMillis,
                        method = CompostActivityMethod.MANUAL,
                        notes = definition.defaultNote,
                        status = CompostActivityStatus.COMPLETED,
                        createdAtMillis = now,
                        updatedAtMillis = now
                    )
                )
                if (definition.type == MaintenanceItemType.TURNING && activeBatch != null) {
                    val latestTurn = maxOf(activeBatch.lastTurnedDateMillis ?: todayMillis, todayMillis)
                    compostRepository.updateLastTurnedDate(activeBatch.id, latestTurn)
                }
            }.onSuccess {
                overlay.update {
                    it.copy(isSaving = false, message = "${definition.title} marked completed.")
                }
            }.onFailure { throwable ->
                overlay.update {
                    it.copy(
                        isSaving = false,
                        message = throwable.message ?: "Unable to update maintenance check."
                    )
                }
            }
        }
    }

    fun requestDelete(entry: CompostActivity) {
        overlay.update { it.copy(pendingDeleteEntry = entry) }
    }

    fun dismissDelete() {
        overlay.update { it.copy(pendingDeleteEntry = null) }
    }

    fun confirmDelete() {
        val entry = overlay.value.pendingDeleteEntry ?: return
        if (overlay.value.isSaving) return
        overlay.update { it.copy(pendingDeleteEntry = null, isSaving = true) }
        viewModelScope.launch {
            safeSuspendRunCatching {
                activityRepository.deleteActivityById(entry.id)
                // Recalculate lastTurnedDateMillis cleanly if a turning record was deleted.
                val activeBatch = uiState.value.activeBatch
                if (entry.category == MaintenanceItemType.TURNING.activityCategory && activeBatch != null) {
                    val remainingLatest = uiState.value.history
                        .filter {
                            it.id != entry.id &&
                                it.category == MaintenanceItemType.TURNING.activityCategory &&
                                it.status == CompostActivityStatus.COMPLETED
                        }
                        .maxOfOrNull { it.dateMillis }
                    compostRepository.updateLastTurnedDate(activeBatch.id, remainingLatest)
                }
            }.onSuccess {
                overlay.update { it.copy(isSaving = false, message = "Maintenance record deleted.") }
            }.onFailure { throwable ->
                overlay.update {
                    it.copy(
                        isSaving = false,
                        message = throwable.message ?: "Unable to delete maintenance record."
                    )
                }
            }
        }
    }

    fun consumeMessage() {
        overlay.update { it.copy(message = null) }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                MaintenanceChecklistViewModel(
                    getMaintenanceChecklist = container.getMaintenanceChecklistUseCase,
                    compostRepository = container.compostRepository,
                    activityRepository = container.compostActivityRepository
                )
            }
        }
    }
}
