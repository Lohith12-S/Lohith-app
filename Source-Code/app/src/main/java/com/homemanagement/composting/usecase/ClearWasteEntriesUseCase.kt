package com.homemanagement.composting.usecase

import com.homemanagement.composting.domain.repository.WasteRepository

class ClearWasteEntriesUseCase(
    private val wasteRepository: WasteRepository
) {
    suspend operator fun invoke(): Result<Unit> = runCatching {
        wasteRepository.clearAllEntries()
    }
}
