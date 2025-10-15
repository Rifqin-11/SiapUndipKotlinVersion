package com.undip.siapschedule.data.remote

import com.undip.siapschedule.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // Authentication
    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @GET("api/auth/me")
    suspend fun getCurrentUser(): Response<UserResponse>

    @POST("api/auth/logout")
    suspend fun logout(): Response<ApiResponse>

    // User Profile
    @PUT("api/user/profile")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): Response<UserResponse>

    @Multipart
    @POST("api/user/profile-image")
    suspend fun uploadProfileImage(@Part("image") image: okhttp3.MultipartBody.Part): Response<UserResponse>

    // Subjects
    @GET("api/subjects")
    suspend fun getSubjects(): Response<SubjectsResponse>

    @GET("api/subjects/{id}")
    suspend fun getSubject(@Path("id") id: String): Response<SubjectResponse>

    @POST("api/subjects")
    suspend fun createSubject(@Body request: SubjectRequest): Response<SubjectResponse>

    @PUT("api/subjects/{id}")
    suspend fun updateSubject(
        @Path("id") id: String,
        @Body request: SubjectRequest
    ): Response<SubjectResponse>

    @DELETE("api/subjects/{id}")
    suspend fun deleteSubject(@Path("id") id: String): Response<ApiResponse>

    // Tasks
    @GET("api/tasks")
    suspend fun getTasks(@Query("status") status: String? = null): Response<TasksResponse>

    @GET("api/tasks/{id}")
    suspend fun getTask(@Path("id") id: String): Response<TaskResponse>

    @POST("api/tasks")
    suspend fun createTask(@Body request: TaskRequest): Response<TaskResponse>

    @PUT("api/tasks/{id}")
    suspend fun updateTask(
        @Path("id") id: String,
        @Body request: TaskRequest
    ): Response<TaskResponse>

    @DELETE("api/tasks/{id}")
    suspend fun deleteTask(@Path("id") id: String): Response<ApiResponse>

    // Schedule
    @GET("api/schedule")
    suspend fun getSchedule(
        @Query("day") day: String? = null,
        @Query("week") week: String? = null
    ): Response<SubjectsResponse>

    @GET("api/schedule/today")
    suspend fun getTodaySchedule(): Response<SubjectsResponse>

    // Attendance
    @POST("api/init-attendance")
    suspend fun initAttendance(@Body request: InitAttendanceRequest): Response<AttendanceResponse>

    @POST("api/attendance-status")
    suspend fun checkAttendanceStatus(@Body request: AttendanceStatusRequest): Response<AttendanceStatusResponse>

    @GET("api/attendance-history")
    suspend fun getAttendanceHistory(): Response<AttendanceHistoryResponse>

    // Settings
    @GET("api/settings")
    suspend fun getSettings(): Response<SettingsResponse>

    @PUT("api/settings")
    suspend fun updateSettings(@Body request: SettingsRequest): Response<SettingsResponse>
}

// Additional response models
data class ApiResponse(
    @com.google.gson.annotations.SerializedName("success")
    val success: Boolean,

    @com.google.gson.annotations.SerializedName("message")
    val message: String? = null
)

data class SubjectResponse(
    @com.google.gson.annotations.SerializedName("success")
    val success: Boolean,

    @com.google.gson.annotations.SerializedName("subject")
    val subject: SubjectEntity? = null,

    @com.google.gson.annotations.SerializedName("message")
    val message: String? = null
)

data class TaskResponse(
    @com.google.gson.annotations.SerializedName("success")
    val success: Boolean,

    @com.google.gson.annotations.SerializedName("task")
    val task: TaskEntity? = null,

    @com.google.gson.annotations.SerializedName("message")
    val message: String? = null
)

data class InitAttendanceRequest(
    @com.google.gson.annotations.SerializedName("subjectId")
    val subjectId: String,

    @com.google.gson.annotations.SerializedName("qrData")
    val qrData: String? = null
)

data class AttendanceStatusRequest(
    @com.google.gson.annotations.SerializedName("subjectId")
    val subjectId: String
)

data class AttendanceResponse(
    @com.google.gson.annotations.SerializedName("success")
    val success: Boolean,

    @com.google.gson.annotations.SerializedName("message")
    val message: String? = null,

    @com.google.gson.annotations.SerializedName("qrCode")
    val qrCode: String? = null
)

data class AttendanceStatusResponse(
    @com.google.gson.annotations.SerializedName("success")
    val success: Boolean,

    @com.google.gson.annotations.SerializedName("hasAttended")
    val hasAttended: Boolean,

    @com.google.gson.annotations.SerializedName("attendanceTime")
    val attendanceTime: String? = null
)

data class AttendanceHistoryResponse(
    @com.google.gson.annotations.SerializedName("success")
    val success: Boolean,

    @com.google.gson.annotations.SerializedName("history")
    val history: List<AttendanceRecord>
)

data class AttendanceRecord(
    @com.google.gson.annotations.SerializedName("_id")
    val id: String,

    @com.google.gson.annotations.SerializedName("subjectId")
    val subjectId: String,

    @com.google.gson.annotations.SerializedName("subjectName")
    val subjectName: String,

    @com.google.gson.annotations.SerializedName("attendanceTime")
    val attendanceTime: String,

    @com.google.gson.annotations.SerializedName("status")
    val status: String
)

data class SettingsRequest(
    @com.google.gson.annotations.SerializedName("notifications")
    val notifications: Boolean? = null,

    @com.google.gson.annotations.SerializedName("theme")
    val theme: String? = null
)

data class SettingsResponse(
    @com.google.gson.annotations.SerializedName("success")
    val success: Boolean,

    @com.google.gson.annotations.SerializedName("settings")
    val settings: Settings? = null
)

data class Settings(
    @com.google.gson.annotations.SerializedName("notifications")
    val notifications: Boolean = true,

    @com.google.gson.annotations.SerializedName("theme")
    val theme: String = "system"
)
