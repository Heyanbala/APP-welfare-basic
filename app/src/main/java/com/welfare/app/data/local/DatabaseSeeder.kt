package com.welfare.app.data.local

import com.welfare.app.data.local.entity.CategoryEntity
import com.welfare.app.data.local.entity.RequestEntity
import com.welfare.app.data.local.entity.StatusHistoryEntity
import com.welfare.app.data.local.entity.UserEntity
import com.welfare.app.domain.model.PreferredContact
import com.welfare.app.domain.model.Priority
import com.welfare.app.domain.model.RequestStatus
import com.welfare.app.domain.model.Role
import com.welfare.app.util.PasswordHasher

/**
 * Inserts staff accounts, default concern categories, and a few sample requests so reviewers
 * see realistic data on first launch. Idempotent — only runs when the DB is empty.
 */
object DatabaseSeeder {
    suspend fun seedIfEmpty(db: AppDatabase) {
        if (db.userDao().count() > 0) return

        // ----- Categories with deadline templates -----
        val cats = listOf(
            CategoryEntity(name = "Wellbeing check", defaultDeadlineHours = 24, defaultPriority = Priority.MEDIUM),
            CategoryEntity(name = "Mobility support", defaultDeadlineHours = 48, defaultPriority = Priority.LOW),
            CategoryEntity(name = "Medication concern", defaultDeadlineHours = 8, defaultPriority = Priority.HIGH),
            CategoryEntity(name = "Housing/environment", defaultDeadlineHours = 72, defaultPriority = Priority.LOW),
            CategoryEntity(name = "Safeguarding alert", defaultDeadlineHours = 4, defaultPriority = Priority.HIGH),
        )
        val catIds = cats.map { db.categoryDao().insert(it) }

        // ----- Seed users (password = "password" for all sample accounts) -----
        fun makeUser(email: String, name: String, role: Role): UserEntity {
            val (hash, salt) = PasswordHasher.hash("password")
            return UserEntity(email = email, fullName = name, role = role, passwordHash = hash, passwordSalt = salt)
        }
        val adminId        = db.userDao().insert(makeUser("admin@welfare.app", "System Admin", Role.ADMIN))
        val coordinatorId  = db.userDao().insert(makeUser("coord@welfare.app", "Carla Coordinator", Role.COORDINATOR))
        val workerId       = db.userDao().insert(makeUser("worker@welfare.app", "Wesley Worker", Role.SUPPORT_WORKER))
        val reviewerId     = db.userDao().insert(makeUser("review@welfare.app", "Rita Reviewer", Role.REVIEWER))
        val resident1Id    = db.userDao().insert(makeUser("alice@welfare.app", "Alice Resident", Role.RESIDENT))
        val resident2Id    = db.userDao().insert(makeUser("bob@welfare.app", "Bob Carer", Role.CARER))

        // ----- Sample requests -----
        val now = System.currentTimeMillis()
        val r1 = db.requestDao().insert(RequestEntity(
            residentId = resident1Id, title = "Weekly wellbeing check",
            description = "Please confirm Alice is doing OK after recent fall.",
            categoryId = catIds[0], address = "12 Oak Lane",
            preferredContact = PreferredContact.VISIT,
            status = RequestStatus.SUBMITTED, priority = Priority.MEDIUM,
            deadline = now + 24L * 3600_000, submittedAt = now
        ))
        db.statusHistoryDao().insert(StatusHistoryEntity(
            requestId = r1, fromStatus = RequestStatus.DRAFT, toStatus = RequestStatus.SUBMITTED,
            actingUserId = resident1Id, description = "Resident submitted request"
        ))

        val r2 = db.requestDao().insert(RequestEntity(
            residentId = resident2Id, title = "Medication confusion",
            description = "Bob's father is unsure about new medication schedule.",
            categoryId = catIds[2], address = "45 Birch Road",
            preferredContact = PreferredContact.PHONE,
            status = RequestStatus.UNDER_REVIEW, priority = Priority.HIGH,
            deadline = now + 4L * 3600_000, submittedAt = now - 3600_000
        ))
        db.statusHistoryDao().insert(StatusHistoryEntity(
            requestId = r2, fromStatus = RequestStatus.DRAFT, toStatus = RequestStatus.SUBMITTED,
            actingUserId = resident2Id, description = "Carer submitted request"
        ))
        db.statusHistoryDao().insert(StatusHistoryEntity(
            requestId = r2, fromStatus = RequestStatus.SUBMITTED, toStatus = RequestStatus.UNDER_REVIEW,
            actingUserId = coordinatorId, description = "Picked up by coordinator"
        ))

        // A draft so the resident screen has an editable example
        db.requestDao().insert(RequestEntity(
            residentId = resident1Id, title = "Need help with shopping",
            description = "Draft — not submitted yet.",
            categoryId = catIds[1], address = "12 Oak Lane",
            status = RequestStatus.DRAFT, priority = Priority.LOW
        ))
    }
}
