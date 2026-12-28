package com.homemanagement.composting.ui.screens

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.homemanagement.composting.R
import com.homemanagement.composting.model.CompostingMethod
import com.homemanagement.composting.model.WasteEntry
import com.homemanagement.composting.model.WasteEntryStatus
import com.homemanagement.composting.model.WasteType
import com.homemanagement.composting.ui.components.EmptyStateCard
import com.homemanagement.composting.ui.components.buttons.AppTextButton
import com.homemanagement.composting.ui.components.buttons.OutlinedActionButton
import com.homemanagement.composting.ui.components.buttons.SecondaryButton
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
import com.homemanagement.composting.viewmodel.WasteHistoryDateFilter
import com.homemanagement.composting.viewmodel.WasteHistorySortOrder
import com.homemanagement.composting.viewmodel.WasteHistoryUiState
import java.time.LocalDate

/**
 * Database-backed waste history: lists every saved entry with category,
 * quantity, date, composting method, status and notes. Supports date sorting,
 * category search and filtering, date range filtering, editing and confirmed
 * deletion. Changes are persisted with Room and automatically refresh the
 * dashboard and reports through shared repository Flows.
 */
@Composable
fun WasteHistoryScreen(
    uiState: WasteHistoryUiState,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelected: (WasteType?) -> Unit,
    onDateFilterSelected: (WasteHistoryDateFilter) -> Unit,
    onCustomStartDateSelected: (Long) -> Unit,
    onCustomEndDateSelected: (Long) -> Unit,
    onToggleSortOrder: () -> Unit,
    onClearFilters: () -> Unit,
    onEditEntry: (WasteEntry) -> Unit,
    onEditDismiss: () -> Unit,
    onEditWasteTypeSelected: (WasteType) -> Unit,
    onEditQuantityChange: (String) -> Unit,
    onEditDateSelected: (Long) -> Unit,
    onEditCompostingMethodSelected: (CompostingMethod) -> Unit,
    onEditStatusSelected: (WasteEntryStatus) -> Unit,
    onEditNotesChange: (String) -> Unit,
    onSaveEdit: () -> Unit,
    onRequestDelete: (WasteEntry) -> Unit,
    onDismissDelete: () -> Unit,
    onConfirmDelete: () -> Unit,
    onLogEntry: () -> Unit,
    snackbarHostState: SnackbarHostState,
    onMessageShown: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }
    var showEditDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.message) {
        val message = uiState.message
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onMessageShown()
        }
    }

    LaunchedEffect(uiState.editForm?.entryId) {
        if (uiState.editForm == null) {
            showEditDatePicker = false
        }
    }

    uiState.pendingDelete?.let { entry ->
        AlertDialog(
            onDismissRequest = onDismissDelete,
            title = { Text(text = stringResource(R.string.waste_history_delete_title)) },
            text = {
                Text(
                    text = stringResource(
                        R.string.waste_history_delete_message,
                        entry.wasteType.displayName,
                        NumberUtils.formatWeightKg(entry.weightKg),
                        DateUtils.formatDate(entry.dateMillis)
                    )
                )
            },
            confirmButton = {
                AppTextButton(
                    text = stringResource(R.string.delete),
                    onClick = onConfirmDelete,
                    contentColor = MaterialTheme.colorScheme.error
                )
            },
            dismissButton = {
                AppTextButton(
                    text = stringResource(R.string.cancel),
                    onClick = onDismissDelete
                )
            }
        )
    }

    uiState.editForm?.let { form ->
        AlertDialog(
            onDismissRequest = onEditDismiss,
            title = { Text(text = stringResource(R.string.waste_history_edit_title)) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    HistoryDropdown(
                        label = stringResource(R.string.waste_type_label),
                        selectedText = form.wasteType.displayName,
                        options = WasteType.entries,
                        optionLabel = { it.displayName },
                        onSelected = onEditWasteTypeSelected
                    )
                    AppTextField(
                        value = form.quantityInput,
                        onValueChange = onEditQuantityChange,
                        label = stringResource(R.string.weight_label),
                        placeholder = stringResource(R.string.weight_placeholder),
                        supportingText = form.quantityError
                            ?: stringResource(R.string.weight_supporting_text),
                        isError = form.quantityError != null,
                        leadingIcon = {
                            AppIcon(
                                imageVector = AppIcons.Recycling,
                                contentDescription = null
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    HistoryDateField(
                        label = stringResource(R.string.waste_history_edit_date_label),
                        dateMillis = form.dateMillis,
                        placeholder = stringResource(R.string.waste_history_any_date),
                        supportingText = form.dateError,
                        actionText = stringResource(R.string.waste_pick_date),
                        onClick = { showEditDatePicker = true }
                    )
                    HistoryDropdown(
                        label = stringResource(R.string.composting_method_label),
                        selectedText = form.compostingMethod.displayName,
                        options = CompostingMethod.entries,
                        optionLabel = { it.displayName },
                        onSelected = onEditCompostingMethodSelected
                    )
                    HistoryDropdown(
                        label = stringResource(R.string.waste_history_status_label),
                        selectedText = form.status.displayName,
                        options = WasteEntryStatus.entries,
                        optionLabel = { it.displayName },
                        onSelected = onEditStatusSelected
                    )
                    AppTextField(
                        value = form.notesInput,
                        onValueChange = onEditNotesChange,
                        label = stringResource(R.string.waste_history_notes_label),
                        placeholder = stringResource(R.string.notes_placeholder),
                        singleLine = false,
                        minLines = 2,
                        maxLines = 4
                    )
                    if (form.saveError != null) {
                        Text(
                            text = form.saveError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                AppTextButton(
                    text = stringResource(R.string.waste_history_save_changes),
                    onClick = onSaveEdit,
                    enabled = !form.isSaving
                )
            },
            dismissButton = {
                AppTextButton(
                    text = stringResource(R.string.cancel),
                    onClick = onEditDismiss,
                    enabled = !form.isSaving
                )
            }
        )
    }

    if (showStartDatePicker) {
        HistoryDatePickerDialog(
            title = stringResource(R.string.waste_history_pick_from_date),
            initialDateMillis = uiState.customStartDateMillis,
            onDismiss = { showStartDatePicker = false },
            onDateSelected = { selectedMillis ->
                onCustomStartDateSelected(selectedMillis)
                showStartDatePicker = false
            }
        )
    }

    if (showEndDatePicker) {
        HistoryDatePickerDialog(
            title = stringResource(R.string.waste_history_pick_to_date),
            initialDateMillis = uiState.customEndDateMillis,
            onDismiss = { showEndDatePicker = false },
            onDateSelected = { selectedMillis ->
                onCustomEndDateSelected(selectedMillis)
                showEndDatePicker = false
            }
        )
    }

    if (showEditDatePicker) {
        HistoryDatePickerDialog(
            title = stringResource(R.string.waste_date_dialog_title),
            initialDateMillis = uiState.editForm?.dateMillis,
            onDismiss = { showEditDatePicker = false },
            onDateSelected = { selectedMillis ->
                onEditDateSelected(selectedMillis)
                showEditDatePicker = false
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
                text = stringResource(R.string.waste_history_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = stringResource(R.string.waste_history_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HistoryFiltersCard(
                uiState = uiState,
                onSearchQueryChange = onSearchQueryChange,
                onCategorySelected = onCategorySelected,
                onDateFilterSelected = onDateFilterSelected,
                onPickStartDate = { showStartDatePicker = true },
                onPickEndDate = { showEndDatePicker = true },
                onClearFilters = onClearFilters
            )

            ResultsHeader(
                shownCount = uiState.entries.size,
                totalCount = uiState.totalEntryCount,
                sortOrder = uiState.sortOrder,
                onToggleSortOrder = onToggleSortOrder
            )

            when {
                uiState.isLoading -> {
                    AppCircularProgressIndicator(
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }

                uiState.errorMessage != null -> {
                    EmptyStateCard(message = uiState.errorMessage)
                }

                uiState.totalEntryCount == 0 -> {
                    EmptyStateCard(message = stringResource(R.string.waste_history_no_entries))
                    SecondaryButton(
                        text = stringResource(R.string.waste_history_log_entry),
                        onClick = onLogEntry,
                        modifier = Modifier.fillMaxWidth(),
                        icon = AppIcons.Add
                    )
                }

                uiState.entries.isEmpty() -> {
                    EmptyStateCard(message = stringResource(R.string.waste_history_no_matches))
                    if (uiState.hasActiveFilters) {
                        AppTextButton(
                            text = stringResource(R.string.waste_history_clear_filters),
                            onClick = onClearFilters,
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            icon = AppIcons.Close
                        )
                    }
                }

                else -> {
                    uiState.entries.forEach { entry ->
                        WasteHistoryEntryCard(
                            entry = entry,
                            onEdit = { onEditEntry(entry) },
                            onDelete = { onRequestDelete(entry) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryFiltersCard(
    uiState: WasteHistoryUiState,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelected: (WasteType?) -> Unit,
    onDateFilterSelected: (WasteHistoryDateFilter) -> Unit,
    onPickStartDate: () -> Unit,
    onPickEndDate: () -> Unit,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            Text(
                text = stringResource(R.string.waste_history_filters_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.semantics { heading() }
            )

            AppTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                label = stringResource(R.string.waste_history_search_label),
                placeholder = stringResource(R.string.waste_history_search_placeholder),
                leadingIcon = {
                    AppIcon(
                        imageVector = AppIcons.Search,
                        contentDescription = null
                    )
                },
                trailingIcon = if (uiState.searchQuery.isNotEmpty()) {
                    {
                        AppIconButton(
                            icon = AppIcons.Close,
                            contentDescription = stringResource(R.string.waste_history_clear_search),
                            onClick = { onSearchQueryChange("") }
                        )
                    }
                } else {
                    null
                }
            )

            val allCategoriesLabel = stringResource(R.string.waste_history_category_all)
            val categoryOptions: List<WasteType?> =
                listOf<WasteType?>(null) + WasteType.entries
            HistoryDropdown(
                label = stringResource(R.string.waste_history_category_filter_title),
                selectedText = uiState.selectedCategory?.displayName ?: allCategoriesLabel,
                options = categoryOptions,
                optionLabel = { option -> option?.displayName ?: allCategoriesLabel },
                onSelected = onCategorySelected
            )

            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Text(
                    text = stringResource(R.string.waste_history_date_filter_title),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    WasteHistoryDateFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = uiState.dateFilter == filter,
                            onClick = { onDateFilterSelected(filter) },
                            label = { Text(text = stringResource(filter.labelRes())) }
                        )
                    }
                }
            }

            if (uiState.dateFilter == WasteHistoryDateFilter.CUSTOM) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    HistoryDateField(
                        label = stringResource(R.string.waste_history_from_date),
                        dateMillis = uiState.customStartDateMillis,
                        placeholder = stringResource(R.string.waste_history_any_date),
                        onClick = onPickStartDate,
                        modifier = Modifier.weight(1f)
                    )
                    HistoryDateField(
                        label = stringResource(R.string.waste_history_to_date),
                        dateMillis = uiState.customEndDateMillis,
                        placeholder = stringResource(R.string.waste_history_any_date),
                        onClick = onPickEndDate,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (uiState.customDateError != null) {
                    Text(
                        text = uiState.customDateError,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            if (uiState.hasActiveFilters) {
                AppTextButton(
                    text = stringResource(R.string.waste_history_clear_filters),
                    onClick = onClearFilters,
                    icon = AppIcons.Close
                )
            }
        }
    }
}

@Composable
private fun ResultsHeader(
    shownCount: Int,
    totalCount: Int,
    sortOrder: WasteHistorySortOrder,
    onToggleSortOrder: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(Spacing.xxs)
        ) {
            Text(
                text = stringResource(R.string.waste_history_results_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = pluralStringResource(
                    R.plurals.waste_history_showing_count,
                    totalCount,
                    shownCount,
                    totalCount
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        val sortLabel = stringResource(
            if (sortOrder == WasteHistorySortOrder.NEWEST_FIRST) {
                R.string.waste_history_sort_newest
            } else {
                R.string.waste_history_sort_oldest
            }
        )
        val sortDescription = stringResource(R.string.waste_history_sort_toggle_description)
        OutlinedActionButton(
            text = sortLabel,
            onClick = onToggleSortOrder,
            icon = AppIcons.SwapVert,
            modifier = Modifier.semantics {
                contentDescription = "$sortLabel. $sortDescription"
            }
        )
    }
}

@Composable
private fun WasteHistoryEntryCard(
    entry: WasteEntry,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val notesValue = if (entry.notes.isBlank()) {
        stringResource(R.string.waste_history_no_notes)
    } else {
        entry.notes
    }
    AppCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                AppIcon(
                    imageVector = if (entry.status == WasteEntryStatus.COMPOSTED) {
                        AppIcons.CheckCircle
                    } else {
                        AppIcons.Compost
                    },
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                ) {
                    Text(
                        text = entry.wasteType.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    WasteStatusBadge(status = entry.status)
                }
                AppIconButton(
                    icon = AppIcons.Edit,
                    contentDescription = stringResource(R.string.waste_history_edit_description),
                    onClick = onEdit
                )
                AppIconButton(
                    icon = AppIcons.Delete,
                    contentDescription = stringResource(R.string.waste_history_delete_description),
                    onClick = onDelete,
                    tint = MaterialTheme.colorScheme.error
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Text(
                    text = stringResource(
                        R.string.waste_history_quantity_format,
                        NumberUtils.formatWeightKg(entry.weightKg)
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(
                        R.string.waste_history_date_format,
                        DateUtils.formatDate(entry.dateMillis)
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(
                        R.string.waste_history_method_format,
                        entry.compostingMethod.displayName
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(
                        R.string.waste_history_status_format,
                        entry.status.displayName
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(R.string.waste_history_notes_format, notesValue),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun WasteStatusBadge(
    status: WasteEntryStatus,
    modifier: Modifier = Modifier
) {
    val containerColor = when (status) {
        WasteEntryStatus.COMPOSTED -> MaterialTheme.colorScheme.primaryContainer
        WasteEntryStatus.COMPOSTING -> MaterialTheme.colorScheme.secondaryContainer
        WasteEntryStatus.DISPOSED -> MaterialTheme.colorScheme.errorContainer
        WasteEntryStatus.LOGGED,
        WasteEntryStatus.ARCHIVED -> MaterialTheme.colorScheme.surfaceVariant
    }
    val contentColor = when (status) {
        WasteEntryStatus.COMPOSTED -> MaterialTheme.colorScheme.onPrimaryContainer
        WasteEntryStatus.COMPOSTING -> MaterialTheme.colorScheme.onSecondaryContainer
        WasteEntryStatus.DISPOSED -> MaterialTheme.colorScheme.onErrorContainer
        WasteEntryStatus.LOGGED,
        WasteEntryStatus.ARCHIVED -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = containerColor,
        contentColor = contentColor
    ) {
        Text(
            text = status.displayName,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xxs)
        )
    }
}

@Composable
private fun HistoryDateField(
    label: String,
    dateMillis: Long?,
    placeholder: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    actionText: String? = null
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.xs)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        AppCard(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                AppIcon(
                    imageVector = AppIcons.CalendarMonth,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = dateMillis
                            ?.takeIf { it > 0L }
                            ?.let { DateUtils.formatDate(it) }
                            ?: placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (dateMillis != null && dateMillis > 0L) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (actionText != null) {
                        Text(
                            text = actionText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
        if (supportingText != null) {
            Text(
                text = supportingText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> HistoryDropdown(
    label: String,
    selectedText: String,
    options: List<T>,
    optionLabel: (T) -> String,
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selectedText,
            onValueChange = {},
            readOnly = true,
            label = { Text(text = label) },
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
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(text = optionLabel(option)) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HistoryDatePickerDialog(
    title: String,
    initialDateMillis: Long?,
    onDismiss: () -> Unit,
    onDateSelected: (Long) -> Unit
) {
    val todayUtcMillis = DateUtils.localStartOfDayToPickerUtcMillis(
        DateUtils.startOfDayMillis(LocalDate.now())
    )
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialDateMillis
            ?.takeIf { it > 0L }
            ?.let { DateUtils.localStartOfDayToPickerUtcMillis(it) },
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                utcTimeMillis <= todayUtcMillis
        }
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            AppTextButton(
                text = stringResource(R.string.select_date),
                onClick = {
                    val selectedUtcMillis = datePickerState.selectedDateMillis
                    if (selectedUtcMillis != null) {
                        onDateSelected(
                            DateUtils.pickerUtcMillisToLocalStartOfDay(selectedUtcMillis)
                        )
                    } else {
                        onDismiss()
                    }
                }
            )
        },
        dismissButton = {
            AppTextButton(
                text = stringResource(R.string.cancel),
                onClick = onDismiss
            )
        }
    ) {
        DatePicker(
            state = datePickerState,
            title = {
                Text(
                    text = title,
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

private fun WasteHistoryDateFilter.labelRes(): Int = when (this) {
    WasteHistoryDateFilter.ALL -> R.string.waste_history_filter_all_dates
    WasteHistoryDateFilter.TODAY -> R.string.waste_history_filter_today
    WasteHistoryDateFilter.LAST_7_DAYS -> R.string.waste_history_filter_last_7_days
    WasteHistoryDateFilter.LAST_30_DAYS -> R.string.waste_history_filter_last_30_days
    WasteHistoryDateFilter.CUSTOM -> R.string.waste_history_filter_custom
}

@Preview(showBackground = true)
@Composable
private fun WasteHistoryScreenPreview() {
    val snackbarHostState = remember { SnackbarHostState() }
    HomeManagementTheme(darkTheme = false, dynamicColor = false) {
        WasteHistoryScreen(
            uiState = WasteHistoryUiState(
                isLoading = false,
                totalEntryCount = 3,
                entries = listOf(
                    WasteEntry(
                        id = 3L,
                        wasteType = WasteType.TEA_LEAVES,
                        weightKg = 0.25,
                        dateMillis = 1_700_000_000_000L,
                        notes = "Used tea leaves from breakfast",
                        compostingMethod = CompostingMethod.VERMICOMPOST,
                        status = WasteEntryStatus.COMPOSTED
                    ),
                    WasteEntry(
                        id = 2L,
                        wasteType = WasteType.FRUIT_PEELS,
                        weightKg = 0.6,
                        dateMillis = 1_699_000_000_000L,
                        notes = "Banana and orange peels",
                        compostingMethod = CompostingMethod.BUCKET,
                        status = WasteEntryStatus.COMPOSTING
                    )
                )
            ),
            onSearchQueryChange = {},
            onCategorySelected = {},
            onDateFilterSelected = {},
            onCustomStartDateSelected = {},
            onCustomEndDateSelected = {},
            onToggleSortOrder = {},
            onClearFilters = {},
            onEditEntry = {},
            onEditDismiss = {},
            onEditWasteTypeSelected = {},
            onEditQuantityChange = {},
            onEditDateSelected = {},
            onEditCompostingMethodSelected = {},
            onEditStatusSelected = {},
            onEditNotesChange = {},
            onSaveEdit = {},
            onRequestDelete = {},
            onDismissDelete = {},
            onConfirmDelete = {},
            onLogEntry = {},
            snackbarHostState = snackbarHostState,
            onMessageShown = {}
        )
    }
}
