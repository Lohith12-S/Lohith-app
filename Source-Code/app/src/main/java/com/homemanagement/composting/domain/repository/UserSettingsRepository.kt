package com.homemanagement.composting.domain.repository

import com.homemanagement.composting.model.CompostingMethod
import com.homemanagement.composting.model.MeasurementUnit
import com.homemanagement.composting.model.ThemeMode
import com.homemanagement.composting.model.UserSettings
import kotlinx.coroutines.flow.Flow

/**
 * Domain contract for persisted user preferences, reminder defaults and app defaults.
 */
interface UserSettingsRepository {

    val userSettings: Flow<UserSettings>

    suspend fun getSettings(): UserSettings

    suspend fun updateThemeMode(themeMode: ThemeMode)

    suspend fun updateNotificationsEnabled(enabled: Boolean)

    suspend fun updateReminderSettings(
        enabled: Boolean,
        frequencyDays: Int,
        hourOfDay: Int,
        minuteOfHour: Int
    )

    suspend fun updateDefaultCompostingMethod(method: CompostingMethod)

    suspend fun updateMeasurementUnit(unit: MeasurementUnit)

    suspend fun resetToDefaults()
}
