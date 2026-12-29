package com.homemanagement.composting.usecase

import com.homemanagement.composting.model.CompostGuideTopic

class GetCompostGuideUseCase {
    operator fun invoke(): List<CompostGuideTopic> = guideTopics

    private companion object {
        val guideTopics = listOf(
            CompostGuideTopic(
                id = "what-to-compost",
                title = "What to compost",
                summary = "Feed your pile with a healthy mix of greens and browns.",
                tips = listOf(
                    "Fruit and vegetable scraps, peels and cores",
                    "Coffee grounds, tea leaves and paper filters",
                    "Crushed eggshells and nutshells",
                    "Garden trimmings, dry leaves and straw",
                    "Shredded plain paper and cardboard in small amounts",
                    "Cooked food scraps in small quantities, buried in the center"
                )
            ),
            CompostGuideTopic(
                id = "what-to-avoid",
                title = "What to avoid",
                summary = "Keep these items out to prevent odors, pests and contamination.",
                tips = listOf(
                    "Meat, fish, bones and dairy products",
                    "Oily or greasy food scraps",
                    "Diseased plants and weeds with seeds",
                    "Plastic, glass, metal and coated packaging",
                    "Pet waste and cat litter",
                    "Treated or painted wood"
                )
            ),
            CompostGuideTopic(
                id = "how-to-compost",
                title = "How to compost step by step",
                summary = "A simple routine that keeps your compost healthy and active.",
                tips = listOf(
                    "Start with a layer of coarse browns such as dry leaves or shredded cardboard",
                    "Alternate greens and browns, roughly one part greens to two or three parts browns",
                    "Chop scraps into smaller pieces so they break down faster",
                    "Keep the pile as moist as a wrung-out sponge",
                    "Turn the pile regularly to add oxygen and prevent compacted clumps",
                    "Compost is ready when it is dark, crumbly, cool to the touch and smells earthy—never by a fixed calendar date"
                )
            ),
            CompostGuideTopic(
                id = "troubleshooting",
                title = "Troubleshooting tips",
                summary = "Quick fixes for common compost pile problems.",
                tips = listOf(
                    "Too wet or smelly: mix in more browns and turn the pile",
                    "Too dry: add a little water or more green scraps",
                    "Slow breakdown: turn more often and shred larger pieces",
                    "Fruit flies: bury food scraps under browns and keep the lid on",
                    "Pests: avoid meat and dairy, and secure the bin"
                )
            ),
            CompostGuideTopic(
                id = "harvest-and-use",
                title = "Harvesting and using compost",
                summary = "Use finished compost to enrich soil and reduce household waste.",
                tips = listOf(
                    "Harvest when the material is dark, crumbly and smells earthy",
                    "Remove large unfinished pieces and return them to the pile",
                    "Mix finished compost into garden soil or potting mix",
                    "Use it as a top dressing around plants and trees",
                    "Store extra compost in a dry, breathable container"
                )
            )
        )
    }
}
