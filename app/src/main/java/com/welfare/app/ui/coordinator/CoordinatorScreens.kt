package com.welfare.app.ui.coordinator

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.welfare.app.data.local.entity.RequestEntity
import com.welfare.app.data.local.entity.UserEntity
import com.welfare.app.data.session.SessionManager
import com.welfare.app.domain.model.Priority
import com.welfare.app.domain.model.Role
import com.welfare.app.ui.components.DeadlineChip
import com.welfare.app.ui.components.PriorityPill
import com.welfare.app.ui.components.RowChips
import com.welfare.app.ui.components.StatusBadge
import com.welfare.app.ui.navigation.Screen
import com.welfare.app.util.ServiceLocator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class InboxVM : ViewModel() {
    val items = ServiceLocator.requests.observeInbox()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val selected = MutableStateFlow<Set<Long>>(emptySet())
    fun toggle(id: Long) {
        val s = selected.value.toMutableSet()
        if (!s.add(id)) s.remove(id)
        selected.value = s
    }
    fun clear() { selected.value = emptySet() }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoordinatorInboxScreen(nav: NavController, session: SessionManager.Session) {
    val vm: InboxVM = viewModel()
    val items by vm.items.collectAsStateWithLifecycle()
    val sel by vm.selected.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Coordinator inbox") },
                actions = {
                    IconButton(onClick = { nav.navigate(Screen.CoordinatorOverdue.route) }) {
                        Icon(Icons.Default.Warning, contentDescription = "Overdue queue")
                    }
                    IconButton(onClick = { nav.navigate(Screen.Settings.route) }) {
                        Icon(androidx.compose.material.icons.Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        },
        bottomBar = {
            if (sel.isNotEmpty()) {
                BottomAppBar(actions = {
                    Text("${sel.size} selected", modifier = Modifier.padding(horizontal = 12.dp))
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { vm.clear() }) { Text("Clear") }
                    Button(onClick = { nav.navigate(Screen.CoordinatorBulkAssign.create(sel.toList())) }) {
                        Text("Assign")
                    }
                })
            }
        }
    ) { padding ->
        LazyColumn(Modifier.padding(padding).fillMaxSize().padding(horizontal = 16.dp)) {
            items(items, key = { it.id }) { req ->
                val isSelected = req.id in sel
                ElevatedCard(
                    Modifier.padding(vertical = 6.dp).fillMaxWidth().clickable {
                        if (sel.isNotEmpty()) vm.toggle(req.id)
                        else nav.navigate(Screen.RequestDetail.create(req.id))
                    }
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Checkbox(checked = isSelected, onCheckedChange = { vm.toggle(req.id) })
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text(req.title, style = MaterialTheme.typography.titleMedium)
                            if (req.description.isNotBlank())
                                Text(req.description, maxLines = 2, style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(8.dp))
                            RowChips { StatusBadge(req.status); PriorityPill(req.priority); DeadlineChip(req.deadline) }
                        }
                    }
                }
            }
        }
    }
}

class OverdueVM : ViewModel() {
    val items = ServiceLocator.requests.observeOverdue()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoordinatorOverdueScreen(nav: NavController, session: SessionManager.Session) {
    val vm: OverdueVM = viewModel()
    val items by vm.items.collectAsStateWithLifecycle()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Overdue (${items.size})") },
                navigationIcon = { TextButton(onClick = { nav.popBackStack() }) { Text("Back") } }
            )
        }
    ) { padding ->
        if (items.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text("Nothing overdue. 🎉", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyColumn(Modifier.padding(padding).fillMaxSize().padding(horizontal = 16.dp)) {
                items(items, key = { it.id }) { r -> RequestCard(r) { nav.navigate(Screen.RequestDetail.create(r.id)) } }
            }
        }
    }
}

