package com.homemanagement.composting.usecase

import com.homemanagement.composting.domain.repository.SettingsRepository

class SetNotificationsEnabledUseCase(
    private val settingsRepository: SettingsRepository
) {
    suspend operator fun invoke(enabled: Boolean) {
        settingsRepository.setNotificationsEnabled(enabled)
    }
}
