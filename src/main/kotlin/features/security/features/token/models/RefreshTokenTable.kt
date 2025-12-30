package com.piedpiper.features.security.features.token.models

import org.jetbrains.exposed.sql.Table

object RefreshTokens : Table("refresh_tokens") {
    val id = varchar("id", 64)
    val refreshToken = varchar("refresh_token", 512)
    val userID = varchar("user_id", 64)

    override val primaryKey = PrimaryKey(id)
}


