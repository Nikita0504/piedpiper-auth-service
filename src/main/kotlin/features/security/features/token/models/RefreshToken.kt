package com.piedpiper.features.security.features.token.models
import kotlinx.serialization.Serializable

@Serializable
data class RefreshToken (
    val refreshToken: String,
)