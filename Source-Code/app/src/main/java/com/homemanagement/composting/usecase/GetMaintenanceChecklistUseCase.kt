package com.homemanagement.composting.usecase

import com.homemanagement.composting.model.MaintenanceChecklistDefinition
import com.homemanagement.composting.model.MaintenanceItemType

/**
 * Provides definitions and practical guidance for the eight routine composting
 * maintenance checks. Never guarantees a fixed completion time.
 */
class GetMaintenanceChecklistUseCase {

    operator fun invoke(): List<MaintenanceChecklistDefinition> = definitions

    private companion object {
        val definitions = listOf(
            MaintenanceChecklistDefinition(
                type = MaintenanceItemType.MOISTURE,
                title = "Moisture",
                summary = "Run the wrung-out-sponge squeeze test on material from the center.",
                guidance = "Material should feel cool and damp like a wrung-out sponge, yielding at most 1–2 drops. " +
                    "Excess moisture displaces air and causes sour smells; adjust safely with dry browns or light misting.",
                defaultNote = "Checked moisture with squeeze test."
            ),
            MaintenanceChecklistDefinition(
                type = MaintenanceItemType.AIRFLOW,
                title = "Airflow",
                summary = "Confirm vents, drainage holes and loose air pockets are clear.",
                guidance = "Oxygen keeps aerobic microbes active and odors low. Clear clogged side vents, " +
                    "avoid packing scraps down, and mix coarse dry pieces through dense pockets.",
                defaultNote = "Checked vents and loosened compacted pockets."
            ),
            MaintenanceChecklistDefinition(
                type = MaintenanceItemType.TURNING,
                title = "Turning",
                summary = "Mix outer edges into the center to refresh oxygen and heat.",
                guidance = "Use a fork, aerator stick or drum turn to fluff material instead of compacting it. " +
                    "Recording a completed turn also updates your Progress Tracker's last turning date.",
                defaultNote = "Turned and aerated the compost pile."
            ),
            MaintenanceChecklistDefinition(
                type = MaintenanceItemType.ADD_BROWNS,
                title = "Adding brown materials",
                summary = "Top fresh greens with dry leaves, shredded cardboard or straw.",
                guidance = "Aim roughly for 2–3 parts dry browns for every 1 part moist greens. " +
                    "Browns absorb extra water, prevent matting and keep flies away.",
                defaultNote = "Added dry brown materials to balance moisture."
            ),
            MaintenanceChecklistDefinition(
                type = MaintenanceItemType.ODOURS,
                title = "Odours",
                summary = "Confirm the pile smells mild and earthy rather than sour or sharp.",
                guidance = "A sour or rotten-egg smell signals too much moisture or low air—fold in browns and turn. " +
                    "An ammonia smell signals excess greens—mix in more carbon-rich browns.",
                defaultNote = "Checked pile odor; remained mild and earthy."
            ),
            MaintenanceChecklistDefinition(
                type = MaintenanceItemType.PESTS,
                title = "Pests",
                summary = "Inspect lid seal, exposed scraps and surrounding area.",
                guidance = "Bury kitchen waste completely under dry browns, keep lids snug, and keep meat, fish, " +
                    "dairy and oily leftovers out of basic aerobic bins to deter flies and rodents.",
                defaultNote = "Checked bin seal and confirmed scraps are covered."
            ),
            MaintenanceChecklistDefinition(
                type = MaintenanceItemType.DECOMPOSITION,
                title = "Decomposition",
                summary = "Observe darkening color, softening scraps and shrinking volume.",
                guidance = "Track progress by physical changes rather than calendar dates. " +
                    "If scraps look unchanged, chop future additions smaller and check air, moisture and ratio.",
                defaultNote = "Observed active breakdown and shrinking volume."
            ),
            MaintenanceChecklistDefinition(
                type = MaintenanceItemType.MATURITY,
                title = "Maturity",
                summary = "Inspect readiness signs before marking a cycle Ready for Use.",
                guidance = "Finished compost is deep brown, crumbly like soil, cool to the touch and pleasant like earth " +
                    "with scraps broken down. Never judge maturity by elapsed days alone.",
                defaultNote = "Inspected maturity signs (color, texture, smell, feel)."
            )
        )
    }
}
