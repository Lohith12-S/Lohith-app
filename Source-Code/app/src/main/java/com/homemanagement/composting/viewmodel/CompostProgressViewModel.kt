package com.homemanagement.composting.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.homemanagement.composting.data.AppContainer
import com.homemanagement.composting.usecase.GetCompostOverviewUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class CompostProgressViewModel(
    getCompostOverview: GetCompostOverviewUseCase
) : ViewModel() {

    val uiState: StateFlow<CompostProgressUiState> = getCompostOverview()
        .map { overview ->
            CompostProgressUiState(isLoading = false, overview = overview)
        }
        .catch { throwable ->
            emit(
                CompostProgressUiState(
                    isLoading = false,
                    errorMessage = throwable.message ?: "Unable to load compost progress."
                )
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = CompostProgressUiState()
        )

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                CompostProgressViewModel(
                    getCompostOverview = container.getCompostOverviewUseCase
                )
            }
        }
    }
}
