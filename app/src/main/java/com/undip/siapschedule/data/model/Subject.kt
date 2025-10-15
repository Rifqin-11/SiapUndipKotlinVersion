package com.undip.siapschedule.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.google.gson.annotations.SerializedName
import com.undip.siapschedule.data.local.Converters

@Entity(tableName = "subjects")
@TypeConverters(Converters::class)
data class SubjectEntity(
    @PrimaryKey
    @SerializedName(value = "id", alternate = ["_id"])  // ✅ Handle both "id" and "_id" from API
    val id: String,

    @SerializedName("userId")
    val userId: String = "",  // ✅ Default value untuk backward compatibility

    @SerializedName("name")
    val name: String,

    @SerializedName("day")
    val day: String,

    @SerializedName("specificDate")
    val specificDate: String? = null,

    @SerializedName("room")
    val room: String,

    @SerializedName("startTime")
    val startTime: String,

    @SerializedName("endTime")
    val endTime: String,

    @SerializedName("lecturer")
    val lecturer: List<String> = emptyList(),

    @SerializedName("meeting")
    val meeting: Int = 0,

    @SerializedName("startDate")
    val startDate: String? = null,

    @SerializedName("meetingDates")
    val meetingDates: List<String>? = null,

    @SerializedName("attendanceDates")
    val attendanceDates: List<String>? = null,

    @SerializedName("category")
    val category: String? = null,

    @SerializedName("createdAt")
    val createdAt: String? = null,

    @SerializedName("updatedAt")
    val updatedAt: String? = null,

    // Local-only fields
    val isSynced: Boolean = false,
    val lastSyncedAt: Long = 0L
)

// Response wrapper
data class SubjectsResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("data")  // ✅ UBAH dari "subjects" ke "data" sesuai API Next.js
    val subjects: List<SubjectEntity>,
    
    @SerializedName("error")
    val error: String? = null
)

data class SubjectResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("subject")
    val subject: SubjectEntity?,
    
    @SerializedName("error")
    val error: String? = null
)

// Create/Update request
data class SubjectRequest(
    @SerializedName("name")
    val name: String,

    @SerializedName("day")
    val day: String,

    @SerializedName("specificDate")
    val specificDate: String? = null,

    @SerializedName("room")
    val room: String,

    @SerializedName("startTime")
    val startTime: String,

    @SerializedName("endTime")
    val endTime: String,

    @SerializedName("lecturer")
    val lecturer: List<String>,

    @SerializedName("meeting")
    val meeting: Int = 0,

    @SerializedName("startDate")
    val startDate: String? = null,

    @SerializedName("category")
    val category: String? = null
)
