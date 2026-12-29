package com.homemanagement.composting.domain

import com.homemanagement.composting.model.CompostBatch
import com.homemanagement.composting.model.CompostCycleStage
import com.homemanagement.composting.model.CompostingMethodBreakdown
import com.homemanagement.composting.model.WasteEntry
import com.homemanagement.composting.model.WasteEntryStatus
import com.homemanagement.composting.model.WasteTypeBreakdown
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.WeekFields
import java.util.Locale

/**
 * Granularity options for the Waste Over Time bar chart.
 */
enum class ChartGranularity(val label: String) {
    DAILY("Daily (7d)"),
    WEEKLY("Weekly (4w)"),
    MONTHLY("Monthly (6m)")
}

/**
 * One labeled bar value expressed strictly in kilograms.
 */
data class ChartBarPoint(
    val label: String,
    val valueKg: Double
)

/**
 * Complete, zero-safe snapshot powering the Charts and Visualizations screen.
 */
data class WasteChartsData(
    val dailyBars: List<ChartBarPoint> = emptyList(),
    val weeklyBars: List<ChartBarPoint> = emptyList(),
    val monthlyBars: List<ChartBarPoint> = emptyList(),
    val categoryBreakdown: List<WasteTypeBreakdown> = emptyList(),
    val methodBreakdown: List<CompostingMethodBreakdown> = emptyList(),
    val totalKg: Double = 0.0,
    val compostedKg: Double = 0.0,
    val unconfirmedKg: Double = 0.0,
    val hasEntries: Boolean = false,
    val activeBatchName: String? = null,
    val activeCycleStage: CompostCycleStage? = null,
    val activeCycleProgress: Float = 0f,
    val elapsedDays: Int = 0
)

/**
 * Pure aggregator transforming live Room waste entries and the active compost batch
 * into honest, zero-baseline chart series. Excludes archived entries and avoids double counting.
 */
object ChartsDataBuilder {

    private val shortDayFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())

    fun build(
        entries: List<WasteEntry>,
        activeBatch: CompostBatch?,
        today: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault(),
        locale: Locale = Locale.getDefault()
    ): WasteChartsData {
        // Deduplicate by positive ID and exclude archived or non-positive weight entries
        val seenIds = mutableSetOf<Long>()
        val activeEntries = entries.filter { entry ->
            if (entry.status == WasteEntryStatus.ARCHIVED || entry.weightKg <= 0.0) {
                false
            } else if (entry.id > 0L) {
                seenIds.add(entry.id)
            } else {
                true
            }
        }

        // Daily bars: last 7 calendar days ending today
        val dayWeights = activeEntries
            .groupBy { entryDate(it, zoneId) }
            .mapValues { (_, list) -> list.sumOf { it.weightKg } }
        val dailyBars = (6L downTo 0L).map { offset ->
            val date = today.minusDays(offset)
            val label = if (offset == 0L) "Today" else date.format(shortDayFormatter)
            ChartBarPoint(label = label, valueKg = dayWeights[date] ?: 0.0)
        }

        // Weekly bars: last 4 ISO weeks ending with current week
        val weekFields = WeekFields.ISO
        val currentWeekStart = today.with(weekFields.dayOfWeek(), 1L)
        val weekWeights = activeEntries
            .groupBy { entry ->
                val d = entryDate(entry, zoneId)
                d.with(weekFields.dayOfWeek(), 1L)
            }
            .mapValues { (_, list) -> list.sumOf { it.weightKg } }
        val weeklyBars = (3L downTo 0L).map { weeksAgo ->
            val weekStart = currentWeekStart.minusWeeks(weeksAgo)
            val label = if (weeksAgo == 0L) "This wk" else weekStart.format(shortDayFormatter)
            ChartBarPoint(label = label, valueKg = weekWeights[weekStart] ?: 0.0)
        }

        // Monthly bars: last 6 calendar months ending current month
        val currentMonth = YearMonth.from(today)
        val monthWeights = activeEntries
            .groupBy { YearMonth.from(entryDate(it, zoneId)) }
            .mapValues { (_, list) -> list.sumOf { it.weightKg } }
        val monthlyBars = (5L downTo 0L).map { monthsAgo ->
            val month = currentMonth.minusMonths(monthsAgo)
            val label = month.month.getDisplayName(TextStyle.SHORT, locale)
            ChartBarPoint(label = label, valueKg = monthWeights[month] ?: 0.0)
        }

        val totalKg = activeEntries.sumOf { it.weightKg }
        val compostedKg = activeEntries
            .filter { it.status == WasteEntryStatus.COMPOSTED }
            .sumOf { it.weightKg }
        val unconfirmedKg = activeEntries
            .filter { it.status == WasteEntryStatus.LOGGED || it.status == WasteEntryStatus.COMPOSTING }
            .sumOf { it.weightKg }

        val categoryBreakdown = activeEntries
            .groupBy { it.wasteType }
            .map { (type, list) ->
                val weight = list.sumOf { it.weightKg }
                WasteTypeBreakdown(
                    wasteType = type,
                    totalWeightKg = weight,
                    entryCount = list.size,
                    shareOfTotal = if (totalKg > 0.0) (weight / totalKg).toFloat().coerceIn(0f, 1f) else 0f
                )
            }
            .sortedByDescending { it.totalWeightKg }

        val methodBreakdown = activeEntries
            .groupBy { it.compostingMethod }
            .map { (method, list) ->
                val weight = list.sumOf { it.weightKg }
                CompostingMethodBreakdown(
                    method = method,
                    totalWeightKg = weight,
                    entryCount = list.size,
                    shareOfTotal = if (totalKg > 0.0) (weight / totalKg).toFloat().coerceIn(0f, 1f) else 0f
                )
            }
            .sortedByDescending { it.totalWeightKg }

        val elapsedDays = activeBatch?.let {
            CompostProgressCalculator.elapsedDaysSince(it.startDateMillis, today, zoneId)
        } ?: 0

        return WasteChartsData(
            dailyBars = dailyBars,
            weeklyBars = weeklyBars,
            monthlyBars = monthlyBars,
            categoryBreakdown = categoryBreakdown,
            methodBreakdown = methodBreakdown,
            totalKg = totalKg,
            compostedKg = compostedKg,
            unconfirmedKg = unconfirmedKg,
            hasEntries = activeEntries.isNotEmpty(),
            activeBatchName = activeBatch?.binName,
            activeCycleStage = activeBatch?.currentStage,
            activeCycleProgress = activeBatch?.currentStage?.progressFraction ?: 0f,
            elapsedDays = elapsedDays
        )
    }

    /**
     * Computes an honest rounded upper Y-axis bound (always > 0) for bar charts.
     */
    fun computeAxisMax(points: List<ChartBarPoint>): Double {
        val max = points.maxOfOrNull { it.valueKg } ?: 0.0
        if (max <= 0.0) return 1.0
        return when {
            max <= 1.0 -> 1.0
            max <= 2.0 -> 2.0
            max <= 5.0 -> 5.0
            max <= 10.0 -> 10.0
            max <= 20.0 -> 20.0
            else -> kotlin.math.ceil(max / 5.0) * 5.0
        }
    }

    private fun entryDate(entry: WasteEntry, zoneId: ZoneId): LocalDate =
        Instant.ofEpochMilli(entry.dateMillis).atZone(zoneId).toLocalDate()
}
