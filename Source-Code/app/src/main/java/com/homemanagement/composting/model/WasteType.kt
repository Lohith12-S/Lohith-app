package com.homemanagement.composting.model

/**
 * Types of kitchen and household waste that can be logged for composting.
 */
enum class WasteType(val displayName: String) {
    VEGETABLE_SCRAPS("Vegetable scraps"),
    FRUIT_PEELS("Fruit peels"),
    COFFEE_GROUNDS("Coffee grounds"),
    EGG_SHELLS("Egg shells"),
    COOKED_FOOD("Cooked food"),
    GARDEN_WASTE("Garden waste"),
    OTHER("Other");

    companion object {
        fun fromStoredValue(value: String): WasteType =
            entries.firstOrNull { it.name == value } ?: OTHER
    }
}
