
package com.example.quizmaster.data

import com.example.quizmaster.data.local.TokenManager
import com.example.quizmaster.data.remote.ApiService
import com.example.quizmaster.data.remote.LogoutRequest
import kotlinx.coroutines.CancellationException

class SessionRepository(
    private val tokenManager: TokenManager,
    private val apiService: ApiService
) {
    data class Session(
        val name: String,
        val email: String,
        val role: String
    )

    suspend fun restoreSession(): Session? {
        val token = tokenManager.getToken()
        val role = tokenManager.getUserRole()

        if (token.isNullOrBlank() || role.isNullOrBlank()) {
            return null
        }

        return Session(
            name = tokenManager.getUserName().orEmpty().ifBlank { "User" },
            email = tokenManager.getUserEmail().orEmpty(),
            role = role.trim().lowercase()
        )
    }

    suspend fun clearSession() {
        try {
            val refreshToken = tokenManager.getRefreshToken()

            if (!refreshToken.isNullOrBlank()) {
                apiService.logout(LogoutRequest(refreshToken))
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (_: Exception) {
            // Continue local logout if the server is unavailable.
        } finally {
            tokenManager.clearToken()
        }
    }
}
