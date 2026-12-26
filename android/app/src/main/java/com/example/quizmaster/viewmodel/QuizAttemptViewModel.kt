
package com.example.quizmaster.viewmodel

import android.app.Application
import android.util.Log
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
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

class QuizAttemptViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository =
        QuizAttemptRepository(ApiHelper.getApiService(application))

    private val answerSaveLocks = ConcurrentHashMap<Int, Mutex>()

    private val _uiState = MutableStateFlow(QuizAttemptUiState())
    val uiState: StateFlow<QuizAttemptUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var deadlineEpochMillis: Long? = null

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
        @Suppress("UNUSED_PARAMETER") durationMinutes: Int = 1
    ) {
        if (_uiState.value.isLoading || _uiState.value.isSubmitting) return

        timerJob?.cancel()
        deadlineEpochMillis = null

        viewModelScope.launch {
            val selectedQuiz = _uiState.value.selectedQuiz
            val isStudentQuiz = _uiState.value.isStudentQuiz

            _uiState.value = QuizAttemptUiState(
                isLoading = true,
                remainingSeconds = 0,
                selectedQuiz = selectedQuiz,
                isStudentQuiz = isStudentQuiz
            )

            try {
                // Load quiz questions.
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

                // Start or retrieve the existing attempt.
                val attemptResponse = withContext(Dispatchers.IO) {
                    repository.startAttempt(quizId)
                }

                if (!attemptResponse.isSuccessful) {
                    val errorBody =
                        attemptResponse.errorBody()?.string().orEmpty()

                    val errorJson = runCatching {
                        JSONObject(errorBody)
                    }.getOrNull()

                    val errorData = errorJson?.optJSONObject("data")
                    val expiredAttemptId =
                        errorData?.optInt("attemptId", 0) ?: 0

                    val isExpired =
                        errorData?.optString("status") == "Expired"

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
                                    errorMessage =
                                        "Could not retrieve expired quiz result"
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
                    return@launch
                }

                // Retrieve the server-side attempt and saved answers.
                val activeResponse = withContext(Dispatchers.IO) {
                    repository.getActiveAttempt(quizId)
                }

                val activeAttempt = activeResponse.body()

                if (
                    !activeResponse.isSuccessful ||
                    activeAttempt == null ||
                    activeAttempt.attemptId != attempt.attemptId
                ) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Could not restore saved quiz answers"
                        )
                    }
                    return@launch
                }

                // The server deadline is the source of truth for the timer.
                val deadlineMillis =
                    parseDeadlineMillis(activeAttempt.deadline)

                if (deadlineMillis == null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage =
                                "Invalid quiz deadline received from server"
                        )
                    }
                    return@launch
                }

                deadlineEpochMillis = deadlineMillis

                val remaining = calculateRemainingSeconds(deadlineMillis)

                if (remaining <= 0) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Quiz time has expired"
                        )
                    }
                    return@launch
                }

                // Restore saved multiple-choice answers.
                val restoredAnswers = activeAttempt.answers
                    .mapNotNull { answer ->
                        answer.SelectedOptionId?.let {
                            answer.QuestionId to it
                        }
                    }
                    .toMap()

                // Restore saved text answers.
                val restoredTextAnswers = activeAttempt.answers
                    .mapNotNull { answer ->
                        answer.TextAnswer?.let {
                            answer.QuestionId to it
                        }
                    }
                    .toMap()

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isSubmitting = false,
                        attemptId = attempt.attemptId,
                        questions = mapped,
                        answers = restoredAnswers,
                        textAnswers = restoredTextAnswers,
                        remainingSeconds = remaining
                    )
                }

                startTimer()

            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isSubmitting = false,
                        errorMessage =
                            "Connection error: ${error.message}"
                    )
                }
            }
        }
    }

    /**
     * Parses ISO-8601 timestamps returned by the backend.
     * Timestamps without a supported timezone are rejected.
     */
    private fun parseDeadlineMillis(deadline: String): Long? {
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss.SSSX",
            "yyyy-MM-dd'T'HH:mm:ssX"
        )

        for (pattern in patterns) {
            val formatter = SimpleDateFormat(pattern, Locale.US).apply {
                isLenient = false
            }

            val position = ParsePosition(0)
            val date = formatter.parse(deadline, position)

            if (
                date != null &&
                position.index == deadline.length
            ) {
                return date.time
            }
        }

        return null
    }

    /**
     * Recalculates from the absolute deadline instead of decrementing
     * a stored counter. This handles app backgrounding and process restarts.
     */
    private fun calculateRemainingSeconds(deadline: Long): Int {
        val remainingMillis =
            deadline - System.currentTimeMillis()

        if (remainingMillis <= 0) return 0

        return ((remainingMillis + 999) / 1000)
            .coerceAtMost(Int.MAX_VALUE.toLong())
            .toInt()
    }

    private fun startTimer() {
        timerJob?.cancel()

        timerJob = viewModelScope.launch {
            val deadline = deadlineEpochMillis ?: return@launch

            while (!_uiState.value.isSubmitting) {
                val remaining = calculateRemainingSeconds(deadline)

                _uiState.update {
                    it.copy(remainingSeconds = remaining)
                }

                if (remaining <= 0) {
                    submitQuizOnTimeout()
                    break
                }

                delay(1_000)
            }
        }
    }

    private fun saveAnswerToServer(
        questionId: Int,
        debounceMillis: Long = 0
    ) {
        val attemptId = _uiState.value.attemptId ?: return

        viewModelScope.launch {
            val lock = answerSaveLocks.computeIfAbsent(questionId) {
                Mutex()
            }

            lock.withLock {
                if (debounceMillis > 0) {
                    delay(debounceMillis)
                }

                val currentState = _uiState.value

                if (currentState.isSubmitting) return@withLock

                val answer = when {
                    currentState.answers.containsKey(questionId) -> {
                        SubmitAnswerDto(
                            questionId = questionId,
                            selectedOptionId =
                                currentState.answers[questionId]
                        )
                    }

                    currentState.textAnswers.containsKey(questionId) -> {
                        SubmitAnswerDto(
                            questionId = questionId,
                            textAnswer =
                                currentState.textAnswers[questionId]
                        )
                    }

                    else -> return@withLock
                }

                try {
                    val response = withContext(Dispatchers.IO) {
                        repository.saveAnswer(attemptId, answer)
                    }

                    if (
                        !response.isSuccessful ||
                        response.body()?.saved != true
                    ) {
                        _uiState.update {
                            it.copy(
                                errorMessage =
                                    "Failed to save answer. Please retry."
                            )
                        }
                    }
                } catch (error: CancellationException) {
                    throw error
                } catch (error: Exception) {
                    _uiState.update {
                        it.copy(
                            errorMessage =
                                "Answer could not be saved. Check connection."
                        )
                    }
                }
            }
        }
    }

    fun selectOption(questionId: Int, optionId: Int) {
        val state = _uiState.value

        if (state.isSubmitting || state.isLoading) return

        _uiState.update {
            it.copy(
                answers = it.answers + (questionId to optionId)
            )
        }

        saveAnswerToServer(questionId)
    }

    fun updateTextAnswer(questionId: Int, answer: String) {
        val state = _uiState.value

        if (state.isSubmitting || state.isLoading) return

        _uiState.update {
            it.copy(
                textAnswers = it.textAnswers + (questionId to answer)
            )
        }

        saveAnswerToServer(
            questionId,
            debounceMillis = 500
        )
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
        submitQuiz(state.answers, state.textAnswers)
    }

    private fun submitQuizOnTimeout() {
        val state = _uiState.value
        submitQuiz(state.answers, state.textAnswers)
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

        // Claim submission synchronously to prevent duplicate submissions.
        val submittingState = currentState.copy(
            isLoading = true,
            isSubmitting = true,
            errorMessage = null,
            result = null
        )

        if (!_uiState.compareAndSet(currentState, submittingState)) {
            return
        }

        timerJob?.cancel()

        viewModelScope.launch {
            try {
                val answerList = answers.map { (questionId, optionId) ->
                    SubmitAnswerDto(
                        questionId = questionId,
                        selectedOptionId = optionId
                    )
                } + textAnswers
                    .filterValues { it.isNotBlank() }
                    .map { (questionId, answer) ->
                        SubmitAnswerDto(
                            questionId = questionId,
                            textAnswer = answer
                        )
                    }

                val response = withContext(Dispatchers.IO) {
                    Log.d("QUIZ_DEBUG", "AttemptId: $attemptId")
                    Log.d(
                        "QUIZ_DEBUG",
                        "Answers count: ${answerList.size}"
                    )

                    answerList.forEach {
                        Log.d(
                            "QUIZ_DEBUG",
                            "QuestionId=${it.questionId}, " +
                                    "OptionId=${it.selectedOptionId}"
                        )
                    }

                    repository.submitAttempt(
                        attemptId,
                        SubmitAttemptRequest(answerList)
                    )
                }

                if (response.isSuccessful) {
                    val result = response.body()

                    if (result != null) {
                        deadlineEpochMillis = null

                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isSubmitting = false,
                                attemptId = null,
                                result = result
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isSubmitting = false,
                                errorMessage =
                                    "Empty submission response"
                            )
                        }
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isSubmitting = false,
                            errorMessage =
                                response.errorBody()?.string()
                                    ?: "Failed to submit quiz"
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
                        errorMessage =
                            "Connection error: ${error.message}"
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
                    deadlineEpochMillis = null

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
                            errorMessage =
                                "Failed to record quiz violation"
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
                        errorMessage =
                            "Connection error while recording violation"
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
        deadlineEpochMillis = null
        answerSaveLocks.clear()

        _uiState.value = QuizAttemptUiState()
    }
}
