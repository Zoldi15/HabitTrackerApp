package com.example.habittrackerapp.ui.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.habittrackerapp.data.repository.AuthRepository
import com.example.habittrackerapp.data.repository.HabitRepository
import com.example.habittrackerapp.model.HabitResponse
import com.example.habittrackerapp.model.Profile
import com.example.habittrackerapp.utils.SessionManager
import kotlinx.coroutines.launch

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val authRepository = AuthRepository(application.applicationContext)
    private val habitRepository = HabitRepository(application.applicationContext)
    private val sessionManager = SessionManager(application.applicationContext)

    private val _profile = MutableLiveData<Profile?>()
    val profile: LiveData<Profile?> get() = _profile

    private val _habits = MutableLiveData<List<HabitResponse>>(emptyList())
    val habits: LiveData<List<HabitResponse>> get() = _habits

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _isLoggedOut = MutableLiveData(false)
    val isLoggedOut: LiveData<Boolean> get() = _isLoggedOut

    fun loadProfileData() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val profileResp = authRepository.getProfile()
                if (profileResp.isSuccessful && profileResp.body() != null) {
                    val p = profileResp.body()!!
                    _profile.value = p
                    loadUserHabits(p.id.toLong())
                } else {
                    loadHabitsFallback()
                }
            } catch (e: Exception) {
                loadHabitsFallback()
            } finally {
                _isLoading.value = false
            }
        }
    }

    private suspend fun loadUserHabits(userId: Long) {
        try {
            val userHabits = habitRepository.getHabitsByUserId(userId)
            if (userHabits.isNotEmpty()) {
                _habits.value = userHabits
            } else {
                loadHabitsFallback()
            }
        } catch (e: Exception) {
            loadHabitsFallback()
        }
    }

    private suspend fun loadHabitsFallback() {
        try {
            val habits = habitRepository.getHabits()
            _habits.value = habits
        } catch (_: Exception) {
            _habits.value = emptyList()
        }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                authRepository.logout()
            } catch (_: Exception) {}
            sessionManager.clearAuthToken()
            _isLoggedOut.value = true
        }
    }
}
