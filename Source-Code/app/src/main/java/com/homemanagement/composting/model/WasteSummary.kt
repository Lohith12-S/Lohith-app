package com.homemanagement.composting.model

/**
 * Aggregated values derived from the user's logged waste entries.
 */
data class WasteSummary(
    val entryCount: Int = 0,
    val totalWeightKg: Double = 0.0,
    val latestEntry: WasteEntry? = null,
    val compostedWeightKg: Double = 0.0
)
