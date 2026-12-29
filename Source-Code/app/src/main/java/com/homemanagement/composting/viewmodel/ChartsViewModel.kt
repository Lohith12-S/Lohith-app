package com.homemanagement.composting.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.homemanagement.composting.data.AppContainer
import com.homemanagement.composting.domain.ChartGranularity
import com.homemanagement.composting.domain.ChartsDataBuilder
import com.homemanagement.composting.domain.repository.CompostRepository
import com.homemanagement.composting.domain.repository.WasteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.ZoneId

class ChartsViewModel(
    wasteRepository: WasteRepository,
    compostRepository: CompostRepository,
    private val todayProvider: () -> LocalDate = { LocalDate.now() },
    private val zoneId: ZoneId = ZoneId.systemDefault()
) : ViewModel() {

    private val selectedGranularity = MutableStateFlow(ChartGranularity.DAILY)

    val uiState: StateFlow<ChartsUiState> = combine(
        wasteRepository.observeEntries(),
        compostRepository.observeActiveBatch(),
        selectedGranularity
    ) { entries, activeBatch, granularity ->
        ChartsUiState(
            isLoading = false,
            selectedGranularity = granularity,
            data = ChartsDataBuilder.build(
                entries = entries,
                activeBatch = activeBatch,
                today = todayProvider(),
                zoneId = zoneId
            )
        )
    }
        .catch { throwable ->
            emit(
                ChartsUiState(
                    isLoading = false,
                    errorMessage = throwable.message ?: "Unable to load charts."
                )
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = ChartsUiState()
        )

    fun onGranularitySelected(granularity: ChartGranularity) {
        selectedGranularity.value = granularity
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                ChartsViewModel(
                    wasteRepository = container.wasteRepository,
                    compostRepository = container.compostRepository
                )
            }
        }
    }
}
