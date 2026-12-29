package com.homemanagement.composting.domain

import com.homemanagement.composting.model.WasteEntry
import com.homemanagement.composting.model.WasteEntryStatus
import com.homemanagement.composting.model.WasteType
import com.homemanagement.composting.model.WasteTypeBreakdown
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.temporal.WeekFields

/**
 * Date range filter for the Waste Reduction Calculator.
 */
enum class ReductionDateFilter(val label: String) {
    ALL_TIME("All time"),
    TODAY("Today"),
    LAST_7_DAYS("Last 7 days"),
    LAST_30_DAYS("Last 30 days"),
    CUSTOM("Custom")
}

/**
 * Breakdown of confirmed composted vs. unconfirmed waste for a period or filter scope.
 * Never invents carbon/CO2 savings and prevents double counting by deduplicating entry IDs.
 */
data class ReductionMetrics(
    val compostedKg: Double = 0.0,
    val compostedCount: Int = 0,
    val unconfirmedKg: Double = 0.0,
    val unconfirmedCount: Int = 0,
    val disposedKg: Double = 0.0,
    val disposedCount: Int = 0,
    val recordedTotalKg: Double = 0.0,
    val totalCount: Int = 0
) {
    /**
     * Landfill reduction estimate (%) computed only when a valid positive
     * recorded total-waste denominator exists. Returns null otherwise.
     */
    val landfillReductionPercent: Float?
        get() = if (recordedTotalKg > 0.0) {
            ((compostedKg / recordedTotalKg) * 100.0).toFloat().coerceIn(0f, 100f)
        } else {
            null
        }
}

/**
 * Complete waste reduction calculation derived solely from actual Room waste entries.
 */
data class WasteReductionSummary(
    val daily: ReductionMetrics = ReductionMetrics(),
    val weekly: ReductionMetrics = ReductionMetrics(),
    val monthly: ReductionMetrics = ReductionMetrics(),
    val total: ReductionMetrics = ReductionMetrics(),
    val filtered: ReductionMetrics = ReductionMetrics(),
    val compostedBreakdown: List<WasteTypeBreakdown> = emptyList(),
    val hasValidDenominator: Boolean = false
)

/**
 * Pure, deterministic calculator for waste reduction metrics.
 *
 * Rules:
 * - Only WasteEntry records with status == COMPOSTED count as successfully composted.
 * - LOGGED and COMPOSTING records are kept strictly separate as unconfirmed waste.
 * - DISPOSED records remain in the recorded total denominator (not composted).
 * - ARCHIVED records are excluded.
 * - Deduplicates entries by non-zero id to guarantee zero double counting.
 * - Never adds CompostBatch harvested weights (avoids double counting with entries).
 * - Landfill reduction % is null when no valid recorded denominator (> 0 kg) exists.
 * - Never estimates or fabricates carbon savings.
 */
object WasteReductionCalculator {

