package com.welfare.app.ui.auth

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.welfare.app.data.session.SessionManager
import com.welfare.app.ui.navigation.Screen
import com.welfare.app.ui.navigation.homeFor
import com.welfare.app.util.ServiceLocator

/** Routes the user based on their persisted session. Also enforces the staff idle timeout. */
@Composable
fun SplashScreen(nav: NavController, session: SessionManager.Session?) {
    LaunchedEffect(session) {
        // Wait one tick for session to emit
        if (session == null) {
            nav.navigate(Screen.Onboarding.route) { popUpTo(0) }
        } else {
            if (ServiceLocator.session.isStaffSessionExpired()) {
                ServiceLocator.session.clear()
                nav.navigate(Screen.Login.route) { popUpTo(0) }
            } else {
                ServiceLocator.session.touch()
                nav.navigate(homeFor(session.role)) { popUpTo(0) }
            }
        }
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}
