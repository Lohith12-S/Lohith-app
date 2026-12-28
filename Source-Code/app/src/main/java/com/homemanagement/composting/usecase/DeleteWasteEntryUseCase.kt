package com.homemanagement.composting.usecase

import com.homemanagement.composting.domain.repository.WasteRepository

class DeleteWasteEntryUseCase(
    private val wasteRepository: WasteRepository
) {
    suspend operator fun invoke(entryId: Long): Result<Unit> = runCatching {
        require(entryId > 0L) { "Invalid waste entry id." }
        wasteRepository.deleteEntryById(entryId)
    }
}
