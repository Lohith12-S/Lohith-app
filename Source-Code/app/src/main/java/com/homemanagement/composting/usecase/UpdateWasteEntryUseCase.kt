package com.homemanagement.composting.usecase

import com.homemanagement.composting.domain.repository.WasteRepository
import com.homemanagement.composting.model.WasteEntry
import com.homemanagement.composting.utils.safeSuspendRunCatching

/**
 * Validates and persists edits to an existing waste entry while preserving its
 * original creation timestamp.
 */
class UpdateWasteEntryUseCase(
    private val wasteRepository: WasteRepository
) {
    suspend operator fun invoke(entry: WasteEntry): Result<WasteEntry> = safeSuspendRunCatching {
        require(entry.id > 0L) { "Invalid waste entry id." }
        require(entry.weightKg.isFinite() && entry.weightKg > 0.0) {
            "Waste weight must be greater than zero."
        }
        require(entry.weightKg in AddWasteEntryUseCase.MIN_WEIGHT_KG..AddWasteEntryUseCase.MAX_WEIGHT_KG) {
            "Waste weight must be between 0.01 and 100 kg."
        }
        require(entry.dateMillis > 0L) { "Waste date must be valid." }
        require(entry.notes.length <= AddWasteEntryUseCase.MAX_NOTES_LENGTH) {
            "Notes must be ${AddWasteEntryUseCase.MAX_NOTES_LENGTH} characters or fewer."
        }
        val existing = wasteRepository.getEntry(entry.id)
            ?: error("Waste entry no longer exists.")
        val updated = entry.copy(
            notes = entry.notes.trim(),
            createdAtMillis = existing.createdAtMillis,
            updatedAtMillis = System.currentTimeMillis()
        )
        wasteRepository.updateEntry(updated)
        updated
    }
}
