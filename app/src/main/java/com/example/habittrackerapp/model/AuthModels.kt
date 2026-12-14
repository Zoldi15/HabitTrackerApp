package com.example.habittrackerapp.model

import com.google.gson.annotations.SerializedName

data class AuthRequest(
    val email: String,
    val password: String
)

data class AuthResponse(
    val message: String,
    val user: User,
    val tokens: Tokens
)

data class User(
    val id: Int,
    val email: String,
    @SerializedName("auth_provider")
    val authProvider: String,
    val profile: Profile
)

data class Profile(
    val id: Int,
    val email: String,
    val username: String? = null,
    val description: String? = null,
    val profileImageUrl: String? = null,
    val profileImageBase64: String? = null,
    val coverImageUrl: String? = null,
    val fcmToken: String? = null,
    val preferences: Map<String, Any?>? = null,
    @SerializedName("created_at")
    val createdAt: String? = null,
    @SerializedName("updated_at")
    val updatedAt: String? = null
)

data class Tokens(
    val accessToken: String,
    val refreshToken: String
)

data class RefreshTokenRequest(
    val refreshToken: String
)

data class MessageResponse(
    val message: String
)

data class UpdateProfileRequest(
    val username: String? = null,
    val description: String? = null
)
