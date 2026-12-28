package com.homemanagement.composting.usecase

import com.homemanagement.composting.domain.repository.WasteRepository
import com.homemanagement.composting.model.WasteReport
import com.homemanagement.composting.model.WasteTypeBreakdown
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * Builds the waste report from Room SQL aggregate queries grouped by waste category.
 */
class GetWasteReportUseCase(
    private val wasteRepository: WasteRepository
) {
    operator fun invoke(): Flow<WasteReport> = combine(
        wasteRepository.observeAggregate(),
        wasteRepository.observeAggregateByCategory()
    ) { aggregate, categoryAggregates ->
        val totalWeight = aggregate.totalWeightKg
        val breakdown = categoryAggregates
            .map { category ->
                WasteTypeBreakdown(
                    wasteType = category.wasteType,
                    totalWeightKg = category.totalWeightKg,
                    entryCount = category.entryCount,
                    shareOfTotal = if (totalWeight > 0.0) {
                        (category.totalWeightKg / totalWeight).toFloat()
                    } else {
                        0f
                    }
                )
            }
            .sortedByDescending { it.totalWeightKg }

        WasteReport(
            totalWeightKg = totalWeight,
            entryCount = aggregate.entryCount,
            averageWeightKg = aggregate.averageWeightKg,
            breakdown = breakdown
        )
    }
}
