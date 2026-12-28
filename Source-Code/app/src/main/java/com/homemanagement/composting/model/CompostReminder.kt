package com.homemanagement.composting.model

/**
 * Lifecycle status of a compost reminder.
 */
enum class CompostReminderStatus(val displayName: String) {
    ACTIVE("Active"),
    PAUSED("Paused"),
    COMPLETED("Completed"),
    DISMISSED("Dismissed");

    companion object {
        fun fromStoredValue(value: String?): CompostReminderStatus =
            entries.firstOrNull { it.name == value } ?: ACTIVE
    }
}

/**
 * Domain model for a recurring compost activity reminder.
 */
data class CompostReminder(
    val id: Long = 0L,
    val batchId: Long? = null,
    val title: String = "",
    val activityType: CompostActivityCategory = CompostActivityCategory.TURNED_PILE,
    val frequencyDays: Int = UserSettings.DEFAULT_REMINDER_FREQUENCY_DAYS,
    val reminderHour: Int = UserSettings.DEFAULT_REMINDER_HOUR,
    val reminderMinute: Int = UserSettings.DEFAULT_REMINDER_MINUTE,
    val startDateMillis: Long = System.currentTimeMillis(),
    val nextTriggerMillis: Long? = null,
    val lastTriggeredMillis: Long? = null,
    val enabled: Boolean = true,
    val notes: String = "",
    val status: CompostReminderStatus = CompostReminderStatus.ACTIVE,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = createdAtMillis
)
