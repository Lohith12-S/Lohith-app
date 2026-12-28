package com.homemanagement.composting.usecase

import com.homemanagement.composting.model.SegregationCategory
import com.homemanagement.composting.utils.DateUtils
import org.junit.Assert.assertEquals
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
    fun `all tips are complete and meaningful`() {
        val useCase = GetDailyTipUseCase()
        val tips = useCase.allTips()

        assertTrue(tips.size >= 10)
        assertTrue(tips.all { it.title.isNotBlank() && it.message.isNotBlank() })
        assertEquals(tips.size, tips.map { it.title }.toSet().size)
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
    fun `date picker conversion round trips local start of day`() {
        val zone = ZoneId.of("Asia/Kolkata")
        val date = LocalDate.of(2026, 12, 28)
        val localStart = DateUtils.startOfDayMillis(date, zone)

        val pickerUtc = DateUtils.localStartOfDayToPickerUtcMillis(localStart, zone)
        val roundTripped = DateUtils.pickerUtcMillisToLocalStartOfDay(pickerUtc, zone)

        assertEquals(localStart, roundTripped)
    }
}
