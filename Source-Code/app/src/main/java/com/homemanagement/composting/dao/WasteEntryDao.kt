package com.homemanagement.composting.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.homemanagement.composting.entity.WasteEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WasteEntryDao {

    @Query("SELECT * FROM waste_entries ORDER BY dateMillis DESC, id DESC")
    fun observeAll(): Flow<List<WasteEntryEntity>>

    @Query("SELECT * FROM waste_entries WHERE id = :id")
    suspend fun getById(id: Long): WasteEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: WasteEntryEntity): Long

    @Update
    suspend fun update(entity: WasteEntryEntity)

    @Delete
    suspend fun delete(entity: WasteEntryEntity)

    @Query("DELETE FROM waste_entries WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM waste_entries")
    suspend fun deleteAll()
}
