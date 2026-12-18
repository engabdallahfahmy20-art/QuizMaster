package com.example.quizmaster.model

/** Domain question row. Option fields are nullable because the API returns one row per option. */
data class Question(
    val QuestionId: Int,
    val QuestionText: String,
    val QuestionType: String,
    val Points: Double,
    val QuestionOrder: Int,
    val OptionId: Int?,
    val OptionText: String?,
    val IsCorrect: Boolean? = null
)
