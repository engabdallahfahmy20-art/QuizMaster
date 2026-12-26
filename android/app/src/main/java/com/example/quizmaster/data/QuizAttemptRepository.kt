package com.example.quizmaster.data

import com.example.quizmaster.data.remote.ApiService
import com.example.quizmaster.data.remote.StartAttemptRequest
import com.example.quizmaster.data.remote.SubmitAnswerDto
import com.example.quizmaster.data.remote.SubmitAttemptRequest
import com.example.quizmaster.data.remote.ViolationRequest

class QuizAttemptRepository(
    private val api: ApiService
) {

    suspend fun getQuestions(quizId: Int) =
        api.getQuizQuestions(quizId)

    suspend fun startAttempt(quizId: Int) =
        api.startAttempt(StartAttemptRequest(quizId))

    suspend fun saveAnswer(
        attemptId: Int,
        answer: SubmitAnswerDto
    ) = api.saveAnswer(attemptId, answer)

    suspend fun getActiveAttempt(quizId: Int) =
        api.getActiveAttempt(quizId)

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