package com.example.dramaapp.domain.repository

import com.example.dramaapp.domain.model.User

interface AuthRepository {
    suspend fun register(username: String, password: String, securityAnswer: String): Result<User>
    suspend fun login(username: String, password: String): Result<User>
    suspend fun getSecurityQuestion(username: String): Result<String>
    suspend fun recoverPassword(username: String, securityAnswer: String, newPassword: String): Result<String>
    suspend fun logout()
    suspend fun isLoggedIn(): Boolean
}
