package com.welfare.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.welfare.app.data.local.entity.UserEntity
import com.welfare.app.domain.model.Role
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun insert(user: UserEntity): Long
    @Update suspend fun update(user: UserEntity)
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1") suspend fun findByEmail(email: String): UserEntity?
    @Query("SELECT * FROM users WHERE id = :id") suspend fun findById(id: Long): UserEntity?
    @Query("SELECT * FROM users ORDER BY fullName") fun observeAll(): Flow<List<UserEntity>>
    @Query("SELECT * FROM users WHERE role = :role AND active = 1") suspend fun byRole(role: Role): List<UserEntity>
    @Query("SELECT COUNT(*) FROM users") suspend fun count(): Int
}
