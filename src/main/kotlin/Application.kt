package com.piedpiper

import com.piedpiper.plugins.*
import io.ktor.server.application.*
import org.koin.ktor.ext.get
import org.litote.kmongo.coroutine.CoroutineDatabase

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {
    configureFrameworks()
    configureSerialization()
    configureSecurity()
    configRouting()
    configureLogging()

    val database = get<CoroutineDatabase>()
}
