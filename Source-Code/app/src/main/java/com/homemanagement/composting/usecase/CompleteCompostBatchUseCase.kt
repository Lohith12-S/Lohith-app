package com.homemanagement.composting.usecase

import com.homemanagement.composting.domain.repository.CompostRepository

class CompleteCompostBatchUseCase(
    private val compostRepository: CompostRepository
) {
    suspend operator fun invoke(
        batchId: Long,
        compostedWeightKg: Double,
        completedDateMillis: Long = System.currentTimeMillis()
    ): Result<Unit> = runCatching {
        require(batchId > 0L) { "A valid compost batch is required." }
        require(compostedWeightKg in 0.01..500.0) {
            "Enter a composted weight between 0.01 and 500 kg."
        }
        compostRepository.completeBatch(
            batchId = batchId,
            completedDateMillis = completedDateMillis,
            completedWeightKg = compostedWeightKg
        )
    }
}
