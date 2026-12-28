package com.homemanagement.composting.data.repository

import com.homemanagement.composting.dao.UserSettingsDao
import com.homemanagement.composting.domain.repository.UserSettingsRepository
import com.homemanagement.composting.entity.UserSettingsEntity
import com.homemanagement.composting.model.CompostingMethod
import com.homemanagement.composting.model.MeasurementUnit
import com.homemanagement.composting.model.ThemeMode
import com.homemanagement.composting.model.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Room-backed settings repository. All preferences live in the singleton
 * user_settings row so they are persisted offline with the rest of the app data.
 */
class UserSettingsRepositoryImpl(
    private val userSettingsDao: UserSettingsDao
) : UserSettingsRepository {

    private val writeMutex = Mutex()

    override val userSettings: Flow<UserSettings> = userSettingsDao.observeSettings()
        .map { entity -> entity?.toDomain() ?: UserSettings() }

    override suspend fun getSettings(): UserSettings =
        userSettingsDao.getSettings()?.toDomain() ?: UserSettings()

    override suspend fun updateThemeMode(themeMode: ThemeMode) {
        mutate { current -> current.copy(themeMode = themeMode.name) }
    }

    override suspend fun updateNotificationsEnabled(enabled: Boolean) {
        mutate { current -> current.copy(notificationsEnabled = enabled) }
    }

    override suspend fun updateReminderSettings(
        enabled: Boolean,
        frequencyDays: Int,
        hourOfDay: Int,
        minuteOfHour: Int
    ) {
        require(
            frequencyDays in UserSettings.MIN_REMINDER_FREQUENCY_DAYS..
                UserSettings.MAX_REMINDER_FREQUENCY_DAYS
        ) {
            "Reminder frequency must be between " +
                "${UserSettings.MIN_REMINDER_FREQUENCY_DAYS} and " +
                "${UserSettings.MAX_REMINDER_FREQUENCY_DAYS} days."
        }
        require(hourOfDay in 0..23) { "Reminder hour must be between 0 and 23." }
        require(minuteOfHour in 0..59) { "Reminder minute must be between 0 and 59." }
        mutate { current ->
            current.copy(
                reminderEnabled = enabled,
                reminderFrequencyDays = frequencyDays,
                reminderHour = hourOfDay,
                reminderMinute = minuteOfHour
            )
        }
    }

    override suspend fun updateDefaultCompostingMethod(method: CompostingMethod) {
        mutate { current -> current.copy(defaultCompostingMethod = method.name) }
    }

    override suspend fun updateMeasurementUnit(unit: MeasurementUnit) {
        mutate { current -> current.copy(measurementUnit = unit.name) }
    }

    override suspend fun resetToDefaults() {
        writeMutex.withLock {
            userSettingsDao.upsert(
                UserSettingsEntity(updatedAtMillis = System.currentTimeMillis())
            )
        }
    }

    private suspend fun mutate(
        transform: (UserSettingsEntity) -> UserSettingsEntity
    ) {
        writeMutex.withLock {
            val current = userSettingsDao.getSettings() ?: UserSettingsEntity()
            userSettingsDao.upsert(
                transform(current).copy(
                    id = UserSettingsEntity.SINGLETON_ID,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        }
    }
}

private fun UserSettingsEntity.toDomain(): UserSettings = UserSettings(
    themeMode = ThemeMode.fromStoredValue(themeMode),
    notificationsEnabled = notificationsEnabled,
    reminderEnabled = reminderEnabled,
    reminderFrequencyDays = reminderFrequencyDays.coerceIn(
        UserSettings.MIN_REMINDER_FREQUENCY_DAYS,
        UserSettings.MAX_REMINDER_FREQUENCY_DAYS
    ),
    reminderHour = reminderHour.coerceIn(0, 23),
    reminderMinute = reminderMinute.coerceIn(0, 59),
    defaultCompostingMethod = CompostingMethod.fromStoredValue(defaultCompostingMethod),
    measurementUnit = MeasurementUnit.fromStoredValue(measurementUnit),
    updatedAtMillis = updatedAtMillis
)
