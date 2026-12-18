
package com.example.quizmaster.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quizmaster.R
import com.example.quizmaster.ui.theme.Typography
import com.example.quizmaster.ui.theme.WelcomeBlue

@Composable
fun WelcomeScreen(
    onGetStartedClick: () -> Unit
) {
    // The welcome flow follows the same theme selection as the rest of the app.
    val welcomeColorScheme = MaterialTheme.colorScheme.copy(
        primary = WelcomeBlue,
        onPrimary = Color.White,
        secondary = WelcomeBlue,
        onSecondary = Color.White
    )

    MaterialTheme(
        colorScheme = welcomeColorScheme,
        typography = Typography
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = welcomeColorScheme.background,
            contentColor = welcomeColorScheme.onBackground
        ) {
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                // Decorative background circles
                Box(
                    modifier = Modifier
                        .size(230.dp)
                        .offset(x = 145.dp, y = (-90).dp)
                        .background(
                            welcomeColorScheme.primaryContainer,
                            CircleShape
                        )
                )

                Box(
                    modifier = Modifier
                        .size(170.dp)
                        .offset(x = (-95).dp, y = 420.dp)
                        .background(
                            welcomeColorScheme.secondaryContainer,
                            CircleShape
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 26.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Spacer(modifier = Modifier.height(24.dp))

                    // Logo
                    Box(
                        modifier = Modifier
                            .size(116.dp)
                            .shadow(
                                elevation = 14.dp,
                                shape = RoundedCornerShape(34.dp),
                                ambientColor = welcomeColorScheme.onBackground.copy(alpha = 0.18f),
                                spotColor = welcomeColorScheme.onBackground.copy(alpha = 0.18f)
                            )
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF172554),
                                        WelcomeBlue
                                    )
                                ),
                                shape = RoundedCornerShape(34.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Q",
                            color = Color.White,
                            fontSize = 70.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "QuizMaster",
                        fontSize = 35.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = welcomeColorScheme.onBackground,
                        letterSpacing = (-0.8).sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(50.dp),
                        color = welcomeColorScheme.surfaceVariant
                    ) {
                        Text(
                            text = stringResource(R.string.welcome_tagline),
                            modifier = Modifier.padding(
                                horizontal = 18.dp,
                                vertical = 9.dp
                            ),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = welcomeColorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(48.dp))

                    // Welcome content
                    Text(
                        text = stringResource(R.string.welcome_heading),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = welcomeColorScheme.onBackground,
                        textAlign = TextAlign.Center,
                        lineHeight = 35.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = stringResource(R.string.welcome_description),
                        fontSize = 15.sp,
                        color = welcomeColorScheme.onSurfaceVariant,
                        lineHeight = 26.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(42.dp))

                    // Get Started button
                    Button(
                        onClick = onGetStartedClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .shadow(
                                elevation = 9.dp,
                                shape = RoundedCornerShape(18.dp),
                                ambientColor = WelcomeBlue.copy(alpha = 0.2f),
                                spotColor = WelcomeBlue.copy(alpha = 0.2f)
                            ),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WelcomeBlue,
                            contentColor = Color.White
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 0.dp,
                            pressedElevation = 2.dp
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.get_started),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.3.sp,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    Text(
                        text = "QuizMaster © 2026",
                        color = welcomeColorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}
