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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.welfare.app.ui.navigation.Screen

@Composable
fun OnboardingScreen(nav: NavController) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Welfare Requests", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(8.dp))
        Text("A simple, offline-capable system for residents, carers and care staff to manage welfare requests, visits and reviews.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Spacer(Modifier.height(32.dp))
        Button(onClick = { nav.navigate(Screen.Login.route) }, modifier = Modifier.fillMaxWidth()) { Text("Sign in") }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = { nav.navigate(Screen.Register.route) }, modifier = Modifier.fillMaxWidth()) {
            Text("Register as resident or carer")
        }
    }
}
