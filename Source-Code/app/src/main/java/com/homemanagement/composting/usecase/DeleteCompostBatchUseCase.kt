package com.homemanagement.composting.usecase

import com.homemanagement.composting.domain.repository.CompostRepository
import com.homemanagement.composting.utils.safeSuspendRunCatching

class DeleteCompostBatchUseCase(
    private val compostRepository: CompostRepository
) {
    suspend operator fun invoke(batchId: Long): Result<Unit> = safeSuspendRunCatching {
        require(batchId > 0L) { "A valid compost batch is required." }
        compostRepository.deleteBatch(batchId)
    }
}
