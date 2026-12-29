package com.homemanagement.composting.model

/**
 * How well a waste material fits a particular composting method.
 */
enum class WasteAcceptanceLevel(val label: String) {
    SUITABLE("Suitable"),
    LIMITED("Limit"),
    AVOID("Avoid")
}

/**
 * Detailed educational guide for one home composting method.
 */
data class CompostingMethodGuide(
    val method: CompostingMethod,
    val title: String,
    val tagline: String,
    val description: String,
    val spaceNeeded: String,
    val effortLevel: String,
    val scaleLabel: String,
    val suitableConditions: List<String>,
    val materialsNeeded: List<String>,
    val setupSteps: List<String>,
    val maintenance: List<String>,
    val advantages: List<String>,
    val limitations: List<String>,
    val suitableWaste: List<String>,
    val restrictedOrAvoidWaste: List<String>
)

/**
 * One attribute row in the side-by-side method comparison table.
 */
data class CompostingMethodComparisonRow(
    val id: String,
    val attribute: String,
    val values: Map<CompostingMethod, String>
)

/**
 * Compares how acceptable a material is across the four core composting methods
 * and explains why rules differ.
 */
data class AcceptableWasteComparisonRow(
    val id: String,
    val material: String,
    val ratings: Map<CompostingMethod, WasteAcceptanceLevel>,
    val explanation: String
)

/**
 * Combined payload powering the Composting Methods screen.
 */
data class CompostingMethodsGuideBundle(
    val guides: List<CompostingMethodGuide>,
    val comparisonRows: List<CompostingMethodComparisonRow>,
    val acceptableWasteRows: List<AcceptableWasteComparisonRow>
) {
    companion object {
        val GUIDED_METHODS: List<CompostingMethod> = listOf(
            CompostingMethod.COMPOST_BIN,
            CompostingMethod.BUCKET,
            CompostingMethod.VERMICOMPOST,
            CompostingMethod.TERRACE
        )
    }
}
