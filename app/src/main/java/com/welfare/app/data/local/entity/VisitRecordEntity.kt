package com.welfare.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Outcome of a support worker's visit. Notes are required to mark complete. */
@Entity(
    tableName = "visit_records",
    foreignKeys = [
        ForeignKey(entity = RequestEntity::class, parentColumns = ["id"], childColumns = ["requestId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = UserEntity::class, parentColumns = ["id"], childColumns = ["workerId"], onDelete = ForeignKey.RESTRICT)
    ],
    indices = [Index("requestId"), Index("workerId")]
)
data class VisitRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val requestId: Long,
    val workerId: Long,
    val startedAt: Long,
    val completedAt: Long?,
    val outcomeNotes: String
)
