package com.homemanagement.composting.usecase

import com.homemanagement.composting.domain.repository.WasteRepository
import com.homemanagement.composting.model.CompostingMethodBreakdown
import com.homemanagement.composting.model.WasteEntryStatus
import com.homemanagement.composting.model.WasteReport
import com.homemanagement.composting.model.WasteTypeBreakdown
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * Builds the waste analytics report from Room SQL aggregate queries grouped by
 * waste category, composting method, and status for either overall or a selected date range.
 */
class GetWasteReportUseCase(
    private val wasteRepository: WasteRepository
) {
    operator fun invoke(): Flow<WasteReport> = invoke(startMillis = null, endMillisExclusive = null)

    operator fun invoke(
        startMillis: Long?,
        endMillisExclusive: Long?
    ): Flow<WasteReport> {
        val hasRange = startMillis != null && endMillisExclusive != null
        val aggregateFlow = if (hasRange) {
            wasteRepository.observeAggregateInRange(startMillis!!, endMillisExclusive!!)
        } else {
            wasteRepository.observeAggregate()
        }
        val categoryFlow = if (hasRange) {
            wasteRepository.observeAggregateByCategoryInRange(startMillis!!, endMillisExclusive!!)
        } else {
            wasteRepository.observeAggregateByCategory()
        }
        val methodFlow = if (hasRange) {
            wasteRepository.observeAggregateByMethodInRange(startMillis!!, endMillisExclusive!!)
        } else {
            wasteRepository.observeAggregateByMethod()
        }
        val statusFlow = if (hasRange) {
            wasteRepository.observeAggregateByStatusInRange(startMillis!!, endMillisExclusive!!)
        } else {
            wasteRepository.observeAggregateByStatus()
        }

        return combine(
            aggregateFlow,
            categoryFlow,
            methodFlow,
            statusFlow
        ) { aggregate, categoryAggregates, methodAggregates, statusAggregates ->
            val totalWeight = aggregate.totalWeightKg
            val breakdown = categoryAggregates
                .map { category ->
                    WasteTypeBreakdown(
                        wasteType = category.wasteType,
                        totalWeightKg = category.totalWeightKg,
                        entryCount = category.entryCount,
                        shareOfTotal = if (totalWeight > 0.0) {
                            (category.totalWeightKg / totalWeight).toFloat().coerceIn(0f, 1f)
                        } else {
                            0f
                        }
                    )
                }
                .sortedByDescending { it.totalWeightKg }

            val methodTotal = methodAggregates.sumOf { it.totalWeightKg }
            val methodBreakdown = methodAggregates
                .map { method ->
                    CompostingMethodBreakdown(
                        method = method.method,
                        totalWeightKg = method.totalWeightKg,
                        entryCount = method.entryCount,
                        shareOfTotal = if (methodTotal > 0.0) {
                            (method.totalWeightKg / methodTotal).toFloat().coerceIn(0f, 1f)
                        } else {
                            0f
                        }
                    )
                }
                .sortedByDescending { it.totalWeightKg }

            val composted = statusAggregates
                .filter { it.status == WasteEntryStatus.COMPOSTED }
            val unconfirmed = statusAggregates
                .filter { it.status == WasteEntryStatus.LOGGED || it.status == WasteEntryStatus.COMPOSTING }
            val disposed = statusAggregates
                .filter { it.status == WasteEntryStatus.DISPOSED }

            WasteReport(
                totalWeightKg = totalWeight,
                compostedWeightKg = composted.sumOf { it.totalWeightKg },
                unconfirmedWeightKg = unconfirmed.sumOf { it.totalWeightKg },
                disposedWeightKg = disposed.sumOf { it.totalWeightKg },
                entryCount = aggregate.entryCount,
                compostedEntryCount = composted.sumOf { it.entryCount },
                unconfirmedEntryCount = unconfirmed.sumOf { it.entryCount },
                averageWeightKg = aggregate.averageWeightKg,
                breakdown = breakdown,
                methodBreakdown = methodBreakdown
            )
        }
    }
}
