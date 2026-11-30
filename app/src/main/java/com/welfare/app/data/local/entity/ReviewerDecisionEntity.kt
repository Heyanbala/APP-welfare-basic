package com.welfare.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.welfare.app.domain.model.EscalationReason

/** Final reviewer decision: VERIFY or ESCALATE. Escalations require a structured reason. */
@Entity(
    tableName = "reviewer_decisions",
    foreignKeys = [
        ForeignKey(entity = RequestEntity::class, parentColumns = ["id"], childColumns = ["requestId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = UserEntity::class, parentColumns = ["id"], childColumns = ["reviewerId"], onDelete = ForeignKey.RESTRICT)
    ],
    indices = [Index("requestId")]
)
data class ReviewerDecisionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val requestId: Long,
    val reviewerId: Long,
    val decision: Decision,
    val escalationReason: EscalationReason? = null,
    val notes: String? = null,
    val decidedAt: Long = System.currentTimeMillis()
) {
    enum class Decision { VERIFY, ESCALATE }
}
