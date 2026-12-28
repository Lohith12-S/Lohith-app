package com.homemanagement.composting.usecase

import com.homemanagement.composting.domain.repository.WasteRepository
import com.homemanagement.composting.model.WasteSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * Combines Room SQL aggregate totals with the latest stored waste entry.
 */
class GetWasteSummaryUseCase(
    private val wasteRepository: WasteRepository
) {
    operator fun invoke(): Flow<WasteSummary> = combine(
        wasteRepository.observeAggregate(),
        wasteRepository.observeLatestEntry()
    ) { aggregate, latestEntry ->
        WasteSummary(
            entryCount = aggregate.entryCount,
            totalWeightKg = aggregate.totalWeightKg,
            latestEntry = latestEntry
        )
    }
}
