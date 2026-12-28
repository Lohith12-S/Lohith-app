package com.homemanagement.composting.usecase

import com.homemanagement.composting.model.SegregationCategory
import com.homemanagement.composting.model.SegregationItem
import com.homemanagement.composting.model.SegregationItemIcon

/**
 * Provides the educational sorting guide: which materials suit basic composting,
 * how to handle them, why it matters, and what to restrict or avoid.
 */
class GetSegregationGuideUseCase {

    operator fun invoke(): List<SegregationItem> = items

    private companion object {
        val items = listOf(
            SegregationItem(
                id = "vegetable_peels",
                name = "Vegetable peels",
                description = "Carrot peels, potato skins, leafy tops, stems and spoiled vegetable trimmings.",
                category = SegregationCategory.GREENS,
                icon = SegregationItemIcon.VEGETABLE_PEELS,
                suitability = "Suitable for basic composting; chop small.",
                handling = "Tear or chop into 2-5 cm pieces, mix into the center of the pile and cover with browns.",
                reason = "Soft, moist scraps add nitrogen and water that fuel the microbes heating your compost."
            ),
            SegregationItem(
                id = "fruit_peels",
                name = "Fruit peels",
                description = "Banana skins, citrus rind, apple cores, melon rind and soft fruit scraps.",
                category = SegregationCategory.GREENS,
                icon = SegregationItemIcon.FRUIT_PEELS,
                suitability = "Suitable for basic composting; mix well.",
                handling = "Chop thick rinds and citrus peels finely, then bury them in the center under browns.",
                reason = "Fruit scraps are nitrogen-rich and break down quickly, though thick peels take a little longer."
            ),
            SegregationItem(
                id = "coffee_grounds",
                name = "Coffee grounds",
                description = "Used coffee grounds, plus paper filters if your bin accepts them.",
                category = SegregationCategory.GREENS,
                icon = SegregationItemIcon.COFFEE_GROUNDS,
                suitability = "Suitable for basic composting; add in thin layers.",
                handling = "Sprinkle grounds in a thin layer, mix them through and cover with dry browns so they do not mat.",
                reason = "Grounds add nitrogen and moisture without much bulk; thin layers prevent clumping and sour smells."
            ),
            SegregationItem(
                id = "tea_leaves",
                name = "Tea leaves",
                description = "Loose tea leaves and paper tea bags with staples and plastic mesh removed.",
                category = SegregationCategory.GREENS,
                icon = SegregationItemIcon.TEA_LEAVES,
                suitability = "Suitable for basic composting; paper bags only.",
                handling = "Tear paper bags open, empty the leaves and mix them through the pile; discard plastic or mesh bags, staples and tags.",
                reason = "Tea leaves are a mild green that breaks down quickly and adds moisture and nutrients."
            ),
            SegregationItem(
                id = "eggshells",
                name = "Crushed eggshells",
                description = "Rinsed eggshells crushed into small flakes.",
                category = SegregationCategory.GREENS,
                icon = SegregationItemIcon.EGGSHELLS,
                suitability = "Suitable in moderation; not a main green.",
                handling = "Rinse, dry if you like, crush to a fine grit and scatter into the pile; skip whole shells.",
                reason = "Shells add calcium and gently buffer acidity, but they break down slowly and supply little nitrogen."
            ),
            SegregationItem(
                id = "garden_waste",
                name = "Small garden waste",
                description = "Grass clippings, soft stems, spent flowers and small leafy prunings.",
                category = SegregationCategory.GREENS,
                icon = SegregationItemIcon.GARDEN_WASTE,
                suitability = "Suitable for basic composting; keep pieces small.",
                handling = "Chop thick stems, mix thin layers through browns and leave out weeds with seeds or diseased plants.",
                reason = "Fresh plant trimmings are greens that add nitrogen and moisture; layering stops them matting into a slimy layer."
            ),
            SegregationItem(
                id = "dry_leaves",
                name = "Dry leaves",
                description = "Fallen brown leaves, ideally shredded or torn.",
                category = SegregationCategory.BROWNS,
                icon = SegregationItemIcon.DRY_LEAVES,
                suitability = "Suitable for basic composting; a classic brown.",
                handling = "Rake in a few handfuls whenever you add greens; shred large leaves or dampen them if they are bone dry.",
                reason = "Leaves are carbon-rich, create air pockets and stop the pile turning soggy."
            ),
            SegregationItem(
                id = "cardboard_paper",
                name = "Shredded cardboard & paper",
                description = "Plain, uncoated cardboard, newspaper and paper with no shiny finish.",
                category = SegregationCategory.BROWNS,
                icon = SegregationItemIcon.CARDBOARD_PAPER,
                suitability = "Suitable for basic composting; plain and uncoated only.",
                handling = "Tear or shred into small pieces, remove tape and staples, and mix in thin layers.",
                reason = "Dry paper absorbs excess moisture and supplies carbon for the microbes."
            ),
            SegregationItem(
                id = "straw_hay",
                name = "Straw & hay",
                description = "Clean straw or hay without seeds if possible.",
                category = SegregationCategory.BROWNS,
                icon = SegregationItemIcon.STRAW_HAY,
                suitability = "Suitable for basic composting; an excellent structure builder.",
                handling = "Break up clumps, mix with greens and dampen if it is very dry.",
                reason = "Straw is carbon-rich and keeps the pile fluffy so oxygen reaches the microbes."
            ),
            SegregationItem(
                id = "sawdust",
                name = "Untreated sawdust",
                description = "Sawdust from untreated, unpainted wood only.",
                category = SegregationCategory.BROWNS,
                icon = SegregationItemIcon.SAWDUST,
                suitability = "Use sparingly; untreated wood only.",
                handling = "Sprinkle in very thin layers and mix well; never use treated, painted or glued wood.",
                reason = "Sawdust is a concentrated carbon source, so too much can slow composting or mat the pile."
            ),
            SegregationItem(
                id = "meat",
                name = "Meat",
                description = "Raw or cooked meat, fat trimmings, bones and meat scraps.",
                category = SegregationCategory.RESTRICTED,
                icon = SegregationItemIcon.MEAT,
                suitability = "Restricted; specialized systems only.",
                handling = "Keep out of basic bins. Only use a bokashi bin, sealed digester or commercial system that explicitly accepts meat.",
                reason = "Meat rots quickly, smells strong and attracts rodents, flies and other pests; it can also carry pathogens."
            ),
            SegregationItem(
                id = "fish",
                name = "Fish",
                description = "Fish scraps, skin, bones and shellfish leftovers.",
                category = SegregationCategory.RESTRICTED,
                icon = SegregationItemIcon.FISH,
                suitability = "Restricted; specialized systems only.",
                handling = "Do not add to basic compost. Use a sealed, dedicated system designed for fish and follow its instructions.",
                reason = "Fish creates strong odors and draws pests, and its rich nitrogen load can make a small pile anaerobic."
            ),
            SegregationItem(
                id = "dairy",
                name = "Dairy",
                description = "Milk, yogurt, cheese, butter and creamy leftovers.",
                category = SegregationCategory.RESTRICTED,
                icon = SegregationItemIcon.DAIRY,
                suitability = "Restricted; specialized systems only.",
                handling = "Keep out of basic bins. Some bokashi or sealed digester systems accept small amounts; never pour milk or cream onto the pile.",
                reason = "Dairy turns rancid, smells unpleasant and attracts pests, while liquids upset the pile's moisture balance."
            ),
            SegregationItem(
                id = "cooking_oils",
                name = "Cooking oils",
                description = "Cooking oil, grease, melted fat and oily sauces.",
                category = SegregationCategory.RESTRICTED,
                icon = SegregationItemIcon.COOKING_OILS,
                suitability = "Restricted; keep out of basic compost.",
                handling = "Never pour oil or grease into the bin or down the drain. Collect cooled oil and fat for a proper waste-oil or grease collection point.",
                reason = "Oil coats scraps and blocks air and water, slowing decomposition while causing smells and pests."
            ),
            SegregationItem(
                id = "plastic",
                name = "Plastic",
                description = "Bags, wrappers, films, cutlery, stickers and compostable-looking bioplastics unless your system accepts them.",
                category = SegregationCategory.AVOID,
                icon = SegregationItemIcon.PLASTIC,
                suitability = "Avoid; basic compost cannot break it down.",
                handling = "Rinse and recycle what your local service accepts, or bin it; remove produce stickers and cling film before chopping.",
                reason = "Plastic does not decompose, so fragments contaminate finished compost and harm soil and wildlife."
            ),
            SegregationItem(
                id = "glass",
                name = "Glass",
                description = "Jars, bottles, broken glass and mirrors.",
                category = SegregationCategory.AVOID,
                icon = SegregationItemIcon.GLASS,
                suitability = "Avoid; never add to compost.",
                handling = "Recycle intact bottles and jars; wrap broken glass safely and dispose of it in the rubbish.",
                reason = "Glass never breaks down in compost and sharp pieces can injure hands, pets or garden life."
            ),
            SegregationItem(
                id = "metal",
                name = "Metal",
                description = "Cans, foil, cutlery, bottle caps, wire and staples.",
                category = SegregationCategory.AVOID,
                icon = SegregationItemIcon.METAL,
                suitability = "Avoid; never add to compost.",
                handling = "Recycle clean metal, and remove staples, twist ties and caps from scraps first.",
                reason = "Metal does not decompose in home compost and can leave sharp hazards or leach into the pile."
            ),
            SegregationItem(
                id = "chemicals",
                name = "Chemicals",
                description = "Pesticides, herbicides, cleaners, paint, batteries, medicines and treated wood.",
                category = SegregationCategory.AVOID,
                icon = SegregationItemIcon.CHEMICALS,
                suitability = "Avoid; hazardous to compost life.",
                handling = "Take household hazardous waste to a proper collection point and never rinse chemicals into the bin.",
                reason = "Chemicals can kill beneficial microbes, contaminate compost and harm plants, people and pets."
            ),
            SegregationItem(
                id = "pet_waste",
                name = "Pet waste",
                description = "Dog or cat feces and used cat litter.",
                category = SegregationCategory.AVOID,
                icon = SegregationItemIcon.PET_WASTE,
                suitability = "Avoid; not for basic compost.",
                handling = "Bag and dispose of it in the rubbish, and keep pet waste and litter separate from kitchen scraps.",
                reason = "Pet waste can carry pathogens that survive home composting and may harm people and edible plants."
            ),
            SegregationItem(
                id = "diseased_plants",
                name = "Diseased plants & weeds",
                description = "Moldy or diseased plants, weeds with seeds and aggressive runners.",
                category = SegregationCategory.AVOID,
                icon = SegregationItemIcon.DISEASED_PLANTS,
                suitability = "Avoid; not for basic compost.",
                handling = "Use municipal yard waste collection if available, or dispose of it in the rubbish; keep it out of a cool home pile.",
                reason = "Home compost often does not get hot enough to kill seeds and diseases, so they can spread back into the garden."
            )
        )
    }
}
