package com.example.habittrackerapp.network

import com.example.habittrackerapp.model.CreateHabitRequest
import com.example.habittrackerapp.model.HabitCategory
import com.example.habittrackerapp.model.HabitResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface HabitApiService {

    @GET("habit/categories")
    suspend fun getCategories(): List<HabitCategory>

    @GET("habit")
    suspend fun getHabits(): List<HabitResponse>

    @GET("habit/user/{userId}")
    suspend fun getHabitsByUserId(@Path("userId") userId: Long): List<HabitResponse>

    @POST("habit")
    suspend fun createHabit(
        @Body request: CreateHabitRequest
    ): Response<HabitResponse>
}
