package com.homemanagement.composting.model

enum class CompostBinType(val displayName: String) {
    OUTDOOR_BIN("Outdoor bin"),
    INDOOR_BIN("Indoor bin"),
    BOKASHI_BIN("Bokashi bin"),
    COMPOST_PIT("Compost pit");

    companion object {
        fun fromStoredValue(value: String): CompostBinType =
            entries.firstOrNull { it.name == value } ?: OUTDOOR_BIN
    }
}

enum class CompostBatchStatus {
    ACTIVE,
    COMPLETED;

    companion object {
        fun fromStoredValue(value: String): CompostBatchStatus =
            entries.firstOrNull { it.name == value } ?: ACTIVE
    }
}

/**
 * User-confirmed lifecycle stages for the Composting Progress Tracker.
 * A cycle must never advance to READY_FOR_USE based solely on elapsed days.
 */
enum class CompostCycleStage(val displayName: String, val stepIndex: Int) {
    PREPARATION("Preparation", 0),
    ACTIVE_DECOMPOSITION("Active Decomposition", 1),
    COMPOST_MATURATION("Compost Maturation", 2),
    READY_FOR_USE("Ready for Use", 3);

    val progressFraction: Float
        get() = (stepIndex + 1) / entries.size.toFloat()

    companion object {
        fun fromStoredValue(value: String?): CompostCycleStage =
            entries.firstOrNull { it.name == value } ?: PREPARATION
    }
}

/**
 * A composting setup/batch tracked by the user.
 */
data class CompostBatch(
    val id: Long = 0L,
    val binName: String = "",
    val binType: CompostBinType = CompostBinType.OUTDOOR_BIN,
    val startDateMillis: Long = System.currentTimeMillis(),
    val capacityKg: Double = 30.0,
    val status: CompostBatchStatus = CompostBatchStatus.ACTIVE,
    val currentStage: CompostCycleStage = CompostCycleStage.PREPARATION,
    val lastTurnedDateMillis: Long? = null,
    val completedDateMillis: Long? = null,
    val completedWeightKg: Double? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
)
