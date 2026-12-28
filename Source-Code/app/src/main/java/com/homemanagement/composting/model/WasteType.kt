package com.homemanagement.composting.model

/**
 * Types of kitchen and household organic waste that can be logged for composting.
 */
enum class WasteType(val displayName: String) {
    VEGETABLE_SCRAPS("Vegetable peels"),
    FRUIT_PEELS("Fruit peels"),
    COFFEE_GROUNDS("Coffee grounds"),
    TEA_LEAVES("Tea leaves"),
    EGG_SHELLS("Eggshells"),
    DRY_LEAVES("Dry leaves"),
    COOKED_FOOD("Cooked food"),
    GARDEN_WASTE("Garden waste"),
    OTHER("Other organic waste");

    companion object {
        fun fromStoredValue(value: String): WasteType =
            entries.firstOrNull { it.name == value } ?: OTHER
    }
}
