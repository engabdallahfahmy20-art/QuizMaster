package com.example.quizmaster.model

data class CourseQuiz(
    val id: Int,
    val title: String,
    val description: String?,
    val durationMinutes: Int
)
