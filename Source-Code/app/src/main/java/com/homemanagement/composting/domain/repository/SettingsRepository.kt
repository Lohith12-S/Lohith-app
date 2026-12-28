package com.homemanagement.composting.domain.repository

import com.homemanagement.composting.model.AppSettings
import com.homemanagement.composting.model.ThemeMode
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<AppSettings>

    suspend fun setThemeMode(themeMode: ThemeMode)

    suspend fun setNotificationsEnabled(enabled: Boolean)
}
