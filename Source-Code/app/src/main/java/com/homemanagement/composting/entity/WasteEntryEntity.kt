package com.homemanagement.composting.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entity stored in the local SQLite database.
 *
 * [wasteType] stores the waste category, [weightKg] stores the quantity, and
 * [compostingMethod] / [status] track how the waste is being processed.
 */
@Entity(
    tableName = "waste_entries",
    indices = [
        Index(value = ["dateMillis"]),
        Index(value = ["wasteType"]),
        Index(value = ["status"])
    ]
)
data class WasteEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val wasteType: String,
    val weightKg: Double,
    val dateMillis: Long,
    val notes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val compostingMethod: String = "COMPOST_BIN",
    val status: String = "LOGGED",
    val updatedAtMillis: Long = createdAtMillis
)
