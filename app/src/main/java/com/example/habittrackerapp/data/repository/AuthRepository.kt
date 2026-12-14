package com.example.habittrackerapp.data.repository

import android.content.Context
import android.net.Uri
import com.example.habittrackerapp.model.AuthRequest
import com.example.habittrackerapp.model.AuthResponse
import com.example.habittrackerapp.model.Tokens
import com.example.habittrackerapp.network.RetrofitClient
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Response

class AuthRepository(context: Context) {

    private val appContext = context.applicationContext
    private val api = RetrofitClient.getInstance(appContext)

    suspend fun login(
        email: String,
        password: String
    ): Response<AuthResponse> {
        val request = AuthRequest(
            email = email,
            password = password
        )
        return api.login(request)
    }

    suspend fun register(
        username: String,
        email: String,
        password: String,
        imageUri: Uri?
    ): Response<AuthResponse> {
        val textType = "text/plain".toMediaType()

        val usernameBody = username.toRequestBody(textType)
        val emailBody = email.toRequestBody(textType)
        val passwordBody = password.toRequestBody(textType)

        val imagePart = imageUri?.let { uri ->
            val mimeType = appContext.contentResolver.getType(uri)
                ?: "image/jpeg"

            val imageBytes = appContext.contentResolver
                .openInputStream(uri)
                ?.use { it.readBytes() }
                ?: throw IllegalStateException("Could not read selected image.")

            val imageBody = imageBytes.toRequestBody(mimeType.toMediaType())

            MultipartBody.Part.createFormData(
                "profileImage",
                "profile_image",
                imageBody
            )
        }

        return api.register(
            usernameBody,
            emailBody,
            passwordBody,
            imagePart
        )
    }

    suspend fun refreshToken(refreshToken: String): Response<Tokens> {
        return api.refreshToken("Bearer $refreshToken")
    }

    suspend fun logout(): Response<com.example.habittrackerapp.model.MessageResponse> {
        return api.logout()
    }

    suspend fun getProfile(): Response<com.example.habittrackerapp.model.Profile> {
        return api.getProfile()
    }

    suspend fun updateProfile(username: String?, description: String? = null): Response<com.example.habittrackerapp.model.Profile> {
        return api.updateProfile(
            com.example.habittrackerapp.model.UpdateProfileRequest(username, description)
        )
    }

    suspend fun uploadProfileImage(imageUri: Uri): Response<com.example.habittrackerapp.model.Profile> {
        val mimeType = appContext.contentResolver.getType(imageUri) ?: "image/jpeg"
        val imageBytes = appContext.contentResolver
            .openInputStream(imageUri)
            ?.use { it.readBytes() }
            ?: throw IllegalStateException("Could not read selected image.")

        val imageBody = imageBytes.toRequestBody(mimeType.toMediaType())
        val imagePart = MultipartBody.Part.createFormData(
            "profileImage",
            "profile_image",
            imageBody
        )
        return api.uploadProfileImage(imagePart)
    }
}
