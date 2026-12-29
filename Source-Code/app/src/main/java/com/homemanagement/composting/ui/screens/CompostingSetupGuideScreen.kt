package com.homemanagement.composting.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.homemanagement.composting.R
import com.homemanagement.composting.model.CompostSetupStep
import com.homemanagement.composting.model.SetupChecklistItem
import com.homemanagement.composting.ui.components.SetupGuideHeroIllustration
import com.homemanagement.composting.ui.components.SetupStepIllustration
import com.homemanagement.composting.ui.components.buttons.AppTextButton
import com.homemanagement.composting.ui.components.buttons.PrimaryButton
import com.homemanagement.composting.ui.components.buttons.SecondaryButton
import com.homemanagement.composting.ui.components.cards.AppCard
import com.homemanagement.composting.ui.components.icons.AppIcon
import com.homemanagement.composting.ui.components.icons.AppIcons
import com.homemanagement.composting.ui.components.layout.ResponsiveContent
import com.homemanagement.composting.ui.components.progress.AppLinearProgressIndicator
import com.homemanagement.composting.ui.theme.ComponentSizes
import com.homemanagement.composting.ui.theme.HomeManagementTheme
import com.homemanagement.composting.ui.theme.Spacing
import com.homemanagement.composting.usecase.GetCompostSetupGuideUseCase
import com.homemanagement.composting.viewmodel.CompostSetupGuideUiState

/**
 * Interactive nine-step Composting Setup Guide with custom illustrations,
 * descriptions, practical tips, common mistakes, and locally saved completion checklists.
 * Avoids promising any fixed completion time.
 */
