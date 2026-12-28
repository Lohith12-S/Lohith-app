package com.homemanagement.composting.usecase

import com.homemanagement.composting.model.DashboardData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate

/**
 * Combines Room-backed waste and compost data into the Home dashboard model.
 * Every value is derived from stored data, so empty databases yield zero/empty states
 * and new waste entries, status changes or completed batches update the dashboard
 * automatically through Room invalidation.
 */
class GetDashboardDataUseCase(
    private val getWasteSummary: GetWasteSummaryUseCase,
    private val getCompostOverview: GetCompostOverviewUseCase,
    private val getDailyTip: GetDailyTipUseCase
) {
    operator fun invoke(today: LocalDate = LocalDate.now()): Flow<DashboardData> = combine(
        getWasteSummary(),
        getCompostOverview(today = today)
    ) { summary, overview ->
        DashboardData(
            totalKitchenWasteKg = summary.totalWeightKg,
            compostedWasteKg = overview.totalCompostedWeightKg + summary.compostedWeightKg,
            landfillDivertedKg = summary.totalWeightKg,
            entryCount = summary.entryCount,
            hasEntries = summary.entryCount > 0,
            latestEntry = summary.latestEntry,
            activeBatch = overview.activeBatch,
            completedBatches = overview.completedBatches,
            elapsedDays = overview.elapsedDays,
            stage = overview.stage,
            progress = overview.progress,
            dailyTip = getDailyTip(today)
        )
    }
}
