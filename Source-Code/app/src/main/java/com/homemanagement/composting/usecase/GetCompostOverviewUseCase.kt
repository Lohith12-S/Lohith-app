package com.homemanagement.composting.usecase

import com.homemanagement.composting.domain.CompostProgressCalculator
import com.homemanagement.composting.domain.repository.CompostRepository
import com.homemanagement.composting.model.CompostOverview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate
import java.time.ZoneId

class GetCompostOverviewUseCase(
    private val compostRepository: CompostRepository
) {
    operator fun invoke(
        today: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Flow<CompostOverview> = combine(
        compostRepository.observeActiveBatch(),
        compostRepository.observeCompletedBatches()
    ) { activeBatch, completedBatches ->
        val progress = CompostProgressCalculator.calculate(
            activeBatch = activeBatch,
            today = today,
            zoneId = zoneId
        )
        CompostOverview(
            activeBatch = activeBatch,
            completedBatches = completedBatches,
            elapsedDays = progress.elapsedDays,
            stage = progress.stage,
            progress = progress.progress,
            totalCompostedWeightKg = completedBatches.sumOf { it.completedWeightKg ?: 0.0 }
        )
    }
}
