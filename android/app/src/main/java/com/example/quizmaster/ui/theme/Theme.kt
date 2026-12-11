
package com.example.quizmaster.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = androidx.compose.ui.graphics.Color(0xFF9BB8FF),
    onPrimary = androidx.compose.ui.graphics.Color(0xFF102B60),
    secondary = androidx.compose.ui.graphics.Color(0xFFBFC7DC),
    background = androidx.compose.ui.graphics.Color(0xFF101522),
    onBackground = androidx.compose.ui.graphics.Color(0xFFE8ECF5),
    surface = androidx.compose.ui.graphics.Color(0xFF191F2E),
    onSurface = androidx.compose.ui.graphics.Color(0xFFE8ECF5)
)

private val LightColorScheme = lightColorScheme(
    primary = androidx.compose.ui.graphics.Color(0xFF3159A8),
    onPrimary = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
    secondary = androidx.compose.ui.graphics.Color(0xFF596780),
    background = androidx.compose.ui.graphics.Color(0xFFF6F8FC),
    onBackground = androidx.compose.ui.graphics.Color(0xFF171C28),
    surface = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
    onSurface = androidx.compose.ui.graphics.Color(0xFF171C28)
)

@Composable
fun QuizMasterTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
