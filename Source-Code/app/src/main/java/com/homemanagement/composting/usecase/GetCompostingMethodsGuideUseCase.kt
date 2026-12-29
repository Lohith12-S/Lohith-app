package com.homemanagement.composting.usecase

import com.homemanagement.composting.model.AcceptableWasteComparisonRow
import com.homemanagement.composting.model.CompostingMethod
import com.homemanagement.composting.model.CompostingMethodComparisonRow
import com.homemanagement.composting.model.CompostingMethodGuide
import com.homemanagement.composting.model.CompostingMethodsGuideBundle
import com.homemanagement.composting.model.WasteAcceptanceLevel

/**
 * Provides detailed educational guides, side-by-side comparison attributes and
 * acceptable-waste differences for compost bin, bucket composting, vermicomposting
 * and terrace composting. Never guarantees a fixed completion time.
 */
class GetCompostingMethodsGuideUseCase {

    operator fun invoke(): CompostingMethodsGuideBundle = bundle

    private companion object {
        val guides = listOf(
            CompostingMethodGuide(
                method = CompostingMethod.COMPOST_BIN,
                title = "Compost bin",
                tagline = "Versatile aerobic composting for yards, patios and shared spaces.",
                description = "A compost bin holds layered greens and browns in an enclosed or slatted container with side vents and base drainage. " +
                    "Air circulates through the pile so beneficial aerobic microbes break kitchen and garden waste down steadily with minimal mess.",
                spaceNeeded = "Medium footprint",
                effortLevel = "Moderate",
                scaleLabel = "Family / garden scale",
                suitableConditions = listOf(
                    "Outdoor yards, gardens, spacious balconies or sheltered side passages.",
                    "Partial shade with protection from heavy soaking rain and standing puddles.",
                    "Space beside the bin for turning, opening the lid and storing dry browns."
                ),
                materialsNeeded = listOf(
                    "Vented compost bin (plastic, wooden slatted box or terracotta drum) with snug lid.",
                    "Drip tray if placed on tiles or concrete; bare soil needs no tray.",
                    "Garden fork or compost aerator stick, plus a dry store of browns."
                ),
                setupSteps = listOf(
                    "Place the bin on level, draining ground or a sturdy tray with open airflow around it.",
                    "Lay a loose coarse base of twigs, shredded cardboard or dry leaves for drainage.",
                    "Add chopped kitchen greens and cover completely with 2–3 parts dry browns."
                ),
                maintenance = listOf(
                    "Cover every fresh green layer with dry browns to keep flies and odors away.",
                    "Turn or fluff the contents regularly to move outer layers inward and add oxygen.",
                    "Check moisture by squeezing a handful—aim for a wrung-out sponge feel."
                ),
                advantages = listOf(
                    "Handles higher daily volumes than compact indoor buckets.",
                    "Accepts a broad mix of kitchen scraps plus soft garden trimmings and dry leaves.",
                    "Good airflow keeps odor low when greens and browns stay balanced."
                ),
                limitations = listOf(
                    "Takes more floor space than an under-sink bucket system.",
                    "Needs periodic turning to stay aerated and prevent soggy clumps.",
                    "Progress slows naturally during very cold or dry weather."
                ),
                suitableWaste = listOf(
                    "Vegetable and fruit peels, including moderate citrus and onion scraps.",
                    "Coffee grounds, loose tea leaves and paper filters.",
                    "Crushed eggshells, dry leaves, shredded plain cardboard and small garden waste."
                ),
                restrictedOrAvoidWaste = listOf(
                    "Keep meat, fish, dairy and cooking oils out of basic bins (use specialized systems if needed).",
                    "Never add plastic, glass, metal, chemicals, pet waste or diseased weeds."
                )
            ),
            CompostingMethodGuide(
                method = CompostingMethod.BUCKET,
                title = "Bucket composting",
                tagline = "Compact, low-cost composting ideal for apartments and small kitchens.",
                description = "Bucket composting uses one or more lidded food-grade buckets with small side ventilation holes and a bottom drainage setup. " +
                    "It works cleanly on kitchen balconies or utility areas when households produce small, steady batches of soft vegetable scraps.",
                spaceNeeded = "Very small",
                effortLevel = "Low–moderate",
                scaleLabel = "1–2 person / apartment",
                suitableConditions = listOf(
                    "Apartments, narrow balconies, utility corners or covered indoor corridors with airflow.",
                    "Sheltered spot away from harsh midday heat and direct rain.",
                    "Best for light, consistent daily kitchen scraps rather than bulky yard waste."
                ),
                materialsNeeded = listOf(
                    "Two stacked food-grade buckets (drill small holes in side/bottom of upper bucket) or a vented kit.",
                    "Bottom saucer or tap/drain chamber to catch occasional excess liquid.",
                    "Dry brown buffer such as shredded cardboard, coco coir or dry crushed leaves, plus a trowel."
                ),
                setupSteps = listOf(
                    "Drill fine ventilation holes along the upper rim and sides plus drainage holes at the base.",
                    "Rest the compost bucket inside a slightly raised catch bucket or on a drip tray.",
                    "Line the base with coarse browns, add finely chopped scraps, then cap with extra browns."
                ),
                maintenance = listOf(
                    "Chop scraps extra small because compact buckets break down bulky items slowly.",
                    "Stir the top layer gently with a hand trowel and drain any collected liquid right away.",
                    "Once full, cap with browns, cover tightly and let the batch cure while filling a second bucket."
                ),
                advantages = listOf(
                    "Very affordable, portable and easy to fit into tiny city homes.",
                    "Neat appearance with a lid that keeps pests and splashing contained.",
                    "Easy to lift, rotate and inspect by hand without heavy tools."
                ),
                limitations = listOf(
                    "Limited volume—fills quickly in larger households.",
                    "Too much wet waste or citrus can make a small bucket soggy and acidic fast.",
                    "Not suited for coarse twigs, thick stems or large garden clippings."
                ),
                suitableWaste = listOf(
                    "Finely chopped vegetable peels and soft fruit scraps.",
                    "Coffee grounds, tea leaves and rinsed crushed eggshells.",
                    "Shredded plain paper, torn cardboard, coco coir and crushed dry leaves."
                ),
                restrictedOrAvoidWaste = listOf(
                    "Limit wet citrus peels, thick rinds and watery melon scraps so moisture stays controlled.",
                    "Avoid meat, fish, dairy, oily leftovers, woody twigs, plastic, glass, metal and chemicals."
                )
            ),
            CompostingMethodGuide(
                method = CompostingMethod.VERMICOMPOST,
                title = "Vermicomposting",
                tagline = "Earthworm-powered system producing nutrient-rich castings indoors or out.",
                description = "Vermicomposting relies on surface-dwelling composting worms (such as red wigglers) living in moist shredded bedding. " +
                    "Worms digest soft plant scraps into dark, earthy castings rich in gentle plant nutrients without needing heavy turning.",
                spaceNeeded = "Small–medium",
                effortLevel = "Moderate (worm care)",
                scaleLabel = "Indoor / balcony / shaded patio",
                suitableConditions = listOf(
                    "Cool, shaded, well-ventilated spaces protected from frost and extreme heat.",
                    "Consistent mild moisture so worm bedding stays damp like a wrung-out sponge.",
                    "Quiet spot away from direct sun, heavy vibration and chemical fumes."
                ),
                materialsNeeded = listOf(
                    "Shallow opaque worm bin (single tray or stacked flow-through trays) with drainage and air holes.",
                    "Damp carbon bedding such as shredded plain cardboard, paper strips or soaked coco coir.",
                    "Composting worms (not ordinary deep-burrowing earthworms) and a breathable cover."
                ),
                setupSteps = listOf(
                    "Prepare a fluffy bed of damp shredded cardboard or coco coir filling roughly half the tray.",
                    "Place composting worms gently on top and give them a dark, quiet space to settle into the bedding.",
                    "Bury small portions of finely chopped soft greens in one corner and cover with fresh bedding."
                ),
                maintenance = listOf(
                    "Feed in small amounts—only add fresh scraps after the previous feeding has mostly disappeared.",
                    "Keep bedding moist, fluffy and covered; move feeding pockets around the bin to balance activity.",
                    "Avoid harsh temperature swings and harvest dark castings gently without harming the worms."
                ),
                advantages = listOf(
                    "Produces fine, nutrient-dense worm castings prized for houseplants and gardens.",
                    "Needs virtually no strenuous turning once balanced.",
                    "Operates quietly and nearly odor-free in shaded balconies or indoors."
                ),
                limitations = listOf(
                    "Worms are sensitive to extreme heat, freezing cold, dryness and overfeeding.",
                    "Stricter acceptable-waste rules than regular microbial compost bins.",
                    "Requires ongoing care to avoid sour smells, fruit flies or unhappy worms."
                ),
                suitableWaste = listOf(
                    "Soft vegetable peels, leafy scraps, banana peels and mild fruit cores.",
                    "Used coffee grounds and loose tea leaves in moderation.",
                    "Finely crushed eggshells (buffers acidity and acts as grit) plus plain damp paper/cardboard."
                ),
                restrictedOrAvoidWaste = listOf(
                    "Limit or avoid citrus, onion, garlic, chilies and salty foods—they irritate worms and turn bedding acidic.",
                    "Strictly avoid meat, fish, dairy, oils, spicy cooked meals, glossy paper, woody twigs and chemicals."
                )
            ),
            CompostingMethodGuide(
                method = CompostingMethod.TERRACE,
                title = "Terrace composting",
                tagline = "Modular terracotta pots, drums or planters built for rooftop gardens.",
                description = "Terrace composting uses tiered clay pots (khamba-style stacks), breathable drums or integrated planter beds right on a sunny rooftop or terrace. " +
                    "It pairs naturally with container gardening, letting households cycle kitchen and terrace-plant waste straight back into potting soil.",
                spaceNeeded = "Medium–large rooftop",
                effortLevel = "Moderate",
                scaleLabel = "Household / terrace garden",
                suitableConditions = listOf(
                    "Open rooftops or wide terraces with reliable weight capacity and drainage.",
                    "Shaded corner or overhead tarp/pergola so containers do not bake under harsh afternoon sun.",
                    "Protected from monsoon blow-ins and positioned away from blocked rooftop drains."
                ),
                materialsNeeded = listOf(
                    "Stacked breathable terracotta pots, ventilated plastic drums or deep raised planter bins.",
                    "Bricks, pot stands or raised drip trays to keep moisture off terrace waterproofing.",
                    "Lid or cloth tie to deter birds and flies, plus dry leaves, coco coir or shredded cardboard."
                ),
                setupSteps = listOf(
                    "Set pots or drums on bricks/stands in a shaded terrace spot with drip trays underneath.",
                    "Build a coarse brown base layer in each active vessel to keep air channels open.",
                    "Rotate vessels: fill one while a covered resting vessel matures into finished terrace soil."
                ),
                maintenance = listOf(
                    "Monitor moisture closely—open rooftop breezes and sun dry piles faster than indoor setups.",
                    "Cover bins securely during windy or rainy days to prevent flying lids or waterlogging.",
                    "Turn or aerate contents periodically and mix dry leaves from terrace plants with kitchen scraps."
                ),
                advantages = listOf(
                    "Terracotta pots breathe naturally, promoting airy breakdown and reduced odors.",
                    "Easy to scale by adding extra modular pots as household waste or plant beds grow.",
                    "Conveniently turns kitchen waste and pruned terrace leaves right where the compost is used."
                ),
                limitations = listOf(
                    "Dries out rapidly in hot, windy rooftop weather if not shaded and checked.",
                    "Heavy wet drums can add structural load—always spread weight safely on terraces.",
                    "Birds, squirrels or rainstorms require secure weighted lids."
                ),
                suitableWaste = listOf(
                    "Vegetable and fruit peels, coffee grounds, tea leaves and crushed eggshells.",
                    "Dry leaves, spent terrace flowers, soft prunings and shredded plain cardboard.",
                    "Moderate citrus peels and onion skins when mixed thoroughly with browns."
                ),
                restrictedOrAvoidWaste = listOf(
                    "Avoid meat, fish, dairy and cooking oils in open-air rooftop pots (strong odors attract birds and rodents).",
                    "Keep plastic, glass, metal, painted wood, chemicals and diseased plant foliage out."
                )
            )
        )

        val comparisonRows = listOf(
            CompostingMethodComparisonRow(
                id = "space",
                attribute = "Space needed",
                values = mapOf(
                    CompostingMethod.COMPOST_BIN to "Medium (yard / patio)",
                    CompostingMethod.BUCKET to "Very small (corner)",
                    CompostingMethod.VERMICOMPOST to "Small–medium (shaded)",
                    CompostingMethod.TERRACE to "Medium–large (rooftop)"
                )
            ),
            CompostingMethodComparisonRow(
                id = "capacity",
                attribute = "Daily capacity",
                values = mapOf(
                    CompostingMethod.COMPOST_BIN to "High",
                    CompostingMethod.BUCKET to "Low",
                    CompostingMethod.VERMICOMPOST to "Low–moderate",
                    CompostingMethod.TERRACE to "Moderate–high"
                )
            ),
            CompostingMethodComparisonRow(
                id = "effort",
                attribute = "Care & turning",
                values = mapOf(
                    CompostingMethod.COMPOST_BIN to "Periodic turning",
                    CompostingMethod.BUCKET to "Light stirring",
                    CompostingMethod.VERMICOMPOST to "Gentle worm care",
                    CompostingMethod.TERRACE to "Moisture & shade checks"
                )
            ),
            CompostingMethodComparisonRow(
                id = "climate",
                attribute = "Weather sensitivity",
                values = mapOf(
                    CompostingMethod.COMPOST_BIN to "Low (sheltered)",
                    CompostingMethod.BUCKET to "Low (covered)",
                    CompostingMethod.VERMICOMPOST to "High (keep mild)",
                    CompostingMethod.TERRACE to "Moderate (wind/sun)"
                )
            ),
            CompostingMethodComparisonRow(
                id = "waste_range",
                attribute = "Acceptable waste range",
                values = mapOf(
                    CompostingMethod.COMPOST_BIN to "Broadest (basic items)",
                    CompostingMethod.BUCKET to "Soft kitchen scraps",
                    CompostingMethod.VERMICOMPOST to "Strictest (worm-safe)",
                    CompostingMethod.TERRACE to "Kitchen + terrace plants"
                )
            ),
            CompostingMethodComparisonRow(
                id = "best_for",
                attribute = "Best for",
                values = mapOf(
                    CompostingMethod.COMPOST_BIN to "Houses & shared yards",
                    CompostingMethod.BUCKET to "Small apartments",
                    CompostingMethod.VERMICOMPOST to "Potting castings fans",
                    CompostingMethod.TERRACE to "Rooftop gardeners"
                )
            )
        )

        val acceptableWasteRows = listOf(
            AcceptableWasteComparisonRow(
                id = "veg_fruit_peels",
                material = "Vegetable & soft fruit peels",
                ratings = mapOf(
                    CompostingMethod.COMPOST_BIN to WasteAcceptanceLevel.SUITABLE,
                    CompostingMethod.BUCKET to WasteAcceptanceLevel.SUITABLE,
                    CompostingMethod.VERMICOMPOST to WasteAcceptanceLevel.SUITABLE,
                    CompostingMethod.TERRACE to WasteAcceptanceLevel.SUITABLE
                ),
                explanation = "Core green waste for all four methods; chop smaller for buckets and worm bins."
            ),
            AcceptableWasteComparisonRow(
                id = "citrus_onion_garlic",
                material = "Citrus peels, onion & garlic",
                ratings = mapOf(
                    CompostingMethod.COMPOST_BIN to WasteAcceptanceLevel.SUITABLE,
                    CompostingMethod.BUCKET to WasteAcceptanceLevel.LIMITED,
                    CompostingMethod.VERMICOMPOST to WasteAcceptanceLevel.AVOID,
                    CompostingMethod.TERRACE to WasteAcceptanceLevel.SUITABLE
                ),
                explanation = "Microbial bins and terrace pots handle moderate amounts mixed with browns, but high acidity and strong oils irritate composting worms and can sour small buckets."
            ),
            AcceptableWasteComparisonRow(
                id = "coffee_tea",
                material = "Coffee grounds & tea leaves",
                ratings = mapOf(
                    CompostingMethod.COMPOST_BIN to WasteAcceptanceLevel.SUITABLE,
                    CompostingMethod.BUCKET to WasteAcceptanceLevel.SUITABLE,
                    CompostingMethod.VERMICOMPOST to WasteAcceptanceLevel.LIMITED,
                    CompostingMethod.TERRACE to WasteAcceptanceLevel.SUITABLE
                ),
                explanation = "Great mild greens across methods; add lightly in worm bins so bedding does not clump or acidify. Always remove plastic tea-bag mesh and staples."
            ),
            AcceptableWasteComparisonRow(
                id = "eggshells",
                material = "Crushed eggshells",
                ratings = mapOf(
                    CompostingMethod.COMPOST_BIN to WasteAcceptanceLevel.SUITABLE,
                    CompostingMethod.BUCKET to WasteAcceptanceLevel.SUITABLE,
                    CompostingMethod.VERMICOMPOST to WasteAcceptanceLevel.SUITABLE,
                    CompostingMethod.TERRACE to WasteAcceptanceLevel.SUITABLE
                ),
                explanation = "Adds calcium and gently buffers acidity across every method; worms also use fine shell grit for digestion."
            ),
            AcceptableWasteComparisonRow(
                id = "dry_leaves_cardboard",
                material = "Dry leaves & plain cardboard",
                ratings = mapOf(
                    CompostingMethod.COMPOST_BIN to WasteAcceptanceLevel.SUITABLE,
                    CompostingMethod.BUCKET to WasteAcceptanceLevel.SUITABLE,
                    CompostingMethod.VERMICOMPOST to WasteAcceptanceLevel.SUITABLE,
                    CompostingMethod.TERRACE to WasteAcceptanceLevel.SUITABLE
                ),
                explanation = "Essential carbon source everywhere; shred finely for compact buckets and worm bedding."
            ),
            AcceptableWasteComparisonRow(
                id = "garden_twigs",
                material = "Soft garden waste & small twigs",
                ratings = mapOf(
                    CompostingMethod.COMPOST_BIN to WasteAcceptanceLevel.SUITABLE,
                    CompostingMethod.BUCKET to WasteAcceptanceLevel.LIMITED,
                    CompostingMethod.VERMICOMPOST to WasteAcceptanceLevel.AVOID,
                    CompostingMethod.TERRACE to WasteAcceptanceLevel.SUITABLE
                ),
                explanation = "Bins and terrace vessels have room for aeration and longer breakdown; buckets fill fast and woody pieces crowd shallow worm trays."
            ),
            AcceptableWasteComparisonRow(
                id = "spicy_cooked_oily",
                material = "Oily, greasy or heavily spiced food",
                ratings = mapOf(
                    CompostingMethod.COMPOST_BIN to WasteAcceptanceLevel.AVOID,
                    CompostingMethod.BUCKET to WasteAcceptanceLevel.AVOID,
                    CompostingMethod.VERMICOMPOST to WasteAcceptanceLevel.AVOID,
                    CompostingMethod.TERRACE to WasteAcceptanceLevel.AVOID
                ),
                explanation = "Oil coats scraps and blocks oxygen in every basic aerobic system, causing odors and pests; salt and heavy spices also irritate composting worms. Collect waste oil separately."
            ),
            AcceptableWasteComparisonRow(
                id = "plain_cooked_plant",
                material = "Plain cooked grains & veggies (no oil)",
                ratings = mapOf(
                    CompostingMethod.COMPOST_BIN to WasteAcceptanceLevel.LIMITED,
                    CompostingMethod.BUCKET to WasteAcceptanceLevel.LIMITED,
                    CompostingMethod.VERMICOMPOST to WasteAcceptanceLevel.LIMITED,
                    CompostingMethod.TERRACE to WasteAcceptanceLevel.LIMITED
                ),
                explanation = "Small amounts of unseasoned, oil-free plant leftovers can be buried deep under browns, but avoid large batches that clump, sour or attract pests."
            ),
            AcceptableWasteComparisonRow(
                id = "meat_fish_dairy",
                material = "Meat, fish & dairy",
                ratings = mapOf(
                    CompostingMethod.COMPOST_BIN to WasteAcceptanceLevel.AVOID,
                    CompostingMethod.BUCKET to WasteAcceptanceLevel.AVOID,
                    CompostingMethod.VERMICOMPOST to WasteAcceptanceLevel.AVOID,
                    CompostingMethod.TERRACE to WasteAcceptanceLevel.AVOID
                ),
                explanation = "Not suitable for any of these four basic aerobic systems due to strong odors and pests; meat, fish and dairy require specialized sealed systems like bokashi or digesters."
            ),
            AcceptableWasteComparisonRow(
                id = "non_organic_hazards",
                material = "Plastic, glass, metal & chemicals",
                ratings = mapOf(
                    CompostingMethod.COMPOST_BIN to WasteAcceptanceLevel.AVOID,
                    CompostingMethod.BUCKET to WasteAcceptanceLevel.AVOID,
                    CompostingMethod.VERMICOMPOST to WasteAcceptanceLevel.AVOID,
                    CompostingMethod.TERRACE to WasteAcceptanceLevel.AVOID
                ),
                explanation = "Never add to any composting method; they do not decompose, injure handlers and contaminate finished compost."
            )
        )

        val bundle = CompostingMethodsGuideBundle(
            guides = guides,
            comparisonRows = comparisonRows,
            acceptableWasteRows = acceptableWasteRows
        )
    }
}
