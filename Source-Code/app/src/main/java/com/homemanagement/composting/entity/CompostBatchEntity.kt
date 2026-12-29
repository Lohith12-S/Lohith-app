package com.homemanagement.composting.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "compost_batches")
data class CompostBatchEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val binName: String,
    val binType: String,
    val startDateMillis: Long,
    val capacityKg: Double,
    val status: String,
    val currentStage: String = "PREPARATION",
    val lastTurnedDateMillis: Long? = null,
    val completedDateMillis: Long? = null,
    val completedWeightKg: Double? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
)