@Composable
private fun RequestCard(r: RequestEntity, onClick: () -> Unit) {
    ElevatedCard(Modifier.padding(vertical = 6.dp).fillMaxWidth().clickable(onClick = onClick)) {
        Column(Modifier.padding(12.dp)) {
            Text(r.title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            RowChips { StatusBadge(r.status); PriorityPill(r.priority); DeadlineChip(r.deadline) }
        }
    }
}

class BulkAssignVM(private val requestIds: List<Long>) : ViewModel() {
    data class State(
        val workers: List<UserEntity> = emptyList(),
        val selectedWorker: UserEntity? = null,
        val priority: Priority = Priority.MEDIUM,
        val deadlineHours: Int = 24,
        val saving: Boolean = false,
        val done: Boolean = false,
        val error: String? = null
    )
    private val _state = MutableStateFlow(State())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val workers = ServiceLocator.users.byRole(Role.SUPPORT_WORKER)
            // If all selected requests share a category, default deadline from its template.
            val cats = requestIds.mapNotNull { rid ->
                ServiceLocator.requests.byId(rid)?.categoryId
            }.distinct()
            val templateHours = if (cats.size == 1)
                ServiceLocator.categories.byId(cats.first())?.defaultDeadlineHours ?: 24
            else 24
            val templatePriority = if (cats.size == 1)
                ServiceLocator.categories.byId(cats.first())?.defaultPriority ?: Priority.MEDIUM
            else Priority.MEDIUM
            _state.value = State(workers = workers, selectedWorker = workers.firstOrNull(),
                deadlineHours = templateHours, priority = templatePriority)
        }
    }

    fun update(t: (State) -> State) { _state.value = t(_state.value) }

    fun submit(coordinatorId: Long) = viewModelScope.launch {
        val s = _state.value
        val worker = s.selectedWorker ?: run {
            _state.value = s.copy(error = "Pick a worker"); return@launch
        }
        _state.value = s.copy(saving = true, error = null)
        val deadline = System.currentTimeMillis() + s.deadlineHours * 3600_000L
        ServiceLocator.assignments.bulkAssign(
            requestIds = requestIds, workerId = worker.id, workerName = worker.fullName,
            assignedBy = coordinatorId, deadlineMs = deadline, priority = s.priority
        )
        _state.value = _state.value.copy(saving = false, done = true)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoordinatorBulkAssignScreen(nav: NavController, session: SessionManager.Session, requestIds: List<Long>) {
    val vm: BulkAssignVM = viewModel(factory = object : androidx.lifecycle.ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = BulkAssignVM(requestIds) as T
    })
    val s by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(s.done) { if (s.done) nav.popBackStack() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Assign ${requestIds.size} request(s)") },
                navigationIcon = { TextButton(onClick = { nav.popBackStack() }) { Text("Cancel") } }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            Text("Worker", style = MaterialTheme.typography.labelLarge)
            s.workers.forEach { w ->
                Row(Modifier.fillMaxWidth().clickable { vm.update { it.copy(selectedWorker = w) } }
                    .padding(vertical = 6.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    RadioButton(selected = s.selectedWorker?.id == w.id, onClick = { vm.update { it.copy(selectedWorker = w) } })
                    Spacer(Modifier.width(8.dp))
                    Text(w.fullName)
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("Priority", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Priority.values().forEach { p ->
                    FilterChip(selected = s.priority == p, onClick = { vm.update { it.copy(priority = p) } },
                        label = { Text(p.display) })
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("Deadline (hours from now): ${s.deadlineHours}", style = MaterialTheme.typography.labelLarge)
            Slider(
                value = s.deadlineHours.toFloat(),
                onValueChange = { vm.update { st -> st.copy(deadlineHours = it.toInt().coerceAtLeast(1)) } },
                valueRange = 1f..168f
            )
            s.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Spacer(Modifier.height(16.dp))
            Button(onClick = { vm.submit(session.userId) }, enabled = !s.saving, modifier = Modifier.fillMaxWidth()) {
                Text(if (s.saving) "Assigning…" else "Confirm assignment")
            }
        }
    }
}
