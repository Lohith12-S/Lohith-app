package com.homemanagement.composting.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.homemanagement.composting.entity.WasteEntryEntity
import com.homemanagement.composting.model.WasteAggregate
import com.homemanagement.composting.model.WasteGroupAggregate
import kotlinx.coroutines.flow.Flow

@Dao
interface WasteEntryDao {

    @Query("SELECT * FROM waste_entries ORDER BY dateMillis DESC, id DESC")
    fun observeAll(): Flow<List<WasteEntryEntity>>

    @Query("SELECT * FROM waste_entries WHERE dateMillis >= :startMillis AND dateMillis < :endMillis ORDER BY dateMillis DESC, id DESC")
    fun observeInRange(startMillis: Long, endMillis: Long): Flow<List<WasteEntryEntity>>

    @Query("SELECT * FROM waste_entries WHERE wasteType = :wasteType ORDER BY dateMillis DESC, id DESC")
    fun observeByCategory(wasteType: String): Flow<List<WasteEntryEntity>>

    @Query("SELECT * FROM waste_entries WHERE status = :status ORDER BY dateMillis DESC, id DESC")
    fun observeByStatus(status: String): Flow<List<WasteEntryEntity>>

    @Query("SELECT * FROM waste_entries ORDER BY dateMillis DESC, id DESC LIMIT 1")
    fun observeLatest(): Flow<WasteEntryEntity?>

    @Query("SELECT * FROM waste_entries WHERE id = :id")
    suspend fun getById(id: Long): WasteEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: WasteEntryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<WasteEntryEntity>): List<Long>

    @Update
    suspend fun update(entity: WasteEntryEntity)

    @Query("UPDATE waste_entries SET status = :status, updatedAtMillis = :updatedAtMillis WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String, updatedAtMillis: Long)

    @Delete
    suspend fun delete(entity: WasteEntryEntity)

    @Query("DELETE FROM waste_entries WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM waste_entries")
    suspend fun deleteAll()

    @Query(
        "SELECT COUNT(*) AS entryCount, " +
            "COALESCE(SUM(weightKg), 0.0) AS totalWeightKg, " +
            "COALESCE(AVG(weightKg), 0.0) AS averageWeightKg, " +
            "COALESCE(MIN(weightKg), 0.0) AS minWeightKg, " +
            "COALESCE(MAX(weightKg), 0.0) AS maxWeightKg " +
            "FROM waste_entries"
    )
    fun observeAggregate(): Flow<WasteAggregate>

    @Query(
        "SELECT COUNT(*) AS entryCount, " +
            "COALESCE(SUM(weightKg), 0.0) AS totalWeightKg, " +
            "COALESCE(AVG(weightKg), 0.0) AS averageWeightKg, " +
            "COALESCE(MIN(weightKg), 0.0) AS minWeightKg, " +
            "COALESCE(MAX(weightKg), 0.0) AS maxWeightKg " +
            "FROM waste_entries " +
            "WHERE dateMillis >= :startMillis AND dateMillis < :endMillis " +
            "AND status != 'ARCHIVED'"
    )
    fun observeAggregateInRange(startMillis: Long, endMillis: Long): Flow<WasteAggregate>

    @Query(
        "SELECT wasteType AS category, COUNT(*) AS entryCount, " +
            "COALESCE(SUM(weightKg), 0.0) AS totalWeightKg, " +
            "COALESCE(AVG(weightKg), 0.0) AS averageWeightKg " +
            "FROM waste_entries GROUP BY wasteType " +
            "ORDER BY totalWeightKg DESC, category ASC"
    )
    fun observeAggregateByCategory(): Flow<List<WasteGroupAggregate>>

    @Query(
        "SELECT wasteType AS category, COUNT(*) AS entryCount, " +
            "COALESCE(SUM(weightKg), 0.0) AS totalWeightKg, " +
            "COALESCE(AVG(weightKg), 0.0) AS averageWeightKg " +
            "FROM waste_entries " +
            "WHERE dateMillis >= :startMillis AND dateMillis < :endMillis " +
            "AND status != 'ARCHIVED' " +
            "GROUP BY wasteType " +
            "ORDER BY totalWeightKg DESC, category ASC"
    )
    fun observeAggregateByCategoryInRange(
        startMillis: Long,
        endMillis: Long
    ): Flow<List<WasteGroupAggregate>>

    @Query(
        "SELECT compostingMethod AS category, COUNT(*) AS entryCount, " +
            "COALESCE(SUM(weightKg), 0.0) AS totalWeightKg, " +
            "COALESCE(AVG(weightKg), 0.0) AS averageWeightKg " +
            "FROM waste_entries " +
            "WHERE status != 'ARCHIVED' " +
            "GROUP BY compostingMethod " +
            "ORDER BY totalWeightKg DESC, category ASC"
    )
    fun observeAggregateByMethod(): Flow<List<WasteGroupAggregate>>

    @Query(
        "SELECT compostingMethod AS category, COUNT(*) AS entryCount, " +
            "COALESCE(SUM(weightKg), 0.0) AS totalWeightKg, " +
            "COALESCE(AVG(weightKg), 0.0) AS averageWeightKg " +
            "FROM waste_entries " +
            "WHERE dateMillis >= :startMillis AND dateMillis < :endMillis " +
            "AND status != 'ARCHIVED' " +
            "GROUP BY compostingMethod " +
            "ORDER BY totalWeightKg DESC, category ASC"
    )
    fun observeAggregateByMethodInRange(
        startMillis: Long,
        endMillis: Long
    ): Flow<List<WasteGroupAggregate>>

    @Query(
        "SELECT status AS category, COUNT(*) AS entryCount, " +
            "COALESCE(SUM(weightKg), 0.0) AS totalWeightKg, " +
            "COALESCE(AVG(weightKg), 0.0) AS averageWeightKg " +
            "FROM waste_entries GROUP BY status " +
            "ORDER BY totalWeightKg DESC, category ASC"
    )
    fun observeAggregateByStatus(): Flow<List<WasteGroupAggregate>>

    @Query(
        "SELECT status AS category, COUNT(*) AS entryCount, " +
            "COALESCE(SUM(weightKg), 0.0) AS totalWeightKg, " +
            "COALESCE(AVG(weightKg), 0.0) AS averageWeightKg " +
            "FROM waste_entries " +
            "WHERE dateMillis >= :startMillis AND dateMillis < :endMillis " +
            "AND status != 'ARCHIVED' " +
            "GROUP BY status " +
            "ORDER BY totalWeightKg DESC, category ASC"
    )
    fun observeAggregateByStatusInRange(
        startMillis: Long,
        endMillis: Long
    ): Flow<List<WasteGroupAggregate>>

    @Query("SELECT COALESCE(SUM(weightKg), 0.0) FROM waste_entries WHERE status = :status")
    fun observeTotalWeightByStatus(status: String): Flow<Double>

    @Query("SELECT COALESCE(SUM(weightKg), 0.0) FROM waste_entries WHERE dateMillis >= :startMillis AND dateMillis < :endMillis")
    fun observeTotalWeightInRange(startMillis: Long, endMillis: Long): Flow<Double>

    @Query("SELECT COALESCE(SUM(weightKg), 0.0) FROM waste_entries WHERE dateMillis >= :startMillis AND dateMillis < :endMillis")
    suspend fun getTotalWeightInRange(startMillis: Long, endMillis: Long): Double
}
