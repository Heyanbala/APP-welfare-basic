package com.welfare.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.welfare.app.data.local.entity.AssignmentEntity

@Dao
interface AssignmentDao {
    @Insert suspend fun insert(a: AssignmentEntity): Long
    @Query("SELECT * FROM assignments WHERE requestId = :requestId ORDER BY assignedAt DESC LIMIT 1")
    suspend fun latestForRequest(requestId: Long): AssignmentEntity?
    @Query("SELECT * FROM assignments WHERE requestId = :requestId ORDER BY assignedAt DESC")
    suspend fun historyForRequest(requestId: Long): List<AssignmentEntity>
}
