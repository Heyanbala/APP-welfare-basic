package com.welfare.app.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.welfare.app.ui.navigation.Screen
import com.welfare.app.ui.navigation.homeFor
import com.welfare.app.util.ServiceLocator

@Composable
fun LoginScreen(nav: NavController, vm: AuthViewModel = viewModel()) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val state by vm.state.collectAsStateWithLifecycle()
    val session by ServiceLocator.session.sessionFlow.collectAsStateWithLifecycle(initialValue = null)

    LaunchedEffect(state.success, session) {
        if (state.success && session != null) {
            nav.navigate(homeFor(session!!.role)) { popUpTo(0) }
        }
    }

    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text("Sign in", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(16.dp))
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error); Spacer(Modifier.height(8.dp)) }
        Button(onClick = { vm.login(email, password) }, enabled = !state.loading, modifier = Modifier.fillMaxWidth()) {
            Text(if (state.loading) "Signing in…" else "Sign in")
        }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = { nav.navigate(Screen.Register.route) }) { Text("Create resident/carer account") }
        Spacer(Modifier.height(16.dp))
        Text("Demo accounts (password: password):", style = MaterialTheme.typography.labelMedium)
        Text("admin@welfare.app · coord@welfare.app · worker@welfare.app",
            style = MaterialTheme.typography.bodySmall)
        Text("review@welfare.app · alice@welfare.app · bob@welfare.app",
            style = MaterialTheme.typography.bodySmall)
    }
}
