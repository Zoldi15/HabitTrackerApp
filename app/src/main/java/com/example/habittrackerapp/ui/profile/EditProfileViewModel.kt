package com.example.habittrackerapp.ui.profile

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.habittrackerapp.data.repository.AuthRepository
import com.example.habittrackerapp.model.Profile
import kotlinx.coroutines.launch

class EditProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AuthRepository(application.applicationContext)

    private val _profile = MutableLiveData<Profile?>()
    val profile: LiveData<Profile?> get() = _profile

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _isSaved = MutableLiveData(false)
    val isSaved: LiveData<Boolean> get() = _isSaved

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> get() = _errorMessage

    fun loadProfile() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val resp = repository.getProfile()
                if (resp.isSuccessful) {
                    _profile.value = resp.body()
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun saveProfile(username: String, description: String?, imageUri: Uri?) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val updateResp = repository.updateProfile(username, description)
                if (!updateResp.isSuccessful) {
                    _errorMessage.value = "Hiba a profil mentése során: ${updateResp.code()}"
                    return@launch
                }

                if (imageUri != null) {
                    val uploadResp = repository.uploadProfileImage(imageUri)
                    if (!uploadResp.isSuccessful) {
                        _errorMessage.value = "Hiba a kép feltöltése során: ${uploadResp.code()}"
                        return@launch
                    }
                }

                _isSaved.value = true
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Hálózati hiba."
            } finally {
                _isLoading.value = false
            }
        }
    }
}
