
package com.example.quizmaster.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizmaster.data.SettingsRepository
import com.example.quizmaster.data.local.TokenManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SettingsRepository(TokenManager(application))

    private val _uiState = MutableStateFlow(SettingsUiState())

    // Serialize DataStore writes.
    private val settingsWriteMutex = Mutex()

    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {

            val settings = try {
                withContext(Dispatchers.IO) {
                    repository.loadSettings()
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (e: Exception) {
                Log.e("LANGUAGE_DEBUG", "Failed to load settings", e)
                "System Default" to "English"
            }

            Log.d(
                "LANGUAGE_DEBUG",
                "Loaded from DataStore = ${settings.second}"
            )

            Log.d(
                "LANGUAGE_DEBUG",
                "Before load update: ${_uiState.value.selectedLanguage}"
            )

            _uiState.update {
                it.copy(
                    selectedTheme = normalizeTheme(settings.first),
                    selectedLanguage = normalizeLanguage(settings.second),
                    isLoading = false
                )
            }

            Log.d(
                "LANGUAGE_DEBUG",
                "After load update: ${_uiState.value.selectedLanguage}"
            )
        }
    }

    fun updateTheme(theme: String) {
        val normalizedTheme = normalizeTheme(theme)

        _uiState.update {
            it.copy(selectedTheme = normalizedTheme)
        }

        viewModelScope.launch(Dispatchers.IO) {
            settingsWriteMutex.withLock {
                try {
                    repository.saveTheme(normalizedTheme)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (e: Exception) {
                    Log.e("THEME_UPDATE", "Failed to save theme", e)
                }
            }
        }
    }


    fun updateLanguage(language: String) {
        val normalizedLanguage = normalizeLanguage(language)

        Log.d(
            "LANGUAGE_UPDATE",
            "Requested = $language, Normalized = $normalizedLanguage"
        )

        _uiState.update {
            it.copy(selectedLanguage = normalizedLanguage)
        }

        viewModelScope.launch {
            settingsWriteMutex.withLock {
                try {
                    repository.saveLanguage(normalizedLanguage)

                    val savedLanguage = repository.loadSettings().second

                    Log.d(
                        "LANGUAGE_UPDATE",
                        "Requested save = $normalizedLanguage, Read back = $savedLanguage"
                    )
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (e: Exception) {
                    Log.e(
                        "LANGUAGE_UPDATE",
                        "Save failed",
                        e
                    )
                }
            }
        }
    }


    private fun normalizeTheme(theme: String): String =
        when (theme.trim().lowercase()) {
            "dark", "dark mode" -> "Dark"
            "light", "light mode" -> "Light"
            else -> "System Default"
        }

    private fun normalizeLanguage(language: String): String =
        when (language.trim().lowercase()) {
            "ar", "arabic", "العربية" -> "العربية"
            else -> "English"
        }
}
