package com.homemanagement.composting.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.homemanagement.composting.entity.CompostActivityEntity
import com.homemanagement.composting.entity.CompostBatchEntity
import com.homemanagement.composting.entity.CompostReminderEntity
import com.homemanagement.composting.entity.UserSettingsEntity
import com.homemanagement.composting.entity.WasteEntryEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeManagementDatabaseDaoTest {

    private lateinit var db: HomeManagementDatabase

    @Before
    fun setUp() {
        val context: Context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, HomeManagementDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun wasteEntryDao_crudAndRangedSqlAggregates() = runBlocking {
        val dao = db.wasteEntryDao()
        val id1 = dao.insert(
            WasteEntryEntity(
                wasteType = "VEGETABLE_SCRAPS",
                weightKg = 2.0,
                dateMillis = 1_000L,
                notes = "Lunch peels",
                compostingMethod = "COMPOST_BIN",
                status = "COMPOSTED"
            )
        )
        val id2 = dao.insert(
            WasteEntryEntity(
                wasteType = "COFFEE_GROUNDS",
                weightKg = 1.0,
                dateMillis = 2_000L,
                notes = "Morning brew",
                compostingMethod = "VERMICOMPOST",
                status = "LOGGED"
            )
        )
        dao.insert(
            WasteEntryEntity(
                wasteType = "DRY_LEAVES",
                weightKg = 5.0,
                dateMillis = 1_500L,
                notes = "Old archive",
                compostingMethod = "COMPOST_BIN",
                status = "ARCHIVED"
            )
        )

        val agg = dao.observeAggregateInRange(startMillis = 0L, endMillis = 3_000L).first()
        assertEquals(2, agg.entryCount) // ARCHIVED excluded
        assertEquals(3.0, agg.totalWeightKg, 0.0001)

        val methods = dao.observeAggregateByMethodInRange(0L, 3_000L).first()
        assertEquals(2, methods.size)
        assertEquals("COMPOST_BIN", methods.first().category)
        assertEquals(2.0, methods.first().totalWeightKg, 0.0001)

        val statuses = dao.observeAggregateByStatusInRange(0L, 3_000L).first()
        assertTrue(statuses.any { it.category == "COMPOSTED" && it.totalWeightKg == 2.0 })
        assertTrue(statuses.any { it.category == "LOGGED" && it.totalWeightKg == 1.0 })

        dao.updateStatus(id2, "COMPOSTED", updatedAtMillis = 9_000L)
        assertEquals("COMPOSTED", dao.getById(id2)?.status)

        dao.deleteById(id1)
        assertNull(dao.getById(id1))
        dao.deleteAll()
        assertTrue(dao.observeAll().first().isEmpty())
    }

    @Test
    fun compostBatchDao_stageAndTurningPersistenceAndReset() = runBlocking {
        val batchDao = db.compostBatchDao()
        val activityDao = db.compostActivityDao()
        val reminderDao = db.compostReminderDao()
        val settingsDao = db.userSettingsDao()

        val batchId = batchDao.insert(
            CompostBatchEntity(
                binName = "Balcony bin",
                binType = "OUTDOOR_BIN",
                startDateMillis = 1_000L,
                capacityKg = 30.0,
                status = "ACTIVE"
            )
        )
        assertEquals("PREPARATION", batchDao.getById(batchId)?.currentStage)

        batchDao.updateStage(batchId, "ACTIVE_DECOMPOSITION")
        batchDao.updateLastTurnedDate(batchId, 5_000L)
        val updated = batchDao.getById(batchId)
        assertEquals("ACTIVE_DECOMPOSITION", updated?.currentStage)
        assertEquals(5_000L, updated?.lastTurnedDateMillis)

        activityDao.insert(
            CompostActivityEntity(
                batchId = batchId,
                category = "TURNED_PILE",
                dateMillis = 5_000L,
                method = "MANUAL",
                notes = "Fluffed pile",
                status = "COMPLETED"
            )
        )
        assertEquals(1, activityDao.observeByBatch(batchId).first().size)

        reminderDao.insert(
            CompostReminderEntity(
                title = "Turn compost",
                activityType = "TURNED_PILE",
                frequencyDays = 7,
                reminderHour = 9,
                reminderMinute = 0,
                startDateMillis = 1_000L,
                enabled = true,
                status = "ACTIVE"
            )
        )
        assertEquals(1, reminderDao.observeAll().first().size)

        settingsDao.upsert(UserSettingsEntity(themeMode = "DARK", defaultCompostingMethod = "TERRACE"))
        assertEquals("TERRACE", settingsDao.getSettings()?.defaultCompostingMethod)

        // Reset simulation
        activityDao.deleteAll()
        reminderDao.deleteAll()
        batchDao.deleteAll()
        settingsDao.upsert(UserSettingsEntity())

        assertTrue(activityDao.observeAll().first().isEmpty())
        assertTrue(reminderDao.observeAll().first().isEmpty())
        assertNull(batchDao.getActiveBatch())
        assertNotNull(settingsDao.getSettings())
        assertEquals("SYSTEM", settingsDao.getSettings()?.themeMode)
    }
}
