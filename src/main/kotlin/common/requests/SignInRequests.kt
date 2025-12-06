package com.piedpiper.common.requests

import kotlinx.serialization.Serializable

@Serializable
data class SignInRequests (
    val username: String,
    val password: String,
)