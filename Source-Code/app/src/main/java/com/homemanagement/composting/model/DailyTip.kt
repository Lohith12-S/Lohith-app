package com.homemanagement.composting.model

/**
 * Ten educational categories powering the Smart Composting Tips module.
 */
enum class TipCategory(val displayName: String) {
    GREEN_BROWN_BALANCE("Green/brown balance"),
    MOISTURE("Moisture"),
    AIRFLOW("Airflow"),
    TURNING("Turning"),
    UNSUITABLE_WASTE("Unsuitable waste"),
    ODOUR_CONTROL("Odour control"),
    PEST_PREVENTION("Pest prevention"),
    MATURITY("Maturity"),
    LOCATION("Location"),
    HYGIENE("Hygiene")
}

/**
 * An educational composting tip with practical guidance and a brief scientific rationale.
 */
data class DailyTip(
    val title: String,
    val message: String,
    val id: String = title.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_'),
    val category: TipCategory = TipCategory.GREEN_BROWN_BALANCE,
    val scienceNote: String = ""
)
