package com.homemanagement.composting.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.homemanagement.composting.data.AppContainer
import com.homemanagement.composting.model.WasteEntry
import com.homemanagement.composting.model.WasteSummary
import com.homemanagement.composting.usecase.AddWasteEntryUseCase
import com.homemanagement.composting.usecase.DeleteWasteEntryUseCase
import com.homemanagement.composting.usecase.GetDashboardDataUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(
    getDashboardData: GetDashboardDataUseCase,
    private val addWasteEntry: AddWasteEntryUseCase,
    private val deleteWasteEntry: DeleteWasteEntryUseCase
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = getDashboardData()
        .map { dashboard ->
            HomeUiState(
                isLoading = false,
                summary = WasteSummary(
                    entryCount = dashboard.entryCount,
                    totalWeightKg = dashboard.totalKitchenWasteKg,
                    latestEntry = dashboard.latestEntry,
                    compostedWeightKg = dashboard.compostedWasteKg
                ),
                dashboard = dashboard
            )
        }
        .catch { throwable ->
            emit(
                HomeUiState(
                    isLoading = false,
                    errorMessage = throwable.message ?: "Unable to load waste data."
                )
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = HomeUiState()
        )

    fun addEntry(entry: WasteEntry) {
        viewModelScope.launch {
            addWasteEntry(entry)
        }
    }

    fun deleteEntry(entryId: Long) {
        viewModelScope.launch {
            deleteWasteEntry(entryId)
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                HomeViewModel(
                    getDashboardData = container.getDashboardDataUseCase,
                    addWasteEntry = container.addWasteEntryUseCase,
                    deleteWasteEntry = container.deleteWasteEntryUseCase
                )
            }
        }
    }
}
