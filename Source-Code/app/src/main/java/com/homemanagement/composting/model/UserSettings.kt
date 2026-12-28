package com.homemanagement.composting.model

/**
 * Display unit preference stored with the user's settings.
 */
enum class MeasurementUnit(val displayName: String) {
    KILOGRAMS("Kilograms"),
    POUNDS("Pounds");

    companion object {
        fun fromStoredValue(value: String?): MeasurementUnit =
            entries.firstOrNull { it.name == value } ?: KILOGRAMS
    }
}

/**
 * Full set of persisted user preferences and default reminder settings.
 */
data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val notificationsEnabled: Boolean = true,
    val reminderEnabled: Boolean = true,
    val reminderFrequencyDays: Int = DEFAULT_REMINDER_FREQUENCY_DAYS,
    val reminderHour: Int = DEFAULT_REMINDER_HOUR,
    val reminderMinute: Int = DEFAULT_REMINDER_MINUTE,
    val defaultCompostingMethod: CompostingMethod = CompostingMethod.COMPOST_BIN,
    val measurementUnit: MeasurementUnit = MeasurementUnit.KILOGRAMS,
    val updatedAtMillis: Long = 0L
) {
    fun toAppSettings(): AppSettings = AppSettings(
        themeMode = themeMode,
        notificationsEnabled = notificationsEnabled
    )

    companion object {
        const val DEFAULT_REMINDER_FREQUENCY_DAYS = 3
        const val DEFAULT_REMINDER_HOUR = 9
        const val DEFAULT_REMINDER_MINUTE = 0
        const val MIN_REMINDER_FREQUENCY_DAYS = 1
        const val MAX_REMINDER_FREQUENCY_DAYS = 90
    }
}
