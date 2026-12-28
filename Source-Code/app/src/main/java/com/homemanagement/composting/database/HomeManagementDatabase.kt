package com.homemanagement.composting.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.homemanagement.composting.dao.CompostBatchDao
import com.homemanagement.composting.dao.WasteEntryDao
import com.homemanagement.composting.entity.CompostBatchEntity
import com.homemanagement.composting.entity.WasteEntryEntity
import com.homemanagement.composting.utils.Constants

@Database(
    entities = [WasteEntryEntity::class, CompostBatchEntity::class],
    version = 2,
    exportSchema = true
)
abstract class HomeManagementDatabase : RoomDatabase() {

    abstract fun wasteEntryDao(): WasteEntryDao

    abstract fun compostBatchDao(): CompostBatchDao

    companion object {
        @Volatile
        private var instance: HomeManagementDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `compost_batches` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`binName` TEXT NOT NULL, " +
                        "`binType` TEXT NOT NULL, " +
                        "`startDateMillis` INTEGER NOT NULL, " +
                        "`capacityKg` REAL NOT NULL, " +
                        "`status` TEXT NOT NULL, " +
                        "`completedDateMillis` INTEGER, " +
                        "`completedWeightKg` REAL, " +
                        "`createdAtMillis` INTEGER NOT NULL)"
                )
            }
        }

        fun getInstance(context: Context): HomeManagementDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    HomeManagementDatabase::class.java,
                    Constants.DATABASE_NAME
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
    }
}
