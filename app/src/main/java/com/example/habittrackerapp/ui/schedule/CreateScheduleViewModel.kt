package com.example.habittrackerapp.ui.schedule

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.habittrackerapp.data.repository.HabitRepository
import com.example.habittrackerapp.data.repository.ScheduleRepository
import com.example.habittrackerapp.model.CreateRecurringScheduleRequest
import com.example.habittrackerapp.model.HabitResponse
import com.example.habittrackerapp.model.ScheduleResponse
import kotlinx.coroutines.launch

class CreateScheduleViewModel(
    private val habitRepository: HabitRepository,
    private val scheduleRepository: ScheduleRepository
) : ViewModel() {

    private val _habits = MutableLiveData<List<HabitResponse>>()
    val habits: LiveData<List<HabitResponse>> = _habits

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _createdSchedule = MutableLiveData<ScheduleResponse?>()
    val createdSchedule: LiveData<ScheduleResponse?> = _createdSchedule

    fun loadHabits() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                _habits.value = habitRepository.getHabits()
            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "Nem sikerült betölteni a szokásokat."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun createSchedule(request: CreateRecurringScheduleRequest) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val schedules = scheduleRepository.createRecurringSchedule(request)
                _createdSchedule.value = schedules.firstOrNull()
            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "Nem sikerült létrehozni az időbeosztást."
            } finally {
                _isLoading.value = false
            }
        }
    }
}