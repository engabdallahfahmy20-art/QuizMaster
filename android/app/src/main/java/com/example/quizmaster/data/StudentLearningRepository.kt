package com.example.quizmaster.data

import com.example.quizmaster.data.remote.ApiService

/** Repository for student quiz and result data. */
class StudentLearningRepository(private val api: ApiService) {
    suspend fun getQuizzes() = api.getAllQuizzes()
    suspend fun getResults() = api.getMyResults()
    suspend fun getQuizzesTaken() = api.getQuizzesTaken()
}
