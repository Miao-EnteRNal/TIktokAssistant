package com.example.dramaapp.data.remote.api

import com.example.dramaapp.data.remote.dto.ProfileResponse
import com.example.dramaapp.data.remote.dto.UpdatePasswordRequest
import com.example.dramaapp.data.remote.dto.UpdateUsernameRequest
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PUT
import retrofit2.http.Part

interface ProfileApi {
    @GET("api/profile")
    suspend fun getProfile(): ProfileResponse

    @PUT("api/profile/username")
    suspend fun updateUsername(@Body request: UpdateUsernameRequest): ProfileResponse

    @PUT("api/profile/password")
    suspend fun updatePassword(@Body request: UpdatePasswordRequest): ProfileResponse

    @Multipart
    @PUT("api/profile/avatar")
    suspend fun uploadAvatar(@Part avatar: MultipartBody.Part): ProfileResponse
}
