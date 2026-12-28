package com.homemanagement.composting.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.homemanagement.composting.dao.WasteEntryDao
import com.homemanagement.composting.entity.WasteEntryEntity
import com.homemanagement.composting.utils.Constants

@Database(
    entities = [WasteEntryEntity::class],
    version = 1,
    exportSchema = true
)
abstract class HomeManagementDatabase : RoomDatabase() {

    abstract fun wasteEntryDao(): WasteEntryDao

    companion object {
        @Volatile
        private var instance: HomeManagementDatabase? = null

        fun getInstance(context: Context): HomeManagementDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    HomeManagementDatabase::class.java,
                    Constants.DATABASE_NAME
                ).build().also { instance = it }
            }
    }
}
