package com.kyalo.schoolmanagamentapp.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SchoolEvent(
    val id: String? = null,
    val title: String? = "",
    val date: String? = "",
    val location: String? = "",
    val description: String? = "",
    @SerialName("image_url")
    val imageUrl: String? = null,
    @SerialName("created_at")
    val createdAt: String? = null
)
