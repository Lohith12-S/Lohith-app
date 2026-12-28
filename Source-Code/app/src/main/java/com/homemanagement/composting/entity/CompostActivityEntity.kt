package com.homemanagement.composting.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entity for composting activities such as turning the pile, adding waste or harvesting.
 */
@Entity(
    tableName = "compost_activities",
    foreignKeys = [
        ForeignKey(
            entity = CompostBatchEntity::class,
            parentColumns = ["id"],
            childColumns = ["batchId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["batchId"]),
        Index(value = ["dateMillis"]),
        Index(value = ["category"]),
        Index(value = ["status"])
    ]
)
data class CompostActivityEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val batchId: Long? = null,
    val category: String,
    val quantityKg: Double? = null,
    val dateMillis: Long,
    val method: String,
    val notes: String = "",
    val status: String,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)
