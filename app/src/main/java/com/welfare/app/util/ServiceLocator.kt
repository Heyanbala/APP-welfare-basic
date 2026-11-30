package com.welfare.app.util

import android.content.Context
import com.welfare.app.data.local.AppDatabase
import com.welfare.app.data.repository.AssignmentRepository
import com.welfare.app.data.repository.AuditRepository
import com.welfare.app.data.repository.AuthRepository
import com.welfare.app.data.repository.CategoryRepository
import com.welfare.app.data.repository.RequestRepository
import com.welfare.app.data.repository.UserRepository
import com.welfare.app.data.session.SessionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Manual DI container — keeps the project simple and explicit. */
object ServiceLocator {
    lateinit var db: AppDatabase; private set
    lateinit var session: SessionManager; private set
    lateinit var auth: AuthRepository; private set
    lateinit var users: UserRepository; private set
    lateinit var categories: CategoryRepository; private set
    lateinit var requests: RequestRepository; private set
    lateinit var assignments: AssignmentRepository; private set
    lateinit var audit: AuditRepository; private set
    lateinit var appContext: Context; private set

    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun init(context: Context) {
        appContext = context.applicationContext
        db = AppDatabase.build(appContext)
        session = SessionManager(appContext)
        auth = AuthRepository(db.userDao(), session)
        users = UserRepository(db.userDao())
        categories = CategoryRepository(db.categoryDao())
        requests = RequestRepository(db.requestDao(), db.statusHistoryDao(),
            db.visitRecordDao(), db.reviewerDecisionDao(), db.assignmentDao())
        assignments = AssignmentRepository(db.assignmentDao(), db.requestDao(), db.statusHistoryDao())
        audit = AuditRepository(db.statusHistoryDao(), db.userDao())
        ioScope.launch { com.welfare.app.data.local.DatabaseSeeder.seedIfEmpty(db) }
    }
}
