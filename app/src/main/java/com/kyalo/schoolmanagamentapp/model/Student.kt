package com.kyalo.schoolmanagamentapp.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Student(
    val id: String? = null,
    val name: String? = "Unknown Student",
    val grade: String? = "N/A",
    @SerialName("roll_number")
    val rollNumber: String? = "000",
    @SerialName("parent_contact")
    val parentContact: String? = "N/A",
    @SerialName("photo_url")
    val photoUrl: String? = null,
    @SerialName("created_at")
    val createdAt: String? = null
)
