package com.welfare.app.data.repository

import com.welfare.app.data.dao.CategoryDao
import com.welfare.app.data.local.entity.CategoryEntity

class CategoryRepository(private val dao: CategoryDao) {
    fun observeAll() = dao.observeAll()
    suspend fun all() = dao.all()
    suspend fun byId(id: Long) = dao.byId(id)
    suspend fun upsert(c: CategoryEntity): Long = dao.insert(c)
}
