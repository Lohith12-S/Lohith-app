package com.homemanagement.composting.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.homemanagement.composting.R
import com.homemanagement.composting.domain.ChartBarPoint
import com.homemanagement.composting.domain.ChartGranularity
import com.homemanagement.composting.domain.WasteChartsData
import com.homemanagement.composting.model.CompostCycleStage
import com.homemanagement.composting.model.CompostingMethod
import com.homemanagement.composting.model.CompostingMethodBreakdown
import com.homemanagement.composting.model.WasteType
import com.homemanagement.composting.model.WasteTypeBreakdown
import com.homemanagement.composting.ui.components.EmptyStateCard
import com.homemanagement.composting.ui.components.buttons.SecondaryButton
import com.homemanagement.composting.ui.components.cards.AppCard
import com.homemanagement.composting.ui.components.charts.ChartSegment
import com.homemanagement.composting.ui.components.charts.EcoBarChart
import com.homemanagement.composting.ui.components.charts.EcoDonutChart
import com.homemanagement.composting.ui.components.icons.AppIcon
import com.homemanagement.composting.ui.components.icons.AppIcons
import com.homemanagement.composting.ui.components.layout.ResponsiveContent
import com.homemanagement.composting.ui.components.progress.AppCircularProgressIndicator
import com.homemanagement.composting.ui.components.progress.AppLinearProgressIndicator
import com.homemanagement.composting.ui.theme.CompostAmber
import com.homemanagement.composting.ui.theme.EarthBrown
import com.homemanagement.composting.ui.theme.EarthBrownDark
import com.homemanagement.composting.ui.theme.ForestGreen
import com.homemanagement.composting.ui.theme.ForestGreenDark
import com.homemanagement.composting.ui.theme.ForestGreenLight
import com.homemanagement.composting.ui.theme.HomeManagementTheme
import com.homemanagement.composting.ui.theme.Spacing
import com.homemanagement.composting.utils.NumberUtils
import com.homemanagement.composting.viewmodel.ChartsUiState
import kotlin.math.roundToInt

/**
 * Live Compose Canvas charts screen backed by Room data: daily/weekly/monthly
 * waste bar charts, category donut chart, composting method comparison bars
 * and cycle/confirmation progress visualizations.
 */
@Composable
fun ChartsScreen(
    uiState: ChartsUiState,
    onGranularitySelected: (ChartGranularity) -> Unit,
    onOpenProgressTracker: () -> Unit,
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
                text = stringResource(R.string.charts_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = stringResource(R.string.charts_subtitle),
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
                    val data = uiState.data

                    WasteBarChartCard(
                        selectedGranularity = uiState.selectedGranularity,
                        points = uiState.activeBarPoints,
                        onGranularitySelected = onGranularitySelected
                    )

                    CategoryDonutCard(data = data)

                    MethodComparisonCard(data = data)

                    ProgressVisualizationCard(
                        data = data,
                        onOpenProgressTracker = onOpenProgressTracker
                    )
                }
            }
        }
    }
}

