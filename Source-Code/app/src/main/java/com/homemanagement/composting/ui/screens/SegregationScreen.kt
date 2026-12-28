package com.homemanagement.composting.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.homemanagement.composting.model.SegregationCategory
import com.homemanagement.composting.model.SegregationItem
import com.homemanagement.composting.model.SegregationItemIcon
import com.homemanagement.composting.ui.components.SegregationCategoryIllustration
import com.homemanagement.composting.ui.components.SegregationHeroIllustration
import com.homemanagement.composting.ui.components.SegregationRatioBar
import com.homemanagement.composting.ui.components.cards.AppCard
import com.homemanagement.composting.ui.components.icons.AppIcon
import com.homemanagement.composting.ui.components.icons.AppIcons
import com.homemanagement.composting.ui.components.layout.ResponsiveContent
import com.homemanagement.composting.ui.theme.ComponentSizes
import com.homemanagement.composting.ui.theme.HomeManagementTheme
import com.homemanagement.composting.ui.theme.Spacing
import com.homemanagement.composting.usecase.GetSegregationGuideUseCase

/**
 * Educational waste segregation guide. Combines an illustrated greens-vs-browns
 * primer, a filterable categorised material list (suitable greens and browns,
 * restricted materials for specialized systems, and items to avoid), plus
 * practical handling habits. Each material explains suitability, handling and why.
 */
@Composable
fun SegregationScreen(
    items: List<SegregationItem>,
    modifier: Modifier = Modifier
) {
    var selectedCategoryName by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedCategory = selectedCategoryName?.let { name ->
        SegregationCategory.entries.firstOrNull { it.name == name }
    }
    val visibleCategories = selectedCategory?.let { listOf(it) } ?: SegregationCategory.entries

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

            SegregationHeroCard()

            GreenBrownSection()

            SpecializedSystemsCallout()

            Text(
                text = stringResource(R.string.segregation_explore_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = stringResource(R.string.segregation_explore_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            SegregationCategoryFilters(
                items = items,
                selectedCategory = selectedCategory,
                onCategorySelected = { category -> selectedCategoryName = category?.name }
            )

            visibleCategories.forEach { category ->
                val categoryItems = items.filter { it.category == category }
                if (categoryItems.isNotEmpty()) {
                    SegregationCategorySection(category = category, items = categoryItems)
                }
            }

            SmartSortingHabitsCard()
        }
    }
}

@Composable
private fun SegregationHeroCard(modifier: Modifier = Modifier) {
    AppCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        border = null,
        elevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
            ) {
                AppIcon(
                    imageVector = AppIcons.Recycling,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    size = ComponentSizes.iconSmall
                )
                Text(
                    text = stringResource(R.string.segregation_hero_kicker),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Text(
                text = stringResource(R.string.segregation_hero_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = stringResource(R.string.segregation_hero_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
                    .padding(top = Spacing.xs)
            ) {
                SegregationHeroIllustration(modifier = Modifier.fillMaxSize())
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Text(
                        text = stringResource(R.string.segregation_hero_greens_badge),
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs)
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                ) {
                    Text(
                        text = stringResource(R.string.segregation_hero_browns_badge),
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs)
                    )
                }
            }
        }
    }
}

