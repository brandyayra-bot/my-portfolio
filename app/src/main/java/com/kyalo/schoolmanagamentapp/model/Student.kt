package com.kyalo.schoolmanagamentapp.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Student(
    val id: String? = null,
    val name: String,
    val grade: String,
    @SerialName("roll_number")
    val rollNumber: String,
    @SerialName("parent_contact")
    val parentContact: String,
    @SerialName("photo_url")
    val photoUrl: String? = null, // Added for student profile pictures
    @SerialName("created_at")
    val createdAt: String? = null
)
