package com.example.quizmaster.viewmodel

import com.example.quizmaster.data.remote.CourseDetailsDto
import com.example.quizmaster.model.Quiz
import com.example.quizmaster.model.StudentCourse
import com.example.quizmaster.model.AvailableCourse

data class StudentCoursesUiState(
    val isLoading: Boolean = false,
    val courses: List<StudentCourse> = emptyList(),
    val availableCourses: List<AvailableCourse> = emptyList(),
    val message: String = "",
    val selectedCourse: CourseDetailsDto? = null,
    val courseQuizzes: List<Quiz> = emptyList(),
    val isLoadingCourseDetails: Boolean = false,
    val isLoadingCourseQuizzes: Boolean = false,
    val courseDetailsLoaded: Boolean = false,
    val courseQuizzesLoaded: Boolean = false,
    val joinCodeDraft: String = ""
)
