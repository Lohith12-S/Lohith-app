package com.homemanagement.composting.domain

import com.homemanagement.composting.model.CompostBatch
import com.homemanagement.composting.model.CompostCycleStage
import com.homemanagement.composting.model.CompostProgress
import com.homemanagement.composting.model.CompostStage
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * Derives elapsed days, dashboard stage and progress from the active batch.
 * Never declares compost ready solely based on elapsed days: READY_TO_HARVEST is
 * only reported when the user explicitly confirms CompostCycleStage.READY_FOR_USE.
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

        val elapsedDays = elapsedDaysSince(activeBatch.startDateMillis, today, zoneId)

        val stage = if (activeBatch.currentStage == CompostCycleStage.READY_FOR_USE) {
            CompostStage.READY_TO_HARVEST
        } else {
            when {
                elapsedDays < 4 -> CompostStage.STARTING
                elapsedDays <= 14 -> CompostStage.HEATING_UP
                elapsedDays <= 30 -> CompostStage.DECOMPOSING
                else -> CompostStage.MATURING
            }
        }
        val progress = if (activeBatch.currentStage == CompostCycleStage.READY_FOR_USE) {
            1f
        } else {
            (elapsedDays.toFloat() / CYCLE_DAYS.toFloat()).coerceIn(0f, 0.95f)
        }

        return CompostProgress(
            elapsedDays = elapsedDays,
            stage = stage,
            progress = progress
        )
    }

    fun elapsedDaysSince(
        dateMillis: Long,
        today: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Int {
        val date = Instant.ofEpochMilli(dateMillis)
            .atZone(zoneId)
            .toLocalDate()
        return ChronoUnit.DAYS.between(date, today)
            .coerceAtLeast(0L)
            .toInt()
    }
}
