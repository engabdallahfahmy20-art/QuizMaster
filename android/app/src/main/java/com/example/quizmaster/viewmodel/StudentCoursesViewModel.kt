package com.example.quizmaster.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizmaster.data.StudentCoursesRepository
import com.example.quizmaster.data.remote.ApiHelper
import com.example.quizmaster.data.remote.toDomain
import com.example.quizmaster.model.StudentCourse
import com.example.quizmaster.model.AvailableCourse
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class StudentCoursesViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = StudentCoursesRepository(ApiHelper.getApiService(application))
    private val _uiState = MutableStateFlow(StudentCoursesUiState())
    val uiState: StateFlow<StudentCoursesUiState> = _uiState.asStateFlow()

    // Keep only the latest navigation-driven detail requests visible.
    private var courseDetailsRequestId = 0L
    private var courseQuizzesRequestId = 0L
    private var activeRequests = 0

    fun loadCourses() = launchRequest {
        val enrolled = repository.getMyCourses()
        if (enrolled.isSuccessful) {
            _uiState.update { state -> state.copy(courses = enrolled.body()?.courses.orEmpty().map {
                StudentCourse(it.CourseId, it.CourseName, it.InstructorName ?: "—")
            }) }
        } else throw IllegalStateException("Failed to load courses")

        val available = repository.getAvailableCourses()
        if (available.isSuccessful) {
            _uiState.update { state -> state.copy(availableCourses = available.body()?.courses.orEmpty().map {
                AvailableCourse(it.CourseId, it.CourseName, it.InstructorName ?: "—")
            }) }
        } else throw IllegalStateException("Failed to load available courses")
    }

    fun updateJoinCodeDraft(value: String) = _uiState.update { it.copy(joinCodeDraft = value.uppercase()) }
    fun clearJoinCodeDraft() = _uiState.update { it.copy(joinCodeDraft = "") }

    fun joinCourse(code: String) = launchRequest {
        val response = repository.joinCourse(code)
        if (response.isSuccessful) {
            _uiState.update { it.copy(message = response.body()?.message ?: "Joined course successfully", joinCodeDraft = "") }
            val enrolled = repository.getMyCourses()
            if (enrolled.isSuccessful) _uiState.update { state -> state.copy(courses = enrolled.body()?.courses.orEmpty().map {
                StudentCourse(it.CourseId, it.CourseName, it.InstructorName ?: "—")
            }) }
        } else throw IllegalStateException(response.errorBody()?.string() ?: "Could not join course")
    }

    fun clearMessage() { _uiState.update { it.copy(message = "") } }

    fun loadCourseDetails(courseId: Int) {
        val requestId = ++courseDetailsRequestId
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingCourseDetails = true, message = "", selectedCourse = null, courseDetailsLoaded = false) }
            try {
                val response = withContext(Dispatchers.IO) { repository.getCourseDetails(courseId) }
                if (requestId != courseDetailsRequestId) return@launch
                if (response.isSuccessful) {
                    val course = response.body()?.course
                    if (course != null) {
                        _uiState.update { it.copy(selectedCourse = course, courseDetailsLoaded = true) }
                    } else {
                        _uiState.update { it.copy(message = "Course details are empty") }
                    }
                } else {
                    _uiState.update { it.copy(message = "Failed to load course details") }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                if (requestId == courseDetailsRequestId) {
                    _uiState.update { it.copy(message = "Connection error: ${error.message}") }
                }
            } finally {
                if (requestId == courseDetailsRequestId) {
                    _uiState.update { it.copy(isLoadingCourseDetails = false) }
                }
            }
        }
    }

    fun loadCourseQuizzes(courseId: Int) {
        val requestId = ++courseQuizzesRequestId
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingCourseQuizzes = true, message = "", courseQuizzes = emptyList(), courseQuizzesLoaded = false) }
            try {
                val response = withContext(Dispatchers.IO) { repository.getCourseQuizzes(courseId) }
                if (requestId != courseQuizzesRequestId) return@launch
                if (response.isSuccessful) {
                    _uiState.update { it.copy(courseQuizzes = response.body()?.quizzes.orEmpty().map { it.toDomain() }, courseQuizzesLoaded = true) }
                } else {
                    _uiState.update { it.copy(message = "Failed to load course quizzes") }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                if (requestId == courseQuizzesRequestId) {
                    _uiState.update { it.copy(message = "Connection error: ${error.message}") }
                }
            } finally {
                if (requestId == courseQuizzesRequestId) {
                    _uiState.update { it.copy(isLoadingCourseQuizzes = false) }
                }
            }
        }
    }

    private fun launchRequest(block: suspend () -> Unit) {
        viewModelScope.launch {
            activeRequests += 1
            _uiState.update { it.copy(isLoading = true, message = "") }
            try {
                withContext(Dispatchers.IO) { block() }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.update { it.copy(message = "${error.message ?: "Connection error"}") }
            } finally {
                activeRequests = (activeRequests - 1).coerceAtLeast(0)
                _uiState.update { it.copy(isLoading = activeRequests > 0) }
            }
        }
    }
}
