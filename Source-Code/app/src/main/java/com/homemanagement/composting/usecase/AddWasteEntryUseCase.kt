package com.homemanagement.composting.usecase

import com.homemanagement.composting.domain.repository.WasteRepository
import com.homemanagement.composting.model.WasteEntry

class AddWasteEntryUseCase(
    private val wasteRepository: WasteRepository
) {
    suspend operator fun invoke(entry: WasteEntry): Result<Long> = runCatching {
        require(entry.weightKg.isFinite() && entry.weightKg > 0.0) {
            "Waste weight must be greater than zero."
        }
        require(entry.dateMillis > 0L) { "Waste date must be valid." }
        require(entry.notes.length <= MAX_NOTES_LENGTH) {
            "Notes must be $MAX_NOTES_LENGTH characters or fewer."
        }
        wasteRepository.addEntry(entry.copy(notes = entry.notes.trim()))
    }

    companion object {
        const val MAX_NOTES_LENGTH = 240
    }
}
