package com.homemanagement.composting.model

/**
 * Method used to process or divert logged kitchen waste.
 */
enum class CompostingMethod(val displayName: String) {
    COMPOST_BIN("Compost bin"),
    BOKASHI("Bokashi"),
    VERMICOMPOST("Vermicompost"),
    MULCHING("Mulching"),
    DONATION("Donation"),
    LANDFILL("Landfill"),
    OTHER("Other");

    companion object {
        fun fromStoredValue(value: String?): CompostingMethod =
            entries.firstOrNull { it.name == value } ?: COMPOST_BIN
    }
}
