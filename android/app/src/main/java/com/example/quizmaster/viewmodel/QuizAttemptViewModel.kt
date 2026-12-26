package com.example.quizmaster.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizmaster.data.QuizAttemptRepository
import com.example.quizmaster.data.remote.ApiHelper
import com.example.quizmaster.data.remote.SubmitAnswerDto
import com.example.quizmaster.data.remote.SubmitAttemptRequest
import com.example.quizmaster.model.QuizOption
import com.example.quizmaster.model.QuizQuestion
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import android.util.Log

class QuizAttemptViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = QuizAttemptRepository(ApiHelper.getApiService(application))
    private val _uiState = MutableStateFlow(QuizAttemptUiState())
    val uiState: StateFlow<QuizAttemptUiState> = _uiState.asStateFlow()
    private var timerJob: Job? = null

    fun startQuiz(quiz: com.example.quizmaster.model.CourseQuiz, fromStudent: Boolean) {
        if (_uiState.value.isLoading || _uiState.value.isSubmitting) return
        _uiState.update { it.copy(selectedQuiz = quiz, isStudentQuiz = fromStudent) }
        startQuiz(quiz.id, quiz.durationMinutes)
    }

    fun startQuiz(quizId: Int, durationMinutes: Int = 1) {
        if (_uiState.value.isLoading || _uiState.value.isSubmitting) return

        timerJob?.cancel()

        viewModelScope.launch {
            val selectedQuiz = _uiState.value.selectedQuiz
            val isStudentQuiz = _uiState.value.isStudentQuiz

            _uiState.value = QuizAttemptUiState(
                isLoading = true,
                remainingSeconds = durationMinutes.coerceAtLeast(1) * 60,
                selectedQuiz = selectedQuiz,
                isStudentQuiz = isStudentQuiz
            )

            try {
                val questionsResponse = withContext(Dispatchers.IO) {
                    repository.getQuestions(quizId)
                }

                if (!questionsResponse.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Failed to load quiz questions"
                        )
                    }
                    return@launch
                }

                val rows = questionsResponse.body()?.questions.orEmpty()

                val mapped = rows
                    .groupBy { it.QuestionId }
                    .values
                    .map { group ->
                        val first = group.first()

                        val options = group.mapNotNull { row ->
                            val id = row.OptionId
                            val text = row.OptionText

                            if (id != null && text != null) {
                                QuizOption(id, text)
                            } else {
                                null
                            }
                        }.distinctBy { it.id }

                        QuizQuestion(
                            first.QuestionId,
                            first.QuestionText,
                            options,
                            first.QuestionType
                        )
                    }
                    .sortedBy { question ->
                        rows.first {
                            it.QuestionId == question.id
                        }.QuestionOrder
                    }

                if (mapped.isEmpty()) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "This quiz has no available questions"
                        )
                    }
                    return@launch
                }

                val attemptResponse = withContext(Dispatchers.IO) {
                    repository.startAttempt(quizId)
                }

                if (!attemptResponse.isSuccessful) {
                    val errorBody = attemptResponse.errorBody()?.string().orEmpty()

                    val errorJson = runCatching {
                        org.json.JSONObject(errorBody)
                    }.getOrNull()

                    val expiredAttemptId = errorJson?.optJSONObject("data")
                        ?.optInt("attemptId", 0) ?: 0

                    val isExpired = errorJson?.optJSONObject("data")
                        ?.optString("status") == "Expired"

                    if (
                        attemptResponse.code() == 409 &&
                        isExpired &&
                        expiredAttemptId > 0
                    ) {
                        _uiState.update {
                            it.copy(
                                isLoading = true,
                                isSubmitting = true,
                                errorMessage = null
                            )
                        }

                        val resultResponse = withContext(Dispatchers.IO) {
                            repository.submitAttempt(
                                expiredAttemptId,
                                SubmitAttemptRequest(emptyList())
                            )
                        }

                        if (
                            resultResponse.isSuccessful &&
                            resultResponse.body() != null
                        ) {
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    isSubmitting = false,
                                    attemptId = null,
                                    result = resultResponse.body(),
                                    errorMessage = null
                                )
                            }
                        } else {
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    isSubmitting = false,
                                    errorMessage = "Could not retrieve expired quiz result"
                                )
                            }
                        }

                        return@launch
                    }

                    val message = errorJson?.optString(
                        "message",
                        "Failed to start quiz"
                    ) ?: "Failed to start quiz"

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isSubmitting = false,
                            errorMessage = message
                        )
                    }

                    return@launch
                }

                val attempt = attemptResponse.body()

                if (attempt == null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Could not start quiz attempt"
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isSubmitting = false,
                            attemptId = attempt.attemptId,
                            questions = mapped
                        )
                    }

                    startTimer()
                }

            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isSubmitting = false,
                        errorMessage = "Connection error: ${error.message}"
                    )
                }
            }
        }
    }

    fun selectOption(questionId: Int, optionId: Int) {
        _uiState.update { state ->
            if (state.isSubmitting || state.isLoading) state
            else state.copy(answers = state.answers + (questionId to optionId))
        }
    }

    fun updateTextAnswer(questionId: Int, answer: String) {
        _uiState.update { state ->
            if (state.isSubmitting || state.isLoading) state
            else state.copy(textAnswers = state.textAnswers + (questionId to answer))
        }
    }

    fun moveToQuestion(index: Int) {
        _uiState.update { state ->
            if (state.isSubmitting || state.questions.isEmpty()) state
            else state.copy(currentQuestionIndex = index.coerceIn(0, state.questions.lastIndex))
        }
    }

    fun submitCurrentQuiz() {
        val state = _uiState.value
        submitQuiz(state.answers, state.textAnswers)
    }

    private fun submitQuizOnTimeout() {
        val state = _uiState.value
        submitQuiz(state.answers, state.textAnswers)
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_uiState.value.remainingSeconds > 0 && !_uiState.value.isSubmitting) {
                delay(1_000)
                val next = (_uiState.value.remainingSeconds - 1).coerceAtLeast(0)
                _uiState.update { it.copy(remainingSeconds = next) }
                if (next == 0) {
                    submitQuizOnTimeout()
                    break
                }
            }
        }
    }

    fun submitQuiz(answers: Map<Int, Int>, textAnswers: Map<Int, String>) {
        val currentState = _uiState.value
        val attemptId = currentState.attemptId
        if (attemptId == null || attemptId <= 0) {
            _uiState.update { it.copy(errorMessage = "Invalid quiz attempt") }
            return
        }
        if (currentState.isLoading || currentState.isSubmitting) return

        // Claim the submission synchronously. This closes the race between a manual
        // submit tap and the timer reaching zero before the coroutine gets scheduled.
        val submittingState = currentState.copy(
            isLoading = true,
            isSubmitting = true,
            errorMessage = null,
            result = null
        )
        if (!_uiState.compareAndSet(currentState, submittingState)) return

        timerJob?.cancel()
        viewModelScope.launch {
            try {
                val answerList = answers.map { (questionId, optionId) ->
                    SubmitAnswerDto(questionId = questionId, selectedOptionId = optionId)
                } + textAnswers.filterValues { it.isNotBlank() }.map { (questionId, answer) ->
                    SubmitAnswerDto(questionId = questionId, textAnswer = answer)
                }
                val response = withContext(Dispatchers.IO) {
                    Log.d("QUIZ_DEBUG", "AttemptId: $attemptId")
                    Log.d("QUIZ_DEBUG", "Answers count: ${answerList.size}")

                    answerList.forEach {
                        Log.d(
                            "QUIZ_DEBUG",
                            "QuestionId=${it.questionId}, OptionId=${it.selectedOptionId}"
                        )
                    }
                    repository.submitAttempt(attemptId, SubmitAttemptRequest(answerList))
                }
                if (response.isSuccessful) {
                    val result = response.body()
                    if (result != null) _uiState.update { it.copy(isLoading = false, isSubmitting = false, attemptId = null, result = result) }
                    else _uiState.update { it.copy(isLoading = false, isSubmitting = false, errorMessage = "Empty submission response") }
                } else {
                    _uiState.update { it.copy(isLoading = false, isSubmitting = false, errorMessage = response.errorBody()?.string() ?: "Failed to submit quiz") }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.update { it.copy(isLoading = false, isSubmitting = false, errorMessage = "Connection error: ${error.message}") }
            }
        }
    }

    fun reportQuizViolation(reason: String) {
        val state = _uiState.value
        val attemptId = state.attemptId ?: return

        if (state.isSubmitting || state.isLoading) return

        timerJob?.cancel()

        _uiState.update {
            it.copy(
                isLoading = true,
                isSubmitting = true
            )
        }

        viewModelScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    repository.reportViolation(attemptId, reason)
                }

                if (response.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isSubmitting = false,
                            attemptId = null,
                            errorMessage = null
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isSubmitting = false,
                            errorMessage = "Failed to record quiz violation"
                        )
                    }
                }
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isSubmitting = false,
                        errorMessage = "Connection error while recording violation"
                    )
                }
            }
        }
    }

    fun clearError() = _uiState.update { it.copy(errorMessage = null) }
    fun clearResult() {
        _uiState.update { it.copy(result = null) }
    }

    fun resetForLogout() {
        timerJob?.cancel()
        timerJob = null
        _uiState.value = QuizAttemptUiState()
    }
}
