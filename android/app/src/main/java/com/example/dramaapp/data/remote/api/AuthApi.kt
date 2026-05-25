package com.example.dramaapp.data.remote.api

import com.example.dramaapp.data.remote.dto.AuthRequest
import com.example.dramaapp.data.remote.dto.AuthResponse
import com.example.dramaapp.data.remote.dto.UserDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface AuthApi {
    @POST("api/auth/register")
    suspend fun register(@Body request: AuthRequest): AuthResponse

    @POST("api/auth/login")
    suspend fun login(@Body request: AuthRequest): AuthResponse

    @GET("api/auth/question/{username}")
    suspend fun getSecurityQuestion(@Path("username") username: String): AuthResponse

    @POST("api/auth/recover")
    suspend fun recoverPassword(@Body request: AuthRequest): AuthResponse
}
