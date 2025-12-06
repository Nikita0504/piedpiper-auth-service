package com.piedpiper.features.security

import com.piedpiper.common.SimpleResponse
import com.piedpiper.common.log
import com.piedpiper.common.requests.AuthRequests
import com.piedpiper.common.requests.SignInRequests
import com.piedpiper.common.responses.AuthResponse
import com.piedpiper.common.responses.DeleteUserRespond
import com.piedpiper.features.security.features.hashing.models.SaltedHash
import com.piedpiper.features.security.features.hashing.repository.HashingRepository
import com.piedpiper.features.security.features.token.models.TokenClaim
import com.piedpiper.features.security.features.token.models.TokenConfig
import com.piedpiper.features.security.features.token.repository.TokenRepository
import com.piedpiper.features.security.AuthRequestValidator
import com.piedpiper.features.security.features.token.models.AccessToken
import com.piedpiper.features.security.features.token.models.RefreshToken
import com.piedpiper.features.user.data.models.User
import com.piedpiper.features.user.data.repository.UserDataRepository
import io.ktor.server.response.*
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.routing.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.decodeFromJsonElement
import org.koin.ktor.ext.get
import org.litote.kmongo.json

fun Route.authRoute() {
    val userDataSource: UserDataRepository = get<UserDataRepository>()
    val hashingRepository: HashingRepository = get<HashingRepository>()
    val tokenRepository: TokenRepository = get<TokenRepository>()
    val tokenConfig: TokenConfig = get<TokenConfig>()

    post("/sign-up") {
        val request = call.receiveNullable<AuthRequests>() ?: kotlin.run {
            call.respond(
                HttpStatusCode.BadRequest,
                SimpleResponse(
                    status = HttpStatusCode.BadRequest.value, // 400
                    message = "Invalid data format"
                )
            )
            return@post
        }

        val isValid = AuthRequestValidator().validate(request)
        if (!isValid.isValid) {
            call.respond(
                HttpStatusCode.Conflict,
                SimpleResponse(
                    status = HttpStatusCode.Conflict.value, // 409
                    message = isValid.errorMessage ?: "Invalid data format"
                )
            )
            return@post
        }

        val saltedHash = hashingRepository.generateSaltedHash(request.password)
        val user = User(
            username = request.username,
            fullName = request.fullName,
            password = saltedHash.hash,
            salt = saltedHash.salt,
            role = request.role,
            email = request.email,
        )

        val response = userDataSource.insertUser(user)
        val statusCode = if (response.status == HttpStatusCode.Created.value) HttpStatusCode.OK else HttpStatusCode.BadRequest

        call.respond(statusCode, response)
        return@post
    }

    post("/refresh-token") {
        val request = call.receiveNullable<RefreshToken>() ?: kotlin.run {
            call.respond(
                HttpStatusCode.BadRequest,
                SimpleResponse(
                    status = HttpStatusCode.BadRequest.value, // 400
                    message = "Invalid data format"
                )
            )
            return@post
        }

        val refreshTokenResponse = tokenRepository.getDataByRefreshToken(request.refreshToken)

        if (refreshTokenResponse.data == null) {
            call.respond(
                HttpStatusCode.NotFound,
                refreshTokenResponse
            )
            return@post
        }

        val userId = Json.decodeFromJsonElement<String>(refreshTokenResponse.data)

        val accessToken = tokenRepository.generateAccessToken(
            config = tokenConfig,
            TokenClaim(name = "userID", value = userId)
        )
        val refreshToken = tokenRepository.generateRefreshToken(
            config = tokenConfig,
            TokenClaim(name = "userID", value = userId)
        )

        if ((accessToken.data == null || refreshToken.data == null) ||
            (accessToken.data is JsonNull || refreshToken.data is JsonNull)
        ) {
            call.respond(
                HttpStatusCode.NotFound,
                "accessToken: $accessToken \n refreshToken: $refreshToken"
            )
            return@post
        }

        val refreshTokenData = Json.decodeFromJsonElement<RefreshToken>(refreshToken.data).refreshToken
        val updateRefreshTokenResponse = tokenRepository.updateRefreshToken(refreshToken = refreshTokenData, userId = userId)

        if (updateRefreshTokenResponse.status != HttpStatusCode.OK.value) {
            call.respond(
                HttpStatusCode.InternalServerError,
                updateRefreshTokenResponse
            )
            return@post
        }

        call.respond(
            HttpStatusCode.OK,
            AuthResponse(
                accessToken = Json.decodeFromJsonElement<AccessToken>(accessToken.data).accessToken,
                refreshToken = refreshTokenData
            )
        )
    }

    post("/sign-in") {
        val request = call.receiveNullable<SignInRequests>() ?: kotlin.run {
            call.respond(
                HttpStatusCode.BadRequest,
                SimpleResponse(
                    status = HttpStatusCode.BadRequest.value, // 400
                    message = "Invalid data format"
                )
            )
            return@post
        }

        val userDataResponseJson = userDataSource.getUserByUsername(request.username)
        log.info { "User data: $userDataResponseJson" }

        if (userDataResponseJson.data is JsonNull || userDataResponseJson.data == null) {
            call.respond(HttpStatusCode.NotFound, userDataResponseJson)
            return@post
        }

        val userDataResponse = Json.decodeFromJsonElement<User>(userDataResponseJson.data)

        val isValidPassword = hashingRepository.verifySaltedHash(
            value = request.password,
            saltedHash = SaltedHash(
                hash = userDataResponse.password,
                salt = userDataResponse.salt,
            )
        )

        if (!isValidPassword) {
            call.respond(
                HttpStatusCode.Unauthorized,
                SimpleResponse(
                    status = HttpStatusCode.Unauthorized.value, // 401
                    message = "Incorrect username or password"
                )
            )
            return@post
        }

        val accessToken = tokenRepository.generateAccessToken(
            config = tokenConfig,
            TokenClaim(name = "userID", value = userDataResponse.id)
        )
        val refreshToken = tokenRepository.generateRefreshToken(
            config = tokenConfig,
            TokenClaim(name = "userID", value = userDataResponse.id)
        )

        if ((accessToken.data == null || refreshToken.data == null) ||
            (accessToken.data is JsonNull || refreshToken.data is JsonNull)
        ) {
            call.respond(
                HttpStatusCode.NotFound,
                SimpleResponse(
                    status = HttpStatusCode.NotFound.value, // 404
                    message = "Incorrect accessToken or refreshToken"
                )
            )
            return@post
        }

        val refreshTokenData = Json.decodeFromJsonElement<RefreshToken>(refreshToken.data).refreshToken
        val updateRefreshTokenResponse = tokenRepository.updateRefreshToken(refreshToken = refreshTokenData, userId = userDataResponse.id)

        if (updateRefreshTokenResponse.status != HttpStatusCode.OK.value) {
            call.respond(
                HttpStatusCode.InternalServerError,
                updateRefreshTokenResponse
            )
            return@post
        }

        call.respond(
            HttpStatusCode.OK,
            AuthResponse(
                accessToken = Json.decodeFromJsonElement<AccessToken>(accessToken.data).accessToken,
                refreshToken = refreshTokenData
            )
        )
    }

    post("/validate-access-token") {
        val request = call.receiveNullable<AccessToken>() ?: kotlin.run {
            call.respond(
                HttpStatusCode.BadRequest,
                SimpleResponse(
                    status = HttpStatusCode.BadRequest.value, // 400
                    message = "Invalid data format"
                )
            )
            return@post
        }

        val response = tokenRepository.validationAccessToken(accessToken = request.accessToken, config = tokenConfig)
        val status = if (response.status == HttpStatusCode.OK.value) HttpStatusCode.OK else HttpStatusCode.NotFound

        call.respond(status, response)
    }
}
