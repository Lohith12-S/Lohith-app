package com.homemanagement.composting.domain

import com.homemanagement.composting.model.CompostBatch
import com.homemanagement.composting.model.CompostBatchStatus
import com.homemanagement.composting.model.CompostCycleStage
import com.homemanagement.composting.model.CompostingMethod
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
import java.util.Locale

class ChartsDataBuilderTest {

    private val zone: ZoneId = ZoneId.of("UTC")
    private val today: LocalDate = LocalDate.of(2026, 12, 29) // Tuesday

    private fun millis(date: LocalDate): Long =
        date.atStartOfDay(zone).toInstant().toEpochMilli()

    @Test
    fun `empty dataset produces safe zero bars and empty breakdowns`() {
        val data = ChartsDataBuilder.build(
            entries = emptyList(),
            activeBatch = null,
            today = today,
            zoneId = zone,
            locale = Locale.ENGLISH
        )

        assertEquals(7, data.dailyBars.size)
        assertEquals(4, data.weeklyBars.size)
        assertEquals(6, data.monthlyBars.size)
        assertTrue(data.dailyBars.all { it.valueKg == 0.0 })
        assertTrue(data.weeklyBars.all { it.valueKg == 0.0 })
        assertTrue(data.monthlyBars.all { it.valueKg == 0.0 })
        assertTrue(data.categoryBreakdown.isEmpty())
        assertTrue(data.methodBreakdown.isEmpty())
        assertFalse(data.hasEntries)
        assertNull(data.activeBatchName)
        assertEquals(0f, data.activeCycleProgress, 0.0001f)
        assertEquals(1.0, ChartsDataBuilder.computeAxisMax(data.dailyBars), 0.0001)
    }

    @Test
    fun `aggregates daily, weekly, monthly, category and method data without archived or duplicates`() {
        val dup = WasteEntry(
            id = 1,
            wasteType = WasteType.VEGETABLE_SCRAPS,
            weightKg = 1.5,
            dateMillis = millis(today),
            compostingMethod = CompostingMethod.COMPOST_BIN,
            status = WasteEntryStatus.COMPOSTED
        )
        val entries = listOf(
            dup,
            dup, // duplicate ID must be ignored
            WasteEntry(
                id = 2,
                wasteType = WasteType.COFFEE_GROUNDS,
                weightKg = 0.5,
                dateMillis = millis(today.minusDays(1)), // Dec 28 (this ISO week)
                compostingMethod = CompostingMethod.VERMICOMPOST,
                status = WasteEntryStatus.LOGGED
            ),
            WasteEntry(
                id = 3,
                wasteType = WasteType.FRUIT_PEELS,
                weightKg = 2.0,
                dateMillis = millis(LocalDate.of(2026, 12, 10)),
                compostingMethod = CompostingMethod.COMPOST_BIN,
                status = WasteEntryStatus.COMPOSTED
            ),
            WasteEntry(
                id = 4,
                wasteType = WasteType.DRY_LEAVES,
                weightKg = 8.0,
                dateMillis = millis(today),
                compostingMethod = CompostingMethod.TERRACE,
                status = WasteEntryStatus.ARCHIVED
            )
        )
        val batch = CompostBatch(
            id = 10,
            binName = "Balcony bin",
            startDateMillis = millis(today.minusDays(12)),
            status = CompostBatchStatus.ACTIVE,
            currentStage = CompostCycleStage.ACTIVE_DECOMPOSITION
        )

        val data = ChartsDataBuilder.build(entries, batch, today = today, zoneId = zone, locale = Locale.ENGLISH)

        assertTrue(data.hasEntries)
        assertEquals(4.0, data.totalKg, 0.0001)
        assertEquals(3.5, data.compostedKg, 0.0001)
        assertEquals(0.5, data.unconfirmedKg, 0.0001)

        // Last daily bar = Today
        assertEquals("Today", data.dailyBars.last().label)
        assertEquals(1.5, data.dailyBars.last().valueKg, 0.0001)

        // Last weekly bar = This wk (Dec 28 + Dec 29 = 2.0 kg)
        assertEquals("This wk", data.weeklyBars.last().label)
        assertEquals(2.0, data.weeklyBars.last().valueKg, 0.0001)

        // Last monthly bar = Dec (4.0 kg)
        assertEquals("Dec", data.monthlyBars.last().label)
        assertEquals(4.0, data.monthlyBars.last().valueKg, 0.0001)

        // Category & method breakdown sorted descending
        assertEquals(WasteType.FRUIT_PEELS, data.categoryBreakdown.first().wasteType)
        assertEquals(CompostingMethod.COMPOST_BIN, data.methodBreakdown.first().method)
        assertEquals(3.5, data.methodBreakdown.first().totalWeightKg, 0.0001)

        // Active batch progress reflects stage, not elapsed days alone
        assertEquals("Balcony bin", data.activeBatchName)
        assertEquals(CompostCycleStage.ACTIVE_DECOMPOSITION, data.activeCycleStage)
        assertEquals(0.5f, data.activeCycleProgress, 0.0001f)
        assertEquals(12, data.elapsedDays)
    }

    @Test
    fun `computeAxisMax returns rounded honest positive bounds`() {
        assertEquals(1.0, ChartsDataBuilder.computeAxisMax(listOf(ChartBarPoint("a", 0.4))), 0.0001)
        assertEquals(2.0, ChartsDataBuilder.computeAxisMax(listOf(ChartBarPoint("a", 1.7))), 0.0001)
        assertEquals(5.0, ChartsDataBuilder.computeAxisMax(listOf(ChartBarPoint("a", 3.2))), 0.0001)
        assertEquals(10.0, ChartsDataBuilder.computeAxisMax(listOf(ChartBarPoint("a", 7.1))), 0.0001)
        assertEquals(25.0, ChartsDataBuilder.computeAxisMax(listOf(ChartBarPoint("a", 21.3))), 0.0001)
    }
}
