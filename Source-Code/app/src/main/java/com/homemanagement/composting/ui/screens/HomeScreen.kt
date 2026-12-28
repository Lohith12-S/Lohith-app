package com.homemanagement.composting.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.homemanagement.composting.R
import com.homemanagement.composting.model.WasteEntry
import com.homemanagement.composting.model.WasteSummary
import com.homemanagement.composting.ui.components.EmptyStateCard
import com.homemanagement.composting.ui.components.SummaryCard
import com.homemanagement.composting.ui.theme.HomeManagementTheme
import com.homemanagement.composting.utils.NumberUtils
import com.homemanagement.composting.viewmodel.HomeUiState

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.welcome_message),
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center
        )
        Text(
            text = stringResource(R.string.welcome_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        when {
            uiState.isLoading -> {
                CircularProgressIndicator(modifier = Modifier.size(36.dp))
            }

            uiState.errorMessage != null -> {
                EmptyStateCard(message = uiState.errorMessage)
            }

            else -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryCard(
                        title = stringResource(R.string.total_waste_label),
                        value = NumberUtils.formatWeightKg(uiState.summary.totalWeightKg),
                        modifier = Modifier.weight(1f)
                    )
                    SummaryCard(
                        title = stringResource(R.string.entries_logged_label),
                        value = uiState.summary.entryCount.toString(),
                        modifier = Modifier.weight(1f)
                    )
                }

                if (uiState.summary.entryCount == 0) {
                    Spacer(modifier = Modifier.height(16.dp))
                    EmptyStateCard(
                        message = stringResource(R.string.no_waste_entries_message)
                    )
                }
            }
        }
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
