package com.undip.siapschedule.data.model

import com.google.gson.annotations.SerializedName

// Request Models
data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
    @SerializedName("rememberMe") val rememberMe: Boolean = false
)

data class RegisterRequest(
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

// Response Models
data class AuthResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String?,
    @SerializedName("token") val token: String?,
    @SerializedName("user") val user: UserData?,
    @SerializedName("error") val error: String?
)

data class UserData(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("nim") val nim: String?,
    @SerializedName("jurusan") val jurusan: String?,
    @SerializedName("fakultas") val fakultas: String?,
    @SerializedName("angkatan") val angkatan: String?,
    @SerializedName("profileImage") val profileImage: String?,
    @SerializedName("isEmailVerified") val isEmailVerified: Boolean?
)

data class UserResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("user") val user: UserData?,
    @SerializedName("error") val error: String?
)

data class ApiResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String?,
    @SerializedName("error") val error: String?
)

data class UpdateProfileRequest(
    @SerializedName("name") val name: String?,
    @SerializedName("nim") val nim: String?,
    @SerializedName("jurusan") val jurusan: String?,
    @SerializedName("fakultas") val fakultas: String?,
    @SerializedName("angkatan") val angkatan: String?
)
