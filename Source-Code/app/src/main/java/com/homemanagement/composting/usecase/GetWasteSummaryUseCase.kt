package com.homemanagement.composting.usecase

import com.homemanagement.composting.model.WasteSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetWasteSummaryUseCase(
    private val getWasteEntries: GetWasteEntriesUseCase
) {
    operator fun invoke(): Flow<WasteSummary> =
        getWasteEntries().map { entries ->
            WasteSummary(
                entryCount = entries.size,
                totalWeightKg = entries.sumOf { it.weightKg },
                latestEntry = entries.maxByOrNull { it.dateMillis }
            )
        }
}
