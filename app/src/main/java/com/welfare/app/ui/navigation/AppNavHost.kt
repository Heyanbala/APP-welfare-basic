package com.welfare.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.welfare.app.domain.model.Role
import com.welfare.app.ui.admin.AdminAuditScreen
import com.welfare.app.ui.admin.AdminCategoriesScreen
import com.welfare.app.ui.admin.AdminHomeScreen
import com.welfare.app.ui.admin.AdminUsersScreen
import com.welfare.app.ui.auth.LoginScreen
import com.welfare.app.ui.auth.OnboardingScreen
import com.welfare.app.ui.auth.RegisterScreen
import com.welfare.app.ui.auth.SettingsScreen
import com.welfare.app.ui.auth.SplashScreen
import com.welfare.app.ui.coordinator.CoordinatorBulkAssignScreen
import com.welfare.app.ui.coordinator.CoordinatorInboxScreen
import com.welfare.app.ui.coordinator.CoordinatorOverdueScreen
import com.welfare.app.ui.resident.RequestDetailScreen
import com.welfare.app.ui.resident.RequestEditorScreen
import com.welfare.app.ui.resident.ResidentHomeScreen
import com.welfare.app.ui.reviewer.ReviewerDecideScreen
import com.welfare.app.ui.reviewer.ReviewerQueueScreen
import com.welfare.app.ui.worker.WorkerCompleteScreen
import com.welfare.app.ui.worker.WorkerVisitsScreen
import com.welfare.app.util.ServiceLocator

/**
 * Root navigation graph. The Splash screen reads the persisted session and routes the user
 * to the appropriate role home screen.
 */
@Composable
fun AppNavHost() {
    val nav = rememberNavController()
    val session by ServiceLocator.session.sessionFlow.collectAsState(initial = null)

    NavHost(navController = nav, startDestination = Screen.Splash.route) {
        composable(Screen.Splash.route) { SplashScreen(nav, session) }
        composable(Screen.Onboarding.route) { OnboardingScreen(nav) }
        composable(Screen.Login.route) { LoginScreen(nav) }
        composable(Screen.Register.route) { RegisterScreen(nav) }
        composable(Screen.Settings.route) { SettingsScreen(nav) }

        // Resident
        composable(Screen.ResidentHome.route) {
            RequireRole(session, nav, Role.RESIDENT, Role.CARER) { s ->
                ResidentHomeScreen(nav, s)
            }
        }
        composable(
            Screen.RequestEditor.route,
            arguments = listOf(navArgument("id") { type = NavType.LongType; defaultValue = -1L })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("id") ?: -1L
            RequireRole(session, nav, Role.RESIDENT, Role.CARER) { s ->
                RequestEditorScreen(nav, s, if (id < 0) null else id)
            }
        }
        composable(
            Screen.RequestDetail.route,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments!!.getLong("id")
            RequireSession(session, nav) { s -> RequestDetailScreen(nav, s, id) }
        }

        // Coordinator
        composable(Screen.CoordinatorInbox.route) {
            RequireRole(session, nav, Role.COORDINATOR) { s -> CoordinatorInboxScreen(nav, s) }
        }
        composable(Screen.CoordinatorOverdue.route) {
            RequireRole(session, nav, Role.COORDINATOR) { s -> CoordinatorOverdueScreen(nav, s) }
        }
        composable(
            Screen.CoordinatorBulkAssign.route,
            arguments = listOf(navArgument("ids") { type = NavType.StringType; defaultValue = "" })
        ) { backStackEntry ->
            val ids = backStackEntry.arguments?.getString("ids").orEmpty()
                .split(',').mapNotNull { it.toLongOrNull() }
            RequireRole(session, nav, Role.COORDINATOR) { s ->
                CoordinatorBulkAssignScreen(nav, s, ids)
            }
        }

        // Worker
        composable(Screen.WorkerVisits.route) {
            RequireRole(session, nav, Role.SUPPORT_WORKER) { s -> WorkerVisitsScreen(nav, s) }
        }
        composable(
            Screen.WorkerComplete.route,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments!!.getLong("id")
            RequireRole(session, nav, Role.SUPPORT_WORKER) { s ->
                WorkerCompleteScreen(nav, s, id)
            }
        }

        // Reviewer
        composable(Screen.ReviewerQueue.route) {
            RequireRole(session, nav, Role.REVIEWER) { s -> ReviewerQueueScreen(nav, s) }
        }
        composable(
            Screen.ReviewerDecide.route,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments!!.getLong("id")
            RequireRole(session, nav, Role.REVIEWER) { s -> ReviewerDecideScreen(nav, s, id) }
        }

        // Admin
        composable(Screen.AdminHome.route)       { RequireRole(session, nav, Role.ADMIN) { s -> AdminHomeScreen(nav, s) } }
        composable(Screen.AdminUsers.route)      { RequireRole(session, nav, Role.ADMIN) { AdminUsersScreen(nav) } }
        composable(Screen.AdminAudit.route)      { RequireRole(session, nav, Role.ADMIN) { AdminAuditScreen(nav) } }
        composable(Screen.AdminCategories.route) { RequireRole(session, nav, Role.ADMIN) { AdminCategoriesScreen(nav) } }
    }
}

/** Role-gating helper: redirects to login if no session, or to user's home if role mismatches. */
@Composable
private fun RequireRole(
    session: com.welfare.app.data.session.SessionManager.Session?,
    nav: androidx.navigation.NavController,
    vararg allowed: Role,
    content: @Composable (com.welfare.app.data.session.SessionManager.Session) -> Unit
) {
    LaunchedEffect(session) {
        if (session == null) nav.navigate(Screen.Login.route) { popUpTo(0) }
        else if (session.role !in allowed) nav.navigate(homeFor(session.role)) { popUpTo(0) }
    }
    if (session != null && session.role in allowed) content(session)
}

@Composable
private fun RequireSession(
    session: com.welfare.app.data.session.SessionManager.Session?,
    nav: androidx.navigation.NavController,
    content: @Composable (com.welfare.app.data.session.SessionManager.Session) -> Unit
) {
    LaunchedEffect(session) { if (session == null) nav.navigate(Screen.Login.route) { popUpTo(0) } }
    if (session != null) content(session)
}

fun homeFor(role: Role): String = when (role) {
    Role.RESIDENT, Role.CARER -> Screen.ResidentHome.route
    Role.COORDINATOR -> Screen.CoordinatorInbox.route
    Role.SUPPORT_WORKER -> Screen.WorkerVisits.route
    Role.REVIEWER -> Screen.ReviewerQueue.route
    Role.ADMIN -> Screen.AdminHome.route
}
