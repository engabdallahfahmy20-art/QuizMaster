package com.example.quizmaster.data

import com.example.quizmaster.data.local.TokenManager

/** Owns persistence operations for application settings. */
class SettingsRepository(private val tokenManager: TokenManager) {
    suspend fun loadSettings(): Pair<String, String> =
        tokenManager.getTheme() to tokenManager.getLanguage()

    suspend fun saveTheme(theme: String) = tokenManager.saveTheme(theme)

    suspend fun saveLanguage(language: String) = tokenManager.saveLanguage(language)
}
