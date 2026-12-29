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
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.homemanagement.composting.R
import com.homemanagement.composting.model.DailyTip
import com.homemanagement.composting.model.TipCategory
import com.homemanagement.composting.ui.components.EmptyStateCard
import com.homemanagement.composting.ui.components.buttons.SecondaryButton
import com.homemanagement.composting.ui.components.cards.AppCard
import com.homemanagement.composting.ui.components.icons.AppIcon
import com.homemanagement.composting.ui.components.icons.AppIconButton
import com.homemanagement.composting.ui.components.icons.AppIcons
import com.homemanagement.composting.ui.components.layout.ResponsiveContent
import com.homemanagement.composting.ui.theme.ComponentSizes
import com.homemanagement.composting.ui.theme.HomeManagementTheme
import com.homemanagement.composting.ui.theme.Spacing
import com.homemanagement.composting.usecase.GetDailyTipUseCase
import com.homemanagement.composting.viewmodel.TipsUiState

/**
 * Categorized Smart Composting Tips screen covering ten scientifically grounded
 * topics with offline favourites persisted via DataStore.
 */
@Composable
fun TipsScreen(
    uiState: TipsUiState,
    onSelectAll: () -> Unit,
    onSelectCategory: (TipCategory) -> Unit,
    onToggleFavoritesFilter: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenCompostGuide: () -> Unit,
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
                text = stringResource(R.string.tips_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = stringResource(R.string.tips_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = stringResource(R.string.tips_today_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() }
            )
            FeaturedDailyTipCard(
                tip = uiState.dailyTip,
                isFavorite = uiState.isFavorite(uiState.dailyTip.id),
                onToggleFavorite = { onToggleFavorite(uiState.dailyTip.id) }
            )

            Text(
                text = stringResource(R.string.tips_all_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() }
            )

            TipsFilterRow(
                totalCount = uiState.allTips.size,
                favoriteCount = uiState.favoriteCount,
                selectedCategory = uiState.selectedCategory,
                showFavoritesOnly = uiState.showFavoritesOnly,
                onSelectAll = onSelectAll,
                onSelectCategory = onSelectCategory,
                onToggleFavoritesFilter = onToggleFavoritesFilter
            )

            val visible = uiState.visibleTips
            if (visible.isEmpty()) {
                EmptyStateCard(
                    message = stringResource(
                        if (uiState.showFavoritesOnly) {
                            R.string.tips_empty_favorites
                        } else {
                            R.string.tips_empty_category
                        }
                    )
                )
            } else {
                visible.forEach { tip ->
                    TipCard(
                        tip = tip,
                        isFavorite = uiState.isFavorite(tip.id),
                        onToggleFavorite = { onToggleFavorite(tip.id) }
                    )
                }
            }

            SecondaryButton(
                text = stringResource(R.string.tips_open_guide),
                onClick = onOpenCompostGuide,
                modifier = Modifier.fillMaxWidth(),
                icon = AppIcons.Compost
            )
        }
    }
}

