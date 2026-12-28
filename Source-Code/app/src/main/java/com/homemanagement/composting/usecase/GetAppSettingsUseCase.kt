package com.homemanagement.composting.usecase

import com.homemanagement.composting.domain.repository.SettingsRepository
import com.homemanagement.composting.model.AppSettings
import kotlinx.coroutines.flow.Flow

class GetAppSettingsUseCase(
    private val settingsRepository: SettingsRepository
) {
    operator fun invoke(): Flow<AppSettings> = settingsRepository.settings
}
