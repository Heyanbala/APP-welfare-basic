package com.welfare.app.data.repository

import androidx.room.withTransaction
import com.welfare.app.data.dao.AssignmentDao
import com.welfare.app.data.dao.RequestDao
import com.welfare.app.data.dao.StatusHistoryDao
import com.welfare.app.data.local.entity.AssignmentEntity
import com.welfare.app.data.local.entity.StatusHistoryEntity
import com.welfare.app.domain.model.Priority
import com.welfare.app.domain.model.RequestStatus
import com.welfare.app.util.ServiceLocator

class AssignmentRepository(
    private val assignmentDao: AssignmentDao,
    private val requestDao: RequestDao,
    private val historyDao: StatusHistoryDao
) {
    /**
     * Assign a worker to one or more requests in a single transaction.
     * Sets priority + deadline if provided, transitions to ASSIGNED, and writes audit rows.
     */
    suspend fun bulkAssign(
        requestIds: List<Long>,
        workerId: Long,
        workerName: String,
        assignedBy: Long,
        deadlineMs: Long,
        priority: Priority? = null
    ) {
        ServiceLocator.db.withTransaction {
            requestIds.forEach { rid ->
                val r = requestDao.byId(rid) ?: return@forEach
                assignmentDao.insert(AssignmentEntity(
                    requestId = rid, workerId = workerId,
                    assignedBy = assignedBy, deadline = deadlineMs
                ))
                requestDao.update(r.copy(
                    status = RequestStatus.ASSIGNED,
                    priority = priority ?: r.priority,
                    deadline = deadlineMs
                ))
                historyDao.insert(StatusHistoryEntity(
                    requestId = rid, fromStatus = r.status, toStatus = RequestStatus.ASSIGNED,
                    actingUserId = assignedBy,
                    description = "Assigned to $workerName" + (priority?.let { " (priority ${it.display})" } ?: "")
                ))
            }
        }
    }
}
