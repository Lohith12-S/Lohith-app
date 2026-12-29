package com.homemanagement.composting.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.homemanagement.composting.R
import com.homemanagement.composting.domain.ReductionMetrics
import com.homemanagement.composting.model.WasteReport
import com.homemanagement.composting.model.WasteType
import com.homemanagement.composting.model.WasteTypeBreakdown
import com.homemanagement.composting.ui.components.EmptyStateCard
import com.homemanagement.composting.ui.components.SummaryCard
import com.homemanagement.composting.ui.components.cards.AppCard
import com.homemanagement.composting.ui.components.icons.AppIcon
import com.homemanagement.composting.ui.components.icons.AppIcons
import com.homemanagement.composting.ui.components.layout.ResponsiveContent
import com.homemanagement.composting.ui.components.progress.AppCircularProgressIndicator
import com.homemanagement.composting.ui.components.progress.AppLinearProgressIndicator
import com.homemanagement.composting.ui.theme.ComponentSizes
import com.homemanagement.composting.ui.theme.HomeManagementTheme
import com.homemanagement.composting.ui.theme.Spacing
import com.homemanagement.composting.utils.NumberUtils
import com.homemanagement.composting.viewmodel.ReportsUiState
import kotlin.math.roundToInt

@Composable
fun ReportsScreen(
    uiState: ReportsUiState,
    modifier: Modifier = Modifier,
    reductionMetrics: ReductionMetrics = ReductionMetrics(),
    onOpenWasteReduction: () -> Unit = {}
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

            when {
                uiState.isLoading -> {
                    AppCircularProgressIndicator(
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }

                uiState.errorMessage != null -> {
                    EmptyStateCard(message = uiState.errorMessage)
                }

                uiState.report.entryCount == 0 -> {
                    EmptyStateCard(message = stringResource(R.string.no_report_data))
                }

                else -> {
                    ReportContent(report = uiState.report)
                }
            }
        }
    }
}

@Composable
private fun ReportContent(report: WasteReport) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val isCompact = maxWidth < ComponentSizes.compactWidthBreakpoint
        if (isCompact) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                ReportSummaryCards(report = report, modifier = Modifier.fillMaxWidth())
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                ReportSummaryCards(report = report, modifier = Modifier.weight(1f))
            }
        }
    }

    Text(
        text = stringResource(R.string.report_breakdown_title),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier
            .padding(top = Spacing.sm)
            .semantics { heading() }
    )

    report.breakdown.forEach { item ->
        BreakdownCard(item = item)
    }
}

@Composable
private fun ReportSummaryCards(
    report: WasteReport,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            SummaryCard(
                title = stringResource(R.string.report_total_waste),
                value = NumberUtils.formatWeightKg(report.totalWeightKg),
                icon = AppIcons.Recycling,
                modifier = Modifier.weight(1f)
            )
            SummaryCard(
                title = stringResource(R.string.report_total_entries),
                value = report.entryCount.toString(),
                icon = AppIcons.CheckCircle,
                modifier = Modifier.weight(1f)
            )
        }
        SummaryCard(
            title = stringResource(R.string.report_average_weight),
            value = NumberUtils.formatWeightKg(report.averageWeightKg),
            icon = AppIcons.BarChart,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun BreakdownCard(
    item: WasteTypeBreakdown,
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
                    imageVector = AppIcons.Compost,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = item.wasteType.displayName,
                    style = MaterialTheme.typography.titleMedium,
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

@Preview(showBackground = true)
@Composable
private fun ReportsScreenPreview() {
    HomeManagementTheme(darkTheme = false, dynamicColor = false) {
        ReportsScreen(
            uiState = ReportsUiState(
                isLoading = false,
                report = WasteReport(
                    totalWeightKg = 4.5,
                    entryCount = 5,
                    averageWeightKg = 0.9,
                    breakdown = listOf(
                        WasteTypeBreakdown(
                            wasteType = WasteType.VEGETABLE_SCRAPS,
                            totalWeightKg = 3.0,
                            entryCount = 3,
                            shareOfTotal = 0.67f
                        ),
                        WasteTypeBreakdown(
                            wasteType = WasteType.FRUIT_PEELS,
                            totalWeightKg = 1.5,
                            entryCount = 2,
                            shareOfTotal = 0.33f
                        )
                    )
                )
            )
        )
    }
}
