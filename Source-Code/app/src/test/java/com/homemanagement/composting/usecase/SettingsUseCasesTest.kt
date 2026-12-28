package com.homemanagement.composting.usecase

import com.homemanagement.composting.domain.repository.SettingsRepository
import com.homemanagement.composting.model.AppSettings
import com.homemanagement.composting.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsUseCasesTest {

    @Test
    fun `theme mode update is persisted through repository`() = runTest {
        val repository = FakeSettingsRepository()
        val getSettings = GetAppSettingsUseCase(repository)
        val setThemeMode = SetThemeModeUseCase(repository)

        setThemeMode(ThemeMode.DARK)

        assertEquals(ThemeMode.DARK, getSettings().first().themeMode)
    }

    @Test
    fun `notification preference update is persisted through repository`() = runTest {
        val repository = FakeSettingsRepository()
        val getSettings = GetAppSettingsUseCase(repository)
        val setNotificationsEnabled = SetNotificationsEnabledUseCase(repository)

        setNotificationsEnabled(false)

        assertEquals(false, getSettings().first().notificationsEnabled)
    }
}

private class FakeSettingsRepository : SettingsRepository {
    private val state = MutableStateFlow(AppSettings())

    override val settings: Flow<AppSettings> = state

    override suspend fun setThemeMode(themeMode: ThemeMode) {
        state.value = state.value.copy(themeMode = themeMode)
    }

    override suspend fun setNotificationsEnabled(enabled: Boolean) {
        state.value = state.value.copy(notificationsEnabled = enabled)
    }
}