@Composable
private fun GreenBrownSection(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        Text(
            text = stringResource(R.string.segregation_balance_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() }
        )
        Text(
            text = stringResource(R.string.segregation_balance_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        MaterialGuideCard(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            icon = AppIcons.Eco,
            iconTint = MaterialTheme.colorScheme.primary,
            kicker = stringResource(R.string.segregation_greens_tag),
            title = stringResource(R.string.segregation_greens_heading),
            body = stringResource(R.string.segregation_greens_body),
            rows = listOf(
                GuideRow(
                    label = stringResource(R.string.segregation_suitable_label),
                    text = stringResource(R.string.segregation_greens_suitable)
                ),
                GuideRow(
                    label = stringResource(R.string.segregation_handling_label),
                    text = stringResource(R.string.segregation_greens_handling)
                ),
                GuideRow(
                    label = stringResource(R.string.segregation_reason_label),
                    text = stringResource(R.string.segregation_greens_reason)
                )
            )
        )

        MaterialGuideCard(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            icon = AppIcons.Yard,
            iconTint = MaterialTheme.colorScheme.secondary,
            kicker = stringResource(R.string.segregation_browns_tag),
            title = stringResource(R.string.segregation_browns_heading),
            body = stringResource(R.string.segregation_browns_body),
            rows = listOf(
                GuideRow(
                    label = stringResource(R.string.segregation_suitable_label),
                    text = stringResource(R.string.segregation_browns_suitable)
                ),
                GuideRow(
                    label = stringResource(R.string.segregation_handling_label),
                    text = stringResource(R.string.segregation_browns_handling)
                ),
                GuideRow(
                    label = stringResource(R.string.segregation_reason_label),
                    text = stringResource(R.string.segregation_browns_reason)
                )
            )
        )

        RatioRuleCard()
    }
}

private data class GuideRow(
    val label: String,
    val text: String
)

@Composable
private fun MaterialGuideCard(
    containerColor: Color,
    contentColor: Color,
    icon: ImageVector,
    iconTint: Color,
    kicker: String,
    title: String,
    body: String,
    rows: List<GuideRow>,
    modifier: Modifier = Modifier
) {
    AppCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = containerColor,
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
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        AppIcon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = iconTint
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(Spacing.xxs)
                ) {
                    Text(
                        text = kicker,
                        style = MaterialTheme.typography.labelSmall,
                        color = contentColor
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = contentColor,
                        modifier = Modifier.semantics { heading() }
                    )
                }
            }
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = contentColor,
                modifier = Modifier.padding(top = Spacing.xxs)
            )
            rows.forEach { row ->
                GuidanceLine(
                    label = row.label,
                    text = row.text,
                    labelColor = contentColor,
                    textColor = contentColor
                )
            }
        }
    }
}

