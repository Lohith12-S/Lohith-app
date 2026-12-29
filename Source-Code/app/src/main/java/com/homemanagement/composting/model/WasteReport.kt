package com.homemanagement.composting.model

/**
 * Period options supported by the Reports and Analytics screen.
 */
enum class ReportPeriod(val label: String) {
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly"),
    OVERALL("Overall"),
    CUSTOM("Custom")
}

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
 * Aggregated weight and count for a single composting method.
 */
data class CompostingMethodBreakdown(
    val method: CompostingMethod,
    val totalWeightKg: Double,
    val entryCount: Int,
    val shareOfTotal: Float
)

/**
 * Analytics report derived from Room SQL aggregate queries for a selected period or range.
 */
data class WasteReport(
    val totalWeightKg: Double = 0.0,
    val compostedWeightKg: Double = 0.0,
    val unconfirmedWeightKg: Double = 0.0,
    val disposedWeightKg: Double = 0.0,
    val entryCount: Int = 0,
    val compostedEntryCount: Int = 0,
    val unconfirmedEntryCount: Int = 0,
    val averageWeightKg: Double = 0.0,
    val breakdown: List<WasteTypeBreakdown> = emptyList(),
    val methodBreakdown: List<CompostingMethodBreakdown> = emptyList()
)
