package com.homemanagement.composting.usecase

import com.homemanagement.composting.model.DailyTip
import java.time.LocalDate

class GetDailyTipUseCase {

    operator fun invoke(date: LocalDate = LocalDate.now()): DailyTip {
        val index = Math.floorMod(date.dayOfYear - 1, tips.size)
        return tips[index]
    }

    fun allTips(): List<DailyTip> = tips

    private companion object {
        val tips = listOf(
            DailyTip(
                title = "Balance greens and browns",
                message = "Add roughly one part nitrogen-rich greens to two or three parts carbon-rich browns for a healthy, odor-free pile."
            ),
            DailyTip(
                title = "Chop scraps smaller",
                message = "Smaller pieces break down faster. Chop vegetable peels and stems before adding them to the bin."
            ),
            DailyTip(
                title = "Keep it like a wrung-out sponge",
                message = "Your compost should feel moist but not soggy. Add browns if it is too wet and a little water if it is dry."
            ),
            DailyTip(
                title = "Turn the pile weekly",
                message = "Turning adds oxygen, which helps beneficial microbes work faster and keeps odors away."
            ),
            DailyTip(
                title = "Bury food scraps",
                message = "Cover fresh kitchen scraps with a handful of browns or finished compost to reduce fruit flies."
            ),
            DailyTip(
                title = "Add shredded paper",
                message = "Plain paper, newspaper and cardboard make great browns. Avoid glossy or coated packaging."
            ),
            DailyTip(
                title = "Skip meat and dairy",
                message = "Meat, fish, bones and dairy can attract pests and create strong odors. Leave them out of home compost."
            ),
            DailyTip(
                title = "Save your eggshells",
                message = "Crushed eggshells add calcium to the compost and help balance acidity."
            ),
            DailyTip(
                title = "Reuse coffee grounds",
                message = "Coffee grounds and paper filters are excellent greens. Mix them in and cover with browns."
            ),
            DailyTip(
                title = "Watch the moisture",
                message = "Heavy rain can waterlog a pile. Keep your bin covered and add dry leaves or cardboard after storms."
            ),
            DailyTip(
                title = "Know when it is ready",
                message = "Finished compost is dark, crumbly and smells earthy. Large pieces can go back into the next batch."
            ),
            DailyTip(
                title = "Feed your garden",
                message = "Mix finished compost into soil or use it as a top dressing to give plants a slow-release nutrient boost."
            )
        )
    }
}
