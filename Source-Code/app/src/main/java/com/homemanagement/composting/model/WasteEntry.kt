package com.homemanagement.composting.model

/**
 * Domain model for a single logged kitchen waste entry.
 */
data class WasteEntry(
    val id: Long = 0L,
    val wasteType: WasteType = WasteType.VEGETABLE_SCRAPS,
    val weightKg: Double = 0.0,
    val dateMillis: Long = System.currentTimeMillis(),
    val notes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val compostingMethod: CompostingMethod = CompostingMethod.COMPOST_BIN,
    val status: WasteEntryStatus = WasteEntryStatus.LOGGED,
    val updatedAtMillis: Long = createdAtMillis
)
