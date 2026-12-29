package com.homemanagement.composting.ui.screens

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.homemanagement.composting.R
import com.homemanagement.composting.domain.ReductionDateFilter
import com.homemanagement.composting.domain.ReductionMetrics
import com.homemanagement.composting.domain.WasteReductionSummary
import com.homemanagement.composting.model.WasteType
import com.homemanagement.composting.model.WasteTypeBreakdown
import com.homemanagement.composting.ui.components.EmptyStateCard
import com.homemanagement.composting.ui.components.SummaryCard
import com.homemanagement.composting.ui.components.buttons.AppTextButton
import com.homemanagement.composting.ui.components.buttons.SecondaryButton
import com.homemanagement.composting.ui.components.cards.AppCard
import com.homemanagement.composting.ui.components.icons.AppIcon
import com.homemanagement.composting.ui.components.icons.AppIcons
import com.homemanagement.composting.ui.components.layout.ResponsiveContent
import com.homemanagement.composting.ui.components.progress.AppCircularProgressIndicator
import com.homemanagement.composting.ui.components.progress.AppLinearProgressIndicator
import com.homemanagement.composting.ui.theme.ComponentSizes
import com.homemanagement.composting.ui.theme.HomeManagementTheme
import com.homemanagement.composting.ui.theme.Spacing
import com.homemanagement.composting.utils.DateUtils
import com.homemanagement.composting.utils.NumberUtils
import com.homemanagement.composting.viewmodel.WasteReductionUiState
import java.time.LocalDate
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Room-backed Waste Reduction Calculator displaying daily, weekly, monthly and
 * total confirmed composted waste separately from unconfirmed waste, plus an
 * honest landfill reduction estimate only when a valid denominator exists.
 * Never invents carbon savings.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WasteReductionScreen(
    uiState: WasteReductionUiState,
    onFilterSelected: (ReductionDateFilter) -> Unit,
    onCustomStartDateSelected: (Long?) -> Unit,
    onCustomEndDateSelected: (Long?) -> Unit,
    onClearFilters: () -> Unit,
    onOpenWasteHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pickingStartDate by remember { mutableStateOf(false) }
    var pickingEndDate by remember { mutableStateOf(false) }

    if (pickingStartDate || pickingEndDate) {
        val isStart = pickingStartDate
        val initialMillis = if (isStart) uiState.customStartMillis else uiState.customEndMillis
        val todayUtcMillis = DateUtils.localStartOfDayToPickerUtcMillis(
            DateUtils.startOfDayMillis(LocalDate.now())
        )
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis?.let {
                DateUtils.localStartOfDayToPickerUtcMillis(it)
            },
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis <= todayUtcMillis
            }
        )
        DatePickerDialog(
            onDismissRequest = {
                pickingStartDate = false
                pickingEndDate = false
            },
            confirmButton = {
                AppTextButton(
                    text = stringResource(R.string.select_date),
                    onClick = {
                        val selected = datePickerState.selectedDateMillis?.let {
                            DateUtils.pickerUtcMillisToLocalStartOfDay(it)
                        }
                        if (isStart) onCustomStartDateSelected(selected) else onCustomEndDateSelected(selected)
                        pickingStartDate = false
                        pickingEndDate = false
                    }
                )
            },
            dismissButton = {
                AppTextButton(
                    text = stringResource(R.string.cancel),
                    onClick = {
                        pickingStartDate = false
                        pickingEndDate = false
                    }
                )
            }
        ) {
            DatePicker(state = datePickerState, showModeToggle = false)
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
                text = stringResource(R.string.reduction_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = stringResource(R.string.reduction_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            when {
                uiState.isLoading -> {
                    AppCircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                }

                uiState.errorMessage != null -> {
                    EmptyStateCard(message = uiState.errorMessage)
                }

                else -> {
                    val summary = uiState.summary

                    Text(
                        text = stringResource(R.string.reduction_periods_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = stringResource(R.string.reduction_periods_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    PeriodsGrid(summary = summary)

                    ReductionFilterSection(
                        selectedFilter = uiState.selectedFilter,
                        customStartMillis = uiState.customStartMillis,
                        customEndMillis = uiState.customEndMillis,
                        onFilterSelected = onFilterSelected,
                        onPickStart = { pickingStartDate = true },
                        onPickEnd = { pickingEndDate = true },
                        onClearFilters = onClearFilters
                    )

                    LandfillReductionEstimateCard(
                        metrics = summary.filtered,
                        hasValidDenominator = summary.hasValidDenominator
                    )

                    Text(
                        text = stringResource(R.string.reduction_breakdown_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.semantics { heading() }
                    )

                    if (summary.compostedBreakdown.isEmpty()) {
                        EmptyStateCard(message = stringResource(R.string.reduction_no_confirmed))
                    } else {
                        summary.compostedBreakdown.forEach { item ->
                            ConfirmedBreakdownCard(item = item)
                        }
                    }

                    TransparencyNoticeCard()

                    SecondaryButton(
                        text = stringResource(R.string.reduction_manage_history),
                        onClick = onOpenWasteHistory,
                        modifier = Modifier.fillMaxWidth(),
                        icon = AppIcons.History
                    )
                }
            }
        }
    }
}

@Composable
private fun PeriodsGrid(summary: WasteReductionSummary) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            SummaryCard(
                title = stringResource(R.string.reduction_daily),
                value = NumberUtils.formatWeightKg(summary.daily.compostedKg),
                icon = AppIcons.Eco,
                modifier = Modifier.weight(1f)
            )
            SummaryCard(
                title = stringResource(R.string.reduction_weekly),
                value = NumberUtils.formatWeightKg(summary.weekly.compostedKg),
                icon = AppIcons.CalendarMonth,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            SummaryCard(
                title = stringResource(R.string.reduction_monthly),
                value = NumberUtils.formatWeightKg(summary.monthly.compostedKg),
                icon = AppIcons.BarChart,
                modifier = Modifier.weight(1f)
            )
            SummaryCard(
                title = stringResource(R.string.reduction_total),
                value = NumberUtils.formatWeightKg(summary.total.compostedKg),
                icon = AppIcons.CheckCircle,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ReductionFilterSection(
    selectedFilter: ReductionDateFilter,
    customStartMillis: Long?,
    customEndMillis: Long?,
    onFilterSelected: (ReductionDateFilter) -> Unit,
    onPickStart: () -> Unit,
    onPickEnd: () -> Unit,
    onClearFilters: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.reduction_filter_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() }
            )
            if (selectedFilter != ReductionDateFilter.ALL_TIME) {
                AppTextButton(
                    text = stringResource(R.string.reduction_clear_filter),
                    onClick = onClearFilters
                )
            }
        }
        Text(
            text = stringResource(R.string.reduction_filter_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            ReductionDateFilter.entries.forEach { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { onFilterSelected(filter) },
                    label = { Text(text = filter.label) }
                )
            }
        }
        if (selectedFilter == ReductionDateFilter.CUSTOM) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                AppCard(onClick = onPickStart, modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(Spacing.sm)) {
                        Text(
                            text = stringResource(R.string.reduction_from_date),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = customStartMillis?.let { DateUtils.formatDate(it) }
                                ?: stringResource(R.string.reduction_any_date),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                AppCard(onClick = onPickEnd, modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(Spacing.sm)) {
                        Text(
                            text = stringResource(R.string.reduction_to_date),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = customEndMillis?.let { DateUtils.formatDate(it) }
                                ?: stringResource(R.string.reduction_any_date),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LandfillReductionEstimateCard(
    metrics: ReductionMetrics,
    hasValidDenominator: Boolean,
    modifier: Modifier = Modifier
) {
    val pct = metrics.landfillReductionPercent
    AppCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        border = null,
        elevation = 0.dp
    ) {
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
                    text = stringResource(R.string.reduction_estimate_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.semantics { heading() }
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Text(
                        text = stringResource(R.string.reduction_estimate_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = Spacing.sm, vertical = 2.dp)
                    )
                }
            }

            if (hasValidDenominator && pct != null) {
                Text(
                    text = "${String.format(Locale.getDefault(), "%.1f", pct)}%",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                AppLinearProgressIndicator(
                    progress = (pct / 100f).coerceIn(0f, 1f),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = stringResource(
                        R.string.reduction_denominator_formula,
                        NumberUtils.formatWeightKg(metrics.compostedKg),
                        NumberUtils.formatWeightKg(metrics.recordedTotalKg)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            } else {
                Text(
                    text = "—",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = stringResource(R.string.reduction_no_denominator),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f))

            MetricBreakdownRow(
                label = stringResource(R.string.reduction_confirmed_label),
                weightKg = metrics.compostedKg,
                count = metrics.compostedCount,
                emphasize = true
            )
            MetricBreakdownRow(
                label = stringResource(R.string.reduction_unconfirmed_label),
                weightKg = metrics.unconfirmedKg,
                count = metrics.unconfirmedCount
            )
            if (metrics.disposedCount > 0 || metrics.disposedKg > 0.0) {
                MetricBreakdownRow(
                    label = stringResource(R.string.reduction_disposed_label),
                    weightKg = metrics.disposedKg,
                    count = metrics.disposedCount
                )
            }
            MetricBreakdownRow(
                label = stringResource(R.string.reduction_recorded_total_label),
                weightKg = metrics.recordedTotalKg,
                count = metrics.totalCount
            )
        }
    }
}

@Composable
private fun MetricBreakdownRow(
    label: String,
    weightKg: Double,
    count: Int,
    emphasize: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (emphasize) FontWeight.SemiBold else FontWeight.Normal,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = pluralStringResource(R.plurals.reduction_entry_count, count, count),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
            )
        }
        Text(
            text = NumberUtils.formatWeightKg(weightKg),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = if (emphasize) FontWeight.Bold else FontWeight.Medium,
            color = if (emphasize) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onPrimaryContainer
            }
        )
    }
}

@Composable
private fun ConfirmedBreakdownCard(
    item: WasteTypeBreakdown,
    modifier: Modifier = Modifier
) {
    AppCard(modifier = modifier.fillMaxWidth()) {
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
                AppIcon(
                    imageVector = AppIcons.Compost,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = item.wasteType.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = NumberUtils.formatWeightKg(item.totalWeightKg),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            AppLinearProgressIndicator(progress = item.shareOfTotal)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.report_entry_count, item.entryCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(
                        R.string.report_share_percent,
                        (item.shareOfTotal * 100f).roundToInt()
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun TransparencyNoticeCard(modifier: Modifier = Modifier) {
    AppCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
        border = null,
        elevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            verticalAlignment = Alignment.Top
        ) {
            AppIcon(
                imageVector = AppIcons.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                size = ComponentSizes.iconMedium,
                modifier = Modifier.padding(top = 2.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.xxs)
            ) {
                Text(
                    text = stringResource(R.string.reduction_transparency_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    text = stringResource(R.string.reduction_transparency_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }
    }
}

/**
 * Reusable live summary banner rendered inside ReportsScreen linking to the calculator.
 */
@Composable
fun WasteReductionEntryCard(
    totalMetrics: ReductionMetrics,
    onOpenCalculator: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pct = totalMetrics.landfillReductionPercent
    AppCard(
        onClick = onOpenCalculator,
        modifier = modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.primaryContainer,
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
                            imageVector = AppIcons.Recycling,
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
                        text = stringResource(R.string.reduction_entry_card_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = if (pct != null) {
                            stringResource(
                                R.string.reduction_entry_card_pct,
                                String.format(Locale.getDefault(), "%.1f", pct)
                            )
                        } else {
                            stringResource(R.string.reduction_entry_card_no_pct)
                        },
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
                text = stringResource(
                    R.string.reduction_entry_card_metric,
                    NumberUtils.formatWeightKg(totalMetrics.compostedKg),
                    NumberUtils.formatWeightKg(totalMetrics.unconfirmedKg)
                ),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = stringResource(R.string.reduction_entry_card_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun WasteReductionScreenPreview() {
    val sample = ReductionMetrics(
        compostedKg = 3.5,
        compostedCount = 3,
        unconfirmedKg = 1.5,
        unconfirmedCount = 2,
        recordedTotalKg = 5.0,
        totalCount = 5
    )
    HomeManagementTheme(darkTheme = false, dynamicColor = false) {
        WasteReductionScreen(
            uiState = WasteReductionUiState(
                isLoading = false,
                summary = WasteReductionSummary(
                    daily = ReductionMetrics(compostedKg = 0.5, compostedCount = 1, recordedTotalKg = 0.5, totalCount = 1),
                    weekly = ReductionMetrics(compostedKg = 2.0, compostedCount = 2, recordedTotalKg = 3.0, totalCount = 3),
                    monthly = sample,
                    total = sample,
                    filtered = sample,
                    compostedBreakdown = listOf(
                        WasteTypeBreakdown(WasteType.VEGETABLE_SCRAPS, 2.5, 2, 0.71f),
                        WasteTypeBreakdown(WasteType.COFFEE_GROUNDS, 1.0, 1, 0.29f)
                    ),
                    hasValidDenominator = true
                )
            ),
            onFilterSelected = {},
            onCustomStartDateSelected = {},
            onCustomEndDateSelected = {},
            onClearFilters = {},
            onOpenWasteHistory = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun WasteReductionScreenDarkPreview() {
    HomeManagementTheme(darkTheme = true, dynamicColor = false) {
        WasteReductionScreen(
            uiState = WasteReductionUiState(
                isLoading = false,
                summary = WasteReductionSummary(hasValidDenominator = false)
            ),
            onFilterSelected = {},
            onCustomStartDateSelected = {},
            onCustomEndDateSelected = {},
            onClearFilters = {},
            onOpenWasteHistory = {}
        )
    }
}
