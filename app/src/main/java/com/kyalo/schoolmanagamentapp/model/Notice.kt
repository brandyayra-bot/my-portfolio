package com.kyalo.schoolmanagamentapp.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Notice(
    val id: Int? = null,
    val title: String,
    val content: String,
    val category: String, // e.g., "Academic", "Event", "Urgent"
    @SerialName("created_at")
    val createdAt: String? = null
)
