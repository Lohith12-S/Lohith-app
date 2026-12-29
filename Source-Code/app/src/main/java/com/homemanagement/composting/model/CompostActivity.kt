package com.homemanagement.composting.model

/**
 * Category of a logged composting activity.
 */
enum class CompostActivityCategory(val displayName: String) {
    STARTED_BATCH("Started batch"),
    ADDED_WASTE("Added waste"),
    TURNED_PILE("Turned pile"),
    MOISTURIZED("Added moisture"),
    UPDATED_STAGE("Updated stage"),
    MAINTENANCE_MOISTURE("Moisture check"),
    MAINTENANCE_AIRFLOW("Airflow check"),
    MAINTENANCE_ADD_BROWNS("Added browns"),
    MAINTENANCE_ODOURS("Odour check"),
    MAINTENANCE_PESTS("Pest check"),
    MAINTENANCE_DECOMPOSITION("Decomposition check"),
    MAINTENANCE_MATURITY("Maturity check"),
    CHECKED_TEMPERATURE("Checked temperature"),
    HARVESTED("Harvested compost"),
    COMPLETED_BATCH("Completed batch"),
    REMINDER_COMPLETED("Completed reminder"),
    OTHER("Other");

    companion object {
        fun fromStoredValue(value: String?): CompostActivityCategory =
            entries.firstOrNull { it.name == value } ?: OTHER
    }
}

/**
 * Processing status of a composting activity.
 */
enum class CompostActivityStatus(val displayName: String) {
    PLANNED("Planned"),
    COMPLETED("Completed"),
    SKIPPED("Skipped"),
    CANCELLED("Cancelled");

    companion object {
        fun fromStoredValue(value: String?): CompostActivityStatus =
            entries.firstOrNull { it.name == value } ?: PLANNED
    }
}

/**
 * Method or tool used while performing a composting activity.
 */
enum class CompostActivityMethod(val displayName: String) {
    MANUAL("Manual"),
    TOOL_ASSISTED("Tool assisted"),
    AERATION("Aeration"),
    BOKASHI("Bokashi"),
    OTHER("Other");

    companion object {
        fun fromStoredValue(value: String?): CompostActivityMethod =
            entries.firstOrNull { it.name == value } ?: MANUAL
    }
}

/**
 * Domain model for a single composting activity log entry.
 */
data class CompostActivity(
    val id: Long = 0L,
    val batchId: Long? = null,
    val category: CompostActivityCategory = CompostActivityCategory.OTHER,
    val quantityKg: Double? = null,
    val dateMillis: Long = System.currentTimeMillis(),
    val method: CompostActivityMethod = CompostActivityMethod.MANUAL,
    val notes: String = "",
    val status: CompostActivityStatus = CompostActivityStatus.COMPLETED,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = createdAtMillis
)
