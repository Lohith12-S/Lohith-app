package com.homemanagement.composting.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.homemanagement.composting.R
import com.homemanagement.composting.model.CompostingMethod
import com.homemanagement.composting.model.WasteEntry
import com.homemanagement.composting.model.WasteEntryStatus
import com.homemanagement.composting.model.WasteType
import com.homemanagement.composting.ui.components.EmptyStateCard
import com.homemanagement.composting.ui.components.buttons.AppTextButton
import com.homemanagement.composting.ui.components.buttons.OutlinedActionButton
import com.homemanagement.composting.ui.components.buttons.PrimaryButton
import com.homemanagement.composting.ui.components.cards.AppCard
import com.homemanagement.composting.ui.components.icons.AppIcon
import com.homemanagement.composting.ui.components.icons.AppIconButton
import com.homemanagement.composting.ui.components.icons.AppIcons
import com.homemanagement.composting.ui.components.inputs.AppTextField
import com.homemanagement.composting.ui.components.layout.ResponsiveContent
import com.homemanagement.composting.ui.components.progress.AppCircularProgressIndicator
import com.homemanagement.composting.ui.theme.HomeManagementTheme
import com.homemanagement.composting.ui.theme.Spacing
import com.homemanagement.composting.utils.DateUtils
import com.homemanagement.composting.utils.NumberUtils
import com.homemanagement.composting.viewmodel.WasteEntryUiState
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WasteEntryScreen(
    uiState: WasteEntryUiState,
    onWasteTypeSelected: (WasteType) -> Unit,
    onWeightChange: (String) -> Unit,
    onDateSelected: (Long) -> Unit,
    onCompostingMethodSelected: (CompostingMethod) -> Unit,
    onSuccessfullyCompostedChange: (Boolean) -> Unit,
    onNotesChange: (String) -> Unit,
    onSaveEntry: () -> Unit,
    onDeleteEntry: (Long) -> Unit,
    onViewHistory: () -> Unit,
    snackbarHostState: SnackbarHostState,
    onMessageShown: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pendingDelete by remember { mutableStateOf<WasteEntry?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.message) {
        val message = uiState.message
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onMessageShown()
        }
    }

    pendingDelete?.let { entry ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(text = stringResource(R.string.delete_entry_title)) },
            text = { Text(text = stringResource(R.string.delete_entry_message)) },
            confirmButton = {
                AppTextButton(
                    text = stringResource(R.string.delete),
                    onClick = {
                        onDeleteEntry(entry.id)
                        pendingDelete = null
                    }
                )
            },
            dismissButton = {
                AppTextButton(
                    text = stringResource(R.string.cancel),
                    onClick = { pendingDelete = null }
                )
            }
        )
    }

    if (showDatePicker) {
        val todayUtcMillis = DateUtils.localStartOfDayToPickerUtcMillis(
            DateUtils.startOfDayMillis(LocalDate.now())
        )
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateUtils.localStartOfDayToPickerUtcMillis(
                uiState.selectedDateMillis
            ),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis <= todayUtcMillis
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                AppTextButton(
                    text = stringResource(R.string.select_date),
                    onClick = {
                        datePickerState.selectedDateMillis?.let { selectedUtcMillis ->
                            onDateSelected(
                                DateUtils.pickerUtcMillisToLocalStartOfDay(selectedUtcMillis)
                            )
                        }
                        showDatePicker = false
                    }
                )
            },
            dismissButton = {
                AppTextButton(
                    text = stringResource(R.string.cancel),
                    onClick = { showDatePicker = false }
                )
            }
        ) {
            DatePicker(
                state = datePickerState,
                title = {
                    Text(
                        text = stringResource(R.string.waste_date_dialog_title),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(
                            start = Spacing.lg,
                            top = Spacing.md,
                            end = Spacing.lg
                        )
                    )
                },
                showModeToggle = false
            )
        }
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
                text = stringResource(R.string.waste_entry_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = stringResource(R.string.waste_entry_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            AppCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Spacing.md),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    WasteTypeDropdown(
                        selected = uiState.selectedWasteType,
                        onSelected = onWasteTypeSelected
                    )
                    AppTextField(
                        value = uiState.weightInput,
                        onValueChange = onWeightChange,
                        label = stringResource(R.string.weight_label),
                        placeholder = stringResource(R.string.weight_placeholder),
                        supportingText = uiState.weightError
                            ?: stringResource(R.string.weight_supporting_text),
                        isError = uiState.weightError != null,
                        leadingIcon = {
                            AppIcon(
                                imageVector = AppIcons.Recycling,
                                contentDescription = null
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    WasteDatePickerField(
                        dateMillis = uiState.selectedDateMillis,
                        error = uiState.dateError,
                        onPickDate = { showDatePicker = true }
                    )
                    CompostingMethodDropdown(
                        selected = uiState.selectedCompostingMethod,
                        onSelected = onCompostingMethodSelected
                    )
                    AppTextField(
                        value = uiState.notesInput,
                        onValueChange = onNotesChange,
                        label = stringResource(R.string.notes_label),
                        placeholder = stringResource(R.string.notes_placeholder),
                        singleLine = false,
                        minLines = 2,
                        maxLines = 4
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .toggleable(
                                value = uiState.successfullyComposted,
                                role = Role.Checkbox,
                                onValueChange = onSuccessfullyCompostedChange
                            )
                            .padding(vertical = Spacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                        Checkbox(
                            checked = uiState.successfullyComposted,
                            onCheckedChange = null
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.successfully_composted_label),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.successfully_composted_description),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    PrimaryButton(
                        text = stringResource(R.string.save_entry),
                        onClick = onSaveEntry,
                        modifier = Modifier.fillMaxWidth(),
                        loading = uiState.isSaving,
                        icon = AppIcons.Add
                    )
                }
            }

            OutlinedActionButton(
                text = stringResource(R.string.waste_view_history),
                onClick = onViewHistory,
                modifier = Modifier.fillMaxWidth(),
                icon = AppIcons.History
            )

            Text(
                text = stringResource(R.string.recent_entries_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() }
            )

            when {
                uiState.isLoading -> {
                    AppCircularProgressIndicator(
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }

                uiState.entries.isEmpty() -> {
                    EmptyStateCard(message = stringResource(R.string.no_entries_yet))
                }

                else -> {
                    uiState.entries.forEach { entry ->
                        WasteEntryItem(
                            entry = entry,
                            onDeleteRequest = { pendingDelete = entry }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WasteDatePickerField(
    dateMillis: Long,
    error: String?,
    onPickDate: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.xs)
    ) {
        Text(
            text = stringResource(R.string.waste_date_label),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        AppCard(
            onClick = onPickDate,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Spacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                AppIcon(
                    imageVector = AppIcons.CalendarMonth,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = DateUtils.formatDate(dateMillis),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = stringResource(R.string.waste_pick_date),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        if (error != null) {
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WasteTypeDropdown(
    selected: WasteType,
    onSelected: (WasteType) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selected.displayName,
            onValueChange = {},
            readOnly = true,
            label = { Text(text = stringResource(R.string.waste_type_label)) },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            shape = MaterialTheme.shapes.medium,
            textStyle = MaterialTheme.typography.bodyLarge,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedLabelColor = MaterialTheme.colorScheme.primary,
                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            WasteType.entries.forEach { wasteType ->
                DropdownMenuItem(
                    text = { Text(text = wasteType.displayName) },
                    onClick = {
                        onSelected(wasteType)
                        expanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CompostingMethodDropdown(
    selected: CompostingMethod,
    onSelected: (CompostingMethod) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selected.displayName,
            onValueChange = {},
            readOnly = true,
            label = { Text(text = stringResource(R.string.composting_method_label)) },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            shape = MaterialTheme.shapes.medium,
            textStyle = MaterialTheme.typography.bodyLarge,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedLabelColor = MaterialTheme.colorScheme.primary,
                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            CompostingMethod.entries.forEach { method ->
                DropdownMenuItem(
                    text = { Text(text = method.displayName) },
                    onClick = {
                        onSelected(method)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun WasteEntryItem(
    entry: WasteEntry,
    onDeleteRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isComposted = entry.status == WasteEntryStatus.COMPOSTED
    AppCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            AppIcon(
                imageVector = if (isComposted) AppIcons.CheckCircle else AppIcons.Compost,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.wasteType.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${NumberUtils.formatWeightKg(entry.weightKg)} • " +
                        DateUtils.formatDate(entry.dateMillis),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = Spacing.xxs)
                )
                Text(
                    text = entry.compostingMethod.displayName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(
                        if (isComposted) {
                            R.string.entry_status_composted
                        } else {
                            R.string.entry_status_logged
                        }
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isComposted) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.padding(top = Spacing.xs)
                )
                if (entry.notes.isNotBlank()) {
                    Text(
                        text = entry.notes,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = Spacing.xs)
                    )
                }
            }
            AppIconButton(
                icon = AppIcons.Delete,
                contentDescription = stringResource(R.string.delete_entry_description),
                onClick = onDeleteRequest,
                tint = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun WasteEntryScreenPreview() {
    val snackbarHostState = remember { SnackbarHostState() }
    HomeManagementTheme(darkTheme = false, dynamicColor = false) {
        WasteEntryScreen(
            uiState = WasteEntryUiState(
                isLoading = false,
                entries = listOf(
                    WasteEntry(
                        id = 1L,
                        wasteType = WasteType.VEGETABLE_SCRAPS,
                        weightKg = 0.75,
                        dateMillis = 1_700_000_000_000L,
                        notes = "Peels from lunch",
                        compostingMethod = CompostingMethod.VERMICOMPOST,
                        status = WasteEntryStatus.COMPOSTED
                    ),
                    WasteEntry(
                        id = 2L,
                        wasteType = WasteType.TEA_LEAVES,
                        weightKg = 0.2,
                        dateMillis = 1_699_000_000_000L,
                        compostingMethod = CompostingMethod.TERRACE
                    )
                ),
                selectedCompostingMethod = CompostingMethod.BUCKET
            ),
            onWasteTypeSelected = {},
            onWeightChange = {},
            onDateSelected = {},
            onCompostingMethodSelected = {},
            onSuccessfullyCompostedChange = {},
            onNotesChange = {},
            onSaveEntry = {},
            onDeleteEntry = {},
            onViewHistory = {},
            snackbarHostState = snackbarHostState,
            onMessageShown = {}
        )
    }
}
