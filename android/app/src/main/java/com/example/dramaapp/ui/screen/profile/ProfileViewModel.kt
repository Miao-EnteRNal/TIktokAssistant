package com.example.dramaapp.ui.screen.profile

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dramaapp.data.local.UserPreferences
import com.example.dramaapp.data.remote.api.ProfileApi
import com.example.dramaapp.data.remote.dto.UpdatePasswordRequest
import com.example.dramaapp.data.remote.dto.UpdateUsernameRequest
import com.example.dramaapp.domain.model.User
import com.example.dramaapp.util.Constants
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userPreferences: UserPreferences,
    private val profileApi: ProfileApi,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow<ProfileUiState>(ProfileUiState.Loading)
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _editMode = MutableStateFlow<EditMode>(EditMode.None)
    val editMode: StateFlow<EditMode> = _editMode.asStateFlow()

    private val _newUsername = MutableStateFlow("")
    val newUsername: StateFlow<String> = _newUsername.asStateFlow()

    private val _currentPassword = MutableStateFlow("")
    val currentPassword: StateFlow<String> = _currentPassword.asStateFlow()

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
                // Convert relative URL to full URL
                // MinIO URLs start with "http", legacy paths start with "/" or are relative
                val fullAvatarUrl = if (!avatarUrl.isNullOrBlank()) {
                    when {
                        avatarUrl.startsWith("http") -> avatarUrl  // MinIO full URL
                        avatarUrl.startsWith("/") -> Constants.BASE_URL + avatarUrl  // Legacy local path
                        else -> "${Constants.MINIO_URL}/drama-videos/avatars/$avatarUrl"  // Try MinIO path
                    }
                } else {
                    null
                }

                _uiState.value = ProfileUiState.Success(
                    User(
                        id = userId,
                        username = username,
                        avatar = fullAvatarUrl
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

    fun setCurrentPassword(value: String) {
        _currentPassword.value = value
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
                _currentPassword.value = ""
                _newPassword.value = ""
                _confirmPassword.value = ""
            }
            EditMode.None -> {}
        }
    }

    fun saveUsername() {
        viewModelScope.launch {
            val userId = userPreferences.userId.first() ?: return@launch
            val newUsernameValue = _newUsername.value.trim()

            if (newUsernameValue.length < 4 || newUsernameValue.length > 16) {
                _uiState.update { state ->
                    if (state is ProfileUiState.Success) {
                        state.copy(error = "用户名需要4-16位字母数字")
                    } else state
                }
                return@launch
            }

            _uiState.update { state ->
                if (state is ProfileUiState.Success) {
                    state.copy(isLoading = true)
                } else state
            }

            try {
                val response = profileApi.updateUsername(userId, UpdateUsernameRequest(newUsernameValue))
                if (response.success) {
                    userPreferences.updateUsername(newUsernameValue)
                    loadUserInfo()
                    _editMode.value = EditMode.None
                } else {
                    _uiState.update { state ->
                        if (state is ProfileUiState.Success) {
                            state.copy(isLoading = false, error = response.message ?: "更新失败")
                        } else state
                    }
                }
            } catch (e: Exception) {
                _uiState.update { state ->
                    if (state is ProfileUiState.Success) {
                        state.copy(isLoading = false, error = "网络错误: ${e.message}")
                    } else state
                }
            }
        }
    }

    fun savePassword() {
        viewModelScope.launch {
            val userId = userPreferences.userId.first() ?: return@launch
            val currentPasswordValue = _currentPassword.value
            val newPasswordValue = _newPassword.value
            val confirmPasswordValue = _confirmPassword.value

            if (currentPasswordValue.isEmpty()) {
                _uiState.update { state ->
                    if (state is ProfileUiState.Success) {
                        state.copy(error = "请输入当前密码")
                    } else state
                }
                return@launch
            }

            if (newPasswordValue.length < 6) {
                _uiState.update { state ->
                    if (state is ProfileUiState.Success) {
                        state.copy(error = "密码至少6位")
                    } else state
                }
                return@launch
            }

            if (newPasswordValue != confirmPasswordValue) {
                _uiState.update { state ->
                    if (state is ProfileUiState.Success) {
                        state.copy(error = "两次密码不一致")
                    } else state
                }
                return@launch
            }

            _uiState.update { state ->
                if (state is ProfileUiState.Success) {
                    state.copy(isLoading = true)
                } else state
            }

            try {
                val response = profileApi.updatePassword(
                    userId,
                    UpdatePasswordRequest(currentPasswordValue, newPasswordValue)
                )
                if (response.success) {
                    _editMode.value = EditMode.None
                    _uiState.update { state ->
                        if (state is ProfileUiState.Success) {
                            state.copy(isLoading = false, error = null)
                        } else state
                    }
                } else {
                    _uiState.update { state ->
                        if (state is ProfileUiState.Success) {
                            state.copy(isLoading = false, error = response.message ?: "密码修改失败")
                        } else state
                    }
                }
            } catch (e: Exception) {
                _uiState.update { state ->
                    if (state is ProfileUiState.Success) {
                        state.copy(isLoading = false, error = "网络错误: ${e.message}")
                    } else state
                }
            }
        }
    }

    fun uploadAvatar(uri: Uri) {
        viewModelScope.launch {
            val userId = userPreferences.userId.first() ?: return@launch

            _uiState.update { state ->
                if (state is ProfileUiState.Success) {
                    state.copy(isLoading = true)
                } else state
            }

            try {
                // Convert URI to file
                val inputStream = context.contentResolver.openInputStream(uri)
                val fileName = getFileName(uri)
                val tempFile = File(context.cacheDir, fileName)

                inputStream?.use { input ->
                    FileOutputStream(tempFile).use { output ->
                        input.copyTo(output)
                    }
                }

                val mediaType = context.contentResolver.getType(uri)?.toMediaTypeOrNull()
                    ?: "image/*".toMediaTypeOrNull()!!
                val requestFile = tempFile.asRequestBody(mediaType)
                val multipartBody = MultipartBody.Part.createFormData("file", fileName, requestFile)

                val response = profileApi.uploadAvatar(userId, multipartBody)
                if (response.success) {
                    val avatarUrl = response.avatarUrl ?: response.avatar
                    if (avatarUrl != null) {
                        // Save the relative URL, it will be converted to full URL when loading
                        userPreferences.updateAvatar(avatarUrl)
                    }
                    loadUserInfo()
                } else {
                    _uiState.update { state ->
                        if (state is ProfileUiState.Success) {
                            state.copy(isLoading = false, error = response.message ?: "上传失败")
                        } else state
                    }
                }

                tempFile.delete()
            } catch (e: Exception) {
                _uiState.update { state ->
                    if (state is ProfileUiState.Success) {
                        state.copy(isLoading = false, error = "上传失败: ${e.message}")
                    } else state
                }
            }
        }
    }

    private fun getFileName(uri: Uri): String {
        var name = "avatar.jpg"
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && nameIndex >= 0) {
                name = cursor.getString(nameIndex)
            }
        }
        return name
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
        val isLoading: Boolean = false,
        val error: String? = null
    ) : ProfileUiState()
}

sealed class EditMode {
    object None : EditMode()
    object Username : EditMode()
    object Password : EditMode()
}