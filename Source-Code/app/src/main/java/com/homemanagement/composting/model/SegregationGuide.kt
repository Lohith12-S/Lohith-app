package com.homemanagement.composting.model

/**
 * Broad sorting groups used by the educational segregation guide.
 *
 * Greens and browns are suitable for basic home composting. Restricted materials
 * need a specialized system, while avoid items must stay out of compost entirely.
 */
enum class SegregationCategory {
    GREENS,
    BROWNS,
    RESTRICTED,
    AVOID
}

/**
 * Illustration key for a segregation item. The UI layer maps each key to a themed icon.
 */
enum class SegregationItemIcon {
    VEGETABLE_PEELS,
    FRUIT_PEELS,
    COFFEE_GROUNDS,
    TEA_LEAVES,
    EGGSHELLS,
    GARDEN_WASTE,
    DRY_LEAVES,
    CARDBOARD_PAPER,
    STRAW_HAY,
    SAWDUST,
    MEAT,
    FISH,
    DAIRY,
    COOKING_OILS,
    PLASTIC,
    GLASS,
    METAL,
    CHEMICALS,
    PET_WASTE,
    DISEASED_PLANTS
}

/**
 * A single material in the segregation guide with suitability, handling and
 * reasoning so users learn not just what to sort, but why and how.
 */
data class SegregationItem(
    val id: String,
    val name: String,
    val description: String,
    val category: SegregationCategory,
    val icon: SegregationItemIcon,
    val suitability: String,
    val handling: String,
    val reason: String
)
