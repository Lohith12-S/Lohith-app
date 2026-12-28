package com.homemanagement.composting.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.homemanagement.composting.data.AppContainer
import com.homemanagement.composting.usecase.GetWasteReportUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class ReportsViewModel(
    getWasteReport: GetWasteReportUseCase
) : ViewModel() {

    val uiState: StateFlow<ReportsUiState> = getWasteReport()
        .map { report ->
            ReportsUiState(isLoading = false, report = report)
        }
        .catch { throwable ->
            emit(
                ReportsUiState(
                    isLoading = false,
                    errorMessage = throwable.message ?: "Unable to load reports."
                )
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = ReportsUiState()
        )

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                ReportsViewModel(getWasteReport = container.getWasteReportUseCase)
            }
        }
    }
}
