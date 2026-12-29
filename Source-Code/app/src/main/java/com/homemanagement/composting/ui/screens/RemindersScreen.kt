package com.homemanagement.composting.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.homemanagement.composting.R
import com.homemanagement.composting.model.CompostActivityCategory
import com.homemanagement.composting.model.CompostReminder
import com.homemanagement.composting.notifications.ReminderScheduleCalculator
import com.homemanagement.composting.ui.components.EmptyStateCard
import com.homemanagement.composting.ui.components.buttons.AppTextButton
import com.homemanagement.composting.ui.components.buttons.PrimaryButton
import com.homemanagement.composting.ui.components.buttons.SecondaryButton
import com.homemanagement.composting.ui.components.cards.AppCard
import com.homemanagement.composting.ui.components.icons.AppIcon
import com.homemanagement.composting.ui.components.icons.AppIconButton
import com.homemanagement.composting.ui.components.icons.AppIcons
import com.homemanagement.composting.ui.components.inputs.AppTextField
import com.homemanagement.composting.ui.components.layout.ResponsiveContent
import com.homemanagement.composting.ui.components.progress.AppCircularProgressIndicator
import com.homemanagement.composting.ui.theme.ComponentSizes
import com.homemanagement.composting.ui.theme.HomeManagementTheme
import com.homemanagement.composting.ui.theme.Spacing
import com.homemanagement.composting.utils.DateUtils
import com.homemanagement.composting.viewmodel.ReminderPresetType
import com.homemanagement.composting.viewmodel.RemindersUiState

