package com.example.quizmaster.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizmaster.data.LoginRepository
import com.example.quizmaster.data.local.TokenManager
import com.example.quizmaster.data.remote.ApiHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LoginRepository(
        apiService = ApiHelper.getApiService(application),
        tokenManager = TokenManager(application)
    )

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun updateEmail(value: String) = _uiState.update { it.copy(email = value) }

    fun updatePassword(value: String) = _uiState.update { it.copy(password = value) }

    fun login() {
        val email = _uiState.value.email.trim()
        val password = _uiState.value.password
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, loginError = "", loggedInUser = null) }

            val result = withContext(Dispatchers.IO) {
                repository.login(email, password)
            }

            _uiState.update {
                if (result.isSuccess) {
                    it.copy(isLoading = false, loggedInUser = result.getOrNull())
                } else {
                    val exception = result.exceptionOrNull()
                    val message = if (exception is IllegalStateException) {
                        exception.message ?: "Invalid email or password"
                    } else {
                        "Connection error: ${exception?.message}"
                    }
                    it.copy(isLoading = false, loginError = message)
                }
            }
        }
    }

    fun onLoginResultHandled() {
        _uiState.update { it.copy(loggedInUser = null, loginError = "") }
    }
}
