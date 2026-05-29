package com.example.dramaapp.data.repository

import com.example.dramaapp.data.local.UserPreferences
import com.example.dramaapp.data.remote.api.AuthApi
import com.example.dramaapp.data.remote.dto.AuthRequest
import com.example.dramaapp.domain.model.User
import com.example.dramaapp.domain.repository.AuthRepository
import com.example.dramaapp.util.Constants
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val userPreferences: UserPreferences
) : AuthRepository {

    override suspend fun register(username: String, password: String, securityAnswer: String): Result<User> {
        return try {
            val request = AuthRequest(
                username = username,
                password = password,
                securityAnswer = securityAnswer
            )
            val response = authApi.register(request)

            if (response.success && response.userId != null && response.username != null) {
                val user = User(
                    id = response.userId,
                    username = response.username,
                    avatar = response.avatar?.let { url ->
                        when {
                            url.startsWith("http") -> url  // MinIO full URL
                            url.startsWith("/") -> "${Constants.BASE_URL}$url"  // Legacy local path
                            url.contains("avatars") -> "${Constants.MINIO_URL}/drama-videos/$url"  // MinIO relative path
                            else -> "${Constants.MINIO_URL}/drama-videos/avatars/$url"  // Default MinIO path
                        }
                    }
                )
                userPreferences.saveUser(user.id, user.username, user.avatar)
                Result.success(user)
            } else {
                Result.failure(Exception(response.message ?: "注册失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun login(username: String, password: String): Result<User> {
        return try {
            val request = AuthRequest(username = username, password = password)
            val response = authApi.login(request)

            if (response.success && response.userId != null && response.username != null) {
                val user = User(
                    id = response.userId,
                    username = response.username,
                    avatar = response.avatar?.let { url ->
                        when {
                            url.startsWith("http") -> url  // MinIO full URL
                            url.startsWith("/") -> "${Constants.BASE_URL}$url"  // Legacy local path
                            url.contains("avatars") -> "${Constants.MINIO_URL}/drama-videos/$url"  // MinIO relative path
                            else -> "${Constants.MINIO_URL}/drama-videos/avatars/$url"  // Default MinIO path
                        }
                    }
                )
                userPreferences.saveUser(user.id, user.username, user.avatar)
                Result.success(user)
            } else {
                Result.failure(Exception(response.message ?: "登录失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getSecurityQuestion(username: String): Result<String> {
        return try {
            val response = authApi.getSecurityQuestion(username)

            if (response.success && response.securityQuestion != null) {
                Result.success(response.securityQuestion)
            } else {
                Result.failure(Exception(response.message ?: "获取安全问题失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun recoverPassword(username: String, securityAnswer: String, newPassword: String): Result<String> {
        return try {
            val request = AuthRequest(
                username = username,
                password = newPassword,
                securityAnswer = securityAnswer,
                newPassword = newPassword
            )
            val response = authApi.recoverPassword(request)

            if (response.success) {
                Result.success(response.message ?: "密码重置成功")
            } else {
                Result.failure(Exception(response.message ?: "密码恢复失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout() {
        userPreferences.clearUser()
    }

    override suspend fun isLoggedIn(): Boolean {
        val userId = userPreferences.userId.first()
        return userId != null
    }
}
