package com.welfare.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.welfare.app.domain.model.PreferredContact
import com.welfare.app.domain.model.Priority
import com.welfare.app.domain.model.RequestStatus

/**
 * Welfare request. Lives through statuses DRAFT → SUBMITTED → ... → VERIFIED|ESCALATED.
 * Drafts are editable only by their owner; once submitted, the resident view is read-only.
 *
 * Indexes chosen to support coordinator inbox (status), resident history (residentId),
 * and overdue queries (deadline).
 */
@Entity(
    tableName = "requests",
    foreignKeys = [
        ForeignKey(entity = UserEntity::class, parentColumns = ["id"], childColumns = ["residentId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = CategoryEntity::class, parentColumns = ["id"], childColumns = ["categoryId"], onDelete = ForeignKey.RESTRICT),
        ForeignKey(entity = RequestEntity::class, parentColumns = ["id"], childColumns = ["followUpOfId"], onDelete = ForeignKey.SET_NULL)
    ],
    indices = [Index("status"), Index("residentId"), Index("deadline"), Index("categoryId"), Index("followUpOfId")]
)
data class RequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val residentId: Long,
    val title: String,
    val description: String,
    val categoryId: Long,
    val address: String,
    val notes: String? = null,
    val preferredContact: PreferredContact = PreferredContact.PHONE,
    val status: RequestStatus = RequestStatus.DRAFT,
    val priority: Priority = Priority.MEDIUM,
    /** Epoch millis when work must be completed. Null until coordinator sets it. */
    val deadline: Long? = null,
    val followUpOfId: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val submittedAt: Long? = null
)
