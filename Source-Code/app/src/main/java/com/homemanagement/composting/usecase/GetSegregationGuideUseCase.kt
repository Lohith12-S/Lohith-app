package com.homemanagement.composting.usecase

import com.homemanagement.composting.model.SegregationCategory
import com.homemanagement.composting.model.SegregationItem

class GetSegregationGuideUseCase {

    operator fun invoke(): List<SegregationItem> = items

    private companion object {
        val items = listOf(
            SegregationItem(
                name = "Fruit and vegetable scraps",
                description = "Peels, cores, stems and spoiled produce.",
                category = SegregationCategory.GREENS
            ),
            SegregationItem(
                name = "Coffee grounds and tea leaves",
                description = "Include paper filters and tea bags without plastic.",
                category = SegregationCategory.GREENS
            ),
            SegregationItem(
                name = "Fresh grass clippings",
                description = "Mix with browns so they do not mat down.",
                category = SegregationCategory.GREENS
            ),
            SegregationItem(
                name = "Plant trimmings",
                description = "Deadhead flowers and green garden clippings.",
                category = SegregationCategory.GREENS
            ),
            SegregationItem(
                name = "Crushed eggshells",
                description = "A gentle source of calcium for the pile.",
                category = SegregationCategory.GREENS
            ),
            SegregationItem(
                name = "Dry leaves",
                description = "The backbone of a good browns layer.",
                category = SegregationCategory.BROWNS
            ),
            SegregationItem(
                name = "Shredded cardboard and paper",
                description = "Plain, uncoated cardboard, newspaper and office paper.",
                category = SegregationCategory.BROWNS
            ),
            SegregationItem(
                name = "Straw and hay",
                description = "Great for airflow and structure in the bin.",
                category = SegregationCategory.BROWNS
            ),
            SegregationItem(
                name = "Untreated sawdust",
                description = "Sprinkle in thin layers and mix well.",
                category = SegregationCategory.BROWNS
            ),
            SegregationItem(
                name = "Meat, fish and bones",
                description = "Cause odors and attract pests.",
                category = SegregationCategory.AVOID
            ),
            SegregationItem(
                name = "Dairy and oily foods",
                description = "Slow to break down and can turn rancid.",
                category = SegregationCategory.AVOID
            ),
            SegregationItem(
                name = "Pet waste",
                description = "May carry pathogens harmful to plants and people.",
                category = SegregationCategory.AVOID
            ),
            SegregationItem(
                name = "Plastic, glass and metal",
                description = "Never break down; keep them out of the bin.",
                category = SegregationCategory.AVOID
            ),
            SegregationItem(
                name = "Diseased plants and weeds",
                description = "Seeds and diseases can survive in home compost.",
                category = SegregationCategory.AVOID
            )
        )
    }
}
