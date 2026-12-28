package com.homemanagement.composting.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.homemanagement.composting.R
import com.homemanagement.composting.model.WasteEntry
import com.homemanagement.composting.model.WasteSummary
import com.homemanagement.composting.ui.components.EmptyStateCard
import com.homemanagement.composting.ui.components.SummaryCard
import com.homemanagement.composting.ui.components.cards.AppCard
import com.homemanagement.composting.ui.components.icons.AppIcon
import com.homemanagement.composting.ui.components.icons.AppIcons
import com.homemanagement.composting.ui.components.layout.ResponsiveContent
import com.homemanagement.composting.ui.components.progress.AppCircularProgressIndicator
import com.homemanagement.composting.ui.theme.ComponentSizes
import com.homemanagement.composting.ui.theme.HomeManagementTheme
import com.homemanagement.composting.ui.theme.Spacing
import com.homemanagement.composting.utils.DateUtils
import com.homemanagement.composting.utils.NumberUtils
import com.homemanagement.composting.viewmodel.HomeUiState

@Composable
fun HomeScreen(
    uiState: HomeUiState,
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
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.welcome_message),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = stringResource(R.string.welcome_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = Spacing.sm)
            )

            Spacer(modifier = Modifier.height(Spacing.lg))

            when {
                uiState.isLoading -> {
                    AppCircularProgressIndicator()
                }

                uiState.errorMessage != null -> {
                    EmptyStateCard(message = uiState.errorMessage)
                }

                else -> {
                    WasteSummarySection(uiState = uiState)
                }
            }
        }
    }
}

@Composable
private fun WasteSummarySection(uiState: HomeUiState) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val isCompact = maxWidth < ComponentSizes.compactWidthBreakpoint
        if (isCompact) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                SummaryCard(
                    title = stringResource(R.string.total_waste_label),
                    value = NumberUtils.formatWeightKg(uiState.summary.totalWeightKg),
                    icon = AppIcons.Recycling,
                    modifier = Modifier.fillMaxWidth()
                )
                SummaryCard(
                    title = stringResource(R.string.entries_logged_label),
                    value = uiState.summary.entryCount.toString(),
                    icon = AppIcons.CheckCircle,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                SummaryCard(
                    title = stringResource(R.string.total_waste_label),
                    value = NumberUtils.formatWeightKg(uiState.summary.totalWeightKg),
                    icon = AppIcons.Recycling,
                    modifier = Modifier.weight(1f)
                )
                SummaryCard(
                    title = stringResource(R.string.entries_logged_label),
                    value = uiState.summary.entryCount.toString(),
                    icon = AppIcons.CheckCircle,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    val latestEntry = uiState.summary.latestEntry
    if (latestEntry != null) {
        Spacer(modifier = Modifier.height(Spacing.md))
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
                        text = DateUtils.formatDate(latestEntry.dateMillis),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    } else if (uiState.summary.entryCount == 0) {
        Spacer(modifier = Modifier.height(Spacing.md))
        EmptyStateCard(
            message = stringResource(R.string.no_waste_entries_message)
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
                    latestEntry = WasteEntry(id = 1L, weightKg = 0.8)
                )
            )
        )
    }
}
