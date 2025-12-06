package com.piedpiper.features.security.features.token.models

import kotlinx.serialization.Serializable
import org.bson.codecs.pojo.annotations.BsonId
import org.bson.types.ObjectId

@Serializable
data class RefreshTokenBase(
    @BsonId
    val id: String = ObjectId().toString(),
    val refreshToken: String,
    val userID: String,
)
