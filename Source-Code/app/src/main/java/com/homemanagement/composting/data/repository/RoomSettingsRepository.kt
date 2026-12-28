package com.homemanagement.composting.data.repository

import com.homemanagement.composting.domain.repository.SettingsRepository
import com.homemanagement.composting.domain.repository.UserSettingsRepository
import com.homemanagement.composting.model.AppSettings
import com.homemanagement.composting.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Adapts the Room-backed [UserSettingsRepository] to the app's existing
 * [SettingsRepository] contract so Theme and notification preferences are
 * stored in the user_settings table without changing any screens.
 */
class RoomSettingsRepository(
    private val userSettingsRepository: UserSettingsRepository
) : SettingsRepository {

    override val settings: Flow<AppSettings> = userSettingsRepository.userSettings
        .map { it.toAppSettings() }

    override suspend fun setThemeMode(themeMode: ThemeMode) {
        userSettingsRepository.updateThemeMode(themeMode)
    }

    override suspend fun setNotificationsEnabled(enabled: Boolean) {
        userSettingsRepository.updateNotificationsEnabled(enabled)
    }
}
