package com.piedpiper.features.database

import com.piedpiper.common.SimpleResponse
import io.ktor.http.*
import io.ktor.server.routing.*
import io.ktor.server.response.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.encodeToJsonElement
import org.bson.Document
import org.koin.core.qualifier.Qualifier
import org.koin.core.parameter.ParametersDefinition
import org.koin.core.context.GlobalContext
import org.litote.kmongo.coroutine.CoroutineDatabase
import org.reactivestreams.Publisher

inline fun <reified T : Any> Route.inject(
    qualifier: Qualifier? = null,
    noinline parameters: ParametersDefinition? = null
) =
    lazy {
        GlobalContext.getKoinApplicationOrNull()?.koin?.get<T>(qualifier, parameters)
            ?: error("Koin not initialized")
    }

fun Route.databaseRoute() {
    val database by inject<CoroutineDatabase>()
    get("/test/db-connection") {
        try {
            //database.runCommand(Document.parse("{ ping: 1 }"))
            val dbName = database.name
            val collections = database.listCollectionNames().toList()

            call.respond(
                HttpStatusCode.OK,
                SimpleResponse(
                    status = 200,
                    message = "Successfully connected to MongoDB. DB: $dbName",
                    data = Json.encodeToJsonElement(collections)
                )
            )
        } catch (e: Exception) {
            e.printStackTrace()
            call.respond(
                HttpStatusCode.InternalServerError,
                SimpleResponse(
                    status = 300,
                    message = "DB connection failed: ${e.message}",
                    data = null
                )
            )
        }
    }
}