@Composable
private fun WasteBarChartCard(
    selectedGranularity: ChartGranularity,
    points: List<ChartBarPoint>,
    onGranularitySelected: (ChartGranularity) -> Unit
) {
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            Text(
                text = stringResource(R.string.charts_bar_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = stringResource(R.string.charts_bar_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
            ) {
                ChartGranularity.entries.forEach { granularity ->
                    FilterChip(
                        selected = selectedGranularity == granularity,
                        onClick = { onGranularitySelected(granularity) },
                        label = { Text(text = granularity.label) }
                    )
                }
            }
            EcoBarChart(
                points = points,
                emptyMessage = stringResource(R.string.charts_bar_empty),
                barColor = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun CategoryDonutCard(data: WasteChartsData) {
    val palette = ecoPalette()
    val segments = data.categoryBreakdown.mapIndexed { index, item ->
        ChartSegment(
            label = item.wasteType.displayName,
            valueKg = item.totalWeightKg,
            count = item.entryCount,
            color = palette[index % palette.size]
        )
    }

    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            Text(
                text = stringResource(R.string.charts_category_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = stringResource(R.string.charts_category_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            EcoDonutChart(
                segments = segments,
                centerLabel = "Total",
                centerValue = NumberUtils.formatWeightKg(data.totalKg),
                emptyMessage = stringResource(R.string.charts_category_empty)
            )
        }
    }
}

@Composable
private fun MethodComparisonCard(data: WasteChartsData) {
    val palette = ecoPalette()
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            Text(
                text = stringResource(R.string.charts_method_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = stringResource(R.string.charts_method_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (data.methodBreakdown.isEmpty()) {
                Text(
                    text = stringResource(R.string.charts_method_empty),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = Spacing.md)
                )
            } else {
                val maxMethodKg = data.methodBreakdown.maxOfOrNull { it.totalWeightKg }?.coerceAtLeast(0.01) ?: 1.0
                data.methodBreakdown.forEachIndexed { index, item ->
                    val ratio = (item.totalWeightKg / maxMethodKg).toFloat().coerceIn(0f, 1f)
                    val color = palette[index % palette.size]
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.method.displayName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${NumberUtils.formatWeightKg(item.totalWeightKg)} (${(item.shareOfTotal * 100f).roundToInt()}%)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                                .clip(RoundedCornerShape(percent = 50))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(ratio.coerceAtLeast(0.02f))
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(percent = 50))
                                    .background(color)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressVisualizationCard(
    data: WasteChartsData,
    onOpenProgressTracker: () -> Unit
) {
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            Text(
                text = stringResource(R.string.charts_progress_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = stringResource(R.string.charts_progress_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Active cycle stage ring
            if (data.activeBatchName != null && data.activeCycleStage != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(72.dp)) {
                        AppCircularProgressIndicator(
                            progress = data.activeCycleProgress,
                            size = 72.dp,
                            strokeWidth = 7.dp
                        )
                        Text(
                            text = "${(data.activeCycleProgress * 100f).roundToInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(Spacing.xxs)
                    ) {
                        Text(
                            text = data.activeBatchName,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = data.activeCycleStage.displayName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = pluralStringResource(R.plurals.days_count, data.elapsedDays, data.elapsedDays),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                Text(
                    text = stringResource(R.string.charts_no_cycle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Confirmed vs unconfirmed proportional bar
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Text(
                    text = stringResource(R.string.charts_confirmed_vs_unconfirmed),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                val sum = data.compostedKg + data.unconfirmedKg
                if (sum <= 0.0) {
                    AppLinearProgressIndicator(progress = 0f, modifier = Modifier.fillMaxWidth())
                } else {
                    val shape = RoundedCornerShape(percent = 50)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .clip(shape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        if (data.compostedKg > 0.0) {
                            Box(
                                modifier = Modifier
                                    .weight((data.compostedKg / sum).toFloat().coerceAtLeast(0.01f))
                                    .fillMaxHeight()
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                        }
                        if (data.unconfirmedKg > 0.0) {
                            Box(
                                modifier = Modifier
                                    .weight((data.unconfirmedKg / sum).toFloat().coerceAtLeast(0.01f))
                                    .fillMaxHeight()
                                    .background(MaterialTheme.colorScheme.secondaryContainer)
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Confirmed: ${NumberUtils.formatWeightKg(data.compostedKg)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Unconfirmed: ${NumberUtils.formatWeightKg(data.unconfirmedKg)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            SecondaryButton(
                text = stringResource(R.string.charts_open_progress),
                onClick = onOpenProgressTracker,
                modifier = Modifier.fillMaxWidth(),
                icon = AppIcons.TrendingUp
            )
        }
    }
}

/**
 * Entry banner card rendered inside ReportsScreen linking to Charts & Visualizations.
 */
@Composable
fun ChartsEntryCard(
    onOpenCharts: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppCard(
        onClick = onOpenCharts,
        modifier = modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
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
                        imageVector = AppIcons.BarChart,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.xxs)
            ) {
                Text(
                    text = stringResource(R.string.charts_entry_card_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    text = stringResource(R.string.charts_entry_card_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            AppIcon(
                imageVector = AppIcons.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Composable
private fun ecoPalette(): List<Color> = listOf(
    MaterialTheme.colorScheme.primary,
    MaterialTheme.colorScheme.secondary,
    CompostAmber,
    ForestGreenDark,
    EarthBrown,
    ForestGreenLight,
    EarthBrownDark,
    ForestGreen
)

@Preview(showBackground = true)
@Composable
private fun ChartsScreenPreview() {
    HomeManagementTheme(darkTheme = false, dynamicColor = false) {
        ChartsScreen(
            uiState = ChartsUiState(
                isLoading = false,
                selectedGranularity = ChartGranularity.DAILY,
                data = WasteChartsData(
                    dailyBars = listOf(
                        ChartBarPoint("23 Dec", 0.5),
                        ChartBarPoint("24 Dec", 1.2),
                        ChartBarPoint("25 Dec", 0.0),
                        ChartBarPoint("26 Dec", 0.8),
                        ChartBarPoint("27 Dec", 1.5),
                        ChartBarPoint("28 Dec", 0.9),
                        ChartBarPoint("Today", 1.1)
                    ),
                    categoryBreakdown = listOf(
                        WasteTypeBreakdown(WasteType.VEGETABLE_SCRAPS, 3.2, 4, 0.53f),
                        WasteTypeBreakdown(WasteType.FRUIT_PEELS, 1.8, 2, 0.30f),
                        WasteTypeBreakdown(WasteType.COFFEE_GROUNDS, 1.0, 1, 0.17f)
                    ),
                    methodBreakdown = listOf(
                        CompostingMethodBreakdown(CompostingMethod.COMPOST_BIN, 4.0, 5, 0.67f),
                        CompostingMethodBreakdown(CompostingMethod.VERMICOMPOST, 2.0, 2, 0.33f)
                    ),
                    totalKg = 6.0,
                    compostedKg = 4.0,
                    unconfirmedKg = 2.0,
                    hasEntries = true,
                    activeBatchName = "Balcony bin",
                    activeCycleStage = CompostCycleStage.ACTIVE_DECOMPOSITION,
                    activeCycleProgress = 0.5f,
                    elapsedDays = 18
                )
            ),
            onGranularitySelected = {},
            onOpenProgressTracker = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ChartsScreenEmptyDarkPreview() {
    HomeManagementTheme(darkTheme = true, dynamicColor = false) {
        ChartsScreen(
            uiState = ChartsUiState(
                isLoading = false,
                data = WasteChartsData(
                    dailyBars = listOf(
                        ChartBarPoint("23 Dec", 0.0),
                        ChartBarPoint("Today", 0.0)
                    )
                )
            ),
            onGranularitySelected = {},
            onOpenProgressTracker = {}
        )
    }
}
