package com.homemanagement.composting.model

enum class CompostStage {
    NOT_STARTED,
    STARTING,
    HEATING_UP,
    DECOMPOSING,
    MATURING,
    READY_TO_HARVEST
}

/**
 * Progress derived from the active compost batch start date.
 */
data class CompostProgress(
    val elapsedDays: Int = 0,
    val stage: CompostStage = CompostStage.NOT_STARTED,
    val progress: Float = 0f
)