@Composable
private fun RatioRuleCard(modifier: Modifier = Modifier) {
    AppCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.tertiaryContainer,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    AppIcon(
                        imageVector = AppIcons.Balance,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.xxs)
            ) {
                Text(
                    text = stringResource(R.string.segregation_ratio_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { heading() }
                )
                SegregationRatioBar(modifier = Modifier.padding(vertical = Spacing.xxs))
                Text(
                    text = stringResource(R.string.segregation_ratio_tip),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(R.string.segregation_rule_troubleshoot),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SpecializedSystemsCallout(modifier: Modifier = Modifier) {
    AppCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        AppIcon(
                            imageVector = AppIcons.Compost,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.segregation_specialized_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier
                        .weight(1f)
                        .semantics { heading() }
                )
            }
            Text(
                text = stringResource(R.string.segregation_specialized_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
        }
    }
}

@Composable
private fun SegregationCategoryFilters(
    items: List<SegregationItem>,
    selectedCategory: SegregationCategory?,
    onCategorySelected: (SegregationCategory?) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        FilterChip(
            selected = selectedCategory == null,
            onClick = { onCategorySelected(null) },
            label = {
                Text(
                    text = stringResource(
                        R.string.segregation_filter_option,
                        stringResource(R.string.segregation_filter_all),
                        items.size
                    )
                )
            },
            leadingIcon = {
                AppIcon(
                    imageVector = AppIcons.Category,
                    contentDescription = null,
                    size = ComponentSizes.iconSmall
                )
            }
        )
        SegregationCategory.entries.forEach { category ->
            FilterChip(
                selected = selectedCategory == category,
                onClick = { onCategorySelected(category) },
                label = {
                    Text(
                        text = stringResource(
                            R.string.segregation_filter_option,
                            stringResource(category.filterLabelRes()),
                            items.count { it.category == category }
                        )
                    )
                },
                leadingIcon = {
                    AppIcon(
                        imageVector = category.icon(),
                        contentDescription = null,
                        size = ComponentSizes.iconSmall
                    )
                }
            )
        }
    }
}

@Composable
private fun SegregationCategorySection(
    category: SegregationCategory,
    items: List<SegregationItem>,
    modifier: Modifier = Modifier
) {
    val containerColor = category.containerColor()
    val contentColor = category.contentColor()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            SegregationCategoryIllustration(
                category = category,
                modifier = Modifier.size(48.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.xxs)
            ) {
                Text(
                    text = stringResource(category.titleRes()),
                    style = MaterialTheme.typography.titleLarge,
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

        AppCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = containerColor,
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
                    imageVector = category.guidanceIcon(),
                    contentDescription = null,
                    tint = contentColor,
                    size = ComponentSizes.iconSmall,
                    modifier = Modifier.padding(top = 2.dp)
                )
                Text(
                    text = stringResource(category.guidanceRes()),
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        items.forEach { item ->
            SegregationItemCard(
                item = item,
                category = category,
                containerColor = containerColor,
                contentColor = contentColor
            )
        }
    }
}

@Composable
private fun SegregationItemCard(
    item: SegregationItem,
    category: SegregationCategory,
    containerColor: Color,
    contentColor: Color,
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
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    shape = CircleShape,
                    color = containerColor,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        AppIcon(
                            imageVector = item.icon.imageVector(),
                            contentDescription = null,
                            tint = contentColor
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(Spacing.xxs)
                ) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                shape = MaterialTheme.shapes.small,
                color = containerColor,
                contentColor = contentColor
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = Spacing.sm, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                ) {
                    AppIcon(
                        imageVector = category.statusIcon(),
                        contentDescription = null,
                        tint = contentColor,
                        size = ComponentSizes.iconSmall
                    )
                    Text(
                        text = item.suitability,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            GuidanceLine(
                label = stringResource(R.string.segregation_handling_label),
                text = item.handling,
                labelColor = contentColor,
                textColor = MaterialTheme.colorScheme.onSurface
            )
            GuidanceLine(
                label = stringResource(R.string.segregation_reason_label),
                text = item.reason,
                labelColor = contentColor,
                textColor = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun GuidanceLine(
    label: String,
    text: String,
    labelColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = labelColor)) {
                append(label)
                append(": ")
            }
            append(text)
        },
        style = MaterialTheme.typography.bodySmall,
        color = textColor,
        modifier = modifier
    )
}

private data class HabitTip(
    @StringRes val titleRes: Int,
    @StringRes val bodyRes: Int,
    val icon: ImageVector
)

@Composable
private fun SmartSortingHabitsCard(modifier: Modifier = Modifier) {
    val tips = listOf(
        HabitTip(
            titleRes = R.string.segregation_habit_chop_title,
            bodyRes = R.string.segregation_habit_chop_body,
            icon = AppIcons.ContentCut
        ),
        HabitTip(
            titleRes = R.string.segregation_habit_bury_title,
            bodyRes = R.string.segregation_habit_bury_body,
            icon = AppIcons.Compost
        ),
        HabitTip(
            titleRes = R.string.segregation_habit_moisture_title,
            bodyRes = R.string.segregation_habit_moisture_body,
            icon = AppIcons.WaterDrop
        ),
        HabitTip(
            titleRes = R.string.segregation_habit_air_title,
            bodyRes = R.string.segregation_habit_air_body,
            icon = AppIcons.Air
        ),
        HabitTip(
            titleRes = R.string.segregation_habit_doubt_title,
            bodyRes = R.string.segregation_habit_doubt_body,
            icon = AppIcons.Info
        )
    )

    AppCard(modifier = modifier.fillMaxWidth()) {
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
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(44.dp)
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
                        text = stringResource(R.string.segregation_habits_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = stringResource(R.string.segregation_habits_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            tips.forEach { tip ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(modifier = Modifier.padding(top = 1.dp)) {
                        AppIcon(
                            imageVector = tip.icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            size = ComponentSizes.iconSmall
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(Spacing.xxs)
                    ) {
                        Text(
                            text = stringResource(tip.titleRes),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(tip.bodyRes),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SegregationCategory.containerColor(): Color = when (this) {
    SegregationCategory.GREENS -> MaterialTheme.colorScheme.primaryContainer
    SegregationCategory.BROWNS -> MaterialTheme.colorScheme.secondaryContainer
    SegregationCategory.RESTRICTED -> MaterialTheme.colorScheme.tertiaryContainer
    SegregationCategory.AVOID -> MaterialTheme.colorScheme.errorContainer
}

@Composable
private fun SegregationCategory.contentColor(): Color = when (this) {
    SegregationCategory.GREENS -> MaterialTheme.colorScheme.onPrimaryContainer
    SegregationCategory.BROWNS -> MaterialTheme.colorScheme.onSecondaryContainer
    SegregationCategory.RESTRICTED -> MaterialTheme.colorScheme.onTertiaryContainer
    SegregationCategory.AVOID -> MaterialTheme.colorScheme.onErrorContainer
}

@StringRes
private fun SegregationCategory.titleRes(): Int = when (this) {
    SegregationCategory.GREENS -> R.string.segregation_greens_title
    SegregationCategory.BROWNS -> R.string.segregation_browns_title
    SegregationCategory.RESTRICTED -> R.string.segregation_restricted_title
    SegregationCategory.AVOID -> R.string.segregation_avoid_title
}

@StringRes
private fun SegregationCategory.subtitleRes(): Int = when (this) {
    SegregationCategory.GREENS -> R.string.segregation_greens_subtitle
    SegregationCategory.BROWNS -> R.string.segregation_browns_subtitle
    SegregationCategory.RESTRICTED -> R.string.segregation_restricted_subtitle
    SegregationCategory.AVOID -> R.string.segregation_avoid_subtitle
}

@StringRes
private fun SegregationCategory.guidanceRes(): Int = when (this) {
    SegregationCategory.GREENS -> R.string.segregation_greens_guidance
    SegregationCategory.BROWNS -> R.string.segregation_browns_guidance
    SegregationCategory.RESTRICTED -> R.string.segregation_restricted_guidance
    SegregationCategory.AVOID -> R.string.segregation_avoid_guidance
}

@StringRes
private fun SegregationCategory.filterLabelRes(): Int = when (this) {
    SegregationCategory.GREENS -> R.string.segregation_filter_greens
    SegregationCategory.BROWNS -> R.string.segregation_filter_browns
    SegregationCategory.RESTRICTED -> R.string.segregation_filter_restricted
    SegregationCategory.AVOID -> R.string.segregation_filter_avoid
}

private fun SegregationCategory.icon(): ImageVector = when (this) {
    SegregationCategory.GREENS -> AppIcons.Eco
    SegregationCategory.BROWNS -> AppIcons.Yard
    SegregationCategory.RESTRICTED -> AppIcons.Warning
    SegregationCategory.AVOID -> AppIcons.Block
}

private fun SegregationCategory.guidanceIcon(): ImageVector = when (this) {
    SegregationCategory.GREENS -> AppIcons.Info
    SegregationCategory.BROWNS -> AppIcons.Info
    SegregationCategory.RESTRICTED -> AppIcons.Warning
    SegregationCategory.AVOID -> AppIcons.Block
}

private fun SegregationCategory.statusIcon(): ImageVector = when (this) {
    SegregationCategory.GREENS -> AppIcons.CheckCircle
    SegregationCategory.BROWNS -> AppIcons.CheckCircle
    SegregationCategory.RESTRICTED -> AppIcons.Warning
    SegregationCategory.AVOID -> AppIcons.Block
}

private fun SegregationItemIcon.imageVector(): ImageVector = when (this) {
    SegregationItemIcon.VEGETABLE_PEELS -> AppIcons.Vegetable
    SegregationItemIcon.FRUIT_PEELS -> AppIcons.Fruit
    SegregationItemIcon.COFFEE_GROUNDS -> AppIcons.Coffee
    SegregationItemIcon.TEA_LEAVES -> AppIcons.Tea
    SegregationItemIcon.EGGSHELLS -> AppIcons.Egg
    SegregationItemIcon.GARDEN_WASTE -> AppIcons.Grass
    SegregationItemIcon.DRY_LEAVES -> AppIcons.Yard
    SegregationItemIcon.CARDBOARD_PAPER -> AppIcons.Paper
    SegregationItemIcon.STRAW_HAY -> AppIcons.Straw
    SegregationItemIcon.SAWDUST -> AppIcons.Sawdust
    SegregationItemIcon.MEAT -> AppIcons.Meat
    SegregationItemIcon.FISH -> AppIcons.Fish
    SegregationItemIcon.DAIRY -> AppIcons.Dairy
    SegregationItemIcon.COOKING_OILS -> AppIcons.Oil
    SegregationItemIcon.PLASTIC -> AppIcons.Plastic
    SegregationItemIcon.GLASS -> AppIcons.Glass
    SegregationItemIcon.METAL -> AppIcons.Metal
    SegregationItemIcon.CHEMICALS -> AppIcons.Chemicals
    SegregationItemIcon.PET_WASTE -> AppIcons.Pets
    SegregationItemIcon.DISEASED_PLANTS -> AppIcons.BugReport
}

@Preview(showBackground = true)
@Composable
private fun SegregationScreenPreview() {
    HomeManagementTheme(darkTheme = false, dynamicColor = false) {
        SegregationScreen(items = GetSegregationGuideUseCase()())
    }
}

@Preview(showBackground = true)
@Composable
private fun SegregationScreenDarkPreview() {
    HomeManagementTheme(darkTheme = true, dynamicColor = false) {
        SegregationScreen(items = GetSegregationGuideUseCase()())
    }
}
