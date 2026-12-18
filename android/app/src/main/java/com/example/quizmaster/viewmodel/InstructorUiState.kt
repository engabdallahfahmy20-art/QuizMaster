package com.example.quizmaster.viewmodel

import com.example.quizmaster.data.remote.*
import com.example.quizmaster.model.CourseQuiz
import com.example.quizmaster.model.Quiz
import com.example.quizmaster.model.Question

data class InstructorUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val courses: List<InstructorCourseDto> = emptyList(),
    val selectedCourse: InstructorCourseDto? = null,
    val isSelectingCourseForQuiz: Boolean = false,
    val selectedQuiz: CourseQuiz? = null,
    val selectedEssaySubmission: EssaySubmissionDto? = null,
    val quizzes: List<Quiz> = emptyList(),
    /** Optimistic publish confirmations retained until the next session reset. */
    val locallyPublishedQuizIds: Set<Int> = emptySet(),
    val results: List<InstructorResultDto> = emptyList(),
    val courseProgress: CourseProgressResponse? = null,
    val progressSearchQuery: String = "",
    val progressStudentFilter: String = "All",
    val essaySubmissions: List<EssaySubmissionDto> = emptyList(),
    val essayAnswers: List<EssayAnswerDetailDto> = emptyList(),
    /** Editable grade text keyed by essay question ID. */
    val essayGradeDrafts: Map<Int, String> = emptyMap(),
    val questions: List<Question> = emptyList(),
    val orderedQuestionIds: List<Int> = emptyList(),
    val editingQuestionId: Int? = null,
    val questionDraftText: String = "",
    val questionDraftPoints: String = "1",
    val questionDraftType: String = "MCQ",
    val questionDraftOptions: List<Pair<String, Boolean>> = listOf("" to false, "" to false),
    val message: String? = null,
    val quizCreated: Boolean = false,
    val courseCreated: Boolean = false,
    val courseDraftName: String = "",
    val courseDraftJoinCode: String = "",
    val quizDraftTitle: String = "",
    val quizDraftDescription: String = "",
    val quizDraftDuration: String = "30",
    val quizDraftAllowMultipleAttempts: Boolean = false
) {
    val publishedQuizzesCount: Int get() = quizzes.count { it.IsPublished }

    /** Student list filtered using the instructor progress screen controls. */
    val filteredProgressStudents get() = courseProgress?.students.orEmpty().filter { student ->
        val matchesSearch = student.StudentName.contains(progressSearchQuery.trim(), ignoreCase = true)
        val matchesFilter = when (progressStudentFilter) {
            "Submitted" -> student.HasSubmitted == 1
            "In Progress" -> student.HasStarted == 1 && student.HasSubmitted != 1
            "Not Started" -> student.HasStarted != 1 && student.HasSubmitted != 1
            else -> true
        }
        matchesSearch && matchesFilter
    }
}
