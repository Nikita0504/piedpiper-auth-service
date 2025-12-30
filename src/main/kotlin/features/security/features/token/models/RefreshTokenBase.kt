package com.piedpiper.features.security.features.token.models

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class RefreshTokenBase(
    val id: String = UUID.randomUUID().toString(),
    val refreshToken: String,
    val userID: String,
)
