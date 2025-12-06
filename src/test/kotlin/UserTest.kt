package com.piedpiper

import com.piedpiper.common.requests.AuthRequests
import com.piedpiper.common.requests.SignInRequests
import com.piedpiper.common.responses.DeleteUserRespond
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.testing.*
import junit.framework.TestCase.assertEquals
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Test
import org.junit.jupiter.api.assertNotNull
import kotlin.test.assertTrue
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.config.*

class UserTest {

    @Test
    fun signUpTest() = testApplication {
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
        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }
        val response = client.post("/piedpiper/api/v1/user/sign-up"){
            contentType(ContentType.Application.Json)
            setBody(
                AuthRequests(
                    username = "test",
                    password = "testtest",
                    email = "test@test.com",
                    fullName = "test",
                )
            )
        }
        assertEquals(HttpStatusCode.OK, response.status)
        val json = Json.parseToJsonElement(response.bodyAsText()) as JsonObject
        assertEquals(200, json["status"]?.jsonPrimitive?.content?.toInt())
        assertNotNull(json["message"]?.jsonPrimitive?.content)
        assertTrue(json["data"] != null)
        println("Message: ${json["message"]}")
        println("Data: ${json["data"]}")
    }

    @Test
    fun signInTest() = testApplication {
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
        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }
        val response = client.post("/piedpiper/api/v1/user/sign-in"){
            contentType(ContentType.Application.Json)
            setBody(
                SignInRequests(
                    username = "test",
                    password = "testtest",
                )
            )
        }
        assertEquals(HttpStatusCode.OK, response.status)
        val json = Json.parseToJsonElement(response.bodyAsText()) as JsonObject
        assertEquals(200, json["status"]?.jsonPrimitive?.content?.toInt())
        assertNotNull(json["message"]?.jsonPrimitive?.content)
        assertTrue(json["data"] != null)
        println("Message: ${json["message"]}")
        println("Data: ${json["data"]}")
    }

    @Test
    fun updateUserTest() = testApplication {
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
        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }
        val response = client.post("/piedpiper/api/v1/user/update"){
            contentType(ContentType.Application.Json)
            setBody(
                AuthRequests(
                    username = "test",
                    password = "testtest",
                    email = "test@test.com",
                    fullName = "test",
                )
            )
        }
        assertEquals(HttpStatusCode.OK, response.status)
        val json = Json.parseToJsonElement(response.bodyAsText()) as JsonObject
        assertEquals(200, json["status"]?.jsonPrimitive?.content?.toInt())
        assertNotNull(json["message"]?.jsonPrimitive?.content)
        assertTrue(json["data"] != null)
        println("Message: ${json["message"]}")
        println("Data: ${json["data"]}")
    }

    @Test
    fun deleteUserTest() = testApplication {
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
        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }
        val response = client.post("/piedpiper/api/v1/user/delete"){
            contentType(ContentType.Application.Json)
            setBody(
                DeleteUserRespond(
                    username = "test",
                )
            )
        }
        assertEquals(HttpStatusCode.OK, response.status)
        val json = Json.parseToJsonElement(response.bodyAsText()) as JsonObject
        assertEquals(200, json["status"]?.jsonPrimitive?.content?.toInt())
        assertNotNull(json["message"]?.jsonPrimitive?.content)
        assertTrue(json["data"] != null)
        println("Message: ${json["message"]}")
        println("Data: ${json["data"]}")
    }

}