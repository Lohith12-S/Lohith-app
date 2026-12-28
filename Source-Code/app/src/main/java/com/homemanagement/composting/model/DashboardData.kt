package com.homemanagement.composting.model

/**
 * Aggregated home dashboard data computed from Room-backed flows.
 */
data class DashboardData(
    val totalKitchenWasteKg: Double = 0.0,
    val compostedWasteKg: Double = 0.0,
    val landfillDivertedKg: Double = 0.0,
    val entryCount: Int = 0,
    val hasEntries: Boolean = false,
    val latestEntry: WasteEntry? = null,
    val activeBatch: CompostBatch? = null,
    val completedBatches: List<CompostBatch> = emptyList(),
    val elapsedDays: Int = 0,
    val stage: CompostStage = CompostStage.NOT_STARTED,
    val progress: Float = 0f,
    val dailyTip: DailyTip? = null
)
