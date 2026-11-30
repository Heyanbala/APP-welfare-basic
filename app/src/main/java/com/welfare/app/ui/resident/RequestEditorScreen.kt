package com.welfare.app.ui.resident

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavController
import com.welfare.app.data.session.SessionManager
import com.welfare.app.domain.model.PreferredContact

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestEditorScreen(nav: NavController, session: SessionManager.Session, requestId: Long?) {
    val vm: RequestEditorVM = viewModel(factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T =
            RequestEditorVM(session.userId, requestId) as T
    })
    val form by vm.form.collectAsStateWithLifecycle()
    val cats by vm.categories.collectAsStateWithLifecycle()

    LaunchedEffect(form.saved) { if (form.saved) nav.popBackStack() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (requestId == null) "New request" else "Edit draft") },
                navigationIcon = { TextButton(onClick = { nav.popBackStack() }) { Text("Back") } }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
            if (form.isReadOnly) {
                AssistChip(onClick = {}, label = { Text("Read-only — already submitted") })
                Spacer(Modifier.height(8.dp))
            }
            OutlinedTextField(
                value = form.title, onValueChange = { v -> vm.update { it.copy(title = v) } },
                label = { Text("Title*") }, enabled = !form.isReadOnly, modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = form.description, onValueChange = { v -> vm.update { it.copy(description = v) } },
                label = { Text("Describe the concern") }, enabled = !form.isReadOnly,
                modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp)
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = form.address, onValueChange = { v -> vm.update { it.copy(address = v) } },
                label = { Text("Address*") }, enabled = !form.isReadOnly, modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            Text("Concern category*", style = MaterialTheme.typography.labelLarge)
            FlowRowSpaced {
                cats.forEach { c ->
                    FilterChip(
                        selected = form.categoryId == c.id,
                        onClick = { if (!form.isReadOnly) vm.update { it.copy(categoryId = c.id) } },
                        label = { Text(c.name) }
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("Preferred contact", style = MaterialTheme.typography.labelLarge)
            FlowRowSpaced {
                PreferredContact.values().forEach { pc ->
                    FilterChip(
                        selected = form.preferredContact == pc,
                        onClick = { if (!form.isReadOnly) vm.update { it.copy(preferredContact = pc) } },
                        label = { Text(pc.display) }
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = form.notes, onValueChange = { v -> vm.update { it.copy(notes = v) } },
                label = { Text("Optional notes") }, enabled = !form.isReadOnly, modifier = Modifier.fillMaxWidth()
            )
            form.error?.let { Spacer(Modifier.height(8.dp)); Text(it, color = MaterialTheme.colorScheme.error) }
            Spacer(Modifier.height(16.dp))
            if (!form.isReadOnly) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { vm.saveDraft() }, modifier = Modifier.weight(1f)) { Text("Save draft") }
                    Button(onClick = { vm.submit() }, modifier = Modifier.weight(1f)) { Text("Submit") }
                }
                if (requestId != null) {
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = { vm.deleteDraft(requestId) }) { Text("Delete draft") }
                }
            }
        }
    }
}

@Composable
private fun FlowRowSpaced(content: @Composable () -> Unit) {
    // Simple wrap-row using FlowRow from foundation-layout; for clarity just lay out horizontally.
    Row(Modifier.padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) { content() }
}
