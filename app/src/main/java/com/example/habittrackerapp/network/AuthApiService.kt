package com.example.habittrackerapp.network

import com.example.habittrackerapp.model.AuthRequest
import com.example.habittrackerapp.model.AuthResponse
import com.example.habittrackerapp.model.MessageResponse
import com.example.habittrackerapp.model.Profile
import com.example.habittrackerapp.model.Tokens
import com.example.habittrackerapp.model.UpdateProfileRequest
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part

interface AuthApiService {

    @POST("auth/local/signin")
    suspend fun login(
        @Body request: AuthRequest
    ): Response<AuthResponse>

    @Multipart
    @POST("auth/local/signup")
    suspend fun register(
        @Part("username") username: RequestBody,
        @Part("email") email: RequestBody,
        @Part("password") password: RequestBody,
        @Part profileImage: MultipartBody.Part?
    ): Response<AuthResponse>

    @POST("auth/local/refresh")
    suspend fun refreshToken(
        @Header("Authorization") refreshTokenHeader: String
    ): Response<Tokens>

    @POST("auth/local/logout")
    suspend fun logout(): Response<MessageResponse>

    @GET("profile")
    suspend fun getProfile(): Response<Profile>

    @PATCH("profile")
    suspend fun updateProfile(
        @Body request: UpdateProfileRequest
    ): Response<Profile>

    @Multipart
    @POST("profile/upload-profile-image")
    suspend fun uploadProfileImage(
        @Part profileImage: MultipartBody.Part
    ): Response<Profile>
}
