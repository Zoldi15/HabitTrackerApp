package com.example.habittrackerapp.ui.schedule

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.habittrackerapp.data.repository.ScheduleRepository
import com.example.habittrackerapp.model.ScheduleResponse
import com.example.habittrackerapp.model.UpdateScheduleRequest
import kotlinx.coroutines.launch

class EditScheduleViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ScheduleRepository(application.applicationContext)

    private val _schedule = MutableLiveData<ScheduleResponse?>()
    val schedule: LiveData<ScheduleResponse?> get() = _schedule

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _isUpdated = MutableLiveData(false)
    val isUpdated: LiveData<Boolean> get() = _isUpdated

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> get() = _errorMessage

    fun loadSchedule(id: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _schedule.value = repository.getScheduleById(id)
            } catch (e: Exception) {
                _errorMessage.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateSchedule(id: Long, status: String?, durationMinutes: Int?, notes: String?) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val req = UpdateScheduleRequest(
                    status = status,
                    durationMinutes = durationMinutes,
                    notes = notes
                )
                repository.updateSchedule(id, req)
                _isUpdated.value = true
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Hiba a mentés során."
            } finally {
                _isLoading.value = false
            }
        }
    }
}
