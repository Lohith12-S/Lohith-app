package com.homemanagement.composting.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import com.homemanagement.composting.R
import com.homemanagement.composting.model.AppSettings
import com.homemanagement.composting.model.CompostingMethod
import com.homemanagement.composting.model.CompostingMethodsGuideBundle
import com.homemanagement.composting.model.MeasurementUnit
import com.homemanagement.composting.model.ThemeMode
import com.homemanagement.composting.ui.components.buttons.AppTextButton
import com.homemanagement.composting.ui.components.buttons.OutlinedActionButton
import com.homemanagement.composting.ui.components.buttons.SecondaryButton
import com.homemanagement.composting.ui.components.cards.AppCard
import com.homemanagement.composting.ui.components.icons.AppIcons
import com.homemanagement.composting.ui.components.layout.ResponsiveContent
import com.homemanagement.composting.ui.components.progress.AppCircularProgressIndicator
import com.homemanagement.composting.ui.theme.HomeManagementTheme
import com.homemanagement.composting.ui.theme.Spacing
import com.homemanagement.composting.viewmodel.SettingsUiState

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onThemeModeSelected: (ThemeMode) -> Unit,
    onNotificationsEnabledChanged: (Boolean) -> Unit,
    onSendTestNotification: () -> Unit,
    onClearAllWasteEntries: () -> Unit,
    snackbarHostState: SnackbarHostState,
    onMessageShown: () -> Unit,
    modifier: Modifier = Modifier,
    activeRemindersCount: Int = 0,
    onOpenReminders: () -> Unit = {},
    onDefaultMethodSelected: (CompostingMethod) -> Unit = {},
    onMeasurementUnitSelected: (MeasurementUnit) -> Unit = {},
    onOpenMethodsGuide: () -> Unit = {},
    onOpenSegregationGuide: () -> Unit = {},
    onOpenSetupGuide: () -> Unit = {},
    onOpenTips: () -> Unit = {},
    onResetAllAppData: () -> Unit = {},
    onNotificationPermissionDenied: () -> Unit = {}
) {
    val context = LocalContext.current
    var showClearDialog by remember { mutableStateOf(false) }
    var showResetAllDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onNotificationsEnabledChanged(true)
        } else {
            onNotificationPermissionDenied()
        }
    }

    fun handleNotificationsToggle(enabled: Boolean) {
        val needsPermission = enabled &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED

        if (needsPermission) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            onNotificationsEnabledChanged(enabled)
        }
    }

    LaunchedEffect(uiState.message) {
        val message = uiState.message
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onMessageShown()
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text(text = stringResource(R.string.clear_data_dialog_title)) },
            text = { Text(text = stringResource(R.string.clear_data_dialog_message)) },
            confirmButton = {
                AppTextButton(
                    text = stringResource(R.string.clear),
                    onClick = {
                        showClearDialog = false
                        onClearAllWasteEntries()
                    }
                )
            },
            dismissButton = {
                AppTextButton(
                    text = stringResource(R.string.cancel),
                    onClick = { showClearDialog = false }
                )
            }
        )
    }

    if (showResetAllDialog) {
        AlertDialog(
            onDismissRequest = { showResetAllDialog = false },
            title = { Text(text = stringResource(R.string.settings_reset_dialog_title)) },
            text = {
                Text(
                    text = stringResource(R.string.settings_reset_dialog_message),
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                AppTextButton(
                    text = stringResource(R.string.settings_reset_confirm),
                    onClick = {
                        showResetAllDialog = false
                        onResetAllAppData()
                    }
                )
            },
            dismissButton = {
                AppTextButton(
                    text = stringResource(R.string.cancel),
                    onClick = { showResetAllDialog = false }
                )
            }
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text(text = stringResource(R.string.settings_help_dialog_title)) },
            text = {
                Text(
                    text = stringResource(R.string.settings_help_dialog_body),
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                AppTextButton(
                    text = stringResource(android.R.string.ok),
                    onClick = { showHelpDialog = false }
                )
            }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text(text = stringResource(R.string.settings_privacy_dialog_title)) },
            text = {
                Text(
                    text = stringResource(R.string.settings_privacy_dialog_body),
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                AppTextButton(
                    text = stringResource(android.R.string.ok),
                    onClick = { showPrivacyDialog = false }
                )
            }
        )
    }

    ResponsiveContent(
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(vertical = Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = stringResource(R.string.settings_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (uiState.isLoading) {
                AppCircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            } else {
                // Appearance & Preferences
                SettingsSectionCard(title = stringResource(R.string.settings_appearance_title)) {
                    Text(
                        text = stringResource(R.string.settings_theme_label),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    ThemeMode.entries.forEach { themeMode ->
                        val selected = uiState.settings.themeMode == themeMode
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .selectable(
                                    selected = selected,
                                    onClick = { onThemeModeSelected(themeMode) },
                                    role = Role.RadioButton
                                )
                                .padding(vertical = Spacing.xs),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = null,
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = MaterialTheme.colorScheme.primary,
                                    unselectedColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                            Text(
                                text = stringResource(themeMode.labelRes()),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Text(
                        text = stringResource(R.string.settings_unit_label),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        MeasurementUnit.entries.forEach { unit ->
                            FilterChip(
                                selected = uiState.measurementUnit == unit,
                                onClick = { onMeasurementUnitSelected(unit) },
                                label = { Text(text = unit.displayName) }
                            )
                        }
                    }
                }

                // Selected composting method
                SettingsSectionCard(title = stringResource(R.string.settings_method_title)) {
                    Text(
                        text = stringResource(R.string.settings_method_description),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                    ) {
                        CompostingMethodsGuideBundle.GUIDED_METHODS.forEach { method ->
                            FilterChip(
                                selected = uiState.selectedMethod == method,
                                onClick = { onDefaultMethodSelected(method) },
                                label = { Text(text = method.displayName) }
                            )
                        }
                    }
                    SecondaryButton(
                        text = stringResource(R.string.settings_open_methods_guide),
                        onClick = onOpenMethodsGuide,
                        modifier = Modifier.fillMaxWidth(),
                        icon = AppIcons.Compost
                    )
                }

                // Notification controls
                SettingsSectionCard(title = stringResource(R.string.settings_notifications_title)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.settings_notifications_label),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.settings_notifications_description),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = uiState.settings.notificationsEnabled,
                            onCheckedChange = ::handleNotificationsToggle,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = MaterialTheme.colorScheme.primary,
                                uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        )
                    }
                    SecondaryButton(
                        text = stringResource(R.string.settings_send_test_notification),
                        onClick = onSendTestNotification,
                        modifier = Modifier.fillMaxWidth(),
                        icon = AppIcons.Notifications
                    )
                    RemindersEntryCard(
                        activeCount = activeRemindersCount,
                        onOpenReminders = onOpenReminders
                    )
                }

                // Help & Guides
                SettingsSectionCard(title = stringResource(R.string.settings_help_title)) {
                    Text(
                        text = stringResource(R.string.settings_help_summary),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                    ) {
                        FilterChip(
                            selected = false,
                            onClick = onOpenSegregationGuide,
                            label = { Text(text = stringResource(R.string.settings_help_open_segregation)) }
                        )
                        FilterChip(
                            selected = false,
                            onClick = onOpenSetupGuide,
                            label = { Text(text = stringResource(R.string.settings_help_open_setup_guide)) }
                        )
                        FilterChip(
                            selected = false,
                            onClick = onOpenTips,
                            label = { Text(text = stringResource(R.string.settings_help_open_tips)) }
                        )
                    }
                    SecondaryButton(
                        text = stringResource(R.string.settings_help_quick_button),
                        onClick = { showHelpDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        icon = AppIcons.Info
                    )
                }

                // Privacy
                SettingsSectionCard(title = stringResource(R.string.settings_privacy_title)) {
                    Text(
                        text = stringResource(R.string.settings_privacy_summary),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SecondaryButton(
                        text = stringResource(R.string.settings_privacy_button),
                        onClick = { showPrivacyDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        icon = AppIcons.CheckCircle
                    )
                }

                // Data Management & Full Reset
                SettingsSectionCard(title = stringResource(R.string.settings_data_title)) {
                    Text(
                        text = stringResource(R.string.settings_clear_data_description),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedActionButton(
                        text = stringResource(R.string.settings_clear_data),
                        onClick = { showClearDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        icon = AppIcons.Delete
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Text(
                        text = stringResource(R.string.settings_reset_all_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = stringResource(R.string.settings_reset_all_description),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedActionButton(
                        text = stringResource(R.string.settings_reset_all_button),
                        onClick = { showResetAllDialog = true },
                        enabled = !uiState.isResetting,
                        modifier = Modifier.fillMaxWidth(),
                        icon = AppIcons.RestartAlt
                    )
                }

                // About Application
                SettingsSectionCard(title = stringResource(R.string.settings_about_title)) {
                    Text(
                        text = stringResource(R.string.settings_version_label),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.settings_about_tagline),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(R.string.settings_about_disclaimer),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    AppCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.semantics { heading() }
            )
            content()
        }
    }
}

private fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.SYSTEM -> R.string.theme_system
    ThemeMode.LIGHT -> R.string.theme_light
    ThemeMode.DARK -> R.string.theme_dark
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    val snackbarHostState = remember { SnackbarHostState() }
    HomeManagementTheme(darkTheme = false, dynamicColor = false) {
        SettingsScreen(
            uiState = SettingsUiState(
                isLoading = false,
                settings = AppSettings(
                    themeMode = ThemeMode.SYSTEM,
                    notificationsEnabled = true
                ),
                selectedMethod = CompostingMethod.COMPOST_BIN,
                measurementUnit = MeasurementUnit.KILOGRAMS
            ),
            onThemeModeSelected = {},
            onNotificationsEnabledChanged = {},
            onSendTestNotification = {},
            onClearAllWasteEntries = {},
            snackbarHostState = snackbarHostState,
            onMessageShown = {},
            activeRemindersCount = 2
        )
    }
}
