package com.piedpiper.features.security.features.token.repository

import com.piedpiper.common.SimpleResponse
import com.piedpiper.features.security.features.token.models.TokenClaim
import com.piedpiper.features.security.features.token.models.TokenConfig

interface TokenRepository {

    fun generateAccessToken(
        config: TokenConfig,
        vararg claims: TokenClaim
    ) : SimpleResponse

    fun generateRefreshToken(
        config: TokenConfig,
        vararg claims: TokenClaim
    ) : SimpleResponse

    suspend fun updateRefreshToken(
        refreshToken: String,
        userId: String,
    ): SimpleResponse

    suspend fun getDataByRefreshToken(
        refreshToken: String,
    ) : SimpleResponse

    fun validationAccessToken(
        accessToken: String,
        config: TokenConfig
    ): SimpleResponse

}