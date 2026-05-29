package com.saul.bookflow.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saul.bookflow.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _authMessage = MutableStateFlow("")
    val authMessage: StateFlow<String> = _authMessage

    private val _isLoginSuccess = MutableStateFlow(false)
    val isLoginSuccess: StateFlow<Boolean> = _isLoginSuccess

    private val _isRegisterSuccess = MutableStateFlow(false)
    val isRegisterSuccess: StateFlow<Boolean> = _isRegisterSuccess

    fun login(email: String, password: String) {
        viewModelScope.launch {
            if (email.isBlank() || password.isBlank()) {
                _authMessage.value = "Completa todos los campos"
                return@launch
            }

            val result = authRepository.login(email, password)

            if (result.isSuccess) {
                _authMessage.value = "Login correcto"
                _isLoginSuccess.value = true
            } else {
                _authMessage.value =
                    result.exceptionOrNull()?.message ?: "Error al iniciar sesión"
            }
        }
    }

    fun register(username: String, email: String, password: String) {
        viewModelScope.launch {
            if (username.isBlank() || email.isBlank() || password.isBlank()) {
                _authMessage.value = "Completa todos los campos"
                return@launch
            }

            val result = authRepository.registerUser(
                username = username,
                email = email,
                password = password
            )

            if (result.isSuccess) {
                _authMessage.value = "Usuario registrado correctamente"
                _isRegisterSuccess.value = true
            } else {
                _authMessage.value =
                    result.exceptionOrNull()?.message ?: "Error al registrar usuario"
            }
        }
    }

    fun resetMessages() {
        _authMessage.value = ""
        _isLoginSuccess.value = false
        _isRegisterSuccess.value = false
    }

    fun logout() {
        authRepository.logout()
    }
}