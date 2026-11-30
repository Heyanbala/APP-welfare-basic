package com.welfare.app.data.repository

import com.welfare.app.data.dao.StatusHistoryDao
import com.welfare.app.data.dao.UserDao
import com.welfare.app.data.local.entity.StatusHistoryEntity
import com.welfare.app.data.local.entity.UserEntity

class AuditRepository(
    private val historyDao: StatusHistoryDao,
    private val userDao: UserDao
) {
    fun observeAll() = historyDao.observeAll()

    /** Snapshot used by CSV export. */
    suspend fun snapshot(): Pair<List<StatusHistoryEntity>, Map<Long, UserEntity>> {
        val history = historyDao.all()
        val users = history.map { it.actingUserId }.distinct()
            .mapNotNull { userDao.findById(it) }
            .associateBy { it.id }
        return history to users
    }
}
