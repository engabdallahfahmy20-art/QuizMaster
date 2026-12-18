
package com.example.quizmaster

import android.annotation.SuppressLint
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.ViewModelProvider
import com.example.quizmaster.ui.navigation.AppNavigation
import com.example.quizmaster.ui.theme.QuizMasterTheme
import com.example.quizmaster.viewmodel.SettingsViewModel
import com.example.quizmaster.viewmodel.SessionViewModel
import java.util.Locale

class MainActivity : ComponentActivity() {

    @SuppressLint("LocalContextConfigurationRead")
    override fun onCreate(savedInstanceState: Bundle?) {

        val splashScreen = installSplashScreen()

        super.onCreate(savedInstanceState)

        val sessionViewModel =
            ViewModelProvider(this)[SessionViewModel::class.java]

        val settingsViewModel =
            ViewModelProvider(this)[SettingsViewModel::class.java]

        sessionViewModel.restoreSession()

        splashScreen.setKeepOnScreenCondition {
            sessionViewModel.uiState.value.isCheckingSession ||
                    settingsViewModel.uiState.value.isLoading ||
                    !sessionViewModel.uiState.value.isInitialNavigationReady
        }

        setContent {

            val settingsState by settingsViewModel.uiState.collectAsState()

            val selectedTheme = settingsState.selectedTheme
            val selectedLanguage = settingsState.selectedLanguage

            val context = LocalContext.current

            val localizedContext = remember(context, selectedLanguage) {
                val locale = Locale.forLanguageTag(
                    if (selectedLanguage == "العربية") "ar" else "en"
                )

                val config = Configuration(context.resources.configuration).apply {
                    setLocale(locale)
                    setLayoutDirection(locale)
                }

                context.createConfigurationContext(config)
            }

            val localizedConfiguration =
                localizedContext.resources.configuration

            val layoutDirection =
                if (selectedLanguage == "العربية") {
                    LayoutDirection.Rtl
                } else {
                    LayoutDirection.Ltr
                }

            val systemDarkTheme = isSystemInDarkTheme()

            val darkTheme = when (selectedTheme.trim().lowercase()) {
                "dark", "dark mode" -> true
                "light", "light mode" -> false
                else -> systemDarkTheme
            }

            if (!settingsState.isLoading) {
                CompositionLocalProvider(
                    LocalContext provides localizedContext,
                    LocalConfiguration provides localizedConfiguration,
                    LocalLayoutDirection provides layoutDirection
                ) {
                    QuizMasterTheme(darkTheme = darkTheme) {
                        AppNavigation(
                            selectedTheme = selectedTheme,
                            onThemeChange = settingsViewModel::updateTheme,
                            selectedLanguage = selectedLanguage,
                            onLanguageChange = settingsViewModel::updateLanguage,
                            sessionViewModel = sessionViewModel
                        )
                    }
                }
            }
        }
    }
}