@Composable
fun CompostingSetupGuideScreen(
    uiState: CompostSetupGuideUiState,
    onToggleExpandedStep: (String) -> Unit,
    onSelectStep: (String) -> Unit,
    onToggleChecklistItem: (String) -> Unit,
    onToggleStepCompletion: (CompostSetupStep) -> Unit,
    onRequestReset: () -> Unit,
    onDismissReset: () -> Unit,
    onConfirmReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (uiState.showResetDialog) {
        AlertDialog(
            onDismissRequest = onDismissReset,
            title = { Text(text = stringResource(R.string.setup_guide_reset_title)) },
            text = { Text(text = stringResource(R.string.setup_guide_reset_message)) },
            confirmButton = {
                AppTextButton(
                    text = stringResource(R.string.setup_guide_reset_confirm),
                    onClick = onConfirmReset
                )
            },
            dismissButton = {
                AppTextButton(
                    text = stringResource(R.string.cancel),
                    onClick = onDismissReset
                )
            }
        )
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
                text = stringResource(R.string.setup_guide_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = stringResource(R.string.setup_guide_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            SetupGuideHeroCard()

            ChecklistProgressCard(
                uiState = uiState,
                onRequestReset = onRequestReset
            )

            NoFixedTimeNoticeCard()

            StepJumpStrip(
                steps = uiState.steps,
                expandedStepId = uiState.expandedStepId,
                isStepCompleted = uiState::isStepCompleted,
                onSelectStep = onSelectStep
            )

            uiState.steps.forEachIndexed { index, step ->
                val isExpanded = uiState.expandedStepId == step.id
                val isCompleted = uiState.isStepCompleted(step)
                val previousStep = uiState.steps.getOrNull(index - 1)
                val nextStep = uiState.steps.getOrNull(index + 1)

                SetupStepCard(
                    step = step,
                    checkedItemIds = uiState.checkedItemIds,
                    completedCount = uiState.completedCountForStep(step),
                    isCompleted = isCompleted,
                    isExpanded = isExpanded,
                    onToggleExpand = { onToggleExpandedStep(step.id) },
                    onToggleChecklistItem = onToggleChecklistItem,
                    onToggleStepCompletion = { onToggleStepCompletion(step) },
                    onPreviousStep = previousStep?.let { prev -> { onSelectStep(prev.id) } },
                    onNextStep = nextStep?.let { next -> { onSelectStep(next.id) } }
                )
            }
        }
    }
}

@Composable
private fun SetupGuideHeroCard(modifier: Modifier = Modifier) {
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
                    imageVector = AppIcons.Checklist,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    size = ComponentSizes.iconSmall
                )
                Text(
                    text = stringResource(R.string.setup_guide_hero_kicker),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Text(
                text = stringResource(R.string.setup_guide_hero_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = stringResource(R.string.setup_guide_hero_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            SetupGuideHeroIllustration(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .padding(top = Spacing.xs)
            )
        }
    }
}

@Composable
private fun ChecklistProgressCard(
    uiState: CompostSetupGuideUiState,
    onRequestReset: () -> Unit,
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
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.setup_guide_progress_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { heading() }
                )
                if (uiState.checkedChecklistItems > 0) {
                    AppTextButton(
                        text = stringResource(R.string.setup_guide_reset),
                        onClick = onRequestReset
                    )
                }
            }
            AppLinearProgressIndicator(
                progress = uiState.progressFraction,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = stringResource(
                    R.string.setup_guide_progress_summary,
                    uiState.completedStepsCount,
                    uiState.totalSteps,
                    uiState.checkedChecklistItems,
                    uiState.totalChecklistItems
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun NoFixedTimeNoticeCard(modifier: Modifier = Modifier) {
    AppCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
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
                imageVector = AppIcons.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                size = ComponentSizes.iconMedium,
                modifier = Modifier.padding(top = 2.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.xxs)
            ) {
                Text(
                    text = stringResource(R.string.setup_guide_no_fixed_time_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    text = stringResource(R.string.setup_guide_no_fixed_time_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }
    }
}

@Composable
private fun StepJumpStrip(
    steps: List<CompostSetupStep>,
    expandedStepId: String?,
    isStepCompleted: (CompostSetupStep) -> Boolean,
    onSelectStep: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        steps.forEach { step ->
            val selected = step.id == expandedStepId
            val completed = isStepCompleted(step)
            val containerColor = when {
                selected -> MaterialTheme.colorScheme.primary
                completed -> MaterialTheme.colorScheme.primaryContainer
                else -> MaterialTheme.colorScheme.surface
            }
            val contentColor = when {
                selected -> MaterialTheme.colorScheme.onPrimary
                completed -> MaterialTheme.colorScheme.onPrimaryContainer
                else -> MaterialTheme.colorScheme.onSurface
            }
            val border = if (selected || completed) {
                null
            } else {
                BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            }

            Surface(
                shape = CircleShape,
                color = containerColor,
                contentColor = contentColor,
                border = border,
                onClick = { onSelectStep(step.id) },
                modifier = Modifier.heightIn(min = 40.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                ) {
                    if (completed) {
                        AppIcon(
                            imageVector = AppIcons.CheckCircle,
                            contentDescription = null,
                            tint = contentColor,
                            size = 16.dp
                        )
                    }
                    Text(
                        text = step.stepNumber.toString(),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun SetupStepCard(
    step: CompostSetupStep,
    checkedItemIds: Set<String>,
    completedCount: Int,
    isCompleted: Boolean,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onToggleChecklistItem: (String) -> Unit,
    onToggleStepCompletion: () -> Unit,
    onPreviousStep: (() -> Unit)?,
    onNextStep: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val badgeContainer = if (isCompleted) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.primaryContainer
    }
    val badgeContent = if (isCompleted) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onPrimaryContainer
    }

    AppCard(
        modifier = modifier.fillMaxWidth(),
        border = if (isExpanded) {
            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        }
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header row (always visible, toggles expand/collapse)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(Spacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                Surface(
                    shape = CircleShape,
                    color = badgeContainer,
                    contentColor = badgeContent,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isCompleted) {
                            AppIcon(
                                imageVector = AppIcons.CheckCircle,
                                contentDescription = stringResource(R.string.setup_guide_step_done),
                                tint = badgeContent,
                                size = ComponentSizes.iconMedium
                            )
                        } else {
                            Text(
                                text = step.stepNumber.toString(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(Spacing.xxs)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                    ) {
                        Text(
                            text = stringResource(R.string.setup_guide_step_badge, step.stepNumber),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = if (isCompleted) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        ) {
                            Text(
                                text = if (isCompleted) {
                                    stringResource(R.string.setup_guide_step_done)
                                } else {
                                    stringResource(
                                        R.string.setup_guide_step_progress,
                                        completedCount,
                                        step.checklist.size
                                    )
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isCompleted) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = step.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = step.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                AppIcon(
                    imageVector = if (isExpanded) AppIcons.ExpandLess else AppIcons.ExpandMore,
                    contentDescription = stringResource(
                        if (isExpanded) {
                            R.string.setup_guide_collapse_desc
                        } else {
                            R.string.setup_guide_expand_desc
                        }
                    ),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = Spacing.md,
                            end = Spacing.md,
                            bottom = Spacing.md
                        ),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    // Illustrated header frame
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        SetupStepIllustration(
                            illustration = step.illustration,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(132.dp)
                                .padding(Spacing.sm)
                        )
                    }

                    // Description
                    Text(
                        text = step.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Interactive locally saved checklist
                    ChecklistSection(
                        items = step.checklist,
                        checkedItemIds = checkedItemIds,
                        onToggleItem = onToggleChecklistItem
                    )

                    // Practical tips
                    GuideBulletSection(
                        title = stringResource(R.string.setup_guide_tips_title),
                        bullets = step.practicalTips,
                        icon = AppIcons.Lightbulb,
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    // Common mistakes
                    GuideBulletSection(
                        title = stringResource(R.string.setup_guide_mistakes_title),
                        bullets = step.commonMistakes,
                        icon = AppIcons.Warning,
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    )

                    // Mark entire step done / undone
                    if (isCompleted) {
                        SecondaryButton(
                            text = stringResource(R.string.setup_guide_mark_undone),
                            onClick = onToggleStepCompletion,
                            modifier = Modifier.fillMaxWidth(),
                            icon = AppIcons.RestartAlt
                        )
                    } else {
                        PrimaryButton(
                            text = stringResource(R.string.setup_guide_mark_done),
                            onClick = onToggleStepCompletion,
                            modifier = Modifier.fillMaxWidth(),
                            icon = AppIcons.CheckCircle
                        )
                    }

                    // Prev / Next step navigation
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (onPreviousStep != null) {
                            AppTextButton(
                                text = stringResource(R.string.setup_guide_prev_step),
                                onClick = onPreviousStep
                            )
                        } else {
                            Spacer(modifier = Modifier.size(1.dp))
                        }

                        if (onNextStep != null) {
                            AppTextButton(
                                text = stringResource(R.string.setup_guide_next_step),
                                onClick = onNextStep
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChecklistSection(
    items: List<SetupChecklistItem>,
    checkedItemIds: Set<String>,
    onToggleItem: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = Spacing.sm, horizontal = Spacing.xs),
            verticalArrangement = Arrangement.spacedBy(Spacing.xxs)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xxs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
            ) {
                AppIcon(
                    imageVector = AppIcons.Checklist,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    size = ComponentSizes.iconSmall
                )
                Text(
                    text = stringResource(R.string.setup_guide_checklist_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            items.forEach { item ->
                val checked = item.id in checkedItemIds
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .clickable(
                            role = Role.Checkbox,
                            onClick = { onToggleItem(item.id) }
                        )
                        .heightIn(min = ComponentSizes.minTouchTarget)
                        .padding(horizontal = Spacing.xs, vertical = Spacing.xxs),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = null
                    )
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.bodySmall.copy(
                            textDecoration = if (checked) {
                                TextDecoration.LineThrough
                            } else {
                                TextDecoration.None
                            }
                        ),
                        color = if (checked) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun GuideBulletSection(
    title: String,
    bullets: List<String>,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color,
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
            bullets.forEach { bullet ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.bodyMedium,
                        color = contentColor
                    )
                    Text(
                        text = bullet,
                        style = MaterialTheme.typography.bodySmall,
                        color = contentColor,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

/**
 * Compact banner card linking to the interactive nine-step setup guide with live progress.
 */
@Composable
fun SetupGuideEntryCard(
    completedSteps: Int,
    totalSteps: Int,
    onOpenGuide: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppCard(
        onClick = onOpenGuide,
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
                            imageVector = AppIcons.Checklist,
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
                        text = stringResource(R.string.setup_guide_entry_card_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = stringResource(
                            R.string.setup_guide_entry_card_progress,
                            completedSteps,
                            totalSteps
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                AppIcon(
                    imageVector = AppIcons.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Text(
                text = stringResource(R.string.setup_guide_entry_card_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            AppLinearProgressIndicator(
                progress = if (totalSteps == 0) 0f else completedSteps.toFloat() / totalSteps,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CompostingSetupGuideScreenPreview() {
    val steps = GetCompostSetupGuideUseCase()()
    HomeManagementTheme(darkTheme = false, dynamicColor = false) {
        CompostingSetupGuideScreen(
            uiState = CompostSetupGuideUiState(
                steps = steps,
                checkedItemIds = steps.first().checklist.map { it.id }.toSet(),
                expandedStepId = steps[1].id
            ),
            onToggleExpandedStep = {},
            onSelectStep = {},
            onToggleChecklistItem = {},
            onToggleStepCompletion = {},
            onRequestReset = {},
            onDismissReset = {},
            onConfirmReset = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CompostingSetupGuideScreenDarkPreview() {
    val steps = GetCompostSetupGuideUseCase()()
    HomeManagementTheme(darkTheme = true, dynamicColor = false) {
        CompostingSetupGuideScreen(
            uiState = CompostSetupGuideUiState(
                steps = steps,
                checkedItemIds = steps.first().checklist.map { it.id }.toSet(),
                expandedStepId = steps.first().id
            ),
            onToggleExpandedStep = {},
            onSelectStep = {},
            onToggleChecklistItem = {},
            onToggleStepCompletion = {},
            onRequestReset = {},
            onDismissReset = {},
            onConfirmReset = {}
        )
    }
}
