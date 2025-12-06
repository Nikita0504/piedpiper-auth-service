package com.piedpiper

import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.config.*
import io.ktor.server.testing.*
import junit.framework.TestCase.assertEquals
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Test
import org.junit.jupiter.api.assertNotNull
import kotlin.test.assertTrue

class DataBaseTest {    

    @Test
    fun testConnection() = testApplication {

        environment {
            config = MapApplicationConfig(
                "jwt.issuer" to "http://0.0.0.0:8080",
                "domain" to "http://0.0.0.0:8080",
                "jwt.audience" to "users",
                "jwt.realm" to "ktor sample app",
            )
        }

        application {
            module()
        }

        val response = client.get("/piedpiper/api/v1/test/db-connection")

        assertEquals(HttpStatusCode.OK, response.status)

        val json = Json.parseToJsonElement(response.bodyAsText()) as JsonObject

        assertEquals(200, json["status"]?.jsonPrimitive?.content?.toInt())
        assertNotNull(json["message"]?.jsonPrimitive?.content)
        assertTrue(json["data"] != null)

        println("Message: ${json["message"]}")
        println("Data: ${json["data"]}")
    }
}