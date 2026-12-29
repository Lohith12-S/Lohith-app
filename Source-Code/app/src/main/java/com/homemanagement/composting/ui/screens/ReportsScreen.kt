package com.homemanagement.composting.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.homemanagement.composting.R
import com.homemanagement.composting.domain.ReductionMetrics
import com.homemanagement.composting.model.CompostingMethod
import com.homemanagement.composting.model.CompostingMethodBreakdown
import com.homemanagement.composting.model.ReportPeriod
import com.homemanagement.composting.model.WasteReport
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
import com.homemanagement.composting.ui.theme.HomeManagementTheme
import com.homemanagement.composting.ui.theme.Spacing
import com.homemanagement.composting.utils.DateUtils
import com.homemanagement.composting.utils.NumberUtils
import com.homemanagement.composting.viewmodel.ReportsUiState
import java.time.LocalDate
import kotlin.math.roundToInt

/**
 * Room-backed Reports & Analytics screen supporting Daily, Weekly, Monthly,
 * Overall and Custom date-range SQL aggregation, with loading, error and empty states.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    uiState: ReportsUiState,
    modifier: Modifier = Modifier,
    reductionMetrics: ReductionMetrics = ReductionMetrics(),
    onOpenWasteReduction: () -> Unit = {},
    onOpenCharts: () -> Unit = {},
    onPeriodSelected: (ReportPeriod) -> Unit = {},
    onCustomStartDateSelected: (Long) -> Unit = {},
    onCustomEndDateSelected: (Long) -> Unit = {},
    onResetPeriod: () -> Unit = {},
    onRetry: () -> Unit = {}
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
            } ?: todayUtcMillis,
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
                        datePickerState.selectedDateMillis?.let { utc ->
                            val localMillis = DateUtils.pickerUtcMillisToLocalStartOfDay(utc)
                            if (isStart) onCustomStartDateSelected(localMillis) else onCustomEndDateSelected(localMillis)
                        }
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
                text = stringResource(R.string.reports_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = stringResource(R.string.reports_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            WasteReductionEntryCard(
                totalMetrics = reductionMetrics,
                onOpenCalculator = onOpenWasteReduction
            )

            ChartsEntryCard(
                onOpenCharts = onOpenCharts
            )

            PeriodSelectorSection(
                selectedPeriod = uiState.selectedPeriod,
                activeRangeLabel = uiState.activeRangeLabel,
                customStartMillis = uiState.customStartMillis,
                customEndMillis = uiState.customEndMillis,
                onPeriodSelected = onPeriodSelected,
                onPickStart = { pickingStartDate = true },
                onPickEnd = { pickingEndDate = true },
                onResetPeriod = onResetPeriod
            )

            when {
                uiState.isLoading -> {
                    AppCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(Spacing.xl),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                        ) {
                            AppCircularProgressIndicator()
                            Text(
                                text = "Aggregating records…",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                uiState.errorMessage != null -> {
                    AppCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        border = null
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(Spacing.lg),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                        ) {
                            AppIcon(
                                imageVector = AppIcons.Warning,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                text = stringResource(R.string.report_error_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                text = uiState.errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                textAlign = TextAlign.Center
                            )
                            SecondaryButton(
                                text = stringResource(R.string.report_retry),
                                onClick = onRetry,
                                icon = AppIcons.Refresh
                            )
                        }
                    }
                }

                uiState.report.entryCount == 0 -> {
                    EmptyStateCard(
                        message = stringResource(
                            if (uiState.selectedPeriod == ReportPeriod.OVERALL) {
                                R.string.no_report_data
                            } else {
                                R.string.no_report_data_in_range
                            }
                        )
                    )
                }

                else -> {
                    ReportContent(report = uiState.report)
                }
            }
        }
    }
}

@Composable
private fun PeriodSelectorSection(
    selectedPeriod: ReportPeriod,
    activeRangeLabel: String,
    customStartMillis: Long?,
    customEndMillis: Long?,
    onPeriodSelected: (ReportPeriod) -> Unit,
    onPickStart: () -> Unit,
    onPickEnd: () -> Unit,
    onResetPeriod: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.report_period_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() }
            )
            if (selectedPeriod != ReportPeriod.OVERALL) {
                AppTextButton(
                    text = stringResource(R.string.report_reset_period),
                    onClick = onResetPeriod
                )
            }
        }
        if (activeRangeLabel.isNotBlank()) {
            Text(
                text = activeRangeLabel,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            ReportPeriod.entries.forEach { period ->
                FilterChip(
                    selected = selectedPeriod == period,
                    onClick = { onPeriodSelected(period) },
                    label = { Text(text = period.label) }
                )
            }
        }
        if (selectedPeriod == ReportPeriod.CUSTOM) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                AppCard(onClick = onPickStart, modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(Spacing.sm)) {
                        Text(
                            text = stringResource(R.string.report_from_date),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = customStartMillis?.let { DateUtils.formatDate(it) } ?: "Select",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                AppCard(onClick = onPickEnd, modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(Spacing.sm)) {
                        Text(
                            text = stringResource(R.string.report_to_date),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = customEndMillis?.let { DateUtils.formatDate(it) } ?: "Select",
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
private fun ReportContent(report: WasteReport) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            SummaryCard(
                title = stringResource(R.string.report_total_waste),
                value = NumberUtils.formatWeightKg(report.totalWeightKg),
                icon = AppIcons.Recycling,
                modifier = Modifier.weight(1f)
            )
            SummaryCard(
                title = stringResource(R.string.report_composted_waste),
                value = NumberUtils.formatWeightKg(report.compostedWeightKg),
                icon = AppIcons.CheckCircle,
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            SummaryCard(
                title = stringResource(R.string.report_unconfirmed_waste),
                value = NumberUtils.formatWeightKg(report.unconfirmedWeightKg),
                icon = AppIcons.Info,
                modifier = Modifier.weight(1f)
            )
            SummaryCard(
                title = stringResource(R.string.report_total_entries),
                value = report.entryCount.toString(),
                icon = AppIcons.BarChart,
                modifier = Modifier.weight(1f)
            )
        }
        SummaryCard(
            title = stringResource(R.string.report_average_weight),
            value = NumberUtils.formatWeightKg(report.averageWeightKg),
            icon = AppIcons.TrendingUp,
            modifier = Modifier.fillMaxWidth()
        )
    }

    StatusSummaryCard(report = report)

    Text(
        text = stringResource(R.string.report_breakdown_title),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier
            .padding(top = Spacing.xs)
            .semantics { heading() }
    )
    report.breakdown.forEach { item ->
        BreakdownCard(
            title = item.wasteType.displayName,
            weightKg = item.totalWeightKg,
            entryCount = item.entryCount,
            shareOfTotal = item.shareOfTotal,
            icon = AppIcons.Compost
        )
    }

    if (report.methodBreakdown.isNotEmpty()) {
        Text(
            text = stringResource(R.string.report_method_breakdown_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier
                .padding(top = Spacing.xs)
                .semantics { heading() }
        )
        report.methodBreakdown.forEach { item ->
            BreakdownCard(
                title = item.method.displayName,
                weightKg = item.totalWeightKg,
                entryCount = item.entryCount,
                shareOfTotal = item.shareOfTotal,
                icon = AppIcons.Yard
            )
        }
    }
}

@Composable
private fun StatusSummaryCard(report: WasteReport) {
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            Text(
                text = stringResource(R.string.report_status_summary_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() }
            )
            StatusRow(
                label = stringResource(R.string.report_composted_waste),
                weightKg = report.compostedWeightKg,
                count = report.compostedEntryCount,
                emphasize = true
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            StatusRow(
                label = stringResource(R.string.report_unconfirmed_waste),
                weightKg = report.unconfirmedWeightKg,
                count = report.unconfirmedEntryCount
            )
            if (report.disposedWeightKg > 0.0) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.report_disposed_waste),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = NumberUtils.formatWeightKg(report.disposedWeightKg),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusRow(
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
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = if (emphasize) FontWeight.SemiBold else FontWeight.Normal
            )
            Text(
                text = stringResource(R.string.report_entry_count, count),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = NumberUtils.formatWeightKg(weightKg),
            style = MaterialTheme.typography.titleSmall,
            color = if (emphasize) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun BreakdownCard(
    title: String,
    weightKg: Double,
    entryCount: Int,
    shareOfTotal: Float,
    icon: ImageVector,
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                AppIcon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = NumberUtils.formatWeightKg(weightKg),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            AppLinearProgressIndicator(progress = shareOfTotal)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.report_entry_count, entryCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(
                        R.string.report_share_percent,
                        (shareOfTotal * 100f).roundToInt()
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ReportsScreenPreview() {
    HomeManagementTheme(darkTheme = false, dynamicColor = false) {
        ReportsScreen(
            uiState = ReportsUiState(
                isLoading = false,
                selectedPeriod = ReportPeriod.WEEKLY,
                activeRangeLabel = "28 Dec 2026 – 03 Jan 2027",
                report = WasteReport(
                    totalWeightKg = 4.5,
                    compostedWeightKg = 3.0,
                    unconfirmedWeightKg = 1.5,
                    entryCount = 5,
                    compostedEntryCount = 3,
                    unconfirmedEntryCount = 2,
                    averageWeightKg = 0.9,
                    breakdown = listOf(
                        WasteTypeBreakdown(WasteType.VEGETABLE_SCRAPS, 3.0, 3, 0.67f),
                        WasteTypeBreakdown(WasteType.FRUIT_PEELS, 1.5, 2, 0.33f)
                    ),
                    methodBreakdown = listOf(
                        CompostingMethodBreakdown(CompostingMethod.COMPOST_BIN, 3.0, 3, 0.67f),
                        CompostingMethodBreakdown(CompostingMethod.VERMICOMPOST, 1.5, 2, 0.33f)
                    )
                )
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ReportsScreenDarkPreview() {
    HomeManagementTheme(darkTheme = true, dynamicColor = false) {
        ReportsScreen(
            uiState = ReportsUiState(
                isLoading = false,
                selectedPeriod = ReportPeriod.DAILY,
                activeRangeLabel = "29 Dec 2026",
                report = WasteReport()
            )
        )
    }
}
