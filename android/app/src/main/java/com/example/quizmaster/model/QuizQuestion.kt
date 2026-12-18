package com.example.quizmaster.model

data class QuizOption(
    val id: Int,
    val text: String
)

data class QuizQuestion(
    val id: Int,
    val questionText: String,
    val options: List<QuizOption>,
    val questionType: String = "MCQ"
)
