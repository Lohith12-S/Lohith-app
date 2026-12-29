package com.homemanagement.composting.viewmodel

import com.homemanagement.composting.model.CompostActivityCategory
import com.homemanagement.composting.model.CompostReminder
import com.homemanagement.composting.model.UserSettings

/**
 * The four core reminder types surfaced in the Reminders screen and presets.
 */
enum class ReminderPresetType(
    val displayName: String,
    val activityCategory: CompostActivityCategory,
    val defaultTitle: String,
    val defaultFrequencyDays: Int,
    val defaultNotes: String
) {
    TURNING(
        displayName = "Compost turning",
        activityCategory = CompostActivityCategory.TURNED_PILE,
        defaultTitle = "Turn your compost pile",
        defaultFrequencyDays = 7,
        defaultNotes = "Mix outer layers into the center to refresh oxygen."
    ),
    MOISTURE(
        displayName = "Moisture check",
        activityCategory = CompostActivityCategory.MAINTENANCE_MOISTURE,
        defaultTitle = "Check compost moisture",
        defaultFrequencyDays = 3,
        defaultNotes = "Run the wrung-out-sponge squeeze test."
    ),
    ADD_BROWNS(
        displayName = "Add dry materials",
        activityCategory = CompostActivityCategory.MAINTENANCE_ADD_BROWNS,
        defaultTitle = "Top up dry brown materials",
        defaultFrequencyDays = 2,
        defaultNotes = "Cover fresh greens with dry leaves, shredded cardboard or straw."
    ),
    MAINTENANCE(
        displayName = "Regular maintenance",
        activityCategory = CompostActivityCategory.MAINTENANCE_AIRFLOW,
        defaultTitle = "Regular compost maintenance",
        defaultFrequencyDays = 5,
        defaultNotes = "Check vents, odours, pests and overall pile health."
    );

    companion object {
        fun fromCategory(category: CompostActivityCategory): ReminderPresetType =
            entries.firstOrNull { it.activityCategory == category } ?: MAINTENANCE
    }
}

/**
 * UI state for the WorkManager + Room Notifications & Reminders screen.
 */
data class RemindersUiState(
    val isLoading: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val reminders: List<CompostReminder> = emptyList(),
    val isSaving: Boolean = false,
    val message: String? = null,
    // Create / edit dialog state
    val showEditorDialog: Boolean = false,
    val editingReminderId: Long? = null,
    val titleInput: String = "",
    val selectedType: ReminderPresetType = ReminderPresetType.TURNING,
    val frequencyDaysInput: String = "7",
    val selectedHour: Int = UserSettings.DEFAULT_REMINDER_HOUR,
    val selectedMinute: Int = UserSettings.DEFAULT_REMINDER_MINUTE,
    val notesInput: String = "",
    val titleError: String? = null,
    val frequencyError: String? = null,
    // Delete confirmation
    val pendingDeleteReminder: CompostReminder? = null
) {
    val activeCount: Int
        get() = reminders.count { it.enabled }
}
