package com.homemanagement.composting.model

/**
 * The eight core routine maintenance checks tracked for a compost pile.
 * Each check maps directly to a Room CompostActivityCategory so logs stay
 * unified with the Composting Progress Tracker activity history.
 */
enum class MaintenanceItemType(val activityCategory: CompostActivityCategory) {
    MOISTURE(CompostActivityCategory.MAINTENANCE_MOISTURE),
    AIRFLOW(CompostActivityCategory.MAINTENANCE_AIRFLOW),
    TURNING(CompostActivityCategory.TURNED_PILE),
    ADD_BROWNS(CompostActivityCategory.MAINTENANCE_ADD_BROWNS),
    ODOURS(CompostActivityCategory.MAINTENANCE_ODOURS),
    PESTS(CompostActivityCategory.MAINTENANCE_PESTS),
    DECOMPOSITION(CompostActivityCategory.MAINTENANCE_DECOMPOSITION),
    MATURITY(CompostActivityCategory.MAINTENANCE_MATURITY);

    companion object {
        val ALL_CATEGORIES: Set<CompostActivityCategory> =
            entries.map { it.activityCategory }.toSet()

        fun fromCategory(category: CompostActivityCategory): MaintenanceItemType? =
            entries.firstOrNull { it.activityCategory == category }
    }
}

/**
 * Definition and educational guidance for a single maintenance checklist item.
 */
data class MaintenanceChecklistDefinition(
    val type: MaintenanceItemType,
    val title: String,
    val summary: String,
    val guidance: String,
    val defaultNote: String
)

/**
 * Live Room-backed status summary for one maintenance checklist item.
 */
data class MaintenanceCheckStatus(
    val definition: MaintenanceChecklistDefinition,
    val latestEntry: CompostActivity? = null,
    val totalEntries: Int = 0
) {
    val isCompleted: Boolean
        get() = latestEntry?.status == CompostActivityStatus.COMPLETED
}
