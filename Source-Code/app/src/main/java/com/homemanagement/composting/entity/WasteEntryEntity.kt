package com.homemanagement.composting.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity stored in the local SQLite database.
 */
@Entity(tableName = "waste_entries")
data class WasteEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val wasteType: String,
    val weightKg: Double,
    val dateMillis: Long,
    val notes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)
