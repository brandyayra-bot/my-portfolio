package com.kyalo.schoolmanagamentapp.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Teacher(
    val id: String? = null,
    val name: String? = "Unknown Teacher",
    val email: String? = "",
    val subject: String? = "General",
    @SerialName("tsc_number")
    val tscNumber: String? = "N/A",
    val contact: String? = "",
    @SerialName("created_at")
    val createdAt: String? = null
)
