package com.example.quizmaster.viewmodel

import com.example.quizmaster.model.QuizQuestion
import com.example.quizmaster.model.CourseQuiz
import com.example.quizmaster.data.remote.SubmitAttemptResponse

data class QuizAttemptUiState(
    val isLoading: Boolean = false,
    val attemptId: Int? = null,
    val questions: List<QuizQuestion> = emptyList(),
    val result: SubmitAttemptResponse? = null,
    val errorMessage: String? = null,
    val currentQuestionIndex: Int = 0,
    val answers: Map<Int, Int> = emptyMap(),
    val textAnswers: Map<Int, String> = emptyMap(),
    val remainingSeconds: Int = 0,
    val isSubmitting: Boolean = false,
    val selectedQuiz: CourseQuiz? = null,
    val isStudentQuiz: Boolean = false,
    val isSaving: Boolean = false,
    val saveError: String? = null,
    val isRestoring: Boolean = false
)
