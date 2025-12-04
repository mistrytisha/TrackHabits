package com.example.habittracker.ui.screens

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class AuthUser(
    val name: String,
    val email: String,
    val password: String
)

class AuthViewModel : ViewModel() {
    private val _registeredUser = MutableStateFlow<AuthUser?>(null)
    val registeredUser: StateFlow<AuthUser?> = _registeredUser

    fun register(name: String, email: String, password: String) {
        _registeredUser.value = AuthUser(name = name, email = email, password = password)
    }

    fun validate(email: String, password: String): Boolean {
        val user = _registeredUser.value
        return user != null && user.email.equals(email.trim(), ignoreCase = true) && user.password == password
    }
}
