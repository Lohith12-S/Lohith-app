package com.homemanagement.composting.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.homemanagement.composting.dao.CompostActivityDao
import com.homemanagement.composting.dao.CompostBatchDao
import com.homemanagement.composting.dao.CompostReminderDao
import com.homemanagement.composting.dao.UserSettingsDao
import com.homemanagement.composting.dao.WasteEntryDao
import com.homemanagement.composting.entity.CompostActivityEntity
import com.homemanagement.composting.entity.CompostBatchEntity
import com.homemanagement.composting.entity.CompostReminderEntity
import com.homemanagement.composting.entity.UserSettingsEntity
import com.homemanagement.composting.entity.WasteEntryEntity
import com.homemanagement.composting.utils.Constants

@Database(
    entities = [
        WasteEntryEntity::class,
        CompostBatchEntity::class,
        CompostActivityEntity::class,
        CompostReminderEntity::class,
        UserSettingsEntity::class
    ],
    version = 4,
    exportSchema = true
)
abstract class HomeManagementDatabase : RoomDatabase() {

    abstract fun wasteEntryDao(): WasteEntryDao

    abstract fun compostBatchDao(): CompostBatchDao

    abstract fun compostActivityDao(): CompostActivityDao

    abstract fun compostReminderDao(): CompostReminderDao

    abstract fun userSettingsDao(): UserSettingsDao

    companion object {
        @Volatile
        private var instance: HomeManagementDatabase? = null

        /**
         * Adds the compost_batches table introduced in Prompt 05 without touching waste_entries.
         */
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

        /**
         * Non-destructive v2 -> v3 migration.
         *
         * Rebuilds waste_entries to add method/status/updatedAt columns while copying all
         * existing rows, then creates the activity, reminder and user settings tables.
         * No rows are dropped and destructive fallback is never enabled.
         */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                rebuildWasteEntries(db)
                createCompostActivities(db)
                createCompostReminders(db)
                createUserSettings(db)
            }
        }

        private fun rebuildWasteEntries(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `waste_entries_new` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`wasteType` TEXT NOT NULL, " +
                    "`weightKg` REAL NOT NULL, " +
                    "`dateMillis` INTEGER NOT NULL, " +
                    "`notes` TEXT NOT NULL, " +
                    "`createdAtMillis` INTEGER NOT NULL, " +
                    "`compostingMethod` TEXT NOT NULL, " +
                    "`status` TEXT NOT NULL, " +
                    "`updatedAtMillis` INTEGER NOT NULL)"
            )
            db.execSQL(
                "INSERT INTO `waste_entries_new` (" +
                    "`id`, `wasteType`, `weightKg`, `dateMillis`, `notes`, `createdAtMillis`, " +
                    "`compostingMethod`, `status`, `updatedAtMillis`) " +
                    "SELECT `id`, `wasteType`, `weightKg`, `dateMillis`, `notes`, `createdAtMillis`, " +
                    "'COMPOST_BIN', 'LOGGED', `createdAtMillis` FROM `waste_entries`"
            )
            db.execSQL("DROP TABLE `waste_entries`")
            db.execSQL("ALTER TABLE `waste_entries_new` RENAME TO `waste_entries`")
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_waste_entries_dateMillis` " +
                    "ON `waste_entries` (`dateMillis`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_waste_entries_wasteType` " +
                    "ON `waste_entries` (`wasteType`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_waste_entries_status` " +
                    "ON `waste_entries` (`status`)"
            )
        }

        private fun createCompostActivities(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `compost_activities` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`batchId` INTEGER, " +
                    "`category` TEXT NOT NULL, " +
                    "`quantityKg` REAL, " +
                    "`dateMillis` INTEGER NOT NULL, " +
                    "`method` TEXT NOT NULL, " +
                    "`notes` TEXT NOT NULL, " +
                    "`status` TEXT NOT NULL, " +
                    "`createdAtMillis` INTEGER NOT NULL, " +
                    "`updatedAtMillis` INTEGER NOT NULL, " +
                    "FOREIGN KEY(`batchId`) REFERENCES `compost_batches`(`id`) " +
                    "ON UPDATE NO ACTION ON DELETE SET NULL )"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_compost_activities_batchId` " +
                    "ON `compost_activities` (`batchId`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_compost_activities_dateMillis` " +
                    "ON `compost_activities` (`dateMillis`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_compost_activities_category` " +
                    "ON `compost_activities` (`category`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_compost_activities_status` " +
                    "ON `compost_activities` (`status`)"
            )
        }

        private fun createCompostReminders(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `compost_reminders` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`batchId` INTEGER, " +
                    "`title` TEXT NOT NULL, " +
                    "`activityType` TEXT NOT NULL, " +
                    "`frequencyDays` INTEGER NOT NULL, " +
                    "`reminderHour` INTEGER NOT NULL, " +
                    "`reminderMinute` INTEGER NOT NULL, " +
                    "`startDateMillis` INTEGER NOT NULL, " +
                    "`nextTriggerMillis` INTEGER, " +
                    "`lastTriggeredMillis` INTEGER, " +
                    "`enabled` INTEGER NOT NULL, " +
                    "`notes` TEXT NOT NULL, " +
                    "`status` TEXT NOT NULL, " +
                    "`createdAtMillis` INTEGER NOT NULL, " +
                    "`updatedAtMillis` INTEGER NOT NULL, " +
                    "FOREIGN KEY(`batchId`) REFERENCES `compost_batches`(`id`) " +
                    "ON UPDATE NO ACTION ON DELETE SET NULL )"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_compost_reminders_batchId` " +
                    "ON `compost_reminders` (`batchId`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_compost_reminders_nextTriggerMillis` " +
                    "ON `compost_reminders` (`nextTriggerMillis`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_compost_reminders_status` " +
                    "ON `compost_reminders` (`status`)"
            )
        }

        private fun createUserSettings(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `user_settings` (" +
                    "`id` INTEGER NOT NULL, " +
                    "`themeMode` TEXT NOT NULL, " +
                    "`notificationsEnabled` INTEGER NOT NULL, " +
                    "`reminderEnabled` INTEGER NOT NULL, " +
                    "`reminderFrequencyDays` INTEGER NOT NULL, " +
                    "`reminderHour` INTEGER NOT NULL, " +
                    "`reminderMinute` INTEGER NOT NULL, " +
                    "`defaultCompostingMethod` TEXT NOT NULL, " +
                    "`measurementUnit` TEXT NOT NULL, " +
                    "`updatedAtMillis` INTEGER NOT NULL, " +
                    "PRIMARY KEY(`id`))"
            )
        }

        /**
         * Non-destructive v3 -> v4 migration.
         * Adds persisted stage tracking and last turning date columns to compost_batches.
         */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `compost_batches` " +
                        "ADD COLUMN `currentStage` TEXT NOT NULL DEFAULT 'PREPARATION'"
                )
                db.execSQL(
                    "ALTER TABLE `compost_batches` " +
                        "ADD COLUMN `lastTurnedDateMillis` INTEGER"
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
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { instance = it }
            }
    }
}
