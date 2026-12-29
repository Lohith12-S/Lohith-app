package com.homemanagement.composting.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.homemanagement.composting.R
import com.homemanagement.composting.model.CompostActivity
import com.homemanagement.composting.model.CompostActivityStatus
import com.homemanagement.composting.model.CompostBatch
import com.homemanagement.composting.model.CompostBatchStatus
import com.homemanagement.composting.model.CompostBinType
import com.homemanagement.composting.model.CompostCycleStage
import com.homemanagement.composting.model.MaintenanceCheckStatus
import com.homemanagement.composting.model.MaintenanceChecklistDefinition
import com.homemanagement.composting.model.MaintenanceItemType
import com.homemanagement.composting.ui.components.EmptyStateCard
import com.homemanagement.composting.ui.components.buttons.AppTextButton
import com.homemanagement.composting.ui.components.cards.AppCard
import com.homemanagement.composting.ui.components.icons.AppIcon
import com.homemanagement.composting.ui.components.icons.AppIconButton
import com.homemanagement.composting.ui.components.icons.AppIcons
import com.homemanagement.composting.ui.components.inputs.AppTextField
import com.homemanagement.composting.ui.components.layout.ResponsiveContent
import com.homemanagement.composting.ui.components.progress.AppCircularProgressIndicator
import com.homemanagement.composting.ui.components.progress.AppLinearProgressIndicator
import com.homemanagement.composting.ui.theme.ComponentSizes
import com.homemanagement.composting.ui.theme.HomeManagementTheme
import com.homemanagement.composting.ui.theme.Spacing
import com.homemanagement.composting.usecase.GetMaintenanceChecklistUseCase
import com.homemanagement.composting.utils.DateUtils
import com.homemanagement.composting.viewmodel.MaintenanceChecklistUiState
import java.time.LocalDate

