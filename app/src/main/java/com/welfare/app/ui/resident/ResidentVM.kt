package com.welfare.app.ui.resident

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.welfare.app.data.local.entity.CategoryEntity
import com.welfare.app.data.local.entity.RequestEntity
import com.welfare.app.domain.model.PreferredContact
import com.welfare.app.domain.model.Priority
import com.welfare.app.domain.model.RequestStatus
import com.welfare.app.util.ServiceLocator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ResidentListVM(residentId: Long) : ViewModel() {
    val items = ServiceLocator.requests.observeByResident(residentId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

class RequestEditorVM(private val residentId: Long, private val requestId: Long?) : ViewModel() {
    data class Form(
        val title: String = "",
        val description: String = "",
        val address: String = "",
        val notes: String = "",
        val categoryId: Long? = null,
        val preferredContact: PreferredContact = PreferredContact.PHONE,
        val isLoaded: Boolean = false,
        val isReadOnly: Boolean = false,
        val saving: Boolean = false,
        val error: String? = null,
        val saved: Boolean = false
    )

    private val _form = MutableStateFlow(Form())
    val form = _form.asStateFlow()

    val categories = MutableStateFlow<List<CategoryEntity>>(emptyList())

    init {
        viewModelScope.launch {
            categories.value = ServiceLocator.categories.all()
            if (requestId != null) {
                val r = ServiceLocator.requests.byId(requestId)
                if (r != null) {
                    _form.value = Form(
                        title = r.title, description = r.description,
                        address = r.address, notes = r.notes.orEmpty(),
                        categoryId = r.categoryId, preferredContact = r.preferredContact,
                        isLoaded = true, isReadOnly = r.status != RequestStatus.DRAFT
                    )
                }
            } else {
                _form.value = _form.value.copy(isLoaded = true,
                    categoryId = categories.value.firstOrNull()?.id)
            }
        }
    }

    fun update(transform: (Form) -> Form) { _form.value = transform(_form.value) }

    fun saveDraft() = viewModelScope.launch {
        val f = _form.value
        if (f.title.isBlank() || f.address.isBlank() || f.categoryId == null) {
            _form.value = f.copy(error = "Title, address and category are required"); return@launch
        }
        _form.value = f.copy(saving = true, error = null)
        val entity = RequestEntity(
            id = requestId ?: 0,
            residentId = residentId,
            title = f.title.trim(), description = f.description.trim(),
            categoryId = f.categoryId, address = f.address.trim(),
            notes = f.notes.takeIf { it.isNotBlank() },
            preferredContact = f.preferredContact,
            priority = Priority.MEDIUM
        )
        ServiceLocator.requests.saveDraft(entity)
        _form.value = _form.value.copy(saving = false, saved = true)
    }

    fun submit() = viewModelScope.launch {
        val f = _form.value
        if (f.title.isBlank() || f.address.isBlank() || f.categoryId == null) {
            _form.value = f.copy(error = "Please complete all required fields before submitting"); return@launch
        }
        _form.value = f.copy(saving = true, error = null)
        val entity = RequestEntity(
            id = requestId ?: 0,
            residentId = residentId,
            title = f.title.trim(), description = f.description.trim(),
            categoryId = f.categoryId, address = f.address.trim(),
            notes = f.notes.takeIf { it.isNotBlank() },
            preferredContact = f.preferredContact
        )
        val id = ServiceLocator.requests.saveDraft(entity)
        val saved = ServiceLocator.requests.byId(id)!!
        ServiceLocator.requests.submit(saved, residentId)
        _form.value = _form.value.copy(saving = false, saved = true)
    }

    fun deleteDraft(id: Long) = viewModelScope.launch {
        ServiceLocator.requests.deleteDraft(id)
        _form.value = _form.value.copy(saved = true)
    }
}
