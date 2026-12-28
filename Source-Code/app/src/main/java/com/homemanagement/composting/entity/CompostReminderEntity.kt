package com.homemanagement.composting.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entity for scheduled compost care reminders.
 */
@Entity(
    tableName = "compost_reminders",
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
        Index(value = ["nextTriggerMillis"]),
        Index(value = ["status"])
    ]
)
data class CompostReminderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val batchId: Long? = null,
    val title: String,
    val activityType: String,
    val frequencyDays: Int,
    val reminderHour: Int,
    val reminderMinute: Int,
    val startDateMillis: Long,
    val nextTriggerMillis: Long? = null,
    val lastTriggeredMillis: Long? = null,
    val enabled: Boolean,
    val notes: String = "",
    val status: String,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)
