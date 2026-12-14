package com.example.habittrackerapp.network

import com.example.habittrackerapp.model.CreateProgressRequest
import com.example.habittrackerapp.model.CreateRecurringScheduleRequest
import com.example.habittrackerapp.model.ProgressResponseDto
import com.example.habittrackerapp.model.ScheduleResponse
import com.example.habittrackerapp.model.UpdateScheduleRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ScheduleApiService {

    @GET("schedule/day")
    suspend fun getScheduleByDay(
        @Query("date") day: String
    ): List<ScheduleResponse>

    @POST("schedule/recurring")
    suspend fun createRecurringSchedule(
        @Body request: CreateRecurringScheduleRequest
    ): Response<List<ScheduleResponse>>

    @GET("schedule/{id}")
    suspend fun getScheduleById(
        @Path("id") id: Long
    ): Response<ScheduleResponse>

    @PATCH("schedule/{id}")
    suspend fun updateSchedule(
        @Path("id") id: Long,
        @Body request: UpdateScheduleRequest
    ): Response<ScheduleResponse>

    @DELETE("schedule/{id}")
    suspend fun deleteSchedule(
        @Path("id") id: Long
    ): Response<Unit>

    @POST("progress")
    suspend fun addProgress(
        @Body request: CreateProgressRequest
    ): Response<ProgressResponseDto>
}