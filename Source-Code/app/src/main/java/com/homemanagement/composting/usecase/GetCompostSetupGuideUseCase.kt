package com.homemanagement.composting.usecase

import com.homemanagement.composting.model.CompostSetupStep
import com.homemanagement.composting.model.SetupChecklistItem
import com.homemanagement.composting.model.SetupGuideIllustration

/**
 * Provides the interactive nine-step composting setup guide.
 * Decomposition speed depends on local conditions, so steps judge readiness by
 * physical signs instead of promising a fixed completion time.
 */
class GetCompostSetupGuideUseCase {

    operator fun invoke(): List<CompostSetupStep> = steps

    private companion object {
        val steps = listOf(
            CompostSetupStep(
                id = "select_container",
                stepNumber = 1,
                title = "Select container",
                summary = "Pick a breathable bin sized for your kitchen scraps and space.",
                description = "Choose a compost container that matches where you live and how much kitchen waste your household produces. " +
                    "Good airflow and drainage matter more than expensive hardware. A lidded aerobic bin, slatted wooden box, tumbling composter, or perforated ceramic pot all work well for basic home composting.",
                practicalTips = listOf(
                    "Balconies and patios suit a compact closed bin or dual-chamber tumbler with a drip tray.",
                    "Backyards can use an open-bottom bin resting directly on soil so helpful microbes and worms move in naturally.",
                    "Look for vent holes on the sides or a mesh base so oxygen can circulate and extra liquid can drain."
                ),
                commonMistakes = listOf(
                    "Using a completely airtight bucket, which traps moisture and creates sour anaerobic odors.",
                    "Choosing a container too large to turn comfortably or too small to hold a balanced mix of scraps.",
                    "Skipping a drip tray indoors or on tiled balconies, leading to staining."
                ),
                checklist = listOf(
                    SetupChecklistItem(
                        id = "select_container_sized",
                        label = "Chosen a bin size that fits my space and daily scraps"
                    ),
                    SetupChecklistItem(
                        id = "select_container_vented",
                        label = "Confirmed ventilation holes and drainage are present"
                    ),
                    SetupChecklistItem(
                        id = "select_container_lid",
                        label = "Added a snug lid or breathable cover to keep pests out"
                    )
                ),
                illustration = SetupGuideIllustration.SELECT_CONTAINER
            ),
            CompostSetupStep(
                id = "choose_location",
                stepNumber = 2,
                title = "Choose ventilated location",
                summary = "Place the bin where air flows freely and temperatures stay moderate.",
                description = "Set up your container in a well-ventilated, easily accessible spot protected from heavy rain and harsh midday sun. " +
                    "Easy access encourages consistent sorting and turning, while shade and steady airflow help prevent the pile from drying out or becoming waterlogged.",
                practicalTips = listOf(
                    "Aim for partial shade or gentle morning sun so moisture stays more stable.",
                    "Leave space around the bin to open the lid, stir the pile, and collect finished compost.",
                    "Outdoors, place it on bare soil or level draining ground rather than low puddles."
                ),
                commonMistakes = listOf(
                    "Tucking the bin into a cramped, unventilated corner where odors linger and turning is awkward.",
                    "Leaving it in full scorching sun all day, which dries the top layer quickly.",
                    "Placing it directly against wooden walls or fences where dampness can cause rot."
                ),
                checklist = listOf(
                    SetupChecklistItem(
                        id = "choose_location_airflow",
                        label = "Selected a spot with good natural airflow"
                    ),
                    SetupChecklistItem(
                        id = "choose_location_shelter",
                        label = "Protected the bin from heavy rain and harsh direct sun"
                    ),
                    SetupChecklistItem(
                        id = "choose_location_access",
                        label = "Confirmed comfortable room to add scraps and turn the pile"
                    )
                ),
                illustration = SetupGuideIllustration.CHOOSE_LOCATION
            ),
            CompostSetupStep(
                id = "add_first_brown_layer",
                stepNumber = 3,
                title = "Add dry brown layer",
                summary = "Build a coarse carbon base for drainage and air pockets.",
                description = "Start the bin with a generous bottom layer of coarse, dry, carbon-rich brown materials. " +
                    "This starter cushion absorbs excess moisture coming from kitchen scraps, keeps drainage holes clear, and lifts the pile slightly so air can reach underneath.",
                practicalTips = listOf(
                    "Mix small twigs, torn plain corrugated cardboard, dry leaves, or clean straw for structure.",
                    "Shred or tear flat paper and cardboard so pieces do not mat into a solid sheet.",
                    "Keep the base layer fluffy and a few handfuls deep before adding wet scraps."
                ),
                commonMistakes = listOf(
                    "Dumping wet kitchen scraps straight onto the bare bin floor, which blocks drainage.",
                    "Using glossy, waxed, coated, or heavily taped cardboard.",
                    "Packing the bottom tightly with fine sawdust, which restricts airflow."
                ),
                checklist = listOf(
                    SetupChecklistItem(
                        id = "first_brown_coarse",
                        label = "Added coarse twigs, dry leaves, or torn cardboard at the base"
                    ),
                    SetupChecklistItem(
                        id = "first_brown_uncoated",
                        label = "Removed tape, staples, and glossy coated packaging"
                    ),
                    SetupChecklistItem(
                        id = "first_brown_fluffy",
                        label = "Left the starter layer loose for drainage and airflow"
                    )
                ),
                illustration = SetupGuideIllustration.FIRST_BROWN_LAYER
            ),
            CompostSetupStep(
                id = "add_green_waste",
                stepNumber = 4,
                title = "Add kitchen green waste",
                summary = "Layer chopped, nitrogen-rich scraps in the center.",
                description = "Spread a thin layer of suitable fresh kitchen scraps—such as vegetable peels, fruit peels, coffee grounds, tea leaves, crushed eggshells, or small garden waste—over the brown base. " +
                    "Greens supply nitrogen and moisture that energize the microbes driving decomposition.",
                practicalTips = listOf(
                    "Chop thick stems, peels, and cores into smaller pieces to expose more surface area.",
                    "Keep greens toward the center, away from the walls, to help retain warmth and deter pests.",
                    "Remove produce stickers, rubber bands, plastic tea-bag mesh, and staples beforehand."
                ),
                commonMistakes = listOf(
                    "Adding meat, fish, dairy, cooking oils, plastic, glass, metal, or chemicals to a basic pile.",
                    "Tossing in large whole scraps that stay recognizable far longer than chopped pieces.",
                    "Adding a very thick wet layer of greens all at once without browns to balance it."
                ),
                checklist = listOf(
                    SetupChecklistItem(
                        id = "green_waste_suitable",
                        label = "Sorted out restricted or non-compostable items"
                    ),
                    SetupChecklistItem(
                        id = "green_waste_chopped",
                        label = "Chopped kitchen scraps into small pieces"
                    ),
                    SetupChecklistItem(
                        id = "green_waste_spread",
                        label = "Spread a thin layer toward the center of the bin"
                    )
                ),
                illustration = SetupGuideIllustration.GREEN_WASTE_LAYER
            ),
            CompostSetupStep(
                id = "add_second_brown_layer",
                stepNumber = 5,
                title = "Add another brown layer",
                summary = "Blanket fresh scraps with dry browns to lock out flies and odors.",
                description = "Cover every fresh addition of kitchen greens completely with another layer of dry brown material—aiming roughly for 2 to 3 parts browns for every 1 part greens by volume. " +
                    "This protective cap keeps fruit flies away, neutralizes odors, absorbs surplus moisture, and feeds microbes steady carbon.",
                practicalTips = listOf(
                    "Keep a dry bucket of shredded cardboard, coco coir, or dry leaves right beside the bin.",
                    "Cover visible food scraps fully so nothing moist sits exposed on top.",
                    "Mix lightly into the upper layer when you want faster contact between greens and browns."
                ),
                commonMistakes = listOf(
                    "Leaving kitchen scraps uncovered on the surface, inviting fruit flies and gnats.",
                    "Adding too few browns compared to wet scraps, causing a slimy, smelly pile.",
                    "Using chemically treated wood shavings or dyed wrapping paper."
                ),
                checklist = listOf(
                    SetupChecklistItem(
                        id = "second_brown_covered",
                        label = "Covered all visible green scraps with dry browns"
                    ),
                    SetupChecklistItem(
                        id = "second_brown_ratio",
                        label = "Balanced roughly 1 part greens to 2–3 parts browns"
                    ),
                    SetupChecklistItem(
                        id = "second_brown_stash",
                        label = "Stored extra dry browns nearby for future feedings"
                    )
                ),
                illustration = SetupGuideIllustration.SECOND_BROWN_LAYER
            ),
            CompostSetupStep(
                id = "maintain_moisture",
                stepNumber = 6,
                title = "Maintain moisture",
                summary = "Aim for the dampness of a wrung-out sponge.",
                description = "Microbes need a thin film of water to digest organic matter, but too much water pushes out oxygen. " +
                    "Test a handful of material by squeezing it: it should feel cool and damp like a wrung-out sponge, yielding at most a drop or two of water—never dripping or bone dry.",
                practicalTips = listOf(
                    "If the pile feels dusty or crumbly-dry, sprinkle small amounts of water evenly while mixing.",
                    "If it drips or feels soggy, fold in dry shredded paper, cardboard, or dry leaves.",
                    "Check moisture more closely during hot, windy, or unusually rainy weather."
                ),
                commonMistakes = listOf(
                    "Soaking the pile with a hose, which washes out nutrients and creates anaerobic sludge.",
                    "Assuming wet kitchen scraps alone keep the pile balanced across every layer.",
                    "Ignoring dry pockets along the outer edges of the container."
                ),
                checklist = listOf(
                    SetupChecklistItem(
                        id = "moisture_squeeze_test",
                        label = "Performed the wrung-out sponge squeeze test"
                    ),
                    SetupChecklistItem(
                        id = "moisture_adjusted",
                        label = "Added water if dry or dry browns if overly wet"
                    ),
                    SetupChecklistItem(
                        id = "moisture_lid_check",
                        label = "Checked that the cover protects against soaking rain"
                    )
                ),
                illustration = SetupGuideIllustration.MAINTAIN_MOISTURE
            ),
            CompostSetupStep(
                id = "turn_compost",
                stepNumber = 7,
                title = "Turn compost",
                summary = "Mix and aerate the pile regularly to supply fresh oxygen.",
                description = "Aerating brings oxygen back into the middle of the pile, moves cooler outer materials inward, and breaks up dense clumps that trap odors. " +
                    "Use a garden fork, compost aerator tool, or tumble drum rotation to fluff the layers rather than packing them down.",
                practicalTips = listOf(
                    "Turn more frequently when the pile smells sour, feels compacted, or stays cool despite fresh scraps.",
                    "Work material from the outside edges toward the active center as you mix.",
                    "Give dry layers a light mist as you turn if they look dusty."
                ),
                commonMistakes = listOf(
                    "Never mixing the pile, allowing wet layers to mat and turn smelly.",
                    "Over-compacting or stomping material down instead of keeping it airy.",
                    "Only stirring the top surface while leaving the bottom untouched."
                ),
                checklist = listOf(
                    SetupChecklistItem(
                        id = "turn_compost_center",
                        label = "Brought outer materials into the center while mixing"
                    ),
                    SetupChecklistItem(
                        id = "turn_compost_clumps",
                        label = "Broke up dense or matted wet clumps"
                    ),
                    SetupChecklistItem(
                        id = "turn_compost_airy",
                        label = "Left the pile loose and airy rather than packed"
                    )
                ),
                illustration = SetupGuideIllustration.TURN_COMPOST
            ),
            CompostSetupStep(
                id = "monitor_decomposition",
                stepNumber = 8,
                title = "Monitor decomposition",
                summary = "Watch color, smell, texture, and volume—never a rigid clock.",
                description = "Every compost pile moves at its own pace based on ambient temperature, moisture, oxygen, bin volume, particle size, and your greens-to-browns mix. " +
                    "Never rely on a guaranteed calendar date. Instead, check physical clues: shrinking volume, darkening color, softening scraps, and a pleasant earthy scent.",
                practicalTips = listOf(
                    "Expect cooler weather, larger scraps, or drier mixes to slow activity naturally.",
                    "Let the material rest and cure without adding fresh scraps once most items are no longer recognizable.",
                    "Use smell as an early guide: sweet or earthy means healthy, while sour or ammonia notes signal a mix imbalance."
                ),
                commonMistakes = listOf(
                    "Assuming compost must be finished by a fixed date regardless of conditions.",
                    "Continuing to stir raw kitchen waste into a batch you want to finish and cure.",
                    "Ignoring strong odors, sliminess, or dry inactivity instead of adjusting browns, greens, or air."
                ),
                checklist = listOf(
                    SetupChecklistItem(
                        id = "monitor_smell",
                        label = "Checked odor is earthy and mild rather than sour or rotten"
                    ),
                    SetupChecklistItem(
                        id = "monitor_texture",
                        label = "Observed darkening color and shrinking volume over time"
                    ),
                    SetupChecklistItem(
                        id = "monitor_signs",
                        label = "Judged progress by physical signs instead of a fixed date"
                    )
                ),
                illustration = SetupGuideIllustration.MONITOR_DECOMPOSITION
            ),
            CompostSetupStep(
                id = "collect_finished_compost",
                stepNumber = 9,
                title = "Collect finished compost",
                summary = "Harvest dark, crumbly, earthy material and sift back unfinished bits.",
                description = "Collect compost only when it truly looks and smells finished: deep brown or dark, crumbly and soil-like in texture, cool to the touch, and pleasant like forest earth. " +
                    "No single timeline fits every household, so harvest based on maturity rather than calendar expectations.",
                practicalTips = listOf(
                    "Sift out larger twigs, nutshells, or unfinished pieces and return them to your next batch as a starter.",
                    "Mix finished compost gently into garden beds or potting soil, or spread it as a light top dressing.",
                    "Store extra finished compost in a breathable, covered container away from soaking rain."
                ),
                commonMistakes = listOf(
                    "Using immature, warm, or smelly compost directly around delicate seedlings.",
                    "Throwing away chunky sifted pieces instead of recycling them into the next active bin.",
                    "Sealing finished compost inside airtight plastic bags while still damp."
                ),
                checklist = listOf(
                    SetupChecklistItem(
                        id = "collect_maturity",
                        label = "Confirmed dark, crumbly, cool, earthy-smelling texture"
                    ),
                    SetupChecklistItem(
                        id = "collect_sift",
                        label = "Sifted out unfinished bits to start the next batch"
                    ),
                    SetupChecklistItem(
                        id = "collect_store",
                        label = "Used in soil or stored in a breathable covered container"
                    )
                ),
                illustration = SetupGuideIllustration.COLLECT_FINISHED_COMPOST
            )
        )
    }
}
