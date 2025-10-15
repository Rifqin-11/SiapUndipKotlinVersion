package com.undip.siapschedule.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey
    @SerializedName(value = "id", alternate = ["_id"])  // ✅ Handle both "id" and "_id" from API
    val id: String,

    @SerializedName("userId")
    val userId: String = "",  // ✅ Default value untuk backward compatibility

    @SerializedName("title")
    val title: String,

    @SerializedName("description")
    val description: String? = null,

    @SerializedName("subjectId")
    val subjectId: String? = null,

    @SerializedName("dueDate")
    val dueDate: String,

    @SerializedName("priority")
    val priority: String, // "low", "medium", "high"

    @SerializedName("status")
    val status: String, // "pending", "in-progress", "completed"

    @SerializedName("category")
    val category: String,

    @SerializedName("createdAt")
    val createdAt: String? = null,

    @SerializedName("updatedAt")
    val updatedAt: String? = null,

    // Local-only fields
    val isSynced: Boolean = false,
    val lastSyncedAt: Long = 0L
)

// Response wrapper
data class TasksResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("data")  // ✅ UBAH dari "tasks" ke "data" sesuai API Next.js
    val tasks: List<TaskEntity>,

    @SerializedName("error")
    val error: String? = null
)

// Single task response
data class TaskResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("data")
    val task: TaskEntity,

    @SerializedName("error")
    val error: String? = null
)

// Create/Update request
data class TaskRequest(
    @SerializedName("title")
    val title: String,

    @SerializedName("description")
    val description: String? = null,

    @SerializedName("subjectId")
    val subjectId: String? = null,

    @SerializedName("dueDate")
    val dueDate: String,

    @SerializedName("priority")
    val priority: String,

    @SerializedName("status")
    val status: String = "pending",

    @SerializedName("category")
    val category: String
)

// Priority enum
enum class TaskPriority {
    LOW, MEDIUM, HIGH;

    fun toApiString(): String = name.lowercase()

    companion object {
        fun fromApiString(value: String): TaskPriority {
            return when (value.lowercase()) {
                "low" -> LOW
                "medium" -> MEDIUM
                "high" -> HIGH
                else -> MEDIUM
            }
        }
    }
}

// Status enum
enum class TaskStatus {
    PENDING, IN_PROGRESS, COMPLETED;

    fun toApiString(): String = when (this) {
        PENDING -> "pending"
        IN_PROGRESS -> "in-progress"
        COMPLETED -> "completed"
    }

    companion object {
        fun fromApiString(value: String): TaskStatus {
            return when (value.lowercase()) {
                "pending" -> PENDING
                "in-progress", "in_progress" -> IN_PROGRESS
                "completed" -> COMPLETED
                else -> PENDING
            }
        }
    }
}
