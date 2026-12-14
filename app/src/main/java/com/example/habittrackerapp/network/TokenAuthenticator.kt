package com.example.habittrackerapp.network

import android.content.Context
import android.util.Log
import com.example.habittrackerapp.model.Tokens
import com.example.habittrackerapp.utils.SessionManager
import com.google.gson.Gson
import okhttp3.Authenticator
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route

class TokenAuthenticator(
    context: Context
) : Authenticator {

    companion object {
        private const val TAG = "TokenAuthenticator"
    }

    private val appContext = context.applicationContext
    private val sessionManager = SessionManager(appContext)
    private val gson = Gson()

    private val refreshClient = OkHttpClient.Builder().build()

    override fun authenticate(route: Route?, response: Response): Request? {
        // Prevent infinite loops
        if (response.request.url.encodedPath.endsWith("auth/local/refresh")) {
            Log.w(TAG, "Refresh token request returned 401. Clearing session.")
            sessionManager.clearAuthToken()
            return null
        }

        if (responseCount(response) >= 3) {
            Log.w(TAG, "Maximum authentication retry count reached for URL: ${response.request.url}")
            return null
        }

        val requestToken = response.request.header("Authorization")?.substringAfter("Bearer ")

        synchronized(this) {
            val currentAccessToken = sessionManager.fetchAuthToken()

            if (!currentAccessToken.isNullOrEmpty() && currentAccessToken != requestToken) {
                Log.d(TAG, "Token already refreshed by another thread. Retrying request with updated token.")
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentAccessToken")
                    .build()
            }

            val refreshToken = sessionManager.fetchRefreshToken()
            if (refreshToken.isNullOrBlank()) {
                Log.w(TAG, "No refresh token available in SessionManager. Clearing session.")
                sessionManager.clearAuthToken()
                return null
            }

            Log.d(TAG, "Attempting to refresh access token...")
            val newTokens = performRefreshToken(refreshToken)

            if (newTokens != null) {
                Log.d(TAG, "Access token refreshed successfully.")
                sessionManager.saveTokens(
                    newTokens.accessToken,
                    newTokens.refreshToken
                )
                return response.request.newBuilder()
                    .header("Authorization", "Bearer ${newTokens.accessToken}")
                    .build()
            } else {
                Log.w(TAG, "Failed to refresh token. Clearing session.")
                sessionManager.clearAuthToken()
                return null
            }
        }
    }

    private fun performRefreshToken(refreshToken: String): Tokens? {
        return try {
            val request = Request.Builder()
                .url(RetrofitClient.BASE_URL + "auth/local/refresh")
                .post("".toRequestBody(null))
                .header("Authorization", "Bearer $refreshToken")
                .build()

            val response = refreshClient.newCall(request).execute()
            if (response.isSuccessful && response.body != null) {
                val jsonString = response.body?.string()
                gson.fromJson(jsonString, Tokens::class.java)
            } else {
                Log.e(TAG, "Refresh token API call failed with code: ${response.code}")
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error performing token refresh", e)
            null
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
