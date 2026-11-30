package com.welfare.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.welfare.app.data.local.entity.RequestEntity
import com.welfare.app.domain.model.RequestStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface RequestDao {
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun insert(r: RequestEntity): Long
    @Update suspend fun update(r: RequestEntity)

    @Query("DELETE FROM requests WHERE id = :id AND status = 'DRAFT'") suspend fun deleteDraft(id: Long): Int

    @Query("SELECT * FROM requests WHERE id = :id") suspend fun byId(id: Long): RequestEntity?
    @Query("SELECT * FROM requests WHERE id = :id") fun observeById(id: Long): Flow<RequestEntity?>

    @Query("SELECT * FROM requests WHERE residentId = :residentId ORDER BY createdAt DESC")
    fun observeByResident(residentId: Long): Flow<List<RequestEntity>>

    @Query("SELECT * FROM requests WHERE status != 'DRAFT' ORDER BY priority DESC, createdAt DESC")
    fun observeInbox(): Flow<List<RequestEntity>>

    @Query("SELECT * FROM requests WHERE status = :status ORDER BY priority DESC, createdAt DESC")
    fun observeByStatus(status: RequestStatus): Flow<List<RequestEntity>>

    @Query("""
        SELECT r.* FROM requests r
        INNER JOIN assignments a ON a.requestId = r.id
        WHERE a.workerId = :workerId AND r.status IN ('ASSIGNED','VISIT_COMPLETED')
        ORDER BY r.priority DESC, a.deadline ASC
    """)
    fun observeAssignedTo(workerId: Long): Flow<List<RequestEntity>>

    @Query("SELECT * FROM requests WHERE status = 'VISIT_COMPLETED' ORDER BY createdAt ASC")
    fun observeAwaitingReview(): Flow<List<RequestEntity>>

    @Query("SELECT * FROM requests WHERE deadline IS NOT NULL AND deadline < :now AND status NOT IN ('VERIFIED','ESCALATED','DRAFT') ORDER BY deadline ASC")
    fun observeOverdue(now: Long): Flow<List<RequestEntity>>
}
