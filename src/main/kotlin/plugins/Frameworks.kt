package com.piedpiper.plugins

import com.piedpiper.common.Parameters
import com.piedpiper.features.database.di.dataBaseModule
import com.piedpiper.features.security.di.securityModule
import com.piedpiper.features.security.features.token.models.TokenConfig
import com.piedpiper.features.user.di.userModule
import io.ktor.server.application.*
import org.koin.ktor.plugin.Koin
import org.koin.logger.slf4jLogger
import org.koin.dsl.module
import org.koin.core.qualifier.named


fun Application.configureFrameworks() {
    install(Koin) {
        slf4jLogger()
        val tokenConfig = TokenConfig(
            issuer = environment.config.property("jwt.issuer").getString(),
            audience = environment.config.property("jwt.audience").getString(),
            expiresIn = 1000L * 60L * 60L * 24L,
            secret = Parameters().JWT_SECRET,
            refreshExpiresIn = 1000L * 60L * 60L * 60 * 24L,
        )

        val userConfigModule = module {
            single(named("userServiceBaseUrl")) { environment.config.property("user.service.baseUrl").getString() }
        }

        modules(
            listOf(
                dataBaseModule,
                userConfigModule,
                userModule,
                securityModule(tokenConfig)
            )
        )
    }
}
