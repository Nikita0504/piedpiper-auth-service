package com.piedpiper

import com.piedpiper.plugins.*
import io.ktor.server.application.*

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {
    configureFrameworks()
    configureSerialization()
    configureSecurity()
    configRouting()
    configureLogging()
}
