package com.homemanagement.composting.model

/**
 * Aggregate totals across all waste entries, computed by SQL aggregate queries.
 */
data class WasteAggregate(
    val entryCount: Int = 0,
    val totalWeightKg: Double = 0.0,
    val averageWeightKg: Double = 0.0,
    val minWeightKg: Double = 0.0,
    val maxWeightKg: Double = 0.0
)

/**
 * Raw grouped aggregate returned directly by Room DAO queries.
 * [category] holds the stored column value that was grouped on.
 */
data class WasteGroupAggregate(
    val category: String = "",
    val entryCount: Int = 0,
    val totalWeightKg: Double = 0.0,
    val averageWeightKg: Double = 0.0
)

/**
 * Grouped waste totals keyed by the domain [WasteType].
 */
data class WasteCategoryAggregate(
    val wasteType: WasteType,
    val entryCount: Int,
    val totalWeightKg: Double,
    val averageWeightKg: Double
)

/**
 * Grouped waste totals keyed by the domain [WasteEntryStatus].
 */
data class WasteStatusAggregate(
    val status: WasteEntryStatus,
    val entryCount: Int,
    val totalWeightKg: Double,
    val averageWeightKg: Double
)

/**
 * Grouped waste totals keyed by the domain [CompostingMethod].
 */
data class WasteMethodAggregate(
    val method: CompostingMethod,
    val entryCount: Int,
    val totalWeightKg: Double,
    val averageWeightKg: Double
)

/**
 * Aggregate totals across all composting activities.
 */
data class CompostActivityAggregate(
    val activityCount: Int = 0,
    val completedCount: Int = 0,
    val totalQuantityKg: Double = 0.0
)

/**
 * Raw grouped activity aggregate returned by Room DAO queries.
 */
data class CompostActivityGroupAggregate(
    val category: String = "",
    val activityCount: Int = 0,
    val totalQuantityKg: Double = 0.0
)

/**
 * Grouped activity totals keyed by the domain [CompostActivityCategory].
 */
data class CompostActivityCategoryAggregate(
    val category: CompostActivityCategory,
    val activityCount: Int,
    val totalQuantityKg: Double
)

/**
 * Aggregate reminder counts by enabled state and lifecycle status.
 */
data class CompostReminderAggregate(
    val totalCount: Int = 0,
    val enabledCount: Int = 0,
    val activeCount: Int = 0,
    val pausedCount: Int = 0
)
