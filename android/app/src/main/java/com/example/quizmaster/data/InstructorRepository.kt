package com.example.quizmaster.data

import com.example.quizmaster.data.remote.*

/** Data access for the complete Instructor feature. */
class InstructorRepository(private val api: ApiService) {
    suspend fun courses() = api.getInstructorCourses()
    suspend fun createQuiz(request: CreateQuizRequest) = api.createQuiz(request)
    suspend fun createCourse(request: CreateCourseRequest) = api.createCourse(request)
    suspend fun allQuizzes() = api.getAllQuizzes()
    suspend fun courseQuizzes(courseId: Int) = api.getCourseQuizzes(courseId)
    suspend fun results() = api.getInstructorResults()
    suspend fun courseProgress(courseId: Int) = api.getCourseProgress(courseId)
    suspend fun essaySubmissions(quizId: Int) = api.getEssaySubmissions(quizId)
    suspend fun essayAnswers(attemptId: Int) = api.getEssayAnswers(attemptId)
    suspend fun gradeEssay(attemptId: Int, questionId: Int, points: Double) =
        api.gradeEssayAnswer(attemptId, questionId, GradeEssayRequest(points))
    suspend fun publishQuiz(quizId: Int) = api.publishQuiz(quizId)

    suspend fun deleteQuiz(quizId: Int) = api.deleteQuiz(quizId)

    suspend fun questions(quizId: Int) = api.getInstructorQuestions(quizId)
    suspend fun deleteQuestion(questionId: Int) = api.deleteQuestion(questionId)
    suspend fun createQuestion(request: CreateQuestionRequest) = api.createQuestion(request)
    suspend fun updateQuestion(questionId: Int, request: UpdateQuestionRequest) =
        api.updateQuestion(questionId, request)
    suspend fun reorderQuestions(quizId: Int, questionIds: List<Int>) =
        api.reorderQuestions(quizId, ReorderQuestionsRequest(questionIds))
}