/**
 * Full Notifications & Reminders screen backed by Room + WorkManager.
 * Requests Android 13+ POST_NOTIFICATIONS permission only when required.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemindersScreen(
    uiState: RemindersUiState,
    onSetGlobalEnabled: (Boolean) -> Unit,
    onOpenCreateDialog: (ReminderPresetType) -> Unit,
    onOpenEditDialog: (CompostReminder) -> Unit,
    onDismissEditorDialog: () -> Unit,
    onTitleChange: (String) -> Unit,
    onPresetTypeSelected: (ReminderPresetType) -> Unit,
    onFrequencyChange: (String) -> Unit,
    onTimeChanged: (Int, Int) -> Unit,
    onNotesChange: (String) -> Unit,
    onSaveReminder: () -> Unit,
    onToggleReminderEnabled: (CompostReminder, Boolean) -> Unit,
    onRequestDelete: (CompostReminder) -> Unit,
    onDismissDelete: () -> Unit,
    onConfirmDelete: () -> Unit,
    onSendTestReminder: () -> Unit,
    snackbarHostState: SnackbarHostState,
    onMessageShown: () -> Unit,
    modifier: Modifier = Modifier,
    onPermissionDenied: () -> Unit = {}
) {
    val context = LocalContext.current
    var hasPermission by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var pendingActionAfterPermission by remember { mutableStateOf<(() -> Unit)?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        if (granted) {
            pendingActionAfterPermission?.invoke()
        } else {
            onPermissionDenied()
        }
        pendingActionAfterPermission = null
    }

    fun runWithNotificationPermission(action: () -> Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasPermission) {
            pendingActionAfterPermission = action
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            action()
        }
    }

    LaunchedEffect(uiState.message) {
        val message = uiState.message
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onMessageShown()
        }
    }

    if (uiState.showEditorDialog) {
        ReminderEditorDialog(
            uiState = uiState,
            onTitleChange = onTitleChange,
            onPresetTypeSelected = onPresetTypeSelected,
            onFrequencyChange = onFrequencyChange,
            onTimeChanged = onTimeChanged,
            onNotesChange = onNotesChange,
            onSave = onSaveReminder,
            onDismiss = onDismissEditorDialog
        )
    }

    uiState.pendingDeleteReminder?.let {
        AlertDialog(
            onDismissRequest = onDismissDelete,
            title = { Text(text = stringResource(R.string.reminders_delete_title)) },
            text = { Text(text = stringResource(R.string.reminders_delete_message)) },
            confirmButton = {
                AppTextButton(text = stringResource(R.string.delete), onClick = onConfirmDelete)
            },
            dismissButton = {
                AppTextButton(text = stringResource(R.string.cancel), onClick = onDismissDelete)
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
                text = stringResource(R.string.reminders_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = stringResource(R.string.reminders_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (uiState.isLoading) {
                AppCircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else {
                // Global toggle banner
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Spacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.reminders_global_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.reminders_global_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = uiState.notificationsEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled) {
                                    runWithNotificationPermission { onSetGlobalEnabled(true) }
                                } else {
                                    onSetGlobalEnabled(false)
                                }
                            }
                        )
                    }
                }

                // Android 13+ permission callout when missing
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasPermission) {
                    AppCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        border = null,
                        elevation = 0.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(Spacing.md),
                            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                        ) {
                            Text(
                                text = stringResource(R.string.reminders_permission_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = stringResource(R.string.reminders_permission_body),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            SecondaryButton(
                                text = stringResource(R.string.reminders_permission_grant),
                                onClick = { runWithNotificationPermission {} },
                                icon = AppIcons.Notifications,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // Quick add presets
                Text(
                    text = stringResource(R.string.reminders_presets_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.semantics { heading() }
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                ) {
                    ReminderPresetType.entries.forEach { preset ->
                        FilterChip(
                            selected = false,
                            onClick = { onOpenCreateDialog(preset) },
                            leadingIcon = {
                                AppIcon(
                                    imageVector = preset.activityCategory.reminderIcon(),
                                    contentDescription = null,
                                    size = ComponentSizes.iconSmall
                                )
                            },
                            label = { Text(text = preset.displayName) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    PrimaryButton(
                        text = stringResource(R.string.reminders_add_button),
                        onClick = { onOpenCreateDialog(ReminderPresetType.TURNING) },
                        icon = AppIcons.Add,
                        modifier = Modifier.weight(1f)
                    )
                    SecondaryButton(
                        text = stringResource(R.string.reminders_test_button),
                        onClick = { runWithNotificationPermission { onSendTestReminder() } },
                        icon = AppIcons.Notifications,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = stringResource(R.string.reminders_list_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.semantics { heading() }
                )

                if (uiState.reminders.isEmpty()) {
                    EmptyStateCard(message = stringResource(R.string.reminders_empty))
                } else {
                    uiState.reminders.forEach { reminder ->
                        ReminderItemCard(
                            reminder = reminder,
                            globalEnabled = uiState.notificationsEnabled,
                            onToggleEnabled = { enabled ->
                                if (enabled) {
                                    runWithNotificationPermission { onToggleReminderEnabled(reminder, true) }
                                } else {
                                    onToggleReminderEnabled(reminder, false)
                                }
                            },
                            onEdit = { onOpenEditDialog(reminder) },
                            onDelete = { onRequestDelete(reminder) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReminderItemCard(
    reminder: CompostReminder,
    globalEnabled: Boolean,
    onToggleEnabled: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (reminder.enabled && globalEnabled) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        AppIcon(
                            imageVector = reminder.activityType.reminderIcon(),
                            contentDescription = null,
                            tint = if (reminder.enabled && globalEnabled) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = reminder.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(
                            R.string.reminders_schedule_meta,
                            reminder.frequencyDays,
                            ReminderScheduleCalculator.formatTime(reminder.reminderHour, reminder.reminderMinute)
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Switch(
                    checked = reminder.enabled,
                    onCheckedChange = onToggleEnabled
                )
            }

            if (reminder.notes.isNotBlank()) {
                Text(
                    text = reminder.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = reminder.nextTriggerMillis?.takeIf { reminder.enabled && globalEnabled }?.let {
                        stringResource(R.string.reminders_next_meta, DateUtils.formatDateTime(it))
                    } ?: if (!globalEnabled) "Paused (global setting off)" else "Disabled",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                AppIconButton(
                    icon = AppIcons.Edit,
                    contentDescription = stringResource(R.string.reminders_edit_desc),
                    onClick = onEdit
                )
                AppIconButton(
                    icon = AppIcons.Delete,
                    contentDescription = stringResource(R.string.reminders_delete_desc),
                    onClick = onDelete,
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReminderEditorDialog(
    uiState: RemindersUiState,
    onTitleChange: (String) -> Unit,
    onPresetTypeSelected: (ReminderPresetType) -> Unit,
    onFrequencyChange: (String) -> Unit,
    onTimeChanged: (Int, Int) -> Unit,
    onNotesChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    var showTimePicker by remember { mutableStateOf(false) }

    if (showTimePicker) {
        val timeState = rememberTimePickerState(
            initialHour = uiState.selectedHour,
            initialMinute = uiState.selectedMinute,
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text(text = stringResource(R.string.reminders_time_label)) },
            text = { TimePicker(state = timeState) },
            confirmButton = {
                AppTextButton(
                    text = stringResource(R.string.select_date),
                    onClick = {
                        onTimeChanged(timeState.hour, timeState.minute)
                        showTimePicker = false
                    }
                )
            },
            dismissButton = {
                AppTextButton(text = stringResource(R.string.cancel), onClick = { showTimePicker = false })
            }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(
                    if (uiState.editingReminderId == null) R.string.reminders_dialog_create else R.string.reminders_dialog_edit
                )
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                Text(
                    text = stringResource(R.string.reminders_type_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                ) {
                    ReminderPresetType.entries.forEach { preset ->
                        FilterChip(
                            selected = uiState.selectedType == preset,
                            onClick = { onPresetTypeSelected(preset) },
                            label = { Text(text = preset.displayName) }
                        )
                    }
                }
                AppTextField(
                    value = uiState.titleInput,
                    onValueChange = onTitleChange,
                    label = stringResource(R.string.reminders_title_label),
                    supportingText = uiState.titleError,
                    isError = uiState.titleError != null
                )
                AppTextField(
                    value = uiState.frequencyDaysInput,
                    onValueChange = onFrequencyChange,
                    label = stringResource(R.string.reminders_frequency_label),
                    supportingText = uiState.frequencyError ?: stringResource(R.string.reminders_frequency_helper),
                    isError = uiState.frequencyError != null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                AppCard(onClick = { showTimePicker = true }) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Spacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.reminders_time_label),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = ReminderScheduleCalculator.formatTime(uiState.selectedHour, uiState.selectedMinute),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                AppTextField(
                    value = uiState.notesInput,
                    onValueChange = onNotesChange,
                    label = stringResource(R.string.reminders_notes_label)
                )
            }
        },
        confirmButton = {
            AppTextButton(
                text = stringResource(R.string.reminders_save),
                onClick = onSave,
                enabled = !uiState.isSaving
            )
        },
        dismissButton = {
            AppTextButton(text = stringResource(R.string.cancel), onClick = onDismiss)
        }
    )
}

/**
 * Entry card rendered inside SettingsScreen linking to the full Reminders manager.
 */
