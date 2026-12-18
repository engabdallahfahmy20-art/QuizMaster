package com.example.quizmaster.viewmodel

import com.example.quizmaster.model.Quiz
import com.example.quizmaster.data.remote.StudentResultDto

data class StudentLearningUiState(
    val isLoadingQuizzes: Boolean = false,
    val isLoadingResults: Boolean = false,
    val quizzes: List<Quiz> = emptyList(),
    val results: List<StudentResultDto> = emptyList(),
    val quizzesTakenCount: Int = 0,
    val selectedResultsFilter: String = "ALL",
    val errorMessage: String? = null
)
