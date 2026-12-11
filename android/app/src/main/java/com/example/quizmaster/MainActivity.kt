
package com.example.quizmaster

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.quizmaster.ui.navigation.AppNavigation
import com.example.quizmaster.ui.theme.QuizMasterTheme
import com.example.quizmaster.viewmodel.SettingsViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val settingsViewModel: SettingsViewModel = viewModel()

            val uiState by settingsViewModel.uiState.collectAsStateWithLifecycle()

            val systemDarkTheme = isSystemInDarkTheme()

            val darkTheme = when (uiState.selectedTheme) {
                "Dark" -> true
                "Light" -> false
                else -> systemDarkTheme
            }

            LaunchedEffect(uiState.selectedLanguage) {
                if (!uiState.isLoading) {
                    val languageTag =
                        if (uiState.selectedLanguage == "العربية") "ar" else "en"

                    AppCompatDelegate.setApplicationLocales(
                        LocaleListCompat.forLanguageTags(languageTag)
                    )
                }
            }

            if (!uiState.isLoading) {
                QuizMasterTheme(darkTheme = darkTheme) {
                    AppNavigation(
                        selectedTheme = uiState.selectedTheme,
                        onThemeChange = { theme ->
                            settingsViewModel.updateTheme(theme)
                        },
                        selectedLanguage = uiState.selectedLanguage,
                        onLanguageChange = { language ->
                            settingsViewModel.updateLanguage(language)
                        }
                    )
                }
            }
        }
    }
}
