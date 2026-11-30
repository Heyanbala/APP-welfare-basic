package com.welfare.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.welfare.app.data.local.entity.ReviewerDecisionEntity

@Dao
interface ReviewerDecisionDao {
    @Insert suspend fun insert(d: ReviewerDecisionEntity): Long
    @Query("SELECT * FROM reviewer_decisions WHERE requestId = :requestId ORDER BY decidedAt DESC")
    suspend fun forRequest(requestId: Long): List<ReviewerDecisionEntity>
}
