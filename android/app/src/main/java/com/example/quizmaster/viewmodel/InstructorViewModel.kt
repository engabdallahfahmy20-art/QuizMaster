package com.example.quizmaster.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizmaster.data.InstructorRepository
import com.example.quizmaster.data.remote.ApiHelper
import com.example.quizmaster.data.remote.*
import com.example.quizmaster.model.Question
import com.example.quizmaster.data.remote.CreateQuestionRequest
import com.example.quizmaster.data.remote.CreateOptionRequest
import com.example.quizmaster.data.remote.CreateQuizRequest
import com.example.quizmaster.data.remote.CreateCourseRequest
import com.example.quizmaster.data.remote.UpdateQuestionRequest
import com.example.quizmaster.data.remote.toDomain
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Owns Instructor feature state and coordinates repository operations. */
class InstructorViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = InstructorRepository(ApiHelper.getApiService(application))
    private val _uiState = MutableStateFlow(InstructorUiState())
    val uiState: StateFlow<InstructorUiState> = _uiState.asStateFlow()

    fun updateCourseDraftName(value: String) = _uiState.update { it.copy(courseDraftName = value) }
    fun updateCourseDraftJoinCode(value: String) = _uiState.update { it.copy(courseDraftJoinCode = value.uppercase()) }
    fun clearCourseDraft() = _uiState.update { it.copy(courseDraftName = "", courseDraftJoinCode = "") }

    fun updateQuizDraftTitle(value: String) = _uiState.update { it.copy(quizDraftTitle = value) }
    fun updateQuizDraftDescription(value: String) = _uiState.update { it.copy(quizDraftDescription = value) }
    fun updateQuizDraftDuration(value: String) {
        if (value.all { it.isDigit() }) _uiState.update { it.copy(quizDraftDuration = value) }
    }
    fun updateQuizDraftAllowMultipleAttempts(value: Boolean) = _uiState.update { it.copy(quizDraftAllowMultipleAttempts = value) }
    fun clearQuizDraft() = _uiState.update { it.copy(quizDraftTitle = "", quizDraftDescription = "", quizDraftDuration = "30", quizDraftAllowMultipleAttempts = false) }

    fun createCourse(courseName: String, joinCode: String) {
        viewModelScope.launch {
            setLoading(true)
            try {
                val response = withContext(Dispatchers.IO) {
                    repository.createCourse(CreateCourseRequest(courseName, joinCode))
                }
                if (response.isSuccessful) {
                    _uiState.update { it.copy(courseCreated = true, message = null, courseDraftName = "", courseDraftJoinCode = "") }
                    loadCourses()
                } else {
                    fail("Failed to create course. Please check the course name and join code.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                fail("Connection error: ${e.message}")
            } finally {
                setLoading(false)
            }
        }
    }

    fun consumeCourseCreated() = _uiState.update { it.copy(courseCreated = false) }

    fun createQuiz(
        courseId: Int,
        title: String,
        description: String,
        durationMinutes: Int,
        allowMultipleAttempts: Boolean
    ) = createQuiz(
        CreateQuizRequest(
            courseId = courseId,
            title = title,
            description = description,
            durationMinutes = durationMinutes,
            allowMultipleAttempts = allowMultipleAttempts
        )
    )

    fun createQuiz(request: com.example.quizmaster.data.remote.CreateQuizRequest) {
        viewModelScope.launch {
            setLoading(true)
            try {
                val response = withContext(Dispatchers.IO) { repository.createQuiz(request) }
                if (response.isSuccessful) {
                    _uiState.update { it.copy(quizCreated = true, message = null, quizDraftTitle = "", quizDraftDescription = "", quizDraftDuration = "30", quizDraftAllowMultipleAttempts = false) }
                    loadQuizzes()
                } else {
                    fail(response.errorBody()?.string() ?: "Failed to create quiz")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                fail("Connection error: ${e.message}")
            } finally {
                setLoading(false)
            }
        }
    }

    fun deleteQuiz(quizId: Int) {
        viewModelScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    repository.deleteQuiz(quizId)
                }

                if (response.isSuccessful) {
                    _uiState.update { state ->
                        state.copy(
                            quizzes = state.quizzes.filterNot {
                                it.QuizId == quizId
                            },
                            message = response.body()?.message
                                ?: "Quiz deleted successfully"
                        )
                    }
                } else {
                    fail(
                        response.errorBody()?.string()
                            ?: "Failed to delete quiz"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                fail("Connection error: ${e.message}")
            }
        }
    }

    fun consumeQuizCreated() = _uiState.update { it.copy(quizCreated = false) }

    fun selectCourse(course: InstructorCourseDto?) =
        _uiState.update { it.copy(selectedCourse = course) }

    fun setSelectingCourseForQuiz(value: Boolean) =
        _uiState.update { it.copy(isSelectingCourseForQuiz = value) }

    fun selectQuiz(quiz: com.example.quizmaster.model.CourseQuiz?) =
        _uiState.update { it.copy(selectedQuiz = quiz) }

    fun selectEssaySubmission(submission: EssaySubmissionDto?) =
        _uiState.update { it.copy(selectedEssaySubmission = submission) }

    fun loadCourses() = request({ repository.courses() }) { r ->
        if (r.isSuccessful) _uiState.update { it.copy(courses = r.body()?.courses.orEmpty()) }
        else fail(r.errorBody()?.string() ?: "Failed to load instructor courses")
    }

    fun loadDashboard() {
        viewModelScope.launch {
            setLoading(true)
            try {
                val (courses, quizzes) = withContext(Dispatchers.IO) {
                    repository.courses() to repository.allQuizzes()
                }
                if (courses.isSuccessful && quizzes.isSuccessful) {
                    _uiState.update { it.copy(courses = courses.body()?.courses.orEmpty(), quizzes = quizzes.body()?.quizzes.orEmpty().map { it.toDomain() }) }
                } else fail("Failed to load dashboard statistics")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                fail("Connection error: ${e.message}")
            }
            finally { setLoading(false) }
        }
    }

    fun loadQuizzes() = request({ repository.allQuizzes() }) { r ->
        if (r.isSuccessful) _uiState.update { it.copy(quizzes = r.body()?.quizzes.orEmpty().map { it.toDomain() }) }
        else fail(r.errorBody()?.string() ?: "Failed to load quizzes")
    }

    fun loadCourseQuizzes(courseId: Int) = request({ repository.courseQuizzes(courseId) }) { r ->
        if (r.isSuccessful) _uiState.update { it.copy(quizzes = r.body()?.quizzes.orEmpty().map { it.toDomain() }) }
        else fail(r.errorBody()?.string() ?: "Failed to load course quizzes")
    }

    fun loadResults() = request({ repository.results() }) { r ->
        if (r.isSuccessful) _uiState.update { it.copy(results = r.body()?.results.orEmpty()) }
        else fail(r.errorBody()?.string() ?: "Failed to load instructor results")
    }

    fun updateProgressSearchQuery(value: String) =
        _uiState.update { it.copy(progressSearchQuery = value) }

    fun updateProgressStudentFilter(value: String) {
        val allowedFilters = setOf("All", "Submitted", "In Progress", "Not Started")
        if (value !in allowedFilters) return
        _uiState.update { it.copy(progressStudentFilter = value) }
    }

    fun loadCourseProgress(courseId: Int) = request({ repository.courseProgress(courseId) }) { r ->
        if (r.isSuccessful) _uiState.update { it.copy(courseProgress = r.body(), message = if (r.body() == null) "Empty progress response" else null) }
        else fail(r.errorBody()?.string() ?: "Failed to load student progress")
    }

    fun loadEssaySubmissions(quizId: Int) = request({ repository.essaySubmissions(quizId) }) { r ->
        if (r.isSuccessful) _uiState.update { it.copy(essaySubmissions = r.body()?.submissions.orEmpty()) }
        else fail(r.errorBody()?.string() ?: "Failed to load submissions")
    }

    fun loadEssayAnswers(attemptId: Int) = request({ repository.essayAnswers(attemptId) }) { r ->
        if (r.isSuccessful) {
            val answers = r.body()?.answers.orEmpty()
            _uiState.update { state ->
                val drafts = answers.associate { answer ->
                    answer.QuestionId to (state.essayGradeDrafts[answer.QuestionId]
                        ?: if (answer.IsGraded) answer.PointsEarned.toString() else "")
                }
                state.copy(essayAnswers = answers, essayGradeDrafts = drafts)
            }
        } else fail(r.errorBody()?.string() ?: "Failed to load essay answers")
    }

    fun updateEssayGradeDraft(questionId: Int, value: String) {
        val normalized = value.replace(',', '.')
        val validFormat = normalized.count { it == '.' } <= 1 &&
            normalized.all { it.isDigit() || it == '.' } &&
            (!normalized.contains('.') || normalized.substringAfter('.').length <= 2)
        if (!validFormat) return
        _uiState.update { state ->
            state.copy(essayGradeDrafts = state.essayGradeDrafts + (questionId to normalized))
        }
    }

    fun gradeEssay(
        answer: com.example.quizmaster.data.remote.EssayAnswerDetailDto,
        points: Double
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, message = null) }
            try {
                val gradeResponse = withContext(Dispatchers.IO) {
                    repository.gradeEssay(answer.AttemptId, answer.QuestionId, points)
                }
                if (!gradeResponse.isSuccessful) {
                    fail(gradeResponse.errorBody()?.string() ?: "Failed to grade essay")
                    return@launch
                }

                // Refresh both affected views only after grading has completed.
                val (answersResponse, submissionsResponse) = withContext(Dispatchers.IO) {
                    repository.essayAnswers(answer.AttemptId) to repository.essaySubmissions(answer.QuizId)
                }
                if (answersResponse.isSuccessful) {
                    val refreshedAnswers = answersResponse.body()?.answers.orEmpty()
                    _uiState.update { state ->
                        state.copy(
                            essayAnswers = refreshedAnswers,
                            essayGradeDrafts = state.essayGradeDrafts - answer.QuestionId
                        )
                    }
                } else {
                    fail(answersResponse.errorBody()?.string() ?: "Essay graded, but failed to refresh answers")
                }
                if (submissionsResponse.isSuccessful) {
                    _uiState.update { it.copy(essaySubmissions = submissionsResponse.body()?.submissions.orEmpty()) }
                } else {
                    fail(submissionsResponse.errorBody()?.string() ?: "Essay graded, but failed to refresh submissions")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                fail("Connection error: ${e.message}")
            } finally {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }

    fun publishQuiz(quizId: Int) {
        // Ignore duplicate taps and quizzes already confirmed as published.
        val current = _uiState.value
        if (quizId in current.locallyPublishedQuizIds || current.quizzes.any { it.QuizId == quizId && it.IsPublished }) return

        // Keep the existing immediate UI feedback, but let the ViewModel own it
        // and roll it back if the backend rejects the publish request.
        _uiState.update { it.copy(locallyPublishedQuizIds = it.locallyPublishedQuizIds + quizId) }
        viewModelScope.launch {
            try {
                val response = withContext(Dispatchers.IO) { repository.publishQuiz(quizId) }
                if (response.isSuccessful) {
                    loadQuizzes()
                } else {
                    _uiState.update {
                        it.copy(locallyPublishedQuizIds = it.locallyPublishedQuizIds - quizId)
                    }
                    fail(response.errorBody()?.string() ?: "Failed to publish quiz")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(locallyPublishedQuizIds = it.locallyPublishedQuizIds - quizId)
                }
                fail("Connection error: ${e.message}")
            }
        }
    }

    /** Loads questions for the quiz currently selected in the instructor workflow. */
    fun loadSelectedQuizQuestions() {
        val quizId = _uiState.value.selectedQuiz?.id
        if (quizId == null) {
            showMessage("No quiz selected")
            return
        }
        loadQuestions(quizId)
    }

    /** Saves a new question against the selected quiz; selection validation stays in the feature layer. */
    fun saveQuestionForSelectedQuiz(
        questionText: String,
        questionType: String,
        points: Double,
        options: List<Pair<String, Boolean>>
    ) {
        val quizId = _uiState.value.selectedQuiz?.id
        if (quizId == null) {
            showMessage("No quiz selected")
            return
        }
        clearMessage()
        createQuestion(quizId, questionText, questionType, points, options)
    }

    /** Updates an existing question against the selected quiz. */
    fun updateQuestionForSelectedQuiz(
        questionId: Int,
        questionText: String,
        questionType: String,
        points: Double,
        options: List<Pair<String, Boolean>>
    ) {
        val quizId = _uiState.value.selectedQuiz?.id
        if (quizId == null) {
            showMessage("No quiz selected")
            return
        }
        clearMessage()
        updateQuestion(questionId, quizId, questionText, questionType, points, options)
    }

    /** Persists the reordered question IDs for the currently selected quiz. */
    fun reorderSelectedQuizQuestions(questionIds: List<Int>) {
        val quizId = _uiState.value.selectedQuiz?.id
        if (quizId == null) {
            showMessage("No quiz selected")
            return
        }
        updateQuestionOrder(questionIds)
        reorderQuestions(quizId, questionIds)
    }

    fun loadQuestions(quizId: Int) = request({ repository.questions(quizId) }) { r ->
        if (r.isSuccessful) {
            val questions = r.body()?.questions.orEmpty().map { it.toDomain() }
            _uiState.update {
                it.copy(
                    questions = questions,
                    orderedQuestionIds = questions.map { row -> row.QuestionId }.distinct()
                )
            }
        } else fail(r.errorBody()?.string() ?: "Failed to load questions")
    }

    fun beginNewQuestion() = _uiState.update {
        it.copy(
            editingQuestionId = null,
            questionDraftText = "",
            questionDraftPoints = "1",
            questionDraftType = "MCQ",
            questionDraftOptions = listOf("" to false, "" to false)
        )
    }

    fun beginEditQuestion(rows: List<Question>) {
        val question = rows.firstOrNull() ?: return
        val savedOptions = rows.filter { it.OptionId != null }.map {
            (it.OptionText ?: "") to (it.IsCorrect == true)
        }
        val options = when (question.QuestionType) {
            "TrueFalse" -> {
                val trueOption = savedOptions.firstOrNull { it.first == "True" }
                val falseOption = savedOptions.firstOrNull { it.first == "False" }
                listOf("True" to (trueOption?.second == true), "False" to (falseOption?.second == true))
            }
            "Essay" -> emptyList()
            else -> savedOptions.ifEmpty { listOf("" to false, "" to false) }
        }
        _uiState.update {
            it.copy(
                editingQuestionId = question.QuestionId,
                questionDraftText = question.QuestionText,
                questionDraftPoints = question.Points.toString(),
                questionDraftType = question.QuestionType,
                questionDraftOptions = options
            )
        }
    }

    fun updateQuestionDraftText(value: String) = _uiState.update { it.copy(questionDraftText = value) }
    fun updateQuestionDraftPoints(value: String) = _uiState.update { it.copy(questionDraftPoints = value) }
    fun updateQuestionDraftOptions(value: List<Pair<String, Boolean>>) = _uiState.update { it.copy(questionDraftOptions = value) }

    fun updateQuestionDraftType(value: String) = _uiState.update { state ->
        val options = when {
            value == "TrueFalse" -> listOf("True" to true, "False" to false)
            value == "MCQ" && state.questionDraftOptions.size < 2 -> listOf("" to false, "" to false)
            else -> state.questionDraftOptions
        }
        state.copy(questionDraftType = value, questionDraftOptions = options)
    }

    fun clearQuestionDraft() = beginNewQuestion()

    fun updateQuestionOrder(questionIds: List<Int>) =
        _uiState.update { it.copy(orderedQuestionIds = questionIds) }

    fun deleteQuestion(questionId: Int, quizId: Int) = request({ repository.deleteQuestion(questionId) }) { r ->
        if (r.isSuccessful) loadQuestions(quizId) else fail(r.errorBody()?.string() ?: "Failed to delete question")
    }

    fun createQuestion(
        quizId: Int,
        questionText: String,
        questionType: String,
        points: Double,
        options: List<Pair<String, Boolean>>
    ) {
        val payload = CreateQuestionRequest(
            quizId = quizId,
            questionText = questionText,
            questionType = questionType,
            points = points,
            options = if (questionType == "MCQ" || questionType == "TrueFalse")
                options.map { CreateOptionRequest(it.first, it.second) } else emptyList()
        )
        createQuestion(payload)
    }

    fun createQuestion(payload: CreateQuestionRequest) = request({ repository.createQuestion(payload) }) { r ->
        if (r.isSuccessful) loadQuestions(payload.quizId) else fail(r.errorBody()?.string() ?: "Failed to save question")
    }

    fun updateQuestion(
        questionId: Int,
        quizId: Int,
        questionText: String,
        questionType: String,
        points: Double,
        options: List<Pair<String, Boolean>>
    ) {
        val payload = UpdateQuestionRequest(
            questionText = questionText,
            questionType = questionType,
            points = points,
            options = if (questionType == "MCQ" || questionType == "TrueFalse")
                options.map { CreateOptionRequest(it.first, it.second) } else emptyList()
        )
        updateQuestion(questionId, quizId, payload)
    }

    fun updateQuestion(questionId: Int, quizId: Int, request: UpdateQuestionRequest) =
        request({ repository.updateQuestion(questionId, request) }) { r ->
            if (r.isSuccessful) loadQuestions(quizId) else fail(r.errorBody()?.string() ?: "Failed to update question")
        }

    fun reorderQuestions(quizId: Int, questionIds: List<Int>) =
        request({ repository.reorderQuestions(quizId, questionIds) }) { r ->
            if (r.isSuccessful) loadQuestions(quizId) else fail(r.errorBody()?.string() ?: "Failed to reorder questions")
        }

    fun showMessage(message: String) = _uiState.update { it.copy(message = message) }

    fun clearMessage() = _uiState.update { it.copy(message = null) }

    fun resetForLogout() = _uiState.update { InstructorUiState() }

    fun clearQuestions() = _uiState.update {
        it.copy(questions = emptyList(), orderedQuestionIds = emptyList())
    }

    fun clearEssaySubmissions() = _uiState.update { it.copy(essaySubmissions = emptyList()) }

    fun clearEssayAnswers() = _uiState.update {
        it.copy(essayAnswers = emptyList(), essayGradeDrafts = emptyMap())
    }

    private fun <T> request(call: suspend () -> retrofit2.Response<T>, handle: (retrofit2.Response<T>) -> Unit) {
        viewModelScope.launch {
            setLoading(true)
            try { val response = withContext(Dispatchers.IO) { call() }; handle(response) }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { fail("Connection error: ${e.message}") }
            finally { setLoading(false) }
        }
    }

    private fun setLoading(value: Boolean) = _uiState.update { it.copy(isLoading = value, message = if (value) null else it.message) }
    private fun fail(message: String) = _uiState.update { it.copy(message = message) }
}
