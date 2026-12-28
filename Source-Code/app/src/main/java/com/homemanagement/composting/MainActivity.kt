package com.homemanagement.composting

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.homemanagement.composting.model.ThemeMode
import com.homemanagement.composting.ui.HomeManagementApp
import com.homemanagement.composting.ui.theme.HomeManagementTheme
import com.homemanagement.composting.viewmodel.SettingsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as HomeManagementApplication).appContainer

        setContent {
            val settingsViewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModel.factory(appContainer)
            )
            val settingsUiState by settingsViewModel.uiState.collectAsStateWithLifecycle()
            val systemDarkTheme = isSystemInDarkTheme()
            val darkTheme = when (settingsUiState.settings.themeMode) {
                ThemeMode.SYSTEM -> systemDarkTheme
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            HomeManagementTheme(darkTheme = darkTheme) {
                HomeManagementApp(
                    container = appContainer,
                    settingsViewModel = settingsViewModel
                )
            }
        }
    }
}
