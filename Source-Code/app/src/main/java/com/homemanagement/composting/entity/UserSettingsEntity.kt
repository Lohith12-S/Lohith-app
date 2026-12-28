package com.homemanagement.composting.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Single-row Room table holding theme, notification, reminder and default preferences.
 */
@Entity(tableName = "user_settings")
data class UserSettingsEntity(
    @PrimaryKey
    val id: Long = SINGLETON_ID,
    val themeMode: String = "SYSTEM",
    val notificationsEnabled: Boolean = true,
    val reminderEnabled: Boolean = true,
    val reminderFrequencyDays: Int = 3,
    val reminderHour: Int = 9,
    val reminderMinute: Int = 0,
    val defaultCompostingMethod: String = "COMPOST_BIN",
    val measurementUnit: String = "KILOGRAMS",
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    companion object {
        const val SINGLETON_ID = 1L
    }
}
