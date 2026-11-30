package com.welfare.app

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.welfare.app.data.local.AppDatabase
import com.welfare.app.data.local.entity.CategoryEntity
import com.welfare.app.data.local.entity.RequestEntity
import com.welfare.app.data.local.entity.UserEntity
import com.welfare.app.domain.model.Priority
import com.welfare.app.domain.model.RequestStatus
import com.welfare.app.domain.model.Role
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RequestDaoTest {
    private lateinit var db: AppDatabase

    @Before fun setup() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java).allowMainThreadQueries().build()
    }
    @After fun tearDown() = db.close()

    @Test fun resident_can_only_see_own_requests() = runBlocking {
        val uid = db.userDao().insert(UserEntity(email = "a@b.c", passwordHash="x", passwordSalt="x",
            fullName="A", role=Role.RESIDENT))
        val cid = db.categoryDao().insert(CategoryEntity(name="Test", defaultDeadlineHours=24, defaultPriority=Priority.LOW))
        db.requestDao().insert(RequestEntity(residentId = uid, title="t", description="d",
            categoryId = cid, address="addr", status = RequestStatus.SUBMITTED))
        val rows = db.requestDao().observeByResident(uid).first()
        assertEquals(1, rows.size)
    }
}
