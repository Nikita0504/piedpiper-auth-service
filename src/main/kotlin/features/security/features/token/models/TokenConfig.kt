package com.piedpiper.features.security.features.token.models

data class TokenConfig(
    val issuer: String,
    val audience: String,
    val expiresIn: Long,
    val secret: String,
    val refreshExpiresIn: Long,
)
