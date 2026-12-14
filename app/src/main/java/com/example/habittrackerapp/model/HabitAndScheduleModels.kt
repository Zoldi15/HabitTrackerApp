package com.example.habittrackerapp.model

import com.google.gson.annotations.SerializedName

data class HabitCategory(
    val id: Long,
    val name: String,
    val iconUrl: String? = null
)

data class HabitResponse(
    val id: Long,
    val name: String,
    val description: String? = null,
    val category: HabitCategory? = null,
    val goal: String,
    @SerializedName("created_at")
    val createdAt: String? = null,
    @SerializedName("updated_at")
    val updatedAt: String? = null
)

data class CreateHabitRequest(
    val name: String,
    val description: String? = null,
    val categoryId: Long,
    val goal: String
)

data class ScheduleResponse(
    val id: Long,

    @SerializedName("start_time")
    val startTime: String? = null,

    @SerializedName("end_time")
    val endTime: String? = null,

    val status: String? = null,
    val date: String? = null,

    @SerializedName("is_custom")
    val isCustom: Boolean = false,

    @SerializedName("created_at")
    val createdAt: String? = null,

    @SerializedName("updated_at")
    val updatedAt: String? = null,

    val type: String? = null,

    @SerializedName("duration_minutes")
    val durationMinutes: Int? = null,

    val notes: String? = null,

    val participants: List<ParticipantDto> = emptyList(),

    val habit: HabitResponse? = null,

    val progress: List<ProgressResponseDto> = emptyList(),

    @SerializedName("is_participant_only")
    val isParticipantOnly: Boolean = false
)

data class CreateRecurringScheduleRequest(
    val habitId: Long,

    @SerializedName("start_time")
    val startTime: String,

    @SerializedName("end_time")
    val endTime: String,

    @SerializedName("duration_minutes")
    val durationMinutes: Int,

    val repeatPattern: String,

    val repeatDays: Int,

    @SerializedName("is_custom")
    val isCustom: Boolean = true,

    val participantIds: List<Long> = emptyList(),

    val notes: String? = null
)

data class ProgressResponseDto(
    val id: Long,
    val userId: Long,
    val progressValue: Double,
    val updatedAt: String? = null
)

data class ParticipantDto(
    val id: Long,
    val name: String,
    val email: String,
    val profileImage: String? = null
)

data class CreateProgressRequest(
    val scheduleId: Long,
    val date: String,
    @SerializedName("logged_time")
    val loggedTime: Double? = null,
    val notes: String? = null,
    @SerializedName("is_completed")
    val isCompleted: Boolean? = null
)

data class UpdateScheduleRequest(
    @SerializedName("start_time")
    val startTime: String? = null,
    @SerializedName("end_time")
    val endTime: String? = null,
    @SerializedName("duration_minutes")
    val durationMinutes: Int? = null,
    val status: String? = null,
    val date: String? = null,
    @SerializedName("is_custom")
    val isCustom: Boolean? = null,
    val participantIds: List<Long>? = null,
    val notes: String? = null
)
