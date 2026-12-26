
package com.example.quizmaster.data.remote

import com.example.quizmaster.data.local.TokenManager
import com.google.gson.Gson
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route
import java.io.IOException

class TokenAuthenticator(
    private val tokenManager: TokenManager,
    private val baseUrl: String
) : Authenticator {

    private val gson = Gson()

    // Separate client: no AuthInterceptor and no Authenticator.
    private val refreshClient = OkHttpClient.Builder()
        .build()

    override fun authenticate(
        route: Route?,
        response: Response
    ): Request? {
        if (responseCount(response) >= 2) return null

        return synchronized(this) {
            val requestToken = response.request
                .header("Authorization")
                ?.removePrefix("Bearer ")

            val currentToken = runBlocking {
                tokenManager.getToken()
            }

            // Another request may already have refreshed the token.
            if (!currentToken.isNullOrBlank() &&
                currentToken != requestToken
            ) {
                return@synchronized response.request.newBuilder()
                    .header("Authorization", "Bearer $currentToken")
                    .build()
            }

            val refreshToken = runBlocking {
                tokenManager.getRefreshToken()
            } ?: return@synchronized null

            val refreshResult = try {
                executeRefresh(refreshToken)
            } catch (_: IOException) {
                // Keep the session if the network is temporarily unavailable.
                return@synchronized null
            } catch (_: Exception) {
                return@synchronized null
            }

            when (refreshResult.first) {
                200 -> {
                    val tokens = refreshResult.second
                        ?: return@synchronized null

                    runBlocking {
                        tokenManager.saveTokens(
                            accessToken = tokens.token,
                            refreshToken = tokens.refreshToken
                        )
                    }

                    response.request.newBuilder()
                        .header("Authorization", "Bearer ${tokens.token}")
                        .build()
                }

                400, 401 -> {
                    runBlocking {
                        tokenManager.clearToken()
                    }
                    null
                }

                else -> null
            }
        }
    }

    private fun executeRefresh(
        refreshToken: String
    ): Pair<Int, RefreshResponse?> {
        val json = gson.toJson(RefreshRequest(refreshToken))

        val body = json.toRequestBody(
            "application/json; charset=utf-8".toMediaType()
        )

        val request = Request.Builder()
            .url("${baseUrl}api/auth/refresh")
            .post(body)
            .build()

        refreshClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                return Pair(response.code, null)
            }

            val responseBody = response.body?.string()
                ?: return Pair(response.code, null)

            val tokens = gson.fromJson(
                responseBody,
                RefreshResponse::class.java
            ) ?: return Pair(response.code, null)

            if (tokens.token.isNullOrBlank() ||
                tokens.refreshToken.isNullOrBlank()
            ) {
                return Pair(response.code, null)
            }

            return Pair(response.code, tokens)
        }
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
