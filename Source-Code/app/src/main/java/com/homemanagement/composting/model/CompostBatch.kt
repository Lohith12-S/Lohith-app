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
 * A composting setup/batch tracked by the user.
 */
data class CompostBatch(
    val id: Long = 0L,
    val binName: String = "",
    val binType: CompostBinType = CompostBinType.OUTDOOR_BIN,
    val startDateMillis: Long = System.currentTimeMillis(),
    val capacityKg: Double = 30.0,
    val status: CompostBatchStatus = CompostBatchStatus.ACTIVE,
    val completedDateMillis: Long? = null,
    val completedWeightKg: Double? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
)
