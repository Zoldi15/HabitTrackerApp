package com.example.habittrackerapp.data.repository

import android.content.Context
import com.example.habittrackerapp.model.CreateHabitRequest
import com.example.habittrackerapp.model.HabitCategory
import com.example.habittrackerapp.model.HabitResponse
import com.example.habittrackerapp.network.RetrofitClient

class HabitRepository(context: Context) {

    private val api = RetrofitClient.getHabitApiService(
        context.applicationContext
    )

    suspend fun getCategories(): List<HabitCategory> {
        return api.getCategories()
    }

    suspend fun getHabits(): List<HabitResponse> = api.getHabits()

    suspend fun getHabitsByUserId(userId: Long): List<HabitResponse> = api.getHabitsByUserId(userId)

    suspend fun createHabit(
        request: CreateHabitRequest
    ): HabitResponse {
        val response = api.createHabit(request)

        if (!response.isSuccessful) {
            val errorBody = response.errorBody()?.string()
            android.util.Log.e("HabitRepository", "createHabit error (${response.code()}): $errorBody")
            throw Exception(
                errorBody ?: "Failed to create habit (${response.code()})"
            )
        }

        return response.body()
            ?: throw Exception("Empty habit response")
    }
}
