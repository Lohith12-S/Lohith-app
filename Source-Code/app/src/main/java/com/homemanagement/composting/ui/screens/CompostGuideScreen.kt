package com.homemanagement.composting.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.homemanagement.composting.R
import com.homemanagement.composting.model.CompostGuideTopic
import com.homemanagement.composting.ui.components.cards.AppCard
import com.homemanagement.composting.ui.components.icons.AppIcon
import com.homemanagement.composting.ui.components.icons.AppIcons
import com.homemanagement.composting.ui.components.layout.ResponsiveContent
import com.homemanagement.composting.ui.theme.HomeManagementTheme
import com.homemanagement.composting.ui.theme.Spacing
import com.homemanagement.composting.usecase.GetCompostGuideUseCase

@Composable
fun CompostGuideScreen(
    topics: List<CompostGuideTopic>,
    modifier: Modifier = Modifier,
    setupGuideCompletedSteps: Int = 0,
    setupGuideTotalSteps: Int = 9,
    onOpenSetupGuide: () -> Unit = {},
    preferredMethodName: String = "Compost bin",
    onOpenMethods: () -> Unit = {}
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
                text = stringResource(R.string.compost_guide_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = stringResource(R.string.compost_guide_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            SetupGuideEntryCard(
                completedSteps = setupGuideCompletedSteps,
                totalSteps = setupGuideTotalSteps,
                onOpenGuide = onOpenSetupGuide
            )

            CompostingMethodsEntryCard(
                savedMethodName = preferredMethodName,
                onOpenMethods = onOpenMethods
            )

            topics.forEach { topic ->
                CompostGuideCard(topic = topic)
            }
        }
    }
}

@Composable
private fun CompostGuideCard(
    topic: CompostGuideTopic,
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                AppIcon(
                    imageVector = topic.icon(),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = topic.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { heading() }
                )
            }
            Text(
                text = topic.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            topic.tips.forEach { tip ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = tip,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

private fun CompostGuideTopic.icon(): ImageVector = when (id) {
    "what-to-compost" -> AppIcons.Recycling
    "what-to-avoid" -> AppIcons.Warning
    "how-to-compost" -> AppIcons.Compost
    "troubleshooting" -> AppIcons.Info
    else -> AppIcons.Eco
}

@Preview(showBackground = true)
@Composable
private fun CompostGuideScreenPreview() {
    HomeManagementTheme(darkTheme = false, dynamicColor = false) {
        CompostGuideScreen(topics = GetCompostGuideUseCase()())
    }
}
