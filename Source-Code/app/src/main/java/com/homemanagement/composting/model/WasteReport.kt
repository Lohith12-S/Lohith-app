package com.homemanagement.composting.model

/**
 * Aggregated weight and count for a single waste type.
 */
data class WasteTypeBreakdown(
    val wasteType: WasteType,
    val totalWeightKg: Double,
    val entryCount: Int,
    val shareOfTotal: Float
)

/**
 * Report data derived from all logged waste entries.
 */
data class WasteReport(
    val totalWeightKg: Double = 0.0,
    val entryCount: Int = 0,
    val averageWeightKg: Double = 0.0,
    val breakdown: List<WasteTypeBreakdown> = emptyList()
)