/**
 * Room-persisted Maintenance Checklist covering moisture, airflow, turning,
 * adding brown materials, odours, pests, decomposition and maturity.
 * Integrates directly with the Composting Progress Tracker via shared Room logs.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaintenanceChecklistScreen(
    uiState: MaintenanceChecklistUiState,
    onOpenProgressTracker: () -> Unit,
    onFilterSelected: (MaintenanceItemType?) -> Unit,
    onOpenLogDialog: (MaintenanceChecklistDefinition) -> Unit,
    onOpenEditDialog: (CompostActivity) -> Unit,
    onDismissDialog: () -> Unit,
    onDialogStatusSelected: (CompostActivityStatus) -> Unit,
    onDialogDateSelected: (Long) -> Unit,
    onDialogNotesChange: (String) -> Unit,
    onSaveDialog: () -> Unit,
    onQuickComplete: (MaintenanceChecklistDefinition) -> Unit,
    onRequestDelete: (CompostActivity) -> Unit,
    onDismissDelete: () -> Unit,
    onConfirmDelete: () -> Unit,
    snackbarHostState: SnackbarHostState,
    onMessageShown: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(uiState.message) {
        val message = uiState.message
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onMessageShown()
        }
    }

    uiState.editingDefinition?.let { definition ->
        MaintenanceLogDialog(
            definition = definition,
            isEdit = uiState.editingEntryId != null,
            selectedStatus = uiState.dialogStatus,
            selectedDateMillis = uiState.dialogDateMillis,
            minDateMillis = uiState.activeBatch?.startDateMillis,
            notes = uiState.dialogNotes,
            dateError = uiState.dialogDateError,
            isSaving = uiState.isSaving,
            onStatusSelected = onDialogStatusSelected,
            onDateSelected = onDialogDateSelected,
            onNotesChange = onDialogNotesChange,
            onSave = onSaveDialog,
            onDismiss = onDismissDialog
        )
    }

    uiState.pendingDeleteEntry?.let {
        AlertDialog(
            onDismissRequest = onDismissDelete,
            title = { Text(text = stringResource(R.string.maintenance_delete_title)) },
            text = { Text(text = stringResource(R.string.maintenance_delete_message)) },
            confirmButton = {
                AppTextButton(
                    text = stringResource(R.string.delete),
                    onClick = onConfirmDelete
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
                text = stringResource(R.string.maintenance_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = stringResource(R.string.maintenance_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (uiState.isLoading) {
                AppCircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else {
                CycleContextBanner(
                    activeBatch = uiState.activeBatch,
                    elapsedDays = uiState.elapsedDays,
                    onOpenProgressTracker = onOpenProgressTracker
                )

                MaintenanceProgressCard(
                    completed = uiState.completedCount,
                    total = uiState.totalCount,
                    progress = uiState.progressFraction
                )

                MoistureGuidanceCard()

                Text(
                    text = stringResource(R.string.maintenance_checks_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.semantics { heading() }
                )
                Text(
                    text = stringResource(R.string.maintenance_checks_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                uiState.items.forEach { item ->
                    MaintenanceItemCard(
                        item = item,
                        isSaving = uiState.isSaving,
                        onQuickComplete = { onQuickComplete(item.definition) },
                        onOpenLog = { onOpenLogDialog(item.definition) }
                    )
                }

                Text(
                    text = stringResource(R.string.maintenance_history_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier
                        .padding(top = Spacing.xs)
                        .semantics { heading() }
                )
                Text(
                    text = stringResource(R.string.maintenance_history_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                MaintenanceHistoryFilterRow(
                    selectedFilter = uiState.selectedFilter,
                    onFilterSelected = onFilterSelected
                )

                MaintenanceHistoryList(
                    history = uiState.filteredHistory,
                    hasAnyHistory = uiState.history.isNotEmpty(),
                    onEdit = onOpenEditDialog,
                    onDelete = onRequestDelete
                )
            }
        }
    }
}

@Composable
private fun CycleContextBanner(
    activeBatch: CompostBatch?,
    elapsedDays: Int,
    onOpenProgressTracker: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppCard(
        onClick = onOpenProgressTracker,
        modifier = modifier.fillMaxWidth(),
        containerColor = if (activeBatch != null) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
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
            AppIcon(
                imageVector = if (activeBatch != null) AppIcons.TrendingUp else AppIcons.Info,
                contentDescription = null,
                tint = if (activeBatch != null) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.xxs)
            ) {
                if (activeBatch != null) {
                    Text(
                        text = stringResource(R.string.maintenance_active_cycle_label, activeBatch.binName),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = stringResource(
                            R.string.maintenance_active_cycle_meta,
                            activeBatch.currentStage.displayName,
                            elapsedDays
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                } else {
                    Text(
                        text = stringResource(R.string.maintenance_no_cycle_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(R.string.maintenance_no_cycle_body),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = stringResource(R.string.maintenance_open_tracker),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun MaintenanceProgressCard(
    completed: Int,
    total: Int,
    progress: Float,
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
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.maintenance_progress_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { heading() }
                )
                Text(
                    text = "$completed / $total",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
            AppLinearProgressIndicator(
                progress = progress,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = stringResource(R.string.maintenance_progress_summary, completed, total),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MoistureGuidanceCard(modifier: Modifier = Modifier) {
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
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        AppIcon(
                            imageVector = AppIcons.WaterDrop,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.maintenance_moisture_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = stringResource(R.string.maintenance_moisture_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            MoistureBalanceIllustration(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.maintenance_moisture_dry),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = stringResource(R.string.maintenance_moisture_ideal),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.maintenance_moisture_wet),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Text(
                text = stringResource(R.string.maintenance_moisture_sponge_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(Spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(Spacing.xxs)
                ) {
                    Text(
                        text = stringResource(R.string.maintenance_moisture_excess_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Text(
                        text = stringResource(R.string.maintenance_moisture_excess_body),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(Spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                ) {
                    Text(
                        text = stringResource(R.string.maintenance_moisture_adjust_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = stringResource(R.string.maintenance_moisture_fix_wet),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = stringResource(R.string.maintenance_moisture_fix_dry),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun MoistureBalanceIllustration(modifier: Modifier = Modifier) {
    val dryColor = MaterialTheme.colorScheme.secondaryContainer
    val idealColor = MaterialTheme.colorScheme.primary
    val wetColor = MaterialTheme.colorScheme.errorContainer
    val indicatorColor = MaterialTheme.colorScheme.onPrimary
    val outline = MaterialTheme.colorScheme.tertiary

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val barH = h * 0.42f
        val barY = (h - barH) / 2f
        val gap = 4.dp.toPx()
        val segW = (w - gap * 2f) / 3f
        val radius = CornerRadius(barH / 2f, barH / 2f)

        drawRoundRect(
            color = dryColor,
            topLeft = Offset(0f, barY),
            size = Size(segW, barH),
            cornerRadius = radius
        )
        drawRoundRect(
            color = idealColor,
            topLeft = Offset(segW + gap, barY),
            size = Size(segW, barH),
            cornerRadius = radius
        )
        drawRoundRect(
            color = wetColor,
            topLeft = Offset((segW + gap) * 2f, barY),
            size = Size(segW, barH),
            cornerRadius = radius
        )

        // Centered target marker inside the ideal wrung-out-sponge zone
        val cx = w / 2f
        drawCircle(color = outline, radius = h * 0.27f, center = Offset(cx, h / 2f))
        drawCircle(color = indicatorColor, radius = h * 0.16f, center = Offset(cx, h / 2f))
        drawLine(
            color = idealColor,
            start = Offset(cx, h * 0.08f),
            end = Offset(cx, h * 0.22f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun MaintenanceItemCard(
    item: MaintenanceCheckStatus,
    isSaving: Boolean,
    onQuickComplete: () -> Unit,
    onOpenLog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val latest = item.latestEntry
    val statusColor = when (latest?.status) {
        CompostActivityStatus.COMPLETED -> MaterialTheme.colorScheme.primaryContainer
        CompostActivityStatus.SKIPPED -> MaterialTheme.colorScheme.tertiaryContainer
        CompostActivityStatus.PLANNED -> MaterialTheme.colorScheme.secondaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val statusTextColor = when (latest?.status) {
        CompostActivityStatus.COMPLETED -> MaterialTheme.colorScheme.onPrimaryContainer
        CompostActivityStatus.SKIPPED -> MaterialTheme.colorScheme.onTertiaryContainer
        CompostActivityStatus.PLANNED -> MaterialTheme.colorScheme.onSecondaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    AppCard(
        modifier = modifier.fillMaxWidth(),
        border = if (item.isCompleted) {
            BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                Surface(
                    shape = CircleShape,
                    color = statusColor,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        AppIcon(
                            imageVector = item.definition.type.icon(),
                            contentDescription = null,
                            tint = statusTextColor
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(Spacing.xxs)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                    ) {
                        Text(
                            text = item.definition.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = CircleShape,
                            color = statusColor,
                            contentColor = statusTextColor
                        ) {
                            Text(
                                text = latest?.status?.displayName ?: "Pending",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = Spacing.sm, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = item.definition.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = item.definition.guidance,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (latest != null) {
                Text(
                    text = stringResource(R.string.maintenance_last_logged, DateUtils.formatDate(latest.dateMillis)) +
                        if (latest.notes.isNotBlank()) " · ${latest.notes}" else "",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                Text(
                    text = stringResource(R.string.maintenance_not_logged),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!item.isCompleted) {
                    AppTextButton(
                        text = "Mark done today",
                        onClick = onQuickComplete,
                        enabled = !isSaving
                    )
                }
                AppTextButton(
                    text = stringResource(
                        if (latest == null) {
                            R.string.maintenance_log_button
                        } else {
                            R.string.maintenance_update_button
                        }
                    ),
                    onClick = onOpenLog,
                    enabled = !isSaving
                )
            }
        }
    }
}

@Composable
private fun MaintenanceHistoryFilterRow(
    selectedFilter: MaintenanceItemType?,
    onFilterSelected: (MaintenanceItemType?) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
    ) {
        FilterChip(
            selected = selectedFilter == null,
            onClick = { onFilterSelected(null) },
            label = { Text(text = stringResource(R.string.maintenance_filter_all)) }
        )
        MaintenanceItemType.entries.forEach { type ->
            FilterChip(
                selected = selectedFilter == type,
                onClick = { onFilterSelected(type) },
                label = {
                    Text(
                        text = type.shortLabel(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            )
        }
    }
}

@Composable
private fun MaintenanceHistoryList(
    history: List<CompostActivity>,
    hasAnyHistory: Boolean,
    onEdit: (CompostActivity) -> Unit,
    onDelete: (CompostActivity) -> Unit,
    modifier: Modifier = Modifier
) {
    when {
        !hasAnyHistory -> EmptyStateCard(message = stringResource(R.string.maintenance_no_history))
        history.isEmpty() -> EmptyStateCard(message = stringResource(R.string.maintenance_no_filter_matches))
        else -> {
            AppCard(modifier = modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    history.forEachIndexed { index, entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = Spacing.md, vertical = Spacing.sm),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(Spacing.xxs)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                                ) {
                                    Text(
                                        text = entry.category.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Text(
                                            text = entry.status.displayName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = DateUtils.formatDate(entry.dateMillis),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (entry.notes.isNotBlank()) {
                                    Text(
                                        text = entry.notes,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            AppIconButton(
                                icon = AppIcons.Edit,
                                contentDescription = stringResource(R.string.maintenance_edit_desc),
                                onClick = { onEdit(entry) }
                            )
                            AppIconButton(
                                icon = AppIcons.Delete,
                                contentDescription = stringResource(R.string.maintenance_delete_desc),
                                onClick = { onDelete(entry) },
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                        if (index < history.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MaintenanceLogDialog(
    definition: MaintenanceChecklistDefinition,
    isEdit: Boolean,
    selectedStatus: CompostActivityStatus,
    selectedDateMillis: Long,
    minDateMillis: Long?,
    notes: String,
    dateError: String?,
    isSaving: Boolean,
    onStatusSelected: (CompostActivityStatus) -> Unit,
    onDateSelected: (Long) -> Unit,
    onNotesChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val todayUtcMillis = DateUtils.localStartOfDayToPickerUtcMillis(
            DateUtils.startOfDayMillis(LocalDate.now())
        )
        val minUtcMillis = minDateMillis?.let { DateUtils.localStartOfDayToPickerUtcMillis(it) }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateUtils.localStartOfDayToPickerUtcMillis(selectedDateMillis),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    val notBeforeMin = minUtcMillis == null || utcTimeMillis >= minUtcMillis
                    val notFuture = selectedStatus != CompostActivityStatus.COMPLETED || utcTimeMillis <= todayUtcMillis
                    return notBeforeMin && notFuture
                }
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                AppTextButton(
                    text = stringResource(R.string.select_date),
                    onClick = {
                        datePickerState.selectedDateMillis?.let { utc ->
                            onDateSelected(DateUtils.pickerUtcMillisToLocalStartOfDay(utc))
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
            DatePicker(state = datePickerState, showModeToggle = false)
        }
    }

    val statusOptions = listOf(
        CompostActivityStatus.COMPLETED,
        CompostActivityStatus.PLANNED,
        CompostActivityStatus.SKIPPED
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(
                    if (isEdit) R.string.maintenance_dialog_edit_title else R.string.maintenance_dialog_log_title,
                    definition.title
                )
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Text(
                    text = stringResource(R.string.maintenance_dialog_status_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                ) {
                    statusOptions.forEach { status ->
                        FilterChip(
                            selected = selectedStatus == status,
                            onClick = { onStatusSelected(status) },
                            label = { Text(text = status.displayName) }
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.maintenance_dialog_date_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                AppCard(onClick = { showDatePicker = true }) {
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
                        Text(
                            text = DateUtils.formatDate(selectedDateMillis),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = stringResource(R.string.waste_pick_date),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                dateError?.let { error ->
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                AppTextField(
                    value = notes,
                    onValueChange = onNotesChange,
                    label = stringResource(R.string.maintenance_dialog_notes_label),
                    placeholder = stringResource(R.string.maintenance_dialog_notes_placeholder)
                )
            }
        },
        confirmButton = {
            AppTextButton(
                text = stringResource(R.string.maintenance_dialog_save),
                onClick = onSave,
                enabled = !isSaving
            )
        },
        dismissButton = {
            AppTextButton(
                text = stringResource(R.string.cancel),
                onClick = onDismiss
            )
        }
    )
}

/**
 * Shared entry card rendered inside CompostProgressScreen linking to the Maintenance Checklist.
 */
