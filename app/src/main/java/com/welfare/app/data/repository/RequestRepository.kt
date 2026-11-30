package com.welfare.app.data.repository

import androidx.room.withTransaction
import com.welfare.app.data.dao.AssignmentDao
import com.welfare.app.data.dao.RequestDao
import com.welfare.app.data.dao.ReviewerDecisionDao
import com.welfare.app.data.dao.StatusHistoryDao
import com.welfare.app.data.dao.VisitRecordDao
import com.welfare.app.data.local.entity.RequestEntity
import com.welfare.app.data.local.entity.ReviewerDecisionEntity
import com.welfare.app.data.local.entity.StatusHistoryEntity
import com.welfare.app.data.local.entity.VisitRecordEntity
import com.welfare.app.domain.model.EscalationReason
import com.welfare.app.domain.model.Priority
import com.welfare.app.domain.model.RequestStatus
import com.welfare.app.util.ServiceLocator

/**
 * All status changes funnel through [transition] so the audit trail is always written
 * in the same transaction as the status update.
 */
class RequestRepository(
    private val requestDao: RequestDao,
    private val historyDao: StatusHistoryDao,
    private val visitDao: VisitRecordDao,
    private val reviewerDao: ReviewerDecisionDao,
    private val assignmentDao: AssignmentDao
) {
    fun observeById(id: Long) = requestDao.observeById(id)
    fun observeByResident(id: Long) = requestDao.observeByResident(id)
    fun observeInbox() = requestDao.observeInbox()
    fun observeAssignedTo(workerId: Long) = requestDao.observeAssignedTo(workerId)
    fun observeAwaitingReview() = requestDao.observeAwaitingReview()
    fun observeOverdue() = requestDao.observeOverdue(System.currentTimeMillis())
    suspend fun byId(id: Long) = requestDao.byId(id)

    suspend fun saveDraft(r: RequestEntity): Long {
        return if (r.id == 0L) requestDao.insert(r.copy(status = RequestStatus.DRAFT))
        else { requestDao.update(r); r.id }
    }

    suspend fun deleteDraft(id: Long): Boolean = requestDao.deleteDraft(id) > 0

    suspend fun submit(r: RequestEntity, actingUserId: Long) {
        val updated = r.copy(status = RequestStatus.SUBMITTED, submittedAt = System.currentTimeMillis())
        ServiceLocator.db.withTransaction {
            requestDao.update(updated)
            historyDao.insert(StatusHistoryEntity(
                requestId = updated.id, fromStatus = RequestStatus.DRAFT,
                toStatus = RequestStatus.SUBMITTED, actingUserId = actingUserId,
                description = "Request submitted by resident/carer"
            ))
        }
    }

    suspend fun pickUpForReview(requestId: Long, actingUserId: Long, priority: Priority?, deadlineMs: Long?) {
        val r = requestDao.byId(requestId) ?: return
        val updated = r.copy(
            status = RequestStatus.UNDER_REVIEW,
            priority = priority ?: r.priority,
            deadline = deadlineMs ?: r.deadline
        )
        ServiceLocator.db.withTransaction {
            requestDao.update(updated)
            historyDao.insert(StatusHistoryEntity(
                requestId = r.id, fromStatus = r.status, toStatus = RequestStatus.UNDER_REVIEW,
                actingUserId = actingUserId, description = "Coordinator picked up request"
            ))
        }
    }

    /** Called after AssignmentRepository inserts an assignment row. */
    suspend fun markAssigned(requestId: Long, actingUserId: Long, workerName: String) {
        val r = requestDao.byId(requestId) ?: return
        ServiceLocator.db.withTransaction {
            requestDao.update(r.copy(status = RequestStatus.ASSIGNED))
            historyDao.insert(StatusHistoryEntity(
                requestId = r.id, fromStatus = r.status, toStatus = RequestStatus.ASSIGNED,
                actingUserId = actingUserId, description = "Assigned to $workerName"
            ))
        }
    }

    /** Mandatory-notes gate is enforced here. */
    suspend fun completeVisit(requestId: Long, workerId: Long, notes: String, startedAt: Long) {
        require(notes.isNotBlank()) { "Visit notes are required" }
        val r = requestDao.byId(requestId) ?: return
        ServiceLocator.db.withTransaction {
            visitDao.insert(VisitRecordEntity(
                requestId = requestId, workerId = workerId,
                startedAt = startedAt, completedAt = System.currentTimeMillis(),
                outcomeNotes = notes
            ))
            requestDao.update(r.copy(status = RequestStatus.VISIT_COMPLETED))
            historyDao.insert(StatusHistoryEntity(
                requestId = r.id, fromStatus = r.status, toStatus = RequestStatus.VISIT_COMPLETED,
                actingUserId = workerId, description = "Visit completed with notes"
            ))
        }
    }

    suspend fun verify(requestId: Long, reviewerId: Long, notes: String?) {
        val r = requestDao.byId(requestId) ?: return
        ServiceLocator.db.withTransaction {
            reviewerDao.insert(ReviewerDecisionEntity(
                requestId = requestId, reviewerId = reviewerId,
                decision = ReviewerDecisionEntity.Decision.VERIFY, notes = notes
            ))
            requestDao.update(r.copy(status = RequestStatus.VERIFIED))
            historyDao.insert(StatusHistoryEntity(
                requestId = r.id, fromStatus = r.status, toStatus = RequestStatus.VERIFIED,
                actingUserId = reviewerId, description = "Reviewer verified visit outcome"
            ))
        }
    }

    suspend fun escalate(requestId: Long, reviewerId: Long, reason: EscalationReason, notes: String?) {
        val r = requestDao.byId(requestId) ?: return
        ServiceLocator.db.withTransaction {
            reviewerDao.insert(ReviewerDecisionEntity(
                requestId = requestId, reviewerId = reviewerId,
                decision = ReviewerDecisionEntity.Decision.ESCALATE,
                escalationReason = reason, notes = notes
            ))
            requestDao.update(r.copy(status = RequestStatus.ESCALATED))
            historyDao.insert(StatusHistoryEntity(
                requestId = r.id, fromStatus = r.status, toStatus = RequestStatus.ESCALATED,
                actingUserId = reviewerId,
                description = "Escalated: ${reason.display}"
            ))
        }
    }

    fun observeHistory(requestId: Long) = historyDao.observeForRequest(requestId)
    suspend fun visitsFor(requestId: Long) = visitDao.forRequest(requestId)
    suspend fun decisionsFor(requestId: Long) = reviewerDao.forRequest(requestId)
    suspend fun latestAssignment(requestId: Long) = assignmentDao.latestForRequest(requestId)
}
