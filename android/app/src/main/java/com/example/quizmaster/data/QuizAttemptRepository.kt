package com.example.quizmaster.data

import com.example.quizmaster.data.remote.ApiService
import com.example.quizmaster.data.remote.SaveAnswerRequest
import com.example.quizmaster.data.remote.StartAttemptRequest
import com.example.quizmaster.data.remote.SubmitAttemptRequest
import com.example.quizmaster.data.remote.ViolationRequest

class QuizAttemptRepository(private val api: ApiService) {

    suspend fun getQuestions(quizId: Int) =
        api.getQuizQuestions(quizId)

    suspend fun startAttempt(quizId: Int) =
        api.startAttempt(StartAttemptRequest(quizId))

    suspend fun saveAnswer(
        attemptId: Int,
        questionId: Int,
        selectedOptionId: Int? = null,
        textAnswer: String? = null
    ) = api.saveAnswer(
        attemptId,
        SaveAnswerRequest(
            questionId = questionId,
            selectedOptionId = selectedOptionId,
            textAnswer = textAnswer
        )
    )

    suspend fun submitAttempt(
        attemptId: Int,
        request: SubmitAttemptRequest
    ) = api.submitAttempt(attemptId, request)

    suspend fun reportViolation(
        attemptId: Int,
        reason: String
    ) = api.reportViolation(
        attemptId,
        ViolationRequest(reason)
    )
}