package com.homemanagement.composting.usecase

import com.homemanagement.composting.domain.repository.WasteRepository
import com.homemanagement.composting.utils.safeSuspendRunCatching

class ClearWasteEntriesUseCase(
    private val wasteRepository: WasteRepository
) {
    suspend operator fun invoke(): Result<Unit> = safeSuspendRunCatching {
        wasteRepository.clearAllEntries()
    }
}
