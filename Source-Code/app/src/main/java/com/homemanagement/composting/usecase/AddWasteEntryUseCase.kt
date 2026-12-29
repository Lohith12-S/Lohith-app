package com.homemanagement.composting.usecase

import com.homemanagement.composting.domain.repository.WasteRepository
import com.homemanagement.composting.model.WasteEntry
import com.homemanagement.composting.utils.safeSuspendRunCatching

class AddWasteEntryUseCase(
    private val wasteRepository: WasteRepository
) {
    suspend operator fun invoke(entry: WasteEntry): Result<Long> = safeSuspendRunCatching {
        require(entry.weightKg.isFinite() && entry.weightKg > 0.0) {
            "Waste weight must be greater than zero."
        }
        require(entry.weightKg in MIN_WEIGHT_KG..MAX_WEIGHT_KG) {
            "Waste weight must be between 0.01 and 100 kg."
        }
        require(entry.dateMillis > 0L) { "Waste date must be valid." }
        require(entry.notes.length <= MAX_NOTES_LENGTH) {
            "Notes must be $MAX_NOTES_LENGTH characters or fewer."
        }
        wasteRepository.addEntry(entry.copy(notes = entry.notes.trim()))
    }

    companion object {
        const val MIN_WEIGHT_KG = 0.01
        const val MAX_WEIGHT_KG = 100.0
        const val MAX_NOTES_LENGTH = 240
    }
}
