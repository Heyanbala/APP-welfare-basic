package com.welfare.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.welfare.app.domain.model.RequestStatus

/** Append-only audit trail of status transitions. Powers the timeline + admin audit screen. */
@Entity(
    tableName = "status_history",
    foreignKeys = [
        ForeignKey(entity = RequestEntity::class, parentColumns = ["id"], childColumns = ["requestId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = UserEntity::class, parentColumns = ["id"], childColumns = ["actingUserId"], onDelete = ForeignKey.RESTRICT)
    ],
    indices = [Index("requestId"), Index("timestamp")]
)
data class StatusHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val requestId: Long,
    val fromStatus: RequestStatus?,
    val toStatus: RequestStatus,
    val actingUserId: Long,
    val description: String,
    val timestamp: Long = System.currentTimeMillis()
)