@Composable
private fun FeaturedDailyTipCard(
    tip: DailyTip,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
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
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        AppIcon(
                            imageVector = AppIcons.Lightbulb,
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
                        text = tip.category.displayName.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = tip.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                AppIconButton(
                    icon = if (isFavorite) AppIcons.Favorite else AppIcons.FavoriteBorder,
                    contentDescription = stringResource(
                        if (isFavorite) R.string.tips_remove_favorite else R.string.tips_add_favorite
                    ),
                    onClick = onToggleFavorite,
                    tint = if (isFavorite) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    }
                )
            }
            Text(
                text = tip.message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            if (tip.scienceNote.isNotBlank()) {
                ScienceRationaleLine(
                    text = tip.scienceNote,
                    labelColor = MaterialTheme.colorScheme.primary,
                    bodyColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun TipsFilterRow(
    totalCount: Int,
    favoriteCount: Int,
    selectedCategory: TipCategory?,
    showFavoritesOnly: Boolean,
    onSelectAll: () -> Unit,
    onSelectCategory: (TipCategory) -> Unit,
    onToggleFavoritesFilter: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
    ) {
        FilterChip(
            selected = selectedCategory == null && !showFavoritesOnly,
            onClick = onSelectAll,
            label = { Text(text = stringResource(R.string.tips_filter_all, totalCount)) }
        )
        FilterChip(
            selected = showFavoritesOnly,
            onClick = onToggleFavoritesFilter,
            leadingIcon = {
                AppIcon(
                    imageVector = if (showFavoritesOnly) AppIcons.Favorite else AppIcons.FavoriteBorder,
                    contentDescription = null,
                    size = ComponentSizes.iconSmall
                )
            },
            label = { Text(text = stringResource(R.string.tips_filter_favorites, favoriteCount)) }
        )
        TipCategory.entries.forEach { category ->
            FilterChip(
                selected = !showFavoritesOnly && selectedCategory == category,
                onClick = { onSelectCategory(category) },
                leadingIcon = {
                    AppIcon(
                        imageVector = category.icon(),
                        contentDescription = null,
                        size = ComponentSizes.iconSmall
                    )
                },
                label = { Text(text = category.displayName) }
            )
        }
    }
}

@Composable
private fun TipCard(
    tip: DailyTip,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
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
                            imageVector = tip.category.icon(),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            size = ComponentSizes.iconSmall
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(Spacing.xxs)
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = tip.category.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = tip.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                AppIconButton(
                    icon = if (isFavorite) AppIcons.Favorite else AppIcons.FavoriteBorder,
                    contentDescription = stringResource(
                        if (isFavorite) R.string.tips_remove_favorite else R.string.tips_add_favorite
                    ),
                    onClick = onToggleFavorite,
                    tint = if (isFavorite) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
            Text(
                text = tip.message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (tip.scienceNote.isNotBlank()) {
                ScienceRationaleLine(
                    text = tip.scienceNote,
                    labelColor = MaterialTheme.colorScheme.primary,
                    bodyColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ScienceRationaleLine(
    text: String,
    labelColor: androidx.compose.ui.graphics.Color,
    bodyColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    val label = stringResource(R.string.tips_science_label)
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = labelColor)) {
                append(label)
                append(": ")
            }
            append(text)
        },
        style = MaterialTheme.typography.bodySmall,
        color = bodyColor,
        modifier = modifier
    )
}

private fun TipCategory.icon(): ImageVector = when (this) {
    TipCategory.GREEN_BROWN_BALANCE -> AppIcons.Balance
    TipCategory.MOISTURE -> AppIcons.WaterDrop
    TipCategory.AIRFLOW -> AppIcons.Air
    TipCategory.TURNING -> AppIcons.Refresh
    TipCategory.UNSUITABLE_WASTE -> AppIcons.Block
    TipCategory.ODOUR_CONTROL -> AppIcons.Warning
    TipCategory.PEST_PREVENTION -> AppIcons.BugReport
    TipCategory.MATURITY -> AppIcons.CheckCircle
    TipCategory.LOCATION -> AppIcons.LocationOn
    TipCategory.HYGIENE -> AppIcons.Sanitizer
}

@Preview(showBackground = true)
@Composable
private fun TipsScreenPreview() {
    val getDailyTip = GetDailyTipUseCase()
    val all = getDailyTip.allTips()
    HomeManagementTheme(darkTheme = false, dynamicColor = false) {
        TipsScreen(
            uiState = TipsUiState(
                dailyTip = all.first(),
                allTips = all,
                favoriteTipIds = setOf(all.first().id, all[2].id)
            ),
            onSelectAll = {},
            onSelectCategory = {},
            onToggleFavoritesFilter = {},
            onToggleFavorite = {},
            onOpenCompostGuide = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TipsScreenDarkPreview() {
    val getDailyTip = GetDailyTipUseCase()
    val all = getDailyTip.allTips()
    HomeManagementTheme(darkTheme = true, dynamicColor = false) {
        TipsScreen(
            uiState = TipsUiState(
                dailyTip = all[2],
                allTips = all,
                favoriteTipIds = setOf(all[2].id),
                selectedCategory = TipCategory.MOISTURE
            ),
            onSelectAll = {},
            onSelectCategory = {},
            onToggleFavoritesFilter = {},
            onToggleFavorite = {},
            onOpenCompostGuide = {}
        )
    }
}
