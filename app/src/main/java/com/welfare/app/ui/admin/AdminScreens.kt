package com.welfare.app.ui.admin

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.welfare.app.data.local.entity.CategoryEntity
import com.welfare.app.data.local.entity.UserEntity
import com.welfare.app.data.session.SessionManager
import com.welfare.app.domain.model.Priority
import com.welfare.app.domain.model.Role
import com.welfare.app.ui.navigation.Screen
import com.welfare.app.util.CsvExporter
import com.welfare.app.util.DeadlineFormatter
import com.welfare.app.util.ServiceLocator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminHomeScreen(nav: NavController, session: SessionManager.Session) {
    Scaffold(topBar = {
        TopAppBar(title = { Text("Admin") }, actions = {
            IconButton(onClick = { nav.navigate(Screen.Settings.route) }) {
                Icon(androidx.compose.material.icons.Icons.Default.Settings, contentDescription = "Settings")
            }
        })
    }) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ElevatedCard(Modifier.fillMaxWidth().clickable { nav.navigate(Screen.AdminUsers.route) }) {
                ListItem(headlineContent = { Text("User management") },
                    supportingContent = { Text("Add staff, deactivate accounts") })
            }
            ElevatedCard(Modifier.fillMaxWidth().clickable { nav.navigate(Screen.AdminCategories.route) }) {
                ListItem(headlineContent = { Text("Concern categories") },
                    supportingContent = { Text("Edit deadline templates") })
            }
            ElevatedCard(Modifier.fillMaxWidth().clickable { nav.navigate(Screen.AdminAudit.route) }) {
                ListItem(headlineContent = { Text("Audit log") },
                    supportingContent = { Text("View status history & export CSV") })
            }
        }
    }
}

class AdminUsersVM : ViewModel() {
    val users = ServiceLocator.users.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUsersScreen(nav: NavController) {
    val vm: AdminUsersVM = viewModel()
    val users by vm.users.collectAsStateWithLifecycle()
    var showCreate by remember { mutableStateOf(false) }
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Users") },
                navigationIcon = { TextButton(onClick = { nav.popBackStack() }) { Text("Back") } })
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { showCreate = true },
                icon = { Icon(androidx.compose.material.icons.Icons.Default.Add, null) },
                text = { Text("New staff") })
        }
    ) { padding ->
        LazyColumn(Modifier.padding(padding).fillMaxSize()) {
            items(users, key = { it.id }) { u -> UserRow(u) }
        }
    }
    if (showCreate) CreateStaffDialog(onDismiss = { showCreate = false })
}

@Composable
private fun UserRow(u: UserEntity) {
    val scope = rememberCoroutineScope()
    ListItem(
        headlineContent = { Text(u.fullName) },
        supportingContent = { Text("${u.email} · ${u.role.name}${if (!u.active) " · DISABLED" else ""}") },
        trailingContent = {
            if (u.role != Role.ADMIN) {
                TextButton(onClick = { scope.launch { ServiceLocator.users.setActive(u, !u.active) } }) {
                    Text(if (u.active) "Disable" else "Enable")
                }
            }
        }
    )
}

@Composable
private fun CreateStaffDialog(onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(Role.SUPPORT_WORKER) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add staff member") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full name") })
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") })
                OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") })
                Text("Role:")
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(Role.COORDINATOR, Role.SUPPORT_WORKER, Role.REVIEWER, Role.ADMIN).forEach { r ->
                        FilterChip(selected = role == r, onClick = { role = r }, label = { Text(r.name) })
                    }
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isBlank() || email.isBlank() || password.length < 6) {
                    error = "All fields required, password 6+ chars"; return@Button
                }
                scope.launch {
                    runCatching { ServiceLocator.users.createStaff(email, password, name, role) }
                        .onFailure { error = it.message ?: "Failed" }
                        .onSuccess { onDismiss() }
                }
            }) { Text("Create") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

class AuditVM : ViewModel() {
    val history = ServiceLocator.audit.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminAuditScreen(nav: NavController) {
    val vm: AuditVM = viewModel()
    val items by vm.history.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current
    val snackbar = remember { SnackbarHostState() }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(title = { Text("Audit log (${items.size})") },
                navigationIcon = { TextButton(onClick = { nav.popBackStack() }) { Text("Back") } },
                actions = {
                    TextButton(onClick = {
                        scope.launch {
                            val (history, users) = ServiceLocator.audit.snapshot()
                            val location = CsvExporter.exportAudit(context, history, users)
                            snackbar.showSnackbar("Exported to $location")
                        }
                    }) { Text("Export CSV") }
                })
        }
    ) { padding ->
        LazyColumn(Modifier.padding(padding).fillMaxSize()) {
            items(items, key = { it.id }) { h ->
                ListItem(
                    headlineContent = { Text("Request #${h.requestId}: ${h.toStatus.display}") },
                    supportingContent = {
                        Column {
                            Text(h.description)
                            Text(DeadlineFormatter.absolute(h.timestamp), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                )
                Divider()
            }
        }
    }
}

class CategoriesVM : ViewModel() {
    val cats = ServiceLocator.categories.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminCategoriesScreen(nav: NavController) {
    val vm: CategoriesVM = viewModel()
    val cats by vm.cats.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<CategoryEntity?>(null) }
    var showCreate by remember { mutableStateOf(false) }
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Categories") },
                navigationIcon = { TextButton(onClick = { nav.popBackStack() }) { Text("Back") } })
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { showCreate = true },
                icon = { Icon(androidx.compose.material.icons.Icons.Default.Add, null) },
                text = { Text("New") })
        }
    ) { padding ->
        LazyColumn(Modifier.padding(padding).fillMaxSize()) {
            items(cats, key = { it.id }) { c ->
                ListItem(
                    headlineContent = { Text(c.name) },
                    supportingContent = { Text("Default deadline: ${c.defaultDeadlineHours}h · ${c.defaultPriority.display}") },
                    modifier = Modifier.clickable { editing = c }
                )
                Divider()
            }
        }
    }
    val edit = editing
    if (edit != null) CategoryDialog(edit, onDismiss = { editing = null })
    if (showCreate) CategoryDialog(null, onDismiss = { showCreate = false })
}

@Composable
private fun CategoryDialog(initial: CategoryEntity?, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var hours by remember { mutableStateOf((initial?.defaultDeadlineHours ?: 24).toString()) }
    var priority by remember { mutableStateOf(initial?.defaultPriority ?: Priority.MEDIUM) }
    val scope = rememberCoroutineScope()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "New category" else "Edit category") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") })
                OutlinedTextField(value = hours, onValueChange = { hours = it.filter(Char::isDigit) },
                    label = { Text("Default deadline (hours)") })
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Priority.values().forEach { p ->
                        FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(p.display) })
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                scope.launch {
                    ServiceLocator.categories.upsert(CategoryEntity(
                        id = initial?.id ?: 0,
                        name = name.ifBlank { "Untitled" },
                        defaultDeadlineHours = hours.toIntOrNull() ?: 24,
                        defaultPriority = priority
                    ))
                    onDismiss()
                }
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
