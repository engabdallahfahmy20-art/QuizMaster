package com.example.quizmaster.viewmodel

import com.example.quizmaster.data.remote.*
import com.example.quizmaster.model.Instructor
import com.example.quizmaster.model.Student

data class AdminUiState(
    val isLoading: Boolean = false,
    val isCreatingInstructor: Boolean = false,
    val updatingCourseId: Int? = null,
    val instructors: List<Instructor> = emptyList(),
    val students: List<Student> = emptyList(),
    val courses: List<AdminCourseManagementDto> = emptyList(),
    val dashboardStats: AdminDashboardStatsDto? = null,
    val recentActivities: List<AdminActivityDto> = emptyList(),
    val selectedCourseDetails: AdminCourseDetailsResponse? = null,
    val search: String = "",
    val activitySearchQuery: String = "",
    val activityRoleFilter: String = "All",
    val message: String? = null,
    val instructorDraftFullName: String = "",
    val instructorDraftEmail: String = "",
    val instructorDraftPassword: String = "",
    val instructorDraftCollege: String = "",
    val instructorDraftDepartment: String = "",
    val instructorDraftSpecialization: String = "",
    val instructorDraftAcademicDegree: String = "",
    val instructorDraftPhoneNumber: String = "",
    val selectedReportType: String = "OVERALL",
    val isExportingReport: Boolean = false
) {
    val activityRoles: List<String> get() = recentActivities
        .map { it.ActorRole }
        .filter { it.isNotBlank() }
        .distinct()
        .sorted()

    val filteredActivities get() = recentActivities.filter { activity ->
        val query = activitySearchQuery.trim()
        val matchesSearch = query.isBlank() ||
            activity.Description.contains(query, ignoreCase = true) ||
            activity.ActorName.contains(query, ignoreCase = true) ||
            activity.ActorRole.contains(query, ignoreCase = true) ||
            activity.ActivityType.contains(query, ignoreCase = true)
        val matchesRole = activityRoleFilter == "All" ||
            activity.ActorRole.equals(activityRoleFilter, ignoreCase = true)
        matchesSearch && matchesRole
    }
}
