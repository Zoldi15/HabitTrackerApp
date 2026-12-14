package com.example.habittrackerapp.network

import android.content.Context
import com.example.habittrackerapp.utils.SessionManager
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(context: Context) : Interceptor {

    private val sessionManager = SessionManager(context.applicationContext)

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()

        // AVoid header overwrite
        if (request.header("Authorization") != null) {
            return chain.proceed(request)
        }

        val path = request.url.encodedPath
        if (path.endsWith("auth/local/signin") || path.endsWith("auth/local/signup")) {
            return chain.proceed(request)
        }

        val requestBuilder = request.newBuilder()

        sessionManager.fetchAuthToken()?.let { token ->
            requestBuilder.header(
                "Authorization",
                "Bearer $token"
            )
        }

        return chain.proceed(requestBuilder.build())
    }
}
