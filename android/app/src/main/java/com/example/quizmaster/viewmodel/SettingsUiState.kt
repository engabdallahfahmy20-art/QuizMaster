package com.example.quizmaster.viewmodel

data class SettingsUiState(
    val selectedTheme: String = "System Default",
    val selectedLanguage: String = "English",
    val isLoading: Boolean = true
)
