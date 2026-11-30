package com.campusone.app.core.network

import com.campusone.app.core.security.TokenManager
import com.campusone.app.feature.auth.data.AuthApiService
import com.campusone.app.feature.auth.data.RefreshRequestDto
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.HttpException
import java.io.IOException
import java.util.logging.Logger
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class AuthAuthenticator @Inject constructor(
    private val tokenManager: TokenManager,
    @Named("refresh") private val refreshApi: AuthApiService
) : Authenticator {
    private val logger = Logger.getLogger(AuthAuthenticator::class.java.name)
    private val refreshLock = Any()

    override fun authenticate(route: Route?, response: Response): Request? {
        if (isAuthEndpoint(response.request.url.encodedPath) || responseCount(response) >= 2) {
            return null
        }
        logger.info(
            "Authentication retry triggered: endpoint=${response.request.url.encodedPath} status=${response.code}"
        )

        val sentToken = response.request.header("Authorization")
            ?.removePrefix("Bearer ")
        synchronized(refreshLock) {
            val currentToken = tokenManager.getAccessToken()
            if (currentToken != null && currentToken != sentToken) {
                return retryAndClose(response, currentToken)
            }

            val refreshToken = tokenManager.getRefreshToken()
            val collegeId = tokenManager.getCollegeId()
            if (refreshToken == null || collegeId == null) {
                logger.warning("Authentication refresh unavailable: refresh token or college identifier is missing")
                tokenManager.clearTokens()
                return null
            }

            return try {
                val refreshed = runBlocking {
                    refreshApi.refresh(RefreshRequestDto(refreshToken, collegeId))
                }
                val accessToken = refreshed.accessToken ?: run {
                    logger.warning("Authentication refresh response did not include an access token")
                    tokenManager.clearTokens()
                    return null
                }
                val refreshTokenValue = refreshed.refreshToken ?: refreshToken
                tokenManager.saveTokens(accessToken, refreshTokenValue)
                logger.info("Authentication refresh succeeded; retrying endpoint=${response.request.url.encodedPath}")
                retryAndClose(response, accessToken)
            } catch (e: HttpException) {
                logger.warning("Authentication refresh failed: httpStatus=${e.code()}; clearing local session")
                tokenManager.clearTokens()
                null
            } catch (e: IOException) {
                logger.warning("Authentication refresh failed: networkError=${e.javaClass.simpleName}")
                null
            }
        }
    }

    private fun retry(request: Request, accessToken: String): Request {
        return request.newBuilder()
            .header("Authorization", "Bearer $accessToken")
            .build()
    }

    private fun retryAndClose(response: Response, accessToken: String): Request {
        val request = retry(response.request, accessToken)
        response.body?.close()
        return request
    }

    private fun isAuthEndpoint(path: String): Boolean {
        return path.startsWith("/api/v1/auth/")
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
