package com.example.dramaapp.data.repository

import com.example.dramaapp.data.local.UserPreferences
import com.example.dramaapp.data.remote.api.AuthApi
import com.example.dramaapp.data.remote.dto.AuthRequest
import com.example.dramaapp.domain.model.User
import com.example.dramaapp.domain.repository.AuthRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val userPreferences: UserPreferences
) : AuthRepository {

    override suspend fun register(username: String, password: String): Result<User> {
        return try {
            val request = AuthRequest(username = username, password = password)
            val response = authApi.register(request)

            if (response.success && response.userId != null && response.username != null) {
                val user = User(
                    id = response.userId,
                    username = response.username
                )
                userPreferences.saveUser(user.id, user.username)
                Result.success(user)
            } else {
                Result.failure(Exception(response.message ?: "Registration failed"))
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
                    username = response.username
                )
                userPreferences.saveUser(user.id, user.username)
                Result.success(user)
            } else {
                Result.failure(Exception(response.message ?: "Login failed"))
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
                Result.failure(Exception(response.message ?: "Failed to get security question"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun recoverPassword(username: String, securityAnswer: String): Result<String> {
        return try {
            val request = AuthRequest(username = username, password = "", securityAnswer = securityAnswer)
            val response = authApi.recoverPassword(request)

            if (response.success) {
                Result.success(response.message ?: "Password recovered successfully")
            } else {
                Result.failure(Exception(response.message ?: "Password recovery failed"))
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
