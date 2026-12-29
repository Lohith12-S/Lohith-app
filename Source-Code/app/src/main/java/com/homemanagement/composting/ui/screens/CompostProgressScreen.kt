package com.homemanagement.composting.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.homemanagement.composting.R
import com.homemanagement.composting.model.CompostActivity
import com.homemanagement.composting.model.CompostActivityCategory
import com.homemanagement.composting.model.CompostBatch
import com.homemanagement.composting.model.CompostBatchStatus
import com.homemanagement.composting.model.CompostBinType
import com.homemanagement.composting.model.CompostCycleStage
import com.homemanagement.composting.model.CompostOverview
import com.homemanagement.composting.ui.components.EmptyStateCard
import com.homemanagement.composting.ui.components.MetricText
import com.homemanagement.composting.ui.components.buttons.AppTextButton
import com.homemanagement.composting.ui.components.buttons.PrimaryButton
import com.homemanagement.composting.ui.components.buttons.SecondaryButton
import com.homemanagement.composting.ui.components.cards.AppCard
import com.homemanagement.composting.ui.components.icons.AppIcon
import com.homemanagement.composting.ui.components.icons.AppIcons
import com.homemanagement.composting.ui.components.inputs.AppTextField
import com.homemanagement.composting.ui.components.layout.ResponsiveContent
import com.homemanagement.composting.ui.components.progress.AppCircularProgressIndicator
import com.homemanagement.composting.ui.theme.ComponentSizes
import com.homemanagement.composting.ui.theme.HomeManagementTheme
import com.homemanagement.composting.ui.theme.Spacing
import com.homemanagement.composting.utils.DateUtils
import com.homemanagement.composting.utils.NumberUtils
import com.homemanagement.composting.viewmodel.CompostProgressUiState
import java.time.LocalDate
import kotlin.math.roundToInt

