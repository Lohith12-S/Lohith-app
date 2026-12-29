package com.homemanagement.composting.domain

import com.homemanagement.composting.model.WasteEntry
import com.homemanagement.composting.model.WasteEntryStatus
import com.homemanagement.composting.model.WasteType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class WasteReductionCalculatorTest {

    private val zone: ZoneId = ZoneId.of("UTC")
    private val today: LocalDate = LocalDate.of(2026, 12, 29)

    private fun millis(date: LocalDate): Long =
        date.atStartOfDay(zone).toInstant().toEpochMilli()

    @Test
    fun `empty entries produce zero metrics and null reduction percentage`() {
        val summary = WasteReductionCalculator.calculate(emptyList(), today = today, zoneId = zone)

        assertEquals(0.0, summary.total.compostedKg, 0.0001)
        assertEquals(0.0, summary.total.unconfirmedKg, 0.0001)
        assertEquals(0.0, summary.total.recordedTotalKg, 0.0001)
        assertNull(summary.total.landfillReductionPercent)
        assertNull(summary.filtered.landfillReductionPercent)
        assertFalse(summary.hasValidDenominator)
        assertTrue(summary.compostedBreakdown.isEmpty())
    }

    @Test
    fun `counts only COMPOSTED entries and separates unconfirmed and disposed waste`() {
        val entries = listOf(
            WasteEntry(id = 1, wasteType = WasteType.VEGETABLE_SCRAPS, weightKg = 2.0, dateMillis = millis(today), status = WasteEntryStatus.COMPOSTED),
            WasteEntry(id = 2, wasteType = WasteType.FRUIT_PEELS, weightKg = 1.0, dateMillis = millis(today), status = WasteEntryStatus.LOGGED),
            WasteEntry(id = 3, wasteType = WasteType.COFFEE_GROUNDS, weightKg = 1.0, dateMillis = millis(today.minusDays(1)), status = WasteEntryStatus.COMPOSTING),
            WasteEntry(id = 4, wasteType = WasteType.OTHER, weightKg = 1.0, dateMillis = millis(today.minusDays(1)), status = WasteEntryStatus.DISPOSED),
            WasteEntry(id = 5, wasteType = WasteType.DRY_LEAVES, weightKg = 9.0, dateMillis = millis(today), status = WasteEntryStatus.ARCHIVED)
        )

        val summary = WasteReductionCalculator.calculate(entries, today = today, zoneId = zone)

        // Daily (today): 2.0 composted, 1.0 unconfirmed, 3.0 total (archived ignored)
        assertEquals(2.0, summary.daily.compostedKg, 0.0001)
        assertEquals(1.0, summary.daily.unconfirmedKg, 0.0001)
        assertEquals(3.0, summary.daily.recordedTotalKg, 0.0001)

        // Total: 2.0 composted, 2.0 unconfirmed, 1.0 disposed, 5.0 total => 40.0%
        assertEquals(2.0, summary.total.compostedKg, 0.0001)
        assertEquals(1, summary.total.compostedCount)
        assertEquals(2.0, summary.total.unconfirmedKg, 0.0001)
        assertEquals(2, summary.total.unconfirmedCount)
        assertEquals(1.0, summary.total.disposedKg, 0.0001)
        assertEquals(5.0, summary.total.recordedTotalKg, 0.0001)
        assertTrue(summary.hasValidDenominator)
        assertEquals(40.0f, summary.total.landfillReductionPercent ?: -1f, 0.01f)
    }

    @Test
    fun `prevents double counting when duplicate positive ids appear`() {
        val duplicate = WasteEntry(
            id = 42,
            wasteType = WasteType.VEGETABLE_SCRAPS,
            weightKg = 3.5,
            dateMillis = millis(today),
            status = WasteEntryStatus.COMPOSTED
        )
        val summary = WasteReductionCalculator.calculate(
            entries = listOf(duplicate, duplicate),
            today = today,
            zoneId = zone
        )

        assertEquals(3.5, summary.total.compostedKg, 0.0001)
        assertEquals(1, summary.total.compostedCount)
        assertEquals(3.5, summary.total.recordedTotalKg, 0.0001)
    }

    @Test
    fun `weekly, monthly and date filters bucket entries accurately`() {
        // today = Tuesday 2026-12-29 (ISO week starts Monday 2026-12-28)
        val entries = listOf(
            WasteEntry(id = 1, weightKg = 1.0, dateMillis = millis(today), status = WasteEntryStatus.COMPOSTED), // today, week, month
            WasteEntry(id = 2, weightKg = 2.0, dateMillis = millis(today.minusDays(1)), status = WasteEntryStatus.COMPOSTED), // Mon Dec 28: week, month
            WasteEntry(id = 3, weightKg = 3.0, dateMillis = millis(LocalDate.of(2026, 12, 10)), status = WasteEntryStatus.COMPOSTED), // month only
            WasteEntry(id = 4, weightKg = 4.0, dateMillis = millis(LocalDate.of(2026, 11, 15)), status = WasteEntryStatus.COMPOSTED) // prior month
        )

        val all = WasteReductionCalculator.calculate(entries, ReductionDateFilter.ALL_TIME, today = today, zoneId = zone)
        assertEquals(1.0, all.daily.compostedKg, 0.0001)
        assertEquals(3.0, all.weekly.compostedKg, 0.0001)
        assertEquals(6.0, all.monthly.compostedKg, 0.0001)
        assertEquals(10.0, all.total.compostedKg, 0.0001)

        val last7 = WasteReductionCalculator.calculate(entries, ReductionDateFilter.LAST_7_DAYS, today = today, zoneId = zone)
        assertEquals(3.0, last7.filtered.compostedKg, 0.0001)

        val custom = WasteReductionCalculator.calculate(
            entries = entries,
            filter = ReductionDateFilter.CUSTOM,
            customStartMillis = millis(LocalDate.of(2026, 12, 1)),
            customEndMillis = millis(LocalDate.of(2026, 12, 20)),
            today = today,
            zoneId = zone
        )
        assertEquals(3.0, custom.filtered.compostedKg, 0.0001)
    }
}
