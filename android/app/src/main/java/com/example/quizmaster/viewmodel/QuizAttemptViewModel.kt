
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class QuizAttemptViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository =
        QuizAttemptRepository(ApiHelper.getApiService(application))

    private val _uiState = MutableStateFlow(QuizAttemptUiState())
    val uiState: StateFlow<QuizAttemptUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    private val saveMutex = Mutex()
    private val saveJobs = mutableMapOf<Int, Job>()

    private var deadlineMillis = 0L

    private val saveDebounceMillis = 350L

    fun startQuiz(
        quiz: com.example.quizmaster.model.CourseQuiz,
        fromStudent: Boolean
    ) {
        if (_uiState.value.isLoading || _uiState.value.isSubmitting) return

        _uiState.update {
            it.copy(
                selectedQuiz = quiz,
                isStudentQuiz = fromStudent
            )
        }

        startQuiz(quiz.id, quiz.durationMinutes)
    }

    fun startQuiz(
        quizId: Int,
        durationMinutes: Int = 1
    ) {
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
                    val message = attemptResponse.errorBody()
                        ?.string()
                        ?.let { body ->
                            runCatching {
                                org.json.JSONObject(body)
                                    .optString(
                                        "message",
                                        "Failed to start quiz"
                                    )
                            }.getOrDefault("Failed to start quiz")
                        } ?: "Failed to start quiz"

                    _uiState.update {
                        it.copy(
                            isLoading = false,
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
                    return@launch
                }

                val parsedDeadline = parseDeadline(attempt.deadline)

                if (parsedDeadline == null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Invalid server deadline"
                        )
                    }
                    return@launch
                }

                deadlineMillis = parsedDeadline

                val remaining = remainingSeconds()

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        attemptId = attempt.attemptId,
                        questions = mapped,
                        remainingSeconds = remaining
                    )
                }

                if (remaining <= 0) {
                    submitQuizOnTimeout()
                } else {
                    startTimer()
                }

            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Connection error: ${error.message}"
                    )
                }
            }
        }
    }

    private fun parseDeadline(value: String): Long? {
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSSX",
            "yyyy-MM-dd'T'HH:mm:ssX"
        )

        for (pattern in patterns) {
            try {
                val formatter = SimpleDateFormat(
                    pattern,
                    Locale.US
                ).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                    isLenient = false
                }

                val date = formatter.parse(value)

                if (date != null) return date.time

            } catch (_: Exception) {
                // Try the next format.
            }
        }

        return null
    }

    private fun remainingSeconds(): Int {
        val remainingMillis =
            (deadlineMillis - System.currentTimeMillis()).coerceAtLeast(0)

        return ((remainingMillis + 999) / 1000).toInt()
    }

    fun selectOption(questionId: Int, optionId: Int) {
        val state = _uiState.value

        if (state.isSubmitting || state.isLoading) return

        _uiState.update {
            it.copy(
                answers = it.answers + (questionId to optionId)
            )
        }

        scheduleAnswerSave(questionId)
    }

    fun updateTextAnswer(questionId: Int, answer: String) {
        val state = _uiState.value

        if (state.isSubmitting || state.isLoading) return

        _uiState.update {
            it.copy(
                textAnswers = it.textAnswers + (questionId to answer)
            )
        }

        scheduleAnswerSave(questionId)
    }

    private fun scheduleAnswerSave(questionId: Int) {
        val attemptId = _uiState.value.attemptId ?: return

        saveJobs[questionId]?.cancel()

        val job = viewModelScope.launch {
            try {
                delay(saveDebounceMillis)

                saveMutex.withLock {
                    saveCurrentQuestion(attemptId, questionId)
                }

            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        saveError = "Failed to save answer: ${error.message}"
                    )
                }
            } finally {
                val currentJob = coroutineContext[Job]

                if (saveJobs[questionId] === currentJob) {
                    saveJobs.remove(questionId)

                    _uiState.update {
                        it.copy(isSaving = saveJobs.isNotEmpty())
                    }
                }
            }
        }

        saveJobs[questionId] = job

        _uiState.update {
            it.copy(
                isSaving = true,
                saveError = null
            )
        }
    }

    private suspend fun saveCurrentQuestion(
        attemptId: Int,
        questionId: Int
    ) {
        val state = _uiState.value
        val textAnswer = state.textAnswers[questionId]
        val selectedOptionId = state.answers[questionId]

        val response = withContext(Dispatchers.IO) {
            repository.saveAnswer(
                attemptId = attemptId,
                questionId = questionId,
                selectedOptionId = if (textAnswer != null) {
                    null
                } else {
                    selectedOptionId
                },
                textAnswer = textAnswer?.takeIf { it.isNotBlank() }
            )
        }

        if (!response.isSuccessful || response.body()?.saved != true) {
            throw IllegalStateException(
                response.errorBody()?.string() ?: "Server rejected answer save"
            )
        }

        _uiState.update {
            it.copy(saveError = null)
        }
    }

    fun moveToQuestion(index: Int) {
        _uiState.update { state ->
            if (state.isSubmitting || state.questions.isEmpty()) {
                state
            } else {
                state.copy(
                    currentQuestionIndex = index.coerceIn(
                        0,
                        state.questions.lastIndex
                    )
                )
            }
        }
    }

    fun submitCurrentQuiz() {
        val state = _uiState.value

        if (
            state.answers.isEmpty() &&
            state.textAnswers.values.none { it.isNotBlank() }
        ) return

        submitQuiz(state.answers, state.textAnswers)
    }

    private fun submitQuizOnTimeout() {
        val state = _uiState.value
        submitQuiz(state.answers, state.textAnswers)
    }

    private fun startTimer() {
        timerJob?.cancel()

        timerJob = viewModelScope.launch {
            while (
                _uiState.value.attemptId != null &&
                !_uiState.value.isSubmitting
            ) {
                val remaining = remainingSeconds()

                _uiState.update {
                    it.copy(remainingSeconds = remaining)
                }

                if (remaining <= 0) {
                    submitQuizOnTimeout()
                    break
                }

                delay(1000)
            }
        }
    }

    fun submitQuiz(
        answers: Map<Int, Int>,
        textAnswers: Map<Int, String>
    ) {
        val currentState = _uiState.value
        val attemptId = currentState.attemptId

        if (attemptId == null || attemptId <= 0) {
            _uiState.update {
                it.copy(errorMessage = "Invalid quiz attempt")
            }
            return
        }

        if (currentState.isLoading || currentState.isSubmitting) return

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
                val pendingJobs = saveJobs.values.toList()

                pendingJobs.forEach { it.cancel() }
                pendingJobs.forEach { it.join() }

                saveJobs.clear()

                _uiState.update {
                    it.copy(isSaving = false)
                }

                saveMutex.withLock {
                    // Submit only after pending saves have completed.
                    val response = withContext(Dispatchers.IO) {
                        repository.submitAttempt(
                            attemptId,
                            SubmitAttemptRequest(emptyList())
                        )
                    }

                    if (response.isSuccessful) {
                        val result = response.body()

                        if (result != null) {
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    isSubmitting = false,
                                    attemptId = null,
                                    result = result,
                                    saveError = null
                                )
                            }
                        } else {
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    isSubmitting = false,
                                    errorMessage = "Empty submission response"
                                )
                            }
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isSubmitting = false,
                                errorMessage = it.errorMessage
                                    ?: response.errorBody()?.string()
                                    ?: "Failed to submit quiz"
                            )
                        }
                    }
                }

            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isSubmitting = false,
                        saveError = "Save/submit failed: ${error.message}"
                    )
                }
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

            } catch (error: CancellationException) {
                throw error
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

    fun clearError() {
        _uiState.update {
            it.copy(errorMessage = null)
        }
    }

    fun clearResult() {
        _uiState.update {
            it.copy(result = null)
        }
    }

    fun resetForLogout() {
        timerJob?.cancel()
        timerJob = null

        saveJobs.values.forEach { it.cancel() }
        saveJobs.clear()

        deadlineMillis = 0L

        _uiState.value = QuizAttemptUiState()
    }
}
