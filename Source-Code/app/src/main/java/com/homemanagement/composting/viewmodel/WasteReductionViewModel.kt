package com.homemanagement.composting.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.homemanagement.composting.data.AppContainer
import com.homemanagement.composting.domain.ReductionDateFilter
import com.homemanagement.composting.domain.WasteReductionCalculator
import com.homemanagement.composting.domain.repository.WasteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.time.ZoneId

private data class ReductionFilterOverlay(
    val selectedFilter: ReductionDateFilter = ReductionDateFilter.ALL_TIME,
    val customStartMillis: Long? = null,
    val customEndMillis: Long? = null
)

class WasteReductionViewModel(
    wasteRepository: WasteRepository,
    private val todayProvider: () -> LocalDate = { LocalDate.now() },
    private val zoneId: ZoneId = ZoneId.systemDefault()
) : ViewModel() {

    private val filterOverlay = MutableStateFlow(ReductionFilterOverlay())

    val uiState: StateFlow<WasteReductionUiState> = combine(
        wasteRepository.observeEntries(),
        filterOverlay
    ) { entries, filter ->
        val summary = WasteReductionCalculator.calculate(
            entries = entries,
            filter = filter.selectedFilter,
            customStartMillis = filter.customStartMillis,
            customEndMillis = filter.customEndMillis,
            today = todayProvider(),
            zoneId = zoneId
        )
        WasteReductionUiState(
            isLoading = false,
            selectedFilter = filter.selectedFilter,
            customStartMillis = filter.customStartMillis,
            customEndMillis = filter.customEndMillis,
            summary = summary
        )
    }
        .catch { throwable ->
            emit(
                WasteReductionUiState(
                    isLoading = false,
                    errorMessage = throwable.message ?: "Unable to calculate waste reduction."
                )
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = WasteReductionUiState()
        )

    fun onFilterSelected(filter: ReductionDateFilter) {
        filterOverlay.update { current ->
            if (filter == ReductionDateFilter.CUSTOM) {
                current.copy(selectedFilter = filter)
            } else {
                current.copy(
                    selectedFilter = filter,
                    customStartMillis = null,
                    customEndMillis = null
                )
            }
        }
    }

    fun onCustomStartDateSelected(localStartOfDayMillis: Long?) {
        filterOverlay.update { current ->
            val adjustedEnd = if (localStartOfDayMillis != null &&
                current.customEndMillis != null &&
                current.customEndMillis < localStartOfDayMillis
            ) {
                localStartOfDayMillis
            } else {
                current.customEndMillis
            }
            current.copy(
                selectedFilter = ReductionDateFilter.CUSTOM,
                customStartMillis = localStartOfDayMillis,
                customEndMillis = adjustedEnd
            )
        }
    }

    fun onCustomEndDateSelected(localStartOfDayMillis: Long?) {
        filterOverlay.update { current ->
            val adjustedStart = if (localStartOfDayMillis != null &&
                current.customStartMillis != null &&
                current.customStartMillis > localStartOfDayMillis
            ) {
                localStartOfDayMillis
            } else {
                current.customStartMillis
            }
            current.copy(
                selectedFilter = ReductionDateFilter.CUSTOM,
                customStartMillis = adjustedStart,
                customEndMillis = localStartOfDayMillis
            )
        }
    }

    fun clearFilters() {
        filterOverlay.value = ReductionFilterOverlay()
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                WasteReductionViewModel(wasteRepository = container.wasteRepository)
            }
        }
    }
}
