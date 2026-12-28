package com.homemanagement.composting.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.homemanagement.composting.entity.CompostReminderEntity
import com.homemanagement.composting.model.CompostReminderAggregate
import kotlinx.coroutines.flow.Flow

@Dao
interface CompostReminderDao {

    @Query(
        "SELECT * FROM compost_reminders " +
            "ORDER BY enabled DESC, COALESCE(nextTriggerMillis, startDateMillis) ASC, id ASC"
    )
    fun observeAll(): Flow<List<CompostReminderEntity>>

    @Query(
        "SELECT * FROM compost_reminders WHERE enabled = 1 " +
            "ORDER BY COALESCE(nextTriggerMillis, startDateMillis) ASC, id ASC"
    )
    fun observeEnabled(): Flow<List<CompostReminderEntity>>

    @Query(
        "SELECT * FROM compost_reminders WHERE enabled = 1 AND status = 'ACTIVE' " +
            "AND nextTriggerMillis IS NOT NULL AND nextTriggerMillis >= :nowMillis " +
            "ORDER BY nextTriggerMillis ASC, id ASC"
    )
    fun observeUpcoming(nowMillis: Long): Flow<List<CompostReminderEntity>>

    @Query("SELECT * FROM compost_reminders WHERE batchId = :batchId ORDER BY startDateMillis ASC, id ASC")
    fun observeByBatch(batchId: Long): Flow<List<CompostReminderEntity>>

    @Query("SELECT * FROM compost_reminders WHERE status = :status ORDER BY startDateMillis ASC, id ASC")
    fun observeByStatus(status: String): Flow<List<CompostReminderEntity>>

    @Query("SELECT * FROM compost_reminders WHERE id = :id")
    suspend fun getById(id: Long): CompostReminderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CompostReminderEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<CompostReminderEntity>): List<Long>

    @Update
    suspend fun update(entity: CompostReminderEntity)

    @Query(
        "UPDATE compost_reminders SET enabled = :enabled, status = :status, " +
            "updatedAtMillis = :updatedAtMillis WHERE id = :id"
    )
    suspend fun setEnabled(id: Long, enabled: Boolean, status: String, updatedAtMillis: Long)

    @Query(
        "UPDATE compost_reminders SET lastTriggeredMillis = :triggeredAtMillis, " +
            "nextTriggerMillis = :nextTriggerMillis, updatedAtMillis = :updatedAtMillis " +
            "WHERE id = :id"
    )
    suspend fun markTriggered(
        id: Long,
        triggeredAtMillis: Long,
        nextTriggerMillis: Long?,
        updatedAtMillis: Long
    )

    @Delete
    suspend fun delete(entity: CompostReminderEntity)

    @Query("DELETE FROM compost_reminders WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM compost_reminders")
    suspend fun deleteAll()

    @Query(
        "SELECT COUNT(*) AS totalCount, " +
            "COALESCE(SUM(CASE WHEN enabled = 1 THEN 1 ELSE 0 END), 0) AS enabledCount, " +
            "COALESCE(SUM(CASE WHEN status = 'ACTIVE' THEN 1 ELSE 0 END), 0) AS activeCount, " +
            "COALESCE(SUM(CASE WHEN status = 'PAUSED' THEN 1 ELSE 0 END), 0) AS pausedCount " +
            "FROM compost_reminders"
    )
    fun observeAggregate(): Flow<CompostReminderAggregate>

    @Query("SELECT COUNT(*) FROM compost_reminders WHERE enabled = 1 AND status = 'ACTIVE'")
    fun observeActiveCount(): Flow<Int>
}
