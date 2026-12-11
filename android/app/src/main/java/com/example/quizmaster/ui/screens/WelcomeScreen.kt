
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

private val Navy = Color(0xFF172554)
private val Blue = Color(0xFF4169E1)
private val Background = Color(0xFFF5F7FF)
private val Muted = Color(0xFF64748B)

private val WelcomeColorScheme = lightColorScheme(
    primary = Blue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE5ECFF),
    onPrimaryContainer = Navy,
    secondary = Blue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE8EEFF),
    onSecondaryContainer = Navy,
    background = Background,
    onBackground = Navy,
    surface = Background,
    onSurface = Navy,
    surfaceVariant = Color(0xFFE8EEFF),
    onSurfaceVariant = Muted,
    outline = Color(0xFF94A3B8),
    error = Color(0xFFB91C1C),
    onError = Color.White
)

@Composable
fun WelcomeScreen(
    onGetStartedClick: () -> Unit
) {
    MaterialTheme(
        colorScheme = WelcomeColorScheme,
        typography = Typography()
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Background,
            contentColor = Navy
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
                            Color(0xFFE5ECFF),
                            CircleShape
                        )
                )

                Box(
                    modifier = Modifier
                        .size(170.dp)
                        .offset(x = (-95).dp, y = 420.dp)
                        .background(
                            Color(0xFFEAF0FF),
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
                                ambientColor = Navy.copy(alpha = 0.18f),
                                spotColor = Navy.copy(alpha = 0.18f)
                            )
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF3159A8),
                                        Navy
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
                        color = Navy,
                        letterSpacing = (-0.8).sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(50.dp),
                        color = Color(0xFFE8EEFF)
                    ) {
                        Text(
                            text = stringResource(R.string.welcome_tagline),
                            modifier = Modifier.padding(
                                horizontal = 18.dp,
                                vertical = 9.dp
                            ),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Blue
                        )
                    }

                    Spacer(modifier = Modifier.height(48.dp))

                    // Welcome content
                    Text(
                        text = stringResource(R.string.welcome_heading),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy,
                        textAlign = TextAlign.Center,
                        lineHeight = 35.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = stringResource(R.string.welcome_description),
                        fontSize = 15.sp,
                        color = Muted,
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
                                ambientColor = Blue.copy(alpha = 0.2f),
                                spotColor = Blue.copy(alpha = 0.2f)
                            ),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Blue,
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
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}
