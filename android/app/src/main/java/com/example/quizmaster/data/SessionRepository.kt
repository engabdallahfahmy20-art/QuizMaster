package com.example.quizmaster.data

import com.example.quizmaster.data.local.TokenManager

/** Persists and restores the authenticated user session. */
class SessionRepository(private val tokenManager: TokenManager) {
    data class Session(val name: String, val email: String, val role: String)

    suspend fun restoreSession(): Session? {
        val token = tokenManager.getToken()
        val role = tokenManager.getUserRole()
        if (token.isNullOrBlank() || role.isNullOrBlank()) return null
        return Session(
            name = tokenManager.getUserName().orEmpty().ifBlank { "User" },
            email = tokenManager.getUserEmail().orEmpty(),
            role = role.trim().lowercase()
        )
    }

    suspend fun clearSession() = tokenManager.clearToken()
}
