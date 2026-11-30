package com.welfare.app.data.repository

import com.welfare.app.data.dao.UserDao
import com.welfare.app.data.local.entity.UserEntity
import com.welfare.app.domain.model.Role
import com.welfare.app.util.PasswordHasher

/** Admin-facing user management. */
class UserRepository(private val userDao: UserDao) {
    fun observeAll() = userDao.observeAll()
    suspend fun byRole(role: Role) = userDao.byRole(role)
    suspend fun byId(id: Long) = userDao.findById(id)

    suspend fun createStaff(email: String, password: String, fullName: String, role: Role): Long {
        require(role.isStaff()) { "createStaff only accepts staff roles" }
        val (hash, salt) = PasswordHasher.hash(password)
        return userDao.insert(UserEntity(
            email = email.trim().lowercase(), passwordHash = hash, passwordSalt = salt,
            fullName = fullName.trim(), role = role
        ))
    }

    suspend fun setActive(user: UserEntity, active: Boolean) {
        userDao.update(user.copy(active = active))
    }
}