/**
 * Room-persisted Composting Progress Tracker supporting starting cycles,
 * updating the four lifecycle stages, recording turning dates, viewing
 * activity history, inspecting maturity guidance, and resetting with confirmation.
 * Never declares compost ready based solely on elapsed days.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompostProgressScreen(
    uiState: CompostProgressUiState,
    onNavigateToSetup: () -> Unit,
    onOpenStartCycle: () -> Unit = {},
    onDismissStartCycle: () -> Unit = {},
    onNewCycleNameChange: (String) -> Unit = {},
    onNewCycleBinTypeSelected: (CompostBinType) -> Unit = {},
    onNewCycleCapacityChange: (String) -> Unit = {},
    onNewCycleStartDateSelected: (Long) -> Unit = {},
    onConfirmStartCycle: () -> Unit = {},
    onStageSelected: (CompostCycleStage) -> Unit = {},
    onToggleReadinessSign: (String) -> Unit = {},
    onDismissReadyConfirm: () -> Unit = {},
    onConfirmReadyForUse: () -> Unit = {},
    onOpenTurningDialog: () -> Unit = {},
    onDismissTurningDialog: () -> Unit = {},
    onTurningDateSelected: (Long) -> Unit = {},
    onTurningNotesChange: (String) -> Unit = {},
    onConfirmRecordTurning: () -> Unit = {},
    onRequestResetCycle: () -> Unit = {},
    onDismissResetCycle: () -> Unit = {},
    onConfirmResetCycle: () -> Unit = {},
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onMessageShown: () -> Unit = {},
    maintenanceCompletedCount: Int = 0,
    maintenanceTotalCount: Int = 8,
    onOpenMaintenance: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    LaunchedEffect(uiState.message) {
        val message = uiState.message
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onMessageShown()
        }
    }

    if (uiState.showStartCycleDialog) {
        StartCycleDialog(
            uiState = uiState,
            onNameChange = onNewCycleNameChange,
            onBinTypeSelected = onNewCycleBinTypeSelected,
            onCapacityChange = onNewCycleCapacityChange,
            onStartDateSelected = onNewCycleStartDateSelected,
            onConfirm = onConfirmStartCycle,
            onDismiss = onDismissStartCycle
        )
    }

    if (uiState.showTurningDialog) {
        RecordTurningDialog(
            selectedDateMillis = uiState.turningDateMillis,
            minDateMillis = uiState.overview.activeBatch?.startDateMillis ?: 0L,
            notes = uiState.turningNotes,
            dateError = uiState.turningDateError,
            isSaving = uiState.isSaving,
            onDateSelected = onTurningDateSelected,
            onNotesChange = onTurningNotesChange,
            onConfirm = onConfirmRecordTurning,
            onDismiss = onDismissTurningDialog
        )
    }

    if (uiState.showReadyConfirmDialog) {
        ConfirmReadinessDialog(
            checkedSigns = uiState.checkedReadinessSigns,
            canConfirm = uiState.canConfirmReady,
            onToggleSign = onToggleReadinessSign,
            onConfirm = onConfirmReadyForUse,
            onDismiss = onDismissReadyConfirm
        )
    }

    if (uiState.showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = onDismissResetCycle,
            title = { Text(text = stringResource(R.string.progress_reset_dialog_title)) },
            text = {
                Text(
                    text = stringResource(
                        R.string.progress_reset_dialog_message,
                        uiState.overview.activeBatch?.binName.orEmpty()
                    )
                )
            },
            confirmButton = {
                AppTextButton(
                    text = stringResource(R.string.progress_reset_confirm),
                    onClick = onConfirmResetCycle
                )
            },
            dismissButton = {
                AppTextButton(
                    text = stringResource(R.string.cancel),
                    onClick = onDismissResetCycle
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
                text = stringResource(R.string.progress_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = stringResource(R.string.progress_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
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

                else -> {
                    val overview = uiState.overview
                    val activeBatch = overview.activeBatch
                    if (activeBatch == null) {
                        NoActiveCycleCard(
                            onStartCycle = onOpenStartCycle,
                            onNavigateToSetup = onNavigateToSetup
                        )
                        MaintenanceChecklistEntryCard(
                            completedCount = maintenanceCompletedCount,
                            totalCount = maintenanceTotalCount,
                            onOpenMaintenance = onOpenMaintenance
                        )
                    } else {
                        ActiveCycleProgressCard(
                            batch = activeBatch,
                            stage = uiState.activeCycleStage,
                            stageProgress = uiState.stageProgress,
                            elapsedDays = overview.elapsedDays,
                            daysSinceLastTurn = uiState.daysSinceLastTurn,
                            onOpenTurning = onOpenTurningDialog,
                            onRequestReset = onRequestResetCycle,
                            onNavigateToSetup = onNavigateToSetup
                        )

                        ExpectedMaturityCard(
                            stage = uiState.activeCycleStage,
                            elapsedDays = overview.elapsedDays,
                            daysSinceLastTurn = uiState.daysSinceLastTurn
                        )

                        MaintenanceChecklistEntryCard(
                            completedCount = maintenanceCompletedCount,
                            totalCount = maintenanceTotalCount,
                            onOpenMaintenance = onOpenMaintenance
                        )

                        CycleStageSelectorCard(
                            currentStage = uiState.activeCycleStage,
                            isSaving = uiState.isSaving,
                            onStageSelected = onStageSelected
                        )

                        ActivityHistorySection(activities = uiState.activities)
                    }

                    HistorySection(completedBatches = overview.completedBatches)
                }
            }
        }
    }
}

@Composable
private fun NoActiveCycleCard(
    onStartCycle: () -> Unit,
    onNavigateToSetup: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            AppIcon(
                imageVector = AppIcons.Yard,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                size = 40.dp
            )
            Text(
                text = stringResource(R.string.progress_no_active_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = stringResource(R.string.progress_no_active_message),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            PrimaryButton(
                text = stringResource(R.string.progress_start_cycle),
                onClick = onStartCycle,
                modifier = Modifier.fillMaxWidth(),
                icon = AppIcons.Add
            )
            SecondaryButton(
                text = stringResource(R.string.progress_manage_setup),
                onClick = onNavigateToSetup,
                modifier = Modifier.fillMaxWidth(),
                icon = AppIcons.Yard
            )
        }
    }
}

@Composable
private fun ActiveCycleProgressCard(
    batch: CompostBatch,
    stage: CompostCycleStage,
    stageProgress: Float,
    elapsedDays: Int,
    daysSinceLastTurn: Int?,
    onOpenTurning: () -> Unit,
    onRequestReset: () -> Unit,
    onNavigateToSetup: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lastTurnText = when {
        batch.lastTurnedDateMillis == null -> stringResource(R.string.progress_not_turned_yet)
        daysSinceLastTurn == 0 -> "${DateUtils.formatDate(batch.lastTurnedDateMillis)} (${stringResource(R.string.progress_turned_today)})"
        daysSinceLastTurn != null -> "${DateUtils.formatDate(batch.lastTurnedDateMillis)} (${pluralStringResource(R.plurals.progress_days_ago, daysSinceLastTurn, daysSinceLastTurn)})"
        else -> DateUtils.formatDate(batch.lastTurnedDateMillis)
    }

    AppCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(Spacing.xxs)
                ) {
                    Text(
                        text = batch.binName,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = "${batch.binType.displayName} • ${NumberUtils.formatWeightKg(batch.capacityKg)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = if (stage == CompostCycleStage.READY_FOR_USE) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    contentColor = if (stage == CompostCycleStage.READY_FOR_USE) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    }
                ) {
                    Text(
                        text = stringResource(stage.labelRes()),
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = Spacing.sm, vertical = 4.dp)
                    )
                }
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(148.dp)
            ) {
                AppCircularProgressIndicator(
                    progress = stageProgress,
                    size = 148.dp,
                    strokeWidth = 12.dp
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${(stageProgress * 100f).roundToInt()}%",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.progress_complete_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                MetricText(
                    label = stringResource(R.string.progress_start_date_label),
                    value = DateUtils.formatDate(batch.startDateMillis),
                    modifier = Modifier.weight(1f)
                )
                MetricText(
                    label = stringResource(R.string.progress_elapsed_label),
                    value = pluralStringResource(
                        R.plurals.days_count,
                        elapsedDays,
                        elapsedDays
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                MetricText(
                    label = stringResource(R.string.progress_stage_label),
                    value = stringResource(stage.labelRes()),
                    modifier = Modifier.weight(1f)
                )
                MetricText(
                    label = stringResource(R.string.progress_last_turned_label),
                    value = lastTurnText,
                    modifier = Modifier.weight(1f)
                )
            }

            PrimaryButton(
                text = stringResource(R.string.progress_record_turning),
                onClick = onOpenTurning,
                modifier = Modifier.fillMaxWidth(),
                icon = AppIcons.Refresh
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppTextButton(
                    text = stringResource(R.string.progress_manage_setup),
                    onClick = onNavigateToSetup
                )
                AppTextButton(
                    text = stringResource(R.string.progress_reset_cycle),
                    onClick = onRequestReset
                )
            }
        }
    }
}

@Composable
private fun ExpectedMaturityCard(
    stage: CompostCycleStage,
    elapsedDays: Int,
    daysSinceLastTurn: Int?,
    modifier: Modifier = Modifier
) {
    AppCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
            ) {
                AppIcon(
                    imageVector = AppIcons.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    size = ComponentSizes.iconSmall
                )
                Text(
                    text = stringResource(R.string.progress_maturity_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
            Text(
                text = stringResource(stage.guidanceRes()),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
            if (stage != CompostCycleStage.READY_FOR_USE && elapsedDays >= 60) {
                Text(
                    text = stringResource(R.string.progress_maturity_inspect_reminder, elapsedDays),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
            if (daysSinceLastTurn == null) {
                Text(
                    text = stringResource(R.string.progress_never_turned_tip),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            } else if (daysSinceLastTurn >= 7 && stage != CompostCycleStage.READY_FOR_USE) {
                Text(
                    text = stringResource(R.string.progress_turn_reminder, daysSinceLastTurn),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }
    }
}

@Composable
private fun CycleStageSelectorCard(
    currentStage: CompostCycleStage,
    isSaving: Boolean,
    onStageSelected: (CompostCycleStage) -> Unit,
    modifier: Modifier = Modifier
) {
    AppCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            Text(
                text = stringResource(R.string.progress_stage_timeline_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = stringResource(R.string.progress_stage_timeline_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            CompostCycleStage.entries.forEach { stage ->
                val isCompleted = stage.stepIndex < currentStage.stepIndex
                val isCurrent = stage == currentStage

                Surface(
                    onClick = { if (!isSaving) onStageSelected(stage) },
                    shape = MaterialTheme.shapes.medium,
                    color = if (isCurrent) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    border = if (isCurrent) {
                        BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                    } else {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Spacing.sm),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(24.dp)
                        ) {
                            when {
                                isCompleted || (isCurrent && stage == CompostCycleStage.READY_FOR_USE) -> {
                                    AppIcon(
                                        imageVector = AppIcons.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }

                                isCurrent -> {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    ) {}
                                }

                                else -> {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.outlineVariant,
                                        modifier = Modifier.size(14.dp)
                                    ) {}
                                }
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(Spacing.xxs)
                        ) {
                            Text(
                                text = stringResource(stage.labelRes()),
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isCompleted || isCurrent) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                            Text(
                                text = stringResource(stage.descriptionRes()),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivityHistorySection(
    activities: List<CompostActivity>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        Text(
            text = stringResource(R.string.progress_activity_history_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier
                .padding(top = Spacing.xs)
                .semantics { heading() }
        )
        if (activities.isEmpty()) {
            EmptyStateCard(message = stringResource(R.string.progress_no_activities))
        } else {
            AppCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    activities.forEachIndexed { index, activity ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(Spacing.md),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    AppIcon(
                                        imageVector = activity.category.icon(),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        size = ComponentSizes.iconSmall
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(Spacing.xxs)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = activity.category.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = DateUtils.formatDate(activity.dateMillis),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (activity.notes.isNotBlank()) {
                                    Text(
                                        text = activity.notes,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        if (index < activities.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistorySection(
    completedBatches: List<CompostBatch>
) {
    Text(
        text = stringResource(R.string.progress_history_title),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier
            .padding(top = Spacing.sm)
            .semantics { heading() }
    )
    if (completedBatches.isEmpty()) {
        EmptyStateCard(message = stringResource(R.string.progress_no_history))
    } else {
        completedBatches.forEach { batch ->
            AppCard(modifier = Modifier.fillMaxWidth()) {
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
                                R.string.progress_completed_on,
                                DateUtils.formatDate(
                                    batch.completedDateMillis ?: batch.createdAtMillis
                                )
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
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
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StartCycleDialog(
    uiState: CompostProgressUiState,
    onNameChange: (String) -> Unit,
    onBinTypeSelected: (CompostBinType) -> Unit,
    onCapacityChange: (String) -> Unit,
    onStartDateSelected: (Long) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var binExpanded by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val todayUtcMillis = DateUtils.localStartOfDayToPickerUtcMillis(
            DateUtils.startOfDayMillis(LocalDate.now())
        )
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateUtils.localStartOfDayToPickerUtcMillis(
                uiState.newCycleStartDateMillis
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
                        datePickerState.selectedDateMillis?.let { utc ->
                            onStartDateSelected(DateUtils.pickerUtcMillisToLocalStartOfDay(utc))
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

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.progress_start_cycle_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                AppTextField(
                    value = uiState.newCycleName,
                    onValueChange = onNameChange,
                    label = stringResource(R.string.progress_cycle_name_label),
                    placeholder = stringResource(R.string.progress_cycle_name_placeholder),
                    supportingText = uiState.newCycleNameError,
                    isError = uiState.newCycleNameError != null
                )
                ExposedDropdownMenuBox(
                    expanded = binExpanded,
                    onExpandedChange = { binExpanded = !binExpanded }
                ) {
                    OutlinedTextField(
                        value = uiState.newCycleBinType.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(text = stringResource(R.string.compost_bin_type_label)) },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = binExpanded)
                        },
                        shape = MaterialTheme.shapes.medium,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = binExpanded,
                        onDismissRequest = { binExpanded = false }
                    ) {
                        CompostBinType.entries.forEach { binType ->
                            DropdownMenuItem(
                                text = { Text(text = binType.displayName) },
                                onClick = {
                                    onBinTypeSelected(binType)
                                    binExpanded = false
                                }
                            )
                        }
                    }
                }
                AppTextField(
                    value = uiState.newCycleCapacity,
                    onValueChange = onCapacityChange,
                    label = stringResource(R.string.compost_capacity_label),
                    placeholder = stringResource(R.string.compost_capacity_placeholder),
                    supportingText = uiState.newCycleCapacityError,
                    isError = uiState.newCycleCapacityError != null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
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
                            text = DateUtils.formatDate(uiState.newCycleStartDateMillis),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = stringResource(R.string.compost_pick_date),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                uiState.newCycleDateError?.let { error ->
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            AppTextButton(
                text = stringResource(R.string.progress_start_cycle),
                onClick = onConfirm,
                enabled = !uiState.isSaving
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecordTurningDialog(
    selectedDateMillis: Long,
    minDateMillis: Long,
    notes: String,
    dateError: String?,
    isSaving: Boolean,
    onDateSelected: (Long) -> Unit,
    onNotesChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val todayUtcMillis = DateUtils.localStartOfDayToPickerUtcMillis(
            DateUtils.startOfDayMillis(LocalDate.now())
        )
        val minUtcMillis = DateUtils.localStartOfDayToPickerUtcMillis(minDateMillis)
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateUtils.localStartOfDayToPickerUtcMillis(selectedDateMillis),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis in minUtcMillis..todayUtcMillis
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

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.progress_turning_dialog_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Text(
                    text = stringResource(R.string.progress_turning_date_label),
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
                    label = stringResource(R.string.progress_turning_notes_label),
                    placeholder = stringResource(R.string.progress_turning_notes_placeholder)
                )
            }
        },
        confirmButton = {
            AppTextButton(
                text = stringResource(R.string.progress_save_turning),
                onClick = onConfirm,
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

@Composable
private fun ConfirmReadinessDialog(
    checkedSigns: Set<String>,
    canConfirm: Boolean,
    onToggleSign: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val signs = listOf(
        "dark_color" to R.string.progress_ready_sign_dark,
        "crumbly_texture" to R.string.progress_ready_sign_crumbly,
        "earthy_smell" to R.string.progress_ready_sign_earthy,
        "cool_and_broken_down" to R.string.progress_ready_sign_cool
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.progress_ready_dialog_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Text(
                    text = stringResource(R.string.progress_ready_dialog_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                signs.forEach { (id, labelRes) ->
                    val checked = id in checkedSigns
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.small)
                            .clickable(role = Role.Checkbox, onClick = { onToggleSign(id) })
                            .heightIn(min = ComponentSizes.minTouchTarget)
                            .padding(horizontal = Spacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                    ) {
                        Checkbox(checked = checked, onCheckedChange = null)
                        Text(
                            text = stringResource(labelRes),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        },
        confirmButton = {
            AppTextButton(
                text = stringResource(R.string.progress_ready_confirm),
                onClick = onConfirm,
                enabled = canConfirm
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

@StringRes
private fun CompostCycleStage.labelRes(): Int = when (this) {
    CompostCycleStage.PREPARATION -> R.string.progress_cycle_stage_prep
    CompostCycleStage.ACTIVE_DECOMPOSITION -> R.string.progress_cycle_stage_active
    CompostCycleStage.COMPOST_MATURATION -> R.string.progress_cycle_stage_maturation
    CompostCycleStage.READY_FOR_USE -> R.string.progress_cycle_stage_ready
}

@StringRes
private fun CompostCycleStage.descriptionRes(): Int = when (this) {
    CompostCycleStage.PREPARATION -> R.string.progress_cycle_stage_prep_desc
    CompostCycleStage.ACTIVE_DECOMPOSITION -> R.string.progress_cycle_stage_active_desc
    CompostCycleStage.COMPOST_MATURATION -> R.string.progress_cycle_stage_maturation_desc
    CompostCycleStage.READY_FOR_USE -> R.string.progress_cycle_stage_ready_desc
}

@StringRes
private fun CompostCycleStage.guidanceRes(): Int = when (this) {
    CompostCycleStage.PREPARATION -> R.string.progress_maturity_prep
    CompostCycleStage.ACTIVE_DECOMPOSITION -> R.string.progress_maturity_active
    CompostCycleStage.COMPOST_MATURATION -> R.string.progress_maturity_maturing
    CompostCycleStage.READY_FOR_USE -> R.string.progress_maturity_ready
}

private fun CompostActivityCategory.icon(): ImageVector = when (this) {
    CompostActivityCategory.STARTED_BATCH -> AppIcons.Add
    CompostActivityCategory.TURNED_PILE -> AppIcons.Refresh
    CompostActivityCategory.UPDATED_STAGE -> AppIcons.TrendingUp
    CompostActivityCategory.MOISTURIZED -> AppIcons.WaterDrop
    CompostActivityCategory.HARVESTED, CompostActivityCategory.COMPLETED_BATCH -> AppIcons.CheckCircle
    CompostActivityCategory.ADDED_WASTE -> AppIcons.Eco
    else -> AppIcons.Info
}

@Preview(showBackground = true)
@Composable
private fun CompostProgressScreenPreview() {
    HomeManagementTheme(darkTheme = false, dynamicColor = false) {
        CompostProgressScreen(
            uiState = CompostProgressUiState(
                isLoading = false,
                overview = CompostOverview(
                    activeBatch = CompostBatch(
                        id = 1L,
                        binName = "Balcony bin",
                        binType = CompostBinType.OUTDOOR_BIN,
                        startDateMillis = 1_700_000_000_000L,
                        capacityKg = 30.0,
                        status = CompostBatchStatus.ACTIVE,
                        currentStage = CompostCycleStage.ACTIVE_DECOMPOSITION,
                        lastTurnedDateMillis = 1_700_500_000_000L
                    ),
                    elapsedDays = 22
                ),
                activities = listOf(
                    CompostActivity(
                        id = 2L,
                        batchId = 1L,
                        category = CompostActivityCategory.TURNED_PILE,
                        dateMillis = 1_700_500_000_000L,
                        notes = "Turned pile and added dry leaves."
                    ),
                    CompostActivity(
                        id = 1L,
                        batchId = 1L,
                        category = CompostActivityCategory.STARTED_BATCH,
                        dateMillis = 1_700_000_000_000L,
                        notes = "Started cycle \"Balcony bin\" in Preparation stage."
                    )
                ),
                daysSinceLastTurn = 4
            ),
            onNavigateToSetup = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CompostProgressScreenDarkPreview() {
    HomeManagementTheme(darkTheme = true, dynamicColor = false) {
        CompostProgressScreen(
            uiState = CompostProgressUiState(
                isLoading = false,
                overview = CompostOverview(
                    activeBatch = CompostBatch(
                        id = 1L,
                        binName = "Terrace pot",
                        binType = CompostBinType.OUTDOOR_BIN,
                        startDateMillis = 1_700_000_000_000L,
                        capacityKg = 25.0,
                        status = CompostBatchStatus.ACTIVE,
                        currentStage = CompostCycleStage.COMPOST_MATURATION
                    ),
                    elapsedDays = 64
                ),
                daysSinceLastTurn = null
            ),
            onNavigateToSetup = {}
        )
    }
}
