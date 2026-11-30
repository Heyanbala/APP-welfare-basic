package com.welfare.app.ui.reviewer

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
import com.welfare.app.data.local.entity.VisitRecordEntity
import com.welfare.app.data.session.SessionManager
import com.welfare.app.domain.model.EscalationReason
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

class ReviewerQueueVM : ViewModel() {
    val items = ServiceLocator.requests.observeAwaitingReview()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewerQueueScreen(nav: NavController, session: SessionManager.Session) {
    val vm: ReviewerQueueVM = viewModel()
    val items by vm.items.collectAsStateWithLifecycle()
    Scaffold(topBar = {
        TopAppBar(title = { Text("Awaiting review (${items.size})") }, actions = {
            IconButton(onClick = { nav.navigate(Screen.Settings.route) }) {
                Icon(androidx.compose.material.icons.Icons.Default.Settings, contentDescription = "Settings")
            }
        })
    }) { padding ->
        LazyColumn(Modifier.padding(padding).fillMaxSize().padding(horizontal = 16.dp)) {
            items(items, key = { it.id }) { r ->
                ElevatedCard(Modifier.padding(vertical = 6.dp).fillMaxWidth().clickable {
                    nav.navigate(Screen.ReviewerDecide.create(r.id))
                }) {
                    Column(Modifier.padding(12.dp)) {
                        Text(r.title, style = MaterialTheme.typography.titleMedium)
                        Text(r.address, style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(6.dp))
                        RowChips { StatusBadge(r.status); PriorityPill(r.priority) }
                    }
                }
            }
        }
    }
}

class ReviewerDecideVM(private val requestId: Long, private val reviewerId: Long) : ViewModel() {
    data class State(
        val visit: VisitRecordEntity? = null,
        val notes: String = "",
        val escalating: Boolean = false,
        val reason: EscalationReason = EscalationReason.SAFEGUARDING_RISK,
        val saving: Boolean = false, val error: String? = null, val done: Boolean = false
    )
    private val _state = MutableStateFlow(State())
    val state = _state.asStateFlow()
    init {
        viewModelScope.launch {
            _state.value = _state.value.copy(visit = ServiceLocator.requests.visitsFor(requestId).firstOrNull())
        }
    }
    fun update(t: (State) -> State) { _state.value = t(_state.value) }

    fun verify() = viewModelScope.launch {
        _state.value = _state.value.copy(saving = true, error = null)
        ServiceLocator.requests.verify(requestId, reviewerId, _state.value.notes.takeIf { it.isNotBlank() })
        _state.value = _state.value.copy(saving = false, done = true)
    }

    fun escalate() = viewModelScope.launch {
        val s = _state.value
        if (s.notes.isBlank() && s.reason == EscalationReason.OTHER) {
            _state.value = s.copy(error = "Notes are required when reason is 'Other'"); return@launch
        }
        _state.value = s.copy(saving = true, error = null)
        ServiceLocator.requests.escalate(requestId, reviewerId, s.reason, s.notes.takeIf { it.isNotBlank() })
        _state.value = _state.value.copy(saving = false, done = true)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewerDecideScreen(nav: NavController, session: SessionManager.Session, requestId: Long) {
    val vm: ReviewerDecideVM = viewModel(factory = object : androidx.lifecycle.ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            ReviewerDecideVM(requestId, session.userId) as T
    })
    val s by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(s.done) { if (s.done) nav.popBackStack() }
    Scaffold(topBar = {
        TopAppBar(title = { Text("Review decision") },
            navigationIcon = { TextButton(onClick = { nav.popBackStack() }) { Text("Back") } })
    }) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            Text("Visit notes from worker:", style = MaterialTheme.typography.labelLarge)
            Text(s.visit?.outcomeNotes ?: "—", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !s.escalating, onClick = { vm.update { it.copy(escalating = false) } },
                    label = { Text("Verify") })
                FilterChip(selected = s.escalating, onClick = { vm.update { it.copy(escalating = true) } },
                    label = { Text("Escalate") })
            }
            Spacer(Modifier.height(12.dp))
            if (s.escalating) {
                Text("Reason*", style = MaterialTheme.typography.labelLarge)
                Column {
                    EscalationReason.values().forEach { r ->
                        Row(Modifier.fillMaxWidth().clickable { vm.update { it.copy(reason = r) } }
                            .padding(vertical = 4.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            RadioButton(selected = s.reason == r, onClick = { vm.update { it.copy(reason = r) } })
                            Spacer(Modifier.width(8.dp))
                            Text(r.display)
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = s.notes, onValueChange = { v -> vm.update { it.copy(notes = v) } },
                label = { Text(if (s.escalating) "Reviewer notes" else "Optional notes") },
                modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp)
            )
            s.error?.let { Spacer(Modifier.height(8.dp)); Text(it, color = MaterialTheme.colorScheme.error) }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { if (s.escalating) vm.escalate() else vm.verify() },
                enabled = !s.saving, modifier = Modifier.fillMaxWidth()
            ) { Text(if (s.escalating) "Confirm escalation" else "Verify outcome") }
        }
    }
}