@Composable
fun MaintenanceChecklistEntryCard(
    completedCount: Int,
    totalCount: Int,
    onOpenMaintenance: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppCard(
        onClick = onOpenMaintenance,
        modifier = modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
        border = null,
        elevation = 0.dp
    ) {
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
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        AppIcon(
                            imageVector = AppIcons.Checklist,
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
                        text = stringResource(R.string.maintenance_entry_card_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = stringResource(
                            R.string.maintenance_entry_card_progress,
                            completedCount,
                            totalCount
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                AppIcon(
                    imageVector = AppIcons.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Text(
                text = stringResource(R.string.maintenance_entry_card_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            AppLinearProgressIndicator(
                progress = if (totalCount == 0) 0f else completedCount.toFloat() / totalCount,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

private fun MaintenanceItemType.icon(): ImageVector = when (this) {
    MaintenanceItemType.MOISTURE -> AppIcons.WaterDrop
    MaintenanceItemType.AIRFLOW -> AppIcons.Air
    MaintenanceItemType.TURNING -> AppIcons.Refresh
    MaintenanceItemType.ADD_BROWNS -> AppIcons.Yard
    MaintenanceItemType.ODOURS -> AppIcons.Warning
    MaintenanceItemType.PESTS -> AppIcons.BugReport
    MaintenanceItemType.DECOMPOSITION -> AppIcons.Compost
    MaintenanceItemType.MATURITY -> AppIcons.CheckCircle
}

private fun MaintenanceItemType.shortLabel(): String = when (this) {
    MaintenanceItemType.MOISTURE -> "Moisture"
    MaintenanceItemType.AIRFLOW -> "Airflow"
    MaintenanceItemType.TURNING -> "Turning"
    MaintenanceItemType.ADD_BROWNS -> "Browns"
    MaintenanceItemType.ODOURS -> "Odours"
    MaintenanceItemType.PESTS -> "Pests"
    MaintenanceItemType.DECOMPOSITION -> "Breakdown"
    MaintenanceItemType.MATURITY -> "Maturity"
}

@Preview(showBackground = true)
@Composable
private fun MaintenanceChecklistScreenPreview() {
    val defs = GetMaintenanceChecklistUseCase()()
    val snackbar = remember { SnackbarHostState() }
    val sampleEntry = CompostActivity(
        id = 1L,
        batchId = 1L,
        category = MaintenanceItemType.MOISTURE.activityCategory,
        dateMillis = 1_700_000_000_000L,
        notes = "Squeeze test felt damp like a wrung-out sponge.",
        status = CompostActivityStatus.COMPLETED
    )
    HomeManagementTheme(darkTheme = false, dynamicColor = false) {
        MaintenanceChecklistScreen(
            uiState = MaintenanceChecklistUiState(
                isLoading = false,
                activeBatch = CompostBatch(
                    id = 1L,
                    binName = "Balcony bin",
                    binType = CompostBinType.OUTDOOR_BIN,
                    status = CompostBatchStatus.ACTIVE,
                    currentStage = CompostCycleStage.ACTIVE_DECOMPOSITION
                ),
                elapsedDays = 18,
                items = defs.map {
                    MaintenanceCheckStatus(
                        definition = it,
                        latestEntry = if (it.type == MaintenanceItemType.MOISTURE) sampleEntry else null,
                        totalEntries = if (it.type == MaintenanceItemType.MOISTURE) 1 else 0
                    )
                },
                history = listOf(sampleEntry)
            ),
            onOpenProgressTracker = {},
            onFilterSelected = {},
            onOpenLogDialog = {},
            onOpenEditDialog = {},
            onDismissDialog = {},
            onDialogStatusSelected = {},
            onDialogDateSelected = {},
            onDialogNotesChange = {},
            onSaveDialog = {},
            onQuickComplete = {},
            onRequestDelete = {},
            onDismissDelete = {},
            onConfirmDelete = {},
            snackbarHostState = snackbar,
            onMessageShown = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MaintenanceChecklistScreenDarkPreview() {
    val defs = GetMaintenanceChecklistUseCase()()
    val snackbar = remember { SnackbarHostState() }
    HomeManagementTheme(darkTheme = true, dynamicColor = false) {
        MaintenanceChecklistScreen(
            uiState = MaintenanceChecklistUiState(
                isLoading = false,
                items = defs.map { MaintenanceCheckStatus(definition = it) }
            ),
            onOpenProgressTracker = {},
            onFilterSelected = {},
            onOpenLogDialog = {},
            onOpenEditDialog = {},
            onDismissDialog = {},
            onDialogStatusSelected = {},
            onDialogDateSelected = {},
            onDialogNotesChange = {},
            onSaveDialog = {},
            onQuickComplete = {},
            onRequestDelete = {},
            onDismissDelete = {},
            onConfirmDelete = {},
            snackbarHostState = snackbar,
            onMessageShown = {}
        )
    }
}
