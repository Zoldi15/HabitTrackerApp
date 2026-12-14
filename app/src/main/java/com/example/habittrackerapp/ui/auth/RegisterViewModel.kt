package com.example.habittrackerapp.ui.auth

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.habittrackerapp.data.repository.AuthRepository
import com.example.habittrackerapp.model.AuthResponse
import kotlinx.coroutines.launch

class RegisterViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository =
        AuthRepository(application.applicationContext)

    private val _registerResult = MutableLiveData<RegisterState>()
    val registerResult: LiveData<RegisterState> = _registerResult

    fun register(
        username: String,
        email: String,
        password: String,
        confirmPassword: String,
        imageUri: Uri?
    ) {
        val cleanUsername = username.trim()
        val cleanEmail = email.trim()

        if (cleanUsername.isBlank()) {
            _registerResult.value =
                RegisterState.Error("A felhasználónév megadása kötelező.")
            return
        }

        if (cleanEmail.isBlank()) {
            _registerResult.value =
                RegisterState.Error("Az e-mail-cím megadása kötelező.")
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS
                .matcher(cleanEmail).matches()
        ) {
            _registerResult.value =
                RegisterState.Error("Érvénytelen e-mail-cím.")
            return
        }

        if (password.isBlank()) {
            _registerResult.value =
                RegisterState.Error("A jelszó megadása kötelező.")
            return
        }

        if (password.length < 8) {
            _registerResult.value =
                RegisterState.Error(
                    "A jelszónak legalább 8 karakter hosszúnak kell lennie."
                )
            return
        }

        if (password != confirmPassword) {
            _registerResult.value =
                RegisterState.Error("A két jelszó nem egyezik.")
            return
        }

        viewModelScope.launch {
            _registerResult.value = RegisterState.Loading

            try {
                val response = repository.register(
                    username = cleanUsername,
                    email = cleanEmail,
                    password = password,
                    imageUri = imageUri
                )

                if (response.isSuccessful) {
                    val authResponse = response.body()

                    if (authResponse != null) {
                        _registerResult.value =
                            RegisterState.Success(authResponse)
                    } else {
                        _registerResult.value =
                            RegisterState.Error("Üres szerverválasz.")
                    }
                } else {
                    _registerResult.value =
                        RegisterState.Error(
                            "A regisztráció sikertelen. HTTP-hibakód: ${response.code()}"
                        )
                }
            } catch (e: Exception) {
                _registerResult.value =
                    RegisterState.Error(
                        e.message ?: "Váratlan hiba történt."
                    )
            }
        }
    }
}

sealed class RegisterState {
    data object Loading : RegisterState()

    data class Success(
        val response: AuthResponse
    ) : RegisterState()

    data class Error(
        val message: String
    ) : RegisterState()
}
