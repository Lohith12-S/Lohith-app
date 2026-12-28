package com.homemanagement.composting.usecase

import com.homemanagement.composting.domain.repository.WasteRepository
import com.homemanagement.composting.model.WasteSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * Combines Room SQL aggregate totals with the latest stored waste entry and the
 * weight of entries marked as successfully composted.
 */
class GetWasteSummaryUseCase(
    private val wasteRepository: WasteRepository
) {
    operator fun invoke(): Flow<WasteSummary> = combine(
        wasteRepository.observeAggregate(),
        wasteRepository.observeLatestEntry(),
        wasteRepository.observeCompostedWeight()
    ) { aggregate, latestEntry, compostedWeight ->
        WasteSummary(
            entryCount = aggregate.entryCount,
            totalWeightKg = aggregate.totalWeightKg,
            latestEntry = latestEntry,
            compostedWeightKg = compostedWeight
        )
    }
}
