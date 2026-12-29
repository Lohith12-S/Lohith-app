package com.homemanagement.composting.viewmodel

import com.homemanagement.composting.model.CompostSetupStep

/**
 * UI state for the interactive nine-step Composting Setup Guide screen.
 */
data class CompostSetupGuideUiState(
    val steps: List<CompostSetupStep> = emptyList(),
    val checkedItemIds: Set<String> = emptySet(),
    val expandedStepId: String? = null,
    val showResetDialog: Boolean = false
) {
    val totalSteps: Int get() = steps.size

    val totalChecklistItems: Int get() = steps.sumOf { it.checklist.size }

    val checkedChecklistItems: Int
        get() = steps.sumOf { step -> step.checklist.count { it.id in checkedItemIds } }

    val completedStepsCount: Int
        get() = steps.count { isStepCompleted(it) }

    val progressFraction: Float
        get() = if (totalChecklistItems == 0) 0f else checkedChecklistItems.toFloat() / totalChecklistItems

    fun isStepCompleted(step: CompostSetupStep): Boolean =
        step.checklist.isNotEmpty() && step.checklist.all { it.id in checkedItemIds }

    fun completedCountForStep(step: CompostSetupStep): Int =
        step.checklist.count { it.id in checkedItemIds }
}
