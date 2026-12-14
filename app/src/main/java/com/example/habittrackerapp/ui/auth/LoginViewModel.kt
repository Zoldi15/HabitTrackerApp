package com.example.habittrackerapp.ui.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.habittrackerapp.data.repository.AuthRepository
import com.example.habittrackerapp.model.AuthResponse
import kotlinx.coroutines.launch

class LoginViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository = AuthRepository(
        application.applicationContext
    )

    private val _loginResult = MutableLiveData<LoginState>()
    val loginResult: LiveData<LoginState> = _loginResult

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _loginResult.value = LoginState.Loading

            try {
                val response = repository.login(email, password)

                if (response.isSuccessful) {
                    val authResponse = response.body()

                    if (authResponse != null) {
                        _loginResult.value =
                            LoginState.Success(authResponse)
                    } else {
                        _loginResult.value =
                            LoginState.Error("Üres szerverválasz.")
                    }
                } else {
                    _loginResult.value =
                        LoginState.Error(
                            "\"Bejelentkezés sikertelen. HTTP-hibakód: \${response.code()}\" ${response.code()}"
                        )
                }

            } catch (e: Exception) {
                _loginResult.value =
                    LoginState.Error(
                        e.message ?: "Váratlan hiba történt."
                    )
            }
        }
    }
}

sealed class LoginState {
    data object Loading : LoginState()

    data class Success(
        val response: AuthResponse
    ) : LoginState()

    data class Error(
        val message: String
    ) : LoginState()
}
