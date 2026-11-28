package com.example.studydeck.models.viewmodel

import androidx.lifecycle.ViewModel
import com.example.studydeck.models.User
import com.example.studydeck.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _currentUser = MutableStateFlow(repository.currentUser())
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    init {
        if (_currentUser.value != null) loadName()
    }

    fun register(
        name: String,
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        repository.register(name, email, password) { success, message ->
            if (success) {
                // Firebase signs the new user in automatically; log out so they sign in from Login
                repository.logout()
                _currentUser.value = null
                onSuccess()
            } else {
                onError(message ?: "Registration failed")
            }
        }
    }

    fun login(
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        repository.login(email, password) { success, message ->
            if (success) {
                _currentUser.value = repository.currentUser()
                onSuccess()
                loadName()
            } else {
                onError(message ?: "Login failed")
            }
        }
    }

    fun isLoggedIn(): Boolean = repository.isLoggedIn()

    fun logout() {
        repository.logout()
        _currentUser.value = null
    }

    private fun loadName() {
        val user = repository.currentUser() ?: return
        repository.loadDisplayName { name ->
            val stillLoggedIn = repository.currentUser()?.id == user.id
            if (name != null && stillLoggedIn) {
                _currentUser.value = user.copy(displayName = name)
            }
        }
    }
}