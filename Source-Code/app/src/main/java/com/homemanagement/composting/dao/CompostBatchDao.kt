package com.homemanagement.composting.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.homemanagement.composting.entity.CompostBatchEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CompostBatchDao {

    @Query("SELECT * FROM compost_batches WHERE status = 'ACTIVE' ORDER BY startDateMillis DESC, id DESC LIMIT 1")
    fun observeActiveBatch(): Flow<CompostBatchEntity?>

    @Query("SELECT * FROM compost_batches WHERE status = 'ACTIVE' ORDER BY startDateMillis DESC, id DESC LIMIT 1")
    suspend fun getActiveBatch(): CompostBatchEntity?

    @Query("SELECT * FROM compost_batches WHERE status = 'COMPLETED' ORDER BY completedDateMillis DESC, id DESC")
    fun observeCompletedBatches(): Flow<List<CompostBatchEntity>>

    @Query("SELECT * FROM compost_batches ORDER BY startDateMillis DESC, id DESC")
    fun observeAll(): Flow<List<CompostBatchEntity>>

    @Query("SELECT * FROM compost_batches ORDER BY startDateMillis DESC, id DESC")
    suspend fun getAll(): List<CompostBatchEntity>

    @Query("SELECT * FROM compost_batches WHERE id = :id")
    suspend fun getById(id: Long): CompostBatchEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CompostBatchEntity): Long

    @Update
    suspend fun update(entity: CompostBatchEntity)

    @Query("UPDATE compost_batches SET currentStage = :stage WHERE id = :id")
    suspend fun updateStage(id: Long, stage: String)

    @Query("UPDATE compost_batches SET lastTurnedDateMillis = :lastTurnedDateMillis WHERE id = :id")
    suspend fun updateLastTurnedDate(id: Long, lastTurnedDateMillis: Long?)

    @Query(
        "UPDATE compost_batches SET status = 'COMPLETED', " +
            "currentStage = 'READY_FOR_USE', " +
            "completedDateMillis = :completedDateMillis, " +
            "completedWeightKg = :completedWeightKg WHERE id = :id"
    )
    suspend fun completeBatch(id: Long, completedDateMillis: Long, completedWeightKg: Double)

    @Query("DELETE FROM compost_batches WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM compost_batches")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM compost_batches WHERE status = :status")
    fun observeCountByStatus(status: String): Flow<Int>

    @Query("SELECT COALESCE(SUM(completedWeightKg), 0.0) FROM compost_batches WHERE status = 'COMPLETED'")
    fun observeTotalCompletedWeight(): Flow<Double>
}
