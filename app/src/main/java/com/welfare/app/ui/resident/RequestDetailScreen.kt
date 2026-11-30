package com.welfare.app.ui.resident

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.welfare.app.data.local.entity.RequestEntity
import com.welfare.app.data.local.entity.StatusHistoryEntity
import com.welfare.app.data.session.SessionManager
import com.welfare.app.domain.model.RequestStatus
import com.welfare.app.domain.model.Role
import com.welfare.app.ui.components.DeadlineChip
import com.welfare.app.ui.components.PriorityPill
import com.welfare.app.ui.components.RowChips
import com.welfare.app.ui.components.StatusBadge
import com.welfare.app.ui.navigation.Screen
import com.welfare.app.util.DeadlineFormatter
import com.welfare.app.util.ServiceLocator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

class RequestDetailVM(requestId: Long) : ViewModel() {
    val request = ServiceLocator.requests.observeById(requestId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val history = ServiceLocator.requests.observeHistory(requestId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestDetailScreen(nav: NavController, session: SessionManager.Session, requestId: Long) {
    val vm: RequestDetailVM = viewModel(factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = RequestDetailVM(requestId) as T
    })
    val req by vm.request.collectAsStateWithLifecycle()
    val history by vm.history.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Request detail") },
                navigationIcon = { TextButton(onClick = { nav.popBackStack() }) { Text("Back") } }
            )
        }
    ) { padding ->
        val r = req
        if (r == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = androidx.compose.ui.Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }
        LazyColumn(Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            item { Header(r) }
            item { Spacer(Modifier.height(16.dp)); Text("Status timeline", style = MaterialTheme.typography.titleMedium) }
            items(history, key = { it.id }) { h -> TimelineRow(h) }
            item {
                Spacer(Modifier.height(16.dp))
                ActionsForRole(nav, session, r)
            }
        }
    }
}

@Composable
private fun Header(r: RequestEntity) {
    Column {
        Text(r.title, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(4.dp))
        RowChips { StatusBadge(r.status); PriorityPill(r.priority); DeadlineChip(r.deadline) }
        Spacer(Modifier.height(8.dp))
        if (r.description.isNotBlank()) Text(r.description, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(8.dp))
        Text("Address: ${r.address}", style = MaterialTheme.typography.bodySmall)
        r.notes?.let { Text("Notes: $it", style = MaterialTheme.typography.bodySmall) }
        Text("Preferred contact: ${r.preferredContact.display}", style = MaterialTheme.typography.bodySmall)
        Text("Submitted: ${DeadlineFormatter.absolute(r.submittedAt)}", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun TimelineRow(h: StatusHistoryEntity) {
    Row(Modifier.padding(vertical = 4.dp)) {
        Box(Modifier.size(8.dp).padding(top = 6.dp))
        Spacer(Modifier.width(8.dp))
        Column {
            Text("${h.fromStatus?.display ?: "—"} → ${h.toStatus.display}",
                style = MaterialTheme.typography.bodyMedium)
            Text(h.description, style = MaterialTheme.typography.bodySmall)
            Text(DeadlineFormatter.absolute(h.timestamp), style = MaterialTheme.typography.labelSmall)
        }
    }
}

/** Adds quick-action buttons appropriate to the viewer's role. */
@Composable
private fun ActionsForRole(nav: NavController, session: SessionManager.Session, r: RequestEntity) {
    when (session.role) {
        Role.COORDINATOR -> {
            if (r.status == RequestStatus.SUBMITTED || r.status == RequestStatus.UNDER_REVIEW) {
                Button(onClick = { nav.navigate(Screen.CoordinatorBulkAssign.create(listOf(r.id))) }) {
                    Text("Assign worker")
                }
            }
        }
        Role.SUPPORT_WORKER -> {
            if (r.status == RequestStatus.ASSIGNED) {
                Button(onClick = { nav.navigate(Screen.WorkerComplete.create(r.id)) }) {
                    Text("Record visit outcome")
                }
            }
        }
        Role.REVIEWER -> {
            if (r.status == RequestStatus.VISIT_COMPLETED) {
                Button(onClick = { nav.navigate(Screen.ReviewerDecide.create(r.id)) }) {
                    Text("Review outcome")
                }
            }
        }
        else -> {}
    }
}
