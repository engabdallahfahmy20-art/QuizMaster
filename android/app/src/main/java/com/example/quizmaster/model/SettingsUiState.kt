package com.example.quizmaster.model

data class SettingsUiState(
    val selectedTheme: String = "System Default",
    val selectedLanguage: String = "English",
    val isLoading: Boolean = true
)