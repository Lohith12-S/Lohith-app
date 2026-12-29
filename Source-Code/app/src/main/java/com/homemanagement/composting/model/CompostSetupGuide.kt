package com.homemanagement.composting.model

/**
 * Illustration key for each of the nine interactive composting setup steps.
 */
enum class SetupGuideIllustration {
    SELECT_CONTAINER,
    CHOOSE_LOCATION,
    FIRST_BROWN_LAYER,
    GREEN_WASTE_LAYER,
    SECOND_BROWN_LAYER,
    MAINTAIN_MOISTURE,
    TURN_COMPOST,
    MONITOR_DECOMPOSITION,
    COLLECT_FINISHED_COMPOST
}

/**
 * A single checkable task inside a setup guide step, persisted locally.
 */
data class SetupChecklistItem(
    val id: String,
    val label: String
)

/**
 * One step in the interactive nine-step composting setup guide.
 */
data class CompostSetupStep(
    val id: String,
    val stepNumber: Int,
    val title: String,
    val summary: String,
    val description: String,
    val practicalTips: List<String>,
    val commonMistakes: List<String>,
    val checklist: List<SetupChecklistItem>,
    val illustration: SetupGuideIllustration
)
