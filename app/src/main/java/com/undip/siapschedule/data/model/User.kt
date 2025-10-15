package com.undip.siapschedule.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    @SerializedName("_id")
    val id: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("name")
    val name: String,

    @SerializedName("nim")
    val nim: String? = null,

    @SerializedName("major")
    val major: String? = null,

    @SerializedName("faculty")
    val faculty: String? = null,

    @SerializedName("semester")
    val semester: Int? = null,

    @SerializedName("profileImage")
    val profileImage: String? = null,

    @SerializedName("createdAt")
    val createdAt: String? = null,

    @SerializedName("updatedAt")
    val updatedAt: String? = null
)
