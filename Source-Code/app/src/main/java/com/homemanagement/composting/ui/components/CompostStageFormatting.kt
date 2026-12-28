package com.homemanagement.composting.ui.components

import androidx.annotation.StringRes
import com.homemanagement.composting.R
import com.homemanagement.composting.model.CompostStage

/**
 * Display helpers for compost stages shared by the dashboard and progress screens.
 */
@StringRes
fun CompostStage.labelRes(): Int = when (this) {
    CompostStage.NOT_STARTED -> R.string.compost_stage_not_started
    CompostStage.STARTING -> R.string.compost_stage_starting
    CompostStage.HEATING_UP -> R.string.compost_stage_heating_up
    CompostStage.DECOMPOSING -> R.string.compost_stage_decomposing
    CompostStage.MATURING -> R.string.compost_stage_maturing
    CompostStage.READY_TO_HARVEST -> R.string.compost_stage_ready
}

@StringRes
fun CompostStage.descriptionRes(): Int = when (this) {
    CompostStage.NOT_STARTED -> R.string.dashboard_no_active_batch
    CompostStage.STARTING -> R.string.stage_desc_starting
    CompostStage.HEATING_UP -> R.string.stage_desc_heating_up
    CompostStage.DECOMPOSING -> R.string.stage_desc_decomposing
    CompostStage.MATURING -> R.string.stage_desc_maturing
    CompostStage.READY_TO_HARVEST -> R.string.stage_desc_ready
}

/** Ordered stages shown in the progress timeline. */
val activeCompostStages: List<CompostStage> = listOf(
    CompostStage.STARTING,
    CompostStage.HEATING_UP,
    CompostStage.DECOMPOSING,
    CompostStage.MATURING,
    CompostStage.READY_TO_HARVEST
)
