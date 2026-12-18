package com.example.quizmaster.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizmaster.data.StudentLearningRepository
import com.example.quizmaster.data.remote.ApiHelper
import com.example.quizmaster.data.remote.toDomain
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class StudentLearningViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = StudentLearningRepository(ApiHelper.getApiService(application))
    private val _uiState = MutableStateFlow(StudentLearningUiState())
    val uiState: StateFlow<StudentLearningUiState> = _uiState.asStateFlow()

    // Request generations prevent an older response from overwriting newer screen data.
    private var quizzesRequestGeneration = 0
    private var resultsRequestGeneration = 0
    private var quizzesTakenRequestGeneration = 0

    fun loadQuizzes() {
        val requestGeneration = ++quizzesRequestGeneration
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingQuizzes = true, errorMessage = null) }
            try {
                val response = withContext(Dispatchers.IO) { repository.getQuizzes() }
                if (requestGeneration == quizzesRequestGeneration) {
                    if (response.isSuccessful) {
                        _uiState.update { it.copy(quizzes = response.body()?.quizzes.orEmpty().map { it.toDomain() }) }
                    } else {
                        _uiState.update { it.copy(errorMessage = "Failed to load quizzes") }
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                if (requestGeneration == quizzesRequestGeneration) {
                    _uiState.update { it.copy(errorMessage = "Connection error: ${error.message}") }
                }
            } finally {
                if (requestGeneration == quizzesRequestGeneration) {
                    _uiState.update { it.copy(isLoadingQuizzes = false) }
                }
            }
        }
    }

    fun loadResults() {
        val requestGeneration = ++resultsRequestGeneration
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingResults = true, errorMessage = null) }
            try {
                val response = withContext(Dispatchers.IO) { repository.getResults() }
                if (requestGeneration == resultsRequestGeneration) {
                    if (response.isSuccessful) {
                        val fetchedResults = response.body()?.results.orEmpty()

                        android.util.Log.d(
                            "VIOLATION_DEBUG",
                            fetchedResults.joinToString {
                                "AttemptId=${it.AttemptId}, IsViolation=${it.IsViolation}, Reason=${it.ViolationReason}"
                            }
                        )

                        _uiState.update {
                            it.copy(results = fetchedResults)
                        }                    } else {
                        _uiState.update { it.copy(errorMessage = "Failed to load results") }
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                if (requestGeneration == resultsRequestGeneration) {
                    _uiState.update { it.copy(errorMessage = error.message ?: "Something went wrong") }
                }
            } finally {
                if (requestGeneration == resultsRequestGeneration) {
                    _uiState.update { it.copy(isLoadingResults = false) }
                }
            }
        }
    }

    /** Keeps the student's results filter in the feature state owner. */
    fun updateResultsFilter(filter: String) {
        val normalized = filter.uppercase()
        if (normalized in setOf("ALL", "PASSED", "FAILED", "PENDING")) {
            _uiState.update { it.copy(selectedResultsFilter = normalized) }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun loadQuizzesTaken() {
        val requestGeneration = ++quizzesTakenRequestGeneration
        viewModelScope.launch {
            try {
                val response = withContext(Dispatchers.IO) { repository.getQuizzesTaken() }
                if (requestGeneration == quizzesTakenRequestGeneration && response.isSuccessful) {
                    _uiState.update { it.copy(quizzesTakenCount = response.body()?.quizzesTaken ?: 0) }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                if (requestGeneration == quizzesTakenRequestGeneration) {
                    _uiState.update { it.copy(quizzesTakenCount = 0) }
                }
            }
        }
    }
}
