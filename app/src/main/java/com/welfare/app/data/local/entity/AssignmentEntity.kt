package com.welfare.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Coordinator's assignment of a request to a support worker. One active row per request.
 * Older rows are kept (history of re-assignments).
 */
@Entity(
    tableName = "assignments",
    foreignKeys = [
        ForeignKey(entity = RequestEntity::class, parentColumns = ["id"], childColumns = ["requestId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = UserEntity::class, parentColumns = ["id"], childColumns = ["workerId"], onDelete = ForeignKey.RESTRICT),
        ForeignKey(entity = UserEntity::class, parentColumns = ["id"], childColumns = ["assignedBy"], onDelete = ForeignKey.RESTRICT)
    ],
    indices = [Index("requestId"), Index(value = ["workerId", "deadline"])]
)
data class AssignmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val requestId: Long,
    val workerId: Long,
    val assignedBy: Long,
    val deadline: Long,
    /** Optional simple JSON checklist. Empty by default. */
    val checklistJson: String = "[]",
    val assignedAt: Long = System.currentTimeMillis()
)
