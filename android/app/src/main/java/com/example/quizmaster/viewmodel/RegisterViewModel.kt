package com.example.quizmaster.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizmaster.data.RegisterRepository
import com.example.quizmaster.data.remote.ApiHelper
import com.example.quizmaster.data.remote.RegisterRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RegisterViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = RegisterRepository(ApiHelper.getApiService(application))
    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun updateFullName(value: String) = _uiState.update { it.copy(fullName = value) }
    fun updateEmail(value: String) = _uiState.update { it.copy(email = value) }
    fun updatePassword(value: String) = _uiState.update { it.copy(password = value) }
    fun updateAge(value: String) = _uiState.update { it.copy(age = value.filter(Char::isDigit)) }
    fun updateAcademicYear(value: String) = _uiState.update { it.copy(academicYear = value) }
    fun updateCollege(value: String) = _uiState.update { it.copy(college = value) }
    fun updateDepartment(value: String) = _uiState.update { it.copy(department = value) }
    fun updateSpecialization(value: String) = _uiState.update { it.copy(specialization = value) }
    fun updatePhoneNumber(value: String) = _uiState.update { it.copy(phoneNumber = value.filter(Char::isDigit)) }

    fun register() {
        val state = _uiState.value
        register(
            state.fullName.trim(), state.email.trim(), state.password, state.age,
            state.academicYear.trim(), state.college.trim(), state.department.trim(),
            state.specialization.trim(), state.phoneNumber.trim()
        )
    }

    private fun register(
        fullName: String, email: String, password: String, age: String,
        academicYear: String, college: String, department: String,
        specialization: String, phoneNumber: String
    ) {
        val ageValue = age.toIntOrNull()

        if (ageValue == null || ageValue !in 10..100) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = "Age must be between 10 and 100",
                    successMessage = null
                )
            }
            return
        }

        if (academicYear.length > 50) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = "Academic year must not exceed 50 characters",
                    successMessage = null
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            val result = withContext(Dispatchers.IO) {
                repository.register(RegisterRequest(fullName, email, password, ageValue, academicYear, college, department, specialization, phoneNumber))
            }
            _uiState.update { state ->
                if (result.isSuccess) state.copy(isLoading = false, successMessage = result.getOrNull())
                else state.copy(isLoading = false, errorMessage = result.exceptionOrNull()?.let {
                    if (it is IllegalStateException) it.message else "Connection error: ${it.message}"
                } ?: "Registration failed")
            }
        }
    }

    fun onResultHandled() {
        _uiState.update { it.copy(successMessage = null, errorMessage = null) }
    }
}
