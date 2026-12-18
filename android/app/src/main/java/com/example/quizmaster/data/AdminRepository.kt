package com.example.quizmaster.data

import com.example.quizmaster.data.remote.*

/** Owns all Admin feature API operations. UI and ViewModels do not call Retrofit directly. */
class AdminRepository(private val api: ApiService) {
    suspend fun instructors() = api.getAdminInstructors()
    suspend fun dashboard() = api.getAdminDashboard()
    suspend fun createInstructor(request: CreateInstructorRequest) = api.createInstructor(request)
    suspend fun updateInstructorStatus(id: Int, active: Boolean) =
        api.updateInstructorStatus(id, UpdateInstructorStatusRequest(isActive = active))
    suspend fun students(search: String?) = api.getAdminStudents(search)
    suspend fun updateStudentStatus(id: Int, active: Boolean) =
        api.updateStudentStatus(id, UpdateStudentStatusRequest(isActive = active))
    suspend fun courses() = api.getAdminCourseManagement()
    suspend fun updateCourseStatus(id: Int, active: Boolean) =
        if (active) api.activateCourse(id) else api.deactivateCourse(id)
    suspend fun courseDetails(id: Int) = api.getAdminCourseDetails(id)
}