@Composable
fun RemindersEntryCard(
    activeCount: Int,
    onOpenReminders: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppCard(
        onClick = onOpenReminders,
        modifier = modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
        border = null,
        elevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    AppIcon(
                        imageVector = AppIcons.Notifications,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.xxs)
            ) {
                Text(
                    text = stringResource(R.string.reminders_entry_card_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = stringResource(R.string.reminders_entry_card_active, activeCount),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.reminders_entry_card_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            AppIcon(
                imageVector = AppIcons.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

private fun CompostActivityCategory.reminderIcon(): ImageVector = when (this) {
    CompostActivityCategory.TURNED_PILE -> AppIcons.Refresh
    CompostActivityCategory.MAINTENANCE_MOISTURE -> AppIcons.WaterDrop
    CompostActivityCategory.MAINTENANCE_ADD_BROWNS -> AppIcons.Yard
    else -> AppIcons.Checklist
}

@Preview(showBackground = true)
@Composable
private fun RemindersScreenPreview() {
    val snackbar = remember { SnackbarHostState() }
    HomeManagementTheme(darkTheme = false, dynamicColor = false) {
        RemindersScreen(
            uiState = RemindersUiState(
                isLoading = false,
                notificationsEnabled = true,
                reminders = listOf(
                    CompostReminder(
                        id = 1L,
                        title = "Turn your compost pile",
                        activityType = CompostActivityCategory.TURNED_PILE,
                        frequencyDays = 7,
                        reminderHour = 9,
                        reminderMinute = 0,
                        nextTriggerMillis = 1_700_000_000_000L,
                        enabled = true,
                        notes = "Mix outer edges into center."
                    )
                )
            ),
            onSetGlobalEnabled = {},
            onOpenCreateDialog = {},
            onOpenEditDialog = {},
            onDismissEditorDialog = {},
            onTitleChange = {},
            onPresetTypeSelected = {},
            onFrequencyChange = {},
            onTimeChanged = { _, _ -> },
            onNotesChange = {},
            onSaveReminder = {},
            onToggleReminderEnabled = { _, _ -> },
            onRequestDelete = {},
            onDismissDelete = {},
            onConfirmDelete = {},
            onSendTestReminder = {},
            snackbarHostState = snackbar,
            onMessageShown = {}
        )
    }
}
