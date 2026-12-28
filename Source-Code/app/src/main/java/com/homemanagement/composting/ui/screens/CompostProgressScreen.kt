package com.homemanagement.composting.ui.screens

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.homemanagement.composting.R
import com.homemanagement.composting.domain.CompostProgressCalculator
import com.homemanagement.composting.model.CompostBatch
import com.homemanagement.composting.model.CompostBatchStatus
import com.homemanagement.composting.model.CompostBinType
import com.homemanagement.composting.model.CompostOverview
import com.homemanagement.composting.model.CompostStage
import com.homemanagement.composting.ui.components.CompostStageBadge
import com.homemanagement.composting.ui.components.EmptyStateCard
import com.homemanagement.composting.ui.components.MetricText
import com.homemanagement.composting.ui.components.activeCompostStages
import com.homemanagement.composting.ui.components.buttons.SecondaryButton
import com.homemanagement.composting.ui.components.cards.AppCard
import com.homemanagement.composting.ui.components.descriptionRes
import com.homemanagement.composting.ui.components.icons.AppIcon
import com.homemanagement.composting.ui.components.icons.AppIcons
import com.homemanagement.composting.ui.components.labelRes
import com.homemanagement.composting.ui.components.layout.ResponsiveContent
import com.homemanagement.composting.ui.components.progress.AppCircularProgressIndicator
import com.homemanagement.composting.ui.theme.HomeManagementTheme
import com.homemanagement.composting.ui.theme.Spacing
import com.homemanagement.composting.utils.DateUtils
import com.homemanagement.composting.utils.NumberUtils
import com.homemanagement.composting.viewmodel.CompostProgressUiState
import kotlin.math.roundToInt

@Composable
fun CompostProgressScreen(
    uiState: CompostProgressUiState,
    onNavigateToSetup: () -> Unit,
    modifier: Modifier = Modifier
) {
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
                        NoActiveBatchCard(onNavigateToSetup = onNavigateToSetup)
                    } else {
                        ActiveBatchProgressCard(
                            batch = activeBatch,
                            overview = overview,
                            onNavigateToSetup = onNavigateToSetup
                        )
                        StageTimelineCard(currentStage = overview.stage)
                    }

                    HistorySection(completedBatches = overview.completedBatches)
                }
            }
        }
    }
}

@Composable
private fun NoActiveBatchCard(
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
private fun ActiveBatchProgressCard(
    batch: CompostBatch,
    overview: CompostOverview,
    onNavigateToSetup: () -> Unit,
    modifier: Modifier = Modifier
) {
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
                        text = "${batch.binType.displayName} • " + stringResource(
                            R.string.progress_batch_started,
                            DateUtils.formatDate(batch.startDateMillis)
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                CompostStageBadge(stage = overview.stage)
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(148.dp)
            ) {
                AppCircularProgressIndicator(
                    progress = overview.progress,
                    size = 148.dp,
                    strokeWidth = 12.dp
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${(overview.progress * 100f).roundToInt()}%",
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
                    label = stringResource(R.string.progress_stage_label),
                    value = stringResource(overview.stage.labelRes()),
                    modifier = Modifier.weight(1f)
                )
                MetricText(
                    label = stringResource(R.string.progress_elapsed_label),
                    value = pluralStringResource(
                        R.plurals.days_count,
                        overview.elapsedDays,
                        overview.elapsedDays
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = pluralStringResource(
                    R.plurals.progress_cycle_days,
                    CompostProgressCalculator.CYCLE_DAYS,
                    CompostProgressCalculator.CYCLE_DAYS
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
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
private fun StageTimelineCard(
    currentStage: CompostStage,
    modifier: Modifier = Modifier
) {
    val currentIndex = activeCompostStages.indexOf(currentStage)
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
            activeCompostStages.forEachIndexed { index, stage ->
                val isCompleted = index < currentIndex
                val isCurrent = index == currentIndex
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(24.dp)
                    ) {
                        when {
                            isCompleted -> {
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
                                    modifier = Modifier.size(12.dp)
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
                        if (isCurrent) {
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
                    ),
                    elapsedDays = 18,
                    stage = CompostStage.DECOMPOSING,
                    progress = 0.3f,
                    totalCompostedWeightKg = 4.2
                )
            ),
            onNavigateToSetup = {}
        )
    }
}
