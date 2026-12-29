package com.homemanagement.composting.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.homemanagement.composting.data.AppContainer
import com.homemanagement.composting.domain.repository.SetupChecklistRepository
import com.homemanagement.composting.model.CompostSetupStep
import com.homemanagement.composting.usecase.GetCompostSetupGuideUseCase
import com.homemanagement.composting.utils.safeSuspendRunCatching
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CompostSetupGuideViewModel(
    getCompostSetupGuide: GetCompostSetupGuideUseCase,
    private val checklistRepository: SetupChecklistRepository
) : ViewModel() {

    private val steps: List<CompostSetupStep> = getCompostSetupGuide()
    private val expandedStepId = MutableStateFlow(steps.firstOrNull()?.id)
    private val showResetDialog = MutableStateFlow(false)

    val uiState: StateFlow<CompostSetupGuideUiState> = combine(
        checklistRepository.checkedItemIds,
        expandedStepId,
        showResetDialog
    ) { checkedIds, currentExpanded, resetVisible ->
        CompostSetupGuideUiState(
            steps = steps,
            checkedItemIds = checkedIds,
            expandedStepId = currentExpanded,
            showResetDialog = resetVisible
        )
    }
        .catch {
            emit(
                CompostSetupGuideUiState(
                    steps = steps,
                    expandedStepId = steps.firstOrNull()?.id
                )
            )
        }
        .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = CompostSetupGuideUiState(
            steps = steps,
            expandedStepId = steps.firstOrNull()?.id
        )
    )

    fun toggleExpandedStep(stepId: String) {
        expandedStepId.value = if (expandedStepId.value == stepId) null else stepId
    }

    fun selectStep(stepId: String) {
        if (steps.any { it.id == stepId }) {
            expandedStepId.value = stepId
        }
    }

    fun toggleChecklistItem(itemId: String) {
        viewModelScope.launch {
            safeSuspendRunCatching {
                checklistRepository.toggleItem(itemId)
            }
        }
    }

    fun toggleStepCompletion(step: CompostSetupStep) {
        val isCompleted = uiState.value.isStepCompleted(step)
        viewModelScope.launch {
            safeSuspendRunCatching {
                checklistRepository.setStepCompleted(
                    itemIds = step.checklist.map { it.id },
                    completed = !isCompleted
                )
            }
        }
    }

    fun requestReset() {
        showResetDialog.value = true
    }

    fun dismissReset() {
        showResetDialog.value = false
    }

    fun confirmReset() {
        showResetDialog.value = false
        viewModelScope.launch {
            safeSuspendRunCatching {
                checklistRepository.resetAll()
            }
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                CompostSetupGuideViewModel(
                    getCompostSetupGuide = container.getCompostSetupGuideUseCase,
                    checklistRepository = container.setupChecklistRepository
                )
            }
        }
    }
}
