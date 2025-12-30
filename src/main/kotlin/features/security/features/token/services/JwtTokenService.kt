import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.piedpiper.common.SimpleResponse
import com.piedpiper.features.security.features.token.models.AccessToken
import com.piedpiper.features.security.features.token.models.RefreshToken
import com.piedpiper.features.security.features.token.models.RefreshTokens
import com.piedpiper.features.security.features.token.models.TokenClaim
import com.piedpiper.features.security.features.token.models.TokenConfig
import com.piedpiper.features.security.features.token.repository.TokenRepository
import io.ktor.http.HttpStatusCode
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.encodeToJsonElement
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.update
import org.jetbrains.exposed.sql.transactions.transaction
import java.util.Date

class JwtTokenService(
    private val database: Database,
) : TokenRepository {

    override fun generateAccessToken(config: TokenConfig, vararg claims: TokenClaim): SimpleResponse {
        return try {
            var token = JWT.create()
                .withAudience(config.audience)
                .withIssuer(config.issuer)
                .withExpiresAt(Date(System.currentTimeMillis() + config.expiresIn))

            claims.forEach {
                token = token.withClaim(it.name, it.value)
            }

            SimpleResponse(
                status = HttpStatusCode.OK.value, // 200
                message = "The user's access token was successfully created",
                data = Json.encodeToJsonElement(
                    AccessToken(
                        accessToken = token.sign(Algorithm.HMAC256(config.secret))
                    )
                )
            )
        } catch (e: Exception) {
            SimpleResponse(
                status = HttpStatusCode.InternalServerError.value, // 500
                message = "An error occurred during the creation of the access token: ${e.message}"
            )
        }
    }

    override fun generateRefreshToken(
        config: TokenConfig,
        vararg claims: TokenClaim
    ): SimpleResponse {
        return try {
            var token = JWT.create()
                .withAudience(config.audience)
                .withIssuer(config.issuer)
                .withExpiresAt(Date(System.currentTimeMillis() + config.refreshExpiresIn))

            claims.forEach {
                token = token.withClaim(it.name, it.value)
            }

            SimpleResponse(
                status = HttpStatusCode.OK.value, // 200
                message = "The user's refresh token was successfully created",
                data = Json.encodeToJsonElement(
                    RefreshToken(
                        refreshToken = token.sign(Algorithm.HMAC256(config.secret))
                    )
                )
            )
        } catch (e: Exception) {
            SimpleResponse(
                status = HttpStatusCode.InternalServerError.value, // 500
                message = "An error occurred during the creation of the refresh token: ${e.message}"
            )
        }
    }

    override suspend fun updateRefreshToken(
        refreshToken: String,
        userId: String
    ): SimpleResponse {
        return try {
            transaction(database) {
                val existing = RefreshTokens
                    .selectAll()
                    .where { RefreshTokens.userID eq userId }
                    .singleOrNull()

                if (existing == null) {
                    RefreshTokens.insert {
                        it[id] = userId
                        it[RefreshTokens.refreshToken] = refreshToken
                        it[RefreshTokens.userID] = userId
                    }
                } else {
                    RefreshTokens.update({ RefreshTokens.userID eq userId }) {
                        it[RefreshTokens.refreshToken] = refreshToken
                    }
                }
            }
            SimpleResponse(
                status = HttpStatusCode.OK.value, // 200
                message = "The user's refresh token was successfully updated"
            )
        } catch (e: Exception) {
            SimpleResponse(
                status = HttpStatusCode.InternalServerError.value, // 500
                message = "The user's refresh token was not successfully updated: ${e.message}"
            )
        }
    }

    override suspend fun getDataByRefreshToken(refreshToken: String): SimpleResponse {
        return try {
            val userId = transaction(database) {
                val row: ResultRow? = RefreshTokens
                    .selectAll()
                    .where { RefreshTokens.refreshToken eq refreshToken }
                    .singleOrNull()
                row?.get(RefreshTokens.userID)
            }

            if (userId != null) {
                SimpleResponse(
                    status = HttpStatusCode.OK.value, // 200
                    message = "The user's refresh token was successfully found",
                    data = Json.encodeToJsonElement(userId)
                )
            } else {
                SimpleResponse(
                    status = HttpStatusCode.NotFound.value, // 404
                    message = "The user's refresh token was not found"
                )
            }
        } catch (e: Exception) {
            SimpleResponse(
                status = HttpStatusCode.InternalServerError.value, // 500
                message = "An error occurred while searching for the token: ${e.message}"
            )
        }
    }

    override fun validationAccessToken(accessToken: String, config: TokenConfig): SimpleResponse {
        return try {
            val algorithm = Algorithm.HMAC256(config.secret)
            val verifier = JWT.require(algorithm)
                .withAudience(config.audience)
                .withIssuer(config.issuer)
                .build()
            val decodedJWT = verifier.verify(accessToken)

            val userId = decodedJWT.getClaim("userID").asString()
                ?: return SimpleResponse(
                    status = HttpStatusCode.BadRequest.value, // 400
                    message = "Access token is missing required claims"
                )

            SimpleResponse(
                status = HttpStatusCode.OK.value, // 200
                message = "Access token is valid",
                data = Json.encodeToJsonElement(userId)
            )
        } catch (e: Exception) {
            SimpleResponse(
                status = HttpStatusCode.BadRequest.value, // 400
                message = "Access token validation failed: ${e.message}"
            )
        }
    }
}
