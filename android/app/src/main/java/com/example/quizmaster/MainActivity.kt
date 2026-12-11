package com.example.quizmaster

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.os.LocaleListCompat
import com.example.quizmaster.data.local.TokenManager
import com.example.quizmaster.ui.navigation.AppNavigation
import com.example.quizmaster.ui.theme.QuizMasterTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val context = LocalContext.current
            val tokenManager = remember { TokenManager(context) }
            val scope = rememberCoroutineScope()

            var selectedTheme by remember {
                mutableStateOf("System Default")
            }

            var selectedLanguage by remember {
                mutableStateOf("English")
            }

            var settingsLoaded by remember {
                mutableStateOf(false)
            }

            // Load saved settings
            LaunchedEffect(Unit) {
                try {
                    selectedTheme = tokenManager.getTheme()
                    selectedLanguage = tokenManager.getLanguage()
                } catch (e: Exception) {
                    selectedTheme = "System Default"
                    selectedLanguage = "English"
                }

                // Apply saved language
                val languageTag =
                    if (selectedLanguage == "العربية") "ar" else "en"

                AppCompatDelegate.setApplicationLocales(
                    LocaleListCompat.forLanguageTags(languageTag)
                )

                settingsLoaded = true
            }

            val systemDarkTheme = isSystemInDarkTheme()

            val darkTheme = when (selectedTheme) {
                "Dark" -> true
                "Light" -> false
                else -> systemDarkTheme
            }

            if (settingsLoaded) {
                QuizMasterTheme(darkTheme = darkTheme) {
                    AppNavigation(
                        selectedTheme = selectedTheme,

                        onThemeChange = { theme ->
                            selectedTheme = theme

                            scope.launch {
                                try {
                                    tokenManager.saveTheme(theme)
                                } catch (e: Exception) {
                                    // Keep the current theme in memory.
                                }
                            }
                        },

                        selectedLanguage = selectedLanguage,

                        onLanguageChange = { language ->
                            // Update the selected option immediately.
                            selectedLanguage = language

                            // Save first, then apply locale.
                            scope.launch {
                                try {
                                    tokenManager.saveLanguage(language)
                                } catch (e: Exception) {
                                    // Locale will still be applied.
                                }

                                val languageTag =
                                    if (language == "العربية") "ar" else "en"

                                AppCompatDelegate.setApplicationLocales(
                                    LocaleListCompat.forLanguageTags(languageTag)
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}