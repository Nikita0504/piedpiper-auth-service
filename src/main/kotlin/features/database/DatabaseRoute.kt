package com.piedpiper.features.database

import com.piedpiper.common.SimpleResponse
import io.ktor.http.*
import io.ktor.server.routing.*
import io.ktor.server.response.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.encodeToJsonElement
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.transactions.transaction
import org.koin.core.qualifier.Qualifier
import org.koin.core.parameter.ParametersDefinition
import org.koin.core.context.GlobalContext

inline fun <reified T : Any> Route.inject(
    qualifier: Qualifier? = null,
    noinline parameters: ParametersDefinition? = null
) =
    lazy {
        GlobalContext.getKoinApplicationOrNull()?.koin?.get<T>(qualifier, parameters)
            ?: error("Koin not initialized")
    }

fun Route.databaseRoute() {
    val database by inject<Database>()
    get("/test/db-connection") {
        try {
            val dbName = transaction(database) {
                var name = ""
                exec("SELECT current_database()") { rs ->
                    if (rs.next()) {
                        name = rs.getString(1)
                    }
                }
                name
            }

            call.respond(
                HttpStatusCode.OK,
                SimpleResponse(
                    status = 200,
                    message = "Successfully connected to PostgreSQL. DB: $dbName",
                    data = Json.encodeToJsonElement(dbName)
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