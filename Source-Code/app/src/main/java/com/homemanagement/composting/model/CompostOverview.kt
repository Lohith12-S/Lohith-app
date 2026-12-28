package com.homemanagement.composting.model

/**
 * Combined compost state used by the Progress screen and dashboard.
 */
data class CompostOverview(
    val activeBatch: CompostBatch? = null,
    val completedBatches: List<CompostBatch> = emptyList(),
    val elapsedDays: Int = 0,
    val stage: CompostStage = CompostStage.NOT_STARTED,
    val progress: Float = 0f,
    val totalCompostedWeightKg: Double = 0.0
)
