package com.homemanagement.composting.usecase

import com.homemanagement.composting.domain.repository.WasteRepository
import com.homemanagement.composting.model.WasteEntry
import kotlinx.coroutines.flow.Flow

class GetWasteEntriesUseCase(
    private val wasteRepository: WasteRepository
) {
    operator fun invoke(): Flow<List<WasteEntry>> = wasteRepository.observeEntries()
}
