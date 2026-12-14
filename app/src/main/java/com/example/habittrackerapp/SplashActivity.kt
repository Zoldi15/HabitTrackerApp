package com.example.habittrackerapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.example.habittrackerapp.data.repository.AuthRepository
import com.example.habittrackerapp.databinding.ActivitySplashBinding
import com.example.habittrackerapp.utils.SessionManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashActivity : ComponentActivity() {
    private lateinit var binding: ActivitySplashBinding

    companion object {
        private const val TAG = "SplashActivity"
        private const val SPLASH_TIME_OUT = 2000L
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        Log.d(TAG, "onCreate: SplashActivity created.")

        lifecycleScope.launch {
            val startTime = System.currentTimeMillis()
            val sessionManager = SessionManager(applicationContext)
            val accessToken = sessionManager.fetchAuthToken()
            val refreshToken = sessionManager.fetchRefreshToken()

            var autoLoggedIn = false

            if (!refreshToken.isNullOrBlank() && !accessToken.isNullOrBlank()) {
                try {
                    val repository = AuthRepository(applicationContext)
                    val response = repository.refreshToken(refreshToken)
                    if (response.isSuccessful && response.body() != null) {
                        val tokens = response.body()!!
                        sessionManager.saveTokens(tokens.accessToken, tokens.refreshToken)
                        autoLoggedIn = true
                    } else if (response.code() == 401 || response.code() == 403) {
                        Log.w(TAG, "Refresh token rejected by server (code ${response.code()}). Clearing session.")
                        sessionManager.clearAuthToken()
                        autoLoggedIn = false
                    } else {
                        Log.w(TAG, "Server returned ${response.code()} during auto-login refresh. Continuing with cached session.")
                        autoLoggedIn = true
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Auto-login network check failed: ${e.message}")
                    autoLoggedIn = true
                }
            } else {
                sessionManager.clearAuthToken()
            }

            val elapsedTime = System.currentTimeMillis() - startTime
            val remainingTime = SPLASH_TIME_OUT - elapsedTime
            if (remainingTime > 0) {
                delay(remainingTime)
            }

            if (!isFinishing && !isDestroyed) {
                val intent = Intent(this@SplashActivity, MainActivity::class.java).apply {
                    putExtra("AUTO_LOGGED_IN", autoLoggedIn)
                }
                startActivity(intent)
                finish()
            }
        }
    }
}
