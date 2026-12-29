package com.homemanagement.composting.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.homemanagement.composting.R
import com.homemanagement.composting.domain.CompostProgressCalculator
import com.homemanagement.composting.model.CompostBatch
import com.homemanagement.composting.model.CompostBinType
import com.homemanagement.composting.model.CompostStage
import com.homemanagement.composting.model.DailyTip
import com.homemanagement.composting.model.DashboardData
import com.homemanagement.composting.model.WasteEntry
import com.homemanagement.composting.model.WasteSummary
import com.homemanagement.composting.model.WasteType
import com.homemanagement.composting.ui.components.CompostStageBadge
import com.homemanagement.composting.ui.components.EmptyStateCard
import com.homemanagement.composting.ui.components.MetricText
import com.homemanagement.composting.ui.components.SummaryCard
import com.homemanagement.composting.ui.components.buttons.SecondaryButton
import com.homemanagement.composting.ui.components.cards.AppCard
import com.homemanagement.composting.ui.components.icons.AppIcon
import com.homemanagement.composting.ui.components.icons.AppIcons
import com.homemanagement.composting.ui.components.labelRes
import com.homemanagement.composting.ui.components.layout.ResponsiveContent
import com.homemanagement.composting.ui.components.progress.AppCircularProgressIndicator
import com.homemanagement.composting.ui.components.progress.AppLinearProgressIndicator
import com.homemanagement.composting.ui.navigation.Routes
import com.homemanagement.composting.ui.theme.ComponentSizes
import com.homemanagement.composting.ui.theme.HomeManagementTheme
import com.homemanagement.composting.ui.theme.Spacing
import com.homemanagement.composting.utils.DateUtils
import com.homemanagement.composting.utils.NumberUtils
import com.homemanagement.composting.viewmodel.HomeUiState
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onNavigateToRoute: (String) -> Unit,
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
            WelcomeHeader(dateText = DateUtils.formatLongDate())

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
                    DashboardContent(
                        dashboard = uiState.dashboard,
                        onNavigateToRoute = onNavigateToRoute
                    )
                }
            }
        }
    }
}

@Composable
private fun WelcomeHeader(
    dateText: String,
    modifier: Modifier = Modifier
) {
    AppCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        border = null,
        elevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.lg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.xs)
            ) {
                Text(
                    text = stringResource(R.string.welcome_message),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.dashboard_welcome),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.semantics { heading() }
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                ) {
                    AppIcon(
                        imageVector = AppIcons.CalendarMonth,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        size = ComponentSizes.iconSmall
                    )
                    Text(
                        text = dateText,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Text(
                    text = stringResource(R.string.welcome_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            AppIcon(
                imageVector = AppIcons.Eco,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                size = 48.dp
            )
        }
    }
}

@Composable
private fun DashboardContent(
    dashboard: DashboardData,
    onNavigateToRoute: (String) -> Unit
) {
    ImpactSection(dashboard = dashboard)
    CompostingProgressCard(dashboard = dashboard, onNavigateToRoute = onNavigateToRoute)
    dashboard.dailyTip?.let { tip ->
        DailyTipCard(
            tip = tip,
            onClick = { onNavigateToRoute(Routes.TIPS) }
        )
    }
    QuickAccessSection(onNavigateToRoute = onNavigateToRoute)
    RecentActivitySection(dashboard = dashboard, onNavigateToRoute = onNavigateToRoute)
}

@Composable
private fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.xxs)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() }
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private data class StatItem(
    @StringRes val titleRes: Int,
    val value: String,
    val icon: ImageVector
)

