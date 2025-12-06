package com.piedpiper.plugins

import com.piedpiper.features.database.databaseRoute
import com.piedpiper.features.security.authRoute
import io.ktor.server.application.*
import io.ktor.server.plugins.autohead.*
import io.ktor.server.routing.*

fun Application.configRouting() {
    install(AutoHeadResponse)

    routing {
        route("/PiedPiper/api/v1/user") {
            databaseRoute()
            authRoute()
        }
    }
}