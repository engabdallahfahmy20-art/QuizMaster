package com.example.quizmaster.model

/** Domain quiz used by Student and Instructor features. */
data class Quiz(
    val QuizId: Int,
    val Title: String,
    val Description: String?,
    val DurationMinutes: Int,
    val AllowMultipleAttempts: Boolean,
    val IsPublished: Boolean
)
