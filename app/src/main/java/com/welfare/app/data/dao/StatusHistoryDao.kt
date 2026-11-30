package com.welfare.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.welfare.app.data.local.entity.StatusHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StatusHistoryDao {
    @Insert suspend fun insert(h: StatusHistoryEntity): Long
    @Query("SELECT * FROM status_history WHERE requestId = :requestId ORDER BY timestamp ASC")
    fun observeForRequest(requestId: Long): Flow<List<StatusHistoryEntity>>
    @Query("SELECT * FROM status_history ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<StatusHistoryEntity>>
    @Query("SELECT * FROM status_history ORDER BY timestamp DESC")
    suspend fun all(): List<StatusHistoryEntity>
}
