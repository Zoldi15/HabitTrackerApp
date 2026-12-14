package com.example.habittrackerapp.data.repository

import android.content.Context
import com.example.habittrackerapp.model.CreateRecurringScheduleRequest
import com.example.habittrackerapp.model.ScheduleResponse
import com.example.habittrackerapp.network.RetrofitClient

class ScheduleRepository(context: Context) {

    private val api = RetrofitClient.getScheduleApiService(
        context.applicationContext
    )

    /**
     * Egy adott nap időbeosztásainak lekérése.
     * A dátum formátuma: YYYY-MM-DD
     */
    suspend fun getScheduleByDay(day: String): List<ScheduleResponse> {
        return api.getScheduleByDay(day)
    }

    /**
     * Ismétlődő időbeosztás létrehozása.
     */
    suspend fun createRecurringSchedule(
        request: CreateRecurringScheduleRequest
    ): List<ScheduleResponse> {

        val response = api.createRecurringSchedule(request)

        if (!response.isSuccessful) {
            val error = response.errorBody()?.string()

            throw Exception(
                error ?: "Nem sikerült létrehozni az időbeosztást. HTTP: ${response.code()}"
            )
        }

        return response.body()
            ?: throw Exception("A szerver üres választ küldött.")
    }

    suspend fun getScheduleById(id: Long): ScheduleResponse {
        val response = api.getScheduleById(id)
        if (!response.isSuccessful) {
            throw Exception("Failed to get schedule ($id): ${response.code()}")
        }
        return response.body() ?: throw Exception("Empty schedule response")
    }

    suspend fun updateSchedule(id: Long, request: com.example.habittrackerapp.model.UpdateScheduleRequest): ScheduleResponse {
        val response = api.updateSchedule(id, request)
        if (!response.isSuccessful) {
            throw Exception("Failed to update schedule ($id): ${response.code()}")
        }
        return response.body() ?: throw Exception("Empty schedule response")
    }

    suspend fun deleteSchedule(id: Long) {
        val response = api.deleteSchedule(id)
        if (!response.isSuccessful) {
            throw Exception("Failed to delete schedule ($id): ${response.code()}")
        }
    }

    suspend fun addProgress(request: com.example.habittrackerapp.model.CreateProgressRequest): com.example.habittrackerapp.model.ProgressResponseDto {
        val response = api.addProgress(request)
        if (!response.isSuccessful) {
            throw Exception("Failed to add progress: ${response.code()}")
        }
        return response.body() ?: throw Exception("Empty progress response")
    }
}