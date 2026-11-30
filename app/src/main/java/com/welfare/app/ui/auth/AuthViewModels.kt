package com.welfare.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.welfare.app.data.repository.AuthRepository
import com.welfare.app.domain.model.Role
import com.welfare.app.util.ServiceLocator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    data class State(val loading: Boolean = false, val error: String? = null, val success: Boolean = false)
    private val _state = MutableStateFlow(State())
    val state = _state.asStateFlow()

    fun login(email: String, password: String) = viewModelScope.launch {
        _state.value = State(loading = true)
        when (val r = ServiceLocator.auth.login(email, password)) {
            is AuthRepository.Result.Success -> _state.value = State(success = true)
            is AuthRepository.Result.Failure -> _state.value = State(error = r.message)
        }
    }

    fun register(email: String, password: String, fullName: String, role: Role) = viewModelScope.launch {
        _state.value = State(loading = true)
        when (val r = ServiceLocator.auth.register(email, password, fullName, role)) {
            is AuthRepository.Result.Success -> _state.value = State(success = true)
            is AuthRepository.Result.Failure -> _state.value = State(error = r.message)
        }
    }
}
