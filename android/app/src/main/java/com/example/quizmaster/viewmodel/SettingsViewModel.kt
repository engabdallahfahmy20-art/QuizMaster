
package com.example.quizmaster.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizmaster.data.local.TokenManager
import com.example.quizmaster.model.SettingsUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) :
    AndroidViewModel(application) {

    private val tokenManager = TokenManager(application)

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            try {
                val theme = tokenManager.getTheme()
                val language = tokenManager.getLanguage()

                _uiState.value = SettingsUiState(
                    selectedTheme = theme,
                    selectedLanguage = language,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = SettingsUiState(
                    isLoading = false
                )
            }
        }
    }

    fun updateTheme(theme: String) {
        _uiState.value = _uiState.value.copy(
            selectedTheme = theme
        )

        viewModelScope.launch {
            try {
                tokenManager.saveTheme(theme)
            } catch (e: Exception) {
                // Keep the current theme in memory.
            }
        }
    }

    fun updateLanguage(language: String) {
        _uiState.value = _uiState.value.copy(
            selectedLanguage = language
        )

        viewModelScope.launch {
            try {
                tokenManager.saveLanguage(language)
            } catch (e: Exception) {
                // Keep the current language in memory.
            }
        }
    }
}
