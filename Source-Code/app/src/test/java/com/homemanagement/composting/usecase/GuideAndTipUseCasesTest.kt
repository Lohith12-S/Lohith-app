package com.homemanagement.composting.usecase

import com.homemanagement.composting.model.SegregationCategory
import com.homemanagement.composting.model.SegregationItemIcon
import com.homemanagement.composting.model.TipCategory
import com.homemanagement.composting.utils.DateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class GuideAndTipUseCasesTest {

    @Test
    fun `daily tip is stable for the same date and rotates across days`() {
        val useCase = GetDailyTipUseCase()
        val date = LocalDate.of(2026, 1, 1)

        val first = useCase(date)

        assertEquals(first, useCase(date))
        assertTrue(first.title.isNotBlank())
        assertTrue(first.message.isNotBlank())

        val uniqueTitles = (0L until 20L)
            .map { useCase(date.plusDays(it)).title }
            .toSet()
        assertTrue(uniqueTitles.size > 1)
    }

    @Test
    fun `all tips are complete, categorized across all ten topics, and meaningful`() {
        val useCase = GetDailyTipUseCase()
        val tips = useCase.allTips()

        assertTrue(tips.size >= 20)
        assertTrue(tips.all { it.id.isNotBlank() && it.title.isNotBlank() && it.message.isNotBlank() && it.scienceNote.isNotBlank() })
        assertEquals(tips.size, tips.map { it.id }.toSet().size)
        assertEquals(tips.size, tips.map { it.title }.toSet().size)
        assertEquals(TipCategory.entries.toSet(), tips.map { it.category }.toSet())
        TipCategory.entries.forEach { category ->
            assertTrue("Missing tips for $category", useCase.tipsByCategory(category).isNotEmpty())
        }
    }

    @Test
    fun `segregation guide covers greens browns and avoid categories`() {
        val items = GetSegregationGuideUseCase()()

        assertTrue(items.size >= 10)
        SegregationCategory.entries.forEach { category ->
            val categoryItems = items.filter { it.category == category }
            assertTrue("Missing items for $category", categoryItems.isNotEmpty())
        }
        assertTrue(items.all { it.name.isNotBlank() && it.description.isNotBlank() })
    }

    @Test
    fun `segregation guide marks required kitchen and garden materials as suitable`() {
        val items = GetSegregationGuideUseCase()()
        val suitableNames = listOf(
            "Vegetable peels",
            "Fruit peels",
            "Coffee grounds",
            "Tea leaves",
            "Crushed eggshells",
            "Dry leaves",
            "Small garden waste"
        )

        suitableNames.forEach { name ->
            val item = items.firstOrNull { it.name == name }
            assertNotNull("Missing suitable material: $name", item)
            assertTrue(
                "$name should be a green or brown material",
                item!!.category == SegregationCategory.GREENS ||
                    item.category == SegregationCategory.BROWNS
            )
        }
    }

    @Test
    fun `segregation guide restricts animal products and keeps hazards out`() {
        val items = GetSegregationGuideUseCase()()

        val restrictedNames = listOf("Meat", "Fish", "Dairy", "Cooking oils")
        restrictedNames.forEach { name ->
            val item = items.firstOrNull { it.name == name }
            assertNotNull("Missing restricted material: $name", item)
            assertEquals(SegregationCategory.RESTRICTED, item!!.category)
            assertTrue("$name needs clear restriction guidance", item.suitability.contains("Restricted"))
        }

        val specializedNames = listOf("Meat", "Fish", "Dairy")
        specializedNames.forEach { name ->
            val item = items.first { it.name == name }
            assertTrue(
                "$name should point to specialized systems",
                item.suitability.contains("specialized systems", ignoreCase = true)
            )
        }

        val avoidNames = listOf("Plastic", "Glass", "Metal", "Chemicals")
        avoidNames.forEach { name ->
            val item = items.firstOrNull { it.name == name }
            assertNotNull("Missing avoid material: $name", item)
            assertEquals(SegregationCategory.AVOID, item!!.category)
            assertTrue("$name needs clear avoidance guidance", item.suitability.startsWith("Avoid"))
        }
    }

    @Test
    fun `segregation guide entries carry complete and unique practical guidance`() {
        val items = GetSegregationGuideUseCase()()

        assertEquals(items.size, items.map { it.id }.toSet().size)
        assertEquals(items.size, items.map { it.name }.toSet().size)
        assertEquals(SegregationItemIcon.entries.toSet(), items.map { it.icon }.toSet())
        items.forEach { item ->
            assertTrue("${item.name} description", item.description.isNotBlank())
            assertTrue("${item.name} suitability", item.suitability.isNotBlank())
            assertTrue("${item.name} handling", item.handling.isNotBlank())
            assertTrue("${item.name} reason", item.reason.isNotBlank())
        }
    }

    @Test
    fun `date picker conversion round trips local start of day`() {
        val zone = ZoneId.of("Asia/Kolkata")
        val date = LocalDate.of(2026, 12, 28)
        val localStart = DateUtils.startOfDayMillis(date, zone)

        val pickerUtc = DateUtils.localStartOfDayToPickerUtcMillis(localStart, zone)
        val roundTripped = DateUtils.pickerUtcMillisToLocalStartOfDay(pickerUtc, zone)

        assertEquals(localStart, roundTripped)
    }
}
