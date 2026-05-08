package com.kyalo.schoolmanagamentapp.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserProfile(
    val id: String,
    @SerialName("full_name")
    val fullName: String,
    val email: String,
    val role: String,
    @SerialName("avatar_url")
    val avatarUrl: String? = null,
    val grade: String? = null,
    val subject: String? = null,
    @SerialName("created_at")
    val createdAt: String? = null
)
