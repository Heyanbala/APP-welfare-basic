package com.welfare.app.ui.resident

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavController
import com.welfare.app.data.session.SessionManager
import com.welfare.app.ui.components.DeadlineChip
import com.welfare.app.ui.components.RowChips
import com.welfare.app.ui.components.StatusBadge
import com.welfare.app.ui.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResidentHomeScreen(nav: NavController, session: SessionManager.Session) {
    val vm: ResidentListVM = viewModel(factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T =
            ResidentListVM(session.userId) as T
    })
    val items by vm.items.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My requests") },
                actions = {
                    IconButton(onClick = { nav.navigate(Screen.Settings.route) }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { nav.navigate(Screen.RequestEditor.create()) },
                icon = { Icon(Icons.Default.Add, null) },
                text = { Text("New request") }
            )
        }
    ) { padding ->
        if (items.isEmpty()) {
            Box(Modifier.padding(padding).fillMaxSize().padding(24.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text("You haven't created any requests yet.\nTap 'New request' to get started.",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
        } else {
            LazyColumn(Modifier.padding(padding).fillMaxSize().padding(horizontal = 16.dp)) {
                items(items, key = { it.id }) { req ->
                    ElevatedCard(
                        Modifier.padding(vertical = 6.dp).fillMaxWidth().clickable {
                            // Drafts open the editor; submitted requests open read-only detail.
                            if (req.status == com.welfare.app.domain.model.RequestStatus.DRAFT)
                                nav.navigate(Screen.RequestEditor.create(req.id))
                            else nav.navigate(Screen.RequestDetail.create(req.id))
                        }
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text(req.title, style = MaterialTheme.typography.titleMedium)
                            if (req.description.isNotBlank())
                                Text(req.description, maxLines = 2, style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(8.dp))
                            RowChips {
                                StatusBadge(req.status)
                                DeadlineChip(req.deadline)
                            }
                        }
                    }
                }
            }
        }
    }
}