@Composable
private fun ImpactSection(dashboard: DashboardData) {
    SectionHeader(
        title = stringResource(R.string.dashboard_stats_title),
        subtitle = stringResource(R.string.dashboard_stats_subtitle)
    )
    val stats = listOf(
        StatItem(
            titleRes = R.string.total_waste_label,
            value = NumberUtils.formatWeightKg(dashboard.totalKitchenWasteKg),
            icon = AppIcons.Recycling
        ),
        StatItem(
            titleRes = R.string.dashboard_composted,
            value = NumberUtils.formatWeightKg(dashboard.compostedWasteKg),
            icon = AppIcons.Compost
        ),
        StatItem(
            titleRes = R.string.dashboard_diverted,
            value = NumberUtils.formatWeightKg(dashboard.landfillDivertedKg),
            icon = AppIcons.Public
        ),
        StatItem(
            titleRes = R.string.entries_logged_label,
            value = dashboard.entryCount.toString(),
            icon = AppIcons.CheckCircle
        )
    )
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        stats.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                rowItems.forEach { item ->
                    SummaryCard(
                        title = stringResource(item.titleRes),
                        value = item.value,
                        icon = item.icon,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun CompostingProgressCard(
    dashboard: DashboardData,
    onNavigateToRoute: (String) -> Unit
) {
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                Text(
                    text = stringResource(R.string.dashboard_progress_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .weight(1f)
                        .semantics { heading() }
                )
                if (dashboard.activeBatch != null) {
                    CompostStageBadge(stage = dashboard.stage)
                }
            }

            val activeBatch = dashboard.activeBatch
            if (activeBatch == null) {
                Text(
                    text = stringResource(R.string.dashboard_no_active_batch),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SecondaryButton(
                    text = stringResource(R.string.dashboard_setup_compost),
                    onClick = { onNavigateToRoute(Routes.COMPOST_SETUP) },
                    modifier = Modifier.fillMaxWidth(),
                    icon = AppIcons.Yard
                )
            } else {
                Text(
                    text = "${activeBatch.binName} • ${activeBatch.binType.displayName}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.lg)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(96.dp)
                    ) {
                        AppCircularProgressIndicator(
                            progress = dashboard.progress,
                            size = 96.dp,
                            strokeWidth = 9.dp
                        )
                        Text(
                            text = "${(dashboard.progress * 100f).roundToInt()}%",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                        MetricText(
                            label = stringResource(R.string.dashboard_stage_label),
                            value = stringResource(dashboard.stage.labelRes())
                        )
                        MetricText(
                            label = stringResource(R.string.dashboard_elapsed_days_label),
                            value = pluralStringResource(
                                R.plurals.days_count,
                                dashboard.elapsedDays,
                                dashboard.elapsedDays
                            )
                        )
                    }
                }
                AppLinearProgressIndicator(progress = dashboard.progress)
                Text(
                    text = stringResource(
                        R.string.dashboard_cycle_progress,
                        dashboard.elapsedDays.coerceAtMost(CompostProgressCalculator.CYCLE_DAYS),
                        CompostProgressCalculator.CYCLE_DAYS
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DailyTipCard(
    tip: DailyTip,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    AppIcon(
                        imageVector = AppIcons.Lightbulb,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.xxs)
            ) {
                Text(
                    text = "${stringResource(R.string.dashboard_daily_tip_title)} · ${tip.category.displayName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = tip.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = tip.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(R.string.dashboard_daily_tip_cta),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = Spacing.xs)
                )
            }
            AppIcon(
                imageVector = AppIcons.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                size = ComponentSizes.iconSmall
            )
        }
    }
}

private data class QuickAction(
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int,
    val icon: ImageVector,
    val route: String
)

@Composable
private fun QuickAccessSection(onNavigateToRoute: (String) -> Unit) {
    SectionHeader(title = stringResource(R.string.dashboard_quick_access_title))
    val actions = listOf(
        QuickAction(
            titleRes = R.string.quick_waste_entry_title,
            descriptionRes = R.string.quick_waste_entry_desc,
            icon = AppIcons.EditNote,
            route = Routes.WASTE_ENTRY
        ),
        QuickAction(
            titleRes = R.string.quick_history_title,
            descriptionRes = R.string.quick_history_desc,
            icon = AppIcons.History,
            route = Routes.WASTE_HISTORY
        ),
        QuickAction(
            titleRes = R.string.quick_segregation_title,
            descriptionRes = R.string.quick_segregation_desc,
            icon = AppIcons.Category,
            route = Routes.SEGREGATION
        ),
        QuickAction(
            titleRes = R.string.quick_setup_guide_title,
            descriptionRes = R.string.quick_setup_guide_desc,
            icon = AppIcons.Checklist,
            route = Routes.COMPOST_SETUP_GUIDE
        ),
        QuickAction(
            titleRes = R.string.quick_compost_setup_title,
            descriptionRes = R.string.quick_compost_setup_desc,
            icon = AppIcons.Yard,
            route = Routes.COMPOST_SETUP
        ),
        QuickAction(
            titleRes = R.string.quick_methods_title,
            descriptionRes = R.string.quick_methods_desc,
            icon = AppIcons.Compost,
            route = Routes.COMPOSTING_METHODS
        ),
        QuickAction(
            titleRes = R.string.quick_progress_title,
            descriptionRes = R.string.quick_progress_desc,
            icon = AppIcons.TrendingUp,
            route = Routes.PROGRESS
        ),
        QuickAction(
            titleRes = R.string.quick_maintenance_title,
            descriptionRes = R.string.quick_maintenance_desc,
            icon = AppIcons.WaterDrop,
            route = Routes.MAINTENANCE_CHECKLIST
        ),
        QuickAction(
            titleRes = R.string.quick_tips_title,
            descriptionRes = R.string.quick_tips_desc,
            icon = AppIcons.Lightbulb,
            route = Routes.TIPS
        ),
        QuickAction(
            titleRes = R.string.quick_calculator_title,
            descriptionRes = R.string.quick_calculator_desc,
            icon = AppIcons.Recycling,
            route = Routes.WASTE_REDUCTION
        ),
        QuickAction(
            titleRes = R.string.quick_reports_title,
            descriptionRes = R.string.quick_reports_desc,
            icon = AppIcons.BarChart,
            route = Routes.REPORTS
        ),
        QuickAction(
            titleRes = R.string.quick_charts_title,
            descriptionRes = R.string.quick_charts_desc,
            icon = AppIcons.Eco,
            route = Routes.CHARTS
        ),
        QuickAction(
            titleRes = R.string.quick_reminders_title,
            descriptionRes = R.string.quick_reminders_desc,
            icon = AppIcons.Notifications,
            route = Routes.REMINDERS
        ),
        QuickAction(
            titleRes = R.string.quick_settings_title,
            descriptionRes = R.string.quick_settings_desc,
            icon = AppIcons.Settings,
            route = Routes.SETTINGS
        )
    )
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        actions.chunked(2).forEach { rowActions ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                rowActions.forEach { action ->
                    QuickAccessCard(
                        title = stringResource(action.titleRes),
                        description = stringResource(action.descriptionRes),
                        icon = action.icon,
                        onClick = { onNavigateToRoute(action.route) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
                if (rowActions.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun QuickAccessCard(
    title: String,
    description: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppCard(
        onClick = onClick,
        modifier = modifier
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
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        AppIcon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                AppIcon(
                    imageVector = AppIcons.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    size = ComponentSizes.iconSmall
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun RecentActivitySection(
    dashboard: DashboardData,
    onNavigateToRoute: (String) -> Unit
) {
    val latestEntry = dashboard.latestEntry
    if (latestEntry != null) {
        AppCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Spacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                AppIcon(
                    imageVector = AppIcons.Compost,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.latest_entry_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${latestEntry.wasteType.displayName} • " +
                            NumberUtils.formatWeightKg(latestEntry.weightKg),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = DateUtils.formatDateTime(latestEntry.dateMillis),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    } else {
        EmptyStateCard(message = stringResource(R.string.no_waste_entries_message))
        SecondaryButton(
            text = stringResource(R.string.dashboard_log_first_entry),
            onClick = { onNavigateToRoute(Routes.WASTE_ENTRY) },
            modifier = Modifier.fillMaxWidth(),
            icon = AppIcons.Add
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    HomeManagementTheme(dynamicColor = false) {
        HomeScreen(
            uiState = HomeUiState(
                isLoading = false,
                summary = WasteSummary(
                    entryCount = 3,
                    totalWeightKg = 2.45,
                    latestEntry = WasteEntry(
                        id = 1L,
                        wasteType = WasteType.VEGETABLE_SCRAPS,
                        weightKg = 0.8,
                        dateMillis = 1_700_000_000_000L
                    )
                ),
                dashboard = DashboardData(
                    totalKitchenWasteKg = 2.45,
                    compostedWasteKg = 0.9,
                    landfillDivertedKg = 2.45,
                    entryCount = 3,
                    hasEntries = true,
                    latestEntry = WasteEntry(
                        id = 1L,
                        wasteType = WasteType.VEGETABLE_SCRAPS,
                        weightKg = 0.8,
                        dateMillis = 1_700_000_000_000L
                    ),
                    activeBatch = CompostBatch(
                        id = 1L,
                        binName = "Balcony bin",
                        binType = CompostBinType.OUTDOOR_BIN,
                        startDateMillis = 1_700_000_000_000L,
                        capacityKg = 30.0
                    ),
                    elapsedDays = 18,
                    stage = CompostStage.DECOMPOSING,
                    progress = 0.3f,
                    dailyTip = DailyTip(
                        title = "Turn the pile weekly",
                        message = "Turning adds oxygen, which helps beneficial microbes work faster."
                    )
                )
            ),
            onNavigateToRoute = {}
        )
    }
}
