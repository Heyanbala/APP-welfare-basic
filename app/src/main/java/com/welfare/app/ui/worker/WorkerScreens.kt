package com.welfare.app.ui.worker

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.welfare.app.data.session.SessionManager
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

class WorkerVisitsVM(workerId: Long) : ViewModel() {
    val items = ServiceLocator.requests.observeAssignedTo(workerId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerVisitsScreen(nav: NavController, session: SessionManager.Session) {
    val vm: WorkerVisitsVM = viewModel(factory = object : androidx.lifecycle.ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = WorkerVisitsVM(session.userId) as T
    })
    val items by vm.items.collectAsStateWithLifecycle()
    Scaffold(topBar = {
        TopAppBar(title = { Text("My visits") }, actions = {
            IconButton(onClick = { nav.navigate(Screen.Settings.route) }) {
                Icon(androidx.compose.material.icons.Icons.Default.Settings, contentDescription = "Settings")
            }
        })
    }) { padding ->
        if (items.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text("No visits assigned.")
            }
        } else {
            LazyColumn(Modifier.padding(padding).fillMaxSize().padding(horizontal = 16.dp)) {
                items(items, key = { it.id }) { r ->
                    ElevatedCard(Modifier.padding(vertical = 6.dp).fillMaxWidth().clickable {
                        nav.navigate(Screen.RequestDetail.create(r.id))
                    }) {
                        Column(Modifier.padding(12.dp)) {
                            Text(r.title, style = MaterialTheme.typography.titleMedium)
                            Text(r.address, style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(6.dp))
                            RowChips { StatusBadge(r.status); PriorityPill(r.priority); DeadlineChip(r.deadline) }
                        }
                    }
                }
            }
        }
    }
}

class WorkerCompleteVM(private val requestId: Long, private val workerId: Long) : ViewModel() {
    data class State(
        val notes: String = "",
        val startedAt: Long = System.currentTimeMillis(),
        val saving: Boolean = false, val error: String? = null, val done: Boolean = false
    )
    private val _state = MutableStateFlow(State())
    val state = _state.asStateFlow()

    fun update(t: (State) -> State) { _state.value = t(_state.value) }

    fun submit() = viewModelScope.launch {
        val s = _state.value
        if (s.notes.isBlank()) {
            _state.value = s.copy(error = "Notes are required to complete a visit"); return@launch
        }
        _state.value = s.copy(saving = true, error = null)
        runCatching {
            ServiceLocator.requests.completeVisit(requestId, workerId, s.notes, s.startedAt)
        }.onFailure {
            _state.value = _state.value.copy(saving = false, error = it.message ?: "Failed")
            return@launch
        }
        _state.value = _state.value.copy(saving = false, done = true)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerCompleteScreen(nav: NavController, session: SessionManager.Session, requestId: Long) {
    val vm: WorkerCompleteVM = viewModel(factory = object : androidx.lifecycle.ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            WorkerCompleteVM(requestId, session.userId) as T
    })
    val s by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(s.done) { if (s.done) nav.popBackStack() }
    Scaffold(topBar = {
        TopAppBar(title = { Text("Complete visit") },
            navigationIcon = { TextButton(onClick = { nav.popBackStack() }) { Text("Back") } })
    }) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            Text("Visit notes are required.", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = s.notes, onValueChange = { v -> vm.update { it.copy(notes = v) } },
                label = { Text("Outcome notes*") },
                modifier = Modifier.fillMaxWidth().heightIn(min = 160.dp)
            )
            s.error?.let { Spacer(Modifier.height(8.dp)); Text(it, color = MaterialTheme.colorScheme.error) }
            Spacer(Modifier.height(16.dp))
            Button(onClick = { vm.submit() }, enabled = !s.saving, modifier = Modifier.fillMaxWidth()) {
                Text(if (s.saving) "Saving…" else "Mark visit complete")
            }
        }
    }
}
