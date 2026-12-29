package com.homemanagement.composting.usecase

import com.homemanagement.composting.domain.repository.CompostRepository
import com.homemanagement.composting.model.CompostBatch
import com.homemanagement.composting.utils.safeSuspendRunCatching
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class AddCompostBatchUseCase(
    private val compostRepository: CompostRepository
) {
    suspend operator fun invoke(
        batch: CompostBatch,
        today: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Result<Long> = safeSuspendRunCatching {
        val name = batch.binName.trim()
        require(name.isNotEmpty()) { "Bin name is required." }
        require(name.length <= 40) { "Bin name must be 40 characters or fewer." }
        require(batch.capacityKg.isFinite() && batch.capacityKg in 0.5..500.0) {
            "Capacity must be between 0.5 and 500 kg."
        }
        require(batch.startDateMillis > 0L) { "Start date must be valid." }

        val startDate = Instant.ofEpochMilli(batch.startDateMillis)
            .atZone(zoneId)
            .toLocalDate()
        require(!startDate.isAfter(today)) { "Start date cannot be in the future." }

        val existingActive = compostRepository.getActiveBatch()
        require(existingActive == null) {
            "Complete the current batch before starting a new one."
        }

        compostRepository.addBatch(
            batch.copy(
                binName = name,
                startDateMillis = startDate.atStartOfDay(zoneId).toInstant().toEpochMilli()
            )
        )
    }
}
