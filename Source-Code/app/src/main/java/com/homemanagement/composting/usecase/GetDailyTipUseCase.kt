package com.homemanagement.composting.usecase

import com.homemanagement.composting.model.DailyTip
import com.homemanagement.composting.model.TipCategory
import java.time.LocalDate

/**
 * Supplies categorized, scientifically grounded composting tips covering all
 * ten core topics. Rotates daily for the dashboard tip card.
 */
class GetDailyTipUseCase {

    operator fun invoke(date: LocalDate = LocalDate.now()): DailyTip {
        val index = Math.floorMod(date.dayOfYear - 1, tips.size)
        return tips[index]
    }

    fun allTips(): List<DailyTip> = tips

    fun tipsByCategory(category: TipCategory): List<DailyTip> =
        tips.filter { it.category == category }

    private companion object {
        val tips = listOf(
            // 1. Green/brown balance
            DailyTip(
                id = "balance_ratio",
                category = TipCategory.GREEN_BROWN_BALANCE,
                title = "Balance greens and browns",
                message = "Aim for roughly 1 part nitrogen-rich greens to 2–3 parts carbon-rich browns by volume whenever you feed the pile.",
                scienceNote = "Microbes use carbon for energy and nitrogen to build cellular proteins. A balanced mix prevents ammonia loss and sluggish decomposition."
            ),
            DailyTip(
                id = "balance_chop_and_coffee",
                category = TipCategory.GREEN_BROWN_BALANCE,
                title = "Layer fine greens with dry carbon",
                message = "Sprinkle coffee grounds, tea leaves and chopped vegetable peels in thin layers between dry leaves or shredded plain cardboard.",
                scienceNote = "Smaller pieces increase surface area for microbial enzymes, while thin layering stops dense wet mats from forming."
            ),
            // 2. Moisture
            DailyTip(
                id = "moisture_sponge_test",
                category = TipCategory.MOISTURE,
                title = "Keep it like a wrung-out sponge",
                message = "Squeeze a handful from the center: it should feel cool and damp and release at most 1–2 drops of water.",
                scienceNote = "Microorganisms absorb nutrients dissolved in a thin film of water. Too dry halts enzyme activity; waterlogging drives out oxygen."
            ),
            DailyTip(
                id = "moisture_rain_protection",
                category = TipCategory.MOISTURE,
                title = "Adjust moisture safely",
                message = "If soggy, mix in dry browns and improve drainage. If dusty-dry, mist lightly while turning instead of soaking with a hose.",
                scienceNote = "Excess free water fills pore spaces, leaches soluble nutrients and triggers anaerobic pockets that smell sour."
            ),
            // 3. Airflow
            DailyTip(
                id = "airflow_coarse_base",
                category = TipCategory.AIRFLOW,
                title = "Build a coarse bottom base",
                message = "Start bins with twigs, straw or torn corrugated cardboard so air enters from underneath and drainage holes stay clear.",
                scienceNote = "Aerobic composting bacteria rely on continuous oxygen diffusion through open pore spaces to break down organic matter cleanly."
            ),
            DailyTip(
                id = "airflow_clear_vents",
                category = TipCategory.AIRFLOW,
                title = "Keep vents open and layers loose",
                message = "Avoid stomping or pressing scraps down tightly, and periodically brush wet paste away from side ventilation holes.",
                scienceNote = "Compaction collapses pore channels, slowing oxygen exchange and cooling beneficial aerobic microbes."
            ),
            // 4. Turning
            DailyTip(
                id = "turning_aerate",
                category = TipCategory.TURNING,
                title = "Turn to refresh oxygen",
                message = "Fluff and mix the pile regularly, moving cooler, drier outer material into the active center.",
                scienceNote = "Turning breaks up clumps, re-introduces oxygen throughout the pile and exposes less-decomposed outer scraps to active microbes."
            ),
            DailyTip(
                id = "turning_break_clumps",
                category = TipCategory.TURNING,
                title = "Match turning to pile signs",
                message = "Turn promptly if the pile feels compacted, matted or smells sour—even outside your usual routine.",
                scienceNote = "Early aeration restores aerobic respiration before anaerobic bacteria dominate and release foul volatile gases."
            ),
            // 5. Unsuitable waste
            DailyTip(
                id = "unsuitable_animal_products",
                category = TipCategory.UNSUITABLE_WASTE,
                title = "Skip meat, fish, dairy and oils",
                message = "Keep meat, fish, dairy and cooking oils out of basic aerobic compost. Animal scraps may need specialized sealed systems like bokashi or digesters.",
                scienceNote = "Fats coat particles and block oxygen, while high-protein animal scraps putrefy quickly and can carry pathogens in cooler home piles."
            ),
            DailyTip(
                id = "unsuitable_hazards",
                category = TipCategory.UNSUITABLE_WASTE,
                title = "Exclude non-organics and chemicals",
                message = "Remove produce stickers, plastic tea-bag mesh, staples, glass, metal, painted wood, pet waste and chemical cleaners.",
                scienceNote = "Synthetic polymers do not biodegrade into humus, heavy residues persist in soil, and toxins harm beneficial decomposers."
            ),
            // 6. Odour control
            DailyTip(
                id = "odour_sour_fix",
                category = TipCategory.ODOUR_CONTROL,
                title = "Fix sour or rotten-egg odours",
                message = "If the bin smells sharp or swampy, fold in generous dry browns, clear drainage and fluff the pile to let air back in.",
                scienceNote = "Low-oxygen anaerobic decay generates hydrogen sulfide and organic acids. Restoring air and dry carbon stops these byproducts."
            ),
            DailyTip(
                id = "odour_ammonia_fix",
                category = TipCategory.ODOUR_CONTROL,
                title = "Fix ammonia-like odours",
                message = "A sharp ammonia smell means excess wet nitrogen—mix in extra dry leaves, straw or plain shredded cardboard.",
                scienceNote = "When nitrogen exceeds what microbes can assimilate, surplus nitrogen escapes as volatile ammonia gas."
            ),
            // 7. Pest prevention
            DailyTip(
                id = "pest_bury_scraps",
                category = TipCategory.PEST_PREVENTION,
                title = "Bury fresh scraps under browns",
                message = "Tuck every kitchen addition into the center and cover all visible moist scraps with a dry brown blanket.",
                scienceNote = "Fruit flies lay eggs on exposed fermenting surfaces; a dry carbon barrier masks scent cues and blocks direct access."
            ),
            DailyTip(
                id = "pest_secure_lid",
                category = TipCategory.PEST_PREVENTION,
                title = "Keep lids snug and surroundings tidy",
                message = "Wipe spilled liquids around the bin, use a fitted lid and avoid leaving overflowing open scrap bowls nearby.",
                scienceNote = "Removing accessible food scents and physical entry points reduces attraction for flies, ants, birds and rodents."
            ),
            // 8. Maturity
            DailyTip(
                id = "maturity_physical_signs",
                category = TipCategory.MATURITY,
                title = "Judge maturity by signs, not days",
                message = "Ready compost is dark brown, crumbly like soil, cool to the touch and smells earthy with scraps broken down—never rely on a fixed calendar date.",
                scienceNote = "Decomposition rate depends on ambient temperature, bin volume, particle size, moisture and C:N ratio, so time alone cannot confirm stability."
            ),
            DailyTip(
                id = "maturity_curing_sifting",
                category = TipCategory.MATURITY,
                title = "Pause feeding and cure before use",
                message = "Stop adding raw scraps while a batch finishes, then sift out chunky twigs or shells to seed your next active cycle.",
                scienceNote = "Unfinished compost can still consume soil nitrogen and emit organic acids that stress tender seedling roots."
            ),
            // 9. Location
            DailyTip(
                id = "location_shade_airflow",
                category = TipCategory.LOCATION,
                title = "Pick a shaded, breezy spot",
                message = "Set up your bin with good natural airflow and protection from scorching midday sun and heavy downpours.",
                scienceNote = "Moderate, sheltered conditions reduce rapid evaporation and prevent waterlogging while keeping microbial activity steady."
            ),
            DailyTip(
                id = "location_access_drainage",
                category = TipCategory.LOCATION,
                title = "Prioritize drainage and easy access",
                message = "Outdoors, place bins on level draining soil. On balconies or terraces, use a sturdy drip tray away from walls and clogged drains.",
                scienceNote = "Proper drainage prevents stagnant anaerobic leachate underneath the pile, and convenient placement improves routine care."
            ),
            // 10. Hygiene
            DailyTip(
                id = "hygiene_wash_hands",
                category = TipCategory.HYGIENE,
                title = "Wash hands and keep tools clean",
                message = "Rinse your hands with soap and water after turning or handling compost, and wear gloves if you have cuts or sensitive skin.",
                scienceNote = "Even healthy organic piles host diverse soil microbes and mold spores; basic hygiene keeps home composting safe."
            ),
            DailyTip(
                id = "hygiene_clean_caddy",
                category = TipCategory.HYGIENE,
                title = "Rinse your kitchen scrap caddy",
                message = "Empty countertop scrap containers regularly, rinse with warm water and dry briefly—avoid harsh disinfectants inside the compost bin.",
                scienceNote = "Frequent emptying limits indoor fruit flies and mold growth without introducing antimicrobial residues that kill compost life."
            )
        )
    }
}
