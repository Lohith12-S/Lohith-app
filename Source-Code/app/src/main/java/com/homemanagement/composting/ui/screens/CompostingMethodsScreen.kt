package com.homemanagement.composting.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.homemanagement.composting.R
import com.homemanagement.composting.model.AcceptableWasteComparisonRow
import com.homemanagement.composting.model.CompostingMethod
import com.homemanagement.composting.model.CompostingMethodComparisonRow
import com.homemanagement.composting.model.CompostingMethodGuide
import com.homemanagement.composting.model.CompostingMethodsGuideBundle
import com.homemanagement.composting.model.WasteAcceptanceLevel
import com.homemanagement.composting.ui.components.CompostingMethodIllustration
import com.homemanagement.composting.ui.components.buttons.PrimaryButton
import com.homemanagement.composting.ui.components.buttons.SecondaryButton
import com.homemanagement.composting.ui.components.cards.AppCard
import com.homemanagement.composting.ui.components.icons.AppIcon
import com.homemanagement.composting.ui.components.icons.AppIcons
import com.homemanagement.composting.ui.components.layout.ResponsiveContent
import com.homemanagement.composting.ui.theme.ComponentSizes
import com.homemanagement.composting.ui.theme.HomeManagementTheme
import com.homemanagement.composting.ui.theme.Spacing
import com.homemanagement.composting.usecase.GetCompostingMethodsGuideUseCase
import com.homemanagement.composting.viewmodel.CompostingMethodsUiState

/**
 * Detailed educational screen covering Compost bin, Bucket composting,
 * Vermicomposting and Terrace composting, with side-by-side comparison,
 * acceptable-waste differences and locally saved preferred-method selection.
 */
