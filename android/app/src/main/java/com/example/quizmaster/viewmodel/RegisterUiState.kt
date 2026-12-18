package com.example.quizmaster.viewmodel

data class RegisterUiState(
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val age: String = "",
    val academicYear: String = "",
    val college: String = "",
    val department: String = "",
    val specialization: String = "",
    val phoneNumber: String = "",
    val isLoading: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
)
