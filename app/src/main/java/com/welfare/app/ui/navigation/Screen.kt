package com.welfare.app.ui.navigation

/** All navigation destinations. Using a sealed class keeps routes type-safe. */
sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Onboarding : Screen("onboarding")
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Settings : Screen("settings")

    // Resident
    data object ResidentHome : Screen("resident/home")
    data object RequestEditor : Screen("resident/editor?id={id}") {
        fun create(id: Long? = null) = "resident/editor?id=${id ?: -1}"
    }
    data object RequestDetail : Screen("request/{id}") {
        fun create(id: Long) = "request/$id"
    }

    // Coordinator
    data object CoordinatorInbox : Screen("coord/inbox")
    data object CoordinatorOverdue : Screen("coord/overdue")
    data object CoordinatorBulkAssign : Screen("coord/bulk?ids={ids}") {
        fun create(ids: List<Long>) = "coord/bulk?ids=${ids.joinToString(",")}"
    }

    // Worker
    data object WorkerVisits : Screen("worker/visits")
    data object WorkerComplete : Screen("worker/complete/{id}") {
        fun create(id: Long) = "worker/complete/$id"
    }

    // Reviewer
    data object ReviewerQueue : Screen("reviewer/queue")
    data object ReviewerDecide : Screen("reviewer/decide/{id}") {
        fun create(id: Long) = "reviewer/decide/$id"
    }

    // Admin
    data object AdminHome : Screen("admin/home")
    data object AdminUsers : Screen("admin/users")
    data object AdminAudit : Screen("admin/audit")
    data object AdminCategories : Screen("admin/categories")
}
