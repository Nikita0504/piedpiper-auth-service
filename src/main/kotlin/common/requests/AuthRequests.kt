package com.piedpiper.common.requests

import com.piedpiper.features.user.data.models.UserRole
import kotlinx.serialization.Serializable

@Serializable
data class AuthRequests(
    val username: String = "",
    val password: String = "",
    val email: String = "",
    val fullName: String = "",
    val role: UserRole = UserRole.USER,
)
