package com.example.habittrackerapp.ui.habit

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.habittrackerapp.data.repository.HabitRepository
import com.example.habittrackerapp.model.CreateHabitRequest
import com.example.habittrackerapp.model.HabitCategory
import com.example.habittrackerapp.model.HabitResponse
import kotlinx.coroutines.launch

class AddHabitViewModel(
    private val repository: HabitRepository
) : ViewModel() {

    private val _categories = MutableLiveData<List<HabitCategory>>()
    val categories: LiveData<List<HabitCategory>> = _categories

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _createdHabit = MutableLiveData<HabitResponse?>()
    val createdHabit: LiveData<HabitResponse?> = _createdHabit

    fun loadCategories() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                _categories.value = repository.getCategories()
            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "Nem sikerült betölteni a kategóriákat."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun createHabit(request: CreateHabitRequest) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                _createdHabit.value = repository.createHabit(request)
            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "Nem sikerült létrehozni a szokást."
            } finally {
                _isLoading.value = false
            }
        }
    }
}