@Composable
fun CompostingMethodsScreen(
    uiState: CompostingMethodsUiState,
    onInspectMethod: (CompostingMethod) -> Unit,
    onSelectPreferredMethod: (CompostingMethod) -> Unit,
    snackbarHostState: SnackbarHostState,
    onMessageShown: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(uiState.message) {
        val message = uiState.message
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onMessageShown()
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
                text = stringResource(R.string.methods_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = stringResource(R.string.methods_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            SavedMethodBanner(savedGuide = uiState.savedGuide)

            Text(
                text = stringResource(R.string.methods_selector_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = stringResource(R.string.methods_selector_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            MethodSelectorStrip(
                guides = uiState.guides,
                activeMethod = uiState.activeDetailMethod,
                savedMethod = uiState.savedMethod,
                onInspectMethod = onInspectMethod
            )

            uiState.activeGuide?.let { guide ->
                MethodDetailCard(
                    guide = guide,
                    isSaved = guide.method == uiState.savedMethod,
                    isSaving = uiState.isSaving,
                    onSelectPreferred = { onSelectPreferredMethod(guide.method) }
                )
            }

            MethodComparisonCard(
                rows = uiState.comparisonRows,
                savedMethod = uiState.savedMethod,
                onInspectMethod = onInspectMethod
            )

            AcceptableWasteDifferencesCard(
                rows = uiState.acceptableWasteRows,
                savedMethod = uiState.savedMethod
            )
        }
    }
}

@Composable
private fun SavedMethodBanner(
    savedGuide: CompostingMethodGuide?,
    modifier: Modifier = Modifier
) {
    if (savedGuide == null) return
    AppCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        border = null,
        elevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.size(64.dp)
            ) {
                CompostingMethodIllustration(
                    method = savedGuide.method,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(Spacing.xs)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.xxs)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                ) {
                    AppIcon(
                        imageVector = AppIcons.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        size = ComponentSizes.iconSmall
                    )
                    Text(
                        text = stringResource(R.string.methods_saved_kicker),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Text(
                    text = savedGuide.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = savedGuide.tagline,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun MethodSelectorStrip(
    guides: List<CompostingMethodGuide>,
    activeMethod: CompostingMethod,
    savedMethod: CompostingMethod,
    onInspectMethod: (CompostingMethod) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        guides.chunked(2).forEach { rowGuides ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                rowGuides.forEach { guide ->
                    val isActive = guide.method == activeMethod
                    val isSaved = guide.method == savedMethod
                    AppCard(
                        onClick = { onInspectMethod(guide.method) },
                        modifier = Modifier.weight(1f),
                        containerColor = if (isActive) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        border = if (isActive) {
                            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                        } else {
                            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(Spacing.sm),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                CompostingMethodIllustration(
                                    method = guide.method,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(68.dp)
                                )
                                if (isSaved) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(22.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            AppIcon(
                                                imageVector = AppIcons.CheckCircle,
                                                contentDescription = stringResource(R.string.methods_saved_badge),
                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                size = 14.dp
                                            )
                                        }
                                    }
                                }
                            }
                            Text(
                                text = guide.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = guide.spaceNeeded,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MethodDetailCard(
    guide: CompostingMethodGuide,
    isSaved: Boolean,
    isSaving: Boolean,
    onSelectPreferred: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                CompostingMethodIllustration(
                    method = guide.method,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .padding(Spacing.sm)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    Text(
                        text = guide.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { heading() }
                    )
                    if (isSaved) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ) {
                            Text(
                                text = stringResource(R.string.methods_saved_badge),
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = Spacing.sm, vertical = 4.dp)
                            )
                        }
                    }
                }
                Text(
                    text = guide.tagline,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
            ) {
                MethodStatPill(
                    label = stringResource(R.string.methods_space_label),
                    value = guide.spaceNeeded,
                    modifier = Modifier.weight(1f)
                )
                MethodStatPill(
                    label = stringResource(R.string.methods_effort_label),
                    value = guide.effortLevel,
                    modifier = Modifier.weight(1f)
                )
                MethodStatPill(
                    label = stringResource(R.string.methods_scale_label),
                    value = guide.scaleLabel,
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = guide.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (isSaved) {
                SecondaryButton(
                    text = stringResource(R.string.methods_selected_button),
                    onClick = {},
                    enabled = false,
                    icon = AppIcons.CheckCircle,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                PrimaryButton(
                    text = stringResource(R.string.methods_use_this_button),
                    onClick = onSelectPreferred,
                    loading = isSaving,
                    icon = AppIcons.CheckCircle,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            MethodSectionBlock(
                title = stringResource(R.string.methods_conditions_title),
                items = guide.suitableConditions,
                icon = AppIcons.Info
            )
            MethodSectionBlock(
                title = stringResource(R.string.methods_materials_title),
                items = guide.materialsNeeded,
                icon = AppIcons.Category
            )
            MethodSectionBlock(
                title = stringResource(R.string.methods_setup_title),
                items = guide.setupSteps,
                icon = AppIcons.Checklist,
                numbered = true
            )
            MethodSectionBlock(
                title = stringResource(R.string.methods_maintenance_title),
                items = guide.maintenance,
                icon = AppIcons.Refresh
            )

            MethodTonalBlock(
                title = stringResource(R.string.methods_advantages_title),
                items = guide.advantages,
                icon = AppIcons.CheckCircle,
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
            MethodTonalBlock(
                title = stringResource(R.string.methods_limitations_title),
                items = guide.limitations,
                icon = AppIcons.Warning,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
            )
            MethodTonalBlock(
                title = stringResource(R.string.methods_suitable_waste_title),
                items = guide.suitableWaste,
                icon = AppIcons.Eco,
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            )
            MethodTonalBlock(
                title = stringResource(R.string.methods_avoid_waste_title),
                items = guide.restrictedOrAvoidWaste,
                icon = AppIcons.Block,
                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                contentColor = MaterialTheme.colorScheme.onErrorContainer
            )
        }
    }
}

@Composable
private fun MethodStatPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MethodSectionBlock(
    title: String,
    items: List<String>,
    icon: ImageVector,
    numbered: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.xs)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            AppIcon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                size = ComponentSizes.iconSmall
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        items.forEachIndexed { index, item ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = if (numbered) "${index + 1}." else "•",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = item,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MethodTonalBlock(
    title: String,
    items: List<String>,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = containerColor,
        contentColor = contentColor,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
            ) {
                AppIcon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    size = ComponentSizes.iconSmall
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = contentColor
                )
            }
            items.forEach { item ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.bodySmall,
                        color = contentColor
                    )
                    Text(
                        text = item,
                        style = MaterialTheme.typography.bodySmall,
                        color = contentColor,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun MethodComparisonCard(
    rows: List<CompostingMethodComparisonRow>,
    savedMethod: CompostingMethod,
    onInspectMethod: (CompostingMethod) -> Unit,
    modifier: Modifier = Modifier
) {
    val methods = CompostingMethodsGuideBundle.GUIDED_METHODS
    val labelWidth = 112.dp
    val colWidth = 128.dp

    AppCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            Text(
                text = stringResource(R.string.methods_comparison_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = stringResource(R.string.methods_comparison_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(Spacing.xs)
            ) {
                // Header row
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.width(labelWidth)
                    ) {
                        Text(
                            text = stringResource(R.string.methods_comparison_attribute),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(Spacing.sm)
                        )
                    }
                    methods.forEach { method ->
                        val isSaved = method == savedMethod
                        Surface(
                            onClick = { onInspectMethod(method) },
                            shape = MaterialTheme.shapes.small,
                            color = if (isSaved) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            contentColor = if (isSaved) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            modifier = Modifier.width(colWidth)
                        ) {
                            Text(
                                text = method.shortLabel(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(Spacing.sm)
                            )
                        }
                    }
                }

                // Data rows
                rows.forEachIndexed { index, row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        Text(
                            text = row.attribute,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .width(labelWidth)
                                .padding(horizontal = Spacing.sm, vertical = Spacing.xs)
                        )
                        methods.forEach { method ->
                            val isSaved = method == savedMethod
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = if (isSaved) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                } else {
                                    Color.Transparent
                                },
                                modifier = Modifier.width(colWidth)
                            ) {
                                Text(
                                    text = row.values[method].orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs)
                                )
                            }
                        }
                    }
                    if (index < rows.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun AcceptableWasteDifferencesCard(
    rows: List<AcceptableWasteComparisonRow>,
    savedMethod: CompostingMethod,
    modifier: Modifier = Modifier
) {
    val methods = CompostingMethodsGuideBundle.GUIDED_METHODS

    AppCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            Text(
                text = stringResource(R.string.methods_acceptable_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = stringResource(R.string.methods_acceptable_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Color-coded legend
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                WasteAcceptanceLevel.entries.forEach { level ->
                    AcceptanceBadge(level = level, label = level.label)
                }
            }

            rows.forEachIndexed { index, row ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = Spacing.xs),
                    verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                ) {
                    Text(
                        text = row.material,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                    ) {
                        methods.forEach { method ->
                            val level = row.ratings[method] ?: WasteAcceptanceLevel.AVOID
                            val isSaved = method == savedMethod
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = level.containerColor(),
                                border = if (isSaved) {
                                    BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                                } else {
                                    null
                                }
                            ) {
                                Text(
                                    text = "${method.shortLabel()}: ${level.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = level.contentColor(),
                                    modifier = Modifier.padding(horizontal = Spacing.sm, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = row.explanation,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (index < rows.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    }
}

@Composable
private fun AcceptanceBadge(
    level: WasteAcceptanceLevel,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = level.containerColor(),
        contentColor = level.contentColor(),
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = Spacing.sm, vertical = 3.dp)
        )
    }
}

@Composable
private fun WasteAcceptanceLevel.containerColor(): Color = when (this) {
    WasteAcceptanceLevel.SUITABLE -> MaterialTheme.colorScheme.primaryContainer
    WasteAcceptanceLevel.LIMITED -> MaterialTheme.colorScheme.tertiaryContainer
    WasteAcceptanceLevel.AVOID -> MaterialTheme.colorScheme.errorContainer
}

@Composable
private fun WasteAcceptanceLevel.contentColor(): Color = when (this) {
    WasteAcceptanceLevel.SUITABLE -> MaterialTheme.colorScheme.onPrimaryContainer
    WasteAcceptanceLevel.LIMITED -> MaterialTheme.colorScheme.onTertiaryContainer
    WasteAcceptanceLevel.AVOID -> MaterialTheme.colorScheme.onErrorContainer
}

private fun CompostingMethod.shortLabel(): String = when (this) {
    CompostingMethod.COMPOST_BIN -> "Bin"
    CompostingMethod.BUCKET -> "Bucket"
    CompostingMethod.VERMICOMPOST -> "Vermi"
    CompostingMethod.TERRACE -> "Terrace"
    else -> displayName
}

/**
 * Entry banner card linking to the Composting Methods screen with the user's saved choice.
 */
@Composable
fun CompostingMethodsEntryCard(
    savedMethodName: String,
    onOpenMethods: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppCard(
        onClick = onOpenMethods,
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
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    AppIcon(
                        imageVector = AppIcons.Compost,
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
                    text = stringResource(R.string.methods_entry_card_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    text = stringResource(R.string.methods_entry_card_saved, savedMethodName),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = stringResource(R.string.methods_entry_card_body),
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

@Preview(showBackground = true)
@Composable
private fun CompostingMethodsScreenPreview() {
    val bundle = GetCompostingMethodsGuideUseCase()()
    val snackbar = remember { SnackbarHostState() }
    HomeManagementTheme(darkTheme = false, dynamicColor = false) {
        CompostingMethodsScreen(
            uiState = CompostingMethodsUiState(
                guides = bundle.guides,
                comparisonRows = bundle.comparisonRows,
                acceptableWasteRows = bundle.acceptableWasteRows,
                savedMethod = CompostingMethod.COMPOST_BIN,
                activeDetailMethod = CompostingMethod.VERMICOMPOST
            ),
            onInspectMethod = {},
            onSelectPreferredMethod = {},
            snackbarHostState = snackbar,
            onMessageShown = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CompostingMethodsScreenDarkPreview() {
    val bundle = GetCompostingMethodsGuideUseCase()()
    val snackbar = remember { SnackbarHostState() }
    HomeManagementTheme(darkTheme = true, dynamicColor = false) {
        CompostingMethodsScreen(
            uiState = CompostingMethodsUiState(
                guides = bundle.guides,
                comparisonRows = bundle.comparisonRows,
                acceptableWasteRows = bundle.acceptableWasteRows,
                savedMethod = CompostingMethod.TERRACE,
                activeDetailMethod = CompostingMethod.TERRACE
            ),
            onInspectMethod = {},
            onSelectPreferredMethod = {},
            snackbarHostState = snackbar,
            onMessageShown = {}
        )
    }
}
