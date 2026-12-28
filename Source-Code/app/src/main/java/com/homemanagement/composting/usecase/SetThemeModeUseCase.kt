package com.homemanagement.composting.usecase

import com.homemanagement.composting.domain.repository.SettingsRepository
import com.homemanagement.composting.model.ThemeMode

class SetThemeModeUseCase(
    private val settingsRepository: SettingsRepository
) {
    suspend operator fun invoke(themeMode: ThemeMode) {
        settingsRepository.setThemeMode(themeMode)
    }
}
