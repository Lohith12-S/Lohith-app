package com.homemanagement.composting.ui.screens

import androidx.annotation.StringRes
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.homemanagement.composting.R
import com.homemanagement.composting.model.SegregationCategory
import com.homemanagement.composting.model.SegregationItem
import com.homemanagement.composting.ui.components.cards.AppCard
import com.homemanagement.composting.ui.components.icons.AppIcon
import com.homemanagement.composting.ui.components.icons.AppIcons
import com.homemanagement.composting.ui.components.layout.ResponsiveContent
import com.homemanagement.composting.ui.theme.HomeManagementTheme
import com.homemanagement.composting.ui.theme.Spacing
import com.homemanagement.composting.usecase.GetSegregationGuideUseCase

@Composable
fun SegregationScreen(
    items: List<SegregationItem>,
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
                text = stringResource(R.string.segregation_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = stringResource(R.string.segregation_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            AppCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                border = null,
                elevation = 0.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Spacing.md),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    AppIcon(
                        imageVector = AppIcons.Eco,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = stringResource(R.string.segregation_ratio_tip),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            SegregationCategory.entries.forEach { category ->
                val categoryItems = items.filter { it.category == category }
                if (categoryItems.isNotEmpty()) {
                    SegregationCategorySection(category = category, items = categoryItems)
                }
            }
        }
    }
}

@Composable
private fun SegregationCategorySection(
    category: SegregationCategory,
    items: List<SegregationItem>
) {
    val containerColor = when (category) {
        SegregationCategory.GREENS -> MaterialTheme.colorScheme.primaryContainer
        SegregationCategory.BROWNS -> MaterialTheme.colorScheme.secondaryContainer
        SegregationCategory.AVOID -> MaterialTheme.colorScheme.errorContainer
    }
    val contentColor = when (category) {
        SegregationCategory.GREENS -> MaterialTheme.colorScheme.onPrimaryContainer
        SegregationCategory.BROWNS -> MaterialTheme.colorScheme.onSecondaryContainer
        SegregationCategory.AVOID -> MaterialTheme.colorScheme.onErrorContainer
    }

    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            Surface(
                shape = CircleShape,
                color = containerColor,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    AppIcon(
                        imageVector = category.icon(),
                        contentDescription = null,
                        tint = contentColor
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(category.titleRes()),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.semantics { heading() }
                )
                Text(
                    text = stringResource(category.subtitleRes()),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        items.forEach { item ->
            AppCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Spacing.md),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(modifier = Modifier.padding(top = Spacing.xs)) {
                        Surface(
                            shape = CircleShape,
                            color = containerColor,
                            contentColor = contentColor,
                            modifier = Modifier.size(10.dp)
                        ) {}
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = item.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@StringRes
private fun SegregationCategory.titleRes(): Int = when (this) {
    SegregationCategory.GREENS -> R.string.segregation_greens_title
    SegregationCategory.BROWNS -> R.string.segregation_browns_title
    SegregationCategory.AVOID -> R.string.segregation_avoid_title
}

@StringRes
private fun SegregationCategory.subtitleRes(): Int = when (this) {
    SegregationCategory.GREENS -> R.string.segregation_greens_subtitle
    SegregationCategory.BROWNS -> R.string.segregation_browns_subtitle
    SegregationCategory.AVOID -> R.string.segregation_avoid_subtitle
}

private fun SegregationCategory.icon(): ImageVector = when (this) {
    SegregationCategory.GREENS -> AppIcons.Eco
    SegregationCategory.BROWNS -> AppIcons.Yard
    SegregationCategory.AVOID -> AppIcons.Warning
}

@Preview(showBackground = true)
@Composable
private fun SegregationScreenPreview() {
    HomeManagementTheme(darkTheme = false, dynamicColor = false) {
        SegregationScreen(items = GetSegregationGuideUseCase()())
    }
}
