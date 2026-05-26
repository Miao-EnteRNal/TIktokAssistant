package com.example.dramaapp.data.remote.api

import com.example.dramaapp.data.remote.dto.ProfileResponse
import com.example.dramaapp.data.remote.dto.UpdatePasswordRequest
import com.example.dramaapp.data.remote.dto.UpdateUsernameRequest
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PUT
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query

interface ProfileApi {
    @GET("api/profile")
    suspend fun getProfile(@Query("userId") userId: Long): ProfileResponse

    @PUT("api/profile/username")
    suspend fun updateUsername(
        @Query("userId") userId: Long,
        @Body request: UpdateUsernameRequest
    ): ProfileResponse

    @PUT("api/profile/password")
    suspend fun updatePassword(
        @Query("userId") userId: Long,
        @Body request: UpdatePasswordRequest
    ): ProfileResponse

    @Multipart
    @POST("api/profile/avatar")
    suspend fun uploadAvatar(
        @Query("userId") userId: Long,
        @Part file: MultipartBody.Part
    ): ProfileResponse
}
