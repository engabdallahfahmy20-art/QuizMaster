package com.example.quizmaster.data

import com.example.quizmaster.data.remote.ApiService
import com.example.quizmaster.data.remote.JoinCourseRequest

/** Data access for the student's enrolled and available courses. */
class StudentCoursesRepository(private val api: ApiService) {
    suspend fun getMyCourses() = api.getMyCourses()
    suspend fun getAvailableCourses() = api.getAllCourses()
    suspend fun joinCourse(joinCode: String) = api.joinCourse(JoinCourseRequest(joinCode))
    suspend fun getCourseDetails(courseId: Int) = api.getCourseDetails(courseId)
    suspend fun getCourseQuizzes(courseId: Int) = api.getCourseQuizzes(courseId)
}
