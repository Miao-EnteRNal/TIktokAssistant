package com.example.dramaapp.ui.screen.profile

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dramaapp.data.local.UserPreferences
import com.example.dramaapp.domain.model.User
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userPreferences: UserPreferences,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow<ProfileUiState>(ProfileUiState.Loading)
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _editMode = MutableStateFlow<EditMode>(EditMode.None)
    val editMode: StateFlow<EditMode> = _editMode.asStateFlow()

    private val _newUsername = MutableStateFlow("")
    val newUsername: StateFlow<String> = _newUsername.asStateFlow()

    private val _newPassword = MutableStateFlow("")
    val newPassword: StateFlow<String> = _newPassword.asStateFlow()

    private val _confirmPassword = MutableStateFlow("")
    val confirmPassword: StateFlow<String> = _confirmPassword.asStateFlow()

    init {
        loadUserInfo()
    }

    private fun loadUserInfo() {
        viewModelScope.launch {
            val userId = userPreferences.userId.first()
            val username = userPreferences.username.first()
            val avatarUrl = userPreferences.avatarUrl.first()

            if (userId != null && username != null) {
                _uiState.value = ProfileUiState.Success(
                    User(
                        id = userId,
                        username = username,
                        avatar = avatarUrl
                    )
                )
            } else {
                _uiState.value = ProfileUiState.NotLoggedIn
            }
        }
    }

    fun setNewUsername(value: String) {
        _newUsername.value = value
    }

    fun setNewPassword(value: String) {
        _newPassword.value = value
    }

    fun setConfirmPassword(value: String) {
        _confirmPassword.value = value
    }

    fun enterEditMode(mode: EditMode) {
        _editMode.value = mode
        when (mode) {
            EditMode.Username -> {
                val currentUsername = (uiState.value as? ProfileUiState.Success)?.user?.username ?: ""
                _newUsername.value = currentUsername
            }
            EditMode.Password -> {
                _newPassword.value = ""
                _confirmPassword.value = ""
            }
            EditMode.None -> {}
        }
    }

    fun saveUsername() {
        viewModelScope.launch {
            val newUsernameValue = _newUsername.value.trim()
            if (newUsernameValue.length < 4 || newUsernameValue.length > 16) {
                _uiState.update { state ->
                    if (state is ProfileUiState.Success) {
                        state.copy(error = "用户名需要4-16位字母数字")
                    } else state
                }
                return
            }

            userPreferences.updateUsername(newUsernameValue)
            loadUserInfo()
            _editMode.value = EditMode.None
        }
    }

    fun savePassword() {
        viewModelScope.launch {
            val newPasswordValue = _newPassword.value
            val confirmPasswordValue = _confirmPassword.value

            if (newPasswordValue.length < 6) {
                _uiState.update { state ->
                    if (state is ProfileUiState.Success) {
                        state.copy(error = "密码至少6位")
                    } else state
                }
                return
            }

            if (newPasswordValue != confirmPasswordValue) {
                _uiState.update { state ->
                    if (state is ProfileUiState.Success) {
                        state.copy(error = "两次密码不一致")
                    } else state
                }
                return
            }

            // TODO: Call backend API to update password
            _editMode.value = EditMode.None
        }
    }

    fun uploadAvatar(uri: Uri) {
        viewModelScope.launch {
            // TODO: Upload to backend and get URL
            // For now, save the local URI as placeholder
            userPreferences.updateAvatar(uri.toString())
            loadUserInfo()
        }
    }

    fun logout() {
        viewModelScope.launch {
            userPreferences.clearUser()
            _uiState.value = ProfileUiState.NotLoggedIn
        }
    }

    fun clearError() {
        _uiState.update { state ->
            if (state is ProfileUiState.Success) {
                state.copy(error = null)
            } else state
        }
    }
}

sealed class ProfileUiState {
    object Loading : ProfileUiState()
    object NotLoggedIn : ProfileUiState()
    data class Success(
        val user: User,
        val error: String? = null
    ) : ProfileUiState()
}

sealed class EditMode {
    object None : EditMode()
    object Username : EditMode()
    object Password : EditMode()
}