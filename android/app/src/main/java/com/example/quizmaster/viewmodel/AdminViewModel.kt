package com.example.quizmaster.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizmaster.data.AdminRepository
import com.example.quizmaster.data.remote.ApiHelper
import com.example.quizmaster.data.remote.CreateInstructorRequest
import com.example.quizmaster.data.remote.toDomain
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Admin feature state and use-case orchestration. */
class AdminViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AdminRepository(ApiHelper.getApiService(application))
    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    // Multiple admin requests can overlap (for example, dashboard + instructors).
    // Keep the shared loading indicator active until every request has completed.
    private var activeRequests: Int = 0

    fun loadInstructors() = execute { val r = repository.instructors();
        if (r.isSuccessful) _uiState.update { it.copy(instructors = r.body()?.instructors.orEmpty().map { it.toDomain() }, message = null) }
        else fail(r.errorBody()?.string() ?: "Failed to load instructors") }

    fun loadDashboard() = execute { val r = repository.dashboard();
        if (r.isSuccessful) { val b = r.body(); _uiState.update { it.copy(dashboardStats = b?.stats, recentActivities = b?.recentActivities.orEmpty(), message = if (b == null) "Empty dashboard response" else null) } }
        else fail(r.errorBody()?.string() ?: "Failed to load dashboard") }

    fun loadStudents(search: String = _uiState.value.search) {
        _uiState.update { it.copy(search = search) }
        execute { val r = repository.students(search.takeIf(String::isNotBlank));
            if (r.isSuccessful) _uiState.update { it.copy(students = r.body()?.students.orEmpty().map { it.toDomain() }, message = null) }
            else fail(r.errorBody()?.string() ?: "Failed to load students") }
    }

    fun loadCourses() = execute { val r = repository.courses();
        if (r.isSuccessful) _uiState.update { it.copy(courses = r.body()?.courses.orEmpty(), message = null) }
        else fail(r.errorBody()?.string() ?: "Failed to load courses") }

    fun loadCourseDetails(courseId: Int) = execute { val r = repository.courseDetails(courseId);
        if (r.isSuccessful) _uiState.update { it.copy(selectedCourseDetails = r.body(), message = null) }
        else fail(r.errorBody()?.string() ?: "Failed to load course details") }

    fun updateInstructorDraft(field: String, value: String) = _uiState.update { state ->
        when (field) {
            "fullName" -> state.copy(instructorDraftFullName = value)
            "email" -> state.copy(instructorDraftEmail = value)
            "password" -> state.copy(instructorDraftPassword = value)
            "college" -> state.copy(instructorDraftCollege = value)
            "department" -> state.copy(instructorDraftDepartment = value)
            "specialization" -> state.copy(instructorDraftSpecialization = value)
            "academicDegree" -> state.copy(instructorDraftAcademicDegree = value)
            "phoneNumber" -> state.copy(instructorDraftPhoneNumber = value)
            else -> state
        }
    }

    fun clearInstructorDraft() = _uiState.update { it.copy(
        instructorDraftFullName = "", instructorDraftEmail = "", instructorDraftPassword = "",
        instructorDraftCollege = "", instructorDraftDepartment = "", instructorDraftSpecialization = "",
        instructorDraftAcademicDegree = "", instructorDraftPhoneNumber = ""
    ) }

    fun createInstructor(
        fullName: String,
        email: String,
        password: String,
        college: String,
        department: String,
        specialization: String,
        academicDegree: String,
        phoneNumber: String,
        onSuccess: (String) -> Unit = {}
    ) = createInstructor(
        CreateInstructorRequest(
            fullName = fullName,
            email = email,
            password = password,
            college = college.ifBlank { null },
            department = department.ifBlank { null },
            specialization = specialization.ifBlank { null },
            academicDegree = academicDegree.ifBlank { null },
            phoneNumber = phoneNumber.ifBlank { null }
        ),
        onSuccess
    )

    fun createInstructor(request: CreateInstructorRequest, onSuccess: (String) -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isCreatingInstructor = true, message = null) }
            try {
                val response = withContext(Dispatchers.IO) { repository.createInstructor(request) }
                if (response.isSuccessful) {
                    clearInstructorDraft()
                    onSuccess(response.body()?.message ?: "Instructor created successfully")
                    loadInstructors()
                } else fail(response.errorBody()?.string() ?: "Failed to create instructor")
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                fail("Connection error: ${error.message}")
            } finally {
                _uiState.update { it.copy(isCreatingInstructor = false) }
            }
        }
    }

    fun setInstructorActive(id: Int, active: Boolean) = execute { val r = repository.updateInstructorStatus(id, active)
        if (r.isSuccessful) loadInstructors() else fail(r.errorBody()?.string() ?: "Failed to update instructor status") }

    fun setStudentActive(id: Int, active: Boolean) = execute { val r = repository.updateStudentStatus(id, active)
        if (r.isSuccessful) loadStudents() else fail(r.errorBody()?.string() ?: "Failed to update student status") }

    fun setCourseActive(id: Int, active: Boolean) {
        _uiState.update { it.copy(updatingCourseId = id) }
        execute {
            try {
                val r = repository.updateCourseStatus(id, active)
                if (r.isSuccessful) loadCourses()
                else fail(r.errorBody()?.string() ?: "Failed to update course status")
            } finally {
                _uiState.update { state ->
                    if (state.updatingCourseId == id) state.copy(updatingCourseId = null) else state
                }
            }
        }
    }

    fun updateActivitySearch(query: String) = _uiState.update {
        it.copy(activitySearchQuery = query)
    }

    fun updateActivityRole(role: String) {
        if (role != "All" && role !in _uiState.value.activityRoles) return
        _uiState.update { it.copy(activityRoleFilter = role) }
    }

    fun clearActivityFilters() = _uiState.update {
        it.copy(activitySearchQuery = "", activityRoleFilter = "All")
    }

    fun updateSelectedReportType(value: String) {
        if (value !in setOf("STUDENTS", "INSTRUCTORS", "COURSES", "QUIZZES", "OVERALL")) return
        _uiState.update { it.copy(selectedReportType = value) }
    }

    /** Atomically reserves the report export operation to prevent duplicate exports. */
    fun beginReportExport(): Boolean {
        while (true) {
            val current = _uiState.value
            if (current.isExportingReport) return false
            if (_uiState.compareAndSet(current, current.copy(isExportingReport = true))) return true
        }
    }

    fun finishReportExport() = _uiState.update { it.copy(isExportingReport = false) }

    fun clearMessage() = _uiState.update { it.copy(message = null) }

    fun resetForLogout() = _uiState.update { AdminUiState() }

    private fun execute(block: suspend () -> Unit) {
        viewModelScope.launch {
            activeRequests += 1
            _uiState.update { it.copy(isLoading = true, message = null) }
            try {
                withContext(Dispatchers.IO) { block() }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                fail("Connection error: ${e.message}")
            } finally {
                activeRequests = (activeRequests - 1).coerceAtLeast(0)
                _uiState.update { it.copy(isLoading = activeRequests > 0) }
            }
        }
    }

    private fun fail(message: String) { _uiState.update { it.copy(message = message) } }
}
