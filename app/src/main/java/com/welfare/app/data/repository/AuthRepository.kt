package com.welfare.app.data.repository

import com.welfare.app.data.dao.UserDao
import com.welfare.app.data.local.entity.UserEntity
import com.welfare.app.data.session.SessionManager
import com.welfare.app.domain.model.Role
import com.welfare.app.util.PasswordHasher

class AuthRepository(
    private val userDao: UserDao,
    private val session: SessionManager
) {
    sealed class Result<out T> {
        data class Success<T>(val value: T) : Result<T>()
        data class Failure(val message: String) : Result<Nothing>()
    }

    suspend fun login(email: String, password: String): Result<UserEntity> {
        val u = userDao.findByEmail(email.trim().lowercase())
            ?: return Result.Failure("No account for that email")
        if (!u.active) return Result.Failure("Account disabled")
        if (!PasswordHasher.verify(password, u.passwordHash, u.passwordSalt))
            return Result.Failure("Incorrect password")
        session.save(u.id, u.role, u.fullName)
        return Result.Success(u)
    }

    /** Self-registration is restricted to RESIDENT and CARER. Staff accounts are admin-created. */
    suspend fun register(email: String, password: String, fullName: String, role: Role): Result<UserEntity> {
        if (role != Role.RESIDENT && role != Role.CARER)
            return Result.Failure("Only residents and carers can self-register")
        if (password.length < 6) return Result.Failure("Password must be at least 6 characters")
        val emailNorm = email.trim().lowercase()
        if (userDao.findByEmail(emailNorm) != null) return Result.Failure("That email is already registered")
        val (hash, salt) = PasswordHasher.hash(password)
        val id = userDao.insert(UserEntity(
            email = emailNorm, passwordHash = hash, passwordSalt = salt,
            fullName = fullName.trim(), role = role
        ))
        val user = userDao.findById(id)!!
        session.save(user.id, user.role, user.fullName)
        return Result.Success(user)
    }

    suspend fun logout() = session.clear()
}
