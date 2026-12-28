package com.homemanagement.composting.usecase

import com.homemanagement.composting.model.WasteReport
import com.homemanagement.composting.model.WasteTypeBreakdown
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetWasteReportUseCase(
    private val getWasteEntries: GetWasteEntriesUseCase
) {
    operator fun invoke(): Flow<WasteReport> =
        getWasteEntries().map { entries ->
            val totalWeight = entries.sumOf { it.weightKg }
            val breakdown = entries
                .groupBy { it.wasteType }
                .map { (wasteType, typeEntries) ->
                    val typeWeight = typeEntries.sumOf { it.weightKg }
                    WasteTypeBreakdown(
                        wasteType = wasteType,
                        totalWeightKg = typeWeight,
                        entryCount = typeEntries.size,
                        shareOfTotal = if (totalWeight > 0.0) {
                            (typeWeight / totalWeight).toFloat()
                        } else {
                            0f
                        }
                    )
                }
                .sortedByDescending { it.totalWeightKg }

            WasteReport(
                totalWeightKg = totalWeight,
                entryCount = entries.size,
                averageWeightKg = if (entries.isEmpty()) 0.0 else totalWeight / entries.size,
                breakdown = breakdown
            )
        }
}
