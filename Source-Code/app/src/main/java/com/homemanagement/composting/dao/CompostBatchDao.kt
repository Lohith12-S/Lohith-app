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

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CompostBatchEntity): Long

    @Update
    suspend fun update(entity: CompostBatchEntity)

    @Query(
        "UPDATE compost_batches SET status = 'COMPLETED', " +
            "completedDateMillis = :completedDateMillis, " +
            "completedWeightKg = :completedWeightKg WHERE id = :id"
    )
    suspend fun completeBatch(id: Long, completedDateMillis: Long, completedWeightKg: Double)

    @Query("DELETE FROM compost_batches WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM compost_batches")
    suspend fun deleteAll()
}
