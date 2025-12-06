package com.piedpiper.common.responses

import kotlinx.serialization.Serializable

@Serializable
data class DeleteUserRespond (
    val username: String
)