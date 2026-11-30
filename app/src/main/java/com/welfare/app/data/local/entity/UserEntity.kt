package com.welfare.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.welfare.app.domain.model.Role

/**
 * A user of the system. Email is unique. Password is stored as a PBKDF2 hash with per-user salt
 * (see [com.welfare.app.util.PasswordHasher]). Never store plaintext passwords.
 */
@Entity(tableName = "users", indices = [Index(value = ["email"], unique = true)])
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val email: String,
    val passwordHash: String,
    val passwordSalt: String,
    val fullName: String,
    val role: Role,
    val active: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
