package com.piedpiper.features.security.di

import JwtTokenService
import org.koin.core.module.dsl.singleOf
import com.piedpiper.features.security.features.hashing.repository.HashingRepository
import com.piedpiper.features.security.features.hashing.services.SHA256HashingService
import com.piedpiper.features.security.features.token.models.TokenConfig
import com.piedpiper.features.security.features.token.repository.TokenRepository
import org.koin.dsl.module
import org.jetbrains.exposed.sql.Database

fun securityModule(tokenConfig: TokenConfig) = module {
    singleOf<HashingRepository>(::SHA256HashingService)
    single<TokenRepository>{
        JwtTokenService(
            database = get()
        )
    }
    single<TokenConfig>{tokenConfig}
}