package com.homemanagement.composting.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.homemanagement.composting.data.AppContainer
import com.homemanagement.composting.model.ReportPeriod
import com.homemanagement.composting.usecase.GetWasteReportUseCase
import com.homemanagement.composting.utils.DateUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.temporal.WeekFields

private data class ReportFilterState(
    val period: ReportPeriod = ReportPeriod.OVERALL,
    val customStartMillis: Long? = null,
    val customEndMillis: Long? = null,
    val retryNonce: Int = 0
)

@OptIn(ExperimentalCoroutinesApi::class)
class ReportsViewModel(
    private val getWasteReport: GetWasteReportUseCase,
    private val todayProvider: () -> LocalDate = { LocalDate.now() },
    private val zoneId: ZoneId = ZoneId.systemDefault()
) : ViewModel() {

    private val filterState = MutableStateFlow(ReportFilterState())

    val uiState: StateFlow<ReportsUiState> = filterState
        .flatMapLatest { filter ->
            val range = resolveRange(filter)
            val label = buildRangeLabel(filter, range)
            getWasteReport(
                startMillis = range.first,
                endMillisExclusive = range.second
            )
                .map { report ->
                    ReportsUiState(
                        isLoading = false,
                        selectedPeriod = filter.period,
                        customStartMillis = filter.customStartMillis,
                        customEndMillis = filter.customEndMillis,
                        activeRangeLabel = label,
                        report = report,
                        errorMessage = null
                    )
                }
                .onStart {
                    emit(
                        ReportsUiState(
                            isLoading = true,
                            selectedPeriod = filter.period,
                            customStartMillis = filter.customStartMillis,
                            customEndMillis = filter.customEndMillis,
                            activeRangeLabel = label
                        )
                    )
                }
                .catch { throwable ->
                    emit(
                        ReportsUiState(
                            isLoading = false,
                            selectedPeriod = filter.period,
                            customStartMillis = filter.customStartMillis,
                            customEndMillis = filter.customEndMillis,
                            activeRangeLabel = label,
                            errorMessage = throwable.message ?: "Unable to load reports."
                        )
                    )
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = ReportsUiState()
        )

    fun onPeriodSelected(period: ReportPeriod) {
        filterState.update { current ->
            if (period == ReportPeriod.CUSTOM) {
                val today = todayProvider()
                val defaultStart = current.customStartMillis
                    ?: DateUtils.startOfDayMillis(today.minusDays(6), zoneId)
                val defaultEnd = current.customEndMillis
                    ?: DateUtils.startOfDayMillis(today, zoneId)
                current.copy(
                    period = period,
                    customStartMillis = defaultStart,
                    customEndMillis = defaultEnd
                )
            } else {
                current.copy(
                    period = period,
                    customStartMillis = null,
                    customEndMillis = null
                )
            }
        }
    }

    fun onCustomStartDateSelected(localStartOfDayMillis: Long) {
        filterState.update { current ->
            val adjustedEnd = current.customEndMillis?.let { end ->
                if (end < localStartOfDayMillis) localStartOfDayMillis else end
            } ?: localStartOfDayMillis
            current.copy(
                period = ReportPeriod.CUSTOM,
                customStartMillis = localStartOfDayMillis,
                customEndMillis = adjustedEnd
            )
        }
    }

    fun onCustomEndDateSelected(localStartOfDayMillis: Long) {
        filterState.update { current ->
            val adjustedStart = current.customStartMillis?.let { start ->
                if (start > localStartOfDayMillis) localStartOfDayMillis else start
            } ?: localStartOfDayMillis
            current.copy(
                period = ReportPeriod.CUSTOM,
                customStartMillis = adjustedStart,
                customEndMillis = localStartOfDayMillis
            )
        }
    }

    fun resetToOverall() {
        filterState.update {
            ReportFilterState(period = ReportPeriod.OVERALL, retryNonce = it.retryNonce)
        }
    }

    fun retry() {
        filterState.update { it.copy(retryNonce = it.retryNonce + 1) }
    }

    private fun resolveRange(filter: ReportFilterState): Pair<Long?, Long?> {
        val today = todayProvider()
        return when (filter.period) {
            ReportPeriod.OVERALL -> null to null
            ReportPeriod.DAILY -> {
                DateUtils.startOfDayMillis(today, zoneId) to
                    DateUtils.startOfDayMillis(today.plusDays(1), zoneId)
            }
            ReportPeriod.WEEKLY -> {
                val weekStart = today.with(WeekFields.ISO.dayOfWeek(), 1L)
                val nextWeekStart = weekStart.plusDays(7)
                DateUtils.startOfDayMillis(weekStart, zoneId) to
                    DateUtils.startOfDayMillis(nextWeekStart, zoneId)
            }
            ReportPeriod.MONTHLY -> {
                val month = YearMonth.from(today)
                DateUtils.startOfDayMillis(month.atDay(1), zoneId) to
                    DateUtils.startOfDayMillis(month.plusMonths(1).atDay(1), zoneId)
            }
            ReportPeriod.CUSTOM -> {
                val startMillis = filter.customStartMillis
                    ?: DateUtils.startOfDayMillis(today.minusDays(6), zoneId)
                val endInclusiveDate = (filter.customEndMillis?.let {
                    Instant.ofEpochMilli(it).atZone(zoneId).toLocalDate()
                } ?: today)
                val startDate = Instant.ofEpochMilli(startMillis).atZone(zoneId).toLocalDate()
                val safeEndInclusive = if (endInclusiveDate.isBefore(startDate)) startDate else endInclusiveDate
                DateUtils.startOfDayMillis(startDate, zoneId) to
                    DateUtils.startOfDayMillis(safeEndInclusive.plusDays(1), zoneId)
            }
        }
    }

    private fun buildRangeLabel(filter: ReportFilterState, range: Pair<Long?, Long?>): String {
        val start = range.first
        val endExclusive = range.second
        if (filter.period == ReportPeriod.OVERALL || start == null || endExclusive == null) {
            return "All recorded entries"
        }
        val startDate = Instant.ofEpochMilli(start).atZone(zoneId).toLocalDate()
        val endInclusive = Instant.ofEpochMilli(endExclusive).atZone(zoneId).toLocalDate().minusDays(1)
        return if (startDate == endInclusive) {
            DateUtils.formatDate(start, zoneId)
        } else {
            "${DateUtils.formatDate(start, zoneId)} – ${DateUtils.formatDate(DateUtils.startOfDayMillis(endInclusive, zoneId), zoneId)}"
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                ReportsViewModel(getWasteReport = container.getWasteReportUseCase)
            }
        }
    }
}
