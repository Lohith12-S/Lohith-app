package com.homemanagement.composting.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.SelectableDates
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.homemanagement.composting.R
import com.homemanagement.composting.model.CompostBatch
import com.homemanagement.composting.model.CompostBatchStatus
import com.homemanagement.composting.model.CompostBinType
import com.homemanagement.composting.ui.components.EmptyStateCard
import com.homemanagement.composting.ui.components.buttons.AppTextButton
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
import com.homemanagement.composting.viewmodel.CompostSetupUiState
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompostSetupScreen(
    uiState: CompostSetupUiState,
    onBinNameChange: (String) -> Unit,
    onBinTypeSelected: (CompostBinType) -> Unit,
    onCapacityChange: (String) -> Unit,
    onStartDateSelected: (Long) -> Unit,
    onStartBatch: () -> Unit,
    onRequestCompleteBatch: () -> Unit,
    onDismissCompleteDialog: () -> Unit,
    onCompostedWeightChange: (String) -> Unit,
    onConfirmCompleteBatch: () -> Unit,
    onDeleteBatch: (Long) -> Unit,
    snackbarHostState: SnackbarHostState,
    onMessageShown: () -> Unit,
    modifier: Modifier = Modifier,
    setupGuideCompletedSteps: Int = 0,
    setupGuideTotalSteps: Int = 9,
    onOpenSetupGuide: () -> Unit = {},
    preferredMethodName: String = "Compost bin",
    onOpenMethods: () -> Unit = {}
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var pendingDeleteBatch by remember { mutableStateOf<CompostBatch?>(null) }

    LaunchedEffect(uiState.message) {
        val message = uiState.message
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onMessageShown()
        }
    }

    if (uiState.showCompleteDialog) {
        val activeBatch = uiState.activeBatch
        AlertDialog(
            onDismissRequest = onDismissCompleteDialog,
            title = { Text(text = stringResource(R.string.compost_complete_dialog_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Text(
                        text = stringResource(
                            R.string.compost_complete_dialog_message,
                            activeBatch?.binName.orEmpty()
                        )
                    )
                    AppTextField(
                        value = uiState.compostedWeightInput,
                        onValueChange = onCompostedWeightChange,
                        label = stringResource(R.string.compost_completed_weight_label),
                        placeholder = stringResource(R.string.compost_completed_weight_placeholder),
                        supportingText = uiState.compostedWeightError,
                        isError = uiState.compostedWeightError != null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
            },
            confirmButton = {
                AppTextButton(
                    text = stringResource(R.string.compost_confirm_complete),
                    onClick = onConfirmCompleteBatch,
                    enabled = !uiState.isSaving
                )
            },
            dismissButton = {
                AppTextButton(
                    text = stringResource(R.string.cancel),
                    onClick = onDismissCompleteDialog
                )
            }
        )
    }

    pendingDeleteBatch?.let { batch ->
        AlertDialog(
            onDismissRequest = { pendingDeleteBatch = null },
            title = { Text(text = stringResource(R.string.compost_delete_dialog_title)) },
            text = { Text(text = stringResource(R.string.compost_delete_dialog_message)) },
            confirmButton = {
                AppTextButton(
                    text = stringResource(R.string.delete),
                    onClick = {
                        onDeleteBatch(batch.id)
                        pendingDeleteBatch = null
                    }
                )
            },
            dismissButton = {
                AppTextButton(
                    text = stringResource(R.string.cancel),
                    onClick = { pendingDeleteBatch = null }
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
                uiState.startDateMillis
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
                            onStartDateSelected(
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
                        text = stringResource(R.string.compost_date_dialog_title),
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
                text = stringResource(R.string.compost_setup_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = stringResource(R.string.compost_setup_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            SetupGuideEntryCard(
                completedSteps = setupGuideCompletedSteps,
                totalSteps = setupGuideTotalSteps,
                onOpenGuide = onOpenSetupGuide
            )

            CompostingMethodsEntryCard(
                savedMethodName = preferredMethodName,
                onOpenMethods = onOpenMethods
            )

            if (uiState.isLoading) {
                AppCircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            } else {
                val activeBatch = uiState.activeBatch
                if (activeBatch != null) {
                    ActiveBatchCard(
                        batch = activeBatch,
                        onRequestCompleteBatch = onRequestCompleteBatch
                    )
                } else {
                    SetupBatchForm(
                        uiState = uiState,
                        onBinNameChange = onBinNameChange,
                        onBinTypeSelected = onBinTypeSelected,
                        onCapacityChange = onCapacityChange,
                        onPickDate = { showDatePicker = true },
                        onStartBatch = onStartBatch
                    )
                }

                Text(
                    text = stringResource(R.string.compost_history_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier
                        .padding(top = Spacing.sm)
                        .semantics { heading() }
                )

                if (uiState.completedBatches.isEmpty()) {
                    EmptyStateCard(message = stringResource(R.string.compost_no_history))
                } else {
                    uiState.completedBatches.forEach { batch ->
                        CompletedBatchCard(
                            batch = batch,
                            onDeleteRequest = { pendingDeleteBatch = batch }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveBatchCard(
    batch: CompostBatch,
    onRequestCompleteBatch: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                AppIcon(
                    imageVector = AppIcons.Yard,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.compost_active_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.semantics { heading() }
                )
            }
            Text(
                text = batch.binName,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${batch.binType.displayName} • " +
                    stringResource(
                        R.string.compost_started_on,
                        DateUtils.formatDate(batch.startDateMillis)
                    ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = stringResource(
                    R.string.compost_capacity_value,
                    NumberUtils.formatWeightKg(batch.capacityKg)
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            PrimaryButton(
                text = stringResource(R.string.compost_complete_batch),
                onClick = onRequestCompleteBatch,
                modifier = Modifier.fillMaxWidth(),
                icon = AppIcons.CheckCircle
            )
        }
    }
}

@Composable
private fun SetupBatchForm(
    uiState: CompostSetupUiState,
    onBinNameChange: (String) -> Unit,
    onBinTypeSelected: (CompostBinType) -> Unit,
    onCapacityChange: (String) -> Unit,
    onPickDate: () -> Unit,
    onStartBatch: () -> Unit
) {
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            Text(
                text = stringResource(R.string.compost_setup_form_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.semantics { heading() }
            )
            AppTextField(
                value = uiState.binNameInput,
                onValueChange = onBinNameChange,
                label = stringResource(R.string.compost_bin_name_label),
                placeholder = stringResource(R.string.compost_bin_name_placeholder),
                supportingText = uiState.binNameError,
                isError = uiState.binNameError != null,
                leadingIcon = {
                    AppIcon(imageVector = AppIcons.Yard, contentDescription = null)
                }
            )
            BinTypeDropdown(
                selected = uiState.selectedBinType,
                onSelected = onBinTypeSelected
            )
            AppTextField(
                value = uiState.capacityInput,
                onValueChange = onCapacityChange,
                label = stringResource(R.string.compost_capacity_label),
                placeholder = stringResource(R.string.compost_capacity_placeholder),
                supportingText = uiState.capacityError
                    ?: stringResource(R.string.compost_capacity_supporting),
                isError = uiState.capacityError != null,
                leadingIcon = {
                    AppIcon(imageVector = AppIcons.Recycling, contentDescription = null)
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Text(
                    text = stringResource(R.string.compost_start_date_label),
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
                            text = DateUtils.formatDate(uiState.startDateMillis),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = stringResource(R.string.compost_pick_date),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                if (uiState.startDateError != null) {
                    Text(
                        text = uiState.startDateError,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            PrimaryButton(
                text = stringResource(R.string.compost_start_batch),
                onClick = onStartBatch,
                modifier = Modifier.fillMaxWidth(),
                loading = uiState.isSaving,
                icon = AppIcons.Add
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BinTypeDropdown(
    selected: CompostBinType,
    onSelected: (CompostBinType) -> Unit,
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
            label = { Text(text = stringResource(R.string.compost_bin_type_label)) },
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
            CompostBinType.entries.forEach { binType ->
                DropdownMenuItem(
                    text = { Text(text = binType.displayName) },
                    onClick = {
                        onSelected(binType)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun CompletedBatchCard(
    batch: CompostBatch,
    onDeleteRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            AppIcon(
                imageVector = AppIcons.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = batch.binName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${batch.binType.displayName} • " + stringResource(
                        R.string.compost_completed_on,
                        DateUtils.formatDate(
                            batch.completedDateMillis ?: batch.createdAtMillis
                        )
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = Spacing.xxs)
                )
                Text(
                    text = stringResource(
                        R.string.progress_harvested,
                        NumberUtils.formatWeightKg(batch.completedWeightKg ?: 0.0)
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = Spacing.xs)
                )
            }
            AppIconButton(
                icon = AppIcons.Delete,
                contentDescription = stringResource(R.string.compost_delete_batch_description),
                onClick = onDeleteRequest,
                tint = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CompostSetupScreenPreview() {
    val snackbarHostState = remember { SnackbarHostState() }
    HomeManagementTheme(darkTheme = false, dynamicColor = false) {
        CompostSetupScreen(
            uiState = CompostSetupUiState(
                isLoading = false,
                activeBatch = CompostBatch(
                    id = 1L,
                    binName = "Balcony bin",
                    binType = CompostBinType.OUTDOOR_BIN,
                    startDateMillis = 1_700_000_000_000L,
                    capacityKg = 30.0,
                    status = CompostBatchStatus.ACTIVE
                ),
                completedBatches = listOf(
                    CompostBatch(
                        id = 2L,
                        binName = "Kitchen bokashi",
                        binType = CompostBinType.BOKASHI_BIN,
                        startDateMillis = 1_690_000_000_000L,
                        capacityKg = 15.0,
                        status = CompostBatchStatus.COMPLETED,
                        completedDateMillis = 1_700_000_000_000L,
                        completedWeightKg = 4.2
                    )
                )
            ),
            onBinNameChange = {},
            onBinTypeSelected = {},
            onCapacityChange = {},
            onStartDateSelected = {},
            onStartBatch = {},
            onRequestCompleteBatch = {},
            onDismissCompleteDialog = {},
            onCompostedWeightChange = {},
            onConfirmCompleteBatch = {},
            onDeleteBatch = {},
            snackbarHostState = snackbarHostState,
            onMessageShown = {}
        )
    }
}
