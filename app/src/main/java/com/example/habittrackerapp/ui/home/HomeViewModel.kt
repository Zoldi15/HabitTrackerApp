package com.example.habittrackerapp.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.habittrackerapp.data.repository.ScheduleRepository
import com.example.habittrackerapp.model.CreateProgressRequest
import com.example.habittrackerapp.model.ScheduleResponse
import com.example.habittrackerapp.model.UpdateScheduleRequest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HomeViewModel(
    private val repository: ScheduleRepository
) : ViewModel() {

    private val _schedules =
        MutableLiveData<List<ScheduleResponse>>(emptyList())

    val schedules: LiveData<List<ScheduleResponse>>
        get() = _schedules

    private val _isLoading = MutableLiveData(false)

    val isLoading: LiveData<Boolean>
        get() = _isLoading

    private val _errorMessage = MutableLiveData<String?>(null)

    val errorMessage: LiveData<String?>
        get() = _errorMessage

    /**
     * Lekéri az adott nap időbeosztásait.
     * A dátum formátuma: YYYY-MM-DD
     */
    fun getScheduleByDay(day: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val result = repository.getScheduleByDay(day)
                _schedules.value = result

            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "Nem sikerült betölteni az időbeosztásokat."
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Időbeosztás megjelölése teljesítettként.
     */
    fun markScheduleCompleted(scheduleId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

            try {
                try {
                    repository.updateSchedule(
                        scheduleId,
                        UpdateScheduleRequest(status = "Completed")
                    )
                } catch (_: Exception) {
                    repository.addProgress(
                        CreateProgressRequest(
                            scheduleId = scheduleId,
                            date = today,
                            loggedTime = 1.0,
                            isCompleted = true
                        )
                    )
                }
                val result = repository.getScheduleByDay(today)
                _schedules.value = result
            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "Nem sikerült teljesítettként megjelölni az időbeosztást."
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Hibaüzenet törlése.
     */
    fun clearError() {
        _errorMessage.value = null
    }
}