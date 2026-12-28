package com.homemanagement.composting.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.homemanagement.composting.entity.CompostActivityEntity
import com.homemanagement.composting.model.CompostActivityAggregate
import com.homemanagement.composting.model.CompostActivityGroupAggregate
import kotlinx.coroutines.flow.Flow

@Dao
interface CompostActivityDao {

    @Query("SELECT * FROM compost_activities ORDER BY dateMillis DESC, id DESC")
    fun observeAll(): Flow<List<CompostActivityEntity>>

    @Query("SELECT * FROM compost_activities WHERE batchId = :batchId ORDER BY dateMillis DESC, id DESC")
    fun observeByBatch(batchId: Long): Flow<List<CompostActivityEntity>>

    @Query("SELECT * FROM compost_activities WHERE category = :category ORDER BY dateMillis DESC, id DESC")
    fun observeByCategory(category: String): Flow<List<CompostActivityEntity>>

    @Query("SELECT * FROM compost_activities WHERE status = :status ORDER BY dateMillis DESC, id DESC")
    fun observeByStatus(status: String): Flow<List<CompostActivityEntity>>

    @Query("SELECT * FROM compost_activities WHERE dateMillis >= :startMillis AND dateMillis < :endMillis ORDER BY dateMillis DESC, id DESC")
    fun observeInRange(startMillis: Long, endMillis: Long): Flow<List<CompostActivityEntity>>

    @Query("SELECT * FROM compost_activities WHERE id = :id")
    suspend fun getById(id: Long): CompostActivityEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CompostActivityEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<CompostActivityEntity>): List<Long>

    @Update
    suspend fun update(entity: CompostActivityEntity)

    @Query("UPDATE compost_activities SET status = :status, updatedAtMillis = :updatedAtMillis WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String, updatedAtMillis: Long)

    @Delete
    suspend fun delete(entity: CompostActivityEntity)

    @Query("DELETE FROM compost_activities WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM compost_activities WHERE batchId = :batchId")
    suspend fun deleteByBatch(batchId: Long)

    @Query("DELETE FROM compost_activities")
    suspend fun deleteAll()

    @Query(
        "SELECT COUNT(*) AS activityCount, " +
            "COALESCE(SUM(CASE WHEN status = 'COMPLETED' THEN 1 ELSE 0 END), 0) AS completedCount, " +
            "COALESCE(SUM(quantityKg), 0.0) AS totalQuantityKg " +
            "FROM compost_activities"
    )
    fun observeAggregate(): Flow<CompostActivityAggregate>

    @Query(
        "SELECT COUNT(*) AS activityCount, " +
            "COALESCE(SUM(CASE WHEN status = 'COMPLETED' THEN 1 ELSE 0 END), 0) AS completedCount, " +
            "COALESCE(SUM(quantityKg), 0.0) AS totalQuantityKg " +
            "FROM compost_activities WHERE dateMillis >= :startMillis AND dateMillis < :endMillis"
    )
    fun observeAggregateInRange(startMillis: Long, endMillis: Long): Flow<CompostActivityAggregate>

    @Query(
        "SELECT category AS category, COUNT(*) AS activityCount, " +
            "COALESCE(SUM(quantityKg), 0.0) AS totalQuantityKg " +
            "FROM compost_activities GROUP BY category " +
            "ORDER BY activityCount DESC, category ASC"
    )
    fun observeAggregateByCategory(): Flow<List<CompostActivityGroupAggregate>>

    @Query(
        "SELECT category AS category, COUNT(*) AS activityCount, " +
            "COALESCE(SUM(quantityKg), 0.0) AS totalQuantityKg " +
            "FROM compost_activities WHERE dateMillis >= :startMillis AND dateMillis < :endMillis " +
            "GROUP BY category ORDER BY activityCount DESC, category ASC"
    )
    fun observeAggregateByCategoryInRange(
        startMillis: Long,
        endMillis: Long
    ): Flow<List<CompostActivityGroupAggregate>>

    @Query("SELECT COALESCE(SUM(quantityKg), 0.0) FROM compost_activities WHERE dateMillis >= :startMillis AND dateMillis < :endMillis")
    suspend fun getTotalQuantityInRange(startMillis: Long, endMillis: Long): Double
}
