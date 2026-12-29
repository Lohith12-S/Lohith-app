package com.homemanagement.composting.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.homemanagement.composting.data.AppContainer
import com.homemanagement.composting.domain.repository.UserSettingsRepository
import com.homemanagement.composting.model.CompostingMethod
import com.homemanagement.composting.model.CompostingMethodsGuideBundle
import com.homemanagement.composting.usecase.GetCompostingMethodsGuideUseCase
import com.homemanagement.composting.utils.safeSuspendRunCatching
import com.homemanagement.composting.utils.toFriendlyMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CompostingMethodsViewModel(
    getCompostingMethodsGuide: GetCompostingMethodsGuideUseCase,
    private val userSettingsRepository: UserSettingsRepository
) : ViewModel() {

    private val bundle: CompostingMethodsGuideBundle = getCompostingMethodsGuide()
    private val activeDetailMethod = MutableStateFlow<CompostingMethod?>(null)
    private val isSaving = MutableStateFlow(false)
    private val message = MutableStateFlow<String?>(null)

    val uiState: StateFlow<CompostingMethodsUiState> = combine(
        userSettingsRepository.userSettings,
        activeDetailMethod,
        isSaving,
        message
    ) { settings, selectedDetail, saving, currentMessage ->
        val normalizedSaved = normalizeGuidedMethod(settings.defaultCompostingMethod)
        val detailMethod = selectedDetail?.let(::normalizeGuidedMethod) ?: normalizedSaved
        CompostingMethodsUiState(
            guides = bundle.guides,
            comparisonRows = bundle.comparisonRows,
            acceptableWasteRows = bundle.acceptableWasteRows,
            savedMethod = normalizedSaved,
            activeDetailMethod = detailMethod,
            isSaving = saving,
            message = currentMessage
        )
    }
        .catch { throwable ->
            emit(
                CompostingMethodsUiState(
                    guides = bundle.guides,
                    comparisonRows = bundle.comparisonRows,
                    acceptableWasteRows = bundle.acceptableWasteRows,
                    message = throwable.toFriendlyMessage("Unable to load saved composting method.")
                )
            )
        }
        .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = CompostingMethodsUiState(
            guides = bundle.guides,
            comparisonRows = bundle.comparisonRows,
            acceptableWasteRows = bundle.acceptableWasteRows
        )
    )

    fun inspectMethod(method: CompostingMethod) {
        if (method in CompostingMethodsGuideBundle.GUIDED_METHODS) {
            activeDetailMethod.value = method
        }
    }

    fun selectPreferredMethod(method: CompostingMethod) {
        if (method !in CompostingMethodsGuideBundle.GUIDED_METHODS || isSaving.value) return
        viewModelScope.launch {
            isSaving.value = true
            safeSuspendRunCatching {
                userSettingsRepository.updateDefaultCompostingMethod(method)
            }.onSuccess {
                activeDetailMethod.value = method
                val label = bundle.guides.firstOrNull { it.method == method }?.title
                    ?: method.displayName
                message.value = "Saved $label as your preferred composting method."
            }.onFailure { throwable ->
                message.value = throwable.toFriendlyMessage("Unable to save selected composting method.")
            }
            isSaving.value = false
        }
    }

    fun consumeMessage() {
        message.value = null
    }

    private fun normalizeGuidedMethod(method: CompostingMethod): CompostingMethod =
        if (method in CompostingMethodsGuideBundle.GUIDED_METHODS) {
            method
        } else {
            CompostingMethod.COMPOST_BIN
        }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                CompostingMethodsViewModel(
                    getCompostingMethodsGuide = container.getCompostingMethodsGuideUseCase,
                    userSettingsRepository = container.userSettingsRepository
                )
            }
        }
    }
}
