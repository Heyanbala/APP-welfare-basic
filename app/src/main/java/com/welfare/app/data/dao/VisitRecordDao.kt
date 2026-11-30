package com.welfare.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.welfare.app.data.local.entity.VisitRecordEntity

@Dao
interface VisitRecordDao {
    @Insert suspend fun insert(v: VisitRecordEntity): Long
    @Update suspend fun update(v: VisitRecordEntity)
    @Query("SELECT * FROM visit_records WHERE requestId = :requestId ORDER BY startedAt DESC")
    suspend fun forRequest(requestId: Long): List<VisitRecordEntity>
    @Query("SELECT * FROM visit_records WHERE requestId = :requestId ORDER BY startedAt DESC LIMIT 1")
    suspend fun latestForRequest(requestId: Long): VisitRecordEntity?
}
