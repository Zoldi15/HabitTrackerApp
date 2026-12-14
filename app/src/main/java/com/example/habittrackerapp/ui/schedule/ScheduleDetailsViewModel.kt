package com.example.habittrackerapp.ui.schedule

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.habittrackerapp.data.repository.ScheduleRepository
import com.example.habittrackerapp.model.CreateProgressRequest
import com.example.habittrackerapp.model.ScheduleResponse
import kotlinx.coroutines.launch

class ScheduleDetailsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ScheduleRepository(application.applicationContext)

    private val _schedule = MutableLiveData<ScheduleResponse?>()
    val schedule: LiveData<ScheduleResponse?> get() = _schedule

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> get() = _errorMessage

    private val _isDeleted = MutableLiveData(false)
    val isDeleted: LiveData<Boolean> get() = _isDeleted

    fun loadSchedule(id: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val data = repository.getScheduleById(id)
                _schedule.value = data
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Nem sikerült betölteni az időbeosztást."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteSchedule(id: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                repository.deleteSchedule(id)
                _isDeleted.value = true
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Nem sikerült törölni az időbeosztást."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addProgress(scheduleId: Long, date: String, loggedTime: Double?, notes: String?, isCompleted: Boolean) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                repository.addProgress(
                    CreateProgressRequest(
                        scheduleId = scheduleId,
                        date = date,
                        loggedTime = loggedTime,
                        notes = notes,
                        isCompleted = isCompleted
                    )
                )
                loadSchedule(scheduleId)
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Nem sikerült rögzíteni a haladást."
            } finally {
                _isLoading.value = false
            }
        }
    }
}
