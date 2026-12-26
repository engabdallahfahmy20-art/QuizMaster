
package com.example.quizmaster.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizmaster.data.SessionRepository
import com.example.quizmaster.data.local.TokenManager
import com.example.quizmaster.data.remote.ApiHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SessionViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SessionRepository(
        tokenManager = TokenManager(application),
        apiService = ApiHelper.getApiService(application)
    )

    private val _uiState = MutableStateFlow(SessionUiState())
    val uiState: StateFlow<SessionUiState> = _uiState.asStateFlow()

    fun restoreSession() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isCheckingSession = true,
                    errorMessage = null
                )
            }

            try {
                val session = withContext(Dispatchers.IO) {
                    repository.restoreSession()
                }

                _uiState.update {
                    it.copy(
                        isCheckingSession = false,
                        session = session
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isCheckingSession = false,
                        session = null,
                        errorMessage = exception.message
                    )
                }
            }
        }
    }

    fun setAuthenticatedUser(
        name: String,
        email: String,
        role: String
    ) {
        _uiState.update {
            it.copy(
                isCheckingSession = false,
                session = SessionRepository.Session(
                    name = name,
                    email = email,
                    role = role.trim().lowercase()
                ),
                errorMessage = null,
                logoutCompleted = false
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repository.clearSession()
                }

                _uiState.update {
                    it.copy(
                        session = null,
                        logoutCompleted = true,
                        errorMessage = null
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        logoutCompleted = false,
                        errorMessage = exception.message ?: "Logout failed"
                    )
                }
            }
        }
    }

    fun onLogoutResultHandled() {
        _uiState.update {
            it.copy(
                logoutCompleted = false,
                errorMessage = null
            )
        }
    }

    fun markInitialNavigationReady() {
        _uiState.update {
            it.copy(isInitialNavigationReady = true)
        }
    }
}