    fun calculate(
        entries: List<WasteEntry>,
        filter: ReductionDateFilter = ReductionDateFilter.ALL_TIME,
        customStartMillis: Long? = null,
        customEndMillis: Long? = null,
        today: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): WasteReductionSummary {
        // Deduplicate by positive ID and exclude archived entries and non-positive weights.
        val seenPositiveIds = mutableSetOf<Long>()
        val activeEntries = entries.filter { entry ->
            if (entry.status == WasteEntryStatus.ARCHIVED || entry.weightKg <= 0.0) {
                false
            } else if (entry.id > 0L) {
                seenPositiveIds.add(entry.id)
            } else {
                true
            }
        }

        // Calendar buckets relative to 'today'
        val weekFields = WeekFields.ISO
        val currentWeek = today.get(weekFields.weekOfWeekBasedYear())
        val currentWeekYear = today.get(weekFields.weekBasedYear())
        val currentMonth = YearMonth.from(today)

        val dailyEntries = activeEntries.filter { entryDate(it, zoneId) == today }
        val weeklyEntries = activeEntries.filter { entry ->
            val d = entryDate(entry, zoneId)
            d.get(weekFields.weekBasedYear()) == currentWeekYear &&
                d.get(weekFields.weekOfWeekBasedYear()) == currentWeek
        }
        val monthlyEntries = activeEntries.filter { YearMonth.from(entryDate(it, zoneId)) == currentMonth }

        // Filtered scope
        val filteredEntries = filterEntries(
            entries = activeEntries,
            filter = filter,
            customStartMillis = customStartMillis,
            customEndMillis = customEndMillis,
            today = today,
            zoneId = zoneId
        )

        val totalMetrics = computeMetrics(activeEntries)
        val filteredMetrics = computeMetrics(filteredEntries)

        val confirmedInFilter = filteredEntries.filter { it.status == WasteEntryStatus.COMPOSTED }
        val confirmedTotalKg = filteredMetrics.compostedKg
        val breakdown = confirmedInFilter
            .groupBy { it.wasteType }
            .map { (type: WasteType, group: List<WasteEntry>) ->
                val weight = group.sumOf { it.weightKg }
                WasteTypeBreakdown(
                    wasteType = type,
                    totalWeightKg = weight,
                    entryCount = group.size,
                    shareOfTotal = if (confirmedTotalKg > 0.0) {
                        (weight / confirmedTotalKg).toFloat().coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                )
            }
            .sortedByDescending { it.totalWeightKg }

        return WasteReductionSummary(
            daily = computeMetrics(dailyEntries),
            weekly = computeMetrics(weeklyEntries),
            monthly = computeMetrics(monthlyEntries),
            total = totalMetrics,
            filtered = filteredMetrics,
            compostedBreakdown = breakdown,
            hasValidDenominator = filteredMetrics.recordedTotalKg > 0.0
        )
    }

    private fun filterEntries(
        entries: List<WasteEntry>,
        filter: ReductionDateFilter,
        customStartMillis: Long?,
        customEndMillis: Long?,
        today: LocalDate,
        zoneId: ZoneId
    ): List<WasteEntry> = when (filter) {
        ReductionDateFilter.ALL_TIME -> entries
        ReductionDateFilter.TODAY -> entries.filter { entryDate(it, zoneId) == today }
        ReductionDateFilter.LAST_7_DAYS -> {
            val start = today.minusDays(6)
            entries.filter {
                val d = entryDate(it, zoneId)
                !d.isBefore(start) && !d.isAfter(today)
            }
        }
        ReductionDateFilter.LAST_30_DAYS -> {
            val start = today.minusDays(29)
            entries.filter {
                val d = entryDate(it, zoneId)
                !d.isBefore(start) && !d.isAfter(today)
            }
        }
        ReductionDateFilter.CUSTOM -> {
            val startDate = customStartMillis?.let {
                Instant.ofEpochMilli(it).atZone(zoneId).toLocalDate()
            }
            val endDate = customEndMillis?.let {
                Instant.ofEpochMilli(it).atZone(zoneId).toLocalDate()
            }
            entries.filter { entry ->
                val d = entryDate(entry, zoneId)
                val afterStart = startDate == null || !d.isBefore(startDate)
                val beforeEnd = endDate == null || !d.isAfter(endDate)
                afterStart && beforeEnd
            }
        }
    }

    private fun computeMetrics(entries: List<WasteEntry>): ReductionMetrics {
        var compostedKg = 0.0
        var compostedCount = 0
        var unconfirmedKg = 0.0
        var unconfirmedCount = 0
        var disposedKg = 0.0
        var disposedCount = 0

        entries.forEach { entry ->
            when (entry.status) {
                WasteEntryStatus.COMPOSTED -> {
                    compostedKg += entry.weightKg
                    compostedCount += 1
                }
                WasteEntryStatus.LOGGED, WasteEntryStatus.COMPOSTING -> {
                    unconfirmedKg += entry.weightKg
                    unconfirmedCount += 1
                }
                WasteEntryStatus.DISPOSED -> {
                    disposedKg += entry.weightKg
                    disposedCount += 1
                }
                WasteEntryStatus.ARCHIVED -> Unit
            }
        }

        val recordedTotalKg = compostedKg + unconfirmedKg + disposedKg
        val totalCount = compostedCount + unconfirmedCount + disposedCount

        return ReductionMetrics(
            compostedKg = compostedKg,
            compostedCount = compostedCount,
            unconfirmedKg = unconfirmedKg,
            unconfirmedCount = unconfirmedCount,
            disposedKg = disposedKg,
            disposedCount = disposedCount,
            recordedTotalKg = recordedTotalKg,
            totalCount = totalCount
        )
    }

    private fun entryDate(entry: WasteEntry, zoneId: ZoneId): LocalDate =
        Instant.ofEpochMilli(entry.dateMillis).atZone(zoneId).toLocalDate()
}
