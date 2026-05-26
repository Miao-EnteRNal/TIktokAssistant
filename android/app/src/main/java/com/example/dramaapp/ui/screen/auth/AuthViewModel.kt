package com.example.dramaapp.ui.screen.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dramaapp.domain.model.User
import com.example.dramaapp.domain.repository.AuthRepository
import com.example.dramaapp.data.local.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _savedCredentials = MutableStateFlow<SavedCredentials?>(null)
    val savedCredentials: StateFlow<SavedCredentials?> = _savedCredentials.asStateFlow()

    init {
        checkLoggedInUser()
        loadSavedCredentials()
    }

    private fun checkLoggedInUser() {
        viewModelScope.launch {
            val userId = userPreferences.userId
            val username = userPreferences.username
            kotlinx.coroutines.flow.combine(userId, username) { id, name ->
                if (id != null && name != null) User(id = id, username = name) else null
            }.collect { user ->
                _currentUser.value = user
            }
        }
    }

    private fun loadSavedCredentials() {
        viewModelScope.launch {
            val username = userPreferences.username
            val password = userPreferences.password
            val rememberPassword = userPreferences.rememberPassword

            kotlinx.coroutines.flow.combine(username, password, rememberPassword) { user, pass, remember ->
                if (remember && user != null && pass != null) {
                    SavedCredentials(user, pass)
                } else {
                    null
                }
            }.collect { credentials ->
                _savedCredentials.value = credentials
            }
        }
    }

    fun saveRememberPassword(username: String, password: String, remember: Boolean) {
        viewModelScope.launch {
            userPreferences.saveRememberPassword(username, password, remember)
        }
    }

    fun login(username: String, password: String, rememberPassword: Boolean = false) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            authRepository.login(username, password)
                .onSuccess { user ->
                    // Save or clear password based on remember password checkbox
                    saveRememberPassword(username, password, rememberPassword)
                    _currentUser.value = user
                    _authState.value = AuthState.Success(user)
                }
                .onFailure { error ->
                    _authState.value = AuthState.Error(error.message ?: "登录失败")
                }
        }
    }

    fun register(username: String, password: String, securityAnswer: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            authRepository.register(username, password, securityAnswer)
                .onSuccess { user ->
                    _currentUser.value = user
                    _authState.value = AuthState.Success(user)
                }
                .onFailure { error ->
                    _authState.value = AuthState.Error(error.message ?: "注册失败")
                }
        }
    }

    fun loadSecurityQuestion(username: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            authRepository.getSecurityQuestion(username)
                .onSuccess { question ->
                    _authState.value = AuthState.SecurityQuestionLoaded(username, question)
                }
                .onFailure { error ->
                    _authState.value = AuthState.Error(error.message ?: "获取安全问题失败")
                }
        }
    }

    fun recoverPassword(username: String, securityAnswer: String, newPassword: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            authRepository.recoverPassword(username, securityAnswer, newPassword)
                .onSuccess { message ->
                    _authState.value = AuthState.PasswordRecovered(message)
                }
                .onFailure { error ->
                    _authState.value = AuthState.Error(error.message ?: "密码恢复失败")
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            // Check if remember password is enabled and clear password if not
            val remember = userPreferences.rememberPassword.first()
            if (!remember) {
                userPreferences.clearPassword()
            }
            // Always clear user session data
            authRepository.logout()
            _currentUser.value = null
            _authState.value = AuthState.Idle
        }
    }

    fun resetState() {
        _authState.value = AuthState.Idle
    }
}

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val user: User) : AuthState()
    data class Error(val message: String) : AuthState()
    data class SecurityQuestionLoaded(val username: String, val question: String) : AuthState()
    data class PasswordRecovered(val message: String) : AuthState()
}

data class SavedCredentials(
    val username: String,
    val password: String
)
