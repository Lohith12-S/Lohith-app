package com.homemanagement.composting.domain

import com.homemanagement.composting.model.CompostBatch
import com.homemanagement.composting.model.CompostProgress
import com.homemanagement.composting.model.CompostStage
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * Derives composting stage, elapsed days and progress from the active batch start date.
 * A typical home composting cycle is treated as 60 days.
 */
object CompostProgressCalculator {
    const val CYCLE_DAYS = 60

    fun calculate(
        activeBatch: CompostBatch?,
        today: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): CompostProgress {
        if (activeBatch == null) {
            return CompostProgress()
        }

        val startDate = Instant.ofEpochMilli(activeBatch.startDateMillis)
            .atZone(zoneId)
            .toLocalDate()
        val elapsedDays = ChronoUnit.DAYS.between(startDate, today)
            .coerceAtLeast(0L)
            .toInt()

        val stage = when {
            elapsedDays < 4 -> CompostStage.STARTING
            elapsedDays <= 14 -> CompostStage.HEATING_UP
            elapsedDays <= 30 -> CompostStage.DECOMPOSING
            elapsedDays < CYCLE_DAYS -> CompostStage.MATURING
            else -> CompostStage.READY_TO_HARVEST
        }
        val progress = (elapsedDays.toFloat() / CYCLE_DAYS.toFloat()).coerceIn(0f, 1f)

        return CompostProgress(
            elapsedDays = elapsedDays,
            stage = stage,
            progress = progress
        )
    }
}
