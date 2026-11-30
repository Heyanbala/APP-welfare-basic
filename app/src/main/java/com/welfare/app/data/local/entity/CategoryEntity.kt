package com.welfare.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.welfare.app.domain.model.Priority

/**
 * Concern categories (e.g. "Wellbeing check", "Mobility support").
 * Each carries a default deadline (hours) and default priority used by deadline templates.
 */
@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val defaultDeadlineHours: Int,
    val defaultPriority: Priority
)
